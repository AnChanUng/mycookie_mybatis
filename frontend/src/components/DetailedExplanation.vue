<script setup>
import { computed } from 'vue';
import Code from './Code.vue';

const CIRC = ['①', '②', '③', '④', '⑤'];

// 풍부한 해설: 기존 풀이 과정(있으면), 다른 보기가 틀린 이유, 고친 코드, 더 알아 둘 점을 나눠 보여 준다(길이보다 종류로 풍부하게)
// (원본 QuestionExplanation.jsx 안의 DetailedExplanation)
const props = defineProps({
  q: { type: Object, required: true },
  detail: { type: Object, required: true },
  story: { type: String, default: '' },
});

const wrong = computed(() => Object.entries(props.detail.wrong || {}).sort(([a], [b]) => a - b));
</script>

<template>
  <section class="exam-explanation" aria-label="문항별 상세 해설">
    <template v-if="story">
      <h4>풀이 과정</h4>
      <p v-for="(paragraph, i) in story.split('\n\n')" :key="i">{{ paragraph }}</p>
    </template>
    <template v-if="wrong.length > 0">
      <h4>다른 보기가 틀린 이유</h4>
      <ul class="exam-explanation-list">
        <li v-for="[i, text] in wrong" :key="i"><b>{{ CIRC[i] }} {{ q.o[i] }}</b><span>{{ text }}</span></li>
      </ul>
    </template>
    <template v-if="detail.fix">
      <h4>이렇게 고쳐요</h4>
      <Code :code="detail.fix" />
    </template>
    <template v-if="detail.tips?.length > 0">
      <h4>더 알아 둘 점</h4>
      <ul class="exam-explanation-list">
        <li v-for="(tip, i) in detail.tips" :key="i"><span>{{ tip }}</span></li>
      </ul>
    </template>
  </section>
</template>
