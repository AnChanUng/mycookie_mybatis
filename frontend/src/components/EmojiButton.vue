<script setup>
import { ref, useTemplateRef, watch } from 'vue';

// 입력창 옆 이모지 버튼. 고른 이모지를 글에 넣는다
defineProps({ disabled: { type: Boolean, default: false } });
const emit = defineEmits(['pick']);

const QUICK_EMOJI = ['😀', '😂', '🥹', '😍', '🤔', '😭', '😎', '🙌', '👍', '👏', '🙏', '🔥', '🎉', '💯', '☕', '📚', '💪', '✨', '❤️', '👋'];

const open = ref(false);
const box = useTemplateRef('box');

// 열려 있는 동안만 바깥 누름을 듣는다. 닫히거나 컴포넌트가 사라지면 해제한다
watch(open, (isOpen, _, onCleanup) => {
  if (!isOpen) return;
  const close = e => { if (!box.value?.contains(e.target)) open.value = false; };
  document.addEventListener('mousedown', close);
  onCleanup(() => document.removeEventListener('mousedown', close));
});

function pick(e) {
  emit('pick', e);
  open.value = false;
}
</script>

<template>
  <span ref="box" class="chat-emoji">
    <button type="button" class="chat-icon-btn" :disabled="disabled" aria-label="이모지 넣기" :aria-expanded="open"
      @click="open = !open">😊</button>
    <div v-if="open" class="chat-emoji-grid" role="dialog" aria-label="이모지">
      <button v-for="e in QUICK_EMOJI" :key="e" type="button" @click="pick(e)">{{ e }}</button>
    </div>
  </span>
</template>
