<script>
import { finishOAuth } from '../sync';

// 같은 코드는 한 번만 쓸 수 있어서, 화면이 두 번 그려져도 요청은 한 번만 보낸다
const pending = new Map();
const finishOnce = (code, state) => {
  if (!pending.has(code)) pending.set(code, finishOAuth(code, state));
  return pending.get(code);
};
</script>

<script setup>
import { onMounted, onUnmounted, ref } from 'vue';
import { RouterLink, useRouter } from 'vue-router';
import LinkPanel from './LinkPanel.vue';
import './AccountPage.css';

const errorText = error => error?.response?.data?.error || error?.message || '로그인하지 못했습니다. 다시 시도해 주세요.';

// 소셜 · 깃허브 로그인에서 돌아오는 화면(/auth/callback). 로그인 화면과 같은 카드 모양으로 보여 준다
const router = useRouter();
const params = new URLSearchParams(window.location.search);
const cancelled = !!params.get('error') || !params.get('code') || !params.get('state');
const phase = ref(cancelled ? { kind: 'error', message: '로그인이 취소되었습니다.' } : { kind: 'loading' });
const goHome = () => router.replace('/');

let stale = false;
onMounted(() => {
  if (cancelled) return;
  const code = params.get('code'), state = params.get('state');
  finishOnce(code, state).then(data => {
    if (stale) return;
    // 로그인에 성공하면 첫 화면(메인)으로 보낸다
    if (data.status === 'ok') goHome();
    else phase.value = { kind: 'link', ...data };
  }).catch(error => { if (!stale) phase.value = { kind: 'error', message: errorText(error) }; });
});
onUnmounted(() => { stale = true; });
</script>

<template>
  <div class="account-page fade-in">
    <section class="account-auth">
      <div class="auth-card">
        <div v-if="phase.kind === 'loading'" class="auth-wait" role="status">
          <span class="auth-spinner" aria-hidden="true" />
          <h2 class="auth-title">로그인하는 중</h2>
          <p class="auth-sub">잠시만 기다려 주세요. 서버가 깨어나는 데 시간이 걸릴 수 있어요.</p>
        </div>
        <template v-if="phase.kind === 'error'">
          <h2 class="auth-title">로그인하지 못했어요</h2>
          <p class="auth-sub">{{ phase.message }}</p>
          <RouterLink class="auth-submit auth-submit-link" to="/account#settings">로그인 화면으로</RouterLink>
        </template>
        <LinkPanel v-if="phase.kind === 'link'" :provider="phase.provider" :ticket="phase.ticket" :suggested-nickname="phase.suggestedNickname" @done="goHome" />
      </div>
    </section>
  </div>
</template>
