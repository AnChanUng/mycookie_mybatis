<script setup>
import { computed } from 'vue';

// 인적성 어휘 문제처럼 "밑줄 친 말"을 묻는 문항은 본문에 <u>…</u>로 표시해 둔다. 그 부분만 밑줄로 그린다
const props = defineProps({
  text: { type: String, default: undefined },
});

const parts = computed(() => (props.text && props.text.includes('<u>') ? props.text.split(/<u>(.*?)<\/u>/g) : null));
</script>

<template><template v-if="parts"><template v-for="(part, i) in parts" :key="i"><u v-if="i % 2">{{ part }}</u><template v-else>{{ part }}</template></template></template><template v-else>{{ text ?? '' }}</template></template>
