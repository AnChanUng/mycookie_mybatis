<script setup>
import { computed, nextTick, onMounted, ref, useTemplateRef, watch } from 'vue';
import { confirmUnsubscribe, requestUnsubscribe, subscribeNewsletter, verifyNewsletter } from '../newsletterStatus';
import { RESEND_SECONDS } from './headerSubscribeConst';
import CheckIcon from './CheckIcon.vue';

// 구독 창(HeaderSubscribe) 안의 한 흐름(구독 또는 해지): email → code → done
// 받는 메일 미리보기(첫 화면 휴대폰 알림 카드와 같은 모양)
const PREVIEW = [
  { tag: '실무형 문제', text: '코드와 상황이 있는 4지선다 1개', tone: 'var(--tone-web)' },
  { tag: '읽을거리', text: '문제와 이어지는 기업 기술블로그와 공식 문서', tone: 'var(--tone-news)' },
  { tag: '정답과 해설', text: '보기를 누르면 바로 채점하고 내 학습에 기록', tone: 'var(--tone-exam)' },
];

const FLOWS = {
  subscribe: {
    eyebrow: '학습 메일',
    title: '평일 아침, 문제 한 통',
    sub: '월요일부터 금요일까지 아침 8시 30분에 보내 드려요.',
    send: subscribeNewsletter,
    verify: verifyNewsletter,
    sendLabel: '인증 번호 받기',
    confirmLabel: '확인',
    emailLabel: '구독할 이메일',
  },
  cancel: {
    eyebrow: '구독 해지',
    title: '언제든 해지할 수 있어요',
    sub: '구독한 이메일로 6자리 번호를 보내 드려요. 번호를 넣으면 바로 해지되고, 이메일 주소도 지워져요.',
    send: requestUnsubscribe,
    verify: confirmUnsubscribe,
    sendLabel: '해지 번호 받기',
    confirmLabel: '해지하기',
    emailLabel: '구독 중인 이메일',
  },
};

const props = defineProps({ kind: { type: String, required: true } });
// 닫기와 화면 바꾸기는 close, switch 이벤트
defineEmits(['close', 'switch']);

const flow = computed(() => FLOWS[props.kind]);
const input = useTemplateRef('input');
const step = ref('email');
const email = ref('');
const agree = ref(false);
const code = ref('');
const busy = ref(false);
const wait = ref(0);
const error = ref('');

// 번호를 다시 받을 수 있을 때까지 남은 초를 센다
watch(wait, (now, _old, onCleanup) => {
  if (now <= 0) return;
  const timer = setTimeout(() => { wait.value -= 1; }, 1000);
  onCleanup(() => clearTimeout(timer));
});
// 단계가 바뀌면 그 단계의 입력 칸에 초점을 둔다
const focusInput = () => nextTick(() => input.value?.focus?.());
onMounted(focusInput);
watch(step, focusInput);

async function sendCode() {
  if (busy.value || wait.value > 0) return;
  busy.value = true; error.value = '';
  try {
    await flow.value.send(email.value);
    step.value = 'code'; code.value = ''; wait.value = RESEND_SECONDS;
  } catch (e) {
    error.value = e?.response?.data?.error || '인증 번호를 보내지 못했어요. 잠시 후 다시 시도해 주세요.';
  } finally { busy.value = false; }
}

async function confirm() {
  if (busy.value || !/^\d{6}$/.test(code.value)) return;
  busy.value = true; error.value = '';
  try {
    await flow.value.verify(email.value, code.value);
    step.value = 'done';
  } catch (e) {
    error.value = e?.response?.data?.error || '확인하지 못했어요. 잠시 후 다시 시도해 주세요.';
  } finally { busy.value = false; }
}

const back = () => { step.value = 'email'; code.value = ''; error.value = ''; wait.value = 0; };
// 숫자만 6자리까지. 걸러 낸 값을 입력 칸에도 바로 되돌려 쓴다
const onCode = e => {
  code.value = e.target.value.replace(/\D/g, '').slice(0, 6);
  if (e.target.value !== code.value) e.target.value = code.value;
};
</script>

<template>
  <div v-if="step === 'done'" class="hs-done" role="status">
    <span :class="['hs-done-icon', { quiet: kind === 'cancel' }]"><CheckIcon /></span>
    <template v-if="kind === 'subscribe'">
      <b id="hs-title">구독이 시작됐어요</b>
      <p><span class="hs-mail">{{ email }}</span>로 다음 평일 아침 8시 30분부터 학습 메일이 도착해요(월~금).</p>
    </template>
    <template v-else>
      <b id="hs-title">구독을 해지했어요</b>
      <p><span class="hs-mail">{{ email }}</span> 주소를 지웠어요. 이제 학습 메일이 가지 않아요.</p>
    </template>
    <button type="button" class="hs-submit wide" @click="$emit('close')">닫기</button>
    <button v-if="kind === 'cancel'" type="button" class="hs-link" @click="$emit('switch')">다시 구독하기</button>
  </div>

  <template v-else>
    <p class="hs-eyebrow">{{ flow.eyebrow }}</p>
    <h2 id="hs-title" class="hs-title">{{ flow.title }}</h2>
    <p class="hs-sub">{{ flow.sub }}</p>

    <div v-if="kind === 'subscribe' && step === 'email'" class="hs-preview" aria-label="받는 내용">
      <div class="hs-preview-head">
        <img src="/brand-cookie.svg" alt="" width="22" height="22" />
        <b>나의쿠키</b><em>오늘의 학습</em><small>08:30</small>
      </div>
      <ul>
        <li v-for="p in PREVIEW" :key="p.tag" :style="{ '--tone': p.tone }"><i>{{ p.tag }}</i><span>{{ p.text }}</span></li>
      </ul>
    </div>

    <form v-if="step === 'email'" class="hs-form" @submit.prevent="sendCode">
      <div class="hs-row">
        <input ref="input" v-model="email" class="hs-field" type="email" :aria-label="flow.emailLabel" placeholder="이메일 주소" autocomplete="email" maxlength="254" required
          :disabled="busy" />
        <button type="submit" :class="['hs-submit', { quiet: kind === 'cancel' }]" :disabled="busy || (kind === 'subscribe' && !agree) || !email.trim()">{{ busy ? '보내는 중…' : flow.sendLabel }}</button>
      </div>
      <label v-if="kind === 'subscribe'" class="hs-agree">
        <input v-model="agree" type="checkbox" :disabled="busy" />
        <span>학습 메일 수신과 이메일 수집, 이용에 동의해요. 해지하면 이메일은 바로 지워져요.</span>
      </label>
      <p v-if="error" class="hs-error" role="alert">{{ error }}</p>
    </form>

    <form v-if="step === 'code'" class="hs-form" @submit.prevent="confirm">
      <p class="hs-desc"><span class="hs-mail">{{ email }}</span>로 6자리 번호를 보냈어요. 10분 안에 입력해 주세요. 메일이 안 보이면 스팸함도 확인해 주세요.</p>
      <input ref="input" class="hs-field hs-code" inputmode="numeric" autocomplete="one-time-code" aria-label="인증 번호 6자리" placeholder="000000" maxlength="6"
        :disabled="busy" :value="code" @input="onCode" />
      <button type="submit" :class="['hs-submit', 'wide', { quiet: kind === 'cancel' }]" :disabled="busy || !/^\d{6}$/.test(code)">{{ busy ? '확인하는 중…' : flow.confirmLabel }}</button>
      <div class="hs-links">
        <button type="button" class="hs-link" :disabled="busy || wait > 0" @click="sendCode">{{ wait > 0 ? `${wait}초 뒤에 다시 받을 수 있어요` : '인증 번호 다시 받기' }}</button>
        <button type="button" class="hs-link" :disabled="busy" @click="back">이메일 바꾸기</button>
      </div>
      <p v-if="error" class="hs-error" role="alert">{{ error }}</p>
    </form>

    <p v-if="kind === 'subscribe'" class="hs-trust">광고 없이 학습 메일만 보내요. 메일마다 수신 거부 링크가 있어요.</p>
  </template>
</template>
