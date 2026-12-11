<script setup>
import { onMounted, onUnmounted, ref } from 'vue';
import { account, onAccountChange } from '../sync';
import { visitorId } from '../track';
import { koreanDay } from '../data/todayCs';
import DailyConcept from './DailyConcept.vue';
import './TodayCs.css';

// 오늘의 CS. 날짜(한국 시간)나 계정이 바뀌면 안쪽(DailyConcept)을 :key로 새로 만든다
// Vue: 같은 파일에 있던 DailyConcept, QuizDialog는 같은 폴더의 .vue로 나눴다
const identitySnapshot = () => (account() ? `account:${account().id || account().token}` : `visitor:${visitorId()}`);
const day = ref(koreanDay());
const identity = ref(identitySnapshot());

const update = () => { day.value = koreanDay(); };
let timer;
let off;
onMounted(() => {
  identity.value = identitySnapshot();
  off = onAccountChange(() => { identity.value = identitySnapshot(); });
  timer = setInterval(update, 1000);
  document.addEventListener('visibilitychange', update);
});
onUnmounted(() => {
  off?.();
  clearInterval(timer);
  document.removeEventListener('visibilitychange', update);
});
</script>

<template>
  <DailyConcept :key="`${day}:${identity}`" :day="day" :identity="identity" />
</template>
