<script setup>
import NewsletterLinkPage from './NewsletterLinkPage.vue';
// /newsletter/unsubscribe?key=...
</script>

<template>
  <NewsletterLinkPage param="key" path="/newsletter/unsubscribe" title="수신 거부" loading="처리하는 중…"
    done="수신 거부했어요. 앞으로 학습 메일을 보내지 않습니다. 언제든 사이트 아래에서 다시 구독할 수 있어요."
    fallback="수신 거부를 처리하지 못했습니다." />
</template>
