<script setup>
import { computed, inject } from 'vue';

const props = defineProps({
  bank: { type: String, default: undefined },
  question: { type: Object, required: true },
});

// 원본의 useOutletContext() 자리. Layout 이 provide('cookieAssistant', computed) 로 내려 준다(없으면 null)
const provided = inject('cookieAssistant', null);
const assistant = computed(() => provided?.value || null);

const ask = (event) => assistant.value.openQuestion(
  { bank: props.bank, id: String(props.question.id), title: props.question.topic || props.question.q },
  event.currentTarget,
);
</script>

<template>
  <button v-if="assistant?.banks?.includes(bank)" type="button" class="exam-btn sm" @click="ask">
    이 문제 물어보기
  </button>
</template>
