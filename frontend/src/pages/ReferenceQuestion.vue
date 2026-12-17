<script setup>
import { ref } from 'vue';
import Answer from './Answer.vue';

// 질문 노트의 한 문항. 연습을 누르면 @practice 이벤트
defineProps({
  question: { type: Object, required: true },
  number: { type: Number, default: undefined },
  active: { type: Boolean, default: false },
  disabled: { type: Boolean, default: false },
});
defineEmits(['practice']);
const open = ref(false);
</script>

<template>
  <article :id="`reference-${question.id}`" class="notes-detail-card">
    <div class="notes-detail-top"><span>Q{{ number }}</span><button type="button" class="ip-practice-link" :disabled="disabled" @click="$emit('practice')">{{ active ? '현재 연습 중' : '이 질문 연습' }}</button></div>
    <h3 class="notes-question">{{ question.text }}</h3>
    <details v-if="question.answer" class="web-answer-toggle" :open="open" @toggle="open = $event.currentTarget.open">
      <summary>답안 보기</summary><Answer v-if="open" :question="question" />
    </details>
  </article>
</template>
