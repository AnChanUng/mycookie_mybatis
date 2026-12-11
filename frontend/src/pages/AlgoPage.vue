<script setup>
import { computed, onMounted, onUnmounted, ref, shallowRef } from 'vue';
import { RouterLink } from 'vue-router';
import CodeTokens from '../components/CodeTokens.vue';
import { tokenLines } from '../codeTokens';

// 같이 푼 알고리즘 문제의 풀이를 문제별로 모아 본다.
// 풀이 묶음은 크기가 커서 번들에 넣지 않고 public/algo/algo100.json 을 화면을 열 때 받아 온다.
// 형식: [{ title, url, date, solutions: [{ by, memo, code }] }] — by는 표시 이름
const lineCount = (code) => code.split('\n').length;

const data = shallowRef(null);
const failed = ref(false);
const query = ref('');
const pi = ref(0);
const mode = ref('one'); // one | two | all
const picked = ref([0]);
const copied = ref(null);

let alive = true;
let copyTimer = null;
onMounted(() => {
  fetch('/algo/algo100.json')
    .then(res => (res.ok ? res.json() : Promise.reject(new Error('load'))))
    .then(json => { if (alive) data.value = json; })
    .catch(() => { if (alive) failed.value = true; });
});
onUnmounted(() => { alive = false; clearTimeout(copyTimer); });

const list = computed(() => {
  const q = query.value.trim().toLowerCase();
  return (data.value || []).map((p, i) => ({ p, i })).filter(({ p }) => !q || p.title.toLowerCase().includes(q));
});

const problem = computed(() => data.value?.[pi.value]);
const total = computed(() => (data.value || []).reduce((n, p) => n + p.solutions.length, 0));
const shown = computed(() => {
  if (!problem.value) return [];
  const solutions = mode.value === 'all' ? problem.value.solutions : picked.value.map(i => problem.value.solutions[i]).filter(Boolean);
  return solutions.map(s => ({ s, lines: tokenLines(s.code) }));
});

const openProblem = (i) => { pi.value = i; picked.value = mode.value === 'two' ? [0, 1] : [0]; };
const pick = (i) => {
  if (mode.value === 'all') { mode.value = 'one'; picked.value = [i]; return; }
  // 둘 나란히에서는 방금 고른 것과 그 전에 고른 것 두 개를 남긴다
  picked.value = mode.value === 'two' ? [...picked.value.filter(x => x !== i), i].slice(-2) : [i];
};
const changeMode = (next) => {
  mode.value = next;
  const last = picked.value[picked.value.length - 1] ?? 0;
  if (next === 'two' && picked.value.length < 2) picked.value = [last, last === 0 ? 1 : 0];
  if (next === 'one') picked.value = [last];
};
const copy = async (s) => {
  try { await navigator.clipboard.writeText(s.code); copied.value = s.by; } catch { copied.value = null; }
  if (!alive) return;
  copyTimer = setTimeout(() => { copied.value = null; }, 1200);
};
</script>

<template>
  <div v-if="failed" class="empty"><div class="empty-icon">📭</div>풀이를 불러오지 못했습니다. 잠시 뒤에 다시 열어 주세요.</div>
  <div v-else-if="!data" class="loading"><div class="loading-spinner" />불러오는 중...</div>
  <div v-else class="fade-in algo">
    <div class="page-header">
      <RouterLink to="/" class="back-link">← 홈으로</RouterLink>
      <h1>코테 풀이 모아보기</h1>
      <p>같은 문제를 여러 사람이 어떻게 풀었는지 한 화면에서 비교합니다, {{ data.length }}문제, 풀이 {{ total }}개, Java</p>
    </div>

    <div class="algo-body">
      <aside class="algo-side">
        <input v-model="query" type="text" placeholder="문제 번호, 이름 검색">
        <ul>
          <li v-for="{ p, i } in list" :key="i">
            <button type="button" :class="i === pi ? 'on' : ''" @click="openProblem(i)">
              <span class="t">{{ p.title }}</span>
              <span class="d">{{ p.date }}, 풀이 {{ p.solutions.length }}개</span>
            </button>
          </li>
          <li v-if="list.length === 0" class="algo-none">맞는 문제가 없습니다.</li>
        </ul>
      </aside>

      <div class="algo-main">
        <div class="algo-title">
          <h2>{{ problem.title }}</h2>
          <a v-if="problem.url" :href="problem.url" target="_blank" rel="noopener noreferrer">문제 보기 ↗</a>
        </div>
        <div class="algo-bar">
          <button v-for="(s, i) in problem.solutions" :key="i" type="button" :class="`algo-chip${mode !== 'all' && picked.includes(i) ? ' on' : ''}`" @click="pick(i)">
            {{ s.by }}<small>{{ lineCount(s.code) }}줄</small>
          </button>
        </div>
        <div class="exam-filters">
          <button type="button" :class="`exam-btn sm ${mode === 'one' ? 'on' : ''}`" @click="changeMode('one')">하나씩</button>
          <button type="button" :class="`exam-btn sm ${mode === 'two' ? 'on' : ''}`" @click="changeMode('two')">둘 나란히</button>
          <button type="button" :class="`exam-btn sm ${mode === 'all' ? 'on' : ''}`" @click="changeMode('all')">전부</button>
        </div>

        <div :class="`algo-view ${mode}`">
          <section v-for="{ s, lines } in shown" :key="s.by" class="algo-sol">
            <div class="algo-sol-head">
              <b>{{ s.by }}</b>
              <span>{{ lineCount(s.code) }}줄</span>
              <button type="button" class="exam-btn sm" @click="copy(s)">{{ copied === s.by ? '복사됨' : '복사' }}</button>
            </div>
            <p v-if="s.memo" class="algo-memo">{{ s.memo }}</p>
            <pre class="algo-code"><span v-for="(line, n) in lines" :key="n"><CodeTokens v-if="line.length" :tokens="line" /><template v-else>{{ ' ' }}</template></span></pre>
          </section>
        </div>
      </div>
    </div>
  </div>
</template>
