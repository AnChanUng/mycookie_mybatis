<script setup>
import { computed } from 'vue';
import { RouterLink } from 'vue-router';
import LineIcon from '../components/LineIcon.vue';

// 히어로 왼쪽 "바로 시작": 인사는 한 줄로 줄이고, 지금 누를 일 하나를 크게 보여 준다.
// 풀던 문제가 있으면 이어 풀기, 없으면 틀린 문제 다시 풀기, 둘 다 없으면 분야 고르기로 내려간다
// Vue: 원본 Main.jsx 안에 있던 컴포넌트를 따로 뺐다
const props = defineProps({
  user: { type: Object, default: null },
  dateLabel: { type: String, default: '' },
  learning: { type: Object, default: null },
  resume: { type: Object, default: null },
});

const QUICK = [
  { to: '/web', name: '웹 개발', tone: 'var(--tone-web)', icon: 'code' },
  { to: '/exam', name: '전공필기', tone: 'var(--tone-exam)', icon: 'book' },
  { to: '/ai', name: 'AI', tone: 'var(--tone-ai)', icon: 'brain' },
  { to: '/aptitude', name: '인적성', tone: 'var(--tone-aptitude)', icon: 'puzzle' },
  { to: '/interview', name: '면접', tone: 'var(--tone-interview)', icon: 'video' },
  { to: '/certifications', name: '자격증', tone: 'var(--tone-cert)', icon: 'medal' },
];

// "공부 시작하기": 아래 "분야별로 골라 풀기"로 부드럽게 내려간다(머리말 높이는 scroll-margin으로 비운다)
const scrollToFields = event => {
  const section = document.getElementById('mn-fields')?.closest('section');
  if (!section) return;
  event.preventDefault();
  section.scrollIntoView({ behavior: 'smooth', block: 'start' });
};

const wrong = computed(() => props.learning?.wrongOpen || 0);
const greet = computed(() => (props.user?.nickname ? `${props.dateLabel}, ${props.user.nickname}님` : '개발자 취업 준비, 나의쿠키'));
const title = computed(() => (props.resume ? '하던 공부부터 이어서 해요' : wrong.value > 0 ? '틀린 문제부터 다시 풀어요' : '오늘 한 문제, 바로 풀어 봐요'));
const allAnswered = computed(() => !!props.resume?.total && props.resume.done >= props.resume.total);
const resumeNote = computed(() => {
  const r = props.resume;
  if (!r.total) return '이어서 풀기';
  return r.done >= r.total ? '채점하러 가기' : `${r.done} / ${r.total} 답변`;
});
const barWidth = computed(() => `${Math.round((Math.min(props.resume.done, props.resume.total) / props.resume.total) * 100)}%`);
</script>

<template>
  <div class="mn-intro mn-qs">
    <p class="mn-eyebrow">{{ greet }}</p>
    <h1 id="mn-hero-title" class="mn-h1 mn-qs-title">{{ title }}</h1>
    <p v-if="!user" class="mn-sub">전공필기, 웹 개발, AI, 인적성, 면접까지 한곳에서 풀고 순위로 쌓아요.</p>

    <RouterLink v-if="resume" :to="resume.to" class="mn-qs-main">
      <span class="mn-qs-text">
        <!-- 다 답했지만 채점을 누르지 않은 상태는 "채점만 남았어요"로 따로 알린다 -->
        <span class="mn-qs-kind">{{ allAnswered ? '채점만 남았어요' : resume.kind }}</span>
        <b>{{ resume.name }}</b>
      </span>
      <small>{{ resumeNote }}</small>
      <span class="mn-qs-go" aria-hidden="true"><LineIcon name="chevron" :size="16" /></span>
      <span v-if="resume.total > 0" class="mn-qs-bar" aria-hidden="true"><i :style="{ width: barWidth }" /></span>
    </RouterLink>
    <div v-else class="mn-cta">
      <RouterLink v-if="wrong > 0" to="/weak" class="ds-btn ds-btn--primary mn-start">틀린 문제 {{ wrong }}개 다시 풀기</RouterLink>
      <a v-else href="#mn-fields" class="ds-btn ds-btn--primary mn-start" @click="scrollToFields">공부 시작하기</a>
    </div>
    <RouterLink v-if="resume && wrong > 0" to="/weak" class="mn-qs-sub">틀린 문제 {{ wrong }}개 다시 풀기</RouterLink>

    <div class="mn-qs-fields">
      <span class="mn-qs-label">바로 풀기</span>
      <div class="mn-qs-chips">
        <RouterLink v-for="f in QUICK" :key="f.to" :to="f.to" class="mn-qs-chip" :style="{ '--tone': f.tone }"><LineIcon :name="f.icon" :size="16" />{{ f.name }}</RouterLink>
      </div>
    </div>
  </div>
</template>
