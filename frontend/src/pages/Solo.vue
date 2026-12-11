<script setup>
import { computed, ref, shallowRef } from 'vue';
import { RouterLink, useRoute } from 'vue-router';
import { TOPICS } from '../data/topicBank';
import { recordAnswer, useExamProgress } from '../hooks/useExamProgress';
import Code from '../components/Code.vue';
import QuestionCard from './QuestionCard.vue';
import { BEST_KEY, CIRC, better, claimAnswer, fmt, loadBest, pickQuestions, requestKey, subjectName } from './duelShared';

// 혼자 풀기: 방을 만들지 않고 이 화면에서 10문제를 풀어 내 최고 기록과 겨룬다. 로그인하지 않아도 된다
const route = useRoute();
const subject = computed(() => {
  const s = route.query.s;
  return typeof s === 'string' && TOPICS.sections[s] ? s : 'all';
});
const name = computed(() => subjectName(subject.value));
const { save: saveTopics } = useExamProgress('topics');
const round = shallowRef({ id: requestKey(), questions: pickQuestions(subject.value) });
const started = ref(false);
const idx = ref(0);
const picked = ref(null);
const marks = ref('');
const result = shallowRef(null); // { score, seconds, best, newBest }
const openRow = ref(null);
let startedAt = 0;
const questions = computed(() => round.value.questions);
const total = computed(() => questions.value.length);
const score = computed(() => [...marks.value].filter(m => m === '1').length);
// 시작 전 안내에만 쓰는 값. 과목이 바뀔 때 다시 읽는다
const best = computed(() => loadBest()[subject.value]);
const q = computed(() => questions.value[idx.value]);
const resultTitle = computed(() => {
  if (!result.value) return '';
  return result.value.newBest ? (result.value.best ? '최고 기록을 넘었습니다!' : '첫 기록을 세웠습니다!') : '수고했어요!';
});

const start = () => { startedAt = Date.now(); started.value = true; };
const choose = (i) => {
  if (picked.value !== null) return;
  const current = q.value;
  picked.value = i;
  marks.value += (i === current.a ? '1' : '0');
  if (claimAnswer(`solo:${round.value.id}`, idx.value)) saveTopics(prev => ({ ...prev, stats: recordAnswer(prev.stats, current.id, i === current.a) }));
};
const next = () => {
  picked.value = null;
  if (idx.value + 1 < total.value) { idx.value += 1; return; }
  const mine = { score: score.value, seconds: Math.floor((Date.now() - startedAt) / 1000), at: Date.now() };
  const all = loadBest();
  const newBest = better(mine, all[subject.value]);
  if (newBest) {
    try { localStorage.setItem(BEST_KEY, JSON.stringify({ ...all, [subject.value]: mine })); } catch { /* storage unavailable */ }
  }
  result.value = { ...mine, best: all[subject.value], newBest };
};
const again = () => {
  round.value = { id: requestKey(), questions: pickQuestions(subject.value, questions.value.map(x => x.id)) };
  started.value = true; idx.value = 0; picked.value = null; marks.value = ''; result.value = null; openRow.value = null;
  startedAt = Date.now();
};
</script>

<template>
  <div v-if="!total" class="fade-in">
    <div class="empty"><div class="empty-icon">📭</div>이 과목에는 풀 문제가 없습니다.</div>
    <div class="exam-actions"><RouterLink class="exam-btn" to="/duel">대결로 돌아가기</RouterLink></div>
  </div>
  <div v-else class="fade-in exam-quiz duel-page duel-solo">
    <div class="page-header">
      <RouterLink to="/duel" class="back-link">← 대결</RouterLink>
      <h1>{{ name }} 혼자 풀기</h1>
      <p>{{ total }}문제, 많이 맞힐수록, 같으면 빨리 끝낼수록 좋은 기록입니다, 푼 문제는 풀이 기록에 들어갑니다</p>
    </div>
    <div class="exam-quiz-main">
      <div v-if="!started" class="exam-qcard duel-ready">
        <p>{{ best ? `내 최고 기록은 ${best.score}점, ${fmt(best.seconds)}입니다. 이 기록을 넘어 보세요.` : '준비되면 시작하세요. 시작하는 순간부터 시간이 흐릅니다.' }}</p>
        <button type="button" class="exam-btn primary" @click="start">시작하기</button>
      </div>
      <template v-if="started && !result && q">
        <div class="exam-qhead"><span class="prog">{{ idx + 1 }} / {{ total }}</span><span class="prog">맞힘 {{ score }}</span></div>
        <div class="exam-pbar"><i :style="{ width: `${Math.round(idx / total * 100)}%` }" /></div>
        <QuestionCard :q="q" :picked="picked" :last="idx + 1 >= total" @choose="choose" @next="next" />
      </template>
      <div v-if="result" :class="`exam-qcard duel-ready duel-result ${result.newBest ? 'win' : 'draw'}`">
        <span class="duel-result-icon" aria-hidden="true">{{ result.newBest ? '🏆' : '💪' }}</span>
        <h2>{{ resultTitle }}</h2>
        <div class="exam-score"><span class="big">{{ result.score }}</span><span class="of">/ {{ total }}문제</span></div>
        <p>걸린 시간 {{ fmt(result.seconds) }}{{ result.best ? `, 이전 최고 기록 ${result.best.score}점, ${fmt(result.best.seconds)}` : '' }}</p>
        <p>푼 문제는 풀이 기록에 들어갔어요. 틀린 문제는 주제별 통합 문제집의 오답노트에서 다시 풀 수 있어요.</p>
        <div class="exam-actions">
          <button type="button" class="exam-btn primary" @click="again">새 문제로 한 번 더</button>
          <RouterLink class="exam-btn" to="/duel">친구와 대결하기</RouterLink>
        </div>
      </div>
    </div>
    <div v-if="result" class="duel-review">
      <div class="section-title">문제별 복기</div>
      <p class="exam-lede">문제를 누르면 정답과 해설이 펼쳐집니다.</p>
      <div class="exam-table-wrap">
        <table class="exam-table duel-review-table">
          <thead><tr><th>#</th><th>문제</th><th class="mk">나</th></tr></thead>
          <tbody>
            <template v-for="(x, n) in questions" :key="n">
              <tr :class="openRow === n ? 'open' : ''" @click="openRow = openRow === n ? null : n">
                <td class="num">{{ n + 1 }}</td>
                <td><b>{{ x.topic }}</b><span>{{ x.q }}</span></td>
                <td :class="`mk ${marks[n] === '1' ? 'r' : 'w'}`">{{ marks[n] === '1' ? '○' : '✕' }}</td>
              </tr>
              <tr v-if="openRow === n" class="detail">
                <td />
                <td colspan="2">
                  <div v-if="x.ctx" class="exam-ctx">{{ x.ctx }}</div>
                  <Code v-if="x.code" :code="x.code" />
                  <div class="ans">정답 {{ CIRC[x.a] }} {{ x.o[x.a] }}</div>
                  <div class="ex">{{ x.e }}</div>
                </td>
              </tr>
            </template>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>
