<script setup>
import { daysAgo, formatNewsDate, relativeNewsDate } from '../newsFormat';
import CompanyMark from './CompanyMark.vue';

// 글의 회사, 날짜, 읽음 또는 NEW 표시. 끝에 책갈피 같은 단추를 끼울 수 있다
defineProps({ item: { type: Object, required: true }, now: Number, read: Boolean });
</script>

<template>
  <div class="tb-meta">
    <CompanyMark :company="item.company" size="sm" />
    <b>{{ item.company }}</b>
    <time :datetime="item.publishedAt" :title="formatNewsDate(item.publishedAt)">{{ relativeNewsDate(item.publishedAt, now) }}</time>
    <span v-if="read" class="tb-read-mark">읽음</span>
    <span v-else-if="daysAgo(item.publishedAt, now) <= 2" class="tb-new">NEW</span>
    <slot />
  </div>
</template>
