<script setup>
import { RouterLink } from 'vue-router';

// 노트 결과 한 줄. 누르면 화면 안 그 문답으로 간다
defineProps({ item: { type: Object, required: true } });
const KIND_LABEL = { note: '전공노트', web: '웹노트' };
</script>

<template>
  <RouterLink class="sr-card" :to="item.url">
    <span class="sr-kind" :data-kind="item.kind">{{ KIND_LABEL[item.kind] }}</span>
    <span v-if="item.match === 'meaning'" class="sr-meaning">뜻이 비슷함</span>
    <b class="sr-title">{{ item.title }}</b>
    <span v-if="item.snippet" class="sr-snippet">{{ item.snippet }}</span>
    <span class="sr-go" aria-hidden="true">→</span>
  </RouterLink>
</template>
