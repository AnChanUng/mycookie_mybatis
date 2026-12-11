<script setup>
import { account } from '../sync';
import { visitorId } from '../track';
import Exam from './Exam.vue';
import './PromotionExamPage.css';

// 원본처럼 화면을 열 때의 계정(없으면 방문자 ID)으로 시험 저장 키를 정한다
const identity = account()?.token || visitorId();
</script>

<template>
  <Exam :key="identity" :identity="identity" />
</template>
