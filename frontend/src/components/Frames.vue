<script setup>
import { computed } from 'vue';

// 프레임 표: 참조할 때마다 한 열씩 생기고, 부재가 난 열은 붉게 표시된다
// (원본 Simulator.jsx 안의 Frames)
const props = defineProps({
  sim: { type: Object, required: true },
  step: { type: Number, required: true },
});

const shown = computed(() => props.sim.steps.slice(0, props.step));
const faults = computed(() => shown.value.filter(s => s.fault).length);
const last = computed(() => (props.step > 0 ? shown.value[props.step - 1] : null));
</script>

<template>
  <div class="sim-frames-wrap">
    <table class="sim-frames">
      <tbody>
        <tr>
          <th>참조</th>
          <td v-for="(s, i) in sim.steps" :key="i" :class="`ref${i < step ? '' : ' dim'}${i === step - 1 ? ' cur' : ''}`">{{ s.page }}</td>
        </tr>
        <tr v-for="f in sim.frames" :key="f">
          <th>프레임 {{ f }}</th>
          <td v-for="(s, i) in sim.steps" :key="i" :class="i < step ? (s.fault && s.frames[f - 1] === s.page ? 'in' : '') : 'dim'">{{ i < step ? s.frames[f - 1] ?? '' : '' }}</td>
        </tr>
        <tr>
          <th>부재</th>
          <td v-for="(s, i) in sim.steps" :key="i" :class="i < step && s.fault ? 'fault' : 'dim'">{{ i < step ? (s.fault ? 'F' : '·') : '' }}</td>
        </tr>
      </tbody>
    </table>
  </div>
  <div class="sim-note">
    <span>지금까지 부재 <b>{{ faults }}</b>번</span>
    <span v-if="last && last.out !== null">방금 {{ last.out }}번 페이지를 내보내고 {{ last.page }}번을 올림</span>
    <span v-if="last && !last.fault">{{ last.page }}번은 이미 올라와 있음 (적중)</span>
  </div>
</template>
