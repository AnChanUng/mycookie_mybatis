<script setup>
import { computed, onMounted, shallowRef, toValue } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { CPP_GROUPS, SOURCE_KINDS } from '../data/examQuestions';
import { track } from '../track';
import { tagBank } from '../questionSim';
import { recordAnswer, isMarked, toggleMark } from '../hooks/useExamProgress';
import { examFor } from '../schedule';
import CodingEntry from './exam/CodingEntry.vue';
import ExamHeader from './exam/ExamHeader.vue';
import Kind from './exam/Kind.vue';
import MarkBook from './exam/MarkBook.vue';
import Quiz from './exam/Quiz.vue';
import ReviewList from './exam/ReviewList.vue';
import StatTile from './exam/StatTile.vue';
import WrongBook from './exam/WrongBook.vue';
import { fmtDate, isRight, modeLabel, shuffle } from './exam/examUtil';

// 문제집 한 권의 풀이 화면(첫 화면, 풀이, 채점 결과, 틀린문제, 북마크). 원본 ExamCompanyPage.jsx 의 CompanyExamWithProgress.
// progress 는 useExamProgress 가 돌려주는 { data, save }. data 는 ref 여도, 이미 풀린 값이어도 된다.
// 문제 객체는 그림 해설을 찾을 때 객체 자체로 구분하므로(questionSim 의 tagBank) 반응형으로 감싸지 않는다(shallowRef 만 쓴다)
const props = defineProps({
  company: { type: Object, required: true },
  back: { type: Object, default: undefined },
  progress: { type: Object, required: true },
  initialIds: { type: Array, default: undefined },
});

const route = useRoute();
const router = useRouter();

const Q = computed(() => props.company.questions);
const SECTIONS = computed(() => props.company.sections);
const secKeys = computed(() => Object.keys(SECTIONS.value).filter(k => !SECTIONS.value[k].extra)); // 모의고사 채점 영역
const CPP = computed(() => props.company.extra || []); // C++ 집중 문제집 (모의고사 미포함)
const RECALL = computed(() => props.company.recall); // 응시 후기 복원 문제 (모의고사 미포함)
const UNITS = computed(() => props.company.units); // 단원별 문제집 (모의고사 미포함). 단원은 sections에 extra로 들어 있다
const SETS = computed(() => props.company.sets || []); // 실제 시험처럼 한 번에 치르는 고정 회차
// 복기 회차와 예상 회차를 합친 은행은 모의고사·영역별 연습이 둘을 섞어 뽑고, 복원 문제가 따로 있는 은행은 나머지가 예상문제다
const setKinds = computed(() => [...new Set(SETS.value.map(s => s.kind).filter(Boolean))]);
const splitSets = computed(() => setKinds.value.length > 1);
const mainKind = computed(() => (splitSets.value ? 'mixed' : setKinds.value[0] || (RECALL.value ? 'predicted' : null)));
const label = (mode, sec) => (mode === 'recall' && RECALL.value ? RECALL.value.title : modeLabel(SECTIONS.value, mode, sec, SETS.value));
const ALL = computed(() => [...Q.value, ...CPP.value, ...(RECALL.value?.questions || []), ...(UNITS.value?.questions || [])]); // 오답노트·오답 다시 풀기 범위
const byId = computed(() => {
  tagBank(props.company.key, ALL.value); // 그림 해설을 찾을 때 쓸 문제은행 표시
  return Object.fromEntries(ALL.value.map(q => [q.id, q]));
});
const data = computed(() => toValue(props.progress.data));
const save = (updater) => props.progress.save(updater);
// 풀던 문제는 새로고침하거나 탭을 닫아도 이어서 풀 수 있게 문제은행마다 한 건씩 저장해 둔다
const RESUME_KEY = `exam-resume:${props.company.key}`;
// 이어서 풀 주소는 이 화면의 주소로 적는다. 다른 화면으로 넘어가며 마지막으로 저장할 때는 주소창이 이미 다음 화면이라
// window.location을 쓰면 엉뚱한 화면(예: 마지막으로 본 자격증 페이지)이 적혔다(이슈 #299)
// (route 는 화면을 떠날 때 다음 화면 값으로 바뀌므로, 화면을 만들 때의 주소를 적어 둔다)
const pagePath = route.path;
// 주소의 쿼리 문자열. 화면을 만들 때의 것을 읽는다
const search = () => new URLSearchParams(route.fullPath.split('#')[0].split('?')[1] || '');
const readSaved = () => {
  try {
    const r = JSON.parse(localStorage.getItem(RESUME_KEY));
    return r && Array.isArray(r.ids) && r.ids.length && r.ids.every(id => byId.value[id]) ? r : null;
  } catch {
    return null;
  }
};
const saved = shallowRef(readSaved());
// 첫 화면의 "이어서 하기"로 들어오면(?resume=1) 안내를 거치지 않고 풀던 문제를 바로 연다
// 다른 화면의 바로가기: ?q=문항id는 그 한 문제를, ?sec=영역키는 그 영역 연습을 바로 연다(첫 화면 실무형 카드 등)
// draw가 있으면 영역별 출제 비율만큼 뽑는다. 안 푼 문제 → 마지막에 틀린 문제 → 맞힌 문제 순으로 우선한다
const examIds = () => {
  const company = props.company;
  if (!company.draw) return Q.value.map(q => q.id);
  const rank = (q) => { const s = data.value.stats[q.id]; return !s ? 0 : s.last === 'w' ? 1 : 2; };
  return Object.entries(company.draw).flatMap(([sec, n]) =>
    shuffle(Q.value.filter(q => q.sec === sec)).sort((x, y) => rank(x) - rank(y)).slice(0, n).map(q => q.id));
};
// 메뉴 첫 화면 표의 바로가기: ?start=exam은 모의고사를(회차가 있는 은행은 회차를 골라야 하므로 제외),
// ?secs=영역,영역은 고른 영역 연습을 연다. &wrong=1이면 마지막에 틀린 문제만, &order=1이면 섞지 않는다.
// ?set=회차키는 전공필기 첫 화면의 회차 버튼에서 그 회차 시험을 바로 연다
const linked = () => {
  const params = search();
  const set = params.get('set');
  if (set && SETS.value.some(x => x.key === set)) {
    const ids = Q.value.filter(q => q.set === set).map(q => q.id);
    if (ids.length) return { name: 'quiz', mode: 'set', sec: set, ids };
  }
  const one = params.get('q');
  if (one && byId.value[one]) return { name: 'quiz', mode: 'practice', sec: byId.value[one].sec, ids: [one] };
  const sec = params.get('sec');
  const secIds = sec && SECTIONS.value[sec] ? Q.value.filter(q => q.sec === sec).map(q => q.id) : [];
  if (secIds.length) return { name: 'quiz', mode: 'practice', sec, ids: secIds };
  if (params.get('start') === 'exam' && !(props.company.sets?.length)) {
    const ids = examIds();
    return ids.length ? { name: 'quiz', mode: 'exam', ids } : null;
  }
  const secs = (params.get('secs') || '').split(',').filter(k => SECTIONS.value[k]);
  if (!secs.length) return null;
  let qs = Q.value.filter(q => secs.includes(q.sec));
  if (params.get('wrong')) qs = qs.filter(q => data.value.stats[q.id]?.last === 'w');
  const ids = params.get('order') ? qs.map(q => q.id) : shuffle(qs.map(q => q.id));
  if (!ids.length) return null;
  return secs.length === 1 ? { name: 'quiz', mode: 'practice', sec: secs[0], ids } : { name: 'quiz', mode: 'pick', sec: secs.join(','), ids };
};
const view = shallowRef(props.initialIds?.length
  ? { name: 'quiz', mode: 'practice', ids: props.initialIds }
  : linked() || (saved.value && search().has('resume')
    ? { name: 'quiz', mode: saved.value.mode, sec: saved.value.sec, ids: saved.value.ids, resume: saved.value }
    : { name: 'home' }));
const setView = (next) => { view.value = next; };

onMounted(() => {
  // 표의 바로가기 주소(set, start, secs, wrong, order)는 한 번 쓰고 지운다. 새로고침 때 같은 시험이 다시 열리지 않게
  // (원본은 history.replaceState 로 지웠다. 라우터가 모르는 주소 변경은 다음 이동 때 되돌려지므로 router.replace 로 지운다)
  const once = ['set', 'start', 'secs', 'wrong', 'order'].filter(k => k in route.query);
  if (once.length && route.path === pagePath) {
    const query = { ...route.query };
    once.forEach(k => delete query[k]);
    router.replace({ path: route.path, query, hash: route.hash });
  }
  // 마지막으로 연 문제집. 풀던 문제가 없을 때 첫 화면이 이쪽으로 이어 준다
  try { localStorage.setItem('exam:last', JSON.stringify({ name: props.company.name, to: pagePath, at: Date.now() })); } catch { /* 무시 */ }
});
// 첫 화면은 문제 데이터를 읽지 않으므로, 거기서 보여 줄 이름 · 주소 · 풀이 종류를 함께 적어 둔다
const saveResume = (state) => {
  try {
    localStorage.setItem(RESUME_KEY, JSON.stringify({ ...state, name: props.company.name, to: pagePath, label: label(state.mode, state.sec), at: Date.now() }));
  } catch { /* 저장 공간이 없으면 이어풀기만 포기한다 */ }
};
const clearResume = () => { try { localStorage.removeItem(RESUME_KEY); } catch { /* 무시 */ } saved.value = null; };
// 회차가 없는 은행은 문제은행 전체가 모의고사 한 회분이다
const hasSets = computed(() => SETS.value.length > 0);
const examCount = computed(() => (props.company.draw ? Object.values(props.company.draw).reduce((n, c) => n + c, 0) : Q.value.length));
const examSets = computed(() => (hasSets.value ? SETS.value : [{
  name: '모의고사',
  sub: props.company.examSub || (props.company.draw ? `문제은행 ${Q.value.length}문항에서 실제 출제 비율대로 출제` : '실제 시험의 영역 순서 그대로 출제'),
  kind: mainKind.value,
}]));

const wrongIds = computed(() => ALL.value.filter(q => data.value.stats[q.id]?.last === 'w').map(q => q.id));
const everWrongIds = computed(() => ALL.value.filter(q => (data.value.stats[q.id]?.w || 0) > 0).map(q => q.id));
const markedIds = computed(() => ALL.value.filter(q => isMarked(data.value, q.id)).map(q => q.id));
const onMark = (qid) => save(prev => ({ ...prev, marks: toggleMark(prev.marks, qid) }));

// 문제가 많은 은행(practiceSize)은 영역별 연습을 조금씩 끊어서 낸다. 안 푼 문제 → 틀린 문제 → 맞힌 문제 순
const practiceIds = (qs) => {
  const ids = shuffle(qs.map(q => q.id));
  if (!props.company.practiceSize) return ids;
  const rank = (id) => { const s = data.value.stats[id]; return !s ? 0 : s.last === 'w' ? 1 : 2; };
  return ids.sort((x, y) => rank(x) - rank(y)).slice(0, props.company.practiceSize);
};

const start = (mode, ids, sec) => {
  if (!ids.length) return;
  setView({ name: 'quiz', mode, sec, ids });
  window.scrollTo({ top: 0 });
};

const finish = (quiz, answers, aborted) => {
  clearResume();
  const isExam = quiz.mode === 'exam' || quiz.mode === 'set'; // 회차 시험도 실전과 똑같이 기록·영역별 채점
  let score = 0;
  const secScore = Object.fromEntries(secKeys.value.map(k => [k, 0]));
  const items = [];
  let stats = data.value.stats;
  quiz.ids.forEach(id => {
    const q = byId.value[id];
    const a = answers[id];
    if (a === undefined && aborted) return;
    const ok = isRight(q, a);
    if (isExam) stats = recordAnswer(stats, id, ok);
    if (ok) { score++; if (q.sec in secScore) secScore[q.sec]++; }
    items.push({ q, a, ok });
  });
  if (items.length) {
    const entry = { at: Date.now(), mode: quiz.mode, sec: quiz.sec, score, total: items.length, sections: isExam ? secScore : undefined };
    save(prev => ({ ...prev, stats, history: [...prev.history, entry].slice(-200) }));
    track('exam', pagePath, quiz.mode, { score, total: items.length });
  }
  setView({ name: 'result', result: { mode: quiz.mode, sec: quiz.sec, score, total: items.length, secScore, items } });
  window.scrollTo({ top: 0 });
};

const recordPractice = (qid, correct) => save(prev => ({ ...prev, stats: recordAnswer(prev.stats, qid, correct) }));

// 채점 결과 화면
const result = computed(() => (view.value.name === 'result' ? view.value.result : null));
const resultWrongs = computed(() => (result.value ? result.value.items.filter(x => !x.ok) : []));

// 첫 화면의 시험 일정에 이 문제집이 걸려 있으면 남은 날로 하루 목표를 계산해 보여 준다
const plan = computed(() => {
  if (view.value.name !== 'home') return null;
  const goal = examFor(pagePath);
  const unseen = ALL.value.filter(q => !data.value.stats[q.id]).length;
  return goal && { ...goal, unseen, perDay: Math.ceil(unseen / Math.max(goal.left, 1)) };
});

const exams = computed(() => data.value.history.filter(h => h.mode === 'exam' || h.mode === 'set'));
const best = computed(() => exams.value.reduce((b, h) => (!b || h.score > b.score ? h : b), null));
const last = computed(() => exams.value.at(-1));

const lean = computed(() => props.company.key === 'spring-practice'); // 소규모 문제집은 첫 화면을 단출하게 보여 준다
const leanAreas = computed(() => Object.values(SECTIONS.value).filter(sec => !sec.extra).map(sec => sec.name));
const homeAreas = computed(() => Object.values(SECTIONS.value).filter(sec => !sec.extra && !sec.unit));

// 시작 카드에 적는 숫자: 풀어 본 문제 수, 최근 풀이가 정답인 문제 수, 정답 비율(막대 너비)
const tally = (qs) => {
  const done = qs.filter(q => data.value.stats[q.id]).length;
  const right = qs.filter(q => data.value.stats[q.id]?.last === 'r').length;
  return { qs, done, right, pct: qs.length ? Math.round(right / qs.length * 100) : 0 };
};
const setCards = computed(() => examSets.value.map(s => ({ s, ...tally(hasSets.value ? Q.value.filter(q => q.set === s.key) : Q.value) })));
const sectionCards = computed(() => Object.entries(SECTIONS.value).filter(([, s]) => !s.extra)
  .map(([k, s]) => ({ k, s, ...tally(Q.value.filter(q => q.sec === k)) })));
const unitCards = computed(() => (UNITS.value ? Object.entries(SECTIONS.value).filter(([, s]) => s.unit)
  .map(([k, s]) => ({ k, s, ...tally(UNITS.value.questions.filter(q => q.sec === k)) })) : []));
const recallTally = computed(() => (RECALL.value ? tally(RECALL.value.questions) : null));
const cppTally = computed(() => tally(CPP.value));
const cppCards = computed(() => Object.entries(CPP_GROUPS).map(([k, g]) => ({ k, g, ...tally(CPP.value.filter(q => q.grp === k)) })));
const sourceNote = computed(() => SOURCE_KINDS[props.company.source?.kind]?.short);
const historyRows = computed(() => data.value.history.slice().reverse().slice(0, 15));

const ids = (qs) => qs.map(q => q.id);
const openSet = (card) => (hasSets.value ? start('set', ids(card.qs), card.s.key) : start('exam', examIds()));
const resumeSaved = () => {
  const r = saved.value;
  setView({ name: 'quiz', mode: r.mode, sec: r.sec, ids: r.ids, resume: r });
  window.scrollTo({ top: 0 });
};
const dropSaved = () => { if (window.confirm('풀던 기록을 지울까요? 모의고사는 답한 내용이 채점되지 않고 사라집니다.')) clearResume(); };
</script>

<template>
  <Quiz
    v-if="view.name === 'quiz'"
    :key="view.ids.join(',')"
    :by-id="byId"
    :study-bank="company.key"
    :stats="data.stats"
    :mode="view.mode"
    :title="label(view.mode, view.sec)"
    :sec="view.sec"
    :sections="SECTIONS"
    :ids="view.ids"
    :resume="view.resume"
    :marks="data.marks"
    @practice="recordPractice"
    @finish="finish"
    @save="saveResume"
    @mark="onMark"
  >
    <template #header="{ title }">
      <ExamHeader :back="back" :title="title" :links="false" />
    </template>
  </Quiz>

  <div v-else-if="view.name === 'result'" class="fade-in">
    <ExamHeader :back="back" title="채점 결과" :view="view.name" :wrong-count="everWrongIds.length" :mark-count="markedIds.length" @book="setView({ name: $event })" />
    <p class="exam-eyebrow">{{ label(result.mode, result.sec) }}</p>
    <div class="exam-score"><span class="big">{{ result.score }}</span><span class="of">/ {{ result.total }}문제 ({{ result.total ? Math.round(result.score / result.total * 100) : 0 }}%)</span></div>
    <div v-if="result.mode === 'exam' || result.mode === 'set'" class="exam-stats">
      <StatTile v-for="k in secKeys" :key="k" :k="SECTIONS[k].name" :v="result.secScore[k]" :of="result.items.filter(x => x.q.sec === k).length" />
    </div>
    <div class="exam-actions">
      <button v-if="resultWrongs.length > 0" class="exam-btn primary" @click="start('wrong', shuffle(resultWrongs.map(x => x.q.id)))">틀린 {{ resultWrongs.length }}문제 바로 다시 풀기</button>
      <button class="exam-btn" @click="setView({ name: 'home' })">{{ company.abbr }} 메인으로</button>
    </div>
    <ReviewList :study-bank="company.key" :items="result.items" :sections="SECTIONS" :default-filter="resultWrongs.length ? 'wrong' : 'all'" :marks="data.marks" @mark="onMark" />
  </div>

  <div v-else-if="view.name === 'wrongbook'" class="fade-in">
    <ExamHeader :back="back" title="틀린문제 모아보기" :view="view.name" :wrong-count="everWrongIds.length" :mark-count="markedIds.length" @book="setView({ name: $event })" />
    <p class="exam-lede">틀리면 자동으로 쌓이는 기록입니다. 내가 직접 고르는 북마크와는 따로 관리됩니다. 한 번이라도 틀린 문제가 모두 나오며, 마지막 풀이에서 맞힌 문제는 "해결"로 표시되고, 아직 틀린 상태인 문제만 "오답 다시 풀기"에 나옵니다.</p>
    <div class="exam-actions">
      <button v-if="wrongIds.length > 0" class="exam-btn primary" @click="start('wrong', shuffle(wrongIds))">미해결 {{ wrongIds.length }}문제 다시 풀기</button>
      <button class="exam-btn" @click="setView({ name: 'home' })">{{ company.abbr }} 메인으로</button>
    </div>
    <WrongBook :study-bank="company.key" :Q="ALL" :ids="everWrongIds" :stats="data.stats" :sections="SECTIONS" :marks="data.marks" @mark="onMark" />
  </div>

  <div v-else-if="view.name === 'markbook'" class="fade-in">
    <ExamHeader :back="back" title="북마크 모아보기" :view="view.name" :wrong-count="everWrongIds.length" :mark-count="markedIds.length" @book="setView({ name: $event })" />
    <p class="exam-lede">내가 별표(★)로 직접 고른, 다시 풀고 싶은 문제입니다. 맞혔는지 틀렸는지와 상관없이 별표를 다시 눌러 해제할 때까지 남아 있고, 틀리면 자동으로 쌓이는 틀린문제와는 따로 저장됩니다.</p>
    <div class="exam-actions">
      <button v-if="markedIds.length > 0" class="exam-btn primary" @click="start('marked', shuffle(markedIds))">북마크 {{ markedIds.length }}문제 다시 풀기</button>
      <button class="exam-btn" @click="setView({ name: 'home' })">{{ company.abbr }} 메인으로</button>
    </div>
    <MarkBook :study-bank="company.key" :Q="ALL" :ids="markedIds" :stats="data.stats" :sections="SECTIONS" :marks="data.marks" @mark="onMark" />
  </div>

  <!-- 소규모 문제집의 단출한 첫 화면 -->
  <div v-else-if="lean" class="fade-in sp-home">
    <RouterLink :to="back.to" class="back-link">{{ back.label }}</RouterLink>
    <header class="sp-head">
      <p class="sp-eyebrow">웹 개발, 백엔드</p>
      <h1>{{ company.name }}</h1>
      <ul class="sp-areas" aria-label="출제 영역"><li v-for="name in leanAreas" :key="name">{{ name }}</li></ul>
    </header>

    <section class="sp-hero" aria-label="모의고사">
      <dl class="sp-facts">
        <div><dt>문항</dt><dd>{{ examCount }}</dd></div>
        <div><dt>형식</dt><dd>4지선다</dd></div>
        <div><dt>시간</dt><dd>제한 없음</dd></div>
      </dl>
      <button type="button" class="sp-cta" @click="start('exam', examIds())">모의고사 시작하기<span aria-hidden="true">→</span></button>
      <p class="sp-hint">다 풀고 나면 한 번에 채점하고, 문제마다 해설을 보여 줘요.</p>
    </section>

    <div class="sp-again">
      <button type="button" class="sp-chip" :disabled="!wrongIds.length" @click="start('wrong', shuffle(wrongIds))">
        <span class="sp-chip-icon wrong" aria-hidden="true">↺</span>오답 다시 풀기<b>{{ wrongIds.length }}</b>
      </button>
      <button type="button" class="sp-chip" :disabled="!markedIds.length" @click="start('marked', shuffle(markedIds))">
        <span class="sp-chip-icon mark" aria-hidden="true">★</span>북마크 다시 풀기<b>{{ markedIds.length }}</b>
      </button>
    </div>
  </div>

  <!-- 첫 화면. 여기부터는 단출한 화면(lean)이 아닌 경우만 온다 -->
  <div v-else class="fade-in exam-home">
    <ExamHeader :back="back" :title="company.name" :view="view.name" :wrong-count="everWrongIds.length" :mark-count="markedIds.length" @book="setView({ name: $event })" />
    <RouterLink v-if="company.key === 'practical'" class="exam-btn" to="/web/practical/spring-written">Spring 서술형 풀기</RouterLink>
    <ul class="sp-areas exam-areas" aria-label="출제 영역"><li v-for="sec in homeAreas" :key="sec.name">{{ sec.name }}</li></ul>
    <div v-if="plan" class="exam-plan">
      <b>{{ plan.name }} {{ plan.left === 0 ? 'D-DAY' : `D-${plan.left}` }}</b>
      <span>
        {{ plan.unseen > 0
          ? `아직 안 푼 문제가 ${plan.unseen}개예요. 시험 전까지 다 보려면 하루 ${plan.perDay}문제씩 풀면 돼요`
          : '이 문제집의 문제를 모두 한 번씩 풀었습니다' }}{{ wrongIds.length > 0 ? `. 다시 풀 오답은 ${wrongIds.length}개` : '' }}
      </span>
    </div>
    <div v-if="saved" class="exam-resume">
      <div class="exam-resume-text">
        <strong>풀던 문제가 있습니다</strong>
        <span>
          {{ label(saved.mode, saved.sec) }}, {{ saved.ids.length }}문제 중 {{ Object.keys(saved.answers || {}).length }}문제 답함
        </span>
      </div>
      <button class="exam-btn primary" @click="resumeSaved">이어서 풀기</button>
      <button class="exam-btn ghost" @click="dropSaved">지우기</button>
    </div>
    <!-- 모의고사 시작을 맨 위 큰 카드 하나로: 숫자 몇 개 + 시작 버튼(회차가 있으면 회차 목록) -->
    <section class="sp-hero exam-hero" aria-label="모의고사">
      <dl class="sp-facts">
        <div><dt>{{ hasSets ? '회차' : '문항' }}</dt><dd>{{ hasSets ? `${examSets.length}회` : examCount }}</dd></div>
        <div><dt>응시</dt><dd>{{ exams.length }}회</dd></div>
        <div><dt>최고 점수</dt><dd>{{ best ? `${best.score} / ${best.total}` : '–' }}</dd></div>
        <div><dt>최근 점수</dt><dd>{{ last ? `${last.score} / ${last.total}` : '–' }}</dd></div>
      </dl>
      <template v-if="hasSets">
        <div class="section-title">회차별 모의고사</div>
        <p class="exam-lede">
          <template v-if="company.setsDescription">{{ company.setsDescription }}</template>
          <template v-else>실제 시험과 같은 문항 수와 영역 구성으로 묶은 고정 세트입니다. {{ splitSets ? '복기 기반 회차는 응시 후기에 복원된 문항을 따라 만들었고, 예상문제 회차는 같은 경향으로 새로 만든 문제입니다. ' : '' }}각 회차는 같은 문제를 같은 순서로 출제하므로 다시 풀었을 때 점수를 비교할 수 있습니다.</template>
        </p>
        <div :class="`exam-sections${examSets.length === 1 ? ' wide' : ''}`">
          <button v-for="card in setCards" :key="card.s.name" class="exam-section" @click="openSet(card)">
            <span class="t">{{ card.s.name }}<Kind :kind="card.s.kind" /></span>
            <span class="d">{{ card.s.sub }}</span>
            <span class="d">{{ hasSets ? card.qs.length : examCount }}문제, 시간 제한 없음. 최근 {{ card.done }}문제 중 {{ card.right }}문제 정답</span>
            <span class="bar"><i :style="{ width: `${card.pct}%` }" /></span>
          </button>
        </div>
      </template>
      <template v-else>
        <button type="button" class="sp-cta" @click="start('exam', examIds())">모의고사 시작하기<span aria-hidden="true">→</span></button>
        <p class="sp-hint">{{ examSets[0].sub }}. 시간 제한은 없고, 다 풀면 한 번에 채점해서 해설을 보여 줘요.</p>
      </template>
    </section>
    <div class="sp-again exam-again">
      <button type="button" class="sp-chip" :disabled="!wrongIds.length" @click="start('wrong', shuffle(wrongIds))">
        <span class="sp-chip-icon wrong" aria-hidden="true">↺</span>오답 다시 풀기<b>{{ wrongIds.length }}</b>
      </button>
      <button type="button" class="sp-chip" :disabled="!markedIds.length" @click="start('marked', shuffle(markedIds))">
        <span class="sp-chip-icon mark" aria-hidden="true">★</span>북마크 다시 풀기<b>{{ markedIds.length }}</b>
      </button>
    </div>

    <!-- 문제집 설명은 띄우지 않는다. 복기 문제처럼 꼭 알아야 할 것만 한 줄로 -->
    <p v-if="sourceNote" class="exam-source-note">{{ sourceNote }}</p>
    <p v-for="item in company.references || []" :key="item.url"><a :href="item.url" target="_blank" rel="noreferrer">{{ item.title }} ↗</a></p>

    <!-- 실제 시험을 복원한 문제는 예상문제보다 먼저 보이게 맨 위에 둔다 -->
    <template v-if="RECALL">
      <div class="section-title">{{ RECALL.title }}<Kind kind="recall" /></div>
      <div class="exam-sections">
        <button class="exam-section" @click="start('recall', ids(RECALL.questions))">
          <span class="t">순서대로 풀기</span>
          <span class="d">프로그래밍, DB와 네트워크, 전산학일반 순서로 한 문제씩 바로 채점해요</span>
          <span class="d">{{ RECALL.questions.length }}문제, 최근 정답 {{ recallTally.right }}/{{ recallTally.done }}</span>
          <span class="bar"><i :style="{ width: `${recallTally.pct}%` }" /></span>
        </button>
        <button class="exam-section" @click="start('recall', shuffle(ids(RECALL.questions)))">
          <span class="t">섞어서 풀기</span>
          <span class="d">같은 문제를 무작위 순서로 출제</span>
          <span class="d">틀린 문제는 오답노트에 함께 쌓입니다</span>
        </button>
      </div>
    </template>

    <div class="section-title">영역별 연습<Kind :kind="mainKind" /></div>
    <div class="exam-sections">
      <button v-for="card in sectionCards" :key="card.k" class="exam-section" @click="start('practice', practiceIds(card.qs), card.k)">
        <span class="t">{{ card.s.name }}</span>
        <span class="d">{{ card.s.sub }}</span>
        <span class="d">{{ card.qs.length }}문제{{ company.practiceSize ? ` 중 ${company.practiceSize}문제씩` : '' }}, 최근 {{ card.done }}문제 중 {{ card.right }}문제 정답</span>
        <span class="bar"><i :style="{ width: `${card.pct}%` }" /></span>
      </button>
    </div>

    <template v-if="UNITS">
      <div class="section-title">{{ UNITS.title }}</div>
      <div class="exam-sections">
        <button v-for="card in unitCards" :key="card.k" class="exam-section" @click="start('unit', ids(card.qs), card.k)">
          <span class="t">{{ card.s.name }}</span>
          <span class="d">{{ card.s.sub }}</span>
          <span class="d">{{ card.qs.length }}문제, 최근 {{ card.done }}문제 중 {{ card.right }}문제 정답</span>
          <span class="bar"><i :style="{ width: `${card.pct}%` }" /></span>
        </button>
      </div>
    </template>

    <CodingEntry v-if="company.coding" :coding="company.coding" />

    <template v-if="CPP.length > 0">
      <div class="section-title">C++ 집중 문제집<Kind :kind="mainKind" /></div>
      <p class="exam-lede">HF 프로그래밍 영역에서 자주 나오는 C++ 실행 결과와 개념 문제 {{ CPP.length }}문항. 모의고사 60문제와는 별도이며, 한 문제씩 즉시 채점되고 틀린 문제는 오답노트에 함께 쌓입니다.</p>
      <div class="exam-sections">
        <button class="exam-section cpp" @click="start('cpp', shuffle(ids(CPP)), 'all')">
          <span class="t">전체 문제 풀기</span>
          <span class="d">세 분야를 섞어서 무작위 순서로 출제</span>
          <span class="d">{{ CPP.length }}문제, 최근 정답 {{ cppTally.right }}/{{ cppTally.done }}</span>
          <span class="bar"><i :style="{ width: `${cppTally.pct}%` }" /></span>
        </button>
        <button v-for="card in cppCards" :key="card.k" class="exam-section cpp" @click="start('cpp', shuffle(ids(card.qs)), card.k)">
          <span class="t">{{ card.g.name }}</span>
          <span class="d">{{ card.g.sub }}</span>
          <span class="d">{{ card.qs.length }}문제, 최근 {{ card.done }}문제 중 {{ card.right }}문제 정답</span>
          <span class="bar"><i :style="{ width: `${card.pct}%` }" /></span>
        </button>
      </div>
    </template>

    <template v-if="data.history.length > 0">
      <div class="section-title">응시 기록</div>
      <div class="exam-table-wrap">
        <table class="exam-table">
          <thead><tr><th>일시</th><th>유형</th><th>점수</th><th>{{ secKeys.map(k => SECTIONS[k].short).join(', ') }}</th></tr></thead>
          <tbody>
            <tr v-for="(h, i) in historyRows" :key="i">
              <td>{{ fmtDate(h.at) }}</td>
              <td>{{ label(h.mode, h.sec) }}</td>
              <td class="num">{{ h.score }} / {{ h.total }}</td>
              <td class="num">{{ h.sections ? secKeys.map(k => h.sections[k] ?? 0).join(' / ') : '–' }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </template>
  </div>
</template>
