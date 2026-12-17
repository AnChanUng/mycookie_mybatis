<script setup>
// 관리 권한 계정에만 보이는 글 삭제 단추. 늘 그려 두어 키보드와 터치로도 닿는다
defineProps({ nickname: String, busy: Boolean });
const emit = defineEmits(['delete']);
</script>

<template>
  <button type="button" class="chat-delete" :disabled="busy" :aria-label="`${nickname}님의 메시지 삭제`" title="메시지 삭제" @click="emit('delete')">
    <svg viewBox="0 0 24 24" width="14" height="14" aria-hidden="true">
      <path d="M4 7h16M9.5 7V4.5h5V7M6.5 7l1 12.5h9l1-12.5M10 11v5.5M14 11v5.5" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" />
    </svg>
  </button>
</template>
