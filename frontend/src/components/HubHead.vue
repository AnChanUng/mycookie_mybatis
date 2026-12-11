<script setup>
import { RouterLink } from 'vue-router';
import '../styles/hub-list.css';

// 메뉴 첫 화면(전공필기, 웹 개발, AI, 인적성)이 함께 쓰는 목록.
// 줄마다 버튼 한 번으로 시험이 바로 열리게 하고, 영역 고르기와 오답은 문제집 화면으로 넘기는 작은 링크로 둔다
// Vue: 원본 HubList.jsx의 HubHead. 나머지는 HubSection.vue, HubLinks.vue, HubNote.vue(안쪽 줄은 Row.vue, Act.vue)
defineProps({
  title: { type: String, default: '' },
  lede: { type: String, default: '' },
  stats: { type: Array, default: null },
  back: { type: Object, default: null },
});
</script>

<template>
  <header class="eh-head">
    <div>
      <RouterLink v-if="back" :to="back.to" class="back-link">← {{ back.label }}</RouterLink>
      <h1>{{ title }}</h1>
      <p v-if="lede">{{ lede }}</p>
    </div>
    <ul v-if="stats?.length > 0" class="eh-stats" aria-label="요약">
      <li v-for="s in stats" :key="s.label"><b>{{ s.value }}</b><small>{{ s.label }}</small></li>
    </ul>
  </header>
</template>
