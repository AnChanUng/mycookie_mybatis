<script setup>
import { computed } from 'vue';
import { RouterLink } from 'vue-router';
import { CHANGELOG } from '../data/changelog';
import { addToShelf } from '../techBlogShelf';
import { usePosts } from './homeReadsPosts';
import './HomeReads.css';

/** 히어로 아래 흐르는 소식 띠: 새 기술블로그 글과 최근 패치노트. 마우스를 올리면 멈춘다 */
// Vue: 원본 HomeReads.jsx가 함께 export 하던 컴포넌트를 따로 뺐다.
// 띠가 끊기지 않게 같은 줄을 두 번 그린다(둘째 줄은 읽기 도구와 Tab 이동에서 뺀다)
const dotDate = iso => { const d = new Date(iso); return Number.isNaN(d.getTime()) ? '' : `${String(d.getMonth() + 1).padStart(2, '0')}.${String(d.getDate()).padStart(2, '0')}`; };

const posts = usePosts();
const entries = computed(() => {
  if (!posts.value) return [];
  const latest = CHANGELOG[0]?.months?.[0];
  return [
    ...(latest ? [{ key: 'patch', label: '소식', text: `${latest.version} ${latest.title}`, to: '/changelog' }] : []),
    ...posts.value.slice(0, 7).map(p => ({ key: p.url, label: dotDate(p.publishedAt), text: `${p.company}, ${p.title}`, href: p.url, post: p })),
  ];
});
</script>

<template>
  <div v-if="!posts" class="rd-ticker rd-ticker--empty" aria-hidden="true" />
  <div v-else-if="entries.length >= 2" class="rd-ticker" role="region" aria-label="새 소식">
    <div class="rd-track">
      <template v-for="e in entries" :key="e.key">
        <RouterLink v-if="e.to" :to="e.to" class="rd-tick"><em>{{ e.label }}</em>{{ e.text }}</RouterLink>
        <a v-else :href="e.href" target="_blank" rel="noopener noreferrer" class="rd-tick" @click="addToShelf('read', e.post)"><em>{{ e.label }}</em>{{ e.text }}</a>
      </template>
      <span class="rd-copy" aria-hidden="true">
        <template v-for="e in entries" :key="`c${e.key}`">
          <RouterLink v-if="e.to" :to="e.to" class="rd-tick" tabindex="-1"><em>{{ e.label }}</em>{{ e.text }}</RouterLink>
          <a v-else :href="e.href" target="_blank" rel="noopener noreferrer" class="rd-tick" tabindex="-1" @click="addToShelf('read', e.post)"><em>{{ e.label }}</em>{{ e.text }}</a>
        </template>
      </span>
    </div>
  </div>
</template>
