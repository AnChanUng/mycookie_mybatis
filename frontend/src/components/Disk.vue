<script setup>
import { computed } from 'vue';

// 디스크: 가로는 트랙 번호, 세로는 시간. 헤드가 움직인 자취를 꺾은선으로 그린다
// (원본 Simulator.jsx 안의 Disk)
const props = defineProps({
  sim: { type: Object, required: true },
  step: { type: Number, required: true },
});

const W = 600;
const rowH = 26;
const H = computed(() => props.sim.path.length * rowH + 14);
const x = (track) => 16 + track / props.sim.max * (W - 32);
const y = (i) => 14 + i * rowH;
const shown = computed(() => props.sim.path.slice(0, props.step + 1));
const moved = computed(() => shown.value.slice(1).reduce((n, t, i) => n + Math.abs(t - shown.value[i]), 0));
const trail = computed(() => shown.value.map((t, i) => `${x(t)},${y(i)}`).join(' '));
</script>

<template>
  <svg class="sim-disk" :viewBox="`0 0 ${W} ${H}`" role="img" aria-label="디스크 헤드 이동 경로">
    <line v-for="(t, i) in sim.path" :key="`g${i}`" :x1="x(t)" :y1="6" :x2="x(t)" :y2="H" class="guide" />
    <polyline :points="trail" class="trail" />
    <g v-for="(t, i) in sim.path" :key="i" :opacity="i <= step ? 1 : 0.25">
      <circle :cx="x(t)" :cy="y(i)" :r="i === step ? 6 : 4" :class="i === step ? 'head' : 'dot'" />
      <text :x="x(t) + (t > sim.max * 0.9 ? -10 : 10)" :y="y(i) + 4" :text-anchor="t > sim.max * 0.9 ? 'end' : 'start'">{{ t }}</text>
    </g>
  </svg>
  <div class="sim-note">
    <span>지금까지 이동 거리 <b>{{ moved }}</b></span>
    <span v-if="step > 0">{{ shown[step - 1] }} → {{ shown[step] }} : {{ Math.abs(shown[step] - shown[step - 1]) }}칸</span>
  </div>
</template>
