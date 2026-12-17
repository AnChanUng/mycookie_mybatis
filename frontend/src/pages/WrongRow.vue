<script setup>
import { ref } from 'vue';
import ReviewCard from './ReviewCard.vue';

// 펼친 문제만 정답과 해설을 그린다(해설 그림, 쿠키에게 묻기는 펼칠 때 불러온다)
defineProps({ r: { type: Object, required: true }, n: Number, area: String });
const open = ref(false);
</script>

<template>
  <details @toggle="open = $event.currentTarget.open">
    <summary>
      <span class="weak-qn">{{ n }}</span>
      <span class="weak-qt">{{ r.q.q }}<small>{{ area }}, {{ r.bank.name }}</small></span>
      <span :class="`weak-qs ${r.s.last === 'w' ? 'open' : 'done'}`">{{ r.s.last === 'w' ? `${r.s.w}회 틀림` : '맞힘' }}</span>
    </summary>
    <ReviewCard v-if="open" :study-bank="r.bank.key" :q="r.q" :sections="r.bank.sections || { [r.q.sec]: { name: area } }">
      <template #extra><span class="exam-chip wrong">오답 {{ r.s.w }}회</span></template>
    </ReviewCard>
  </details>
</template>
