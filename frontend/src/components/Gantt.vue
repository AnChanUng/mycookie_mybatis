<script setup>
import { computed } from 'vue';

// 간트 차트: 실행 조각이 시간 순서대로 하나씩 채워지고, 끝난 프로세스의 대기 시간이 아래에 적힌다
// (원본 Simulator.jsx 안의 Gantt)
const COLORS = ['#6366F1', '#10B981', '#F59E0B', '#EF4444', '#06B6D4', '#8B5CF6'];

const props = defineProps({
  sim: { type: Object, required: true },
  step: { type: Number, required: true },
});

const end = computed(() => props.sim.segs[props.sim.segs.length - 1].e);
const shown = computed(() => props.sim.segs.slice(0, props.step));
const now = computed(() => (shown.value.length ? shown.value[shown.value.length - 1].e : 0));
const ticks = computed(() => [0, ...props.sim.segs.map(s => s.e)]);
const procs = computed(() => props.sim.procs.map((p, i) => {
  const last = [...shown.value].reverse().find(s => s.p === i);
  const ran = shown.value.filter(s => s.p === i).reduce((n, s) => n + s.e - s.s, 0);
  const finished = ran === p.burst;
  return { p, ran, finished, wait: finished && last ? last.e - p.arrival - p.burst : null };
}));
</script>

<template>
  <div class="sim-gantt">
    <div
      v-for="(s, i) in shown" :key="i" class="seg"
      :style="{ left: `${s.s / end * 100}%`, width: `${(s.e - s.s) / end * 100}%`, background: COLORS[s.p % COLORS.length] }"
    >
      {{ sim.names[s.p] }}
    </div>
  </div>
  <div class="sim-axis">
    <span v-for="(t, i) in ticks" :key="i" :style="{ left: `${t / end * 100}%`, opacity: t <= now ? 1 : 0.25 }">{{ t }}</span>
  </div>
  <div class="sim-note">
    <span v-for="(row, i) in procs" :key="i" :class="row.finished ? 'done' : ''">
      <i :style="{ background: COLORS[i % COLORS.length] }" />{{ sim.names[i] }} 도착 {{ row.p.arrival }} · 실행 {{ row.ran }}/{{ row.p.burst }}<template v-if="row.finished"> · 대기 {{ row.wait }}</template>
    </span>
  </div>
</template>
