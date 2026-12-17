<script setup>
import { computed, ref, watch } from 'vue';
import { brandColor } from './techBlogBrand';

// 대표 이미지 칸. 회사 색 타일을 먼저 깔고 이미지가 다 불러와지면 그 위에 띄운다. 이미지가 없거나 못 불러오면 타일만 남는다
const props = defineProps({ item: { type: Object, required: true } });
const state = ref('wait'); // wait, ready, broken
watch(() => props.item.imageUrl, () => { state.value = 'wait'; });
const photo = computed(() => /^https:\/\//.test(props.item.imageUrl || '') && state.value !== 'broken');
const onLoad = e => { state.value = e.currentTarget.naturalWidth > 1 ? 'ready' : 'broken'; };
</script>

<template>
  <span :class="['tb-thumb', { 'has-img': photo && state === 'ready' }]" :style="{ '--tb-brand': brandColor(item.company) }" aria-hidden="true">
    <b>{{ item.company }}</b>
    <img v-if="photo" :src="item.imageUrl" alt="" loading="lazy" decoding="async" referrerpolicy="no-referrer" @load="onLoad" @error="state = 'broken'" />
  </span>
</template>
