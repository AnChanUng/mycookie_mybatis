<script setup>
import { computed, ref, shallowRef } from 'vue';
import { RouterLink } from 'vue-router';
import { account } from '../sync';
import { recordAnswer, useExamProgress } from '../hooks/useExamProgress';
import { BUG_HUNT, drawBugCases, gradeBugCase } from '../data/bugHunt';
import { track } from '../track';
import BugCase from './BugCase.vue';

const BY_ID = Object.fromEntries(BUG_HUNT.questions.map(q => [q.id, q]));

function readRound(key) {
  try {
    const saved = JSON.parse(localStorage.getItem(key));
    if (!saved || !Array.isArray(saved.ids) || !saved.ids.length || saved.ids.length > 5
      || new Set(saved.ids).size !== saved.ids.length || saved.ids.some(id => !BY_ID[id])
      || !Number.isInteger(saved.index) || saved.index < 0 || saved.index > saved.ids.length) return null;
    const answers = {};
    for (let i = 0; i < saved.ids.length; i++) {
      const id = saved.ids[i], answer = saved.answers?.[id], q = BY_ID[id];
      if (!answer) { if (i < saved.index) return null; continue; }
      if (i > saved.index || !Number.isInteger(answer.line) || answer.line < 1 || answer.line > q.code.split('\n').length
        || !Number.isInteger(answer.reason) || answer.reason < 0 || answer.reason >= q.reasons.length) return null;
      answers[id] = gradeBugCase(q, answer.line, answer.reason);
    }
    return { ids: saved.ids, index: saved.index, answers };
  } catch { return null; }
}

const { data, save } = useExamProgress(BUG_HUNT.key);
const roundKey = `bug-hunt:round:v1:${account() ? `user:${account().id || account().nickname}` : 'guest'}`;
// round 는 늘 통째로 바꾼다
const round = shallowRef(readRound(roundKey));
const language = ref('all');
const empty = ref(false);
const stats = computed(() => data.value.stats || {});
const solved = computed(() => BUG_HUNT.questions.filter(q => (stats.value[q.id]?.c || 0) + (stats.value[q.id]?.w || 0) > 0).length);
const correct = computed(() => BUG_HUNT.questions.filter(q => stats.value[q.id]?.last === 'r').length);
const wrong = computed(() => BUG_HUNT.questions.filter(q => stats.value[q.id]?.last === 'w' && (language.value === 'all' || q.sec === language.value)).length);

function updateRound(next) {
  round.value = next;
  try {
    if (next) localStorage.setItem(roundKey, JSON.stringify(next));
    else localStorage.removeItem(roundKey);
  } catch { /* Keep playing when browser storage is unavailable. */ }
}
function start(wrongOnly = false) {
  const ids = drawBugCases(BUG_HUNT.questions, stats.value, { language: language.value, wrongOnly });
  if (!ids.length) { empty.value = true; return; }
  empty.value = false;
  updateRound({ ids, index: 0, answers: {} });
}
function submit(line, reason) {
  const current = round.value;
  const q = BY_ID[current?.ids[current.index]];
  if (!q || current.answers[q.id] || !Number.isInteger(line) || line < 1 || line > q.code.split('\n').length
    || !Number.isInteger(reason) || reason < 0 || reason >= q.reasons.length) return;
  const answer = gradeBugCase(q, line, reason);
  updateRound({ ...current, answers: { ...current.answers, [q.id]: answer } });
  save(previous => ({ ...previous, stats: recordAnswer(previous.stats || {}, q.id, answer.correct) }));
  track('exam', '/bug-hunt', q.id, { score: Number(answer.correct), total: 1 });
}
function nextCase() {
  const current = round.value;
  if (!current || !current.answers[current.ids[current.index]]) return;
  updateRound({ ...current, index: current.index + 1 });
}
const changeLanguage = (event) => { language.value = event.target.value; empty.value = false; };

const complete = computed(() => !!round.value && round.value.index === round.value.ids.length);
const current = computed(() => (round.value && !complete.value ? BY_ID[round.value.ids[round.value.index]] : null));
const answerList = computed(() => (round.value ? Object.values(round.value.answers) : []));
const points = computed(() => answerList.value.reduce((sum, answer) => sum + answer.points, 0));
</script>

<template>
  <div class="bug-hunt fade-in">
    <header class="page-header">
      <RouterLink to="/" class="back-link">← 홈으로</RouterLink>
      <span class="bug-hunt-kicker">버그 찾기 도전</span>
      <h1>코드 범인 찾기</h1>
      <p>수상한 코드 한 줄, 그 이유까지 찾아보세요.</p>
    </header>
    <template v-if="!round">
      <section class="bug-hunt-intro" aria-label="게임 안내">
        <div><span class="bug-hunt-step">01</span><strong>범인 줄 선택</strong><p>코드에서 버그의 원인이 되는 줄을 누릅니다.</p></div>
        <div><span class="bug-hunt-step">02</span><strong>이유 추리</strong><p>왜 잘못됐는지 네 가지 보기 중 고릅니다.</p></div>
        <div><span class="bug-hunt-step">03</span><strong>수정 코드 확인</strong><p>정답과 해설을 보고 다음 사건으로 넘어갑니다.</p></div>
      </section>
      <section class="bug-hunt-lobby">
        <h2>오늘은 어떤 코드를 조사할까요?</h2>
        <label>언어 <select :value="language" @change="changeLanguage">
          <option value="all">전체, C / Java / Python</option>
          <option v-for="(section, key) in BUG_HUNT.sections" :key="key" :value="key">{{ section.name }}</option>
        </select></label>
        <p>한 판 최대 5문제, 아직 풀지 않은 문제 우선, 줄과 이유 각 10점</p>
        <div class="bug-hunt-actions">
          <button type="button" class="exam-btn primary" @click="start()">수사 시작</button>
          <button type="button" class="exam-btn" :disabled="!wrong" @click="start(true)">오답만 재수사 ({{ wrong }})</button>
        </div>
        <p v-if="empty" role="status">선택한 조건의 문제가 없습니다. 다른 언어를 골라 주세요.</p>
        <p class="bug-hunt-record">전체 {{ BUG_HUNT.questions.length }}사건 중 {{ solved }}사건 조사, 최근 정답 {{ correct }}사건</p>
        <p>한 문제에서 줄과 이유를 모두 맞히면 정답으로 기록됩니다. 풀이와 오답은 내 계정, 오답노트에도 반영됩니다. 비로그인은 이 브라우저에, 로그인하면 서버에도 저장됩니다.</p>
      </section>
    </template>
    <section v-else-if="complete" class="bug-hunt-result" aria-label="수사 결과">
      <span class="bug-hunt-kicker">CASE CLOSED</span>
      <h2>{{ answerList.every(answer => answer.correct) ? '모든 범인을 찾았습니다! 🎉' : '수사 완료! 놓친 단서를 확인하세요.' }}</h2>
      <p class="bug-hunt-score">{{ points }}<span> / {{ round.ids.length * 20 }}점</span></p>
      <p>완전 정답 {{ answerList.filter(answer => answer.correct).length }} / {{ round.ids.length }}문제</p>
      <ul><li v-for="id in round.ids" :key="id"><span>{{ round.answers[id].correct ? '✅' : '🔎' }} {{ BY_ID[id].title }}</span><span>{{ round.answers[id].points }} / 20점</span></li></ul>
      <div class="bug-hunt-actions"><button class="exam-btn primary" @click="updateRound(null)">다음 수사 준비</button><RouterLink class="exam-btn" to="/account/retry">오답노트 보기</RouterLink><RouterLink class="exam-btn" to="/">홈으로</RouterLink></div>
    </section>
    <template v-else>
      <div class="bug-hunt-round" aria-label="수사 진행"><span>사건 {{ round.index + 1 }} / {{ round.ids.length }}</span><span>현재 {{ points }}점</span></div>
      <progress aria-label="수사 완료 문항" :value="Object.keys(round.answers).length" :max="round.ids.length" />
      <BugCase :key="`${round.ids.join(',')}:${round.index}`" :question="current" :answer="round.answers[current.id]" @submit="submit" />
      <div v-if="round.answers[current.id]" class="bug-hunt-actions"><button type="button" class="exam-btn primary" @click="nextCase">{{ round.index + 1 === round.ids.length ? '수사 결과 보기' : '다음 사건' }}</button></div>
      <p class="bug-hunt-record">제출한 답과 진행 상황은 이 브라우저에 자동 저장됩니다. 홈으로 나갔다 돌아와도 이어서 풀 수 있습니다.</p>
    </template>
  </div>
</template>
