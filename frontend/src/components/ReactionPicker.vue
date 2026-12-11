<script setup>
import { REACTIONS } from './chatFormat';

// 말풍선에 마우스를 올리면 뜨는 반응 고르기
defineEmits(['pick']);
</script>

<template>
  <div class="chat-picker" role="toolbar" aria-label="반응 달기">
    <button v-for="e in REACTIONS" :key="e" type="button" :aria-label="`${e} 반응`" @click="$emit('pick', e)">{{ e }}</button>
  </div>
</template>
