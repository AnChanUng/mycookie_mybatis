<script setup>
import { computed, onMounted, onUnmounted, ref, shallowRef } from 'vue';
import { RouterLink } from 'vue-router';
import api from '../api';
import { membershipHeaders, refreshMembership } from '../membership';
import Code from '../components/Code.vue';

// PromotionExamPage 의 승급 시험 본문
const GROUPS = { os: '운영체제', net: '네트워크', db: '데이터베이스', arch: '컴퓨터구조', c: 'C', java: 'Java', python: 'Python' };

// identity 는 이 컴포넌트가 사는 동안 바뀌지 않는다(부모가 :key 로 새로 만든다)
const props = defineProps({ identity: { type: String, required: true } });
const storageKey = `promotion-exam:${props.identity}`;
const paper = shallowRef(null);
const answers = shallowRef({});
const result = shallowRef(null);
const busy = ref(false);
const loading = ref(true);
const error = ref('');
let lock = false;
const config = () => ({ headers: membershipHeaders(), timeout: 90000 });

let active = true;
onMounted(() => {
  let saved;
  try { saved = JSON.parse(localStorage.getItem(storageKey)); } catch { /* No valid saved attempt. */ }
  if (!saved?.id) { loading.value = false; return; }
  api.get(`/promotion-exams/${saved.id}`, { headers: membershipHeaders(), timeout: 90000 })
    .then(({ data }) => {
      if (!active) return;
      paper.value = data;
      answers.value = data.result ? Object.fromEntries(data.result.review.map(r => [r.id, r.selected])) : saved.answers || {};
      result.value = data.result;
    })
    .catch(err => {
      if (!active) return;
      if ([401, 404].includes(err?.response?.status)) localStorage.removeItem(storageKey);
      else error.value = '진행 중인 시험을 불러오지 못했습니다. 새로고침해 주세요.';
    }).finally(() => { if (active) loading.value = false; });
});
onUnmounted(() => { active = false; });

const remember = (id, next) => { try { localStorage.setItem(storageKey, JSON.stringify({ id, answers: next })); } catch { /* The server still retains this attempt. */ } };
async function start() {
  if (lock) return;
  lock = true; busy.value = true; error.value = '';
  try {
    const { data } = await api.post('/promotion-exams', {}, config());
    paper.value = data; answers.value = {}; result.value = null; remember(data.id, {});
  } catch { error.value = '시험을 시작하지 못했습니다. 잠시 후 다시 시도해 주세요.'; }
  finally { lock = false; busy.value = false; }
}
async function submit() {
  if (lock) return;
  lock = true; busy.value = true; error.value = '';
  try {
    const { data } = await api.post(`/promotion-exams/${paper.value.id}/submit`, { answers: answers.value }, config());
    result.value = data; refreshMembership();
  } catch { error.value = '제출하지 못했습니다. 답안은 유지됩니다. 다시 제출해 주세요.'; }
  finally { lock = false; busy.value = false; }
}
const select = (q, index) => {
  const next = { ...answers.value, [q.id]: index };
  answers.value = next; remember(paper.value.id, next);
};
const answered = computed(() => paper.value?.questions.filter(q => Number.isInteger(answers.value[q.id])).length || 0);
const reviewOf = (q) => result.value?.review.find(r => r.id === q.id);
const resultText = computed(() => {
  const r = result.value;
  if (!r) return '';
  return r.promoted ? `${r.tierName} 승급 완료!` : r.passed ? '합격! 현재 최고 등급입니다.' : '95점 미만입니다. 오답을 확인하고 다시 도전해 보세요.';
});
</script>

<template>
  <div class="promotion-exam fade-in">
    <header class="page-header"><RouterLink class="back-link" to="/">← 홈으로</RouterLink><h1>시험</h1>
      <p>운영체제, 네트워크, 데이터베이스, 컴퓨터구조 각 6문제, C, Java, Python 각 2문제, 총 30문제</p>
      <p>95점 이상(29문제 이상 정답)이면 티어 한 단계 승급! Ⅴ→Ⅳ→Ⅲ→Ⅱ→Ⅰ 순서이며, Ⅰ에서는 다음 등급으로 올라갑니다.</p>
    </header>
    <p v-if="error" role="alert">{{ error }}</p>
    <p v-if="loading" role="status">진행 중인 시험을 확인하는 중…</p>
    <button v-else-if="!paper" class="exam-btn primary" :disabled="busy" @click="start">{{ busy ? '출제 중…' : '30문제 시험 시작' }}</button>
    <template v-else>
      <section v-if="result" class="promotion-result" aria-label="시험 결과">
        <h2>{{ result.score }}점, {{ result.correct }}/{{ result.total }}문제 정답</h2>
        <p>{{ resultText }}</p>
        <RouterLink class="exam-btn" to="/account#settings">내 티어 확인</RouterLink>{{ ' ' }}
        <button class="exam-btn primary" :disabled="busy" @click="start">새 시험 도전</button>
      </section>
      <p aria-live="polite">{{ result ? '문항별 결과와 해설' : `${answered}/30문제 응답, 답안은 자동 저장됩니다.` }}</p>
      <form @submit.prevent="submit">
        <fieldset v-for="(q, i) in paper.questions" :key="q.id" class="promotion-question" :disabled="busy || !!result">
          <legend>{{ i + 1 }}. {{ GROUPS[q.group] }}, {{ q.topic }}</legend><p class="promotion-prompt">{{ q.q }}</p>
          <Code v-if="q.code" :code="q.code" />
          <div class="promotion-options"><label v-for="(option, index) in q.o" :key="index" :class="reviewOf(q)?.answer === index ? 'correct' : ''">
            <input type="radio" :name="q.id" :checked="answers[q.id] === index" @change="select(q, index)"> <span>{{ index + 1 }}. {{ option }}</span>
          </label></div>
          <div v-if="reviewOf(q)" class="promotion-review"><strong>{{ reviewOf(q).correct ? '정답' : `오답, 정답 ${reviewOf(q).answer + 1}번` }}</strong><p>{{ reviewOf(q).explanation }}</p></div>
        </fieldset>
        <button v-if="!result" class="exam-btn primary" :disabled="busy || answered !== 30">{{ busy ? '채점 중…' : `시험 제출 (${answered}/30)` }}</button>
      </form>
    </template>
  </div>
</template>
