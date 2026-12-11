<script setup>
import { computed, ref, watch } from 'vue';
import { RouterLink, useRoute } from 'vue-router';
import api from '../api';
import { hardcodedCategories, hardcodedQuestions } from '../hardcodedData';

const difficultyLabel = {
  BASIC: '기초',
  INTERMEDIATE: '중급',
  ADVANCED: '심화',
};
const LEVELS = ['BASIC', 'INTERMEDIATE', 'ADVANCED'];

const route = useRoute();
const questions = ref([]);
const category = ref(null);
const loadedSlug = ref(null);
const loading = computed(() => loadedSlug.value !== route.params.slug);
const filter = ref('ALL');

watch(() => route.params.slug, slug => {
  // 다른 화면으로 떠날 때는 주소 값이 비므로 다시 불러오지 않는다
  if (slug === undefined) return;
  Promise.all([
    api.get(`/categories/${slug}`),
    api.get(`/questions/category/${slug}`),
  ])
    .then(([catRes, qRes]) => {
      category.value = catRes.data || hardcodedCategories.find(c => c.slug === slug);
      questions.value = qRes.data?.length ? qRes.data : hardcodedQuestions.filter(q => q.categorySlug === slug);
    })
    .catch(() => {
      category.value = hardcodedCategories.find(c => c.slug === slug) || null;
      questions.value = hardcodedQuestions.filter(q => q.categorySlug === slug);
    })
    .finally(() => { loadedSlug.value = slug; });
}, { immediate: true });

const filtered = computed(() => (filter.value === 'ALL'
  ? questions.value
  : questions.value.filter(q => q.difficulty === filter.value)));

const diffCounts = computed(() => questions.value.reduce((acc, q) => {
  acc[q.difficulty] = (acc[q.difficulty] || 0) + 1;
  return acc;
}, {}));
// 문제가 있는 난이도만 고르기 버튼으로 보여 준다
const shownLevels = computed(() => LEVELS.filter(d => diffCounts.value[d]));
</script>

<template>
  <div v-if="loading" class="loading">
    <div class="loading-spinner" />
    불러오는 중...
  </div>

  <div v-else class="fade-in">
    <div class="page-header">
      <RouterLink to="/major" class="back-link">← 전공필기</RouterLink>
      <template v-if="category">
        <h1>{{ category.iconEmoji }} {{ category.name }}</h1>
        <p>{{ category.description }}</p>
      </template>
    </div>

    <div class="filter-row">
      <button
        :class="`filter-chip ${filter === 'ALL' ? 'active' : ''}`"
        @click="filter = 'ALL'"
      >
        전체 {{ questions.length }}
      </button>
      <button
        v-for="d in shownLevels"
        :key="d"
        :class="`filter-chip ${filter === d ? 'active' : ''}`"
        @click="filter = d"
      >
        {{ difficultyLabel[d] }} {{ diffCounts[d] }}
      </button>
    </div>

    <div v-if="filtered.length === 0" class="empty">
      <div class="empty-icon">📋</div>
      아직 질문이 없습니다
    </div>
    <div v-else class="question-list">
      <RouterLink v-for="(q, idx) in filtered" :key="q.id" :to="`/question/${q.id}`" class="question-item">
        <div class="question-number">{{ idx + 1 }}</div>
        <div class="question-item-body">
          <h3>{{ q.title }}</h3>
          <div class="question-meta">
            <span :class="`badge badge-${q.difficulty.toLowerCase()}`">
              {{ difficultyLabel[q.difficulty] || q.difficulty }}
            </span>
            <span v-if="q.studyCount > 0" class="badge badge-study">
              학습 {{ q.studyCount }}회
            </span>
            <span v-if="q.bookmarked" class="badge badge-bookmark">북마크</span>
          </div>
        </div>
        <span class="question-item-arrow">›</span>
      </RouterLink>
    </div>
  </div>
</template>
