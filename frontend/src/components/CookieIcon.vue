<script setup>
import { computed } from 'vue';

const COLORS = {
  BRONZE: ['#d9a06b', '#92532d', '#704028'],
  SILVER: ['#e0e6ec', '#8293a6', '#627488'],
  GOLD: ['#ffda78', '#c18a25', '#93601d'],
  DIAMOND: ['#b5efff', '#2895c3', '#167394'],
  RUBY: ['#ffb0bf', '#ce355e', '#962246'],
};
// 등급 색 쿠키 그림 하나. 등급 배지, 순위 메달, 승급 알림이 같이 쓴다
// (원본은 TierBadge.jsx 안의 CookieIcon. TierBadge.vue 에서도 같은 이름으로 다시 내보낸다)
const props = defineProps({ tier: { type: String, default: '' } });
const colors = computed(() => COLORS[props.tier] || COLORS.BRONZE);
</script>

<template>
  <svg viewBox="0 0 40 40" aria-hidden="true" focusable="false">
    <path d="M20 3 25 4 29 6 33 9 35 14 37 19 36 24 33 29 29 33 24 35 19 36 14 35 9 32 6 28 4 23 3 18 5 13 8 8 13 5Z" :fill="colors[0]" :stroke="colors[1]" stroke-width="2.4" stroke-linejoin="round" />
    <path d="M10 12Q17 5 26 9" fill="none" stroke="#fff" stroke-width="2" stroke-linecap="round" opacity=".65" />
    <g :fill="colors[2]"><path d="m12 12 4 1-1 5-5-1Z" /><path d="m25 12 4 2-2 4-4-2Z" /><path d="m17 22 4-2 3 4-4 3Z" /><circle cx="10" cy="25" r="2.3" /><circle cx="28" cy="26" r="2.4" /><circle cx="18" cy="31" r="1.5" /></g>
    <path v-if="tier === 'DIAMOND' || tier === 'RUBY'" d="m29 1 3 4-3 5-3-5Z" :fill="tier === 'RUBY' ? '#ef3167' : '#37cdf5'" stroke="white" stroke-width="1.3" />
  </svg>
</template>
