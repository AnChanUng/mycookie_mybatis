<script setup>
import { computed } from 'vue';
import { TIER_NAMES } from '../membership';
import { PROFILE_INTERESTS, TIER_ORDER, isUnlocked, rarityClass } from '../data/profileOptions';
import { TIER_COLORS, TIER_FRAMES, TIER_THEMES, frameOf, initialOf, progressOf, themeOf } from '../profileLook';
import ProfileCardAvatar from './ProfileCardAvatar.vue';
import TierBadge from './TierBadge.vue';
import LineIcon from './LineIcon.vue';
import './ProfileCard.css';
import '../styles/profile-frames.css';

// 프로필 카드. 테마 색 배너 위에 큰 아이콘을 걸친다.
// compact: 꾸미기 화면의 미리보기(이름, 소개, 관심 분야까지만). 아니면 숫자 칸, 경험치 막대, 등급 보상 모음까지 보여 준다
// tier: { loading, membership, error } 값 객체(useMembership 이 돌려주는 computed 를 푼 값)
const props = defineProps({
  user: { type: Object, required: true },
  profile: { type: Object, required: true },
  tier: { type: Object, default: null },
  compact: { type: Boolean, default: false },
  label: { type: String, default: '내 프로필' },
});

const labelOf = key => PROFILE_INTERESTS.find(i => i.key === key)?.label || key;

// 지금 등급 바로 다음 등급과, 그 등급이 되면 열리는 테마, 테두리
function nextRewards(tier) {
  const next = TIER_ORDER[TIER_ORDER.indexOf(tier || 'BRONZE') + 1];
  if (!next) return null;
  const items = [...TIER_THEMES.filter(t => t.minTier === next).map(t => `${t.label} 테마`),
    ...TIER_FRAMES.filter(f => f.minTier === next).map(f => f.label)];
  return items.length ? { tier: next, items } : null;
}

const m = computed(() => props.tier?.membership);
const percent = computed(() => Math.round(progressOf(m.value) * 100));
const initial = computed(() => initialOf(props.user));
const theme = computed(() => themeOf(props.profile));
const frame = computed(() => frameOf(props.profile));
const rewards = computed(() => (m.value ? nextRewards(m.value.tier) : null));
const lockText = minTier => `${TIER_NAMES[minTier]}부터`;
const unlockedThemes = computed(() => TIER_THEMES.filter(t => isUnlocked(t.minTier, m.value?.tier)).length);
const unlockedFrames = computed(() => TIER_FRAMES.filter(f => isUnlocked(f.minTier, m.value?.tier)).length);
const tierName = computed(() => (m.value ? (m.value.tierName || TIER_NAMES[m.value.tier]) : null));
const cardStyle = computed(() => ({
  '--profile-accent': theme.value.color,
  '--tier-color': TIER_COLORS[m.value?.tier] || TIER_COLORS.BRONZE,
  ...(theme.value.gradient && { '--profile-gradient': theme.value.gradient }),
}));
// 등급 보상 모음의 칸(테마, 테두리)
const themeSlots = computed(() => TIER_THEMES.map(t => {
  const open = isUnlocked(t.minTier, m.value?.tier);
  return { ...t, open, on: props.profile.theme === t.key || (!props.profile.theme && t.key === 'basic'),
    text: open ? `${t.label} 테마` : `${t.label} 테마, ${lockText(t.minTier)}` };
}));
const frameSlots = computed(() => TIER_FRAMES.filter(f => f.key !== 'none').map(f => {
  const open = isUnlocked(f.minTier, m.value?.tier);
  return { ...f, open, on: frame.value === f.key, text: open ? f.label : `${f.label}, ${lockText(f.minTier)}` };
}));
</script>

<template>
  <section :class="`profile-card${compact ? ' is-compact' : ''}${theme.rarity ? ` theme-${rarityClass(theme.rarity)}` : ''}`" :aria-label="label" :style="cardStyle">
    <div class="profile-banner">
      <div v-if="m" class="profile-emblem" aria-hidden="true"><TierBadge :tier="m.tier" :division="m.division" /></div>
    </div>

    <div class="profile-body">
      <div class="profile-head">
        <ProfileCardAvatar :user="user" :profile="profile" />
        <div class="profile-who">
          <div class="profile-name">
            <strong>{{ user.nickname }}</strong>
            <span v-if="m" class="profile-tier-name">{{ tierName }}</span>
          </div>
          <p :class="`profile-bio${profile.bio ? '' : ' is-empty'}`">{{ profile.bio || '한 줄 소개를 적어 보세요.' }}</p>
          <ul v-if="profile.interests.length > 0" class="profile-interests" aria-label="관심 분야">
            <li v-for="k in profile.interests" :key="k">#{{ labelOf(k) }}</li>
          </ul>
        </div>
      </div>

      <template v-if="!compact">
        <div class="profile-stats">
          <div><span>누적 문제</span><b>{{ m ? m.solvedCount.toLocaleString() : '–' }}</b></div>
          <div><span>지금 등급</span><b>{{ m ? tierName : '–' }}</b></div>
          <div><span>{{ m && m.nextThreshold == null ? '등급' : '다음 단계까지' }}</span><b>{{ !m ? '–' : m.nextThreshold == null ? '최고 등급' : `${m.remaining.toLocaleString()}문제` }}</b></div>
        </div>

        <div class="profile-xp">
          <div class="profile-xp-text">
            <span v-if="profile.goal" class="profile-goal">🎯 {{ profile.goal }}</span>
            <span v-else class="profile-goal is-empty">목표를 정해 보세요</span>
            <span v-if="tier?.loading">등급을 불러오는 중…</span>
            <span v-else-if="!m">등급을 불러오지 못했어요.</span>
            <span v-else-if="m.nextThreshold == null"><b>MAX</b></span>
            <span v-else>{{ tierName }} → <b>{{ m.nextTierName || TIER_NAMES[m.nextTier] }}</b>, {{ percent }}%</span>
          </div>
          <span v-if="m" class="profile-bar" role="progressbar" :aria-valuemin="0" :aria-valuemax="100" :aria-valuenow="percent" aria-label="다음 등급까지 진행">
            <i :style="{ width: `${percent}%` }" />
          </span>
        </div>

        <details class="profile-collection">
          <summary class="profile-collection-head">
            <strong>등급 보상</strong>
            <span>테마 {{ unlockedThemes }}/{{ TIER_THEMES.length }}, 테두리 {{ unlockedFrames }}/{{ TIER_FRAMES.length }}</span>
            <LineIcon name="chevron" :size="16" />
          </summary>
          <ul class="profile-slots" aria-label="등급 보상 모음">
            <li v-for="t in themeSlots" :key="`t-${t.key}`" :class="`profile-slot${t.open ? '' : ' locked'}${t.on ? ' on' : ''}`"
              :title="t.text" :style="{ '--swatch': t.color, '--lock': TIER_COLORS[t.minTier] }">
              <i class="profile-slot-swatch" aria-hidden="true" /><em v-if="!t.open" aria-hidden="true">🔒</em>
              <span class="sr-only">{{ t.text }}</span>
            </li>
            <li v-for="f in frameSlots" :key="`f-${f.key}`" :class="`profile-slot frame-slot${f.open ? '' : ' locked'}${f.on ? ' on' : ''}`"
              :title="f.text" :style="{ '--lock': TIER_COLORS[f.minTier] }">
              <span :class="`profile-slot-ring pf-small frame-${f.key}`" aria-hidden="true">{{ initial }}</span><em v-if="!f.open" aria-hidden="true">🔒</em>
              <span class="sr-only">{{ f.text }}</span>
            </li>
          </ul>
          <p v-if="rewards" class="profile-rewards"><span aria-hidden="true">🎁</span> <b :style="{ color: TIER_COLORS[rewards.tier] }">{{ TIER_NAMES[rewards.tier] }}</b>가 되면 열려요: {{ rewards.items.join(', ') }}</p>
        </details>
      </template>
    </div>
  </section>
</template>
