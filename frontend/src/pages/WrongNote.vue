<script setup>
import { computed, ref } from 'vue';
import { RouterLink } from 'vue-router';
import { areaName } from '../accountRetry';
import WrongRow from './WrongRow.vue';

// 문제집 구분 없이 틀린 문제를 한곳에 모은 오답노트. 자격증 CBT처럼 과목으로 거르고, 고른 범위를 바로 다시 푼다.
// 다시 풀기는 '전체 오답 다시 풀기'(/account/retry) 엔진에 거르기 조건(area, open, n)을 넘긴다
const props = defineProps({ rows: { type: Array, required: true } });
const area = ref('all');
const onlyOpen = ref(true);
const sort = ref('many');
const areaOf = r => areaName(r.bank, r.q);
const scoped = computed(() => props.rows.filter(r => !onlyOpen.value || r.s.last === 'w'));
const counts = computed(() => {
  const map = new Map();
  for (const r of scoped.value) map.set(areaOf(r), (map.get(areaOf(r)) || 0) + 1);
  return map;
});
const areas = computed(() => [...counts.value.entries()].sort((x, y) => y[1] - x[1]));
const pick = computed(() => (area.value !== 'all' && !counts.value.has(area.value) ? 'all' : area.value));
const list = computed(() => scoped.value.filter(r => pick.value === 'all' || areaOf(r) === pick.value)
  .sort(sort.value === 'many' ? (x, y) => y.s.w - x.s.w || (y.s.at || 0) - (x.s.at || 0) : (x, y) => (y.s.at || 0) - (x.s.at || 0)));
const retry = n => {
  const params = new URLSearchParams();
  if (pick.value !== 'all') params.set('area', pick.value);
  if (onlyOpen.value) params.set('open', '1');
  if (n) params.set('n', String(n));
  const qs = params.toString();
  return `/account/retry${qs ? `?${qs}` : ''}`;
};
</script>

<template>
  <section class="weak-hero">
    <p class="weak-hero-k">{{ onlyOpen ? '아직 틀린 상태인 문제' : '한 번이라도 틀린 문제' }}{{ pick !== 'all' ? `, ${pick}` : '' }}</p>
    <p class="weak-hero-n"><b>{{ list.length.toLocaleString() }}</b>문제</p>
    <div v-if="list.length > 0" class="weak-hero-acts">
      <RouterLink class="weak-hero-cta" :to="retry(0)">{{ list.length }}문제 다시 풀기<span aria-hidden="true">→</span></RouterLink>
      <RouterLink v-if="list.length > 20" class="weak-hero-sub" :to="retry(20)">20문제만 랜덤</RouterLink>
    </div>
    <p v-else class="weak-hero-empty">{{ rows.length ? '다시 풀 문제를 모두 맞혔어요.' : '아직 틀린 문제가 없어요. 문제를 풀다 틀리면 여기에 모입니다.' }}</p>
  </section>

  <template v-if="rows.length > 0">
    <div class="weak-tools">
      <div class="weak-chips" role="group" aria-label="과목">
        <button type="button" :aria-pressed="pick === 'all'" @click="area = 'all'">전체 <b>{{ scoped.length }}</b></button>
        <button v-for="[name, n] in areas" :key="name" type="button" :aria-pressed="pick === name" @click="area = name">{{ name }} <b>{{ n }}</b></button>
      </div>
      <div class="weak-opts">
        <label><input v-model="onlyOpen" type="checkbox" /> 맞힌 문제 숨기기</label>
        <select v-model="sort" aria-label="정렬">
          <option value="many">많이 틀린 순</option>
          <option value="recent">최근 틀린 순</option>
        </select>
      </div>
    </div>
    <ol class="weak-list">
      <li v-for="(r, i) in list" :key="r.key"><WrongRow :r="r" :n="i + 1" :area="areaOf(r)" /></li>
    </ol>
  </template>
</template>
