<script setup>
import { RouterLink } from 'vue-router';

// 학습 메일 "오늘 주제 5문제"에서 마지막에 틀린 문제. 같은 문제를 다시 맞히면 목록에서 빠진다
defineProps({ rows: { type: Array, required: true } });
const MARKS = ['①', '②', '③', '④'];
</script>

<template>
  <div class="section-title">학습 메일 연습 오답 ({{ rows.length }}문제)</div>
  <p class="exam-lede">학습 메일의 오늘의 문제와 "5문제 더 풀기"에서 틀린 문제입니다. 다시 풀어 맞히면 이 목록에서 빠집니다.</p>
  <div class="weak-daily">
    <template v-for="r in rows" :key="r.id">
    <!-- 다른 기기에서 틀린 문제: 이 브라우저에는 본문이 없어 제목과 다시 풀기만 보여 준다 -->
    <details v-if="!r.question" class="weak-daily-item">
      <summary>{{ r.title }} <small>{{ r.theme }}</small></summary>
      <p>다른 기기에서 푼 문제라 이 기기에는 문제 내용이 없어요. 다시 풀면 여기에서도 볼 수 있어요.</p>
      <RouterLink class="exam-btn sm" :to="`/daily/${r.day}`">이 주제 다시 풀기</RouterLink>
    </details>
    <details v-else class="weak-daily-item">
      <summary>{{ r.question.title }} <small>{{ r.theme }}</small></summary>
      <pre v-if="r.question.code" class="daily-code"><code>{{ r.question.code }}</code></pre>
      <p>{{ r.question.prompt }}</p>
      <p><b>정답 {{ MARKS[r.question.answer] }}</b> {{ r.question.options[r.question.answer] }}</p>
      <p v-for="(line, i) in r.question.explanation" :key="i">{{ line }}</p>
      <RouterLink class="exam-btn sm" :to="`/daily/${r.day}`">이 주제 다시 풀기</RouterLink>
    </details>
    </template>
  </div>
</template>
