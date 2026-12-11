<script setup>
import { RouterView } from 'vue-router';
import SiteFooter from './components/SiteFooter.vue';
import './styles/renewal.css';

// 안내 기간에도 열어 두는 화면의 바깥 틀. 다른 메뉴로 가는 링크를 두지 않는다
// footer를 주면 공개 안내 페이지(패치노트 · 약관)처럼 사이트 푸터를 함께 보여 준다
defineProps({ footer: { type: Boolean, default: false } });
</script>

<template>
  <main class="container" style="padding-top: 24px; padding-bottom: 48px">
    <RouterView />
  </main>
  <SiteFooter v-if="footer" />
</template>
