<script setup>
import { computed } from 'vue';
import { tokenize } from '../codeTokens';
import CodeTokens from './CodeTokens.vue';

// 색을 입힌 코드 블록. 색은 화면 모드마다 index.css의 --code-* 변수가 정한다
const props = defineProps({
  code: { type: String, default: '' },
  className: { type: String, default: 'exam-code' },
});

const tokens = computed(() => tokenize(props.code));
</script>

<template><pre :class="className"><CodeTokens :tokens="tokens" /></pre></template>
