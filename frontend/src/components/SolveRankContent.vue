<script setup>
import { computed, ref, watch } from 'vue';
import { RouterLink } from 'vue-router';
import api from '../api';
import { visitorId } from '../track';
import { NICKNAME_MAX, cleanNickname, saveNickname, savedNickname } from '../nickname';
import { BANKS } from '../data/examQuestions';
import { syncAllProgress } from '../hooks/useExamProgress';
import { DAILY_BANK } from '../dailyPracticeRecords';
import { account } from '../sync';
import { useAccountToken } from '../hooks/useAccountToken';
import TierBadge from './TierBadge.vue';
import CookieIcon from './CookieIcon.vue';
import ProfileAvatar from './ProfileAvatar.vue';
import { usePublicLooks } from '../profileStore';
import ProfileName from './ProfileName.vue';
import RankMedal from './RankMedal.vue';
import TierGuide from './TierGuide.vue';

const MAX_RETRIES = 10;
const RETRY_DELAY_MS = 5000;

// 이 브라우저에 남은 풀이 기록에서 한 번이라도 푼 문제를 센다. 같은 문제를 여러 번 풀어도 한 문제다
function solvedCount() {
  let count = 0;
  try {
    for (const key of Object.keys(localStorage)) {
      if (key.startsWith('exam-progress:')) {
        try { count += Object.keys(JSON.parse(localStorage.getItem(key))?.stats || {}).length; } catch { /* 깨진 기록은 건너뛴다 */ }
      }
    }
  } catch {
    /* storage unavailable */
  }
  return count;
}

// 로그인해 있으면 다른 기기에서 푼 기록을 모두 받아 온다. 문제은행을 하나씩 열지 않아도 푼 문제 수가 맞게 나온다.
// 문제은행 수만큼 서버를 부르므로 한동안은 다시 하지 않는다
const SYNC_KEYS = [...BANKS.map(b => b.key), 'topics', 'bug-hunt', DAILY_BANK];
const SYNC_AT = 'sync:all-at';
const SYNC_EVERY_MS = 10 * 60 * 1000;

function pullOtherDevices() {
  if (!account()) return null;
  const key = `${SYNC_AT}:${account().id || account().nickname}`;
  const token = account().token;
  try {
    if (Date.now() - Number(sessionStorage.getItem(key) || 0) < SYNC_EVERY_MS) return null;
  } catch { /* storage unavailable */ }
  return syncAllProgress(SYNC_KEYS).then(result => {
    if (account()?.token === token) {
      try { sessionStorage.setItem(key, String(Date.now())); } catch { /* storage unavailable */ }
    }
    return result;
  });
}

function validRank(value) {
  const row = r => r && Number.isFinite(r.rank) && Number.isFinite(r.count) && typeof r.nickname === 'string';
  return value && Array.isArray(value.top) && value.top.every(row) && (!value.me || row(value.me));
}
function readRank(key) {
  try { const value = JSON.parse(localStorage.getItem(key)); return validRank(value) ? value : null; }
  catch { return null; }
}

const props = defineProps({ cacheKey: { type: String, required: true } });

const rank = ref(readRank(props.cacheKey));
const settledTick = ref(-1);
const expanded = ref(false);
const naming = ref(false);
const draft = ref('');
const error = ref('');
const tick = ref(0);
const failed = ref(false);
// 로그인 여부(아래 안내 문구용)
const token = useAccountToken();

watch([tick, () => props.cacheKey], ([at, cacheKey], _old, onCleanup) => {
  let stale = false;
  let timer;
  const id = visitorId();
  const count = solvedCount();
  // 로그인한 기기는 계정을 함께 알려, 같은 계정의 다른 기기와 순위에서 한 줄로 합쳐지게 한다
  const userToken = account()?.token;
  // 내 문제 수를 먼저 알린 뒤 순위를 받는다. 잠든 서버가 깨어나는 동안에도 기다렸다가 보여 준다
  const load = (attempt) => {
    const report = id && count > 0
      ? api.put('/rank/solved', { visitorId: id, count }, { headers: userToken ? { Authorization: `Bearer ${userToken}` } : {}, timeout: 180000 }).catch(() => {})
      : Promise.resolve();
    report
      .then(() => api.get('/rank/solved', { params: { all: true }, headers: { ...(id ? { 'X-Visitor-Id': id } : {}), ...(userToken ? { Authorization: `Bearer ${userToken}` } : {}) }, timeout: 180000 }))
      .then(res => {
        if (stale) return;
        if (!validRank(res.data)) throw new Error('Invalid ranking response');
        rank.value = res.data;
        failed.value = false;
        settledTick.value = at;
        try { localStorage.setItem(cacheKey, JSON.stringify(res.data)); } catch { /* display works without storage */ }
      })
      .catch(() => {
        if (stale) return;
        // 깨어나는 중인 서버는 요청을 한두 번 놓치기도 한다. 잠시 뒤 다시 받아 본다
        if (attempt < MAX_RETRIES) timer = setTimeout(() => load(attempt + 1), RETRY_DELAY_MS);
        else { failed.value = true; settledTick.value = at; }
      });
  };
  load(0);
  // 다른 기기 기록을 받아 푼 문제 수가 달라졌으면 순위를 다시 받는다
  pullOtherDevices()?.then(() => { if (!stale && solvedCount() !== count) tick.value += 1; }).catch(() => {});
  onCleanup(() => { stale = true; clearTimeout(timer); });
}, { immediate: true });

// 순위에 나온 사람들의 대표 아이콘(고른 사람만)
const looks = usePublicLooks(() => [...(rank.value?.top || []).map(r => r.nickname), rank.value?.me?.nickname]);
// 여러 번 다시 받아 봐도 순위를 주지 못하면 자리만 차지하지 않게 비워 둔다
const hidden = computed(() => failed.value && !rank.value);

function save() {
  const name = cleanNickname(draft.value);
  const id = visitorId();
  if (!name || !id) return;
  error.value = '';
  api.put('/profile', { visitorId: id, nickname: name }, { timeout: 20000 })
    .then(() => { saveNickname(name); naming.value = false; tick.value += 1; })
    .catch(err => { error.value = err.response?.data?.error || '저장하지 못했습니다.'; });
}
function startNaming() { draft.value = rank.value.nickname || savedNickname(); naming.value = true; }

// 5위 밖이면 내 기록을 목록 아래에 한 줄 덧붙인다
const me = computed(() => rank.value?.me);
const rows = computed(() => {
  const visible = rank.value ? (expanded.value ? rank.value.top : rank.value.top.slice(0, 5)) : [];
  return me.value && !visible.some(r => r.me) ? [...visible, { ...me.value, me: true }] : visible;
});
const statusText = computed(() => (settledTick.value !== tick.value ? '저장된 순위, 업데이트 중…' : failed.value ? '업데이트하지 못했어요, 마지막 순위 표시 중' : '최신 조회 결과'));
// React의 autoFocus 자리
const vFocus = { mounted: el => el.focus() };
</script>

<template>
  <aside v-if="!hidden" class="solve-rank">
    <div class="solve-rank-head">
      <div class="solve-rank-title"><h2><button class="solve-rank-toggle" type="button" :aria-expanded="expanded" aria-controls="solve-rank-results" @click="expanded = !expanded"><span class="solve-rank-icon"><CookieIcon tier="GOLD" /></span> {{ expanded ? '전체 순위' : '순위' }} <small>{{ expanded ? '접기 ↑' : '전체 보기 ↓' }}</small></button></h2><TierGuide /></div>
      <p v-if="rank && Number.isFinite(rank.totalSolved)" class="solve-rank-total" :aria-label="`전체 총 ${rank.totalSolved.toLocaleString()}문제 풀이 완료`">전체 <strong>{{ rank.totalSolved.toLocaleString() }}</strong>문제</p>
    </div>

    <p v-if="rank" class="solve-rank-empty" role="status">{{ statusText }}</p>
    <div id="solve-rank-results" :class="expanded ? 'solve-rank-expanded' : undefined">
      <p v-if="!rank" class="solve-rank-empty">순위를 불러오는 중...</p>
      <p v-if="rank && rows.length === 0" class="solve-rank-empty">아직 순위가 없습니다. 첫 번째로 이름을 올려 보세요.</p>
      <ol v-if="rows.length > 0" class="solve-rank-list">
        <li v-for="r in rows" :key="r.rank" :class="r.me ? 'me' : ''">
          <span class="solve-rank-no"><RankMedal :rank="r.rank" /></span>
          <span class="solve-rank-name"><ProfileAvatar :look="looks[r.nickname]" :size="22" /><span class="solve-rank-nickname" :title="r.nickname"><ProfileName :nickname="r.nickname" /></span><TierBadge :tier="r.tier" :division="r.division" /><em v-if="r.me">나</em></span>
          <span class="solve-rank-count">{{ r.count.toLocaleString() }}문제</span>
        </li>
      </ol>

      <p v-if="rank && !me" class="solve-rank-empty"><RouterLink to="/exam">한 세트 풀고</RouterLink> 순위에 올라 보세요.</p>
    </div>

    <template v-if="rank">
      <form v-if="naming" class="solve-rank-nick" @submit.prevent="save">
        <input v-focus :value="draft" :maxlength="NICKNAME_MAX" placeholder="순위에 보일 닉네임" aria-label="닉네임" @input="draft = $event.target.value">
        <button type="submit">저장</button>
        <button type="button" @click="naming = false">취소</button>
        <span v-if="error" class="solve-rank-error" role="alert">{{ error }}</span>
      </form>
      <div v-else class="solve-rank-nick">
        <span>
          <template v-if="rank.nickname">내 닉네임 <b>{{ rank.nickname }}</b></template>
          <template v-else-if="me">익명 닉네임 <b>{{ me.nickname }}</b></template>
          <template v-else>닉네임을 정하지 않으면 익명 닉네임으로 나옵니다.</template>
        </span>
        <button v-if="!rank.account" type="button" @click="startNaming">
          {{ rank.nickname ? '바꾸기' : '닉네임 정하기' }}
        </button>
      </div>
    </template>
    <!-- 로그인하지 않은 기기는 순위에 따로 나온다. 같은 계정으로 로그인하면 한 줄로 합쳐진다 -->
    <p v-if="rank && me && !rank.account && !token" class="solve-rank-empty">폰과 PC가 따로 나오나요? <RouterLink to="/exam">같은 계정으로 로그인</RouterLink>하면 합쳐집니다.</p>
  </aside>
</template>
