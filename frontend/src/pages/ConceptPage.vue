<script setup>
import { useRoute } from 'vue-router';
import Concept from './Concept.vue';

// 학습 메일의 개념 링크(/concepts/:slug)로 들어오는 화면. 메일에는 한 줄 정리만 넣고,
// 자세한 설명 · 심화 학습 질문 · 근거가 되는 공식 문서는 여기서 보여 준다(내용은 서버 DB에서 내려온다)
const route = useRoute();
</script>

<template>
  <Concept :key="route.params.slug" :slug="route.params.slug" />
</template>
