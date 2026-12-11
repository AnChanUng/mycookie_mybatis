<script setup>
import { RouterLink } from 'vue-router';
import '../styles/hub-list.css';

// 과목 연습처럼 다른 화면으로 가는 링크 묶음
// Vue: 원본 HubList.jsx의 HubLinks
defineProps({
  title: { type: String, default: '' },
  note: { type: String, default: '' },
  links: { type: Array, required: true },
});
</script>

<template>
  <section :aria-label="title">
    <div class="eh-group"><h2>{{ title }}</h2><span v-if="note">{{ note }}</span></div>
    <div class="eh-practice">
      <RouterLink v-for="p in links" :key="p.to" :to="p.to"><b>{{ p.title }}</b><span>{{ p.sub }}</span></RouterLink>
    </div>
  </section>
</template>
