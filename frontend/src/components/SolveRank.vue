<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue';
import { visitorId } from '../track';
import { account, onAccountChange } from '../sync';
import SolveRankContent from './SolveRankContent.vue';

// 문제를 많이 푼 사람 순위. 지금까지 푼 문제 수를 서버에 알리고 순위를 받아 온다(SolveRankContent)
// 계정(토큰, 닉네임)이 바뀌면 key로 안쪽을 통째로 새로 만든다
const identitySnapshot = () => `${account()?.token || ''}:${account()?.nickname || ''}`;
const identity = ref(identitySnapshot());
let off = null;
onMounted(() => {
  identity.value = identitySnapshot();
  off = onAccountChange(() => { identity.value = identitySnapshot(); });
});
onUnmounted(() => off?.());

const cacheKey = computed(() => {
  void identity.value; // 계정이 바뀌면 다시 계산한다
  const user = account();
  return `rank:last:v1:${user ? `user:${user.id || user.nickname}` : `visitor:${visitorId()}`}`;
});
</script>

<template>
  <SolveRankContent :key="identity" :cache-key="cacheKey" />
</template>
