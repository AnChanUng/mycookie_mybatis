<script setup>
import { shallowRef } from 'vue';
import { RouterLink } from 'vue-router';
import { pushRemoteNow } from '../sync';
import { buildAccountRetry, updateRetryRecords } from '../accountRetry';
import CompanyExamWithProgress from './CompanyExamWithProgress.vue';

// 모은 오답을 한 문제집처럼 풀고, 바뀐 풀이와 북마크만 원래 문제집 기록에 되돌려 적는다(AccountRetryPage 안에서만 쓴다)
const props = defineProps({
  records: { type: Object, required: true },
});

// 처음 받은 기록으로 한 번만 만든다
// 오답노트에서 넘긴 거르기 조건(?area=, ?open, ?n=)을 따른다
const query = new URLSearchParams(window.location.search);
const retry = buildAccountRetry(props.records, { area: query.get('area') || '', open: query.has('open'), limit: Number(query.get('n')) || 0 });
// useExamProgress 가 돌려주는 것과 같은 모양({ data: shallowRef, save })으로 풀이 화면에 넘긴다
const data = shallowRef(retry.data);
let sourceRecords = props.records;
const save = updater => {
  const next = { ...(typeof updater === 'function' ? updater(data.value) : updater), updatedAt: Date.now() };
  const changed = updateRetryRecords(sourceRecords, retry.sources, data.value, next, next.updatedAt);
  for (const [bank, record] of Object.entries(changed)) {
    try { localStorage.setItem(`exam-progress:${bank}`, JSON.stringify(record)); } catch { /* storage unavailable */ }
    pushRemoteNow(bank, record);
  }
  sourceRecords = { ...sourceRecords, ...changed };
  data.value = next;
};
const progress = { data, save };
const initialIds = retry.company.questions.map(q => q.id);
const back = { to: '/weak', label: '← 오답노트' };
</script>

<template>
  <div v-if="!retry.company.questions.length" class="account-page">
    <RouterLink to="/weak">← 오답노트</RouterLink><h1>전체 오답 다시 풀기</h1><p>다시 풀 오답이 없습니다.</p>
  </div>
  <CompanyExamWithProgress v-else :company="retry.company" :progress="progress" :initial-ids="initialIds" :back="back" />
</template>
