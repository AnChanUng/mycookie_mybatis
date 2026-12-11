<script setup>
import { REELS_PROFILE, reelLabel } from '../data/interviewReels';

// 아직 주소가 없는 편: 썸네일과 제목만 보이고 누르면 프로필 릴스 목록이 새 탭으로 열린다
// Vue: 원본 HomeReels.jsx 안에 있던 컴포넌트를 따로 뺐다(class는 HomeReels.css)
defineProps({ reel: { type: Object, required: true } });
</script>

<template>
  <a class="rl-card" :href="reel.url || REELS_PROFILE" target="_blank" rel="noopener noreferrer">
    <img class="rl-cover" :src="reel.cover" alt="" width="216" height="384" loading="lazy" decoding="async">
    <span class="rl-label">{{ reelLabel(reel) }}</span>
    <b class="rl-title">{{ reel.title }}</b>
  </a>
</template>
