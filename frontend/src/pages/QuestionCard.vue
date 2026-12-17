<script setup>
import { TOPICS } from '../data/topicBank';
import Code from '../components/Code.vue';
import { CIRC } from './duelShared';

// 문제 한 개. 보기를 고르면 정답과 해설을 펼친다
const props = defineProps({
  q: { type: Object, required: true },
  picked: { type: Number, default: null },
  last: { type: Boolean, default: false },
});
// 보기를 고르면 choose, 다음으로 넘기면 next 이벤트
const emit = defineEmits(['choose', 'next']);

const optClass = (i) => {
  let cls = 'exam-opt';
  if (props.picked !== null) { if (i === props.q.a) cls += ' right'; else if (i === props.picked) cls += ' wrong'; }
  return cls;
};
</script>

<template>
  <div class="exam-qcard">
    <div class="exam-qtop">
      <span class="exam-chip sec">{{ TOPICS.sections[q.sec].name }}</span>
      <span class="exam-chip">{{ q.topic }}</span>
    </div>
    <div v-if="q.ctx" class="exam-ctx">{{ q.ctx }}</div>
    <Code v-if="q.code" :code="q.code" />
    <p class="exam-qtext">{{ q.q }}</p>
    <ul class="exam-opts">
      <li v-for="(opt, i) in q.o" :key="i">
        <button type="button" :class="optClass(i)" :disabled="picked !== null" @click="emit('choose', i)">
          <span class="no">{{ i + 1 }}</span><span class="tx">{{ opt }}</span>
        </button>
      </li>
    </ul>
    <template v-if="picked !== null">
      <div :class="`exam-expl ${picked === q.a ? 'ok' : 'bad'}`">
        <div class="lab">{{ picked === q.a ? '정답' : `오답이에요. 정답은 ${CIRC[q.a]}` }}</div>
        <div>{{ q.e }}</div>
      </div>
      <div class="exam-actions">
        <button type="button" class="exam-btn primary" @click="emit('next')">{{ last ? '결과 보기' : '다음' }}</button>
      </div>
    </template>
  </div>
</template>
