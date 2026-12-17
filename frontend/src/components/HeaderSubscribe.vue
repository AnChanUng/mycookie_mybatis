<script>
// 원본처럼 import { OPEN_SUBSCRIBE_EVENT } from './HeaderSubscribe.vue' 로도 쓸 수 있게 다시 내보낸다
export { RESEND_SECONDS, OPEN_SUBSCRIBE_EVENT } from './headerSubscribeConst';
</script>

<script setup>
import { onMounted, onUnmounted, ref, useTemplateRef, watch } from 'vue';
import { loadNewsletterEnabled } from '../newsletterStatus';
import { OPEN_SUBSCRIBE_EVENT as OPEN_EVENT } from './headerSubscribeConst';
import MailIcon from './MailIcon.vue';
import CloseIcon from './CloseIcon.vue';
import Flow from './Flow.vue';
import './HeaderSubscribe.css';

// 상단 오른쪽 [구독하기] 버튼. 누르면 화면 가운데 창이 뜨고, 위쪽 탭으로 구독과 구독 해지를 고른다.
// 두 흐름 모두 이메일 → 메일로 받은 6자리 번호 → 확인. 번호는 6자리를 넣어야만 확인되고, 60초가 지나야 다시 받을 수 있다.
// 해지도 번호를 받아야 해서 남의 구독을 끊을 수 없다. 저장하는 것은 이메일 주소와 신청, 확인 시각뿐이고 해지하면 바로 지운다
const enabled = ref(false);
const open = ref(false);
const mode = ref('subscribe'); // subscribe, cancel
const round = ref(0); // 창을 다시 열거나 탭을 바꾸면 처음부터
const trigger = useTemplateRef('trigger');

const start = next => { mode.value = next; round.value += 1; open.value = true; };
const close = () => { open.value = false; trigger.value?.focus?.(); };
const pick = next => { if (next !== mode.value) start(next); };

let alive = true;
const openPanel = () => start('subscribe');
onMounted(() => {
  loadNewsletterEnabled().then(value => {
    if (!alive) return;
    enabled.value = value;
    // 바로가기 모음(/links)의 "학습 메일 받기"는 /?subscribe=1로 온다. 메일이 켜져 있으면 구독 창을 열고 주소에서 표시를 지운다
    const url = new URL(window.location.href);
    if (!value || url.searchParams.get('subscribe') !== '1') return;
    url.searchParams.delete('subscribe');
    window.history.replaceState(window.history.state, '', url.pathname + url.search + url.hash);
    openPanel();
  });
  window.addEventListener(OPEN_EVENT, openPanel);
});
onUnmounted(() => {
  alive = false;
  window.removeEventListener(OPEN_EVENT, openPanel);
});

watch(open, (now, _old, onCleanup) => {
  if (!now) return;
  const onKey = event => {
    if (event.key === 'Escape') { close(); return; }
    if (event.key !== 'Tab') return;
    // 열린 창 안에서만 Tab 초점이 돌게 한다(aria-modal만으로는 배경으로 빠져나간다)
    const panel = document.getElementById('hs-panel');
    const items = panel ? [...panel.querySelectorAll('button, [href], input, select, textarea, [tabindex]:not([tabindex="-1"])')]
      .filter(el => !el.disabled && el.offsetParent !== null) : [];
    if (!items.length) return;
    const first = items[0];
    const last = items[items.length - 1];
    if (!panel.contains(document.activeElement)) { event.preventDefault(); first.focus(); }
    else if (event.shiftKey && document.activeElement === first) { event.preventDefault(); last.focus(); }
    else if (!event.shiftKey && document.activeElement === last) { event.preventDefault(); first.focus(); }
  };
  document.addEventListener('keydown', onKey);
  onCleanup(() => document.removeEventListener('keydown', onKey));
});
</script>

<template>
  <div v-if="enabled" class="hs">
    <button ref="trigger" type="button" class="hs-trigger" aria-haspopup="dialog" :aria-expanded="open" aria-controls="hs-panel"
      @click="open ? close() : start('subscribe')">구독하기</button>
    <Teleport to="body">
      <div v-if="open" class="hs-backdrop" @mousedown.self="close">
        <div id="hs-panel" class="hs-panel" role="dialog" aria-modal="true" aria-labelledby="hs-title">
          <div class="hs-top">
            <span class="hs-badge" aria-hidden="true"><MailIcon /></span>
            <div class="hs-tabs" role="tablist" aria-label="구독 메뉴">
              <button type="button" role="tab" :aria-selected="mode === 'subscribe'" :class="{ on: mode === 'subscribe' }" @click="pick('subscribe')">구독</button>
              <button type="button" role="tab" :aria-selected="mode === 'cancel'" :class="{ on: mode === 'cancel' }" @click="pick('cancel')">구독 해지</button>
            </div>
            <button type="button" class="hs-close" aria-label="닫기" @click="close"><CloseIcon /></button>
          </div>
          <Flow :key="`${mode}-${round}`" :kind="mode" @close="close" @switch="pick('subscribe')" />
        </div>
      </div>
    </Teleport>
  </div>
</template>
