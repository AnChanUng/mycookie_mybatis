<script setup>
import { computed, onUnmounted, ref } from 'vue';
import { RouterLink } from 'vue-router';
import api from '../api';
import { TOPICS } from '../data/topicBank';
import { CS_NOTES } from '../data/csNotes';
import { useExamProgress, recordAnswer } from '../hooks/useExamProgress';
import { EXAMS, SUBJECTS, SCOPES, today, daysLeft, readPlan, storePlan, makePlan, taskDone } from '../studyCoach';
import Practice from './StudyCoachPractice.vue';
import './StudyCoachPage.css';

const NOTE_RULES = { db: /데이터베이스|SQL/, os: /운영체제|컴퓨터구조/, net: /네트워크/, ds: /자료구조|알고리즘/, sec: /보안/, se: /디자인 패턴|소프트웨어/, pl: /Java|자바/, bd: /빅데이터|AI/ };
const MINUTES = [15, 30, 45, 60, 90, 120, 180];

// user 는 만들 때의 계정이다(계정이 바뀌면 부모가 :key 로 다시 만든다)
const props = defineProps({ user: { type: Object, default: null } });
const user = props.user;

const plan = ref(readPlan(user));
const editing = ref(!plan.value);
const form = ref(plan.value?.form || { exam: 'backend', date: '', minutes: 60, weak: [] });
const busy = ref(false);
const error = ref('');
const saveError = ref('');
const active = ref(null);
const { data, save } = useExamProgress('topics');
let request = null;
onUnmounted(() => request?.abort());

function persist(next) {
  plan.value = next;
  saveError.value = storePlan(user, next) ? '' : '브라우저 저장소를 사용할 수 없어 새로고침하면 계획이 사라질 수 있어요.';
}
async function create(useAi) {
  error.value = '';
  try { makePlan(form.value, TOPICS.questions, data.value.stats); } catch (e) { error.value = e.message; return; }
  if (useAi && !user) { error.value = 'AI 계획은 로그인 후 사용할 수 있어요. 기본 계획은 바로 만들 수 있습니다.'; return; }
  busy.value = true;
  const controller = new AbortController(); request = controller;
  try {
    // Only enumerated goal/scope/time go to AI. No profile, free text, answers or learning records.
    const recommendation = useAi ? (await api.post('/study-coach/plan', { exam: form.value.exam, days: daysLeft(form.value.date), minutes: form.value.minutes },
      { headers: { Authorization: `Bearer ${user.token}` }, timeout: 45000, signal: controller.signal })).data : null;
    if (controller.signal.aborted) return;
    persist(makePlan(form.value, TOPICS.questions, data.value.stats, recommendation)); editing.value = false; active.value = null;
  } catch (e) {
    if (!controller.signal.aborted) error.value = e.response?.data?.message || e.response?.data?.error || 'AI 계획을 만들지 못했어요. 잠시 후 다시 시도하거나 기본 계획으로 시작하세요.';
  } finally { if (!controller.signal.aborted) busy.value = false; }
}
function updateTask(index, patch) {
  persist({ ...plan.value, tasks: plan.value.tasks.map((t, i) => (i === index ? { ...t, ...patch } : t)) });
}
function answer(index, q, choice) {
  const task = plan.value.tasks[index];
  if (task.answers.some(a => a.id === q.id)) return;
  const ok = q.a === choice;
  save(prev => ({ ...prev, stats: recordAnswer(prev.stats, q.id, ok) }));
  updateTask(index, { answers: [...task.answers, { id: q.id, choice, ok }] });
}
const complete = computed(() => plan.value?.tasks.every(taskDone));
const doneCount = computed(() => plan.value?.tasks.filter(taskDone).length);
// 과목마다 이어 줄 핵심 노트와 완료 여부를 미리 계산해 둔다
const taskRows = computed(() => (plan.value?.tasks || []).map(task => ({
  task,
  note: CS_NOTES.find(s => NOTE_RULES[task.subject]?.test(s.title))?.items?.[0],
  done: taskDone(task),
})));

const setExam = e => { form.value = { ...form.value, exam: e.target.value, weak: [] }; };
const setDate = e => { form.value = { ...form.value, date: e.target.value }; };
const setMinutes = e => { form.value = { ...form.value, minutes: Number(e.target.value) }; };
const setWeak = (id, e) => { form.value = { ...form.value, weak: e.target.checked ? [...form.value.weak, id] : form.value.weak.filter(x => x !== id) }; };
const edit = () => { form.value = plan.value.form; editing.value = true; };
const back = () => { editing.value = false; error.value = ''; };
</script>

<template>
  <main class="coach-page">
    <header><span class="ds-eyebrow">나에게 맞는 공부 순서</span><h1>AI 학습 코치 <span class="nav-beta coach-beta">베타</span></h1><p>목표를 정하고, 핵심 노트를 복습한 뒤 바로 문제를 풀어보세요. 아직 다듬는 중인 기능이라 계획이 어색하면 알려 주세요.</p></header>
    <p v-if="saveError" role="alert">{{ saveError }}</p>
    <form v-if="editing" class="coach-form" @submit.prevent="create(true)">
      <h2>{{ plan ? '학습 계획 수정' : '어떤 시험을 준비하나요?' }}</h2>
      <div class="coach-fields">
        <label>준비하는 시험<select :value="form.exam" :disabled="busy" @change="setExam"><option v-for="(name, id) in EXAMS" :key="id" :value="id">{{ name }}</option></select></label>
        <label>시험 날짜<input required type="date" :min="today()" :value="form.date" :disabled="busy" @input="setDate" /></label>
        <label>하루 공부 가능 시간<select :value="form.minutes" :disabled="busy" @change="setMinutes"><option v-for="n in MINUTES" :key="n" :value="n">{{ n }}분</option></select></label>
      </div>
      <fieldset :disabled="busy"><legend>약한 과목, 모르면 선택하지 않아도 돼요</legend><div class="coach-subjects"><label v-for="id in SCOPES[form.exam]" :key="id"><input type="checkbox" :checked="form.weak.includes(id)" @change="setWeak(id, $event)" />{{ SUBJECTS[id] }}</label></div></fieldset>
      <p class="coach-muted">추천 범위: {{ SCOPES[form.exam].map(id => SUBJECTS[id]).join(', ') }}. 실제 시험 공고와 범위를 확인해 주세요. 현재는 CS 기초 학습을 지원합니다.</p>
      <p class="coach-muted">주제별 문제집의 풀이 기록으로 약점을 보완합니다. 기록이 없으면 기초 진단부터 시작해요. 날짜, 시간은 예상 계획의 기준이며 합격을 보장하지 않습니다.</p>
      <p v-if="error" role="alert" class="coach-error">{{ error }}</p>
      <p v-if="!user"><RouterLink to="/account">로그인</RouterLink>하면 AI 계획을 만들 수 있어요.</p>
      <div class="coach-actions"><button class="ds-btn ds-btn--primary" :disabled="busy" type="submit">{{ busy ? '계획을 구성하고 있어요…' : 'AI 학습 계획 만들기' }}</button><button class="ds-btn" :disabled="busy" type="button" @click="create(false)">기본 계획으로 시작</button><button v-if="plan" type="button" class="ds-btn" :disabled="busy" @click="back">돌아가기</button></div>
      <p class="coach-muted">AI에는 시험 유형, 남은 일수, 공부 시간만 전송합니다. 이름, 계정 정보, 답변과 풀이 기록은 전송하지 않습니다. 계획은 이 브라우저에 계정별로 저장됩니다.</p>
    </form>
    <template v-else-if="plan">
      <section class="coach-overview"><div><span class="ds-eyebrow">{{ plan.source === 'ai' ? 'AI 추천 + 풀이 기록 반영' : '기본 학습 계획' }} · {{ plan.day }}</span><h2>{{ EXAMS[plan.form.exam] }} · 약 {{ plan.form.minutes }}분</h2><p>{{ plan.summary }}</p><p>{{ doneCount }} / {{ plan.tasks.length }}개 학습 완료</p></div><button class="ds-btn" @click="edit">계획 수정</button></section>
      <p v-if="plan.day !== today()" class="coach-notice">이전 날짜의 계획입니다. 이어서 공부하거나 ‘계획 수정’에서 오늘의 계획을 만들어 주세요.</p>
      <div class="coach-tasks">
        <section v-for="({ task, note, done }, index) in taskRows" :key="`${plan.createdAt}:${task.subject}`" :class="['coach-task', { 'is-done': done }]">
          <span class="ds-eyebrow">{{ index + 1 }}번째 학습, 약 {{ task.minutes }}분</span><h2>{{ SUBJECTS[task.subject] }} {{ done ? '✓' : '' }}</h2><p>{{ task.reason }}</p>
          <ol><li><RouterLink v-if="note" :to="`/notes#${note.id}`">핵심 노트 복습 →</RouterLink><RouterLink v-else to="/notes">전공노트에서 개념 복습 →</RouterLink></li><li>문제 {{ task.ids.length }}개 풀기, {{ task.answers.length }}개 제출</li><li>정답과 해설 확인하기</li></ol>
          <button class="ds-btn ds-btn--primary" :aria-expanded="active === index" @click="active = active === index ? null : index">{{ active === index ? '문제 접기' : task.answers.length ? '이어서 풀기 · 해설 보기' : '공부 시작하기' }}</button>
          <Practice v-if="active === index" :task="task" @answer="(q, c) => answer(index, q, c)" />
          <label v-if="task.answers.length === task.ids.length" class="coach-review"><input type="checkbox" :checked="task.reviewed" @change="updateTask(index, { reviewed: $event.target.checked })" />해설까지 복습했어요 · 정답 {{ task.answers.filter(a => a.ok).length }}/{{ task.ids.length }}</label>
        </section>
      </div>
      <section v-if="complete" class="coach-overview"><div><h2>계획한 공부를 마쳤어요!</h2><p>이번 풀이를 반영해 다음 계획을 만들 수 있어요. 틀린 문제를 먼저 복습하도록 조정합니다.</p></div><button class="ds-btn ds-btn--primary" @click="edit">결과 반영해 다시 계획하기</button></section>
      <p class="coach-muted">계획은 이 브라우저에 저장됩니다. 문제풀이 기록은 기존 주제별 문제집과 연결됩니다. 공부 시간은 복습, 풀이, 해설 확인을 합친 예상치예요.</p>
    </template>
    <RouterLink class="coach-free" to="/">계획 없이 자유롭게 공부하기 →</RouterLink>
  </main>
</template>
