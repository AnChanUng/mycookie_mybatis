<script setup>
import { ref, watch } from 'vue';
import api from '../api';
import './SpringWritten.css';

// 내 Spring 서술형 제출 이력. 저장한 답안이 있을 때만 보이고, 고쳐 쓰기, 삭제, 오판 신고를 할 수 있다
const props = defineProps({
  token: { type: String, required: true },
  question: { type: String, required: true },
  busy: { type: Boolean, default: false },
  // 새 답안을 저장하면 바뀐다. 목록만 다시 읽어 작성 중인 신고 사유 입력을 지우지 않는다
  revision: { type: Number, default: 0 },
});
const emit = defineEmits(['rewrite', 'delete']);

const root = '/practice/spring-written';
const labels = { saved: '저장됨', pending: '검수 대기', confirmed: '오판 확인', upheld: '기존 판정 유지' };
const requestOptions = () => ({ headers: { Authorization: 'Bearer ' + props.token } });

const page = ref(0);
const reload = ref(0);
const data = ref(null);
const error = ref('');
const saving = ref(false);

watch([() => props.question, () => props.token, page, reload, () => props.revision], (_v, _old, onCleanup) => {
  const controller = new AbortController();
  api.get(root + '/' + props.question + '/attempts', { ...requestOptions(), params: { page: page.value }, signal: controller.signal })
    .then(({ data: body }) => {
      if (controller.signal.aborted) return;
      data.value = body;
      error.value = '';
    })
    .catch(() => { if (!controller.signal.aborted) error.value = '목록을 불러오지 못했어요.'; });
  onCleanup(() => controller.abort());
}, { immediate: true });

function refresh(next = 0) {
  data.value = null;
  page.value = next;
  reload.value += 1;
}

async function remove(entry) {
  if (!window.confirm('저장한 답안과 관련 신고, 검수 기록을 삭제할까요?')) return;
  saving.value = true;
  try {
    await api.delete(root + '/attempts/' + entry.id, requestOptions());
    emit('delete', entry.id);
    refresh();
  } catch { error.value = '처리하지 못했어요. 최신 목록을 확인하고 다시 시도해 주세요.'; }
  finally { saving.value = false; }
}

async function report(entry, event) {
  const text = new FormData(event.currentTarget).get('comment');
  saving.value = true;
  try {
    await api.post(root + '/attempts/' + entry.id + '/report', { text }, requestOptions());
    refresh();
  } catch { error.value = '처리하지 못했어요. 최신 목록을 확인하고 다시 시도해 주세요.'; }
  finally { saving.value = false; }
}
</script>

<template>
  <section v-if="error || data?.items.length || page > 0" class="sw-attempts">
    <div class="sw-row"><h2>내 제출 이력</h2></div>
    <p v-if="error" role="alert" class="sw-error">{{ error }}</p>
    <details v-for="entry in data?.items || []" :key="entry.id" class="sw-attempt">
      <summary>{{ new Date(entry.created).toLocaleString() }}, {{ entry.grade.score }}/5점, {{ labels[entry.status] }}</summary>
      <p>{{ entry.prompt }}</p>
      <blockquote>{{ entry.answer }}</blockquote>
      <ul>
        <li v-for="i in entry.grade.items" :key="i.criterion">{{ i.evidence ? '1점' : '0점' }}, {{ i.criterion }}
          <blockquote v-if="i.evidence">{{ i.evidence }}</blockquote>
        </li>
      </ul>
      <p v-if="entry.reason">신고 사유: {{ entry.reason }}</p>
      <p v-if="entry.review">검수 의견: {{ entry.review }}</p>
      <div class="sw-links">
        <button type="button" class="exam-btn sm primary" :disabled="busy || saving" @click="emit('rewrite', entry)">고쳐 쓰고 비교하기</button>
        <button type="button" class="exam-btn sm ghost" :disabled="busy || saving" @click="remove(entry)">기록 삭제</button>
      </div>
      <form v-if="entry.status === 'saved'" class="sw-report" @submit.prevent="report(entry, $event)">
        <p>신고하면 관리자에게 이 답안과 채점 결과, 사유가 공유됩니다. 개인정보는 입력하지 마세요.</p>
        <label>오판으로 생각한 항목과 이유
          <textarea required name="comment" maxlength="500" /></label>
        <button class="exam-btn sm" :disabled="busy || saving">오판 신고</button>
      </form>
    </details>
    <div v-if="page > 0 || data?.more" class="sw-links">
      <button v-if="page > 0" type="button" class="exam-btn sm" :disabled="saving" @click="refresh(page - 1)">이전</button>
      <button v-if="data?.more" type="button" class="exam-btn sm" :disabled="saving" @click="refresh(page + 1)">다음</button>
    </div>
  </section>
</template>
