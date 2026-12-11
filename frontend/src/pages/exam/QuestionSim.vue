<script setup>
import { computed } from 'vue';
import Simulator from '../../components/Simulator.vue';
import { simFor } from '../../questionSim';

// 스케줄링 · 페이지 교체 · 디스크 문제 가운데 숫자를 옮겨 둔 것은 해설을 그림으로도 보여 준다
const props = defineProps({
  q: { type: Object, required: true },
});

const sim = computed(() => simFor(props.q));
</script>

<template>
  <Simulator v-if="sim" :sim="sim" />
</template>
