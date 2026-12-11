<script setup>
import { useAccountToken } from '../hooks/useAccountToken';
import BugHuntGame from './BugHuntGame.vue';
import './BugHuntPage.css';

// 계정이 바뀌면(로그인, 로그아웃) 게임을 새로 만들어 그 계정의 진행 상황을 읽는다
const token = useAccountToken();
</script>

<template>
  <BugHuntGame :key="token" />
</template>
