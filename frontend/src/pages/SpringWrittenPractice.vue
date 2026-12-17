<script setup>
import { useAccountToken } from '../hooks/useAccountToken';
import SpringWrittenBody from './SpringWrittenBody.vue';

// 계정이 바뀌면(로그인, 로그아웃, 전환) 쓰던 답안과 비교 상태를 처음부터 다시 그린다
const token = useAccountToken();
</script>

<template>
  <SpringWrittenBody :key="token" :token="token" />
</template>
