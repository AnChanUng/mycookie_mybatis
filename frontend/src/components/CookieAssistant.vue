<script setup>
import { computed, ref, shallowRef, useTemplateRef, watch } from 'vue';
import { useRoute } from 'vue-router';
import CookieAnswer from './CookieAnswer.vue';
import RobotIcon from './RobotIcon.vue';
import api from '../api';
import './CookieAssistant.css';

const props = defineProps({ token: { type: String, default: '' } });

const route = useRoute();
// 문제를 연결한 화면을 떠나면 연결을 보여 주지 않는다. React의 location.key 자리에 주소(fullPath)를 쓴다
const pageKey = computed(() => route.fullPath);
const selection = shallowRef(null);
const study = computed(() => (selection.value?.pageKey === pageKey.value ? selection.value.question : null));
const open = ref(false);
const message = ref('');
const turns = ref([]);
const busy = ref(false);
const remaining = ref(null);
const input = useTemplateRef('input');
const toggle = useTemplateRef('toggle');
const turnsBox = useTemplateRef('turnsBox');
let opener = null;

// 부모(Layout)가 ref로 부른다(React의 useImperativeHandle)
defineExpose({
  openQuestion(question, trigger) {
    opener = trigger;
    selection.value = { question, pageKey: pageKey.value };
    open.value = true;
    input.value?.focus();
  },
});

// 창이 그려진 뒤에 입력 칸으로 초점을 옮긴다
watch(open, isOpen => { if (isOpen) input.value?.focus(); }, { flush: 'post' });
// 새 질문이 붙으면 그 질문이 맨 위에 오게 내린다
watch([open, turns], () => {
  const box = turnsBox.value;
  const turn = box?.querySelector(':scope > article:last-of-type');
  if (open.value && turn) box.scrollTop = turn.offsetTop;
}, { flush: 'post' });

function close() {
  open.value = false;
  const trigger = opener;
  opener = null;
  (trigger?.isConnected ? trigger : toggle.value)?.focus();
}

async function send(text) {
  const question = text.trim();
  if (!question || busy.value) return;
  busy.value = true; message.value = '';
  // 보낼 때 연결된 문제를 대화에 함께 남겨, 답을 기다리는 동안 다른 문제를 골라도 답이 어느 문제의 것인지 보이게 한다
  const linked = study.value;
  const studyTitle = linked?.title;
  turns.value = [...turns.value, { question, studyTitle }];
  const finish = reply => { turns.value = [...turns.value.slice(0, -1), { question, studyTitle, ...reply }]; };
  try {
    const studyReference = linked ? { bank: linked.bank, id: linked.id } : undefined;
    const { data } = await api.post('/chatbot/ask', { message: question, studyReference }, { timeout: 32000, headers: props.token ? { Authorization: 'Bearer ' + props.token } : {} });
    finish(data);
    remaining.value = data.remainingToday;
  } catch (error) {
    const status = error.response?.status;
    const known = status >= 400 && status < 500 && error.response?.data?.error;
    finish({ answer: known || (status === 429 ? '오늘 질문 한도를 다 썼어요.' : '답변을 받지 못했어요. 잠시 뒤 다시 시도해 주세요.') });
  } finally { busy.value = false; }
}

const suggestions = computed(() => (study.value
  ? ['이 문제 해설 보여 줘']
  : ['트랜잭션 격리 수준이 뭐예요?', '등급은 어떻게 올라가요?', '대결은 어떻게 해요?', '전공노트 사용법을 알려주세요.']));

function suggest(q) {
  send(q);
  input.value?.focus();
}

function reset() {
  turns.value = [];
  selection.value = null;
}

// 한글을 조합하는 중의 Enter는 보내지 않는다
function onKeydown(e) {
  if (e.key === 'Enter' && !e.shiftKey && !e.isComposing) {
    e.preventDefault();
    e.currentTarget.form.requestSubmit();
  }
}

function launch() {
  if (open.value) close();
  else open.value = true;
}
</script>

<template>
  <aside class="cookie-help" @keydown.esc="close">
    <button
      ref="toggle"
      type="button"
      class="cookie-help-launcher"
      aria-label="쿠키 도우미 챗봇"
      title="쿠키 도우미 챗봇"
      :aria-expanded="open"
      @click="launch"
    >
      <RobotIcon :size="38" />
    </button>
    <section v-if="open" aria-label="쿠키 도우미">
      <header class="cookie-head">
        <span class="cookie-badge" aria-hidden="true"><RobotIcon :size="24" /></span>
        <div class="cookie-head-text"><strong>쿠키 도우미</strong><small>개인정보는 입력하지 마세요.</small></div>
        <button type="button" class="cookie-new" :disabled="busy" @click="reset">새 대화</button>
        <button type="button" class="cookie-close" aria-label="닫기" @click="close"><svg width="18" height="18" viewBox="0 0 24 24" aria-hidden="true" focusable="false"><path d="M6 6l12 12M18 6L6 18" stroke="currentColor" stroke-width="2" stroke-linecap="round" /></svg></button>
      </header>
      <div v-if="study" class="cookie-study-context">
        <small>연결된 문제: {{ study.title }}</small>
        <button type="button" @click="selection = null">연결 해제</button>
      </div>
      <div ref="turnsBox" class="cookie-turns" aria-live="polite">
        <div v-if="study || !turns.length" class="cookie-suggestions">
          <button v-for="q in suggestions" :key="q" type="button" :disabled="busy" @click="suggest(q)">{{ q }}</button>
        </div>
        <article v-for="(t, i) in turns" :key="i">
          <p class="cookie-question"><small v-if="t.studyTitle" class="cookie-turn-study">문제: {{ t.studyTitle }}</small>{{ t.question }}</p>
          <p v-if="!t.answer" class="cookie-wait">자료를 찾아 답변을 작성하고 있어요…</p>
          <CookieAnswer v-else :turn="t" />
        </article>
      </div>
      <!-- v-model 대신 :value + @input: 한글을 조합하는 중에도 글과 버튼 상태가 바로 따라오게 한다 -->
      <form @submit.prevent="send(message)">
        <textarea ref="input" aria-label="질문" :placeholder="study ? '예: ③번은 왜 틀렸어요?' : '궁금한 점을 물어보세요'" rows="2" maxlength="500" :value="message"
          @input="message = $event.target.value" @keydown="onKeydown" />
        <button class="cookie-send" :disabled="busy || !message.trim()">질문 보내기</button>
      </form>
      <small v-if="remaining !== null" class="cookie-remaining">오늘 남은 개인 질문 {{ remaining }}회</small>
    </section>
  </aside>
</template>
