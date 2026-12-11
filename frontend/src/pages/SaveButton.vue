<script setup>
import BookmarkIcon from './BookmarkIcon.vue';

// 나중에 읽기 책갈피 버튼. 원본의 onClick 은 click 이벤트로 알린다
defineProps({ saved: Boolean });
const emit = defineEmits(['click']);
</script>

<template>
  <button type="button" :class="['tb-save', { on: saved }]" :aria-pressed="saved" @click="emit('click')"
    :aria-label="saved ? '나중에 읽기에서 빼기' : '나중에 읽기에 담기'" :title="saved ? '나중에 읽기에서 빼기' : '나중에 읽기'">
    <BookmarkIcon :filled="saved" />
  </button>
</template>
