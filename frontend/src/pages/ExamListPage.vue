<script setup>
import { computed, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { EXAM_CATEGORIES } from '../data/examQuestions';
import ExamHub from './ExamHub.vue';

// 전공필기 첫 화면. 분류를 고르는 중간 화면 없이 기업을 바로 보여 주고, 줄의 회차나 모의고사 버튼 한 번으로 시험을 연다.
// 회차가 있는 기업은 위에 한 줄씩, 나머지는 두 칸으로 촘촘하게 둔다. /exam/category/:category 는 그 분류 탭을 연 같은 화면이다
const route = useRoute();
const router = useRouter();
const category = computed(() => {
  const key = route.params.category;
  return key ? EXAM_CATEGORIES.find(c => c.key === key) : undefined;
});
// 없는 분류, 따로 메뉴를 가진 분류는 그 주소로 보낸다(원본의 <Navigate replace>)
const redirect = computed(() => {
  const key = route.params.category;
  if (key && (!category.value || category.value.key === 'tech')) return '/exam';
  if (category.value?.hub) return `/${category.value.hub}`;
  return '';
});
watch(redirect, to => { if (to) router.replace(to); }, { immediate: true });
</script>

<template>
  <ExamHub v-if="!redirect" :key="category?.key || 'all'" :initial="category?.key" />
</template>
