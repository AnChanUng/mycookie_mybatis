<script setup>
import { computed } from 'vue';
import { TOPICS } from '../data/topicBank';
import QuestionExplanation from '../components/QuestionExplanation.vue';

// 학습 코치의 문제 풀이 칸(원본 StudyCoachPage.jsx 의 Practice). onAnswer(q, choice) → answer 이벤트
const BY_ID = new Map(TOPICS.questions.map(q => [q.id, q]));
const props = defineProps({ task: { type: Object, required: true } });
const emit = defineEmits(['answer']);
const rows = computed(() => props.task.ids.map(id => ({ id, q: BY_ID.get(id), result: props.task.answers.find(a => a.id === id) })));
const optionClass = (row, choice) => (row.result && choice === row.q.a ? 'correct' : row.result?.choice === choice ? 'incorrect' : '');
</script>

<template>
  <div class="coach-practice">
    <template v-for="(row, index) in rows" :key="row.id">
      <p v-if="!row.q">문제가 변경되었습니다. 계획을 다시 만들어 주세요.</p>
      <article v-else>
        <h3>{{ index + 1 }}. {{ row.q.q }}</h3>
        <pre v-if="row.q.code">{{ row.q.code }}</pre>
        <p v-if="row.q.ctx" class="coach-answer">{{ row.q.ctx }}</p>
        <div class="coach-options">
          <button v-for="(option, choice) in row.q.o" :key="choice" :disabled="!!row.result" :class="optionClass(row, choice)" @click="emit('answer', row.q, choice)">{{ choice + 1 }}. {{ option }}</button>
        </div>
        <div v-if="row.result" role="status"><strong>{{ row.result.ok ? '정답입니다.' : `오답입니다. 정답은 ${row.q.a + 1}번입니다.` }}</strong><p class="coach-answer">{{ row.q.e }}</p><QuestionExplanation :q="row.q" /></div>
      </article>
    </template>
  </div>
</template>
