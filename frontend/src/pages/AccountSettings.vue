<script setup>
import { computed, ref } from 'vue';
import { changeNickname, changePassword, requestEmailVerification } from '../sync';
import { savedNickname } from '../nickname';
import SocialLogin from '../components/SocialLogin.vue';
import MyPageSection from './MyPageSection.vue';
import Row from './Row.vue';

// 계정과 보안: 줄마다 오른쪽 버튼을 누르면 그 자리에서 입력 칸이 펼쳐진다
const props = defineProps({
  user: { type: Object, required: true },
  initialRow: { type: String, default: null },
  hasPassword: { type: Boolean, default: true },
  emailInfo: { type: Object, required: true },
});

const open = ref(props.initialRow || null);
const nicknameDraft = ref(props.user?.nickname || savedNickname());
const passwords = ref({ current: '', next: '', confirm: '' });
// 새로 정하는 비밀번호만 8자 이상(기존 비밀번호는 짧아도 로그인된다)
const nextValid = computed(() => passwords.value.next.trim().length >= 8 && new TextEncoder().encode(passwords.value.next.trim()).length <= 72);
const emailForm = ref({ email: '', current: '' });
const busy = ref(false);
const message = ref('');
async function run(action, done) {
  busy.value = true; message.value = '';
  try { await action(); message.value = done; return true; }
  catch (error) { message.value = error?.response?.data?.error || '요청을 처리하지 못했습니다. 잠시 후 다시 시도해 주세요.'; return false; }
  finally { busy.value = false; }
}
const submitNickname = () => run(() => changeNickname(nicknameDraft.value.trim()), '닉네임을 변경했습니다. 다음 로그인부터 새 닉네임을 사용해 주세요.');
async function submitPassword() {
  if (!nextValid.value || passwords.value.next !== passwords.value.confirm) return;
  const ok = await run(() => changePassword(passwords.value.current, passwords.value.next), '비밀번호를 변경했습니다. 다른 기기에서는 다시 로그인해 주세요.');
  if (ok) passwords.value = { current: '', next: '', confirm: '' };
}
function submitEmail() {
  const email = emailForm.value.email.trim();
  const current = emailForm.value.current;
  run(async () => { await requestEmailVerification(email, current); emailForm.value = { email: '', current: '' }; },
    `${email}로 인증 메일을 보냈습니다. 메일의 링크를 눌러야 등록이 끝나요.`);
}
// 줄 오른쪽 버튼에 v-bind 로 한꺼번에 붙이는 속성
const toggle = key => ({
  type: 'button', class: 'mypage-row-btn', 'aria-expanded': open.value === key, 'aria-controls': `settings-${key}`,
  onClick: () => { open.value = open.value === key ? null : key; message.value = ''; },
});
</script>

<template>
  <MyPageSection title="로그인 정보">
    <Row icon="user" label="닉네임" :value="user.nickname">
      <template #action><button v-bind="toggle('nickname')">{{ open === 'nickname' ? '닫기' : '변경' }}</button></template>
      <form v-if="open === 'nickname'" id="settings-nickname" class="mypage-row-form" @submit.prevent="submitNickname">
        <input v-model="nicknameDraft" aria-label="새 닉네임" maxlength="20" />
        <button class="ds-btn ds-btn--primary ds-btn--sm" :disabled="busy || !nicknameDraft.trim() || nicknameDraft.trim() === user.nickname">닉네임 변경</button>
      </form>
    </Row>
    <Row icon="lock" label="비밀번호" :value="hasPassword ? '설정됨' : '아직 없어요'">
      <template #action><button v-bind="toggle('password')">{{ open === 'password' ? '닫기' : hasPassword ? '변경' : '만들기' }}</button></template>
      <form v-if="open === 'password'" id="settings-password" class="mypage-row-form account-password-form" @submit.prevent="submitPassword">
        <input type="text" hidden readonly autocomplete="username" :value="user.nickname" />
        <input v-if="hasPassword" v-model="passwords.current" aria-label="현재 비밀번호" type="password" placeholder="현재 비밀번호" autocomplete="current-password" maxlength="72" :disabled="busy" />
        <input v-model="passwords.next" aria-label="새 비밀번호" type="password" :placeholder="hasPassword ? '새 비밀번호' : '로그인용 비밀번호 정하기'" autocomplete="new-password" maxlength="72" :disabled="busy" />
        <input v-model="passwords.confirm" aria-label="새 비밀번호 확인" type="password" placeholder="새 비밀번호 한 번 더" autocomplete="new-password" maxlength="72" :disabled="busy" />
        <p v-if="passwords.next && !nextValid" class="account-hint">새 비밀번호는 8자 이상, 최대 72바이트로 정해 주세요.</p>
        <p v-if="passwords.confirm && passwords.next !== passwords.confirm" role="alert" class="account-hint">두 비밀번호가 다릅니다.</p>
        <button class="ds-btn ds-btn--primary ds-btn--sm" :disabled="busy || (hasPassword && !passwords.current) || !nextValid || passwords.next !== passwords.confirm">비밀번호 변경</button>
      </form>
    </Row>
    <Row icon="mail" label="비밀번호 찾기 이메일" :value="emailInfo.email || '등록 안 됨'">
      <template #action><button v-bind="toggle('email')">{{ open === 'email' ? '닫기' : emailInfo.email ? '변경' : '등록' }}</button></template>
      <div v-if="open === 'email'" id="settings-email" class="mypage-row-panel">
        <p class="account-hint">이메일을 등록해 두면 비밀번호를 잊었을 때 재설정 메일을 받을 수 있어요.</p>
        <form class="mypage-row-form" @submit.prevent="submitEmail">
          <input v-model="emailForm.email" aria-label="이메일" type="email" :placeholder="emailInfo.email ? '바꿀 이메일' : '이메일'" autocomplete="email" maxlength="254" :disabled="busy" />
          <input v-if="hasPassword" v-model="emailForm.current" aria-label="이메일 등록용 현재 비밀번호" type="password" placeholder="현재 비밀번호" autocomplete="current-password" maxlength="72" :disabled="busy" />
          <button class="ds-btn ds-btn--primary ds-btn--sm" :disabled="busy || !emailInfo.mailEnabled || !emailForm.email.trim() || (hasPassword && !emailForm.current)">{{ emailInfo.email ? '이메일 변경' : '이메일 등록' }}</button>
        </form>
        <p v-if="!emailInfo.mailEnabled" class="account-hint">지금은 메일 서버가 준비되지 않아 이메일을 등록할 수 없어요.</p>
      </div>
    </Row>
    <Row icon="link" label="간편 로그인" value="소셜 계정 연결">
      <template #action><button v-bind="toggle('social')">{{ open === 'social' ? '닫기' : '관리' }}</button></template>
      <div v-if="open === 'social'" id="settings-social" class="mypage-row-panel"><SocialLogin :user="user" /></div>
    </Row>
    <li v-if="message" class="mypage-row-message" role="alert">{{ message }}</li>
  </MyPageSection>
</template>
