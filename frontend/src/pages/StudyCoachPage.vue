<script setup>
import { computed } from 'vue';
import { account } from '../sync';
import { useAccountToken } from '../hooks/useAccountToken';
import Coach from './Coach.vue';

// 계정이 바뀌면(로그인, 로그아웃) :key 로 Coach 를 새로 만들어 그 계정의 계획을 다시 읽는다
const token = useAccountToken();
const user = computed(() => (token.value, account()));
</script>

<template>
  <Coach :key="token" :user="user" />
</template>
