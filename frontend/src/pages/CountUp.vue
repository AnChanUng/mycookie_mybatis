<script setup>
import { onMounted, onUnmounted, ref, useTemplateRef } from 'vue';

// 화면에 들어오면 0부터 목표 숫자까지 올라간다
// Vue: 원본 Landing.jsx 안에 있던 컴포넌트를 따로 뺐다
const props = defineProps({ to: { type: Number, required: true } });

const reduceMotion = () => typeof window !== 'undefined' && !!window.matchMedia?.('(prefers-reduced-motion: reduce)').matches;
const span = useTemplateRef('el');
const still = typeof window === 'undefined' || !('IntersectionObserver' in window) || reduceMotion();
const value = ref(still ? props.to : 0);

let io = null;
let frame;
onMounted(() => {
  if (!span.value || still) return;
  io = new IntersectionObserver(([e]) => {
    if (!e.isIntersecting) return;
    io.disconnect();
    const start = performance.now();
    const tick = (now) => {
      const t = Math.min(1, (now - start) / 1400);
      value.value = Math.round(props.to * (1 - Math.pow(1 - t, 3)));
      if (t < 1) frame = requestAnimationFrame(tick);
    };
    frame = requestAnimationFrame(tick);
  }, { threshold: 0.6 });
  io.observe(span.value);
});
onUnmounted(() => { io?.disconnect(); cancelAnimationFrame(frame); });
</script>

<template>
  <span ref="el">{{ value.toLocaleString('ko-KR') }}</span>
</template>
