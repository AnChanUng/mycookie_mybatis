<script setup>
import { computed, ref, watch } from 'vue';
import Gantt from './Gantt.vue';
import Frames from './Frames.vue';
import Disk from './Disk.vue';

// 계산 문제 해설을 그림으로 한 단계씩 보여 준다. 재료(sim)는 문제를 만들 때 함께 계산해 둔 것이다.
// type: gantt(스케줄링 간트 차트) · frames(페이지 교체 프레임 표) · disk(디스크 헤드 이동)
// (그림을 그리는 Gantt, Frames, Disk 는 Vue로 옮기며 같은 폴더의 파일로 나눴다)
const props = defineProps({
  sim: { type: Object, required: true },
});

const total = computed(() => (props.sim.type === 'gantt' ? props.sim.segs.length
  : props.sim.type === 'frames' ? props.sim.steps.length : props.sim.path.length - 1));
const step = ref(0); // 지금까지 보여 준 단계 수
const playing = ref(false);

// 재생은 끝 단계에 닿으면 저절로 멈춘 것으로 본다
const running = computed(() => playing.value && step.value < total.value);
watch([running, step], (_now, _old, onCleanup) => {
  if (!running.value) return;
  const timer = setTimeout(() => { step.value += 1; }, 700);
  onCleanup(() => clearTimeout(timer));
}, { immediate: true });

const prev = () => { playing.value = false; step.value -= 1; };
const next = () => { playing.value = false; step.value += 1; };
const toggle = () => {
  if (step.value >= total.value) { step.value = 0; playing.value = true; } else playing.value = !running.value;
};
const toEnd = () => { playing.value = false; step.value = total.value; };
</script>

<template>
  <div class="sim">
    <div class="sim-bar">
      <b>그림으로 보기</b>
      <span>{{ step }} / {{ total }} 단계</span>
      <button type="button" class="exam-btn sm" :disabled="step === 0" @click="prev">이전</button>
      <button type="button" class="exam-btn sm" :disabled="step >= total" @click="next">다음</button>
      <button type="button" class="exam-btn sm primary" @click="toggle">{{ running ? '멈춤' : step >= total ? '처음부터' : '재생' }}</button>
      <button type="button" class="exam-btn sm ghost" @click="toEnd">끝으로</button>
    </div>
    <Gantt v-if="sim.type === 'gantt'" :sim="sim" :step="step" />
    <Frames v-if="sim.type === 'frames'" :sim="sim" :step="step" />
    <Disk v-if="sim.type === 'disk'" :sim="sim" :step="step" />
  </div>
</template>
