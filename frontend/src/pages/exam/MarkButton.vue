<script setup>
// 원본의 onClick prop 은 click 이벤트로 바꿨다(@click)
defineProps({
  on: { type: Boolean, default: false },
});
const emit = defineEmits(['click']);
</script>

<template>
  <button type="button" :class="`exam-mark ${on ? 'on' : ''}`" :title="on ? '북마크 해제' : '북마크 (나중에 다시 보기)'" :aria-pressed="on" @click="emit('click')">
    {{ on ? '★' : '☆' }}<span>{{ on ? '북마크됨' : '북마크' }}</span>
  </button>
</template>
