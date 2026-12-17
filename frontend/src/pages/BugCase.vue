<script setup>
import { computed, ref } from 'vue';
import { BUG_HUNT } from '../data/bugHunt';
import Code from '../components/Code.vue';
import CodeTokens from '../components/CodeTokens.vue';
import { tokenize } from '../codeTokens';

const props = defineProps({
  question: { type: Object, required: true },
  answer: { type: Object, default: undefined },
});
// 답을 내면 submit 이벤트(line, reason)
const emit = defineEmits(['submit']);

const q = computed(() => props.question);
const line = ref(props.answer?.line ?? null);
const reason = ref(props.answer?.reason ?? null);
const hint = ref(false);

const lines = computed(() => q.value.code.split('\n').map((code, i) => ({ code, number: i + 1, tokens: tokenize(code || ' ') })));
const lineState = (number) => (props.answer
  ? number === q.value.bugLine ? 'correct' : number === line.value ? 'wrong' : ''
  : number === line.value ? 'selected' : '');
const reasonClass = (i) => (props.answer
  ? i === q.value.a ? 'correct' : i === reason.value ? 'wrong' : ''
  : i === reason.value ? 'selected' : '');
</script>

<template>
  <article class="bug-hunt-case">
    <div class="bug-hunt-tags"><span>{{ BUG_HUNT.sections[q.sec].name }}</span><span>{{ q.difficulty }}</span></div>
    <h2>{{ q.title }}</h2><p class="bug-hunt-prompt">{{ q.prompt }}</p>
    <fieldset class="bug-hunt-fieldset"><legend>1. 버그의 원인이 되는 줄은?</legend>
      <div class="bug-hunt-code" role="group" aria-label="버그가 있는 코드 줄 선택">
        <button v-for="row in lines" :key="row.number" type="button" :class="`bug-hunt-line ${lineState(row.number)}`" :aria-pressed="row.number === line"
          :aria-label="`${row.number}행: ${row.code || '빈 줄'}`" :disabled="Boolean(answer)" @click="line = row.number">
          <span class="bug-hunt-line-number" aria-hidden="true">{{ row.number }}</span><code><CodeTokens :tokens="row.tokens" /></code>
          <span v-if="answer && row.number === q.bugLine" class="bug-hunt-line-label">범인</span>
        </button>
      </div>
      <p class="bug-hunt-record">{{ line ? `${line}행 선택됨` : '코드 줄을 누르거나 Tab 키로 이동한 뒤 Enter로 선택하세요.' }}</p>
    </fieldset>
    <fieldset class="bug-hunt-fieldset"><legend>2. 그 줄이 잘못된 이유는?</legend>
      <div class="bug-hunt-reasons"><button v-for="(option, i) in q.reasons" :key="i" type="button"
        :aria-pressed="reason === i" :disabled="Boolean(answer)" :class="reasonClass(i)" @click="reason = i">
        <span>{{ i + 1 }}</span>{{ option }}<b v-if="answer && i === q.a">정답</b>
      </button></div>
    </fieldset>
    <div v-if="!answer" class="bug-hunt-submit">
      <button type="button" class="exam-btn primary" :disabled="line === null || reason === null" @click="emit('submit', line, reason)">범인 지목하기</button>
      <button type="button" class="exam-btn" :aria-expanded="hint" @click="hint = !hint">{{ hint ? '힌트 접기' : '힌트 보기' }}</button>
      <p v-if="hint" class="bug-hunt-hint">힌트: {{ q.hint }}</p>
    </div>
    <section v-else :class="`bug-hunt-review ${answer.correct ? 'correct' : ''}`" aria-label="사건 해설">
      <h3 role="status">{{ answer.correct ? '정확히 검거했습니다!' : '놓친 단서를 확인해 보세요.' }} {{ answer.points }} / 20점</h3>
      <p>줄 찾기 {{ answer.lineCorrect ? '정답' : '오답' }}, 이유 찾기 {{ answer.reasonCorrect ? '정답' : '오답' }}</p>
      <p><strong>정답: {{ q.bugLine }}행, {{ q.reasons[q.a] }}</strong></p>
      <p>{{ q.e }}</p><h4>이렇게 고치면 됩니다</h4><Code :code="q.fixedCode" />
    </section>
  </article>
</template>
