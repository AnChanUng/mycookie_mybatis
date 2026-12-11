<script setup>
import { RouterLink } from 'vue-router';
import LineIcon from '../components/LineIcon.vue';

// 메인의 구역 하나: 제목 줄과 (있으면) 오른쪽 "더 보기" 링크
// Vue: 원본 Main.jsx 안에 있던 컴포넌트를 따로 뺐다. children은 기본 슬롯
defineProps({
  id: { type: String, required: true },
  title: { type: String, default: '' },
  more: { type: Object, default: null },
});
</script>

<template>
  <section class="mn-section" :aria-labelledby="id">
    <div class="mn-section-head">
      <h2 :id="id">{{ title }}</h2>
      <RouterLink v-if="more" :to="more.to" class="mn-section-more">{{ more.label }} <LineIcon name="chevron" :size="14" /></RouterLink>
    </div>
    <slot />
  </section>
</template>
