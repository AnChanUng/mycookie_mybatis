<script setup>
import { useExamProgress } from '../hooks/useExamProgress';
import CompanyExamWithProgress from './CompanyExamWithProgress.vue';

// back: 목록으로 돌아가는 링크. 회사별 문제은행이 아닌 곳(컴퓨터일반)에서도 같은 풀이 화면을 쓴다
// (원본 ExamCompanyPage.jsx 의 CompanyExam)
const props = defineProps({
  company: { type: Object, required: true },
  back: { type: Object, default: () => ({ to: '/exam', label: '← 기업별 기출문제' }) },
});

const progress = useExamProgress(() => props.company.key);
</script>

<template>
  <CompanyExamWithProgress :company="company" :back="back" :progress="progress" />
</template>
