<script setup>
import { ref } from 'vue';
import api from '../api';
import { visitorId } from '../track';

const KINDS = [
  ['answer', '정답이 틀렸어요'],
  ['typo', '오타가 있어요'],
  ['explain', '해설이 이상해요'],
  ['etc', '그 밖의 문제'],
];

// 복원 문제라 오타·정답 오류가 섞일 수 있어서, 문제를 보는 자리에서 바로 알릴 수 있게 한다
const props = defineProps({
  q: { type: Object, required: true },
});

const open = ref(false);
const kind = ref('answer');
const message = ref('');
const state = ref('');

const send = () => {
  const id = visitorId();
  if (!id) { state.value = 'done'; return; }
  state.value = 'sending';
  api.post('/reports', {
    visitorId: id,
    path: window.location.pathname,
    questionId: String(props.q.id),
    questionText: (props.q.q || '').slice(0, 300),
    kind: kind.value,
    message: message.value.trim() || undefined,
  }, { timeout: 60000 })
    .then(() => { state.value = 'done'; open.value = false; message.value = ''; })
    .catch(err => { state.value = err.response?.data?.error || '보내지 못했습니다. 잠시 후 다시 시도해 주세요.'; });
};

const cancel = () => { open.value = false; state.value = ''; };
</script>

<template>
  <span v-if="state === 'done'" class="exam-report-done">제보 고마워요! 확인 후 고칠게요</span>
  <button v-else-if="!open" type="button" class="exam-report-open" title="이 문제의 오류 알리기" @click="open = true">
    오류 제보
  </button>
  <form v-else class="exam-report" @submit.prevent="send">
    <div class="exam-report-kinds">
      <label v-for="[k, label] in KINDS" :key="k" :class="kind === k ? 'on' : ''">
        <input v-model="kind" type="radio" :name="`report-${q.id}`" :value="k">
        {{ label }}
      </label>
    </div>
    <textarea
      v-model="message"
      placeholder="어디가 잘못됐는지 적어 주세요 (선택)"
      maxlength="1000"
      rows="2"
    />
    <div class="exam-report-actions">
      <button type="submit" class="exam-btn sm primary" :disabled="state === 'sending'">
        {{ state === 'sending' ? '보내는 중' : '보내기' }}
      </button>
      <button type="button" class="exam-btn sm" @click="cancel">취소</button>
      <span v-if="state && state !== 'sending'" class="exam-report-error">{{ state }}</span>
    </div>
  </form>
</template>
