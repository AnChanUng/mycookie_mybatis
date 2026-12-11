<script>
import api from '../api';
import { OPEN_DIRECT_EVENT } from './ProfilePopover.js';

// 원본처럼 이 파일에서도 꺼내 쓸 수 있게 다시 내보낸다(import { OPEN_DIRECT_EVENT } from './ProfilePopover.vue')
export { OPEN_DIRECT_EVENT };

// 여러 카드가 같이 쓰는 값(컴포넌트마다 새로 만들지 않는다)
const CARD_WIDTH = 300;
const cache = new Map(); // 닉네임 → { data | null(계정 아님), at }
const KEEP_MS = 60 * 1000;

async function loadCard(nickname) {
  const hit = cache.get(nickname);
  if (hit && Date.now() - hit.at < KEEP_MS) return hit.data;
  try {
    const { data } = await api.get(`/profiles/public/${encodeURIComponent(nickname)}`, { timeout: 15000 });
    cache.set(nickname, { data, at: Date.now() });
    return data;
  } catch (error) {
    if (error?.response?.status === 404) { cache.set(nickname, { data: null, at: Date.now() }); return null; }
    throw error;
  }
}
</script>

<script setup>
import { computed, nextTick, onMounted, onUnmounted, ref, useTemplateRef, watch } from 'vue';
import { RouterLink } from 'vue-router';
import { account } from '../sync';
import { membershipHeaders } from '../membership';
import { PROFILE_INTERESTS, PROFILE_THEMES, SHOP_AVATAR_RARITY, rarityClass } from '../data/profileOptions';
import TierBadge from './TierBadge.vue';
import '../styles/profile-frames.css';
import './ProfilePopover.css';

// 채팅 · 순위에서 닉네임을 누르면 뜨는 작은 프로필 카드.
// 아이콘 · 등급 · 한 줄 소개 · 관심 분야를 보여 주고, 로그인했으면 친구 요청 · 1:1 대화로 바로 이어 준다(목표는 보이지 않는다)
// returnFocus: 카드를 연 이름 버튼(DOM 요소). 원본은 React ref 객체를 받았다. onClose 는 @close 이벤트
const props = defineProps({
  nickname: { type: String, required: true },
  anchor: { type: Object, required: true },
  returnFocus: { type: Object, default: null },
});
const emit = defineEmits(['close']);

const labelOf = key => PROFILE_INTERESTS.find(i => i.key === key)?.label || key;
const config = () => ({ headers: membershipHeaders(), timeout: 15000 });

const state = ref({ loading: true, data: null, error: false });
const relation = ref(null); // { friendship, threadId }
const busy = ref(false);
const note = ref('');
const box = useTemplateRef('box');
const pos = ref({ top: props.anchor.bottom + 8, left: props.anchor.left });
const me = account();
const isMe = computed(() => !!me && me.nickname === props.nickname);

// 친구 관계(로그인했고, 계정인 다른 사람일 때만)
async function loadRelation() {
  if (!account() || isMe.value) return;
  try {
    const { data } = await api.post('/direct/members', { nicknames: [props.nickname] }, config());
    relation.value = Array.isArray(data) && data[0] ? data[0] : null;
  } catch { /* 관계를 못 불러와도 카드는 보여 준다 */ }
}

watch(() => props.nickname, (nickname, _old, onCleanup) => {
  let alive = true;
  loadCard(nickname).then(data => { if (alive) state.value = { loading: false, data, error: false }; })
    .catch(() => { if (alive) state.value = { loading: false, data: null, error: true }; });
  onCleanup(() => { alive = false; });
}, { immediate: true });
watch(() => state.value.data, data => { if (data) loadRelation(); });

// 화면 밖으로 나가지 않게 자리를 잡는다. 아래가 모자라면 위로 띄운다
function place() {
  const anchor = props.anchor;
  const h = box.value?.offsetHeight || 260;
  const left = Math.min(Math.max(8, anchor.left), window.innerWidth - CARD_WIDTH - 8);
  const below = anchor.bottom + 8;
  const top = below + h > window.innerHeight - 8 ? Math.max(8, anchor.top - h - 8) : below;
  if (pos.value.top !== top || pos.value.left !== left) pos.value = { top, left };
}
// 내용이 바뀌어 높이가 달라지면 그린 뒤에 다시 잰다(useLayoutEffect 자리)
watch([() => props.anchor, state, relation, note], () => nextTick(place), { flush: 'post' });

// 바깥을 누르거나 Esc, 스크롤하면 닫는다
const close = () => emit('close');
// 이름 버튼을 다시 누른 건 버튼이 직접 닫으므로 여기서는 건너뛴다
const onDown = e => { if (!box.value?.contains(e.target) && !props.returnFocus?.contains(e.target)) close(); };
const onKey = e => { if (e.key === 'Escape') { close(); props.returnFocus?.focus(); } };
onMounted(() => {
  place();
  document.addEventListener('mousedown', onDown);
  document.addEventListener('keydown', onKey);
  window.addEventListener('resize', close);
  window.addEventListener('scroll', close, true);
});
onUnmounted(() => {
  document.removeEventListener('mousedown', onDown); document.removeEventListener('keydown', onKey);
  window.removeEventListener('resize', close); window.removeEventListener('scroll', close, true);
});

async function requestFriend() {
  busy.value = true; note.value = '';
  try {
    let threadId = relation.value?.threadId;
    if (!threadId) threadId = (await api.post('/direct', { nickname: props.nickname }, config())).data.id;
    const action = relation.value?.friendship === 'received' ? 'accept' : 'request';
    await api.post(`/direct/${threadId}/friend`, { action }, config());
    note.value = action === 'accept' ? '이제 친구예요!' : '친구 요청을 보냈어요.';
    await loadRelation();
  } catch (error) {
    note.value = error?.response?.data?.error || '처리하지 못했어요. 잠시 후 다시 시도해 주세요.';
  } finally { busy.value = false; }
}
function openDirect() {
  window.dispatchEvent(new CustomEvent(OPEN_DIRECT_EVENT, { detail: { nickname: props.nickname } }));
  close();
}

const d = computed(() => state.value.data);
const theme = computed(() => PROFILE_THEMES.find(t => t.key === d.value?.theme) || PROFILE_THEMES[0]);
const initial = computed(() => [...(props.nickname || '?')][0]);
const frame = computed(() => (d.value?.frame ? ` frame-${d.value.frame}` : ''));
const friendLabel = computed(() => ({ none: '친구 요청', sent: '요청 보냄', received: '친구 수락', friends: '친구 ✓' }[relation.value?.friendship || 'none']));
const boxStyle = computed(() => ({
  top: `${pos.value.top}px`, left: `${pos.value.left}px`, width: `${CARD_WIDTH}px`,
  '--profile-accent': theme.value.color,
  ...(theme.value.gradient && { '--profile-gradient': theme.value.gradient }),
}));
const avatarClass = computed(() => `profile-pop-avatar${d.value?.avatar ? ' emoji' : ''}${frame.value}${SHOP_AVATAR_RARITY[d.value?.avatar] ? ` avatar-${rarityClass(SHOP_AVATAR_RARITY[d.value?.avatar])}` : ''}`);
</script>

<template>
  <div ref="box" class="profile-pop" role="dialog" :aria-label="`${nickname} 프로필`" :style="boxStyle" :data-rarity="rarityClass(theme.rarity) || undefined">
    <div class="profile-pop-banner" aria-hidden="true" />
    <div class="profile-pop-body">
      <div class="profile-pop-head">
        <span :class="avatarClass" aria-hidden="true">{{ d?.avatar || initial }}</span>
        <span v-if="d" class="profile-pop-tier" :title="d.tierName"><TierBadge :tier="d.tier" :division="d.division" /></span>
      </div>
      <strong class="profile-pop-name">{{ nickname }}</strong>
      <p v-if="state.loading" class="profile-pop-muted">불러오는 중…</p>
      <p v-else-if="state.error" class="profile-pop-muted">프로필을 불러오지 못했어요.</p>
      <p v-else-if="!d" class="profile-pop-muted">로그인하지 않은 방문자예요.</p>
      <template v-else>
        <p class="profile-pop-meta"><b>{{ d.tierName }}</b>, 누적 {{ Number(d.solvedCount || 0).toLocaleString() }}문제</p>
        <p v-if="d.bio" class="profile-pop-bio">{{ d.bio }}</p>
        <ul v-if="d.interests?.length > 0" class="profile-pop-tags" aria-label="관심 분야"><li v-for="k in d.interests" :key="k">#{{ labelOf(k) }}</li></ul>
        <div class="profile-pop-actions">
          <RouterLink v-if="isMe" to="/account" class="profile-pop-btn primary" @click="close">내 프로필 꾸미기</RouterLink>
          <RouterLink v-else-if="!me" to="/account" class="profile-pop-btn primary" @click="close">로그인하고 친구 맺기</RouterLink>
          <template v-else>
            <button type="button" class="profile-pop-btn primary" :disabled="busy || relation?.friendship === 'sent' || relation?.friendship === 'friends'" @click="requestFriend">{{ friendLabel }}</button>
            <button type="button" class="profile-pop-btn" :disabled="busy" @click="openDirect">1:1 대화</button>
          </template>
        </div>
        <p v-if="note" class="profile-pop-note" role="status">{{ note }}</p>
      </template>
    </div>
  </div>
</template>
