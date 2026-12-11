<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue';
import { RouterLink, useRoute } from 'vue-router';
import { loadNewsletterEnabled } from '../newsletterStatus';
import { OPEN_SUBSCRIBE_EVENT } from './headerSubscribeConst';
import { OPERATOR, CONTACT_EMAIL } from '../siteOperator';
import './SiteFooter.css';

const INSTAGRAM = 'https://www.instagram.com/mycookie.dev/';

const route = useRoute();
const mailOn = ref(false);
let alive = true;
onMounted(() => { loadNewsletterEnabled().then(value => { if (alive) mailOn.value = value; }); });
onUnmounted(() => { alive = false; });

// 건의 화면에는 어디서 왔는지 함께 넘긴다(vue-router는 history.state 에 담는다)
const feedbackTo = computed(() => (route.path === '/feedback' ? '/feedback' : { path: '/feedback', state: { from: route.path } }));
const openSubscribe = () => window.dispatchEvent(new Event(OPEN_SUBSCRIBE_EVENT));
</script>

<template>
  <footer class="site-footer">
    <div class="sf-inner">
      <div class="sf-top">
        <div class="sf-brand">
          <RouterLink to="/" class="sf-logo">
            <img src="/brand-cookie.svg" alt="" width="24" height="24" />
          </RouterLink>
          <p class="sf-tagline">개발자 취업 준비, 이제 쿠키 하나로.</p>
        </div>
        <nav class="sf-links" aria-label="사이트 안내">
          <div>
            <h2>서비스</h2>
            <ul>
              <li><RouterLink to="/intro">서비스 소개</RouterLink></li>
              <li><RouterLink to="/changelog">패치노트</RouterLink></li>
              <li><RouterLink :to="feedbackTo">건의 및 오류 제보</RouterLink></li>
            </ul>
          </div>
          <div>
            <h2>정책</h2>
            <ul>
              <li><RouterLink to="/terms">서비스 이용약관</RouterLink></li>
              <li><RouterLink to="/privacy"><strong>개인정보 처리방침</strong></RouterLink></li>
            </ul>
          </div>
          <div>
            <h2>구독 및 채널</h2>
            <ul>
              <li v-if="mailOn"><button type="button" @click="openSubscribe">학습 메일 구독</button></li>
              <li><a :href="INSTAGRAM" target="_blank" rel="noreferrer">인스타그램</a></li>
            </ul>
          </div>
        </nav>
      </div>
      <div class="sf-bottom">
        <div class="sf-info">
          <p>
            <span>대표 {{ OPERATOR }}</span>
            <span>이메일 문의 <a :href="`mailto:${CONTACT_EMAIL}`">{{ CONTACT_EMAIL }}</a></span>
          </p>
          <p class="sf-copy">© 2026 나의쿠키</p>
        </div>
      </div>
    </div>
  </footer>
</template>
