<script setup>
import { computed, onMounted, watch } from 'vue';
import { RouterLink, useRoute, useRouter } from 'vue-router';
import { WEB_ESSENTIALS, WEB_NOTE_SOURCES } from '../data/webEssentials';
import { LEVELS, levelOf } from '../data/webEssentialLevels';
import useNotesProgress from '../hooks/useNotesProgress';
import NoteAnswer from '../components/NoteAnswer.vue';
import { usePageMeta } from '../seo';
import { questionDescription, questionTitle, webEssentialPath } from '../questionSeo';
import './CsNotesPage.css';
import './WebEssentialsPage.css';

const props = defineProps({ user: { type: Object, default: null } });

const topics = ['웹 통신', '데이터와 저장소', '동시성과 실행 모델', '보안', '테스트', '설계', '개발과 운영', '학습 방향', 'Spring'];
const entries = WEB_ESSENTIALS.items;
const sections = topics.map((title, index) => ({ id: `web-topic-${index + 1}`, title, items: entries.filter(entry => entry.topic === title) }));
const numbers = new Map(sections.flatMap(section => section.items).map((entry, index) => [entry.id, index + 1]));

const route = useRoute();
const router = useRouter();
// user는 만들 때 한 번만 읽는다(계정이 바뀌면 부모가 :key로 이 화면을 다시 만든다)
const { data, status, toggle, retry, disabled } = useNotesProgress(props.user);
const isDone = id => !!data.value[id]?.done;
const completed = computed(() => entries.filter(entry => isDone(entry.id)).length);
// 레벨 고르기(?level=1). 비어 있으면 전체
const level = computed(() => {
  const raw = Array.isArray(route.query.level) ? route.query.level[0] : route.query.level;
  return LEVELS.some(l => String(l.level) === raw) ? Number(raw) : 0;
});
const shown = computed(() => sections
  .map(section => ({ ...section, items: level.value ? section.items.filter(e => levelOf(e.id) === level.value) : section.items }))
  .filter(section => section.items.length));
const pick = next => router.replace({ query: next ? { level: String(next) } : {} });
// 레벨 탭에 보여 줄 문답 수와 완료 수
const levelTabs = computed(() => LEVELS.map(l => {
  const items = entries.filter(e => levelOf(e.id) === l.level);
  return { ...l, total: items.length, done: items.filter(e => isDone(e.id)).length };
}));
const levelName = id => LEVELS[levelOf(id) - 1].name;

// 질문 주소(/web-essentials/:id)가 먼저이고, 예전 링크(#id)와 주제 목차(#web-topic-n)도 그대로 연다
const target = computed(() => route.params.id || route.hash.slice(1));
const selected = computed(() => entries.find(entry => entry.id === target.value));
usePageMeta(() => (selected.value ? {
  title: questionTitle(selected.value.title, '웹 필수지식'),
  description: questionDescription(selected.value.answerMarkdown || selected.value.answer),
  path: webEssentialPath(selected.value.id),
} : {}));

// 주소가 가리키는 칸으로 옮긴다. 처음에는 화면이 그려진 뒤(onMounted), 그 뒤로는 주소가 바뀔 때마다
const scrollToTarget = () => {
  if (target.value) document.getElementById(target.value)?.scrollIntoView({ block: 'start' });
};
onMounted(scrollToTarget);
watch(target, scrollToTarget, { flush: 'post' });

const STATUS_TEXT = {
  guest: '학습 완료 기록은 로그인 후 계정에 저장됩니다.', loading: '계정 기록을 불러오는 중…',
  saving: '계정에 저장하는 중…', saved: '계정에 저장됨',
  error: '서버 연결에 실패했습니다. 변경된 체크는 이 기기에 보관되며 재시도하면 저장됩니다.',
  expired: '로그인이 만료되었습니다. 내 계정에서 다시 로그인해 주세요.',
};
const statusText = computed(() => STATUS_TEXT[status.value]);
</script>

<template>
  <div class="cs-notes web-channel">
    <header class="notes-heading">
      <div><h1>웹 필수지식</h1><p>정리한 질문과 모범답안 {{ entries.length }}개를 한곳에 모았습니다.</p></div>
      <div class="notes-progress"><strong>학습 완료 {{ completed }} / {{ entries.length }}</strong><progress :value="completed" :max="entries.length" aria-label="웹 필수지식 학습 완료" /></div>
    </header>
    <div class="web-levels" role="tablist" aria-label="레벨">
      <button type="button" role="tab" :aria-selected="!level" :class="!level ? 'on' : ''" @click="pick(0)"><b>전체</b><small>{{ entries.length }}문답</small></button>
      <button v-for="l in levelTabs" :key="l.level" type="button" role="tab" :aria-selected="level === l.level" :class="level === l.level ? 'on' : ''" @click="pick(l.level)">
        <b>Lv.{{ l.level }} {{ l.name }}</b><small>{{ l.desc }}</small><small class="web-level-count">{{ l.done }} / {{ l.total }} 완료</small>
      </button>
    </div>
    <div class="notes-save-status" role="status">{{ statusText }} <button v-if="status === 'error'" type="button" @click="retry">다시 저장</button></div>
    <div class="web-channel-layout">
      <nav class="web-channel-toc" aria-label="웹 필수지식 목차">
        <h2>목차</h2>
        <div v-for="section in shown" :key="section.id" class="web-toc-group">
          <RouterLink class="web-toc-topic" :to="`/web-essentials#${section.id}`" :aria-current="route.hash === `#${section.id}` ? 'location' : undefined">{{ section.title }}<small>{{ section.items.length }}</small></RouterLink>
          <ul>
            <li v-for="entry in section.items" :key="entry.id">
              <RouterLink :to="webEssentialPath(entry.id)" :class="isDone(entry.id) ? 'is-done' : ''" :aria-current="target === entry.id ? 'location' : undefined">
                <span>{{ isDone(entry.id) ? '✓' : numbers.get(entry.id) }}</span>{{ entry.title }}
              </RouterLink>
            </li>
          </ul>
        </div>
      </nav>
      <div class="web-channel-content">
        <section v-for="section in shown" :id="section.id" :key="section.id" class="web-channel-topic" :aria-labelledby="`${section.id}-title`">
          <h2 :id="`${section.id}-title`">{{ section.title }}<small>{{ section.items.length }}문답</small></h2>
          <article v-for="entry in section.items" :id="entry.id" :key="entry.id" class="notes-detail-card">
            <div class="notes-detail-top"><span>Q{{ numbers.get(entry.id) }} <em :class="`web-level-badge lv${levelOf(entry.id)}`">Lv.{{ levelOf(entry.id) }} {{ levelName(entry.id) }}</em></span><label><input type="checkbox" :aria-label="`${entry.title} 학습 완료`" :checked="isDone(entry.id)" :disabled="disabled" @change="toggle(entry.id)"> 학습 완료</label></div>
            <h3 class="notes-question">{{ entry.question }}</h3>
            <details class="web-answer-toggle">
              <summary>모범답안 보기</summary>
              <NoteAnswer :entry="entry" />
            </details>
          </article>
        </section>
      </div>
    </div>
    <details class="notes-sources"><summary>참고 글과 작성 기준</summary><p>{{ WEB_ESSENTIALS.description }}</p><a :href="WEB_NOTE_SOURCES[0].url" target="_blank" rel="noreferrer">{{ WEB_NOTE_SOURCES[0].title }} ↗</a><p>2026.10.28 최초 작성, 2026.10.29 쿠키·세션·JWT 문답 추가. 개념별 참고 문서는 각 모범답안 아래에 연결했습니다.</p></details>
  </div>
</template>
