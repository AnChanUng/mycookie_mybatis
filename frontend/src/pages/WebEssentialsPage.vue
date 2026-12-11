<script setup>
import { computed } from 'vue';
import { account } from '../sync';
import { useAccountToken } from '../hooks/useAccountToken';
import WebChannel from './WebChannel.vue';

// 계정이 바뀌면(:key) 안쪽 화면을 다시 만들어 그 계정의 학습 완료 기록을 새로 읽는다
const token = useAccountToken();
const user = computed(() => (token.value ? account() : null));
</script>

<template>
  <WebChannel :key="token" :user="user" />
</template>
