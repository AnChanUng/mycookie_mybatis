<script setup>
import { computed, ref, useTemplateRef, watch } from 'vue';
import { RouterLink } from 'vue-router';
import InterviewAudio from '../components/InterviewAudio.vue';
import Answer from './Answer.vue';
import ReferenceQuestion from './ReferenceQuestion.vue';
import { PERSONAL_QUESTIONS, TECH_QUESTIONS, drawQuestion } from '../data/interviewPractice';
import './CsNotesPage.css';
import './WebEssentialsPage.css';
import './PracticeStudio.css';
import './InterviewPracticePage.css';

const mode = ref('personal');
const source = ref('all');
const category = ref('');
const first = drawQuestion(PERSONAL_QUESTIONS, []);
const session = ref({ current: first, seen: [first.id] });
const open = ref(false);
const audioBusy = ref(false);
const recordings = ref({});
const promptRef = useTemplateRef('prompt');
let focusAfterSelection = false;
// 목록에서 질문을 고르면 새 질문이 그려진 뒤 그 질문으로 초점과 화면을 옮긴다
watch(session, () => {
  if (!focusAfterSelection) return;
  focusAfterSelection = false;
  promptRef.value?.focus({ preventScroll: true });
  globalThis.document?.getElementById('interview-random')?.scrollIntoView({ block: 'start' });
}, { flush: 'post' });

const categoryOf = q => mode.value === 'personal' ? q.category : q.categoryId;
const bank = computed(() => mode.value === 'personal' ? PERSONAL_QUESTIONS : TECH_QUESTIONS);
const sourcePool = computed(() => bank.value.filter(q => mode.value !== 'tech' || source.value === 'all' || q.source === source.value));
const categories = computed(() => [...new Map(sourcePool.value.map(q => [categoryOf(q), q.category])).entries()]);
const pool = computed(() => sourcePool.value.filter(q => !category.value || categoryOf(q) === category.value));
const groups = computed(() => categories.value.map(([id, title]) => ({ id, title, items: pool.value.filter(q => categoryOf(q) === id) })).filter(group => group.items.length));
const current = computed(() => session.value.current);
const practiced = computed(() => {
  const used = new Set(session.value.seen);
  return pool.value.filter(q => used.has(q.id)).length;
});
const numbers = computed(() => new Map(pool.value.map((q, index) => [q.id, index + 1])));

function choose(nextPool, restart = false) {
  open.value = false;
  const prev = session.value;
  const ids = new Set(nextPool.map(q => q.id));
  const seen = restart ? prev.seen.filter(id => !ids.has(id)) : prev.seen;
  const next = drawQuestion(nextPool, seen);
  session.value = { current: next, seen: next ? [...seen, next.id] : seen };
}
function switchMode(next) {
  if (next === mode.value || audioBusy.value) return;
  mode.value = next; source.value = 'all'; category.value = '';
  choose(next === 'personal' ? PERSONAL_QUESTIONS : TECH_QUESTIONS);
}
function switchSource(next) {
  source.value = next; category.value = '';
  choose(TECH_QUESTIONS.filter(q => next === 'all' || q.source === next));
}
function switchCategory(next) {
  category.value = next;
  choose(sourcePool.value.filter(q => !next || categoryOf(q) === next));
}
function practice(question) {
  if (audioBusy.value) return;
  focusAfterSelection = true;
  open.value = false;
  const prev = session.value;
  session.value = { current: question, seen: prev.seen.includes(question.id) ? prev.seen : [...prev.seen, question.id] };
}
const saveRecording = (id, recording) => { recordings.value = { ...recordings.value, [id]: recording }; };
</script>

<template>
  <div class="cs-notes web-channel interview-practice fade-in">
    <header class="notes-heading">
      <div><h1>면접 연습</h1><p>먼저 말해 보고, 질문 노트로 답변을 다듬어 보세요.</p></div>
      <RouterLink to="/web-essentials">웹노트 →</RouterLink>
    </header>
    <section id="interview-random" class="ip-random" aria-label="랜덤 면접 연습">
      <div class="ip-random-heading"><div><span class="ip-eyebrow">무작위 연습</span><h2>오늘은 어떤 질문이 나올까요?</h2></div><span class="ip-count">{{ practiced }} / {{ pool.length }}문항 출제</span></div>
      <div class="ip-toolbar">
        <div class="web-levels ip-modes" role="group" aria-label="면접 종류">
          <button type="button" :aria-pressed="mode === 'personal'" :class="mode === 'personal' ? 'on' : ''" :disabled="audioBusy" @click="switchMode('personal')">인성면접</button>
          <button type="button" :aria-pressed="mode === 'tech'" :class="mode === 'tech' ? 'on' : ''" :disabled="audioBusy" @click="switchMode('tech')">기술면접</button>
        </div>
        <label v-if="mode === 'tech'" class="ip-filter">노트<select aria-label="노트 선택" :value="source" :disabled="audioBusy" @change="switchSource($event.target.value)">
          <option value="all">전체 노트</option><option value="cs">전공노트</option><option value="web">웹노트</option>
        </select></label>
        <label class="ip-filter">카테고리<select aria-label="질문 카테고리" :value="category" :disabled="audioBusy" @change="switchCategory($event.target.value)">
          <option value="">전체 카테고리</option><option v-for="[id, name] in categories" :key="id" :value="id">{{ name }}</option>
        </select></label>
        <button type="button" class="exam-btn ip-shuffle" data-usage-action="random_question" :disabled="audioBusy" @click="choose(pool)">랜덤 질문</button>
      </div>
      <article v-if="current" class="ip-focus" aria-label="현재 면접 질문">
        <div class="notes-detail-top"><span>{{ current.category }}</span><span>면접관 질문</span></div>
        <h2 id="interview-prompt-heading" ref="prompt" tabindex="-1" data-testid="interview-prompt" aria-live="polite">{{ current.text }}</h2>
        <InterviewAudio :key="current.id" studio :question-id="current.id" :recording="recordings[current.id]" :save-recording="saveRecording" grading-disabled @busy-change="audioBusy = $event" />
        <div class="ip-question-actions">
          <button v-if="mode === 'tech'" type="button" class="exam-btn" :aria-expanded="open" aria-controls="ip-answer" data-usage-action="reveal_answer" @click="open = !open">{{ open ? '모범답안 접기' : '모범답안 보기' }}</button>
          <span v-else class="ip-personal-hint">상황 → 행동 → 결과 순으로 실제 경험을 말씀해 주세요.</span>
          <button type="button" class="exam-btn" :disabled="audioBusy" @click="choose(pool)">다음 질문</button>
        </div>
        <div v-if="mode === 'tech'" id="ip-answer" :hidden="!open"><Answer v-if="open" :question="current" label="구술형 모범답안" /></div>
      </article>
      <div v-else class="notes-empty" role="status">
        <h2>{{ pool.length ? '선택한 범위의 질문을 모두 연습했습니다' : '선택한 범위에 질문이 없습니다' }}</h2><p>범위를 바꾸거나 처음부터 다시 연습해 보세요.</p>
        <button v-if="pool.length" type="button" class="exam-btn" @click="choose(pool, true)">이 범위 다시 연습</button>
      </div>
      <p class="ip-session-note">{{ audioBusy ? '녹음이나 음성 인식을 마친 뒤 질문을 바꿀 수 있습니다.' : `남은 질문 ${pool.length - practiced}개, 랜덤 질문은 중복 없이 출제됩니다.` }} 출제 기록과 녹음은 페이지를 나가면 초기화됩니다.</p>
    </section>
    <div class="ip-library-heading"><h2>질문 노트 <small>{{ pool.length }}문항</small></h2><p>목차에서 질문을 고르거나, 원하는 질문으로 녹음 연습을 시작하세요.</p></div>
    <div class="web-channel-layout">
      <nav class="web-channel-toc" aria-label="질문 목차">
        <h2>목차</h2>
        <div v-for="group in groups" :key="group.id" class="web-toc-group">
          <a class="web-toc-topic" :href="`#group-${group.id}`">{{ group.title }}<small>{{ group.items.length }}</small></a>
          <ul><li v-for="q in group.items" :key="q.id"><a :href="`#reference-${q.id}`" :aria-current="current?.id === q.id ? 'location' : undefined"><span>{{ numbers.get(q.id) }}</span>{{ q.text }}</a></li></ul>
        </div>
      </nav>
      <div class="web-channel-content">
        <section v-for="group in groups" :id="`group-${group.id}`" :key="group.id" class="web-channel-topic">
          <h2>{{ group.title }}<small>{{ group.items.length }}문항</small></h2>
          <ReferenceQuestion v-for="q in group.items" :key="q.id" :question="q" :number="numbers.get(q.id)" :active="current?.id === q.id" :disabled="audioBusy" @practice="practice(q)" />
        </section>
      </div>
    </div>
  </div>
</template>
