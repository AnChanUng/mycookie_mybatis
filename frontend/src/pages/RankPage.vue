<script setup>
import { computed, onMounted, onUnmounted, ref, useTemplateRef, watch } from 'vue';
import { RouterLink } from 'vue-router';
import api from '../api';
import { account } from '../sync';
import { useAccountToken } from '../hooks/useAccountToken';
import { visitorId } from '../track';
import TierBadge from '../components/TierBadge.vue';
import ProfileAvatar from '../components/ProfileAvatar.vue';
import { usePublicLooks } from '../profileStore';
import ProfileName from '../components/ProfileName.vue';
import RankMedal from '../components/RankMedal.vue';
import '../components/HomeRank.css';
import './RankPage.css';

// 전체 순위. 첫 화면 순위 카드의 "전체 보기"에서 온다. 푼 문제 수 기준, 같은 문제를 여러 번 풀어도 1문제다
// 순위는 한 번에 받고, 화면에는 PAGE줄씩 그리다가 목록 끝이 보이면 다음 줄을 이어 그린다
const PAGE = 50;
const hasObserver = 'IntersectionObserver' in window;

// 전체 순위는 서버 계산이 오래 걸릴 때가 있어, 첫 화면이 저장해 둔 상위 순위를 먼저 보여 준다
function initialState() {
  try {
    const cached = JSON.parse(localStorage.getItem('home-rank:v1'));
    if (cached && Array.isArray(cached.top)) return { loading: true, error: false, data: cached };
  } catch { /* 저장소를 못 쓰면 빈 화면에서 시작 */ }
  return { loading: true, error: false, data: null };
}
const state = ref(initialState());
const query = ref('');
const limit = ref(PAGE);

const controller = new AbortController();
onMounted(() => {
  const headers = { 'X-Visitor-Id': visitorId(), ...(account() ? { Authorization: `Bearer ${account().token}` } : {}) };
  api.get('/rank/solved', { params: { all: true }, headers, signal: controller.signal, timeout: 90000 })
    .then(({ data }) => { state.value = { loading: false, error: false, data }; })
    .catch(() => { if (!controller.signal.aborted) state.value = { loading: false, error: true, data: state.value.data }; });
});

// 로그인, 로그아웃하면 '나' 표시를 다시 계산한다
const token = useAccountToken();
const myName = computed(() => { void token.value; return account()?.nickname; });
const rows = computed(() => (state.value.data?.top || []).map(r => ({ ...r, me: r.me || (!!myName.value && r.nickname === myName.value) })));
const looks = usePublicLooks(() => rows.value.map(r => r.nickname));
const shown = computed(() => {
  const word = query.value.trim().toLowerCase();
  return rows.value.filter(r => r.nickname.toLowerCase().includes(word));
});
const me = computed(() => rows.value.find(r => r.me) || state.value.data?.me);
const hasMore = computed(() => shown.value.length > limit.value);
function search(event) { query.value = event.target.value; limit.value = PAGE; }

// 목록 끝 표시가 화면 가까이 오면 다음 묶음을 그린다. 한 번 늘린 뒤에는 새 줄이 그려질 때까지 다시 늘리지 않는다
const sentinel = useTemplateRef('sentinel');
let growing = false;
let io = null;
function observe() {
  io?.disconnect(); io = null;
  growing = false;
  const el = sentinel.value;
  if (!el || !hasMore.value || !hasObserver) return;
  io = new IntersectionObserver(([entry]) => {
    if (!entry.isIntersecting || growing) return;
    growing = true;
    limit.value += PAGE;
  }, { rootMargin: '400px 0px' });
  io.observe(el);
}
// 새 줄이 그려진 뒤(flush: 'post')에 목록 끝을 다시 지켜본다
onMounted(observe);
watch([hasMore, limit], observe, { flush: 'post' });
onUnmounted(() => { controller.abort(); io?.disconnect(); });
</script>

<template>
  <div class="rk fade-in">
    <header class="page-header">
      <RouterLink to="/" class="back-link">← 홈으로</RouterLink>
      <h1>전체 순위</h1>
      <p>지금까지 푼 문제 수로 정해요. 같은 문제를 여러 번 풀어도 1문제로 세요.</p>
    </header>

    <div v-if="state.data" class="rk-summary">
      <div><span>참여</span><b>{{ (state.data.totalSolvers || 0).toLocaleString() }}명</b></div>
      <div><span>함께 푼 문제</span><b>{{ (state.data.totalSolved || 0).toLocaleString() }}</b></div>
      <div><span>내 순위</span><b>{{ me ? `${me.rank}위` : '–' }}</b></div>
    </div>

    <!-- 한글 조합 중에도 바로 찾도록 v-model 대신 :value + @input -->
    <input class="rk-search" type="search" placeholder="닉네임 찾기" aria-label="닉네임 찾기" :value="query" @input="search">

    <div class="hr rk-card">
      <p v-if="state.loading" :class="state.data ? 'rk-loading' : 'hr-empty'" role="status">{{ state.data ? '전체 순위를 불러오는 중… 지금은 상위 순위만 보여요.' : '순위를 불러오는 중… 서버가 깨어나는 데 시간이 걸릴 수 있어요.' }}</p>
      <p v-if="state.error" class="hr-empty" role="alert">순위를 불러오지 못했어요. 새로고침해 주세요.</p>
      <p v-if="state.data && !state.loading && !shown.length" class="hr-empty">{{ query.trim() ? '찾는 닉네임이 없어요.' : '아직 순위에 오른 사람이 없어요. 문제를 풀면 여기에 올라가요.' }}</p>
      <ol class="hr-list rk-list">
        <li v-for="r in shown.slice(0, limit)" :key="`${r.rank}-${r.nickname}`" :class="['hr-row', 'rk-row', { me: r.me }, r.rank <= 3 ? `t${r.rank}` : '']" :value="r.rank">
          <span class="hr-rank"><RankMedal :rank="r.rank" /></span>
          <TierBadge :tier="r.tier" :division="r.division" />
          <span class="hr-name"><ProfileAvatar :look="looks[r.nickname]" :size="24" /><ProfileName :nickname="r.nickname" /><em v-if="r.me">나</em></span>
          <span class="rk-tier">{{ r.tierName }}</span>
          <b class="hr-count">{{ Number(r.count).toLocaleString() }}<small>문제</small></b>
        </li>
      </ol>
    </div>
    <div v-if="hasMore" ref="sentinel" class="rk-more" role="status">
      <span class="rk-spinner" aria-hidden="true" />다음 순위를 보여 주는 중… ({{ limit.toLocaleString() }}/{{ shown.length.toLocaleString() }})
      <button v-if="!hasObserver" type="button" @click="limit += PAGE">더 보기</button>
    </div>
    <p v-if="!hasMore && !state.loading && shown.length > PAGE" class="rk-end">{{ query.trim() ? `찾은 ${shown.length.toLocaleString()}명을 모두 봤어요.` : `${shown.length.toLocaleString()}명 모두 봤어요.` }}</p>
  </div>
</template>
