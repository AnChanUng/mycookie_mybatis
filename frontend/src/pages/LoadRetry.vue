<script setup>
import { ref, watch } from 'vue';
import { RouterLink } from 'vue-router';
import { loadAccountRecords } from '../accountRecords';
import RetrySession from './RetrySession.vue';

// 모든 문제집의 기록을 불러온 뒤 오답 풀이를 시작한다(AccountRetryPage 안에서만 쓴다)
const props = defineProps({
  user: { type: Object, default: null },
});

const result = ref(null);
const revision = ref(0);
watch([() => props.user, revision], ([user], _old, onCleanup) => {
  const controller = new AbortController();
  loadAccountRecords(user, controller.signal).then(next => {
    if (!controller.signal.aborted) result.value = next;
  });
  onCleanup(() => controller.abort());
}, { immediate: true });
const reload = () => { result.value = null; revision.value += 1; };
</script>

<template>
  <div v-if="!result || result.failed.length" class="account-page">
    <RouterLink to="/account">← 내 계정</RouterLink><h1>전체 오답 다시 풀기</h1>
    <p v-if="!result" role="status">모든 문제집의 오답을 불러오는 중…</p>
    <template v-else>
      <p role="alert">일부 기록을 불러오지 못했습니다. 전체 오답을 불러온 뒤 시작할 수 있습니다.</p>
      <button class="exam-btn" @click="reload">다시 불러오기</button>
    </template>
  </div>
  <RetrySession v-else :records="result.records" />
</template>
