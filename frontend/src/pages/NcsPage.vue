<script setup>
import { NCS } from '../data/examQuestions';
import CompanyExam from './CompanyExam.vue';

const BACK = { to: '/aptitude', label: '← NCS/인적성' };

// NCS 직업기초능력 문제은행. 회사별 기출문제와 같은 풀이 화면을 쓴다
</script>

<template>
  <CompanyExam :company="NCS" :back="BACK" />
</template>
