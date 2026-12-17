<script setup>
import { computed, onMounted, onUnmounted, ref, useTemplateRef } from 'vue';
import { EMBED_ORIGIN, embedHeightFrom, estimateEmbedHeight, reelEmbedUrl } from '../data/interviewReels';

// 인스타그램 공식 재생기. 높이를 고정하면 내용(좋아요 줄)이 잘리거나 재생기 안에 스크롤 막대가 생겨,
// 재생기가 부모 창에 보내는 높이 알림(MEASURE, 인스타그램 embed.js가 쓰는 것과 같은 메시지)에 맞춰 iframe 높이를 바꾼다.
// 알림이 오기 전이나 오지 않을 때는 카드 너비로 어림한 높이를 쓴다(estimateEmbedHeight)
// 재생기를 카드보다 넓게 그린 뒤 이 비율로 줄여 보여 준다(재생기가 326px보다 좁으면 잘리기 때문에 카드만 작게 한다)
// 숏폼 재생기(class는 HomeReels.css)
defineProps({ reel: { type: Object, required: true } });

const box = useTemplateRef('box');
const frame = useTemplateRef('frame');
const width = ref(326);
const measured = ref(null);
const SCALE = 0.72;
const inner = computed(() => Math.round(width.value / SCALE));
const height = computed(() => measured.value ?? estimateEmbedHeight(inner.value));

// 이 재생기(iframe)가 보낸 알림만 받는다
const onMessage = event => {
  if (event.origin !== EMBED_ORIGIN || event.source !== frame.value?.contentWindow) return;
  const next = embedHeightFrom(event.data);
  if (next) measured.value = next;
};
let observer = null;
onMounted(() => {
  const element = box.value;
  if (element) {
    observer = new ResizeObserver(() => { width.value = element.clientWidth || 326; });
    observer.observe(element);
  }
  window.addEventListener('message', onMessage);
});
onUnmounted(() => {
  observer?.disconnect();
  window.removeEventListener('message', onMessage);
});
</script>

<template>
  <div ref="box" class="rl-embed" :style="{ height: `${Math.ceil(height * SCALE)}px` }">
    <iframe ref="frame" :src="reelEmbedUrl(reel)" :title="`${reel.title || '면접 퀴즈'} 인스타그램 릴스`" :width="inner" :height="height"
      :style="{ width: `${inner}px`, height: `${height}px`, transform: `scale(${SCALE})` }" scrolling="no" loading="lazy"
      allow="autoplay; encrypted-media; picture-in-picture; clipboard-write" allowfullscreen />
  </div>
</template>
