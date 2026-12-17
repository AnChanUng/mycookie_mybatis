<script setup>
import { RouterLink } from 'vue-router';
import './styles/renewal.css';
</script>

<template>
  <main class="renewal-notice">
    <div class="renewal-card">
      <h1>[공지] 사이트 리뉴얼 안내</h1>
      <p>안녕하세요.</p>
      <p>
        전산학 전공필기 준비 사이트입니다.<br>그동안 사이트를 이용해 주신 모든 분께 감사드립니다.
      </p>
      <p>
        전산학 전공필기 사이트는 개발자 올인원 학습 플랫폼 <strong>마이쿠키</strong>로 새롭게 리뉴얼할 예정입니다.<br>
        전공필기를 넘어 개발자 취업 준비 전반을 도울 수 있도록 준비하고 있습니다.
      </p>
      <p>
        리뉴얼 기간에는 사이트 이용이 잠시 중단됩니다.<br>
        예상 오픈 시기는 <strong>11월 말</strong>이며, 일정이 확정되는 대로 이 페이지를 통해 안내드리겠습니다.
      </p>
      <p>
        이용에 불편을 드려 죄송합니다.<br>더 나은 모습으로 찾아뵙겠습니다.
      </p>
      <p class="renewal-signature">
        2026년 11월 18일<br>마이쿠키 운영진
      </p>
      <nav aria-label="안내">
        <RouterLink to="/changelog">패치노트</RouterLink>
        <RouterLink to="/terms">서비스 이용약관</RouterLink>
        <RouterLink to="/privacy">개인정보 처리방침</RouterLink>
      </nav>
    </div>
  </main>
</template>
