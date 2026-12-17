<script setup>
import { computed, onMounted, onUnmounted, provide, ref, useTemplateRef, watch } from 'vue';
import { RouterLink, RouterView, useRoute } from 'vue-router';
import SiteFooter from './SiteFooter.vue';
import api, { warmUpBackend } from '../api';
import { track } from '../track';
import { installUsageClicks } from '../usageInsights';
import CookieAssistant from './CookieAssistant.vue';
import StudyCount from './StudyCount.vue';
import HeaderSearch from './HeaderSearch.vue';
import RankWelcome from './RankWelcome.vue';
import AutoAttend from './AutoAttend.vue';
import MemberMenu from './MemberMenu.vue';
import HeaderSubscribe from './HeaderSubscribe.vue';
import PromotionAnnouncements from './PromotionAnnouncements.vue';
import LineIcon from './LineIcon.vue';
import { useAccountToken } from '../hooks/useAccountToken';
import { useProgressPull } from '../hooks/useExamProgress';
import './SiteHeader.css';
import './CareerMenu.css';

// 큰 푸터(소개, 약관 링크)는 이 화면들에서만 보인다. 문제를 풀거나 노트를 읽는 공부 화면에서는 어디서든 숨기고,
// 새 공부 화면이 생겨도 따로 고치지 않아도 되게 "보일 화면"만 적는다
const FOOTER_PATHS = [/^\/$/, /^\/(intro|changelog|terms|privacy|feedback)(\/|$)/];

// 주 메뉴. 하위 화면에 있어도 해당 메뉴가 켜져 보이게 경로 묶음으로 판단한다
const startsWithAny = (p, list) => list.some(x => p === x || p.startsWith(x + '/'));
// 가운데 메뉴는 공부 분야만 둔다(내 학습은 오른쪽 위 내 계정 메뉴에서 들어간다). 인적성, 자격증, 코테, 면접, 기업 소식, AI 학습 코치는 "취업 준비"를 누르면 펼쳐지고,
// 서비스 소개, 패치노트, 건의는 푸터에 있다
const NAV = [
  { to: '/', label: '홈', match: p => p === '/' },
  { to: '/exam', label: '전공필기', match: p => startsWithAny(p, ['/exam', '/duel', '/topics', '/calc', '/major', '/major-exam', '/ssafy', '/promotion-exam', '/cs']) },
  { to: '/web', label: '웹 개발', match: p => startsWithAny(p, ['/web']) },
  { to: '/ai', label: 'AI', match: p => startsWithAny(p, ['/ai']) },
  { to: '/interview', label: '면접', menu: 'interview', match: p => startsWithAny(p, ['/interview', '/web-essentials', '/notes']) },
  { to: '/tech-blogs', label: '기술블로그', match: p => startsWithAny(p, ['/tech-blogs', '/news']) },
  { to: '/aptitude', label: '취업 준비', menu: 'career', match: p => startsWithAny(p, ['/aptitude', '/ncs', '/certifications', '/algo', '/bug-hunt']) },
];

// "취업 준비"를 누르면 펼쳐지는 마이쿠키 안 화면. 성격별로 세 묶음으로 나누고, 칸마다 분야 색과 선 아이콘을 둔다
const CAREER_GROUPS = [
  { title: '필기와 적성', items: [
    { to: '/aptitude', name: 'NCS와 인적성', desc: '언어, 수리, 추리', icon: 'puzzle', tone: 'var(--tone-aptitude, #c9961a)' },
    { to: '/certifications', name: '추천 자격증', desc: '시험 달력과 준비 순서', icon: 'medal', tone: 'var(--tone-cert, #2f9a63)' },
  ] },
  { title: '실무 감각', items: [
    { to: '/bug-hunt', name: '버그 찾기', desc: '코드 읽고 원인 찾기', icon: 'bug', tone: 'var(--tone-web, #4f7cf0)' },
  ] },
];

// "면접"을 누르면 펼쳐지는 면접 공부 화면
const INTERVIEW_GROUPS = [
  { title: '면접 준비', items: [
    { to: '/web-essentials', name: '웹노트', desc: 'HTTP, 쿠키, 세션, Spring 단골 질문', icon: 'globe', tone: 'var(--tone-web, #4f7cf0)' },
    { to: '/notes', name: 'CS노트', desc: '운영체제, 네트워크, DB, 자료구조', icon: 'book', tone: 'var(--tone-exam, #7a6cf0)' },
    { to: '/interview', name: '면접 공통질문 연습', desc: '자기소개부터 마지막 한마디까지', icon: 'video', tone: 'var(--tone-interview, #e0662f)' },
  ] },
];

// 대기업 인적성 모의고사(링커리어 CBT, 새 탭)
const APTITUDE_SITES = [
  { name: 'SKCT', desc: 'SK 종합역량검사, 링커리어 CBT', href: 'https://cbt.linkareer.com/exam/detail/1231' },
  { name: '삼성 GSAT', desc: '삼성 직무적성검사, 링커리어 CBT', href: 'https://cbt.linkareer.com/exam/detail/1230' },
  { name: 'LG 인적성', desc: 'LG Way Fit Test, 링커리어 CBT', href: 'https://cbt.linkareer.com/exam/detail/1232' },
  { name: 'NCS 직업기초', desc: '마이쿠키에서 바로 풀기', to: '/ncs' },
];

// 코딩테스트 사이트 바로가기(새 탭)
const CODING_SITES = [
  { name: '백준', desc: '단계별, 알고리즘 분류별 문제', href: 'https://www.acmicpc.net/' },
  { name: '프로그래머스', desc: '기업 코딩테스트 기출, 연습 문제', href: 'https://school.programmers.co.kr/learn/challenges' },
  { name: '코드트리', desc: '커리큘럼 따라 차근차근', href: 'https://www.codetree.ai/' },
  { name: '리트코드', desc: '해외 기업 인터뷰 문제', href: 'https://leetcode.com/problemset/' },
];

// 펼친 메뉴 오른쪽의 "추천 연습 사이트" 두 묶음
const OUT_PARTS = [
  { title: '인적성 모의고사', sites: APTITUDE_SITES.filter(site => site.href) },
  { title: '코딩테스트', sites: CODING_SITES },
];

// 로그인하지 않았을 때만 머리말에 로그인 버튼을 보여 준다
const token = useAccountToken();
// 로그인해 있으면 다른 기기에서 푼 기록을 한 번에 받아 둔다(어느 화면으로 들어와도 학습 통계가 맞게)
useProgressPull();
const signedIn = computed(() => Boolean(token.value));
const assistant = useTemplateRef('assistant');
const chatbot = ref(null);
const request = new AbortController();
let stopUsageClicks;
onMounted(() => {
  stopUsageClicks = installUsageClicks(document, window.location, track);
  api.get('/chatbot/status', { signal: request.signal })
    .then(({ data }) => { chatbot.value = data; }).catch(() => {});
  // 첫 화면이 뜨는 동안 잠들어 있던 서버를 깨워 두면 이후 요청이 바로 온다
  warmUpBackend();
});
onUnmounted(() => { stopUsageClicks?.(); request.abort(); });

// 쿠키 도우미를 안쪽 화면(AskCookieAboutQuestion)에 내려 준다. 화면은 inject('cookieAssistant') 로 받는다
const cookieAssistant = computed(() => (chatbot.value?.enabled ? {
  banks: chatbot.value.studyBanks,
  openQuestion: (question, opener) => assistant.value?.openQuestion(question, opener),
} : null));
provide('cookieAssistant', cookieAssistant);

const route = useRoute();
const loginOnly = computed(() => !signedIn.value && route.path === '/account');
const showFooter = computed(() => FOOTER_PATHS.some(re => re.test(route.path)));
// 펼친 메뉴: null | 'career'(취업 준비) | 'interview'(면접). 한 번에 하나만 연다
const openMenu = ref(null);
const menuRef = useTemplateRef('menuRef');
// 다른 곳을 누르거나 Esc를 누르면 펼친 메뉴를 닫는다
watch(openMenu, (now, _old, onCleanup) => {
  if (!now) return;
  const onDown = (e) => { if (!menuRef.value?.contains(e.target) && !e.target.closest?.('.ct-toggle')) openMenu.value = null; };
  const onKey = (e) => { if (e.key === 'Escape') openMenu.value = null; };
  document.addEventListener('pointerdown', onDown);
  document.addEventListener('keydown', onKey);
  onCleanup(() => { document.removeEventListener('pointerdown', onDown); document.removeEventListener('keydown', onKey); });
});

// 경로 기본 SEO(applySeo)는 라우터의 afterEach 가 쓴다. 여기서는 방문 기록만 남긴다
watch(() => route.path, path => { track('view', path); }, { immediate: true });
</script>

<template>
  <header class="header header--v2">
    <div class="container header-inner">
      <RouterLink to="/" class="logo">
        <img class="logo-cookie" src="/brand-cookie.svg" alt="" width="30" height="30" />
        <span class="logo-title">마이쿠키</span>
      </RouterLink>
      <nav class="nav-links hd2-nav" aria-label="주 메뉴">
        <template v-for="n in NAV" :key="n.label">
          <button v-if="n.menu" type="button" :class="['ct-toggle', { active: openMenu === n.menu || n.match(route.path) }]"
            :aria-expanded="openMenu === n.menu" aria-controls="ct-panel" @click="openMenu = openMenu === n.menu ? null : n.menu">
            {{ n.label }} <span aria-hidden="true" class="ct-caret">▾</span>
          </button>
          <RouterLink v-else :to="n.to" :class="{ active: n.match(route.path) }" :aria-current="n.match(route.path) ? 'page' : undefined">
            {{ n.label }}
          </RouterLink>
        </template>
      </nav>
      <div class="header-right">
        <RouterLink v-if="!signedIn" to="/account#settings" class="header-login">로그인</RouterLink>
        <HeaderSearch />
        <StudyCount />
        <MemberMenu />
        <AutoAttend />
        <HeaderSubscribe />
      </div>
    </div>
    <div v-if="openMenu === 'career' || openMenu === 'interview'" id="ct-panel" ref="menuRef" class="ct-panel hd2-panel">
      <div class="container cm">
        <nav class="cm-groups" :aria-label="openMenu === 'interview' ? '면접 준비하기' : '마이쿠키에서 준비하기'">
          <div v-for="group in (openMenu === 'interview' ? INTERVIEW_GROUPS : CAREER_GROUPS)" :key="group.title" class="cm-group">
            <p class="cm-title">{{ group.title }}</p>
            <RouterLink v-for="item in group.items" :key="item.to" :to="item.to" class="cm-item" :style="{ '--tone': item.tone }" @click="openMenu = null">
              <span class="cm-icon"><LineIcon :name="item.icon" :size="18" /></span>
              <span class="cm-text"><b>{{ item.name }}</b><small>{{ item.desc }}</small></span>
            </RouterLink>
          </div>
        </nav>
        <aside v-if="openMenu === 'career'" class="cm-out" aria-label="추천 연습 사이트">
          <p class="cm-title">추천 연습 사이트 <small>새 탭에서 열려요</small></p>
          <div v-for="part in OUT_PARTS" :key="part.title" class="cm-out-part">
            <span class="cm-out-label">{{ part.title }}</span>
            <ul>
              <li v-for="site in part.sites" :key="site.name">
                <a :href="site.href" target="_blank" rel="noopener noreferrer" :title="site.desc" @click="openMenu = null">
                  {{ site.name }}<span aria-hidden="true">↗</span><span class="sr-only">(새 탭에서 열림)</span>
                </a>
              </li>
            </ul>
          </div>
        </aside>
      </div>
    </div>
  </header>

  <main class="container">
    <RouterView />
  </main>
  <SiteFooter v-if="!loginOnly && showFooter" />

  <PromotionAnnouncements v-if="!loginOnly" />
  <RankWelcome v-if="!loginOnly" />
  <CookieAssistant v-if="chatbot?.enabled" :key="token" ref="assistant" :token="token" />
</template>
