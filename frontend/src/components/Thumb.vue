<script setup>
import { computed, ref } from 'vue';

// 회사 이름과 색으로 만든 타일을 먼저 깔고, 대표 이미지가 다 불러와지면 그 위에 서서히 띄운다.
// 이미지 서버가 응답하지 않거나 늦어도 빈 회색 칸 대신 타일이 보인다. 불러오기에 실패하면 이미지를 뺀다
// Vue: 원본 HomeReads.jsx 안에 있던 컴포넌트를 따로 뺐다(class는 HomeReads.css)
const props = defineProps({
  post: { type: Object, required: true },
  big: { type: Boolean, default: false },
});

const TONES = ['var(--tone-web)', 'var(--tone-exam)', 'var(--tone-interview)', 'var(--tone-ai)', 'var(--tone-aptitude)', 'var(--tone-cert)', 'var(--tone-news)'];
const toneOf = name => TONES[[...String(name)].reduce((sum, ch) => sum + ch.charCodeAt(0), 0) % TONES.length];

const state = ref('wait'); // wait, ready, broken
const photo = computed(() => !!props.post.imageUrl && state.value !== 'broken');
const ready = computed(() => photo.value && state.value === 'ready');
const onLoad = event => { state.value = event.currentTarget.naturalWidth > 1 ? 'ready' : 'broken'; };
</script>

<template>
  <span :class="['rd-thumb', { big, 'has-img': ready }]" :style="{ '--tone': toneOf(post.company) }" aria-hidden="true">
    <span class="rd-thumb-deco" />
    <b>{{ post.company }}</b>
    <small>{{ post.source }}</small>
    <img v-if="photo" :src="post.imageUrl" alt="" loading="lazy" decoding="async" referrerpolicy="no-referrer"
      @load="onLoad" @error="state = 'broken'">
    <span v-if="big && ready" class="rd-thumb-badge">{{ post.company }}</span>
  </span>
</template>
