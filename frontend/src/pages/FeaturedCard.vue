<script setup>
import { computed } from 'vue';
import { daysAgo, formatNewsDate, relativeNewsDate } from '../newsFormat';
import { brandColor, usefulSummary } from './techBlogBrand';
import CompanyMark from './CompanyMark.vue';
import SaveButton from './SaveButton.vue';
import TitleLink from './TitleLink.vue';

// 가장 새 글을 크게 보여 주는 카드. onOpen → open, onToggleSave → toggle-save 이벤트
const props = defineProps({ item: { type: Object, required: true }, now: Number, saved: Boolean, read: Boolean });
const emit = defineEmits(['open', 'toggle-save']);
const summary = computed(() => usefulSummary(props.item));
</script>

<template>
  <li :class="['tb-feature', { 'is-read': read }]" :style="{ '--tb-brand': brandColor(item.company) }">
    <div class="tb-feature-top">
      <CompanyMark :company="item.company" size="lg" />
      <span class="tb-feature-company"><b>{{ item.company }}</b><span>{{ item.source }}</span></span>
      <SaveButton :saved="saved" @click="emit('toggle-save', item)" />
    </div>
    <TitleLink :item="item" class="tb-feature-title" @open="emit('open', $event)" />
    <p v-if="summary" class="tb-feature-summary">{{ summary }}</p>
    <div class="tb-foot">
      <time :datetime="item.publishedAt" :title="formatNewsDate(item.publishedAt)">{{ relativeNewsDate(item.publishedAt, now) }}</time>
      <span v-if="read" class="tb-read-mark">읽음</span>
      <span v-else-if="daysAgo(item.publishedAt, now) <= 2" class="tb-new">NEW</span>
    </div>
  </li>
</template>
