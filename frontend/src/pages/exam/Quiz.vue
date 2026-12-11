<script setup>
import { computed, onBeforeUnmount, onMounted, ref, shallowRef, watch } from 'vue';
import QuestionExplanation from '../../components/QuestionExplanation.vue';
import AskCookieAboutQuestion from '../../components/AskCookieAboutQuestion.vue';
import SimilarQuestion from '../../components/SimilarQuestion.vue';
import MarkButton from './MarkButton.vue';
import ModelAnswer from './ModelAnswer.vue';
import QuestionBody from './QuestionBody.vue';
import QuestionSim from './QuestionSim.vue';
import Rich from './Rich.vue';
import { CIRC, isRight, normAns } from './examUtil';

// 문제를 한 개씩 푸는 화면. 원본 ExamCompanyPage.jsx 의 Quiz.
// 원본의 콜백 prop 은 이벤트로 바꿨다: onPractice → @practice, onFinish → @finish, onSave → @save, onMark → @mark.
// header(title) 함수 prop 은 #header 슬롯(슬롯 값 title)으로 받는다
const props = defineProps({
  studyBank: { type: String, default: undefined },
  byId: { type: Object, required: true },
  stats: { type: Object, required: true },
  mode: { type: String, required: true },
  sec: { type: String, default: undefined },
  title: { type: String, default: '' },
  ids: { type: Array, required: true },
  sections: { type: Object, required: true },
  resume: { type: Object, default: undefined },
  marks: { type: Object, default: undefined },
});
const emit = defineEmits(['practice', 'finish', 'save', 'mark']);

const isExam = computed(() => props.mode === 'exam' || props.mode === 'set'); // 제출 시 통계를 한꺼번에 기록한다
// 저장해 둔 문제와 답변에서 이어 간다. (객체는 원본처럼 통째로 바꿔 끼운다)
const idx = ref(props.resume?.idx || 0);
const answers = shallowRef(props.resume?.answers || {});
const revealed = shallowRef(props.resume?.revealed || {});
const texts = shallowRef(props.resume?.texts || {}); // 단답형·서술형에 적은 답
const peeked = shallowRef(props.resume?.peeked || {}); // 모범답안을 펼쳐 자가채점을 기다리는 문제

// 답을 고르거나 문제를 넘길 때, 화면을 떠날 때마다 진행 상태를 저장한다. 끝낸 뒤에는 다시 저장하지 않는다
let finished = false;
const saveNow = () => {
  if (finished) return;
  emit('save', { mode: props.mode, sec: props.sec, ids: props.ids, idx: idx.value, answers: answers.value, revealed: revealed.value, texts: texts.value, peeked: peeked.value });
};
const finishQuiz = (aborted) => {
  finished = true;
  emit('finish', { mode: props.mode, sec: props.sec, ids: props.ids }, answers.value, aborted);
};
watch([idx, answers, revealed, texts, peeked], saveNow, { immediate: true });

const q = computed(() => props.byId[props.ids[idx.value]]);
const total = computed(() => props.ids.length);
const answered = computed(() => Object.keys(answers.value).length);
// 지금 문제 다음부터 한 바퀴 돌며 아직 답하지 않은 문제를 찾는다
const nextOpen = computed(() => {
  for (let k = 1; k <= total.value; k++) { const j = (idx.value + k) % total.value; if (answers.value[props.ids[j]] === undefined) return j; }
  return -1;
});
const markedCount = computed(() => props.ids.filter(id => props.marks?.[id]?.on).length);
const sel = computed(() => answers.value[q.value.id]);
const shown = computed(() => !!revealed.value[q.value.id]);
const wstat = computed(() => props.stats[q.value.id]);
const text = computed(() => texts.value[q.value.id] || '');
const isPeeked = computed(() => !!peeked.value[q.value.id]);
const right = computed(() => isRight(q.value, sel.value));

// 모든 모드에서 고르는 즉시 정답 여부와 해설을 보여준다.
// 모의고사는 통계를 제출 시점에 한꺼번에 기록하고, 나머지는 바로 기록한다.
const choose = (i) => {
  const cur = q.value;
  if (revealed.value[cur.id]) return;
  answers.value = { ...answers.value, [cur.id]: i };
  revealed.value = { ...revealed.value, [cur.id]: true };
  if (!isExam.value) emit('practice', cur.id, isRight(cur, i));
};

// 단답형은 허용 답안과 글자가 같으면 바로 정답 처리하고, 아니면 모범답안을 보여 주고 스스로 채점하게 한다.
// strict 단답형(노트 문제)은 자동 채점만 한다: 허용 답안과 다르면 바로 오답
const peek = () => {
  const cur = q.value;
  const t = texts.value[cur.id] || '';
  if (cur.kind === 'short' && t.trim() && cur.acc?.some(x => normAns(x) === normAns(t))) choose('r');
  else if (cur.strict) { if (t.trim()) choose('w'); }
  else peeked.value = { ...peeked.value, [cur.id]: true };
};
const setText = (value) => { texts.value = { ...texts.value, [q.value.id]: value }; };
const onEnter = () => { if (!shown.value && !isPeeked.value) peek(); };

// 키보드로 풀기: 숫자로 보기를 고르고 방향키·Enter로 문제를 넘긴다. 답을 적는 칸에서는 끼어들지 않는다
const onKey = (e) => {
  if (e.ctrlKey || e.metaKey || e.altKey || ['INPUT', 'TEXTAREA', 'SELECT'].includes(e.target.tagName)) return;
  const cur = q.value;
  if (!cur.kind && /^[1-5]$/.test(e.key) && Number(e.key) <= cur.o.length) { e.preventDefault(); choose(Number(e.key) - 1); }
  else if (e.key === 'ArrowRight' || (e.key === 'Enter' && e.target.tagName !== 'BUTTON')) { if (idx.value < total.value - 1) idx.value += 1; }
  else if (e.key === 'ArrowLeft') { if (idx.value > 0) idx.value -= 1; }
};

onMounted(() => {
  window.addEventListener('pagehide', saveNow);
  document.addEventListener('visibilitychange', saveNow);
  window.addEventListener('keydown', onKey);
});
// 화면을 떠날 때 한 번 더 저장한다. 이벤트는 컴포넌트가 사라진 뒤에는 나가지 않으므로 사라지기 직전에 보낸다
onBeforeUnmount(() => {
  window.removeEventListener('pagehide', saveNow);
  document.removeEventListener('visibilitychange', saveNow);
  window.removeEventListener('keydown', onKey);
  saveNow();
});

// CBT처럼 글자 크기를 고른다(작게, 보통, 크게). 고른 값은 이 브라우저에 남긴다
const FONT_SIZES = [['s', '작게'], ['m', '보통'], ['l', '크게']];
const readFs = () => { try { return localStorage.getItem('exam:font') || 'm'; } catch { return 'm'; } };
const fs = ref(readFs());
const pickFs = (v) => { fs.value = v; try { localStorage.setItem('exam:font', v); } catch { /* 무시 */ } };

const optClass = (i) => {
  let cls = 'exam-opt';
  if (shown.value) { if (i === q.value.a) cls += ' right'; else if (i === sel.value) cls += ' wrong'; }
  else if (sel.value === i) cls += ' sel';
  return cls;
};
const navClass = (id, i) => {
  let cls = 'gn';
  if (i === idx.value) cls += ' cur';
  if (answers.value[id] !== undefined) cls += isRight(props.byId[id], answers.value[id]) ? ' r' : ' w';
  if (props.marks?.[id]?.on) cls += ' mk';
  return cls;
};
const quit = () => { if (window.confirm('진행 중인 풀이를 종료할까요? 답변한 문제만 기록됩니다.')) finishQuiz(true); };
</script>

<template>
  <div class="fade-in exam-quiz">
    <slot name="header" :title="title" />
    <div class="exam-quiz-body">
      <div class="exam-quiz-main">
        <div class="exam-qhead">
          <span class="prog">{{ idx + 1 }} / {{ total }}</span>
          <span class="prog">답변 {{ answered }}</span>
          <span class="exam-fs" role="group" aria-label="글자 크기">
            <button v-for="[v, t] in FONT_SIZES" :key="v" type="button" :aria-pressed="fs === v" @click="pickFs(v)">{{ t }}</button>
          </span>
        </div>
        <div class="exam-pbar"><i :style="{ width: `${Math.round(answered / total * 100)}%` }" /></div>

        <div :class="`exam-qcard fs-${fs}`">
          <div class="exam-qtop">
            <span class="qnum">Q{{ String(idx + 1).padStart(2, '0') }}</span>
            <span class="exam-chip sec">{{ sections[q.sec].name }}</span>
            <span class="exam-chip">{{ q.topic }}</span>
            <span v-if="wstat?.w > 0" class="exam-chip wrong">누적 오답 {{ wstat.w }}회</span>
            <MarkButton :on="!!marks?.[q.id]?.on" @click="emit('mark', q.id)" />
          </div>
          <QuestionBody :q="q" />
          <div v-if="q.kind" class="exam-written">
            <textarea
              v-if="q.kind === 'essay'" rows="6" :value="text" :disabled="shown"
              placeholder="답안을 적어 보세요. 적지 않고 바로 모범답안을 확인해도 됩니다."
              @input="setText($event.target.value)"
            />
            <input
              v-else type="text" :value="text" :disabled="shown" placeholder="답을 입력하세요"
              @input="setText($event.target.value)" @keydown.enter="onEnter"
            >
            <div v-if="!shown && !isPeeked" class="exam-actions">
              <button class="exam-btn primary" :disabled="q.strict && !text.trim()" @click="peek">{{ q.strict ? '채점하기' : '답안 확인' }}</button>
              <button v-if="q.strict" class="exam-btn ghost" @click="choose('w')">모르겠어요</button>
            </div>
            <p v-if="q.strict && !shown" class="exam-written-hint">띄어쓰기와 대소문자는 상관없어요. 우리말과 영문 표기 모두 정답으로 인정해요.</p>
            <div v-if="!shown && isPeeked" class="exam-expl">
              <ModelAnswer :q="q" />
              <div class="exam-written-ask">모범답안과 비교해 스스로 채점하세요.</div>
              <div class="exam-actions">
                <button class="exam-btn primary" @click="choose('r')">맞았어요</button>
                <button class="exam-btn" @click="choose('w')">틀렸어요</button>
              </div>
            </div>
          </div>
          <ul v-else class="exam-opts">
            <li v-for="(opt, i) in q.o" :key="i">
              <button :class="optClass(i)" :disabled="shown" @click="choose(i)">
                <span class="no">{{ i + 1 }}</span><span class="tx"><Rich :text="opt" /></span>
              </button>
            </li>
          </ul>
          <div v-if="shown" :class="`exam-expl ${right ? 'ok' : 'bad'}`">
            <div class="lab">{{ q.kind ? (right ? '정답' : '오답') : sel === q.a ? '정답' : `오답이에요. 정답은 ${CIRC[q.a]}` }}</div>
            <div v-if="q.strict && text.trim()" class="exam-my-answer">내 답 <b>{{ text }}</b></div>
            <ModelAnswer v-if="q.kind" :q="q" />
            <div>{{ q.e }}</div>
            <RouterLink v-if="q.link" class="exam-note-link" :to="q.link">노트 다시 읽기 →</RouterLink>
            <QuestionSim :key="`g${q.id}`" :q="q" />
            <QuestionExplanation :key="q.id" :q="q" />
            <AskCookieAboutQuestion :bank="studyBank" :question="q" />
            <SimilarQuestion v-if="!q.kind && !right" :key="`s${q.id}`" :q="q" />
          </div>
          <div class="exam-actions">
            <button class="exam-btn" :disabled="idx === 0" @click="idx -= 1">이전</button>
            <button v-if="idx < total - 1" class="exam-btn primary" @click="idx += 1">다음</button>
            <button v-else class="exam-btn primary" @click="finishQuiz(false)">{{ isExam ? '제출하고 채점' : '결과 보기' }}</button>
            <span class="spacer" />
            <button class="exam-btn ghost" @click="quit">그만두기</button>
          </div>
        </div>
      </div>

      <!-- 넓은 화면에서는 문제 옆에 붙어 따라오고, 좁은 화면에서는 문제 아래로 내려간다 -->
      <aside class="exam-quiz-side">
        <div class="exam-quiz-side-title">답안 표기란 <span>{{ answered }} / {{ total }} 답변</span></div>
        <div class="exam-gridnav">
          <button
            v-for="(id, i) in ids" :key="id" :class="navClass(id, i)"
            :aria-label="`${i + 1}번${marks?.[id]?.on ? ', 북마크' : ''}`" @click="idx = i"
          >
            {{ i + 1 }}
          </button>
        </div>
        <div class="exam-legend">
          <span><i class="r" />맞힘</span><span><i class="w" />틀림</span>
          <span><i />안 푼 문제 {{ total - answered }}</span><span v-if="markedCount > 0"><i class="mk" />북마크 {{ markedCount }}</span>
        </div>
        <button v-if="nextOpen >= 0 && answered > 0" type="button" class="exam-btn sm exam-jump" @click="idx = nextOpen">안 푼 문제로</button>
        <div class="exam-keyhint">{{ q.kind ? '키보드: 답을 적고 Enter로 채점, 입력칸 밖에서 ← →로 문제 이동' : `키보드: 숫자 1~${q.o?.length || 4} 보기 선택, ← →로 문제 이동` }}</div>
      </aside>
    </div>
  </div>
</template>
