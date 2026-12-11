<script setup>
import { computed } from 'vue';
import '../styles/profile-frames.css';

// 고른 대표 아이콘(이모지)과 등급 테두리. 고른 게 없으면 아무것도 그리지 않는다(부르는 쪽이 지금 모습을 그대로 그린다)
const props = defineProps({
  look: { type: Object, default: null },
  size: { type: Number, default: 28 },
  label: { type: String, default: undefined },
});
const frame = computed(() => (props.look?.frame && props.look.frame !== 'none' ? ` frame-${props.look.frame}` : ''));
</script>

<template>
  <span v-if="look?.avatar" :class="`pf-avatar${size <= 30 ? ' pf-small' : ''}${frame}`" :style="{ '--pf-size': `${size}px` }"
    :role="label ? 'img' : undefined" :aria-label="label" :aria-hidden="label ? undefined : true">{{ look.avatar }}</span>
</template>
