<script setup>
import { onMounted, onUnmounted, ref, computed, watch } from 'vue';
import api from '../api';
import { visitorId } from '../track';
import LoungeChat from './LoungeChat.vue';
import { OPEN_DIRECT_EVENT } from './ProfilePopover.vue';
import { membershipHeaders } from '../membership';
import { useAccountToken } from '../hooks/useAccountToken';

const PRESENCE_EVERY = 60 * 1000;

// 헤더 오른쪽 채팅 버튼. 접속 인원은 헤더에 표시하지 않는다.
const count = ref(0);
const open = ref(false);
const unread = ref(false);
// 프로필 카드의 1:1 대화 버튼으로 연 상대({ nickname, at })
const directTarget = ref(null);
const onOpen = e => {
  if (!e.detail?.nickname) return;
  directTarget.value = { nickname: e.detail.nickname, at: Date.now() };
  open.value = true;
};

const token = useAccountToken();
const privateNotice = ref({ token: '', count: 0 });
const directUnread = computed(() => (privateNotice.value.token === token.value ? privateNotice.value.count : 0));

watch([token, open], ([now, isOpen], _old, onCleanup) => {
  if (!now) return;
  let active = true, pending = false;
  const check = async () => {
    if (document.hidden || pending) return;
    pending = true;
    try {
      const { data } = await api.get('/direct', { headers: membershipHeaders(), timeout: 20000 });
      if (active) privateNotice.value = { token: now, count: data.reduce((n, t) => n + t.unread + (t.friendship === 'received' ? 1 : 0), 0) };
    } catch { /* Retry after a temporary connection failure. */ }
    finally { pending = false; }
  };
  check();
  const timer = setInterval(check, isOpen ? 5000 : 15000);
  document.addEventListener('visibilitychange', check);
  onCleanup(() => { active = false; clearInterval(timer); document.removeEventListener('visibilitychange', check); });
}, { immediate: true });

// 화면을 보고 있는 동안만 1분마다 신호를 보낸다
const beat = () => {
  const id = visitorId();
  if (!id || document.hidden) return;
  api.post('/presence', { visitorId: id }, { timeout: 20000 })
    .then(res => { count.value = res.data?.count || 0; })
    .catch(() => {});
};
let timer;
onMounted(() => {
  window.addEventListener(OPEN_DIRECT_EVENT, onOpen);
  beat();
  timer = setInterval(beat, PRESENCE_EVERY);
  document.addEventListener('visibilitychange', beat);
});
onUnmounted(() => {
  window.removeEventListener(OPEN_DIRECT_EVENT, onOpen);
  clearInterval(timer);
  document.removeEventListener('visibilitychange', beat);
});
</script>

<template>
  <!-- 머리말에는 말풍선 아이콘만 둔다(진하게 칠한 버튼은 구독 하나만) -->
  <button type="button" :class="['study-count', { on: open }]" :aria-expanded="open" aria-label="채팅" title="채팅 열기" @click="open = !open">
    <svg class="study-count-icon" viewBox="0 0 24 24" width="19" height="19" aria-hidden="true">
      <path d="M4 12a8 7 0 1 1 3.4 5.7L4 19l1.1-3.3A6.6 6.6 0 0 1 4 12z" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round" />
    </svg>
    <span v-if="(unread || directUnread > 0) && !open" class="study-count-new" aria-label="새 채팅 또는 친구 요청" />
  </button>
  <!-- 헤더의 흐림 효과 안에서는 고정 위치가 헤더 기준이 되므로 body에 붙인다 -->
  <Teleport to="body">
    <LoungeChat :open="open" :online="count" :direct-unread="directUnread" :direct-target="directTarget"
      @close="open = false" @online="count = $event" @unread="unread = $event" />
  </Teleport>
</template>
