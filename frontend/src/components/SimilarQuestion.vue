<script setup>
import { computed, ref, shallowRef } from 'vue';
import { TOPICS } from '../data/topicBank';
import { theoryFor } from '../theory';
import Code from './Code.vue';
import QuestionExplanation from './QuestionExplanation.vue';

const CIRC = ['①', '②', '③', '④', '⑤'];
// 통합 문제집 문항은 원래 주제(base)에 출처가 붙어 있어 원래 주제로 같은 주제를 묶는다
const baseTopic = (q) => q.base || q.topic || '';

// 같은 이론 글에 걸리거나 주제 이름이 같은 문제를 다른 문제집에서 찾는다
function candidatesFor(q) {
  const theory = theoryFor(q)?.id;
  const topic = baseTopic(q);
  return TOPICS.questions.filter(x =>
    x.q !== q.q && (theory ? theoryFor(x)?.id === theory : baseTopic(x) === topic));
}

// 틀린 직후 같은 주제의 다른 문제를 그 자리에서 한 번 더 푼다. 연습용이라 풀이 기록에는 남기지 않는다
const props = defineProps({
  q: { type: Object, required: true },
});

const pool = computed(() => candidatesFor(props.q));
const order = shallowRef(null); // 섞어 둔 후보 순서
const at = ref(0);
const picked = ref(null);

const open = () => { order.value = pool.value.map((_, i) => i).sort(() => Math.random() - 0.5); };
const more = () => { at.value += 1; picked.value = null; };

const s = computed(() => (order.value ? pool.value[order.value[at.value]] : null));
const done = computed(() => picked.value !== null);

const optClass = (i) => {
  let cls = 'exam-opt';
  if (done.value) { if (i === s.value.a) cls += ' right'; else if (i === picked.value) cls += ' wrong'; }
  return cls;
};
</script>

<template>
  <template v-if="pool.length">
    <div v-if="!order" class="exam-similar-bar">
      <button type="button" class="exam-btn sm" @click="open">🔁 같은 주제 문제 한 번 더 ({{ pool.length }})</button>
    </div>
    <div v-else class="exam-similar">
      <div class="exam-similar-head">같은 주제 문제 {{ at + 1 }} / {{ pool.length }} <span>{{ s.topic }}</span></div>
      <div v-if="s.ctx" class="exam-ctx">{{ s.ctx }}</div>
      <div class="exam-qtext">{{ s.q }}</div>
      <Code v-if="s.code" :code="s.code" />
      <ul class="exam-opts">
        <li v-for="(opt, i) in s.o" :key="i">
          <button type="button" :class="optClass(i)" :disabled="done" @click="picked = i">
            <span class="no">{{ i + 1 }}</span><span class="tx">{{ opt }}</span>
          </button>
        </li>
      </ul>
      <template v-if="done">
        <div class="exam-similar-result">{{ picked === s.a ? '정답' : `오답이에요. 정답은 ${CIRC[s.a]}` }}</div>
        <div class="exam-similar-ex">{{ s.e }}<QuestionExplanation :q="s" /></div>
        <div v-if="at < pool.length - 1" class="exam-similar-bar">
          <button type="button" class="exam-btn sm" @click="more">하나 더</button>
        </div>
      </template>
    </div>
  </template>
</template>
