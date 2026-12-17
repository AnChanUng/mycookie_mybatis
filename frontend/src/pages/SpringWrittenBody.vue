<script setup>
import { computed, ref, watch } from 'vue';
import { RouterLink } from 'vue-router';
import api from '../api';
import SpringAttempts from './SpringAttempts.vue';
import './SpringWritten.css';

// Spring 서술형 연습 본문. 로그인하면 답안을 계정에 저장하고 이전 답안과 비교해 다시 쓸 수 있다
const props = defineProps({ token: { type: String, default: '' } });

const save = ref(false);
const previous = ref(null);
const revision = ref(0);
const requestId = ref(null);
const questions = ref([]);
const index = ref(0);
const answer = ref('');
const result = ref(null);
const error = ref('');
const busy = ref(false);
const reload = ref(0);

watch(reload, (_v, _old, onCleanup) => {
  const controller = new AbortController();
  api.get('/practice/spring-written', { signal: controller.signal })
    .then(({ data }) => { questions.value = data; })
    .catch(() => { if (!controller.signal.aborted) error.value = '문제를 불러오지 못했어요.'; });
  onCleanup(() => controller.abort());
}, { immediate: true });

const question = computed(() => questions.value[index.value]);

async function submit() {
  if (busy.value || !answer.value.trim()) return;
  busy.value = true;
  error.value = '';
  try {
    const base = '/practice/spring-written/' + question.value.id;
    if (props.token && save.value) {
      const id = requestId.value || crypto.randomUUID();
      requestId.value = id;
      const { data } = await api.post(base + '/attempts', { answer: answer.value, id }, { headers: { Authorization: 'Bearer ' + props.token } });
      result.value = data.grade;
      revision.value += 1;
    } else {
      const { data } = await api.post(base + '/grade', { answer: answer.value });
      result.value = data;
    }
  } catch { error.value = '채점을 마치지 못했어요. 다시 시도해 주세요.'; }
  finally { busy.value = false; }
}

function retryLoad() { error.value = ''; reload.value += 1; }
function pick(i) {
  if (i === index.value) return;
  previous.value = null; requestId.value = null; index.value = i; answer.value = ''; result.value = null; error.value = '';
}
function typeAnswer(event) { requestId.value = null; answer.value = event.target.value; result.value = null; }
function onDelete(id) {
  if (previous.value?.id === id) previous.value = null;
  requestId.value = null;
}
function onRewrite(entry) {
  previous.value = entry;
  answer.value = entry.answer;
  result.value = null;
  requestId.value = null;
  document.querySelector('#sw-answer')?.focus();
}

// 이전 답안과 비교해 기준별로 달라진 점(새로 충족, 다시 확인, 기준 변경)
function change(item) {
  const old = previous.value?.grade.items.find(other => item.criterion === other.criterion);
  if (!old) return { text: '기준 변경', cls: '' };
  if (Boolean(old.evidence) === Boolean(item.evidence)) return null;
  return item.evidence ? { text: '새로 충족', cls: 'up' } : { text: '다시 확인', cls: 'down' };
}
</script>

<template>
  <main class="sw-page fade-in">
    <header class="page-header">
      <RouterLink to="/web" class="back-link">← 웹 개발</RouterLink>
      <h1>Spring 서술형</h1>
    </header>
    <p v-if="error" role="alert" class="sw-error">{{ error }}</p>
    <template v-if="!question">
      <button v-if="error" type="button" class="exam-btn sm" @click="retryLoad">다시 불러오기</button>
      <p v-else role="status" class="sw-muted">문제를 불러오는 중이에요.</p>
    </template>
    <template v-else>
      <nav class="sw-picker" aria-label="문제 선택">
        <button v-for="(q, i) in questions" :key="q.id" type="button" class="sw-pick" :aria-label="`${i + 1}번 문제`"
          :aria-pressed="i === index" :disabled="busy" @click="pick(i)">{{ i + 1 }}</button>
      </nav>

      <section class="sw-card sw-question" aria-labelledby="sw-title">
        <h2 id="sw-title">{{ question.title }}</h2>
        <p class="sw-prompt">{{ question.prompt }}</p>
      </section>

      <aside v-if="previous" class="sw-card sw-previous">
        <div class="sw-row">
          <strong>이전 답안, {{ previous.grade.score }} / 5점</strong>
          <button type="button" class="exam-btn sm ghost" :disabled="busy" @click="previous = null">비교 끝내기</button>
        </div>
        <blockquote>{{ previous.answer }}</blockquote>
      </aside>

      <form class="sw-card sw-answer" @submit.prevent="submit">
        <label for="sw-answer" class="sw-label">내 답안</label>
        <textarea id="sw-answer" maxlength="2000" rows="7" required :disabled="busy" :value="answer"
          placeholder="핵심 개념, 이유, 예시 순서로 적어 보세요." @input="typeAnswer" />
        <div class="sw-row">
          <span class="sw-count">{{ answer.length }} / 2000</span>
          <button class="exam-btn primary" :disabled="busy || !answer.trim()">{{ busy ? '채점 중…' : '채점하기' }}</button>
        </div>
        <label v-if="token" class="sw-save"><input v-model="save" type="checkbox" :disabled="busy"> 답안과 채점 결과를 내 계정에 저장해요(삭제하기 전까지)</label>
        <p v-else class="sw-muted">로그인하면 답안을 저장하고 이전 점수와 비교할 수 있어요.</p>
      </form>

      <section v-if="result" class="sw-card sw-result" aria-live="polite">
        <div class="sw-score">
          <p><strong>{{ result.score }}</strong> / 5점<span v-if="previous" class="sw-delta"> (이전 {{ previous.grade.score }}점)</span></p>
          <div class="sw-bar" aria-hidden="true"><span v-for="i in 5" :key="i" :class="i <= result.score ? 'on' : ''" /></div>
        </div>
        <p class="sw-muted">기준 하나에 1점이에요. 다른 표현으로 쓴 답은 자동 채점이 놓칠 수 있어요.</p>
        <ul class="sw-criteria">
          <li v-for="item in result.items" :key="item.criterion" :class="item.evidence ? 'ok' : 'miss'">
            <div class="sw-row sw-criterion">
              <span class="sw-mark" :aria-label="item.evidence ? '충족' : '부족'">{{ item.evidence ? '✓' : '✕' }}</span>
              <span>{{ item.criterion }}<em v-if="previous && change(item)" :class="['sw-change', change(item).cls]">{{ change(item).text }}</em></span>
            </div>
            <blockquote v-if="item.evidence">{{ item.evidence }}</blockquote>
            <p v-else class="sw-hint">{{ item.hint }}</p>
          </li>
        </ul>
        <div v-if="result.score < 5 && question.note" class="sw-links">
          <a class="exam-btn sm" target="_blank" rel="noreferrer" :href="'/web-essentials#web-' + question.note">관련 웹노트 복습 ↗</a>
        </div>
      </section>

      <SpringAttempts v-if="token" :key="question.id" :revision="revision" :token="token" :question="question.id"
        :busy="busy" @delete="onDelete" @rewrite="onRewrite" />
    </template>
  </main>
</template>
