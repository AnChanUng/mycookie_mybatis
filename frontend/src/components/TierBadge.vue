<script>
// 원본처럼 import TierBadge, { CookieIcon } from './TierBadge.vue' 로도 쓸 수 있게 다시 내보낸다
export { default as CookieIcon } from './CookieIcon.vue';
</script>

<script setup>
import { computed } from 'vue';
import { TIER_NAMES } from '../membership';
import CookieIcon from './CookieIcon.vue';
import './TierBadge.css';

const ROMAN = ['', 'Ⅰ', 'Ⅱ', 'Ⅲ', 'Ⅳ', 'Ⅴ'];
const props = defineProps({
  tier: { type: String, default: '' },
  division: { type: null, default: 5 },
});
// 1~5 정수가 아니면 5로 본다
const level = computed(() => (Number.isInteger(props.division) && props.division >= 1 && props.division <= 5 ? props.division : 5));
const label = computed(() => `${TIER_NAMES[props.tier]} ${ROMAN[level.value]}`);
</script>

<template>
  <span v-if="TIER_NAMES[tier]" :class="`tier-badge tier-${tier.toLowerCase()}`" :aria-label="`등급 ${label}`" :title="label">
    <CookieIcon :tier="tier" />
    <span class="cookie-division" aria-hidden="true">{{ level }}</span>
  </span>
</template>
