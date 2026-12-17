<script setup>
import { computed } from 'vue';
import { usefulSummary } from './techBlogBrand';
import NewsMeta from './NewsMeta.vue';
import NewsThumb from './NewsThumb.vue';
import SaveButton from './SaveButton.vue';
import TitleLink from './TitleLink.vue';

// 글 한 줄. 왼쪽에 회사, 날짜, 제목, 요약을 두고 오른쪽에 대표 이미지를 둔다. onOpen → open, onToggleSave → toggle-save 이벤트
const props = defineProps({ item: { type: Object, required: true }, now: Number, saved: Boolean, read: Boolean });
const emit = defineEmits(['open', 'toggle-save']);
const summary = computed(() => usefulSummary(props.item));
</script>

<template>
  <li :class="['tb-row', { 'is-read': read }]">
    <div class="tb-row-body">
      <NewsMeta :item="item" :now="now" :read="read"><SaveButton :saved="saved" @click="emit('toggle-save', item)" /></NewsMeta>
      <TitleLink :item="item" class="tb-title" @open="emit('open', $event)" />
      <p v-if="summary" class="tb-summary">{{ summary }}</p>
    </div>
    <NewsThumb :item="item" class="tb-row-thumb" />
  </li>
</template>
