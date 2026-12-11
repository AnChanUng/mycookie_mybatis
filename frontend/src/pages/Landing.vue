<script setup>
import { onMounted, onUnmounted, ref, useTemplateRef } from 'vue';
import { RouterLink } from 'vue-router';
import { account } from '../sync';
import CountUp from './CountUp.vue';
import HeroReel from './HeroReel.vue';
import Screen from './Screen.vue';
import './Landing.css';

// 서비스 소개. 첫 화면은 계속 움직이는 영상처럼 기능 화면이 흐르고,
// 아래로 내리면 구역마다 한 문장과 큰 화면이 하나씩 떠오른다.
// 움직임 줄이기 설정이면 처음부터 멈춘 화면을 보여 준다.
// Vue: 같은 파일에 있던 CountUp, HeroReel, Screen은 같은 폴더의 .vue로 나눴다

const reduceMotion = () => typeof window !== 'undefined' && !!window.matchMedia?.('(prefers-reduced-motion: reduce)').matches;

const SCENES = [
  { key: 'exam', eyebrow: '전공필기', title: ['기업별 기출 흐름 그대로', '실전처럼 풀어요'], body: '금융공기업, 공기업, 컴퓨터일반 필기를 기업별 문제집으로 풀고 바로 채점해요.', to: '/exam', cta: '전공필기 풀기', url: 'mycookie / 전공필기' },
  { key: 'web', eyebrow: '웹 개발', title: ['코드를 읽고', '무엇이 문제인지 찾아요'], body: 'HTTP, Spring, JPA 개념을 읽고, 실무형 문제로 실제 코드의 빈틈을 찾아 고쳐요.', to: '/web', cta: '웹 개발 공부하기', url: 'mycookie / 웹 개발', dark: true },
  { key: 'ai', eyebrow: 'AI', title: ['AI도 기초부터', '문제로 다져요'], body: '머신러닝, 딥러닝 기초를 문제로 풀면서 그래프와 개념이 무엇을 말하는지 익혀요.', to: '/ai', cta: 'AI 문제 풀기', url: 'mycookie / AI' },
  { key: 'aptitude', eyebrow: '인적성', title: ['시간 안에 푸는 감각,', '인적성도 미리'], body: '수리, 추리 유형을 제한 시간 안에 풀어 보며 실전 속도를 몸에 익혀요.', to: '/aptitude', cta: '인적성 연습하기', url: 'mycookie / 인적성', dark: true },
  { key: 'interview', eyebrow: '기술면접', title: ['먼저 말해 보고', '답을 펼쳐 보세요'], body: '주제별 면접 질문에 내 목소리로 답해 보고, 정리된 답으로 빈틈을 채워요.', to: '/interview', cta: '면접 연습하기', url: 'mycookie / 기술면접' },
  { key: 'blog', eyebrow: '기술블로그', title: ['매일 아침,', '기업 기술블로그 새 글'], body: '국내 IT 기업 기술블로그의 새 글을 한곳에 모아 두어요. 읽은 글은 표시돼요.', to: '/tech-blogs', cta: '새 글 보기', url: 'mycookie / 기술블로그', dark: true },
  { key: 'chat', eyebrow: '쿠키 도우미', title: ['막히는 문제는', '바로 물어보세요'], body: '풀던 문제에서 쿠키 도우미를 열면, 왜 틀렸는지 그 자리에서 설명해 드려요.', to: '/exam', cta: '문제 풀면서 물어보기', url: 'mycookie / 쿠키 도우미' },
];

const MORE = [
  ['실시간 대결', '같은 10문제로 1:1, 단체전', '/duel'],
  ['오답노트', '틀린 문제만 모아 다시', '/weak'],
  ['통합 검색', '문제, 노트, 블로그를 한 번에', '/search'],
  ['내 학습', '연속 학습, 약한 주제, 티어', '/account#records'],
];

const NUMBERS = [[2305, '문제', '기업별 기출, 예상 문제'], [169, '개', '전공노트 문답'], [57, '개', '웹노트 문답'], [19, '곳', '기업 기술블로그']];

const rootEl = useTemplateRef('root');
const paused = ref(reduceMotion());
const signedIn = !!account()?.token;
const start = signedIn ? '/account#records' : '/';

// 화면에 들어온 요소에 is-visible을 붙이고, 구역마다 스크롤 진행도(--p, 0~1)를 적어 화면이 커지며 다가오게 한다
// Vue: 원본의 useScenes 훅. 화면이 붙은 뒤(onMounted) 걸고 떠날 때(onUnmounted) 푼다
let stopScenes = null;
onMounted(() => {
  const el = rootEl.value;
  if (!el) return;
  const items = el.querySelectorAll('[data-reveal]');
  const scenes = [...el.querySelectorAll('[data-scene]')];
  if (!('IntersectionObserver' in window) || reduceMotion()) {
    items.forEach(item => item.classList.add('is-visible'));
    scenes.forEach(scene => scene.style.setProperty('--p', '1'));
    return;
  }
  const io = new IntersectionObserver(entries => {
    for (const e of entries) {
      e.target.classList.toggle('is-visible', e.isIntersecting);
    }
  }, { threshold: 0.15, rootMargin: '0px 0px -6% 0px' });
  items.forEach(item => io.observe(item));

  let frame = 0;
  const update = () => {
    frame = 0;
    const vh = window.innerHeight;
    for (const scene of scenes) {
      const r = scene.getBoundingClientRect();
      if (r.bottom < 0 || r.top > vh) continue;
      // 구역 윗변이 화면 아래에서 화면 40% 높이까지 올라오는 동안 0에서 1로
      const p = Math.min(1, Math.max(0, (vh - r.top) / (vh * 0.6)));
      scene.style.setProperty('--p', p.toFixed(3));
    }
  };
  const onScroll = () => { if (!frame) frame = requestAnimationFrame(update); };
  update();
  window.addEventListener('scroll', onScroll, { passive: true });
  window.addEventListener('resize', onScroll);
  stopScenes = () => {
    io.disconnect();
    window.removeEventListener('scroll', onScroll);
    window.removeEventListener('resize', onScroll);
    cancelAnimationFrame(frame);
  };
});
onUnmounted(() => stopScenes?.());
</script>

<template>
  <div ref="root" :class="['lp', { 'is-paused': paused }]">
    <section class="lp-hero">
      <HeroReel />
      <div class="lp-hero-shade" aria-hidden="true" />
      <div class="lp-hero-inner">
        <p class="lp-hero-brand lp-rise">나의쿠키</p>
        <h1 class="lp-rise">개발자 취업 준비,<br>여기서 끝까지</h1>
        <p class="lp-hero-sub lp-rise">전공필기부터 기술면접까지, 풀고 기록하고 다시 보는 곳</p>
        <div class="lp-cta lp-rise">
          <RouterLink :to="start" class="lp-btn white">{{ signedIn ? '내 학습 이어가기' : '무료로 시작하기' }}</RouterLink>
          <a href="#lp-scenes" class="lp-btn line">둘러보기</a>
        </div>
      </div>
      <button type="button" class="lp-play" :aria-pressed="paused" :aria-label="paused ? '움직이는 화면 재생' : '움직이는 화면 멈춤'" @click="paused = !paused">
        <svg v-if="paused" viewBox="0 0 24 24" aria-hidden="true"><path d="M8 5v14l11-7z" /></svg>
        <svg v-else viewBox="0 0 24 24" aria-hidden="true"><path d="M7 5h4v14H7zM13 5h4v14h-4z" /></svg>
      </button>
    </section>

    <section class="lp-statement">
      <h2 data-reveal>무엇부터 할지 고민하는 시간보다<br><em>한 문제 더 푸는 시간</em>이 많아지도록</h2>
      <p data-reveal>전공, 웹 개발, AI, 인적성, 면접까지 취업 준비에 필요한 것을 한곳에 모았어요.</p>
    </section>

    <div id="lp-scenes">
      <section v-for="s in SCENES" :key="s.key" :class="['lp-scene', { dark: s.dark }]" data-scene>
        <div class="lp-scene-text" data-reveal>
          <p class="lp-eyebrow">{{ s.eyebrow }}</p>
          <h2>{{ s.title[0] }}<br>{{ s.title[1] }}</h2>
          <p>{{ s.body }}</p>
          <RouterLink :to="s.to" class="lp-link">{{ s.cta }} <span aria-hidden="true">→</span></RouterLink>
        </div>
        <div class="lp-device" data-reveal aria-hidden="true">
          <div class="lp-device-bar"><i /><i /><i /><span>{{ s.url }}</span></div>
          <div class="lp-device-body"><Screen :kind="s.key" /></div>
        </div>
      </section>
    </div>

    <section class="lp-more">
      <h2 data-reveal>그리고, 매일 쓰게 되는 것들</h2>
      <div class="lp-more-grid">
        <RouterLink v-for="[t, d, to] in MORE" :key="t" :to="to" class="lp-tile" data-reveal>
          <b>{{ t }}</b><span>{{ d }}</span><i aria-hidden="true">→</i>
        </RouterLink>
      </div>
    </section>

    <section class="lp-numbers">
      <h2 data-reveal>지금 바로 풀 수 있어요</h2>
      <div class="lp-number-grid">
        <div v-for="[n, unit, label] in NUMBERS" :key="label" class="lp-number" data-reveal>
          <b><CountUp :to="n" /><small>{{ unit }}</small></b>
          <p>{{ label }}</p>
        </div>
      </div>
    </section>

    <section class="lp-final">
      <div data-reveal>
        <h2>오늘의 한 문제부터<br>시작해 볼까요?</h2>
        <RouterLink :to="start" class="lp-btn white">{{ signedIn ? '내 학습 이어가기' : '무료로 시작하기' }}</RouterLink>
        <p class="lp-all"><RouterLink to="/all">모든 학습 메뉴 보기 →</RouterLink></p>
      </div>
    </section>
  </div>
</template>
