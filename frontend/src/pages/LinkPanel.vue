<script setup>
import { computed, ref } from 'vue';
import { RouterLink } from 'vue-router';
import { account, linkOAuth, OAUTH_LABELS, signUpOAuth } from '../sync';

// 처음 들어온 소셜 계정: 닉네임을 정해 새로 시작하거나 기존 계정에 연결한다(AuthCallbackPage 안에서만 쓴다). onDone 은 @done 이벤트
const props = defineProps({
  provider: { type: String, default: '' },
  ticket: { type: String, default: '' },
  suggestedNickname: { type: String, default: '' },
});
const emit = defineEmits(['done']);

const errorText = error => error?.response?.data?.error || error?.message || '로그인하지 못했습니다. 다시 시도해 주세요.';

const label = computed(() => OAUTH_LABELS[props.provider] || props.provider);
const current = account();
const mode = ref('signup');
const form = ref({ nickname: '', password: '', newNickname: (props.suggestedNickname || '').slice(0, 20) });
const busy = ref(false);
const message = ref('');
async function run(action) {
  busy.value = true; message.value = '';
  try { await action(); emit('done'); }
  catch (error) { message.value = errorText(error); }
  finally { busy.value = false; }
}
const choose = next => { mode.value = next; message.value = ''; };
</script>

<template>
  <!-- 이미 로그인한 상태에서 소셜 계정을 연결할 때 -->
  <template v-if="current">
    <span class="auth-provider">{{ label }}</span>
    <h2 class="auth-title">{{ label }} 계정 연결</h2>
    <p class="auth-sub"><strong>{{ current.nickname }}</strong> 계정에 {{ label }} 계정을 연결해요. 다음부터는 {{ label }}로 바로 로그인할 수 있어요.</p>
    <button type="button" class="auth-submit" :disabled="busy" @click="run(() => linkOAuth(ticket))">{{ busy ? '연결하는 중…' : `${current.nickname} 계정에 연결` }}</button>
    <div class="auth-links"><RouterLink to="/account#settings">취소</RouterLink></div>
    <p v-if="message" class="auth-message" role="alert">{{ message }}</p>
  </template>

  <template v-else>
    <span class="auth-provider">{{ label }}로 시작하기</span>
    <h2 class="auth-title">{{ mode === 'signup' ? '닉네임을 정해 주세요' : '기존 계정에 연결' }}</h2>
    <p class="auth-sub">{{ mode === 'signup'
      ? '나의쿠키에서 쓸 닉네임만 정하면 바로 시작해요. 순위와 채팅에 이 이름이 보여요.'
      : '쓰던 계정이 있다면 한 번만 로그인해 주세요. 지금까지의 학습 기록을 그대로 이어서 볼 수 있어요.' }}</p>

    <div class="auth-tabs" role="tablist" aria-label="가입 방법">
      <button type="button" role="tab" :aria-selected="mode === 'signup'" :class="mode === 'signup' ? 'on' : ''" @click="choose('signup')">새로 시작하기</button>
      <button type="button" role="tab" :aria-selected="mode === 'link'" :class="mode === 'link' ? 'on' : ''" @click="choose('link')">기존 계정 연결</button>
    </div>

    <form v-if="mode === 'signup'" class="auth-form" @submit.prevent="run(() => signUpOAuth(ticket, form.newNickname.trim()))">
      <label class="auth-field"><span>닉네임</span>
        <input v-model="form.newNickname" aria-label="새 닉네임" placeholder="1~20자" maxlength="20" autocomplete="nickname" :disabled="busy" />
      </label>
      <button class="auth-submit" :disabled="busy || !form.newNickname.trim()">{{ busy ? '가입하는 중…' : '시작하기' }}</button>
    </form>
    <form v-else class="auth-form" @submit.prevent="run(() => linkOAuth(ticket, form.nickname.trim(), form.password))">
      <label class="auth-field"><span>닉네임 또는 인증한 이메일</span>
        <input v-model="form.nickname" aria-label="기존 닉네임" autocomplete="username" maxlength="254" :disabled="busy" />
      </label>
      <label class="auth-field"><span>비밀번호</span>
        <input v-model="form.password" aria-label="비밀번호" type="password" autocomplete="current-password" maxlength="72" :disabled="busy" />
      </label>
      <button class="auth-submit" :disabled="busy || !form.nickname.trim() || !form.password">{{ busy ? '연결하는 중…' : '연결하고 로그인' }}</button>
    </form>

    <p v-if="message" class="auth-message" role="alert">{{ message }}</p>
    <p v-if="mode === 'signup'" class="auth-note">닉네임은 나중에 내 계정에서 바꿀 수 있어요.</p>
  </template>
</template>
