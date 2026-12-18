<script setup>
import { computed, nextTick, onMounted, ref, watch } from 'vue';
import { RouterLink, useRoute, useRouter } from 'vue-router';
import { CS_NOTES, NOTE_SOURCES } from '../data/csNotes';
import useNotesProgress from '../hooks/useNotesProgress';
import NoteAnswer from '../components/NoteAnswer.vue';
import { usePageMeta } from '../seo';
import { notePath, questionDescription, questionTitle } from '../questionSeo';
import './CsNotesPage.css';

const entries = CS_NOTES.flatMap(s => s.items.map(e => ({ ...e, subject: s.title, section: s.id })));
const STATUS_TEXT = {
  guest: '학습 완료 기록은 로그인 후 계정에 저장됩니다.', loading: '계정 기록을 불러오는 중…',
  saving: '계정에 저장하는 중…', saved: '계정에 저장됨',
  error: '서버 연결에 실패했습니다. 변경된 체크는 이 기기에 보관되며 재시도하면 저장됩니다.',
  expired: '로그인이 만료되었습니다. 내 계정에서 다시 로그인해 주세요.',
};

// user는 만들 때 한 번만 읽는다(계정이 바뀌면 부모가 key로 다시 만든다)
const props = defineProps({ user: { type: Object, default: null } });
const route = useRoute();
const router = useRouter();
// 이 화면(/notes, /notes/:id)에 있는지. 다른 화면으로 떠나는 중에 바뀐 주소를 이 화면 것으로 읽지 않게 한다
const onPage = () => route.path === '/notes' || route.path.startsWith('/notes/');
const subject = ref('');
const query = ref('');
const hideDone = ref(false);
const opened = ref({});
const { data, status, toggle, retry, disabled } = useNotesProgress(props.user);

const isDone = id => !!data.value[id]?.done;
// 질문 주소(/notes/:id)가 먼저이고, 예전 링크(/notes#id)도 그대로 연다
const selectedId = computed(() => (onPage() ? (route.params.id || route.hash.slice(1)) : ''));
const selected = computed(() => entries.find(e => e.id === selectedId.value));
usePageMeta(() => (selected.value ? {
  title: questionTitle(selected.value.title, selected.value.subject),
  description: questionDescription(selected.value.answerMarkdown || selected.value.answer),
  path: notePath(selected.value.id),
} : {}));
const completed = computed(() => entries.filter(e => isDone(e.id)).length);
const visible = computed(() => {
  const word = query.value.trim().toLowerCase();
  return entries.filter(e => (!subject.value || e.section === subject.value) && (!hideDone.value || !isDone(e.id)) && `${e.title} ${e.question}`.toLowerCase().includes(word));
});
// 과목별로 보여 줄 질문. 보여 줄 질문이 없는 과목은 뺀다(목록과 본문이 같이 쓴다)
const sections = computed(() => CS_NOTES
  .map(section => ({ section, list: visible.value.filter(e => e.section === section.id), done: section.items.filter(e => isDone(e.id)).length }))
  .filter(x => x.list.length));
const statusText = computed(() => STATUS_TEXT[status.value]);

const scrollTo = id => document.getElementById(id)?.scrollIntoView({ block: 'start' });
function choose(id) {
  router.replace(notePath(id));
  scrollTo(id);
}
// 주소가 가리키는 문답으로 내려간다(처음 그린 뒤, 그리고 주소가 바뀔 때마다)
const scrollToSelected = () => { if (selectedId.value) scrollTo(selectedId.value); };
onMounted(scrollToSelected);
watch(selectedId, scrollToSelected, { flush: 'post' });

// 체크는 기록(data)을 따른다. 기록이 바뀌지 않았으면 칸을 원래대로 돌려놓는다
function check(event, id) {
  const box = event.target;
  toggle(id);
  nextTick(() => { box.checked = isDone(id); });
}
const flip = id => { opened.value = { ...opened.value, [id]: !opened.value[id] }; };
const topLabel = (section, entry) => entry.topic ? `${section.title} / ${entry.topic}` : entry.sourceUrl ? section.title : entry.title;
</script>

<template>
  <div class="cs-notes">
    <header class="notes-heading">
      <div><h1>전공노트</h1><p>{{ CS_NOTES.length }}과목, {{ entries.length }}개 질문</p></div>
      <div class="notes-progress"><strong>학습 완료 {{ completed }} / {{ entries.length }}</strong><progress :value="completed" :max="entries.length" aria-label="전공노트 학습 완료" /></div>
      <RouterLink to="/account">내 계정 →</RouterLink>
    </header>
    <RouterLink class="notes-collection-link" to="/web-essentials"><span><strong>웹 필수지식</strong><small>정리한 질문과 모범답안 전체 보기</small></span><span aria-hidden="true">채널 열기 →</span></RouterLink>
    <div class="notes-save-status" role="status">{{ statusText }} <button v-if="status === 'error'" type="button" @click="retry">다시 저장</button></div>
    <div class="notes-layout">
      <aside class="notes-index">
        <div class="notes-filters">
          <!-- 한글 조합 중에도 바로 걸러지도록 v-model 대신 :value + @input -->
          <input aria-label="질문 검색" placeholder="질문 검색…" :value="query" @input="query = $event.target.value">
          <select v-model="subject" aria-label="과목 선택"><option value="">전 과목</option><option v-for="s in CS_NOTES" :key="s.id" :value="s.id">{{ s.title }}</option></select>
          <label><input v-model="hideDone" type="checkbox" aria-label="완료한 지식 숨기기"> 완료한 지식 숨기기</label>
        </div>
        <nav aria-label="전공노트 질문 목록" class="notes-questions">
          <section v-for="{ section, list, done } in sections" :key="section.id">
            <h2>{{ section.title }}<small>{{ done }}/{{ section.items.length }}</small></h2>
            <ul>
              <li v-for="entry in list" :key="entry.id" :class="`${isDone(entry.id) ? 'is-done' : ''} ${selected?.id === entry.id ? 'is-selected' : ''}`">
                <input type="checkbox" :aria-label="`${entry.title} 학습 완료`" :checked="isDone(entry.id)" :disabled="disabled" @change="check($event, entry.id)">
                <button type="button" :aria-current="selected?.id === entry.id ? 'true' : undefined" @click="choose(entry.id)">{{ entry.title }}</button>
              </li>
            </ul>
          </section>
          <p v-if="!visible.length" class="notes-empty">조건에 맞는 질문이 없습니다.</p>
        </nav>
      </aside>
      <div class="notes-content">
        <p class="notes-list-intro">질문을 먼저 설명해 보고 ‘답 보기’로 확인한 뒤 학습 완료를 체크하세요. 원문과 보완 답변, 과목별 출처, 이용 조건은 아래에서 확인할 수 있습니다.</p>
        <p v-if="selected && hideDone && isDone(selected.id)" class="notes-empty">이 링크의 질문은 학습 완료되어 숨겨져 있습니다. ‘완료한 지식 숨기기’를 해제하면 다시 볼 수 있습니다.</p>
        <section v-for="{ section, list } in sections" :key="section.id" class="notes-subject" :aria-labelledby="`subject-${section.id}`">
          <h2 :id="`subject-${section.id}`" class="notes-subject-title">{{ section.title }}<small>{{ list.length }}개 질문</small></h2>
          <p v-if="section.description" class="notes-list-intro">{{ section.description }}</p>
          <article v-for="entry in list" :id="entry.id" :key="entry.id" :class="`notes-detail-card ${isDone(entry.id) ? 'is-done' : ''}`">
            <div class="notes-detail-top"><span>{{ topLabel(section, entry) }}</span><label><input type="checkbox" :aria-label="`${entry.title} 본문 학습 완료`" :checked="isDone(entry.id)" :disabled="disabled" @change="check($event, entry.id)"> 학습 완료</label></div>
            <h3 class="notes-question">{{ entry.question }}</h3>
            <button type="button" class="exam-btn sm notes-reveal" :aria-expanded="!!opened[entry.id]" :aria-controls="`answer-${entry.id}`" @click="flip(entry.id)">{{ opened[entry.id] ? '답 숨기기' : '답 보기' }}</button>
            <div :id="`answer-${entry.id}`" :hidden="!opened[entry.id]">
              <NoteAnswer v-if="opened[entry.id]" :entry="entry" />
            </div>
          </article>
        </section>
        <div v-if="!visible.length" class="notes-empty"><h2>표시할 질문이 없습니다.</h2><p>완료한 지식 숨기기를 해제하거나 검색, 과목 조건을 바꿔보세요.</p></div>
        <details class="notes-sources">
          <summary>출처, 이용 조건</summary>
          <p>원문 저작자: ksundong 및 저장소 기여자. 원문은 CC BY-NC-SA로 명시하며 CC BY-NC 2.0 KR 링크도 함께 제공합니다. 이식, 보완한 해당 문답은 저작자표시, 비영리, 동일조건으로 제공합니다. 요청한 항목 제외, 질문별 분리와 서식 적용에 더해 2026.10.15에 기술적 오류 정정, 빈 답변 작성, 예시 보충을 진행했습니다. 보완 답변은 원문 저자의 답변과 구분하며 제목 옆 ‘원문’에서 변경 전 내용을 볼 수 있습니다. 빅데이터는 별도 보충 문답입니다.</p>
          <ul><li v-for="s in NOTE_SOURCES" :key="s.title"><a :href="s.url" target="_blank" rel="noreferrer">{{ s.title }} ↗</a></li></ul>
        </details>
      </div>
    </div>
  </div>
</template>
