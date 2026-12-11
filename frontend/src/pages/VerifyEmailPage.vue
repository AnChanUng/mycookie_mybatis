<script>
// 같은 토큰은 한 번만 보낸다(화면이 다시 만들어져도 요청은 하나)
const verifying = new Map();
</script>

<script setup>
import { onMounted, onUnmounted, ref } from 'vue';
import { RouterLink } from 'vue-router';
import api from '../api';
import { errorText, useLinkToken } from './AuthEmailPage.js';
import './AccountPage.css';

// /auth/verify-email?token=...
const token = useLinkToken();
const phase = ref(token ? { kind: 'loading' } : { kind: 'error', message: '인증 링크가 올바르지 않습니다.' });
let stale = false;
onMounted(() => {
  if (!token) return;
  if (!verifying.has(token)) verifying.set(token, api.post('/auth/email/verify', { token }, { timeout: 90000 }));
  verifying.get(token)
    .then(({ data }) => { if (!stale) phase.value = { kind: 'done', email: data.email }; })
    .catch(error => { if (!stale) phase.value = { kind: 'error', message: errorText(error, '이메일을 인증하지 못했습니다.') }; });
});
onUnmounted(() => { stale = true; });
</script>

<template>
  <div class="account-page fade-in">
    <header class="page-header"><h1>이메일 인증</h1></header>
    <section class="account-auth">
      <p v-if="phase.kind === 'loading'" role="status">인증하는 중…</p>
      <p v-if="phase.kind === 'done'" role="status"><strong>{{ phase.email }}</strong> 인증을 마쳤습니다. 비밀번호를 잊으면 이 주소로 재설정 메일을 받을 수 있어요.</p>
      <p v-if="phase.kind === 'error'" role="alert">{{ phase.message }}</p>
      <RouterLink class="exam-btn sm" to="/account#settings">내 계정으로</RouterLink>
    </section>
  </div>
</template>
