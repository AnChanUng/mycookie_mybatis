<script setup>
import { computed, reactive, ref, onMounted, onUnmounted, watch } from 'vue';
import { RouterLink, useRoute, useRouter } from 'vue-router';
import api from '../api';
import HubHeader from '../components/HubHeader.vue';
import { addToShelf, clearShelf, loadShelf, SHELF_KEYS, toggleShelf } from '../techBlogShelf';
import { brandColor } from './techBlogBrand';
import ArticleRow from './ArticleRow.vue';
import FeaturedCard from './FeaturedCard.vue';
import GroupedList from './GroupedList.vue';
import './TechBlogs.css';

// 기술 블로그(/tech-blogs). 국내 IT 기업 기술 블로그의 새 글을 서버가 매일 모아 두면(RSS) 최신순으로 읽기 좋게 보여 준다.
// 제목 · 짧은 요약 · 날짜만 보여 주고 원문은 새 탭에서 연다. "나중에 읽기"와 "읽은 글"은 이 기기에 기억한다.
// 위쪽에서 기술블로그와 뉴스룸(기업의 서비스, 실적, 채용 소식)을 고른다(?kind=newsroom). 예전 기업 소식(/news)은 이 화면의 뉴스룸으로 넘어온다.
// 주소의 ?kind=, ?company=, ?q=, ?tab=으로 종류, 회사, 검색어, 탭을 바로 열 수 있다
const PAGE_SIZE = 20;
const KINDS = [
  { key: 'tech', label: '기술블로그', title: '기업 기술블로그', eyebrow: '웹 기본기', example: 'Kafka, 테스트',
    desc: '국내 IT 기업 기술블로그의 새 글을 매일 아침 모아 최신순으로 보여 드려요. 제목을 누르면 원문이 새 탭에서 열립니다.' },
  { key: 'newsroom', label: '뉴스룸', title: '기업 뉴스룸', eyebrow: '기업 분석', example: '채용, AI',
    desc: '기업 뉴스룸의 새 소식(서비스, 실적, 채용)을 매일 아침 모아요. 지원할 회사를 알아보거나 면접을 준비할 때 읽어 보세요.' },
];
const TABS = [
  { key: 'new', label: '새 글' },
  { key: 'saved', label: '나중에 읽기' },
  { key: 'read', label: '읽은 글' },
];
const params = (kind, page, company, q) => ({ kind, page, size: PAGE_SIZE, ...(company ? { company } : {}), ...(q ? { q } : {}) });

const route = useRoute();
const router = useRouter();
// 같은 이름이 여러 번 오면 첫 값을 쓴다(URLSearchParams.get 과 같게)
const param = name => { const v = route.query[name]; return (Array.isArray(v) ? v[0] : v) || ''; };
const kindInfo = computed(() => KINDS.find(k => k.key === param('kind')) || KINDS[0]);
const kind = computed(() => kindInfo.value.key);
const company = computed(() => param('company'));
const q = computed(() => param('q').trim().slice(0, 50));
const tab = computed(() => (TABS.some(t => t.key === param('tab')) ? param('tab') : 'new'));
// 주소의 쿼리만 바꾼다(기록을 쌓지 않는다). 연달아 불러도 앞의 변경을 잃지 않게 마지막으로 보낸 쿼리에서 이어 간다
let pendingQuery = null;
const update = changes => {
  const next = { ...(pendingQuery || route.query) };
  for (const [k, v] of Object.entries(changes)) { if (v) next[k] = v; else delete next[k]; }
  pendingQuery = next;
  router.replace({ query: next, hash: route.hash }).finally(() => { if (pendingQuery === next) pendingQuery = null; });
};

// 검색창은 글자를 칠 때마다 요청하지 않고, 잠깐 멈추면 주소의 q를 바꾼다
const draft = ref(q.value);
watch([draft, q], (_now, _before, onCleanup) => {
  const value = draft.value.trim();
  if (value === q.value) return;
  const timer = setTimeout(() => update({ q: value, tab: '' }), 350);
  onCleanup(() => clearTimeout(timer));
});

// 이 기기에 기억한 나중에 읽기 · 읽은 글. 다른 탭에서 바꿔도 따라온다
const shelf = reactive({ saved: loadShelf('saved'), read: loadShelf('read') });
const syncShelf = e => { if (!e.key || Object.values(SHELF_KEYS).includes(e.key)) { shelf.saved = loadShelf('saved'); shelf.read = loadShelf('read'); } };
onMounted(() => window.addEventListener('storage', syncShelf));
onUnmounted(() => window.removeEventListener('storage', syncShelf));
const savedUrls = computed(() => new Set(shelf.saved.map(a => a.url)));
const readUrls = computed(() => new Set(shelf.read.map(a => a.url)));
const onOpen = item => { shelf.read = addToShelf('read', item); };
const onToggleSave = item => { shelf.saved = toggleShelf('saved', item); };
const clearRead = () => { if (window.confirm('읽은 글 표시를 모두 지울까요?')) shelf.read = clearShelf('read'); };
// 원본은 onOpen · onToggleSave 도 같이 넘겼다. Vue 에서는 이벤트(@open, @toggle-save)로 받는다
const rowProps = item => ({ saved: savedUrls.value.has(item.url), read: readUrls.value.has(item.url) });

// key는 지금 담긴 목록이 어느 회사 · 검색어의 것인지 나타낸다. 바뀌면 key가 달라져 "불러오는 중"이 된다
const listKey = computed(() => `${kind.value}\n${company.value}\n${q.value}`);
const state = ref({ key: null, items: [], page: 0, hasMore: false, total: 0, companies: [], error: false });
const attempt = ref(0);
const more = ref({ loading: false, error: false });
const now = Date.now();

watch([listKey, attempt], (_now, _before, onCleanup) => {
  let alive = true;
  const key = listKey.value, c = company.value, word = q.value;
  api.get('/news', { params: params(kind.value, 0, c, word), timeout: 15000 })
    .then(({ data }) => {
      if (!alive) return;
      const s = state.value;
      state.value = {
        key, items: data.items || [], page: data.page || 0, hasMore: !!data.hasMore, total: data.total || 0,
        companies: Array.isArray(data.companies) && data.companies.length ? data.companies : s.companies, error: false,
      };
    })
    .catch(e => {
      if (!alive) return;
      // 목록에 없는 회사나 너무 긴 검색어가 주소에 들어왔으면 지우고 다시 불러온다
      if (e?.response?.status === 400 && (c || word)) { update({ company: '', q: '' }); draft.value = ''; return; }
      state.value = { ...state.value, key, items: [], error: true };
    });
  onCleanup(() => { alive = false; });
}, { immediate: true });

const loading = computed(() => state.value.key !== listKey.value);
const items = computed(() => (loading.value ? [] : state.value.items));
const hasMore = computed(() => state.value.hasMore);
const total = computed(() => state.value.total);
const companies = computed(() => state.value.companies);
const error = computed(() => state.value.error);

const loadMore = async () => {
  more.value = { loading: true, error: false };
  const key = listKey.value;
  try {
    const { data } = await api.get('/news', { params: params(kind.value, state.value.page + 1, company.value, q.value), timeout: 15000 });
    const s = state.value;
    if (s.key === key) state.value = { ...s, items: [...s.items, ...(data.items || [])], page: data.page, hasMore: !!data.hasMore, total: data.total || s.total };
    more.value = { loading: false, error: false };
  } catch {
    more.value = { loading: false, error: true };
  }
};
const retry = () => { state.value = { ...state.value, key: null, error: false }; attempt.value += 1; };

// 처음 화면(회사 · 검색 없이 새 글)에서는 가장 새 글 셋을 크게 보여 준다
const showFeatured = computed(() => tab.value === 'new' && !company.value && !q.value && items.value.length > 3);
const featured = computed(() => (showFeatured.value ? items.value.slice(0, 3) : []));
const rest = computed(() => (showFeatured.value ? items.value.slice(3) : items.value));
const counts = computed(() => ({ new: null, saved: shelf.saved.length, read: shelf.read.length }));

const pickKind = k => { update({ kind: k.key === 'tech' ? '' : k.key, company: '', q: '', tab: '' }); draft.value = ''; };
const showAll = () => { update({ company: '', q: '' }); draft.value = ''; };
</script>

<template>
  <div class="tb fade-in">
    <HubHeader art="news" tone="var(--tone-news)" :back="{ to: '/web', label: '웹 개발' }" :eyebrow="kindInfo.eyebrow" :title="kindInfo.title" :desc="kindInfo.desc" />

    <div class="tb-kinds" role="group" aria-label="글 종류">
      <button v-for="k in KINDS" :key="k.key" type="button" :aria-pressed="kind === k.key" :class="kind === k.key ? 'on' : ''"
        @click="pickKind(k)">{{ k.label }}</button>
    </div>

    <div class="tb-toolbar">
      <div class="tb-tabs" role="group" aria-label="보기">
        <button v-for="t in TABS" :key="t.key" type="button" :aria-pressed="tab === t.key" :class="tab === t.key ? 'on' : ''"
          @click="update({ tab: t.key === 'new' ? '' : t.key })">{{ t.label }}<span v-if="counts[t.key]" class="tb-tab-count">{{ counts[t.key] }}</span></button>
      </div>
      <label class="tb-search">
        <svg width="16" height="16" viewBox="0 0 24 24" aria-hidden="true" focusable="false"><circle cx="11" cy="11" r="7" fill="none" stroke="currentColor" stroke-width="2" /><path d="m20 20-3.5-3.5" stroke="currentColor" stroke-width="2" stroke-linecap="round" /></svg>
        <span class="sr-only">제목으로 찾기</span>
        <input v-model="draft" type="search" maxlength="50" :placeholder="`제목으로 찾기 (예: ${kindInfo.example})`" />
      </label>
    </div>

    <template v-if="tab === 'new'">
      <div v-if="companies.length > 0" class="tb-chips" role="group" aria-label="회사별로 보기">
        <button type="button" :class="!company ? 'on' : ''" :aria-pressed="!company" @click="update({ company: '' })">전체</button>
        <button v-for="c in companies" :key="c" type="button" :class="company === c ? 'on' : ''" :aria-pressed="company === c" @click="update({ company: c })"
          :style="{ '--tb-brand': brandColor(c) }" :title="`${c} 글만 보기`"><span class="tb-chip-dot" aria-hidden="true" />{{ c }}</button>
      </div>

      <p v-if="(company || q) && !loading && !error" class="tb-status" role="status">
        <b v-if="company">{{ company }}</b><template v-if="company && q">, </template><template v-if="q">“{{ q }}” 검색</template> 결과 {{ total.toLocaleString() }}개
        <button type="button" class="tb-link" @click="showAll">모두 보기</button>
      </p>

      <section v-if="featured.length > 0" aria-label="가장 새 글">
        <h2 class="tb-group-title">따끈한 새 글</h2>
        <ul class="tb-features">
          <FeaturedCard v-for="item in featured" :key="item.url" :item="item" :now="now" v-bind="rowProps(item)" @open="onOpen" @toggle-save="onToggleSave" />
        </ul>
      </section>

      <GroupedList :items="rest" :now="now" :row-props="rowProps" @open="onOpen" @toggle-save="onToggleSave" />

      <ul v-if="loading" class="tb-list tb-skeleton" aria-hidden="true">
        <li v-for="i in 4" :key="i" class="tb-row"><span class="tb-mark" /><div class="tb-row-body"><span /><span /><span /></div></li>
      </ul>
      <p v-if="loading" class="sr-only" role="status">글을 불러오는 중…</p>
      <p v-if="!loading && error" class="tb-empty" role="alert">글을 불러오지 못했어요. <button type="button" class="tb-link" @click="retry">다시 시도</button></p>
      <p v-if="!loading && !error && items.length === 0" class="tb-empty">{{ q || company ? '찾는 글이 없어요. 다른 말로 찾아보세요.' : '아직 모인 글이 없어요. 매일 아침에 새 글을 모아요.' }}</p>
      <p v-if="more.error" class="tb-empty" role="alert">더 불러오지 못했어요. <button type="button" class="tb-link" @click="loadMore">다시 시도</button></p>
      <div v-if="!loading && !error && hasMore && !more.error" class="tb-more">
        <button type="button" class="ds-btn ds-btn--ghost" :disabled="more.loading" @click="loadMore">{{ more.loading ? '불러오는 중…' : '더 보기' }}</button>
      </div>
    </template>

    <template v-if="tab === 'saved'">
      <ul v-if="shelf.saved.length" class="tb-list tb-shelf">
        <ArticleRow v-for="item in shelf.saved" :key="item.url" :item="item" :now="now" v-bind="rowProps(item)" @open="onOpen" @toggle-save="onToggleSave" />
      </ul>
      <p v-else class="tb-empty">담아 둔 글이 없어요. 글 오른쪽의 책갈피를 누르면 여기에 모여요.</p>
    </template>

    <template v-if="tab === 'read'">
      <template v-if="shelf.read.length">
        <div class="tb-shelf-head">
          <p>최근에 연 글부터 보여 드려요.</p>
          <button type="button" class="tb-link" @click="clearRead">읽은 표시 모두 지우기</button>
        </div>
        <ul class="tb-list tb-shelf">
          <ArticleRow v-for="item in shelf.read" :key="item.url" :item="item" :now="now" :saved="savedUrls.has(item.url)" :read="false" @open="onOpen" @toggle-save="onToggleSave" />
        </ul>
      </template>
      <p v-else class="tb-empty">아직 읽은 글이 없어요. 새 글 탭에서 제목을 누르면 여기에 기록돼요.</p>
    </template>

    <p class="tb-note">나중에 읽기와 읽은 글은 이 기기에만 기억해요. 글의 저작권은 각 회사에 있고, 나의쿠키는 제목과 짧은 요약만 보여 드려요. 각 회사와 제휴하거나 보증하는 관계가 아니며, 삭제를 원하시면 <RouterLink to="/feedback">건의와 제보</RouterLink>로 알려 주세요.</p>
  </div>
</template>
