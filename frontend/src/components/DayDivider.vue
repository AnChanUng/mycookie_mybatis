<script setup>
import { dayLabel } from './chatFormat';

defineProps({ at: { type: String, default: '' } });
</script>

<template>
  <div class="chat-day" role="separator"><span>{{ dayLabel(at) }}</span></div>
</template>
