<script setup>
import { computed, ref } from 'vue';
import { RouterLink, useRoute } from 'vue-router';
import api, { recentFailures } from '../api';
import { BUG_FIELDS, EMPTY, bugContent, failureTime } from '../feedbackForm';
import { account } from '../sync';
import { visitorId } from '../track';
import './FeedbackPage.css';

// 건의사항 · 버그 제보. 보내면 운영자의 GitHub 저장소에 [기능개발] · [버그] 이슈로 올라간다
const KINDS = [
  { key: 'feature', name: '기능 제안', desc: '있으면 좋겠는 기능, 바꾸면 좋을 점', placeholder: '어떤 기능이 있으면 좋을까요? 어떤 상황에서 쓰고 싶은지 함께 적어 주시면 좋아요.' },
  { key: 'bug', name: '버그 제보', desc: '안 되거나 이상하게 보이는 곳' },
];

const route = useRoute();
// 다른 화면에서 들어왔으면 그 화면 주소를 함께 보낸다(버그 재현용).
// vue-router는 링크의 state(:to="{ path: '/feedback', state: { from } }")를 history.state에 넣어 준다
const from = typeof window.history.state?.from === 'string' ? window.history.state.from : null;
const kind = ref(route.query.kind === 'bug' ? 'bug' : 'feature');
const form = ref({ ...EMPTY });
const attach = ref(true);
const bug = computed(() => kind.value === 'bug');
const failures = computed(() => (bug.value ? recentFailures() : []));
const filled = computed(() => form.value.title.trim() && (bug.value ? BUG_FIELDS.every(f => form.value[f.key].trim()) : form.value.content.trim()));
const content = computed(() => (bug.value ? bugContent(form.value, attach.value ? failures.value : []) : form.value.content.trim()));
// done: 보낸 뒤 결과. issue는 이슈 제목 앞 순번(#순번), issueUrl은 GitHub 이슈 주소(못 만들었으면 둘 다 없다)
const state = ref({ busy: false, done: null, error: '' });
const current = computed(() => KINDS.find(k => k.key === kind.value));
const setField = (key, value) => { form.value = { ...form.value, [key]: value }; };

async function submit() {
  state.value = { busy: true, done: null, error: '' };
  try {
    const headers = account() ? { Authorization: `Bearer ${account().token}` } : {};
    const { data } = await api.post('/feedback', { kind: kind.value, title: form.value.title.trim(), content: content.value, visitorId: visitorId(), path: from }, { headers, timeout: 90000 });
    const issue = Number.isInteger(data?.issue) && data.issue > 0 ? data.issue : null;
    const issueUrl = typeof data?.issueUrl === 'string' && data.issueUrl.startsWith('https://github.com/') ? data.issueUrl : null;
    state.value = { busy: false, done: { issue, issueUrl }, error: '' };
    form.value = { ...EMPTY };
  } catch (error) {
    state.value = { busy: false, done: null, error: error?.response?.data?.error || '보내지 못했습니다. 잠시 후 다시 시도해 주세요.' };
  }
}
</script>

<template>
  <div class="fb fade-in">
    <header class="page-header">
      <RouterLink :to="from || '/'" class="back-link">← {{ from ? '보던 화면으로' : '홈으로' }}</RouterLink>
      <h1>건의와 제보</h1>
      <p>보내 주신 내용은 바로 개발 목록에 올라가요. 하나씩 확인해서 고치거나 만들게요.</p>
    </header>

    <div v-if="state.done" class="fb-card fb-done" role="status">
      <span v-if="state.done.issue" class="fb-issue" :aria-label="`이슈 번호 ${state.done.issue}번`">#{{ state.done.issue }}</span>
      <b>{{ state.done.issue ? '접수됐어요. 고마워요!' : '잘 받았어요. 고마워요!' }}</b>
      <p>확인한 뒤 다음 업데이트에 반영할게요. 반영된 내용은 패치노트에서 볼 수 있어요.</p>
      <div class="fb-actions">
        <button type="button" class="fb-submit" @click="state = { busy: false, done: null, error: '' }">하나 더 보내기</button>
        <a v-if="state.done.issueUrl" :href="state.done.issueUrl" target="_blank" rel="noopener noreferrer" class="fb-link">GitHub에서 진행 상황 보기 ↗<span class="sr-only">(새 탭에서 열림)</span></a>
        <RouterLink to="/changelog" class="fb-link">패치노트 보기</RouterLink>
      </div>
    </div>
    <form v-else class="fb-card" @submit.prevent="submit">
      <div class="fb-kinds" role="radiogroup" aria-label="종류">
        <button v-for="k in KINDS" :key="k.key" type="button" role="radio" :aria-checked="kind === k.key" :class="['fb-kind', { on: kind === k.key }]" @click="kind = k.key">
          <b>{{ k.name }}</b><span>{{ k.desc }}</span>
        </button>
      </div>
      <!-- 한글 조합 중에도 글자 수와 보내기 버튼이 바로 바뀌도록 v-model 대신 :value + @input -->
      <label class="fb-field"><span>제목</span>
        <input maxlength="80" required :value="form.title" :placeholder="bug ? '예: 모의고사 채점 결과가 0점으로 나와요' : '예: 오답만 모아 시험 보기'" @input="setField('title', $event.target.value)">
      </label>
      <template v-if="bug">
        <label v-for="f in BUG_FIELDS" :key="f.key" class="fb-field"><span>{{ f.label }}</span>
          <textarea class="fb-short" :rows="f.rows" maxlength="600" required :value="form[f.key]" :placeholder="f.placeholder" @input="setField(f.key, $event.target.value)" />
        </label>
      </template>
      <label v-else class="fb-field"><span>내용</span>
        <textarea rows="7" maxlength="2000" required :value="form.content" :placeholder="current.placeholder" @input="setField('content', $event.target.value)" />
        <small class="fb-count">{{ form.content.length }} / 2000</small>
      </label>
      <div v-if="bug && failures.length > 0" class="fb-attach">
        <label><input v-model="attach" type="checkbox"> 최근 30분 동안 이 기기에서 실패한 요청 {{ failures.length }}개를 함께 보내기</label>
        <ul v-if="attach" aria-label="함께 보낼 요청 오류"><li v-for="(f, i) in failures" :key="i"><code>{{ f.method }} {{ f.path }}</code> → {{ f.status }} <span>{{ failureTime(f.at) }}</span></li></ul>
      </div>
      <p class="fb-note">이 내용은 운영자의 GitHub 저장소에 이슈로 등록돼요. 이름, 연락처 같은 개인정보는 적지 말아 주세요.<template v-if="from"> 보던 화면 주소(<code>{{ from }}</code>)가 함께 전달돼요.</template></p>
      <p v-if="state.error" class="fb-error" role="alert">{{ state.error }}</p>
      <button class="fb-submit" :disabled="state.busy || !filled">{{ state.busy ? '보내는 중…' : '보내기' }}</button>
    </form>
  </div>
</template>
