<script setup>
import { ref, watch } from 'vue';
import { RouterLink, useRoute } from 'vue-router';
import api from '../api';
import { hardcodedQuestions } from '../hardcodedData';
import Markdown from '../components/Markdown.vue';

const difficultyLabel = {
  BASIC: '기초',
  INTERMEDIATE: '중급',
  ADVANCED: '심화',
};

const route = useRoute();
const question = ref(null);
const showAnswer = ref(false);
const userAnswer = ref('');
const gradeResult = ref(null);
const grading = ref(false);
const loading = ref(true);

watch(() => route.params.id, id => {
  // 다른 화면으로 떠날 때는 주소 값이 비므로 다시 불러오지 않는다
  if (id === undefined) return;
  loading.value = true;
  showAnswer.value = false;
  userAnswer.value = '';
  gradeResult.value = null;
  api.get(`/questions/${id}`)
    .then(res => { question.value = res.data; })
    .catch(() => {
      const fallback = hardcodedQuestions.find(q => q.id === Number(id));
      question.value = fallback || null;
    })
    .finally(() => { loading.value = false; });
  api.post(`/questions/${id}/study`).catch(() => {});
}, { immediate: true });

const handleGrade = async () => {
  if (!userAnswer.value.trim()) return;
  grading.value = true;
  try {
    const res = await api.post(`/questions/${route.params.id}/grade`, { userAnswer: userAnswer.value });
    gradeResult.value = res.data;
  } catch (e) {
    console.error(e);
  } finally {
    grading.value = false;
  }
};
</script>

<template>
  <div v-if="loading" class="loading">
    <div class="loading-spinner" />
    불러오는 중...
  </div>

  <div v-else-if="!question" class="empty">
    <div class="empty-icon">❓</div>
    질문을 찾을 수 없습니다
  </div>

  <div v-else class="question-detail fade-in">
    <div class="page-header">
      <RouterLink :to="`/category/${question.categorySlug}`" class="back-link">
        ← {{ question.categoryName }}
      </RouterLink>
      <h1>{{ question.title }}</h1>
      <div class="question-meta" :style="{ marginTop: '4px' }">
        <span :class="`badge badge-${question.difficulty.toLowerCase()}`">
          {{ difficultyLabel[question.difficulty] || question.difficulty }}
        </span>
        <span v-if="question.studyCount > 0" class="badge badge-study">학습 {{ question.studyCount }}회</span>
      </div>
    </div>

    <div v-if="question.content" class="question-content">{{ question.content }}</div>

    <!-- Grading Section -->
    <div class="grading-section">
      <h2>답변 작성</h2>
      <textarea
        v-model="userAnswer"
        class="answer-input"
        placeholder="여기에 답변을 작성하세요..."
      />
      <button
        class="submit-btn"
        :disabled="grading || !userAnswer.trim()"
        @click="handleGrade"
      >
        {{ grading ? '채점 중...' : '채점하기' }}
      </button>

      <div v-if="gradeResult" :class="`grade-result grade-${gradeResult.grade}`">
        <div class="grade-score-wrapper">
          <div class="grade-score-circle">
            {{ gradeResult.grade }}
          </div>
          <div class="grade-points">{{ gradeResult.score }}점</div>
        </div>
        <div class="grade-feedback">{{ gradeResult.feedback }}</div>

        <div v-if="gradeResult.matchedKeywords?.length > 0" class="keywords-section">
          <div class="keywords-label">포함된 키워드</div>
          <div class="keywords">
            <span v-for="(k, i) in gradeResult.matchedKeywords" :key="i" class="keyword-matched">{{ k }}</span>
          </div>
        </div>
        <div v-if="gradeResult.missedKeywords?.length > 0" class="keywords-section" :style="{ marginTop: '14px' }">
          <div class="keywords-label">누락된 키워드</div>
          <div class="keywords">
            <span v-for="(k, i) in gradeResult.missedKeywords" :key="i" class="keyword-missed">{{ k }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Model Answer Section -->
    <div class="answer-section">
      <h2>모범답안</h2>
      <button class="toggle-btn" @click="showAnswer = !showAnswer">
        {{ showAnswer ? '모범답안 숨기기' : '모범답안 보기' }}
      </button>
      <Markdown v-if="showAnswer && question.answer" class="answer-box" :source="question.answer" />
    </div>
  </div>
</template>
