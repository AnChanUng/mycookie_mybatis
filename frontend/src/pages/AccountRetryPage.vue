<script setup>
import { computed } from 'vue';
import { account } from '../sync';
import { useAccountToken } from '../hooks/useAccountToken';
import LoadRetry from './LoadRetry.vue';

// 계정에 남은 오답을 모든 문제집에서 모아 다시 푼다(/account/retry). 계정이 바뀌면 처음부터 다시 불러온다
const token = useAccountToken();
const user = computed(() => (token.value ? account() : null));
</script>

<template>
  <LoadRetry :key="token" :user="user" />
</template>
