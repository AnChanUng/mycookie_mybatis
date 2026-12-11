<script setup>
import { computed, ref } from 'vue';
import { RouterLink } from 'vue-router';
import api from '../api';
import { account, signOut } from '../sync';
import { errorText, useLinkToken } from './AuthEmailPage.js';
import './AccountPage.css';

// /auth/reset-password?token=...
const token = useLinkToken();
const password = ref({ next: '', confirm: '' });
const busy = ref(false);
const done = ref(false);
const message = ref(token ? '' : '재설정 링크가 올바르지 않습니다. 비밀번호 찾기를 다시 요청해 주세요.');
const mismatch = computed(() => password.value.confirm && password.value.next !== password.value.confirm);
async function submit() {
  busy.value = true; message.value = '';
  try {
    await api.post('/auth/password/reset', { token, password: password.value.next }, { timeout: 90000 });
    // 서버가 모든 로그인을 끊었으므로 이 기기에 남은 로그인도 정리한다
    if (account()) await signOut();
    done.value = true;
  } catch (error) {
    message.value = errorText(error, '비밀번호를 바꾸지 못했습니다. 잠시 후 다시 시도해 주세요.');
  } finally { busy.value = false; }
}
</script>

<template>
  <div class="account-page fade-in">
    <header class="page-header"><h1>비밀번호 재설정</h1></header>
    <section class="account-auth">
      <p v-if="done" role="status">비밀번호를 바꿨습니다. 모든 기기에서 로그아웃되었으니 새 비밀번호로 로그인해 주세요.</p>
      <form v-else-if="token" class="auth-form auth-reset-form" @submit.prevent="submit">
        <label class="auth-field"><span>새 비밀번호</span>
          <input v-model="password.next" aria-label="새 비밀번호" type="password" placeholder="새 비밀번호" autocomplete="new-password" maxlength="72" :disabled="busy" />
        </label>
        <label class="auth-field"><span>새 비밀번호 확인</span>
          <input v-model="password.confirm" aria-label="새 비밀번호 확인" type="password" placeholder="새 비밀번호 확인" autocomplete="new-password" maxlength="72" :disabled="busy" />
        </label>
        <button class="auth-submit" :disabled="busy || !password.next.trim() || password.next !== password.confirm">비밀번호 바꾸기</button>
      </form>
      <p v-if="mismatch && !done" role="alert">두 비밀번호가 다릅니다.</p>
      <p v-if="message" role="alert">{{ message }}</p>
      <RouterLink class="exam-btn sm" to="/account#settings">로그인 화면으로</RouterLink>
    </section>
  </div>
</template>
