<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue';
import { RouterLink } from 'vue-router';
import { account } from '../sync';
import { useAccountToken } from '../hooks/useAccountToken';
import { useMembership } from '../membership';
import LineIcon from '../components/LineIcon.vue';
import HeroShowcase from '../components/HeroShowcase.vue';
import { buildNotes } from '../heroNotes';
import { continueTarget } from '../continueTarget';
import HomeFieldArt from '../components/HomeFieldArt.vue';
import HomeReads from '../components/HomeReads.vue';
import HomeTicker from '../components/HomeTicker.vue';
import HomeReels from '../components/HomeReels.vue';
import QuickStart from './QuickStart.vue';
import QuoteLine from './QuoteLine.vue';
import Section from './Section.vue';
import './Main.css';

// 나의쿠키 메인(2.0). 위에서부터 오늘의 한 줄 → 사이트 소개와 실시간 순위 → 흐르는 소식 →
// 분야별로 골라 풀기 → 이번 주 읽을거리 순서로 읽힌다. 학습 메일 구독은 상단 오른쪽 [구독] 버튼이 맡고,
// 예전의 "더 많은 연습" 바로가기는 전공필기 화면(/exam)으로 옮겼다.
// 학습 기록 요약은 무거운 문제은행 데이터를 쓰므로 화면이 뜬 뒤에 불러온다(첫 화면을 가볍게)
// Vue: 같은 파일에 있던 QuickStart, QuoteLine, Section은 같은 폴더의 .vue로 나눴다

// 분야 카드. tone은 카드 바탕과 그림의 대표 색, art는 HomeFieldArt의 장면 이름
const FIELDS = [
  { to: '/web', art: 'web', tone: 'var(--tone-web)', name: '웹 개발', sub: '웹노트로 개념을 읽고, 개념 문제와 실무형 문제로 확인해요', tags: ['HTTP', 'Spring', 'JPA', '실무형 50문제'], wide: true },
  { to: '/exam', art: 'exam', tone: 'var(--tone-exam)', name: '전공필기', sub: '운영체제, 네트워크, DB 기업별 기출' },
  { to: '/interview', art: 'interview', tone: 'var(--tone-interview)', name: '면접 연습', sub: '카메라를 켜고 실전처럼 답해요' },
  { to: '/ai', art: 'ai', tone: 'var(--tone-ai)', name: 'AI', sub: '딥러닝, 머신러닝, 빅데이터' },
  { to: '/aptitude', art: 'aptitude', tone: 'var(--tone-aptitude)', name: 'NCS와 인적성', sub: '언어, 수리, 추리' },
  { to: '/certifications', art: 'cert', tone: 'var(--tone-cert)', name: '자격증', sub: '추천 자격증과 시험 달력' },
  { to: '/tech-blogs', art: 'news', tone: 'var(--tone-news)', name: '기업 소식', sub: '기술블로그와 뉴스룸 새 글' },
];
const WEEKDAYS = ['일', '월', '화', '수', '목', '금', '토'];

// 로그인, 로그아웃을 따라 다시 그린다(토큰이 바뀌면 계정을 다시 읽는다)
const token = useAccountToken();
const user = computed(() => { void token.value; return account(); });
const { membership } = useMembership();
const learning = ref(null);
const resume = continueTarget();
const now = new Date();
const dateLabel = `${now.getMonth() + 1}월 ${now.getDate()}일 ${WEEKDAYS[now.getDay()]}요일`;
const notes = computed(() => buildNotes({ learning: learning.value, membership: membership.value }));

let alive = true;
onMounted(() => {
  import('../learningStats')
    .then(m => { if (alive) learning.value = m.collectLearning(account()); })
    .catch(() => {});
});
onUnmounted(() => { alive = false; });
</script>

<template>
  <div class="mn">
    <QuoteLine />

    <!-- 히어로: 왼쪽 소개(로그인하면 인사), 오른쪽 실시간 순위 -->
    <section class="mn-hero ds-rise" aria-labelledby="mn-hero-title">
      <QuickStart :user="user" :date-label="dateLabel" :learning="learning" :resume="resume" />
      <!-- 실시간 순위와 휴대폰 알림 화면을 10초마다 번갈아 보여 준다 -->
      <HeroShowcase :notes="notes" />
    </section>

    <!-- 흐르는 소식: 새 기술블로그 글과 최근 패치노트 -->
    <HomeTicker />

    <Section id="mn-fields" title="분야별로 골라 풀기">
      <div class="mn-fields">
        <RouterLink v-for="f in FIELDS" :key="f.to" :to="f.to" :class="['mn-field', { wide: f.wide }]" :style="{ '--tone': f.tone }">
          <span class="mn-field-art"><HomeFieldArt :name="f.art" /></span>
          <span class="mn-field-text">
            <b>{{ f.name }}</b>
            <small>{{ f.sub }}</small>
            <span v-if="f.tags" class="mn-tags"><i v-for="t in f.tags" :key="t">{{ t }}</i></span>
          </span>
          <span class="mn-field-go" aria-hidden="true"><LineIcon name="chevron" :size="16" /></span>
        </RouterLink>
      </div>
    </Section>

    <HomeReads />

    <!-- 인스타그램 6시 면접 퀴즈 릴스가 오른쪽으로 흐르는 띠 -->
    <HomeReels />
  </div>
</template>
