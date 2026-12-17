<script setup>
import { computed } from 'vue';
import { usefulSummary } from './techBlogBrand';
import NewsMeta from './NewsMeta.vue';
import NewsThumb from './NewsThumb.vue';
import SaveButton from './SaveButton.vue';
import TitleLink from './TitleLink.vue';

// 맨 위 대표 글 하나. onOpen → open, onToggleSave → toggle-save 이벤트
const props = defineProps({ item: { type: Object, required: true }, now: Number, saved: Boolean, read: Boolean });
const emit = defineEmits(['open', 'toggle-save']);
const summary = computed(() => usefulSummary(props.item));
</script>

<template>
  <article :class="['tb-lead', { 'is-read': read }]">
    <NewsThumb :item="item" class="tb-lead-thumb" />
    <TitleLink :item="item" class="tb-lead-title" @open="emit('open', $event)" />
    <p v-if="summary" class="tb-lead-summary">{{ summary }}</p>
    <NewsMeta :item="item" :now="now" :read="read"><SaveButton :saved="saved" @click="emit('toggle-save', item)" /></NewsMeta>
  </article>
</template>
