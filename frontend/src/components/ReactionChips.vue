<script setup>
// 말풍선 아래 반응. 내가 누른 반응은 색으로 표시한다
defineProps({ items: { type: Array, default: null } });
defineEmits(['toggle']);
</script>

<template>
  <div v-if="items?.length" class="chat-reactions">
    <button v-for="r in items" :key="r.emoji" type="button" :class="`chat-reaction${r.mine ? ' mine' : ''}`"
      :aria-pressed="!!r.mine" :aria-label="`${r.emoji} 반응 ${r.count}개`" @click="$emit('toggle', r.emoji)">
      <span>{{ r.emoji }}</span><b>{{ r.count }}</b>
    </button>
  </div>
</template>
