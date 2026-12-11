<script setup>
import { onMounted, onUnmounted, ref, shallowRef } from 'vue';
import { RouterLink } from 'vue-router';
import { CALC_GROUPS, generate } from '../data/calcGenerators';
import Simulator from '../components/Simulator.vue';

const CIRC = ['①', '②', '③', '④'];

// 계산 문제 무한 연습. 풀 때마다 숫자를 새로 뽑아 문제를 만들므로 끝이 없고, 풀이 기록은 남기지 않는다
const group = ref('all');
const q = shallowRef(generate('all'));
const picked = ref(null);
const tally = ref({ right: 0, total: 0 });

const next = (key = group.value) => { q.value = generate(key); picked.value = null; };
const choose = (i) => {
  if (picked.value !== null) return;
  picked.value = i;
  tally.value = { right: tally.value.right + (i === q.value.a ? 1 : 0), total: tally.value.total + 1 };
};
const changeGroup = (key) => { group.value = key; next(key); };
const optClass = (i) => {
  let cls = 'exam-opt';
  if (picked.value !== null) { if (i === q.value.a) cls += ' right'; else if (i === picked.value) cls += ' wrong'; }
  return cls;
};

// 키보드: 숫자로 고르고 Enter나 → 로 다음 문제 (Vue 에서는 늘 최신 값을 읽으므로 원본의 keyRef 가 필요 없다)
const onKey = (e) => {
  if (e.ctrlKey || e.metaKey || e.altKey) return;
  if (/^[1-4]$/.test(e.key)) { e.preventDefault(); choose(Number(e.key) - 1); }
  else if ((e.key === 'Enter' || e.key === 'ArrowRight') && picked.value !== null && e.target.tagName !== 'BUTTON') next();
};
onMounted(() => window.addEventListener('keydown', onKey));
onUnmounted(() => window.removeEventListener('keydown', onKey));
</script>

<template>
  <div class="fade-in">
    <div class="page-header">
      <RouterLink to="/exam" class="back-link">← 기업별 기출문제</RouterLink>
      <h1>계산 문제 무한 연습</h1>
      <p>풀 때마다 숫자가 새로 바뀌는 계산 문제입니다. 정답과 풀이는 프로그램이 직접 계산하고, 스케줄링, 페이지 교체, 디스크 문제는 해설을 그림으로 한 단계씩 볼 수 있습니다.</p>
    </div>

    <div class="exam-filters">
      <button type="button" :class="`exam-btn sm ${group === 'all' ? 'on' : ''}`" @click="changeGroup('all')">전체</button>
      <button v-for="g in CALC_GROUPS" :key="g.key" type="button" :title="g.sub" :class="`exam-btn sm ${group === g.key ? 'on' : ''}`" @click="changeGroup(g.key)">{{ g.name }}</button>
    </div>

    <div class="exam-qhead">
      <span class="prog">이번에 푼 문제 {{ tally.total }}</span>
      <span class="prog">맞힘 {{ tally.right }}{{ tally.total > 0 ? ` (${Math.round(tally.right / tally.total * 100)}%)` : '' }}</span>
    </div>

    <div class="exam-qcard">
      <div class="exam-qtop"><span class="exam-chip sec">{{ q.topic }}</span></div>
      <div v-if="q.ctx" class="exam-ctx">{{ q.ctx }}</div>
      <p class="exam-qtext">{{ q.q }}</p>
      <ul class="exam-opts">
        <li v-for="(opt, i) in q.o" :key="i">
          <button type="button" :class="optClass(i)" :disabled="picked !== null" @click="choose(i)">
            <span class="no">{{ i + 1 }}</span><span class="tx">{{ opt }}</span>
          </button>
        </li>
      </ul>
      <template v-if="picked !== null">
        <div :class="`exam-expl ${picked === q.a ? 'ok' : 'bad'}`">
          <div class="lab">{{ picked === q.a ? '정답' : `오답이에요. 정답은 ${CIRC[q.a]}` }}</div>
          <div>{{ q.e }}</div>
          <Simulator v-if="q.sim" :key="q.q" :sim="q.sim" />
        </div>
        <div class="exam-actions">
          <button type="button" class="exam-btn primary" @click="next()">다음 문제</button>
        </div>
      </template>
    </div>
  </div>
</template>
