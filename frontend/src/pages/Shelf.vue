<script setup>
import { onMounted, onUnmounted, onUpdated, ref, useTemplateRef } from 'vue';

// 상점 칸을 한 줄로 늘어놓고 좌우 버튼(또는 옆으로 밀기)으로 넘긴다. 줄이 길어져 화면이 아래로 늘어나지 않게 한다.
// 칸(<li>)은 기본 슬롯으로 받는다
defineProps({ label: String });
const track = useTemplateRef('track');
// 양 끝에 닿았는지. 값이 같으면 다시 그리지 않도록 둘로 나눠 둔다
const atStart = ref(true);
const atEnd = ref(true);
const measure = () => {
  const el = track.value;
  if (!el) return;
  atStart.value = el.scrollLeft <= 4;
  atEnd.value = el.scrollLeft + el.clientWidth >= el.scrollWidth - 4;
};
onMounted(() => { measure(); window.addEventListener('resize', measure); });
// 슬롯 내용(칸 수)이 바뀌면 다시 잰다
onUpdated(measure);
onUnmounted(() => window.removeEventListener('resize', measure));
const move = dir => track.value?.scrollBy({ left: dir * track.value.clientWidth * 0.9, behavior: 'smooth' });

// 마우스를 올린 상점 칸을 커서 쪽으로 살짝 기울이고 빛을 비춘다. 터치 · 펜은 기울이지 않는다(CSS가 움직임 줄이기 설정도 끈다)
const MAX_TILT = 7;
function tilt(event) {
  if (event.pointerType !== 'mouse') return;
  const card = event.target.closest?.('.ps-item');
  if (!card) return;
  const box = card.getBoundingClientRect();
  const x = (event.clientX - box.left) / box.width, y = (event.clientY - box.top) / box.height;
  card.style.setProperty('--rx', `${((0.5 - y) * MAX_TILT * 2).toFixed(2)}deg`);
  card.style.setProperty('--ry', `${((x - 0.5) * MAX_TILT * 2).toFixed(2)}deg`);
  card.style.setProperty('--mx', `${(x * 100).toFixed(1)}%`);
  card.style.setProperty('--my', `${(y * 100).toFixed(1)}%`);
}
function untilt(event) {
  const card = event.target.closest?.('.ps-item');
  if (card && !card.contains(event.relatedTarget)) for (const p of ['--rx', '--ry', '--mx', '--my']) card.style.removeProperty(p);
}
</script>

<template>
  <div :class="['ps-shelf', { 'can-prev': !atStart, 'can-next': !atEnd }]">
    <ul ref="track" class="ps-grid" :aria-label="label" @scroll="measure" @pointermove="tilt" @pointerout="untilt"><slot /></ul>
    <button v-if="!atStart" type="button" class="ps-shelf-btn prev" :aria-label="`${label} 이전 칸`" @click="move(-1)">‹</button>
    <button v-if="!atEnd" type="button" class="ps-shelf-btn next" :aria-label="`${label} 다음 칸`" @click="move(1)">›</button>
  </div>
</template>
