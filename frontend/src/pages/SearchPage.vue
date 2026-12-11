<script setup>
import { computed, ref, watch } from 'vue';
import { RouterLink, useRoute } from 'vue-router';
import api from '../api';
import { COMPANIES, NCS, allQuestions, companyPath } from '../data/examQuestions';
import ReviewCard from './ReviewCard.vue';
import DocResult from './DocResult.vue';
import './SearchPage.css';

const LIMIT = 50;
// 입력을 멈추고 이만큼 지나면 서버에 묻는다. 서버가 이 시간 안에 답하지 않으면 브라우저 검색 결과를 그대로 둔다
const DEBOUNCE_MS = 250;
const SERVER_TIMEOUT_MS = 3000;

// 종류 탭. 서버가 종류별 맞는 수(counts)를 주면 탭에 숫자를 붙인다
const KINDS = [
  { key: 'all', label: '전체' },
  { key: 'question', label: '문제' },
  { key: 'note', label: '전공노트' },
  { key: 'web', label: '웹노트' },
];
const KIND_LABEL = { note: '전공노트', web: '웹노트' };
// 기업 기술블로그 글은 검색에 넣지 않는다(기술블로그 화면에서만 원문 링크로 소개한다). 예전 서버가 보내도 버린다
const SHOWN = item => !item.kind || item.kind in KIND_LABEL || item.kind === 'question';

// 모든 문제은행을 한 목록으로 펴고, 검색용으로 문제, 보기, 해설, 토픽을 한 줄로 합쳐 둔다
const BANKS = [
  ...COMPANIES.filter(c => c.ready).map(c => ({ bank: c, to: companyPath(c) })),
  { bank: NCS, to: '/ncs' },
];
const INDEX = BANKS.flatMap(({ bank, to }) =>
  allQuestions(bank).map(q => ({
    q, bank, to,
    key: `${bank.key}:${q.id}`,
    text: [q.topic, q.ctx, q.code, q.q, ...(q.o || []), q.ans, ...(q.pts || []), q.e].filter(Boolean).join('\n').toLowerCase(),
  })));
const BY_KEY = new Map(INDEX.map(x => [x.key, x]));

// 서버 검색(GET /api/v1/search, PostgreSQL pg_trgm)이 문제, 전공노트, 웹노트를 관련도 순으로 찾고,
// 서버가 꺼졌거나 느리면 브라우저에서 문제만 찾는다(docs/search.md)

// 머리말 검색창의 "전체 결과 보기"는 /search?q=검색어로 온다
const route = useRoute();
const firstQ = route.query.q;
const input = ref((Array.isArray(firstQ) ? firstQ[0] : firstQ) || '');
const kind = ref('all');
const server = ref({ query: '', kind: 'all', items: null, total: 0, counts: null, fuzzy: false, failed: false });
const query = computed(() => input.value.trim().replace(/\s+/g, ' ').toLowerCase());
// 띄어 쓴 단어가 모두 들어 있는 문제만 남긴다(서버를 쓸 수 없을 때와 서버 답을 기다리는 동안 보여 준다)
const words = computed(() => (query.value ? query.value.split(' ') : []));
const localHits = computed(() => (words.value.length ? INDEX.filter(x => words.value.every(w => x.text.includes(w))) : []));

watch([query, kind], ([q, k], _old, onCleanup) => {
  if (!q || q.length > 100) return;
  const controller = new AbortController();
  const timer = setTimeout(() => {
    api.get('/search', { params: { q, kind: k }, signal: controller.signal, timeout: SERVER_TIMEOUT_MS })
      .then(({ data }) => {
        // 문제는 화면에 있는 문제은행에서 찾아 해설까지 그대로 보여 주고, 화면에 없는 문제는 건너뛴다
        const items = (data.items || []).filter(SHOWN)
          .map(item => (item.kind && item.kind !== 'question' ? { item } : { item, local: BY_KEY.get(`${item.bank}:${item.id}`) }))
          .filter(x => x.item.kind && x.item.kind !== 'question' ? !!x.item.url : !!x.local);
        server.value = { query: q, kind: k, items, total: data.total ?? items.length, counts: data.counts || null, fuzzy: !!data.fuzzy, failed: false };
      })
      .catch(() => { if (!controller.signal.aborted) server.value = { query: q, kind: k, items: null, total: 0, counts: null, fuzzy: false, failed: true }; });
  }, DEBOUNCE_MS);
  onCleanup(() => { clearTimeout(timer); controller.abort(); });
}, { immediate: true });

const sameSearch = computed(() => server.value.query === query.value && server.value.kind === kind.value);
const fromServer = computed(() => sameSearch.value && server.value.items !== null);
const fellBack = computed(() => sameSearch.value && server.value.failed);
// 서버 답이 없으면 브라우저 검색(문제만). 노트 탭에서는 서버 답을 기다린다
const questionKind = computed(() => kind.value === 'all' || kind.value === 'question');
const localItems = computed(() => (questionKind.value ? localHits.value.map(local => ({ item: { kind: 'question' }, local })) : []));
const items = computed(() => (fromServer.value ? server.value.items : localItems.value));
const total = computed(() => (fromServer.value ? Math.max(server.value.total, items.value.length) : localItems.value.length));
const counts = computed(() => (fromServer.value || (server.value.query === query.value && server.value.counts) ? server.value.counts : null));
const unit = computed(() => (kind.value === 'question' || (!fromServer.value && kind.value === 'all') ? '문제' : '건'));
const tabCount = key => (key === 'all' ? KINDS.reduce((sum, x) => sum + (counts.value[x.key] ?? 0), 0) : counts.value[key] ?? 0);
// React의 autoFocus 자리
const vFocus = { mounted: el => el.focus() };
</script>

<template>
  <div class="fade-in">
    <div class="page-header">
      <RouterLink to="/" class="back-link">← 홈으로</RouterLink>
      <h1>검색</h1>
      <p>문제은행 {{ INDEX.length }}문항과 전공노트, 웹노트에서 찾습니다. 단어를 띄어 쓰면 모두 들어 있는 글만 나오고, 관련 깊은 글이 먼저 나옵니다.</p>
    </div>

    <!-- v-model은 한글 조합 중에 값을 바꾸지 않아, 치는 대로 찾도록 :value + @input 으로 받는다 -->
    <input
      v-focus
      class="exam-search"
      type="search"
      :value="input"
      placeholder="예: 교착상태, 정규화, TCP 흐름제어, 멱등성"
      maxlength="100"
      @input="input = $event.target.value"
    >

    <div v-if="words.length > 0" class="sr-tabs" role="tablist" aria-label="검색 종류">
      <button v-for="k in KINDS" :key="k.key" type="button" role="tab" :aria-selected="kind === k.key" :class="kind === k.key ? 'on' : ''" @click="kind = k.key">
        {{ k.label }}<small v-if="counts">{{ tabCount(k.key) }}</small>
      </button>
    </div>

    <p v-if="words.length === 0" class="exam-note">시험 직전에 헷갈리는 개념을 검색해서 관련 문제와 노트를 빠르게 훑어볼 수 있습니다.</p>
    <template v-else-if="items.length === 0">
      <div v-if="fellBack && !questionKind" class="empty"><div class="empty-icon">🔎</div>지금은 이 종류를 찾을 수 없어요. 잠시 뒤에 다시 해 주세요.</div>
      <p v-else-if="!fromServer && !questionKind" class="exam-note">찾는 중…</p>
      <div v-else class="empty"><div class="empty-icon">🔎</div>"{{ input.trim() }}"에 맞는 결과가 없습니다.</div>
    </template>
    <template v-else>
      <p class="exam-note exam-search-count">
        {{ fromServer && server.fuzzy ? '글자 그대로 맞는 글이 없어 비슷한 말이 들어 있는 글을 보여 줍니다. ' : '' }}{{ total }}{{ unit }}{{ total > LIMIT ? ` 중 앞의 ${LIMIT}${unit}만 보여 줍니다. 단어를 더 넣어 좁혀 보세요.` : '' }}{{ fellBack ? ' 지금은 기본 검색으로 문제만 찾았습니다.' : '' }}
      </p>
      <div class="exam-review sr-list">
        <template v-for="{ item, local } in items.slice(0, LIMIT)" :key="local ? local.key : `${item.kind}:${item.bank}:${item.id}`">
          <!-- 원본의 extra(JSX) prop은 #extra 슬롯으로 넘긴다 -->
          <ReviewCard v-if="local" :q="local.q" :sections="local.bank.sections">
            <template #extra><span v-if="item.match === 'meaning'" class="sr-meaning">뜻이 비슷함</span><RouterLink :to="local.to" class="exam-chip exam-search-bank">{{ local.bank.name }} →</RouterLink></template>
          </ReviewCard>
          <DocResult v-else :item="item" />
        </template>
      </div>
    </template>
  </div>
</template>
