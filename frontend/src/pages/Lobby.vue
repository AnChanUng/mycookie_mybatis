<script setup>
import { computed, onMounted, onUnmounted, ref, shallowRef } from 'vue';
import { RouterLink, useRouter } from 'vue-router';
import api from '../api';
import { TOPICS } from '../data/topicBank';
import { visitorId } from '../track';
import { SIZE, SLOW, clock, fmt, requestKey, shuffle, subjectName } from './duelShared';

const RESULT_TEXT = { win: '승리', loss: '패배', draw: '무승부' };

const router = useRouter();
const subject = ref('all');
const busy = ref(false);
const error = ref('');
const join = ref('');
const rooms = shallowRef(null); // 지금 열려 있는 단체전
const record = shallowRef(null);
const recordError = ref(false);

let alive = true;
let timer = null;
onMounted(() => {
  api.get('/duels/record', { ...SLOW, headers: { 'X-Visitor-Id': visitorId() } })
    .then(({ data }) => { if (alive) record.value = data; })
    .catch(() => { if (alive) recordError.value = true; });

  // 열린 단체전 목록은 몇 초마다 새로 받는다
  const load = () => api.get('/duels/open', { timeout: 20000 })
    .then(({ data }) => { if (alive && Array.isArray(data)) rooms.value = data; })
    .catch(() => { if (alive) rooms.value = rooms.value || []; });
  load();
  timer = setInterval(load, 5000);
});
onUnmounted(() => { alive = false; clearInterval(timer); });

// open이면 목록에 올라가 누구나 들어오는 단체전, 아니면 링크를 받은 사람만 들어오는 방
// 같은 과목, 같은 방식으로 다시 누르면(응답을 못 받은 경우 등) 같은 요청 키와 문제를 보내 방이 두 번 생기지 않게 한다
let attempt = null;
const create = async (open) => {
  busy.value = true;
  error.value = '';
  if (attempt?.subject !== subject.value || attempt?.open !== open) {
    const pool = TOPICS.questions.filter(q => subject.value === 'all' || q.sec === subject.value);
    attempt = { subject: subject.value, open, key: requestKey(), questionIds: shuffle(pool).slice(0, SIZE).map(q => q.id) };
  }
  const title = subjectName(subject.value);
  const { key, questionIds } = attempt;
  try {
    const { data } = await api.post('/duels', { questionIds, open, title }, { ...SLOW, headers: { 'Idempotency-Key': key } });
    attempt = null;
    router.push(`/duel/${data.code}`);
  } catch {
    error.value = '방을 만들지 못했습니다. 서버가 깨어나는 중일 수 있으니 잠시 뒤에 다시 눌러 주세요.';
    busy.value = false;
  }
};
const enter = () => { if (join.value.trim()) router.push(`/duel/${join.value.trim().toUpperCase()}`); };

const lobbyName = computed(() => subjectName(subject.value));
// 받침이 없거나 ㄹ 받침이면 "로", 그 밖의 받침이면 "으로"
const lobbyNameRo = computed(() => {
  const code = lobbyName.value.charCodeAt(lobbyName.value.length - 1) - 0xac00;
  const final = code >= 0 && code < 11172 ? code % 28 : 0;
  return lobbyName.value + (final === 0 || final === 8 ? '로' : '으로');
});
const rate = computed(() => (record.value?.total ? Math.round(record.value.wins / record.value.total * 100) : 0));
</script>

<template>
  <div class="fade-in dl">
    <RouterLink to="/" class="back-link">← 홈으로</RouterLink>

    <!-- 첫 화면: 나 VS 친구, 링크 하나로 바로 붙는 느낌 -->
    <section class="dl-hero">
      <div class="dl-hero-text">
        <p class="dl-eyebrow">실시간 CS 대결</p>
        <h1>친구랑 한 판, <br>누가 더 잘 알까?</h1>
        <p class="dl-sub">같은 {{ SIZE }}문제를 동시에 풀어요. 많이 맞힌 사람이 이기고, 같으면 더 빨리 끝낸 사람이 이겨요. 혼자서도 풀 수 있고, 푼 문제는 풀이 기록에 들어가요.</p>
      </div>
      <div class="dl-versus" aria-hidden="true">
        <span class="dl-player me"><i>🍪</i><b>나</b></span>
        <span class="dl-vs">VS</span>
        <span class="dl-player you"><i>🔥</i><b>친구</b></span>
      </div>
    </section>

    <section class="dl-panel" aria-label="대결 만들기">
      <h2>1. 과목 고르기</h2>
      <div class="dl-subjects">
        <button type="button" :class="subject === 'all' ? 'on' : ''" @click="subject = 'all'">전체</button>
        <button v-for="(sec, k) in TOPICS.sections" :key="k" type="button" :class="subject === k ? 'on' : ''" @click="subject = k">{{ sec.name }}</button>
      </div>
      <h2>2. 방식 고르기</h2>
      <div class="dl-modes">
        <button type="button" class="dl-mode friend" :disabled="busy" @click="create(false)">
          <span class="dl-mode-icon" aria-hidden="true">🤝</span>
          <b>1:1 친구 대결</b>
          <small>방을 만들고 링크를 보내면 친구가 바로 들어와요</small>
          <span class="dl-mode-go">{{ busy ? '방 만드는 중…' : `${lobbyNameRo} 방 만들기 →` }}</span>
        </button>
        <button type="button" class="dl-mode solo" :disabled="busy" @click="router.push(`/duel/solo?s=${subject}`)">
          <span class="dl-mode-icon" aria-hidden="true">🎯</span>
          <b>혼자 풀기</b>
          <small>상대 없이 바로 시작해요. 내 최고 기록을 넘어 보세요</small>
          <span class="dl-mode-go">{{ `${lobbyName} 바로 풀기 →` }}</span>
        </button>
        <button type="button" class="dl-mode crowd" :disabled="busy" @click="create(true)">
          <span class="dl-mode-icon" aria-hidden="true">🏟️</span>
          <b>단체전</b>
          <small>누구나 들어오는 방. 여럿이 함께 순위를 겨뤄요</small>
          <span class="dl-mode-go">{{ busy ? '방 만드는 중…' : '단체전 열기 →' }}</span>
        </button>
      </div>
      <p v-if="error" class="exam-note">{{ error }}</p>
      <form class="dl-join" @submit.prevent="enter">
        <span>친구한테 방 번호를 받았나요?</span>
        <input v-model="join" type="text" placeholder="방 번호 6자리" aria-label="방 번호" maxlength="8">
        <button type="submit" :disabled="!join.trim()">들어가기</button>
      </form>
    </section>

    <div class="dl-grid">
      <section class="dl-card" aria-label="열려 있는 단체전">
        <h2>지금 열린 단체전 <em v-if="rooms?.length > 0" class="dl-live">{{ rooms.length }}</em></h2>
        <p v-if="rooms === null" class="dl-empty">목록을 불러오는 중…</p>
        <p v-if="rooms?.length === 0" class="dl-empty">지금 열린 단체전이 없어요. 하나 열어 보세요!</p>
        <ul v-if="rooms?.length > 0" class="dl-rooms">
          <li v-for="r in rooms" :key="r.code"><RouterLink :to="`/duel/${r.code}`">
            <span><b>{{ r.title || '대결' }}</b><small>{{ r.total }}문제, {{ clock(r.createdAt) }}에 열림</small></span>
            <span class="dl-room-players">{{ r.players }}명</span>
            <span class="dl-room-go">참가</span>
          </RouterLink></li>
        </ul>
      </section>

      <section class="dl-card" aria-label="누적 대결 전적">
        <h2>나의 누적 전적</h2>
        <p v-if="!record" class="dl-empty">{{ recordError ? '전적을 불러오지 못했습니다. 새로고침해 주세요.' : '전적을 불러오는 중…' }}</p>
        <template v-if="record">
          <div class="dl-record">
            <div class="dl-rate" :style="{ '--rate': `${rate * 3.6}deg` }"><b>{{ rate }}%</b><small>승률</small></div>
            <dl>
              <div class="win"><dt>승</dt><dd>{{ record.wins }}</dd></div>
              <div class="loss"><dt>패</dt><dd>{{ record.losses }}</dd></div>
              <div><dt>무</dt><dd>{{ record.draws }}</dd></div>
              <div><dt>총</dt><dd>{{ record.total }}</dd></div>
            </dl>
          </div>
          <ul v-if="record.recent.length > 0" class="dl-recent">
            <li v-for="r in record.recent" :key="r.code"><RouterLink :to="`/duel/${r.code}`">
              <strong :class="r.result">{{ RESULT_TEXT[r.result] }}</strong>
              <span>{{ r.score }}점, {{ fmt(r.seconds) }}</span><small>{{ r.code }}</small>
            </RouterLink></li>
          </ul>
          <p v-if="!record.total" class="dl-empty">첫 대결을 끝내면 여기에 전적이 쌓여요.</p>
          <p class="dl-note">현재 브라우저 기준, 2명 이상이 모두 끝낸 대결만 셉니다</p>
        </template>
      </section>
    </div>
  </div>
</template>
