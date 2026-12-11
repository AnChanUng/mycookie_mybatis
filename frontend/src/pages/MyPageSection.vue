<script setup>
import { RouterLink } from 'vue-router';
import LineIcon from '../components/LineIcon.vue';

// 내 계정의 카드 한 칸. 기본 슬롯은 줄(Row) 목록, #body 슬롯을 주면 목록 대신 그 내용을 그린다(원본의 body prop)
defineProps({
  title: { type: String, required: true },
  to: { type: [String, Object], default: null },
});
</script>

<template>
  <section class="mypage-card mypage-section">
    <header class="mypage-section-head">
      <h3>{{ title }}</h3>
      <RouterLink v-if="to" :to="to" :aria-label="`${title} 자세히 보기`" :aria-current="undefined"><LineIcon name="chevron" :size="18" /></RouterLink>
    </header>
    <slot v-if="$slots.body" name="body" />
    <ul v-else class="mypage-rows"><slot /></ul>
  </section>
</template>
