<script setup>
import { computed, ref } from 'vue';
import { RouterLink } from 'vue-router';
import { TIER_NAMES } from '../membership';
import { PROFILE_AVATARS, PROFILE_FRAMES, PROFILE_INTERESTS, PROFILE_MAX_INTERESTS, PROFILE_MAX_TEXT, PROFILE_THEMES, SHOP_AVATARS, SHOP_AVATAR_RARITY, canUse, itemKey, rarityClass } from '../data/profileOptions';
import { initialOf } from '../profileLook';
import LockedToggle from './LockedToggle.vue';

// 내 계정 > 프로필 꾸미기의 고르는 칸. 고르는 대로 위 미리보기 카드에 바로 보인다.
// setDraft 는 원본처럼 updater 함수(d => 새 값)를 받는 함수 prop 그대로 둔다. onSave, onReset 은 @save, @reset 이벤트로 바꿨다
const props = defineProps({
  user: { type: Object, default: null },
  tier: { type: String, default: undefined },
  owned: { type: Array, required: true },
  draft: { type: Object, required: true },
  setDraft: { type: Function, required: true },
  busy: { type: Boolean, default: false },
  dirty: { type: Boolean, default: false },
  message: { type: String, default: '' },
});
defineEmits(['save', 'reset']);

const length = text => [...(text || '')].length;
const lockLabel = option => (option.shop ? '상점' : `${TIER_NAMES[option.minTier]}부터`);

// 쓸 수 있는 것을 먼저 보여 주고, 잠긴 것은 "잠긴 n개 보기"를 눌러야 펼친다
function splitLocked(kind, options, tier, owned) {
  const open = options.filter(o => canUse(kind, o, tier, owned));
  const locked = options.filter(o => !canUse(kind, o, tier, owned));
  return { open, locked };
}

const lockedShown = ref({ theme: false, frame: false });
const initial = computed(() => initialOf(props.user));
const avatars = computed(() => [...PROFILE_AVATARS, ...SHOP_AVATARS.filter(a => props.owned.includes(itemKey('avatar', a)))]);
const themes = computed(() => splitLocked('theme', PROFILE_THEMES, props.tier, props.owned));
const frames = computed(() => splitLocked('frame', PROFILE_FRAMES, props.tier, props.owned));
const tooLong = computed(() => length(props.draft.bio) > PROFILE_MAX_TEXT || length(props.draft.goal) > PROFILE_MAX_TEXT);
const toggleInterest = key => props.setDraft(d => {
  const has = d.interests.includes(key);
  if (!has && d.interests.length >= PROFILE_MAX_INTERESTS) return d;
  return { ...d, interests: has ? d.interests.filter(k => k !== key) : [...d.interests, key] };
});
const flip = kind => { lockedShown.value = { ...lockedShown.value, [kind]: !lockedShown.value[kind] }; };

// 버튼으로 그릴 테마, 테두리(쓸 수 있는 것 먼저, 펼쳤으면 잠긴 것까지)
const themeButtons = computed(() => [...themes.value.open, ...(lockedShown.value.theme ? themes.value.locked : [])].map(t => ({
  ...t,
  usable: canUse('theme', t, props.tier, props.owned),
  on: (props.draft.theme || 'basic') === t.key,
})));
const frameButtons = computed(() => [...frames.value.open, ...(lockedShown.value.frame ? frames.value.locked : [])].map(f => ({
  ...f,
  usable: canUse('frame', f, props.tier, props.owned),
  on: (props.draft.frame || 'none') === f.key,
})));
</script>

<template>
  <div class="profile-editor">
    <fieldset class="mypage-card">
      <legend>대표 아이콘</legend>
      <div class="profile-avatar-grid">
        <button type="button" :class="!draft.avatar ? 'on' : ''" :aria-pressed="!draft.avatar" aria-label="닉네임 첫 글자 쓰기"
          @click="setDraft(d => ({ ...d, avatar: null }))">{{ initial }}</button>
        <button v-for="a in avatars" :key="a" type="button" :class="draft.avatar === a ? 'on' : ''" :aria-pressed="draft.avatar === a"
          :aria-label="`아이콘 ${a}${SHOP_AVATAR_RARITY[a] ? `, ${SHOP_AVATAR_RARITY[a]}` : ''}`" :data-rarity="rarityClass(SHOP_AVATAR_RARITY[a]) || undefined"
          @click="setDraft(d => ({ ...d, avatar: a }))">{{ a }}</button>
      </div>
    </fieldset>

    <fieldset class="mypage-card">
      <legend>카드 테마 <small>쓸 수 있는 테마 {{ themes.open.length }}개</small></legend>
      <div class="profile-theme-pick">
        <button v-for="t in themeButtons" :key="t.key" type="button" :class="t.on ? 'on' : ''" :aria-pressed="t.on" :disabled="!t.usable"
          :style="{ '--swatch': t.color, ...(t.gradient && { '--swatch-bg': t.gradient }) }"
          :aria-label="t.usable ? `${t.label} 테마` : `${t.label} 테마, ${lockLabel(t)}`"
          @click="setDraft(d => ({ ...d, theme: t.key === 'basic' ? null : t.key }))">
          <i aria-hidden="true" /><span>{{ t.label }}<em v-if="t.rarity" :class="`profile-rarity ${rarityClass(t.rarity)}`">{{ t.rarity }}</em></span><small v-if="!t.usable">{{ t.shop ? '🛒' : '🔒' }} {{ lockLabel(t) }}</small>
        </button>
      </div>
      <p class="profile-pick-foot">
        <LockedToggle :count="themes.locked.length" :shown="lockedShown.theme" noun="테마" @toggle="flip('theme')" />
        <span>등급이 오르면 더 열리고, <RouterLink to="/shop">포인트 상점</RouterLink>에서 살 수도 있어요</span>
      </p>
    </fieldset>

    <fieldset class="mypage-card">
      <legend>아이콘 테두리 <small>쓸 수 있는 테두리 {{ frames.open.filter(f => f.key !== 'none').length }}개</small></legend>
      <div class="profile-frame-pick">
        <button v-for="f in frameButtons" :key="f.key" type="button" :class="f.on ? 'on' : ''" :aria-pressed="f.on" :disabled="!f.usable"
          :aria-label="f.usable ? f.label : `${f.label}, ${lockLabel(f)}`"
          @click="setDraft(d => ({ ...d, frame: f.key === 'none' ? null : f.key }))">
          <span :class="`profile-frame-sample pf-small${f.key !== 'none' ? ` frame-${f.key}` : ''}`" aria-hidden="true">{{ initial }}</span>
          <span>{{ f.label }}</span><small v-if="!f.usable">{{ f.shop ? '🛒' : '🔒' }} {{ lockLabel(f) }}</small>
        </button>
      </div>
      <p class="profile-pick-foot"><LockedToggle :count="frames.locked.length" :shown="lockedShown.frame" noun="테두리" @toggle="flip('frame')" /></p>
    </fieldset>

    <fieldset class="mypage-card">
      <legend>소개</legend>
      <label>
        <span>한 줄 소개 <small>{{ length(draft.bio) }}/{{ PROFILE_MAX_TEXT }}</small></span>
        <input :value="draft.bio" :maxlength="PROFILE_MAX_TEXT * 2" placeholder="예: 백엔드 개발자를 준비하고 있어요" aria-label="한 줄 소개"
          @input="e => setDraft(d => ({ ...d, bio: e.target.value }))" />
      </label>
      <label>
        <span>목표 <small>{{ length(draft.goal) }}/{{ PROFILE_MAX_TEXT }}</small></span>
        <input :value="draft.goal" :maxlength="PROFILE_MAX_TEXT * 2" placeholder="예: 12월까지 금 쿠키 달성" aria-label="목표"
          @input="e => setDraft(d => ({ ...d, goal: e.target.value }))" />
      </label>
      <div class="profile-interest-field">
        <span>관심 분야 <small>{{ draft.interests.length }}/{{ PROFILE_MAX_INTERESTS }}</small></span>
        <div class="profile-interest-pick" role="group" aria-label="관심 분야">
          <button v-for="i in PROFILE_INTERESTS" :key="i.key" type="button" :class="draft.interests.includes(i.key) ? 'on' : ''" :aria-pressed="draft.interests.includes(i.key)"
            :disabled="!draft.interests.includes(i.key) && draft.interests.length >= PROFILE_MAX_INTERESTS" @click="toggleInterest(i.key)">{{ i.label }}</button>
        </div>
      </div>
    </fieldset>

    <div class="profile-editor-actions">
      <p v-if="message" class="profile-message" role="status">{{ message }}</p>
      <button type="button" class="ds-btn ds-btn--ghost ds-btn--sm" :disabled="busy || !dirty" @click="$emit('reset')">되돌리기</button>
      <button type="button" class="ds-btn ds-btn--primary ds-btn--sm" :disabled="busy || !dirty || tooLong" @click="$emit('save')">{{ busy ? '저장하는 중…' : '저장' }}</button>
    </div>
  </div>
</template>
