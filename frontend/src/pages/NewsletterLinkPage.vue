<script>
// 같은 링크는 한 번만 보낸다(화면이 다시 만들어져도 요청은 하나)
const newsletterCalls = new Map();
</script>

<script setup>
import { onMounted, onUnmounted, ref } from 'vue';
import { RouterLink } from 'vue-router';
import api from '../api';
import { errorText, useLinkToken } from './AuthEmailPage.js';
import './AccountPage.css';

// 학습 메일 구독 확인, 수신 거부 화면이 같이 쓰는 틀. 주소의 값(param)을 path 로 보내고 결과를 알려 준다
const props = defineProps({
  param: { type: String, required: true },
  path: { type: String, required: true },
  title: { type: String, required: true },
  loading: { type: String, required: true },
  done: { type: String, required: true },
  fallback: { type: String, required: true },
});

const token = useLinkToken(props.param);
const phase = ref(token ? { kind: 'loading' } : { kind: 'error', message: '링크가 올바르지 않습니다.' });
let stale = false;
onMounted(() => {
  if (!token) return;
  const key = `${props.path}:${token}`;
  if (!newsletterCalls.has(key)) newsletterCalls.set(key, api.post(props.path, { [props.param]: token }, { timeout: 90000 }));
  newsletterCalls.get(key)
    .then(() => { if (!stale) phase.value = { kind: 'done' }; })
    .catch(error => { if (!stale) phase.value = { kind: 'error', message: errorText(error, props.fallback) }; });
});
onUnmounted(() => { stale = true; });
</script>

<template>
  <div class="account-page fade-in">
    <header class="page-header"><h1>{{ title }}</h1></header>
    <section class="account-auth">
      <p v-if="phase.kind === 'loading'" role="status">{{ loading }}</p>
      <p v-if="phase.kind === 'done'" role="status">{{ done }}</p>
      <p v-if="phase.kind === 'error'" role="alert">{{ phase.message }}</p>
      <RouterLink class="exam-btn sm" to="/">홈으로</RouterLink>
    </section>
  </div>
</template>
