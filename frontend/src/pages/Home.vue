<script setup>
import { RouterLink } from 'vue-router';
import StudyGoal from '../components/StudyGoal.vue';
import SolveRank from '../components/SolveRank.vue';
import ContinueCard from '../components/ContinueCard.vue';
import TodayCs from '../components/TodayCs.vue';

const MENUS = [
  { to: '/exam', tone: 'exam', tag: '전공필기', title: '기업별 기출문제', desc: '금융공기업, 공기업, 컴퓨터일반 기출 모의고사' },
  { to: '/aptitude', tone: 'aptitude', tag: '직업기초, 적성검사', title: 'NCS/인적성', desc: 'NCS, SKCT, 삼성 GSAT' },
  { to: '/web', tone: 'web', tag: '웹 개발', title: '웹', desc: 'Spring, JPA 문제풀이와 웹 필수지식', isNew: true },
  { to: '/tech-blogs', tone: 'news', tag: '개발 사례', title: '기업 기술블로그', desc: '19개 기업 기술블로그의 새 글을 매일 모아 읽기' },
];
</script>

<template>
  <div class="fade-in home">
    <!-- 왼쪽은 소개와 시험 일정, 오른쪽은 문제 많이 푼 사람 순위 -->
    <div class="home-top">
      <div class="hero">
        <p class="home-eyebrow">나의쿠키</p>
        <h1>모든 학습 메뉴</h1>
        <p>기출 기반 모의고사로 풀고, 틀린 문제는 다시 풉니다.</p>
        <div class="home-cta">
          <RouterLink to="/notes" class="home-cta-btn primary">전공노트 →</RouterLink>
          <RouterLink to="/duel" class="home-cta-btn">대결</RouterLink>
          <RouterLink to="/promotion-exam" class="home-cta-btn">시험</RouterLink>
          <RouterLink to="/account/retry" class="home-cta-btn">오답노트</RouterLink>
        </div>
        <StudyGoal />
      </div>
      <!-- 가운데 칸: 오늘의 CS 말풍선이 위에, 그 아래에 이어서 하기 카드 -->
      <div class="home-mid">
        <TodayCs />
        <ContinueCard />
      </div>
      <SolveRank />
    </div>

    <div class="home-menu">
      <RouterLink v-for="(m, i) in MENUS" :key="m.to" :to="m.to" :class="`home-menu-item ${m.tone}`">
        <span class="home-menu-head">
          <span class="home-menu-no">{{ i + 1 }}</span>
          <span class="home-menu-tag">{{ m.tag }}</span>
        </span>
        <span class="home-menu-title">
          {{ m.title }}<span v-if="m.isNew" class="home-menu-new">NEW</span>
        </span>
        <span class="home-menu-desc">{{ m.desc }}</span>
        <span class="home-menu-go">바로가기 →</span>
      </RouterLink>
    </div>
  </div>
</template>
