<script setup>
import { quoteForDay } from '../data/quotes';

// 오늘의 한 줄: 맨 위 가운데 작은 한 줄. 하루에 한 문장으로 고정한다
// 첫 화면의 오늘의 문장
const quote = quoteForDay();
</script>

<template>
  <figure class="mn-quote">
    <blockquote>{{ quote.text }}</blockquote>
    <figcaption v-if="quote.by">{{ quote.by }}</figcaption>
  </figure>
</template>
