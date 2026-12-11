<script setup>
import { computed, ref, shallowRef, useId, useTemplateRef, watch } from 'vue';
import { recordAnswer, useExamProgress } from '../hooks/useExamProgress';
import { dayLabel, factForDay, quizForDay } from '../data/todayCs';
import Code from './Code.vue';
import QuestionExplanation from './QuestionExplanation.vue';
import QuizDialog from './QuizDialog.vue';

// 오늘의 개념 한 가지와 확인 문제 5개. 날짜나 계정이 바뀌면 TodayCs가 :key로 새로 만든다(day, identity는 만들 때 한 번만 읽는다)
// Vue: 원본 TodayCs.jsx 안에 있던 컴포넌트를 따로 뺐다(class는 TodayCs.css)
const props = defineProps({
  day: { type: Number, required: true },
  identity: { type: String, required: true },
});

const CIRC = ['①', '②', '③', '④', '⑤'];
const fact = factForDay(props.day);
const date = dayLabel(props.day);
const panelId = useId();
const open = ref(false);
const trigger = useTemplateRef('trigger');
const loaded = shallowRef({ questions: null, error: false });
const retry = ref(0);
const key = `today-cs:v1:${props.day}:${props.identity}`;

function readPicked() {
  try { const saved = JSON.parse(localStorage.getItem(key)); return saved && typeof saved === 'object' && !Array.isArray(saved) ? saved : {}; }
  catch { return {}; }
}
const picked = shallowRef(readPicked());
const { save } = useExamProgress('topics');

// 확인 문제는 창을 열 때 불러온다(무거운 문제은행을 첫 화면에 싣지 않는다)
watch([open, retry], (_value, _old, onCleanup) => {
  if (!open.value) return;
  let active = true;
  import('../data/topicBank').then(({ TOPICS }) => {
    const questions = quizForDay(fact, props.day, TOPICS.questions);
    if (active) loaded.value = { questions, error: false };
  }).catch(() => { if (active) loaded.value = { questions: null, error: true }; });
  onCleanup(() => { active = false; });
}, { immediate: true });

const questions = computed(() => loaded.value.questions);
const isDone = q => Number.isInteger(picked.value[q.id]) && picked.value[q.id] >= 0 && picked.value[q.id] < q.o.length;
const answered = computed(() => questions.value?.filter(isDone).length || 0);
const correct = computed(() => questions.value?.filter(q => picked.value[q.id] === q.a).length || 0);
const complete = computed(() => questions.value?.length > 0 && answered.value === questions.value.length);

function answer(q, choice) {
  if (isDone(q)) return;
  const next = { ...picked.value, [q.id]: choice };
  picked.value = next;
  try { localStorage.setItem(key, JSON.stringify(next)); } catch { /* Continue even if local storage is unavailable. */ }
  save(previous => ({ ...previous, stats: recordAnswer(previous.stats, q.id, choice === q.a) }));
}
function reload() {
  loaded.value = { questions: null, error: false };
  retry.value += 1;
}
const optionClass = (q, choice) => (isDone(q) ? (choice === q.a ? 'right' : choice === picked.value[q.id] ? 'wrong' : '') : '');
</script>

<template>
  <section class="today-cs today-cs-daily" aria-label="오늘의 CS">
    <div class="today-cs-head"><b>오늘의 CS</b><span>{{ fact.t }}</span></div>
    <p class="today-cs-body">{{ fact.s }}</p>
    <div class="today-cs-check">
      <span class="today-cs-date">{{ date }}, 한국 시간 00시 갱신</span>
      <button ref="trigger" type="button" class="exam-btn sm" aria-haspopup="dialog" :aria-expanded="open" :aria-controls="panelId" @click="open = !open">
        오늘 배운 내용 확인하기, 5문제
      </button>
    </div>
    <QuizDialog v-if="open" :id="panelId" :fact="fact" :date="date" :trigger="trigger" @close="open = false">
      <div class="today-cs-questions" aria-label="오늘 배운 내용 확인하기">
        <p class="today-quiz-note">오늘은 모두가 같은 개념과 문제를 풉니다. 풀이 기록은 주제별 문제집과 오답노트에 반영됩니다.</p>
        <div v-if="loaded.error" role="alert">문제를 불러오지 못했습니다. <button class="exam-btn sm" @click="reload">다시 불러오기</button></div>
        <p v-else-if="questions === null" role="status">문제를 불러오는 중…</p>
        <p v-else-if="questions.length === 0">이 개념의 확인 문제를 준비 중입니다.</p>
        <template v-else>
          <p role="status">{{ complete ? `오늘 학습 완료! ${questions.length}문제 중 ${correct}문제 정답 🎉` : `${answered}/${questions.length}문제 완료` }}</p>
          <div v-for="(q, n) in questions" :key="q.id" class="today-quiz-q">
            <div class="today-quiz-qt"><b>{{ n + 1 }}</b><span>{{ q.q }}</span></div>
            <p v-if="q.ctx" class="today-cs-context">{{ q.ctx }}</p>
            <Code v-if="q.code" :code="q.code" />
            <ul>
              <li v-for="(option, choice) in q.o" :key="choice">
                <button type="button" :disabled="isDone(q)" :class="optionClass(q, choice)" @click="answer(q, choice)">
                  <span>{{ CIRC[choice] }}</span>{{ option }}
                </button>
              </li>
            </ul>
            <template v-if="isDone(q)">
              <p class="today-quiz-ex"><strong>{{ picked[q.id] === q.a ? '정답입니다.' : `오답입니다. 정답은 ${CIRC[q.a]}입니다.` }}</strong> {{ q.e }}</p>
              <QuestionExplanation :q="q" />
            </template>
          </div>
        </template>
      </div>
    </QuizDialog>
  </section>
</template>
