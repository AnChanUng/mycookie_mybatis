<script setup>
import { RouterLink } from 'vue-router';
import HomeFieldArt from './HomeFieldArt.vue';
import '../styles/hub.css';

// 메뉴 첫 화면(AI · 웹 개발 · 전공필기 · 자격증 등)이 함께 쓰는 틀.
// 메인과 같은 둥근 카드와 연한 분야색(styles/v2.css)을 사용한다.

// 화면 제목: (안쪽 화면이면) 뒤로 가기, 작은 라벨, 큰 제목, 설명, 요약 숫자.
// 최상위 메뉴 화면은 머리말 메뉴가 있으니 "홈으로"를 두지 않는다. art를 주면 첫 화면 분야 카드와 같은 그림을 오른쪽에 둔다
// Vue: 원본 Hub.jsx의 HubHeader. 쓰는 곳이 없던 HubFeature, HubSection, HubCard는 옮기지 않았다
defineProps({
  back: { type: Object, default: null },
  eyebrow: { type: String, default: '' },
  title: { type: String, default: '' },
  desc: { type: String, default: '' },
  stats: { type: Array, default: () => [] },
  art: { type: String, default: '' },
  tone: { type: String, default: '' },
});
</script>

<template>
  <div :class="['page-header hub-head', { 'hub-head--art': art }]" :style="tone ? { '--tone': tone } : undefined">
    <div class="hub-head-text">
      <RouterLink v-if="back" :to="back.to" class="back-link">← {{ back.label }}</RouterLink>
      <p v-if="eyebrow" class="ds-eyebrow hub-eyebrow">{{ eyebrow }}</p>
      <h1>{{ title }}</h1>
      <p v-if="desc" class="hub-desc">{{ desc }}</p>
      <ul v-if="stats.length > 0" class="hub-stats" aria-label="요약">
        <li v-for="s in stats" :key="s.label"><b>{{ s.value }}</b><span>{{ s.label }}</span></li>
      </ul>
    </div>
    <div v-if="art" class="hub-head-art"><HomeFieldArt :name="art" /></div>
  </div>
</template>
