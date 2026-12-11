<script setup>
import { onMounted, onUnmounted, useTemplateRef } from 'vue';
import CookieIcon from './CookieIcon.vue';
import { tierFromName } from '../membership';

// PromotionAnnouncements 가 띄우는 승급 축하 화면
const CONFETTI = Array.from({ length: 96 }, (_, i) => ({
  left: `${(i * 37) % 100}%`, delay: `${(i % 16) * -0.27}s`,
  duration: `${3 + (i % 7) * 0.35}s`, color: ['#ffe28a', '#b9a0ff', '#7de3df', '#ff9dbb', '#ffffff'][i % 5],
}));

defineProps({ notice: { type: Object, required: true } });
// 원본의 dismiss 콜백 prop
const emit = defineEmits(['dismiss']);
const dismiss = () => emit('dismiss');

const close = useTemplateRef('close');
let timer = null;
let previousFocus = null;
let previousOverflow = '';
const keydown = event => {
  if (event.key === 'Escape') dismiss();
  if (event.key === 'Tab') { event.preventDefault(); close.value?.focus(); }
};
onMounted(() => {
  timer = setTimeout(dismiss, 12000);
  previousFocus = document.activeElement;
  previousOverflow = document.body.style.overflow;
  document.body.style.overflow = 'hidden';
  close.value?.focus();
  document.addEventListener('keydown', keydown);
});
onUnmounted(() => {
  clearTimeout(timer);
  document.body.style.overflow = previousOverflow;
  document.removeEventListener('keydown', keydown);
  if (previousFocus?.isConnected) previousFocus.focus?.();
});
</script>

<template>
  <div class="promotion-celebration" role="dialog" aria-modal="true" aria-labelledby="promotion-title" aria-describedby="promotion-description">
    <div class="promotion-confetti" aria-hidden="true"><i v-for="(piece, i) in CONFETTI" :key="i" :style="{ left: piece.left, '--delay': piece.delay, '--duration': piece.duration, '--piece': piece.color }" /></div>
    <div class="promotion-halo" aria-hidden="true" />
    <section class="promotion-stage">
      <div class="promotion-eyebrow">A NEW LEVEL UNLOCKED</div>
      <div class="promotion-medal" aria-hidden="true"><CookieIcon :tier="tierFromName(notice.tierName) || 'GOLD'" /></div>
      <h2 id="promotion-title">쿠키 티어 승급!</h2>
      <div class="promotion-tier">{{ notice.tierName }}</div>
      <p id="promotion-description"><strong>{{ notice.nickname }}</strong>님이 <strong>{{ notice.tierName }}</strong>로 승급했습니다!</p>
      <p class="promotion-cheer">차곡차곡 쌓은 실력, 드디어 빛나는 순간.<br>정말 축하합니다! 🎉</p>
      <button ref="close" type="button" class="promotion-dismiss" aria-label="승급 알림 닫기" @click="dismiss">멋져요! 계속 공부하기 <span aria-hidden="true">→</span></button>
      <small>12초 후 자동으로 닫혀요, Esc로 닫기</small>
    </section>
  </div>
</template>
