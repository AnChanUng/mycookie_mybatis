<script setup>
import { computed } from 'vue';
import { RouterLink } from 'vue-router';

// 대결 초대 글에 든 /duel/방번호 는 누르면 바로 들어가는 참가 버튼으로 보여 준다
const props = defineProps({ text: { type: String, default: '' } });
const m = computed(() => props.text.match(/^(.*?)\s*\/duel\/([A-Za-z0-9]{6})\b(.*)$/s));
</script>

<template>
  <template v-if="m">{{ m[1] }} <RouterLink :to="`/duel/${m[2].toUpperCase()}`" class="lounge-join">참가하기 →</RouterLink>{{ m[3] }}</template>
  <template v-else>{{ text }}</template>
</template>
