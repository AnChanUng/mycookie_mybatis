<script setup>
// 색을 입힌 조각들을 그린다. 줄 번호를 붙이는 화면은 줄마다 이 컴포넌트를 쓴다
// (원본 Code.jsx 의 CodeTokens. Vue에서는 컴포넌트마다 파일을 나눈다)
// <pre> 안에서 쓰이므로 조각 사이에 공백이 끼지 않게 템플릿을 한 줄로 둔다
defineProps({
  tokens: { type: Array, required: true },
});
</script>

<template><template v-for="(t, i) in tokens" :key="i"><span v-if="t.cls" :class="`tk-${t.cls}`">{{ t.text }}</span><template v-else>{{ t.text }}</template></template></template>
