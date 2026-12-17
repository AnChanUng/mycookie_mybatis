<script setup>
import NewsMeta from './NewsMeta.vue';
import TitleLink from './TitleLink.vue';

// 대표 글 옆 번호 목록. 추천 글이면 고른 이유를 한 줄 붙인다. 글을 열면 open 이벤트
defineProps({ title: String, items: { type: Array, required: true }, now: Number, rowProps: { type: Function, required: true } });
const emit = defineEmits(['open']);
</script>

<template>
  <section class="tb-side" :aria-label="title">
    <h2 class="tb-side-head">{{ title }}</h2>
    <ol class="tb-side-list">
      <li v-for="(item, i) in items" :key="item.url" :class="['tb-side-item', { 'is-read': rowProps(item).read }]">
        <span class="tb-side-no" aria-hidden="true">{{ i + 1 }}</span>
        <div class="tb-side-body">
          <TitleLink :item="item" class="tb-side-title" @open="emit('open', $event)" />
          <p v-if="item.reason" class="tb-side-reason">{{ item.reason }}</p>
          <NewsMeta :item="item" :now="now" :read="rowProps(item).read" />
        </div>
      </li>
    </ol>
  </section>
</template>
