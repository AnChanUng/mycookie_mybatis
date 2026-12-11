<script setup>
import { computed } from 'vue';
import { brandColor } from './techBlogBrand';

// 회사 이름 첫 글자를 회사 색 동그라미에 담아 보여 준다 (TechBlogsPage 전용)
const props = defineProps({ company: String, size: String });
const letter = computed(() => [...(props.company || '?')][0]);
</script>

<template>
  <span :class="['tb-mark', { 'tb-mark--lg': size === 'lg' }]" :style="{ '--tb-brand': brandColor(company) }" aria-hidden="true">{{ letter }}</span>
</template>
