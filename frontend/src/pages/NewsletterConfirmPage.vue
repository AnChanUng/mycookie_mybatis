<script setup>
import NewsletterLinkPage from './NewsletterLinkPage.vue';
// /newsletter/confirm?token=...
</script>

<template>
  <NewsletterLinkPage param="token" path="/newsletter/confirm" title="학습 메일 구독" loading="구독을 확인하는 중…"
    done="구독이 완료되었어요. 다음 평일 아침 8시 30분부터 학습 메일이 도착합니다(월~금)."
    fallback="구독을 확인하지 못했습니다." />
</template>
