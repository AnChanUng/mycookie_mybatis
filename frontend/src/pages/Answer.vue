<script setup>
import { computed } from 'vue';
import { RouterLink } from 'vue-router';

// 면접 연습 화면의 모범답안(InterviewPracticePage, ReferenceQuestion이 쓴다)
const props = defineProps({
  question: { type: Object, required: true },
  label: { type: String, default: undefined },
});
const paragraphs = computed(() => props.question.answer.split(/\n\s*\n/).filter(Boolean));
</script>

<template>
  <section class="notes-answer ip-answer" :aria-label="label">
    <p v-for="(paragraph, i) in paragraphs" :key="i">{{ paragraph }}</p>
    <RouterLink :to="question.noteLink">노트에서 상세 설명 확인 →</RouterLink>
    <p v-if="question.sourceUrl"><a :href="question.sourceUrl" target="_blank" rel="noreferrer">ksundong 원문</a></p>
    <ul v-if="question.references.length"><li v-for="item in question.references" :key="item.url"><a :href="item.url" target="_blank" rel="noreferrer">{{ item.title }}</a></li></ul>
  </section>
</template>
