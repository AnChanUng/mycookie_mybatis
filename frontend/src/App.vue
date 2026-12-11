<script setup>
import { RouterView } from 'vue-router';
import StagingBadge from './components/StagingBadge.vue';
import './App.css';
import './exam.css';
// 안쪽 화면을 첫 화면과 같은 스타일로 덮어쓴다. 반드시 다른 CSS보다 뒤에 둔다
import './styles/inner.css';
// 2.0: 안쪽 화면을 새 첫 화면(둥근 큰 카드, 연한 색)에 맞춘다. inner.css 뒤에 둔다
import './styles/v2.css';
// 2.0 공통 패널(머리말 펼침 메뉴, 채팅 창)
import './styles/v2-shared.css';
import './styles/v2-pages.css';
</script>

<template>
  <!-- 주소에 맞는 화면(router/index.js). 평소에는 Layout, 리뉴얼 안내 기간에는 안내 화면이 들어간다 -->
  <RouterView />
  <StagingBadge />
</template>
