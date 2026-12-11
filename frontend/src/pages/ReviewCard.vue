<script setup>
import { computed } from 'vue';
import ReportButton from '../components/ReportButton.vue';
import QuestionExplanation from '../components/QuestionExplanation.vue';
import AskCookieAboutQuestion from '../components/AskCookieAboutQuestion.vue';
import MarkButton from './exam/MarkButton.vue';
import ModelAnswer from './exam/ModelAnswer.vue';
import QuestionBody from './exam/QuestionBody.vue';
import QuestionSim from './exam/QuestionSim.vue';
import Rich from './exam/Rich.vue';
import { CIRC, isRight } from './exam/examUtil';

// 문제 한 개의 다시 보기 카드(채점 결과, 틀린문제, 북마크, 검색 화면이 함께 쓴다). 원본 ExamCompanyPage.jsx 의 ReviewCard.
// 원본의 extra(JSX) prop 은 #extra 슬롯으로 받는다.
// onMark 는 @mark="fn" 으로 넘긴다. 넘기지 않으면 원본처럼 북마크 버튼을 그리지 않으려고 emit 대신 prop 으로 선언했다
const props = defineProps({
  studyBank: { type: String, default: undefined },
  q: { type: Object, required: true },
  a: { type: [Number, String], default: undefined },
  sections: { type: Object, required: true },
  marked: { type: Boolean, default: false },
  onMark: { type: Function, default: undefined },
});

const ok = computed(() => isRight(props.q, props.a));
</script>

<template>
  <div class="exam-rv">
    <div class="h">
      <span class="qnum">{{ q.id.toUpperCase() }}</span>
      <span class="exam-chip sec">{{ sections[q.sec].name }}</span>
      <span class="exam-chip">{{ q.topic }}</span>
      <slot name="extra"><span :class="`exam-chip ${ok ? '' : 'wrong'}`">{{ ok ? '정답' : '오답' }}</span></slot>
      <MarkButton v-if="onMark" :on="!!marked" @click="onMark(q.id)" />
    </div>
    <QuestionBody :q="q" class-name="q" />
    <div v-if="q.kind" class="a">
      <template v-if="a === undefined"><span v-if="!$slots.extra" class="w">미답변</span></template>
      <template v-else>채점 <b :class="ok ? 'r' : 'w'">{{ ok ? '맞음' : '틀림' }}</b></template>
      <ModelAnswer :q="q" />
    </div>
    <div v-else class="a">
      <template v-if="a === undefined"><span v-if="!$slots.extra" class="w">미답변</span></template>
      <template v-else>내 답 <b :class="ok ? 'r' : 'w'">{{ CIRC[a] }} <Rich :text="q.o[a]" /></b></template>
      <div v-if="!ok || a === undefined">정답 <b class="r">{{ CIRC[q.a] }} <Rich :text="q.o[q.a]" /></b></div>
    </div>
    <div class="ex">{{ q.e }}</div>
    <QuestionSim :q="q" />
    <QuestionExplanation :q="q" />
    <AskCookieAboutQuestion :bank="studyBank" :question="q" />
    <ReportButton :q="q" />
  </div>
</template>
