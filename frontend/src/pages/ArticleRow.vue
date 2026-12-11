<script setup>
import { computed } from 'vue';
import { daysAgo, formatNewsDate, relativeNewsDate } from '../newsFormat';
import { usefulSummary } from './techBlogBrand';
import CompanyMark from './CompanyMark.vue';
import SaveButton from './SaveButton.vue';
import TitleLink from './TitleLink.vue';

// 글 한 줄. onOpen → open, onToggleSave → toggle-save 이벤트
const props = defineProps({ item: { type: Object, required: true }, now: Number, saved: Boolean, read: Boolean });
const emit = defineEmits(['open', 'toggle-save']);
const summary = computed(() => usefulSummary(props.item));
</script>

<template>
  <li :class="['tb-row', { 'is-read': read }]">
    <CompanyMark :company="item.company" />
    <div class="tb-row-body">
      <div class="tb-meta">
        <b>{{ item.company }}</b><span class="tb-source">{{ item.source }}</span>
        <span v-if="!read && daysAgo(item.publishedAt, now) <= 2" class="tb-new">NEW</span>
      </div>
      <TitleLink :item="item" class="tb-title" @open="emit('open', $event)" />
      <p v-if="summary" class="tb-summary">{{ summary }}</p>
      <div class="tb-foot">
        <time :datetime="item.publishedAt" :title="formatNewsDate(item.publishedAt)">{{ relativeNewsDate(item.publishedAt, now) }}</time>
        <span v-if="read" class="tb-read-mark">읽음</span>
      </div>
    </div>
    <SaveButton :saved="saved" @click="emit('toggle-save', item)" />
  </li>
</template>
