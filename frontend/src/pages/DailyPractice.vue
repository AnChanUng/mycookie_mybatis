<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue';
import { RouterLink, useRoute, useRouter } from 'vue-router';
import api from '../api';
import { DAILY_BANK, dailyItems, mailPick, recordDailyAnswer, recordDailyStat } from '../dailyPracticeRecords';
import { useExamProgress } from '../hooks/useExamProgress';
import './DailyPracticePage.css';

const MARKS = ['①', '②', '③', '④'];

// 점수 문구(5문제 기준)
function scoreMessage(correct, total) {
  if (total > 0 && correct === total) return '모두 맞혔어요. 오늘 주제는 완벽해요!';
  if (correct >= Math.ceil(total * 0.6)) return '잘했어요. 틀린 문제 해설만 한 번 더 읽어 보세요.';
  return '해설을 읽고 다시 풀면 금방 익숙해져요.';
}

// 학습 메일로 들어오는 채점 화면. 메일 본문의 오늘의 문제부터 시작해 같은 주제의 연습 문제 5개로 이어지고, 한 문제씩 풀고 바로 정답과 해설을 본다.
// 메일에서 보기를 누르면 ?pick=번호(1부터)로 들어와 그 보기로 오늘의 문제를 바로 채점한다

// 한 문제의 풀이를 오답노트용 기록과 '내 학습' 기록(로그인하면 계정에도)에 남긴다
function recordItem(save, body, item, ok) {
  recordDailyAnswer(body.day, item.index, body.theme, item.q, ok);
  save(prev => ({ ...prev, stats: recordDailyStat(prev.stats, body.day, item.index, body.theme, item.q.title, ok) }));
}

// 세트별 반응 집계(열었는지, 끝까지 풀었는지). 개인 정보 없이 횟수만 보내고, 실패해도 풀이에는 영향이 없다
function sendEvent(day, type) {
  api.post(`/daily/${encodeURIComponent(day)}/events`, { type }).catch(() => {});
}

// day마다 부모(DailyPracticePage)가 key로 새로 만든다. 그래서 day는 이 화면이 살아 있는 동안 바뀌지 않는다
const props = defineProps({ day: { type: String, required: true } });
const route = useRoute();
const router = useRouter();
// 주소의 pick은 들어올 때 한 번만 읽는다(같은 값이 여러 번 오면 첫 값). 없으면 null
const firstPick = route.query.pick;
const pickParam = (Array.isArray(firstPick) ? firstPick[0] : firstPick) ?? null;
const data = ref(null);
const error = ref('');
// order: 이번 회차에 풀 문제 번호(0부터). 처음엔 전부, "틀린 문제만 다시"를 누르면 틀린 것만
const order = ref(null);
const step = ref(0);
const picked = ref(null);
const results = ref({});
const done = ref(false);
const counted = { open: false, finish: false, mail: false };
// 다른 문제집과 같은 기록에 남겨 '내 학습'에 보이고, 로그인해 있으면 계정에도 올라간다
const { save } = useExamProgress(DAILY_BANK);

let stale = false;
onMounted(() => {
  api.get(`/daily/${encodeURIComponent(props.day)}`)
    .then(({ data: body }) => {
      if (stale) return;
      const list = dailyItems(body);
      data.value = body; order.value = list.map((_, i) => i);
      if (!counted.open) { counted.open = true; sendEvent(props.day, 'open'); }
      // 메일에서 고른 보기로 오늘의 문제를 한 번만 채점하고, 새로고침해도 다시 세지 않게 주소에서 pick을 지운다
      const pick = mailPick(pickParam, list[0]);
      if (pick !== null && !counted.mail) {
        counted.mail = true;
        const ok = pick === list[0].q.answer;
        recordItem(save, body, list[0], ok);
        results.value = { 0: ok };
        picked.value = pick;
      }
      if (pickParam !== null) {
        const query = { ...route.query }; delete query.pick;
        router.replace({ query, hash: route.hash });
      }
    })
    .catch(e => { if (!stale) error.value = e?.response?.status === 404 ? '이 날짜의 연습 문제를 찾을 수 없어요.' : '문제를 불러오지 못했어요. 잠시 뒤 다시 열어 주세요.'; });
});
onUnmounted(() => { stale = true; });

const ready = computed(() => !!data.value && !!order.value);
const items = computed(() => (data.value ? dailyItems(data.value) : []));
const total = computed(() => items.value.length);
const current = computed(() => (order.value ? order.value[Math.min(step.value, order.value.length - 1)] : 0));
const item = computed(() => items.value[current.value]);
const q = computed(() => item.value?.q);
const answered = computed(() => picked.value !== null);
const correct = computed(() => Object.values(results.value).filter(Boolean).length);
const all = computed(() => items.value.map((_, i) => i));
const wrongIdx = computed(() => all.value.filter(i => results.value[i] === false));
const optionState = i => !answered.value ? '' : i === q.value.answer ? 'right' : i === picked.value ? 'wrong' : 'idle';

function choose(i) {
  if (answered.value) return;
  const ok = i === q.value.answer;
  picked.value = i;
  results.value = { ...results.value, [current.value]: ok };
  recordItem(save, data.value, item.value, ok);
}
function next() { step.value += 1; picked.value = null; }
function finish() {
  done.value = true;
  if (!counted.finish) { counted.finish = true; sendEvent(props.day, 'finish'); }
}
function start(list) {
  order.value = list; step.value = 0; picked.value = null; done.value = false;
  if (list.length === total.value) results.value = {};
}
// React의 autoFocus 자리. 버튼이 화면에 나타날 때 초점을 준다
const vFocus = { mounted: el => el.focus() };
</script>

<template>
  <div v-if="error" class="daily-page fade-in"><p role="alert">{{ error }}</p><RouterLink class="exam-btn sm" to="/">첫 화면으로</RouterLink></div>
  <div v-else-if="!ready" class="daily-page fade-in"><p role="status">문제를 불러오는 중…</p></div>
  <div v-else class="daily-page fade-in">
    <header class="page-header">
      <p class="daily-kicker">오늘 주제, {{ data.theme }}</p>
      <h1>{{ done ? '결과' : `${step + 1} / ${order.length}번 문제` }}</h1>
    </header>

    <section v-if="!done" class="daily-card" aria-live="polite">
      <p v-if="item.mail" class="daily-tag">메일로 받은 오늘의 문제</p>
      <h2 class="daily-title">{{ q.title }}</h2>
      <p v-if="q.context" class="daily-context">{{ q.context }}</p>
      <pre v-if="q.code" class="daily-code"><code>{{ q.code }}</code></pre>
      <p class="daily-prompt">{{ q.prompt }}</p>
      <ul class="daily-options">
        <li v-for="(option, i) in q.options" :key="i">
          <button type="button" :class="`daily-option ${optionState(i)}`" :disabled="answered" :aria-pressed="picked === i" @click="choose(i)">
            <span class="daily-mark">{{ MARKS[i] }}</span>{{ option }}
          </button>
        </li>
      </ul>
      <div v-if="answered" class="daily-explain" role="status">
        <!-- 해설이 길어도 스크롤 없이 넘어가도록 버튼을 해설 위, 보기 바로 아래에 둔다 -->
        <div class="daily-verdict">
          <strong>{{ picked === q.answer ? '정답이에요' : `아쉬워요. 정답은 ${MARKS[q.answer]}번` }}</strong>
          <button v-if="step + 1 < order.length" v-focus type="button" class="exam-btn sm" @click="next">다음 문제</button>
          <button v-else v-focus type="button" class="exam-btn sm" @click="finish">결과 보기</button>
        </div>
        <p v-for="(line, i) in q.explanation" :key="i">{{ line }}</p>
      </div>
    </section>

    <section v-if="done" class="daily-card">
      <p class="daily-score"><strong>{{ correct }}</strong> / {{ total }}</p>
      <p>{{ scoreMessage(correct, total) }}</p>
      <ul class="daily-review">
        <li v-for="(row, i) in items" :key="i" :class="results[i] === false ? 'wrong' : results[i] ? 'right' : ''">
          <span aria-hidden="true">{{ results[i] === false ? '✕' : results[i] ? '○' : '–' }}</span> {{ row.mail ? '[메일] ' : '' }}{{ row.q.title }}
        </li>
      </ul>
      <div class="daily-actions">
        <button v-if="wrongIdx.length > 0" type="button" class="exam-btn sm primary" @click="start(wrongIdx)">틀린 {{ wrongIdx.length }}문제만 다시 풀기</button>
        <button type="button" class="exam-btn sm" @click="start(all)">처음부터 다시</button>
        <a v-if="data.blog?.url" class="exam-btn sm" :href="data.blog.url" target="_blank" rel="noopener noreferrer">{{ data.blog.company }} 원문 읽기</a>
        <RouterLink class="exam-btn sm" to="/web/practical">실무형 문제 더 풀기</RouterLink>
        <RouterLink class="exam-btn sm" to="/">첫 화면으로</RouterLink>
      </div>
    </section>
  </div>
</template>
