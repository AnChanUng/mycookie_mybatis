<script setup>
import { computed, ref, shallowRef, useTemplateRef, watch } from 'vue';
import { useRoute } from 'vue-router';
import CookieAnswer from './CookieAnswer.vue';
import CookieBotSays from './CookieBotSays.vue';
import RobotIcon from './RobotIcon.vue';
import api from '../api';
import './CookieAssistant.css';

const props = defineProps({ token: { type: String, default: '' } });

// 말풍선 옆 시간: "오전 10:02"
const clock = time => new Intl.DateTimeFormat('ko-KR', { hour: 'numeric', minute: '2-digit' }).format(time);
// 날짜 구분선: 오늘 물은 것은 "오늘", 창을 열어 둔 채 날이 바뀌었으면 그 날짜("12월 15일 월요일")
const dayLabel = time => (time.toDateString() === new Date().toDateString() ? '오늘'
  : new Intl.DateTimeFormat('ko-KR', { month: 'long', day: 'numeric', weekday: 'long' }).format(time));
const SUGGESTIONS = ['트랜잭션 격리 수준이 뭐예요?', '등급은 어떻게 올라가요?', '대결은 어떻게 해요?', '전공노트 사용법을 알려주세요.'];
const newDay = i => i === 0 || turns.value[i].askedAt.toDateString() !== turns.value[i - 1].askedAt.toDateString();

const route = useRoute();
// 문제를 연결한 화면을 떠나면 연결을 보여 주지 않는다. 화면이 바뀐 것은 주소(fullPath)로 안다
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

// 부모(Layout)가 ref로 부른다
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
  const askedAt = new Date();
  turns.value = [...turns.value, { question, studyTitle, askedAt }];
  const finish = reply => { turns.value = [...turns.value.slice(0, -1), { question, studyTitle, askedAt, answeredAt: new Date(), ...reply }]; };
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

const suggestions = computed(() => (study.value ? ['이 문제 해설 보여 줘'] : SUGGESTIONS));
// 대화 중에는 아직 묻지 않은 질문을 빠른 답장으로 둔다. 대화 중에 문제를 연결했으면 그 문제 해설 질문을 둔다
const quick = computed(() => (study.value ? ['이 문제 해설 보여 줘'] : SUGGESTIONS.filter(q => !turns.value.some(t => t.question === q))));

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
        <span class="cookie-badge" aria-hidden="true"><RobotIcon :size="26" /></span>
        <div class="cookie-head-text"><strong>쿠키 도우미</strong><small>마이쿠키 학습 도우미</small></div>
        <button type="button" class="cookie-new" :disabled="busy" @click="reset">새 대화</button>
        <button type="button" class="cookie-close" aria-label="닫기" @click="close"><svg width="18" height="18" viewBox="0 0 24 24" aria-hidden="true" focusable="false"><path d="M6 6l12 12M18 6L6 18" stroke="currentColor" stroke-width="2" stroke-linecap="round" /></svg></button>
      </header>
      <div v-if="study" class="cookie-study-context">
        <small>연결된 문제: {{ study.title }}</small>
        <button type="button" @click="selection = null">연결 해제</button>
      </div>
      <div ref="turnsBox" class="cookie-turns" aria-live="polite">
        <!-- 처음 열면 인사 말풍선과 "무엇을 도와드릴까요?" 메뉴를 보여 준다. 문제를 연결했으면 그 문제 해설 질문만 -->
        <template v-if="!turns.length">
          <div class="cookie-day"><span>오늘</span></div>
          <CookieBotSays><p class="cookie-bubble">안녕하세요, 쿠키 도우미예요.<br />공부하다 막힌 개념이나 사이트 사용법을 물어보세요.</p></CookieBotSays>
          <div class="cookie-menu">
            <strong>무엇을 도와드릴까요?</strong>
            <button v-for="q in suggestions" :key="q" type="button" :disabled="busy" @click="suggest(q)">
              <span>{{ q }}</span><svg width="16" height="16" viewBox="0 0 24 24" aria-hidden="true" focusable="false"><path d="M9 6l6 6-6 6" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" /></svg>
            </button>
          </div>
        </template>
        <article v-for="(t, i) in turns" :key="i">
          <div v-if="newDay(i)" class="cookie-day"><span>{{ dayLabel(t.askedAt) }}</span></div>
          <div class="cookie-row cookie-row-me">
            <time class="cookie-time">{{ clock(t.askedAt) }}</time>
            <p class="cookie-question"><small v-if="t.studyTitle" class="cookie-turn-study">문제: {{ t.studyTitle }}</small>{{ t.question }}</p>
          </div>
          <CookieBotSays :time="t.answeredAt ? clock(t.answeredAt) : ''">
            <p v-if="!t.answer" class="cookie-wait">자료를 찾아 답변을 작성하고 있어요…</p>
            <CookieAnswer v-else :turn="t" />
          </CookieBotSays>
        </article>
      </div>
      <div v-if="turns.length > 0" class="cookie-quick" aria-label="이어서 물어보기">
        <button v-for="q in quick" :key="q" type="button" :disabled="busy" @click="suggest(q)">{{ q }}</button>
      </div>
      <div class="cookie-foot">
      <!-- v-model 대신 :value + @input: 한글을 조합하는 중에도 글과 버튼 상태가 바로 따라오게 한다 -->
      <form @submit.prevent="send(message)">
        <textarea ref="input" aria-label="질문" :placeholder="study ? '예: ③번은 왜 틀렸어요?' : '궁금한 점을 물어보세요'" rows="1" maxlength="500" :value="message"
          @input="message = $event.target.value" @keydown="onKeydown" />
        <button class="cookie-send" aria-label="질문 보내기" title="질문 보내기" :disabled="busy || !message.trim()">
          <svg width="18" height="18" viewBox="0 0 24 24" aria-hidden="true" focusable="false"><path d="M12 19V5M6 11l6-6 6 6" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round" /></svg>
        </button>
      </form>
      <small v-if="remaining !== null" class="cookie-remaining">오늘 남은 개인 질문 {{ remaining }}회</small>
      </div>
    </section>
  </aside>
</template>
