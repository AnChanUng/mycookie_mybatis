<script setup>
import { computed } from 'vue';
import { useRoute } from 'vue-router';
import DailyPractice from './DailyPractice.vue';

// day가 바뀌면 key로 상태를 통째로 새로 시작한다
const route = useRoute();
const day = computed(() => route.params.day);
</script>

<template>
  <DailyPractice :key="day" :day="day" />
</template>
