<script setup>
import { ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { requestPasswordReset, signIn } from '../sync';
import SocialLogin from '../components/SocialLogin.vue';
import MyPage from './MyPage.vue';
import GuestLearning from './GuestLearning.vue';

// 내 계정 화면의 갈림길: 로그인했으면 내 계정, 아니면 로그인 카드(또는 이 브라우저의 학습 기록)
const props = defineProps({
  user: { type: Object, default: null },
  openForgot: { type: Boolean, default: false },
});

const router = useRouter();
const route = useRoute();
const form = ref({ identifier: '', password: '' });
const forgot = ref({ open: props.openForgot, email: '' });
const authBusy = ref(false);
const message = ref('');
// 새 가입은 간편 로그인으로만 받는다. 여기서는 이미 있는 계정만 닉네임 또는 인증한 이메일로 로그인한다
async function authenticate() {
  authBusy.value = true; message.value = '';
  // 로그인에 성공하면 첫 화면(메인)으로 보낸다
  try { await signIn('login', form.value.identifier.trim(), form.value.password); router.replace('/'); }
  catch (error) { message.value = error?.response?.data?.error || '로그인하지 못했습니다. 입력 내용과 서버 연결을 확인해 주세요.'; }
  finally { authBusy.value = false; }
}
async function run(action, done) {
  authBusy.value = true; message.value = '';
  try { await action(); message.value = done; }
  catch (error) { message.value = error?.response?.data?.error || '요청을 처리하지 못했습니다. 잠시 후 다시 시도해 주세요.'; }
  finally { authBusy.value = false; }
}
const sendReset = () => run(() => requestPasswordReset(forgot.value.email.trim()), '입력한 주소로 등록된 계정이 있으면 재설정 메일을 보냈습니다. 메일함을 확인해 주세요.');
const setForgot = open => { forgot.value = { open, email: '' }; message.value = ''; };
</script>

<template>
  <MyPage v-if="user" :user="user" />
  <!-- 로그인하지 않아도 이 브라우저에 쌓인 학습 기록은 볼 수 있다(예전 /stats도 여기로 온다) -->
  <GuestLearning v-else-if="route.hash === '#records'" />
  <div v-else class="account-page fade-in">
    <section id="settings" class="account-auth" tabindex="-1">
      <div class="auth-card">
        <template v-if="forgot.open">
          <h2 class="auth-title">비밀번호 찾기</h2>
          <p class="auth-sub">계정에 등록한 이메일로 재설정 링크를 보내 드려요.</p>
          <form class="auth-form" @submit.prevent="sendReset">
            <label class="auth-field"><span>이메일</span>
              <input v-model="forgot.email" type="email" placeholder="you@example.com" autocomplete="email" maxlength="254" :disabled="authBusy" />
            </label>
            <button class="auth-submit" :disabled="authBusy || !forgot.email.trim()">{{ authBusy ? '보내는 중…' : '재설정 메일 받기' }}</button>
          </form>
          <p class="auth-note">이메일을 등록하지 않았다면 연결해 둔 소셜 계정으로 로그인한 뒤 내 계정에서 비밀번호를 바꿀 수 있어요.</p>
          <div class="auth-links"><button type="button" @click="setForgot(false)">← 로그인으로 돌아가기</button></div>
        </template>
        <template v-else>
          <h2 class="auth-title">로그인</h2>
          <SocialLogin :user="null" />
          <form class="auth-form" @submit.prevent="authenticate">
            <label class="auth-field"><span>닉네임 또는 이메일</span>
              <input v-model="form.identifier" aria-label="로그인 닉네임 또는 이메일" autocomplete="username" maxlength="254" />
            </label>
            <label class="auth-field"><span>비밀번호</span>
              <input v-model="form.password" aria-label="로그인 비밀번호" type="password" autocomplete="current-password" maxlength="72" />
            </label>
            <button class="auth-submit" :disabled="authBusy || !form.identifier.trim() || !form.password">{{ authBusy ? '잠시만요…' : '로그인' }}</button>
          </form>
          <p class="auth-note">이메일은 내 계정에서 인증을 마친 주소만 쓸 수 있어요.</p>
          <div class="auth-links">
            <button type="button" @click="setForgot(true)">비밀번호 찾기</button>
          </div>
        </template>
        <p v-if="message" class="auth-message" role="alert">{{ message }}</p>
      </div>
    </section>
  </div>
</template>
