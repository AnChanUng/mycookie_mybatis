<script setup>
import { computed, onMounted, ref, shallowRef, useTemplateRef, watch } from 'vue';
import { RouterLink, useRouter } from 'vue-router';
import api from '../api';
import SearchIcon from './SearchIcon.vue';

// 머리말 검색창(HeaderSearch)이 여는 창. 입력하면 서버 검색(GET /api/v1/search)으로 종류마다 앞의 몇 건을 바로 보여 준다
const DEBOUNCE_MS = 200;
const PER_KIND = 3;
const GROUPS = [
  { kind: 'question', label: '문제' },
  { kind: 'note', label: '전공노트' },
  { kind: 'web', label: '웹노트' },
];
// 기업 기술블로그 글은 검색에 넣지 않는다(기술블로그 화면에서만 원문 링크로 소개한다)

const emit = defineEmits(['close']);
const router = useRouter();
const inputRef = useTemplateRef('inputRef');
const input = ref('');
const state = shallowRef({ query: '', items: null, counts: null, failed: false });
const active = ref(0);
const query = computed(() => input.value.trim().replace(/\s+/g, ' '));

onMounted(() => { inputRef.value?.focus(); });

watch(query, (q, _old, onCleanup) => {
  if (!q || q.length > 100) return;
  const controller = new AbortController();
  const timer = setTimeout(() => {
    api.get('/search', { params: { q, kind: 'all' }, signal: controller.signal, timeout: 3000 })
      .then(({ data }) => { state.value = { query: q, items: data.items || [], counts: data.counts || null, failed: false }; })
      .catch(() => { if (!controller.signal.aborted) state.value = { query: q, items: null, counts: null, failed: true }; });
  }, DEBOUNCE_MS);
  onCleanup(() => { clearTimeout(timer); controller.abort(); });
});

const fresh = computed(() => state.value.query === query.value);
// 종류마다 앞의 몇 건만. 문제는 해설까지 보려면 검색 화면으로 간다
const groups = computed(() => {
  const { items, counts } = state.value;
  if (!fresh.value || !items) return [];
  let start = 0;
  return GROUPS.map(g => ({ ...g, items: items.filter(i => (i.kind || 'question') === g.kind).slice(0, PER_KIND), count: counts?.[g.kind] ?? 0 }))
    .filter(g => g.items.length)
    // 키보드로 오르내릴 때 쓰는 전체 순번의 시작 자리
    .map(g => { const out = { ...g, start }; start += g.items.length; return out; });
});
const flat = computed(() => groups.value.flatMap(g => g.items));
const fullPath = computed(() => `/search?q=${encodeURIComponent(query.value)}`);

const close = () => emit('close');
const open = item => {
  const full = fullPath.value;
  close();
  if (!item) { router.push(full); return; }
  router.push(item.kind && item.kind !== 'question' && item.url ? item.url : full);
};

const onInput = e => { input.value = e.target.value; active.value = 0; };
const onKeyDown = e => {
  if (e.key === 'Escape') { e.preventDefault(); close(); }
  else if (e.key === 'ArrowDown') { e.preventDefault(); active.value = Math.min(active.value + 1, flat.value.length); }
  else if (e.key === 'ArrowUp') { e.preventDefault(); active.value = Math.max(active.value - 1, 0); }
  else if (e.key === 'Enter' && query.value) { e.preventDefault(); open(active.value < flat.value.length ? flat.value[active.value] : null); }
};
</script>

<template>
  <Teleport to="body">
    <div class="hsr-backdrop" @mousedown.self="close">
      <div class="hsr-panel" role="dialog" aria-modal="true" aria-label="검색">
        <div class="hsr-field">
          <SearchIcon :size="20" />
          <input ref="inputRef" type="search" :value="input" maxlength="100" placeholder="문제, 노트 검색"
            aria-label="검색어" aria-controls="hsr-results" :aria-activedescendant="query && flat.length ? `hsr-item-${active}` : undefined"
            @input="onInput" @keydown="onKeyDown" />
          <kbd class="hsr-esc" @click="close">Esc</kbd>
        </div>

        <div id="hsr-results" class="hsr-results" role="listbox" aria-label="검색 결과">
          <p v-if="!query" class="hsr-hint">찾고 싶은 개념을 입력해 보세요. 예: 교착상태, 정규화, 멱등성</p>
          <p v-if="query && fresh && state.failed" class="hsr-hint">지금은 빠른 검색을 쓸 수 없어요. <RouterLink :to="fullPath" @click="close">검색 화면에서 찾기 →</RouterLink></p>
          <p v-if="query && fresh && state.items && !groups.length" class="hsr-hint">"{{ query }}"에 맞는 결과가 없어요.</p>
          <p v-if="query && !fresh" class="hsr-hint">찾는 중…</p>
          <section v-for="g in groups" :key="g.kind" class="hsr-group">
            <h3>{{ g.label }}<small>{{ g.count }}</small></h3>
            <button v-for="(item, n) in g.items" :id="`hsr-item-${g.start + n}`" :key="`${item.kind}:${item.bank}:${item.id}`" type="button" role="option"
              :aria-selected="active === g.start + n" :class="['hsr-item', { on: active === g.start + n }]" :data-kind="item.kind || 'question'"
              @mouseenter="active = g.start + n" @click="open(item)">
              <b>{{ item.title }}</b>
              <span v-if="item.snippet">{{ item.snippet }}</span>
              <i v-if="item.match === 'meaning'" class="hsr-meaning">뜻이 비슷함</i>
            </button>
          </section>
        </div>

        <button v-if="query" :id="`hsr-item-${flat.length}`" type="button" :class="['hsr-all', { on: active === flat.length }]"
          @mouseenter="active = flat.length" @click="open(null)">
          "{{ query }}" 전체 결과 보기 →
        </button>
      </div>
    </div>
  </Teleport>
</template>
