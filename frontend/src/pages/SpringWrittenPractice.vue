<script setup>
import { computed, ref, watch } from 'vue';
import api from '../api';
import './ArchitecturePractice.css';

const questions = ref([]);
const index = ref(0);
const answer = ref('');
const result = ref(null);
const error = ref('');
const busy = ref(false);
const reload = ref(0);
// 처음 한 번, 그리고 "다시 불러오기"를 누를 때마다 문제를 불러온다. 화면을 떠나거나 다시 부르면 앞 요청은 끊는다
watch(reload, (value, old, onCleanup) => {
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
    const { data } = await api.post('/practice/spring-written/' + question.value.id + '/grade', { answer: answer.value });
    result.value = data;
  } catch { error.value = '채점을 마치지 못했어요. 다시 시도해 주세요.'; }
  finally { busy.value = false; }
}
function retryLoad() { error.value = ''; reload.value += 1; }
function choose(event) {
  index.value = Number(event.target.value); answer.value = ''; result.value = null; error.value = '';
}
function typeAnswer(event) { answer.value = event.target.value; result.value = null; }
const sourceText = computed(() => question.value.source.replace(/\s*·\s*/g, ', '));
</script>

<template>
  <main class="architecture-practice fade-in">
    <h1>Spring 서술형 연습</h1>
    <p v-if="error" role="alert">{{ error }}</p>
    <template v-if="!question">
      <button v-if="error" @click="retryLoad">다시 불러오기</button>
      <p v-else>문제를 불러오는 중이에요.</p>
    </template>
    <template v-else>
      <label>문제 선택 <select :disabled="busy" :value="index" @change="choose">
        <option v-for="(q, i) in questions" :key="q.id" :value="i">{{ q.title }}</option>
      </select></label>
      <h2>{{ question.title }}</h2><p>{{ question.prompt }}</p>
      <form class="architecture-answer" @submit.prevent="submit">
        <label>내 답안<textarea maxlength="2000" rows="6" required :disabled="busy" :value="answer" @input="typeAnswer" /></label>
        <button :disabled="busy || !answer.trim()">{{ busy ? '채점 중…' : '연습 점수 확인' }}</button>
      </form>
      <section v-if="result" aria-live="polite">
        <h2>{{ result.score }} / 5점</h2>
        <p>항목당 1점입니다. 다른 표현으로 쓴 답은 자동 채점에서 놓칠 수 있어요.</p>
        <ul>
          <li v-for="item in result.items" :key="item.criterion">
            <strong>{{ item.evidence ? '1점' : '0점' }}</strong>, {{ item.criterion }}
            <blockquote v-if="item.evidence">{{ item.evidence }}</blockquote>
          </li>
        </ul>
        <p>{{ sourceText }}, <a :href="question.url">Spring 공식 설명 읽기</a></p>
      </section>
    </template>
  </main>
</template>
