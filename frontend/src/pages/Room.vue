<script setup>
import { computed, onMounted, onUnmounted, ref, shallowRef, watch } from 'vue';
import { RouterLink, useRouter } from 'vue-router';
import api from '../api';
import { TOPICS } from '../data/topicBank';
import { myNickname } from '../nickname';
import { recordAnswer, useExamProgress } from '../hooks/useExamProgress';
import { visitorId } from '../track';
import Code from '../components/Code.vue';
import { account } from '../sync';
import { membershipHeaders } from '../membership';
import QuestionCard from './QuestionCard.vue';
import { BY_ID, CIRC, RECORD_KEY, SLOW, claimAnswer, fmt, loadRecord, shuffle, tallyOf, tallyText } from './duelShared';

const ICONS = { win: '🏆', loss: '🌱', draw: '🤝', waiting: '⏳' };
const TITLES = { win: '승리했습니다!', loss: '아쉽게 패배했습니다', draw: '무승부입니다!', waiting: '결과를 기다리고 있어요' };

// 방 번호는 이 컴포넌트가 사는 동안 바뀌지 않는다(DuelPage 가 :key 로 새로 만든다)
const props = defineProps({ code: { type: String, required: true } });
const code = props.code;

const me = { visitorId: visitorId(), nickname: account()?.nickname || myNickname() };
// room 은 늘 통째로 바꾼다(shallowRef). 참가자 객체를 그대로 비교하는 곳(tiedTop.includes)이 있어서다
const room = shallowRef(null); // { questions, players }
const status = ref('loading'); // loading | missing | error | ready
const started = ref(false);
const idx = ref(0);
const score = ref(0);
const picked = ref(null);
const done = ref(false);
const copied = ref(false);
const invite = ref(''); // 채팅방에 올린 결과 안내
const record = shallowRef(loadRecord());
const rematching = ref(false);
const marks = ref(''); // 내가 푼 순서대로의 정오답 ("1011…")
const picks = ref(''); // 내가 푼 순서대로 고른 보기 번호 ("2031…"). 채점은 서버가 한다
const openRow = ref(null); // 복기 표에서 펼친 문제
// 대결 문제는 주제별 통합 문제집의 문제라서, 고른 답을 그 문제집의 풀이 기록에 바로 넣는다
const { save: saveTopics } = useExamProgress('topics');
const router = useRouter();
let startedAt = 0;
let lastReport = null;
let reportBusy = false;
const reportError = ref(false);
const link = `${window.location.origin}/duel/${code}`;
const headers = { 'X-Visitor-Id': me.visitorId };

// 화면을 떠나면 응답을 버리고, 폴링, 접속 알림, 복사 표시 타이머를 모두 멈춘다
let alive = true;
let pollTimer = null;
let heartbeatTimer = null;
let copyTimer = null;

const setPlayers = (data, withNext) => {
  if (!alive || !room.value) return;
  room.value = withNext
    ? { ...room.value, players: data.players, nextCode: data.nextCode }
    : { ...room.value, players: data.players };
};

const flushReport = () => {
  const payload = lastReport;
  if (!payload || reportBusy) return;
  reportBusy = true;
  api.put(`/duels/${code}/players`, payload, { timeout: 15000 })
    .then(({ data }) => {
      if (lastReport === payload) lastReport = null;
      reportError.value = false;
      setPlayers(data, false);
    }).catch(() => { reportError.value = true; }).finally(() => { reportBusy = false; });
};
// 점수는 서버가 고른 보기로 다시 채점한다. 화면의 점수는 바로 보여 주기 위한 것이다
const report = (nextPicks, finished) => {
  const seconds = Math.floor((Date.now() - startedAt) / 1000);
  lastReport = { ...me, picks: nextPicks, answered: nextPicks.length, done: finished, seconds };
  flushReport();
};

// 상대의 진행 상황을 몇 초마다 다시 받아 온다 (원본의 [status, code] effect. 방이 준비된 뒤 한 번 시작한다)
const startPolling = () => {
  let fetching = false;
  pollTimer = setInterval(() => {
    flushReport();
    if (fetching || document.hidden) return;
    fetching = true;
    api.get(`/duels/${code}`, { headers, timeout: 8000 })
      .then(({ data }) => setPlayers(data, true))
      .catch(() => { /* Retry on next poll. */ }).finally(() => { fetching = false; });
  }, 1500);
  heartbeatTimer = setInterval(() => {
    if (!document.hidden) api.post(`/duels/${code}/join`, me, { timeout: 10000 }).catch(() => {});
  }, 15000);
};

onMounted(() => {
  api.post(`/duels/${code}/join`, me, SLOW)
    .then(() => api.get(`/duels/${code}`, { ...SLOW, headers }))
    .then(({ data }) => {
      if (!alive) return;
      const questions = data.questionIds.map(id => BY_ID[id]).filter(Boolean);
      if (questions.length !== data.questionIds.length) { status.value = 'missing'; return; }
      // 풀다가 새로고침했으면 서버에 남은 진행 상황에서 이어 간다
      const mine = data.players.find(p => p.me);
      if (mine?.started) {
        started.value = true;
        idx.value = mine.answered;
        score.value = mine.score;
        marks.value = mine.marks || '';
        picks.value = mine.picks || '';
        done.value = mine.done || mine.answered >= questions.length;
        startedAt = Date.now() - mine.seconds * 1000;
      }
      room.value = { questions, players: data.players, nextCode: data.nextCode, open: !!data.open, title: data.title };
      status.value = 'ready';
      startPolling();
    })
    .catch(err => { if (alive) status.value = err?.response?.status === 404 ? 'missing' : 'error'; });
});
onUnmounted(() => {
  alive = false;
  clearInterval(pollTimer);
  clearInterval(heartbeatTimer);
  clearTimeout(copyTimer);
});

// 나와 상대가 모두 끝냈으면 이 방의 승패를 한 번 적어 둔다. 점수판 순서(맞힌 수 → 걸린 시간)가 곧 순위다
watch(room, (value) => {
  const players = value?.players || [];
  const mine = players.find(p => p.me);
  if (!mine?.done) return;
  const result = {};
  for (const p of players) {
    if (p.me || !p.done) continue;
    result[p.nickname] = p.score === mine.score && p.seconds === mine.seconds ? 'd'
      : (mine.score > p.score || (mine.score === p.score && mine.seconds < p.seconds)) ? 'w' : 'l';
  }
  if (!Object.keys(result).length) return;
  const saved = loadRecord();
  if (JSON.stringify(saved[code]) === JSON.stringify(result)) return;
  const next = { ...saved, [code]: result };
  try { localStorage.setItem(RECORD_KEY, JSON.stringify(next)); } catch { /* storage unavailable */ }
  record.value = next;
});

const players = computed(() => room.value?.players || []);
const questions = computed(() => room.value?.questions || []);
const total = computed(() => questions.value.length);
const settled = computed(() => players.value.length >= 2 && players.value.every(p => p.done));
const mine = computed(() => players.value.find(p => p.me));
const top = computed(() => players.value[0]);
const tiedTop = computed(() => (top.value ? players.value.filter(p => p.score === top.value.score && p.seconds === top.value.seconds) : []));
const outcome = computed(() => (!settled.value || !mine.value?.done ? 'waiting'
  : tiedTop.value.some(p => p.me) ? (tiedTop.value.length > 1 ? 'draw' : 'win') : 'loss'));
const q = computed(() => questions.value[idx.value]);

const start = () => {
  startedAt = Date.now();
  started.value = true;
  report('', false);
};
const choose = (i) => {
  if (picked.value !== null) return;
  const current = q.value;
  picked.value = i;
  score.value += (i === current.a ? 1 : 0);
  marks.value += (i === current.a ? '1' : '0');
  const nextPicks = picks.value + i;
  picks.value = nextPicks;
  report(nextPicks, idx.value + 1 === total.value);
  if (claimAnswer(code, idx.value)) saveTopics(prev => ({ ...prev, stats: recordAnswer(prev.stats, current.id, i === current.a) }));
};
const next = () => {
  picked.value = null;
  if (idx.value + 1 >= total.value) done.value = true;
  idx.value += 1;
};
// 사이트 채팅방에 초대 글을 올린다. 채팅은 글 속의 /duel/방번호 를 참가 버튼으로 바꿔 보여 준다
const postInvite = async () => {
  const secs = new Set(questions.value.map(x => x.sec));
  const subject = secs.size === 1 ? TOPICS.sections[[...secs][0]].name : '전체 과목';
  invite.value = '올리는 중…';
  try {
    // 로그인했으면 계정으로 올린다(헤더가 없으면 서버가 계정 닉네임을 방문자가 쓰려는 것으로 보고 409로 막는다)
    await api.post('/lounge/messages', { ...me, text: `⚔️ ${subject} ${total.value}문제 대결 열었어요. 같이 풀어요! /duel/${code}` }, { timeout: 20000, headers: membershipHeaders() });
    invite.value = '채팅방에 올렸습니다.';
  } catch (err) {
    invite.value = err?.response?.data?.error || '올리지 못했습니다. 잠시 뒤에 다시 눌러 주세요.';
  }
};
// 같은 과목에서 새 문제를 뽑아 다음 방을 연다. 상대가 먼저 열었으면 그 방으로 간다
const rematch = async () => {
  rematching.value = true;
  const secs = new Set(questions.value.map(x => x.sec));
  const pool = TOPICS.questions.filter(x => secs.has(x.sec) && !questions.value.includes(x));
  try {
    const { data } = await api.post(`/duels/${code}/rematch`, { questionIds: shuffle(pool).slice(0, total.value).map(x => x.id) }, SLOW);
    router.push(`/duel/${data.code}`);
  } catch {
    rematching.value = false;
  }
};
const copy = async () => {
  try { await navigator.clipboard.writeText(link); copied.value = true; } catch { copied.value = false; }
  if (!alive) return;
  copyTimer = setTimeout(() => { copied.value = false; }, 1500);
};

const myWrong = computed(() => (marks.value.length === total.value ? questions.value.filter((_, n) => marks.value[n] === '0') : []));

// 다 푼 사람끼리 문제별로 누가 맞고 틀렸는지 견주어 본다. 서버는 끝낸 사람에게만 정오답을 준다
const reviewers = computed(() => players.value.filter(p => p.done && typeof p.marks === 'string' && p.marks.length === total.value));
const showReview = computed(() => started.value && done.value && reviewers.value.some(p => p.me));
const isSplit = (n) => new Set(reviewers.value.map(p => p.marks[n])).size > 1;

// 점수판 한 줄의 상태 글자와 상대 전적
const stateOf = (p) => {
  if (p.done) return settled.value ? (tiedTop.value.includes(p) ? (tiedTop.value.length > 1 ? '공동 1위' : '승리') : '패배') : '완료';
  return !p.started ? '대기 중' : `${p.answered}/${total.value}`;
};
const tallyFor = (nickname) => tallyText(tallyOf(record.value, nickname));
</script>

<template>
  <div v-if="status === 'loading'" class="loading"><div class="loading-spinner" />대결 방을 여는 중...</div>
  <div v-else-if="status !== 'ready'" class="fade-in">
    <div class="empty">
      <div class="empty-icon">🚪</div>
      {{ status === 'missing' ? '없는 방이거나 이 방의 문제를 찾을 수 없습니다.' : '서버에 연결하지 못했습니다. 잠시 뒤에 다시 열어 주세요.' }}
    </div>
    <div class="exam-actions"><RouterLink class="exam-btn" to="/duel">새 방 만들기</RouterLink></div>
  </div>
  <div v-else class="fade-in exam-quiz duel-page">
    <div class="page-header">
      <RouterLink to="/duel" class="back-link">← 대결</RouterLink>
      <h1>{{ room.open ? '단체전' : '1:1 대결' }}, {{ room.title ? `${room.title}, ` : '' }}방 {{ code }}</h1>
      <p>{{ total }}문제, 맞힌 수가 같으면 빨리 끝낸 사람이 위로 갑니다, 내 이름: {{ me.nickname }}</p>
    </div>
    <div v-if="room.nextCode && !(started && done)" class="exam-resume">
      <div class="exam-resume-text"><strong>재대결 방이 열렸습니다</strong><span>이 방을 끝낸 사람이 새 문제로 한 판 더를 열었습니다.</span></div>
      <RouterLink class="exam-btn primary" :to="`/duel/${room.nextCode}`">참가하기</RouterLink>
    </div>
    <div class="exam-quiz-body">
      <div class="exam-quiz-main">
        <div v-if="!started" class="exam-qcard duel-ready">
          <p>준비되면 시작하세요. 시작하는 순간부터 시간이 흐르고, 상대가 들어오지 않아도 먼저 풀 수 있습니다.</p>
          <button type="button" class="exam-btn primary" @click="start">시작하기</button>
        </div>
        <template v-if="started && !done && q">
          <div class="exam-qhead"><span class="prog">{{ idx + 1 }} / {{ total }}</span><span class="prog">맞힘 {{ score }}</span></div>
          <div class="exam-pbar"><i :style="{ width: `${Math.round(idx / total * 100)}%` }" /></div>
          <QuestionCard :q="q" :picked="picked" :last="idx + 1 >= total" @choose="choose" @next="next" />
        </template>
        <p v-if="reportError" role="alert" class="exam-note">진행 기록 전송을 다시 시도하고 있습니다. 저장될 때까지 이 화면을 유지해 주세요.</p>
        <div v-if="started && done" :class="`exam-qcard duel-ready duel-result ${outcome}`">
          <span class="duel-result-icon" aria-hidden="true">{{ ICONS[outcome] }}</span>
          <h2>{{ TITLES[outcome] }}</h2>
          <div class="exam-score"><span class="big">{{ score }}</span><span class="of">/ {{ total }}문제</span></div>
          <p>{{ settled ? `우승: ${tiedTop.map(p => p.nickname).join(', ')}, ${top.score}점, ${fmt(top.seconds)}. 점수 우선, 동점이면 소요 시간으로 결정합니다.` : '참가자들이 모두 완료하면 승패가 표시됩니다. 혼자 푼 대결은 전적에 포함되지 않지만, 푼 문제는 풀이 기록에 들어갑니다.' }}</p>
          <p v-if="mine?.done">나의 기록, {{ fmt(mine.seconds) }}, {{ players.length }}명 참가</p>
          <div class="exam-actions">
            <RouterLink v-if="room.nextCode" class="exam-btn primary" :to="`/duel/${room.nextCode}`">열린 재대결 방으로 →</RouterLink>
            <button v-else type="button" class="exam-btn primary" :disabled="rematching" @click="rematch">{{ rematching ? '여는 중…' : '같은 사람들과 한 판 더' }}</button>
            <RouterLink class="exam-btn" to="/duel">새 대결 만들기</RouterLink>
          </div>
        </div>
      </div>
      <aside class="duel-board">
        <div class="duel-board-title">{{ !started ? '실시간 대기실' : '실시간 점수판' }} <span>{{ players.length }}명</span></div>
        <p v-if="players.length === 0" class="duel-wait">아직 시작한 사람이 없습니다.</p>
        <ol>
          <li v-for="(p, i) in players" :key="i" :class="p.me ? 'me' : ''">
            <span class="no">{{ p.started ? i + 1 : '-' }}</span>
            <span class="nick">{{ p.nickname }}<em v-if="p.me">나</em><small v-if="!p.me && tallyFor(p.nickname)">내 상대전적 {{ tallyFor(p.nickname) }}</small></span>
            <span class="st">{{ stateOf(p) }}</span>
            <b>{{ p.score }}</b>
          </li>
        </ol>
        <div class="duel-share">
          <span>친구에게 보낼 링크</span>
          <code>{{ link }}</code>
          <button type="button" class="exam-btn sm" @click="copy">{{ copied ? '복사됨' : '링크 복사' }}</button>
          <button type="button" class="exam-btn sm primary" @click="postInvite">채팅방에 올리기</button>
          <span v-if="invite" class="duel-invite-msg">{{ invite }}</span>
        </div>
      </aside>
    </div>
    <div v-if="showReview" class="duel-review">
      <div class="section-title">문제별 복기</div>
      <p class="exam-lede">
        {{ reviewers.length > 1
          ? '결과가 갈린 문제는 색으로 표시했습니다. 문제를 누르면 정답과 해설이 펼쳐집니다.'
          : '상대가 다 풀면 문제별로 누가 맞았는지 나란히 볼 수 있습니다. 문제를 누르면 정답과 해설이 펼쳐집니다.' }}
      </p>
      <div v-if="myWrong.length > 0" class="exam-actions">
        <span class="exam-note">틀린 {{ myWrong.length }}문제는 주제별 통합 문제집 오답노트에 자동으로 들어갔어요.</span>
        <RouterLink class="exam-btn" to="/topics">주제별 통합에서 다시 풀기 →</RouterLink>
      </div>
      <div class="exam-table-wrap">
        <table class="exam-table duel-review-table">
          <thead>
            <tr><th>#</th><th>문제</th><th v-for="(p, i) in reviewers" :key="i" class="mk">{{ p.me ? '나' : p.nickname }}</th></tr>
          </thead>
          <tbody>
            <template v-for="(x, n) in questions" :key="n">
              <tr :class="`${isSplit(n) ? 'split' : ''}${openRow === n ? ' open' : ''}`" @click="openRow = openRow === n ? null : n">
                <td class="num">{{ n + 1 }}</td>
                <td><b>{{ x.topic }}</b><span>{{ x.q }}</span></td>
                <td v-for="(p, i) in reviewers" :key="i" :class="`mk ${p.marks[n] === '1' ? 'r' : 'w'}`">{{ p.marks[n] === '1' ? '○' : '✕' }}</td>
              </tr>
              <tr v-if="openRow === n" class="detail">
                <td />
                <td :colspan="reviewers.length + 1">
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
