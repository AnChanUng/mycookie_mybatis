<script setup>
// 인적성 화면 아래에 붙는 코딩 문제(COS Pro 등) 입구. 문제 데이터는 코딩 화면에서만 불러오고, 여기서는 푼 개수만 센다
const props = defineProps({
  coding: { type: Object, required: true },
});

// 원본은 그릴 때마다 셌다. 여기서는 화면을 만들 때 한 번 센다(이 화면에 머무는 동안 바뀌지 않는 값이다)
let solved = 0;
try {
  for (let i = 0; i < localStorage.length; i++) {
    const k = localStorage.key(i);
    if (k?.startsWith(`${props.coding.store}:solved:`) && localStorage.getItem(k) === 'pass') solved++;
  }
} catch { /* 저장소를 못 쓰면 0으로 둔다 */ }
</script>

<template>
  <div class="section-title">{{ coding.name }}</div>
  <p class="exam-lede">{{ coding.desc }}</p>
  <div class="exam-sections">
    <RouterLink v-for="p in coding.parts" :key="p.name" :to="coding.to" class="exam-section coding">
      <span class="t">{{ p.name }}</span>
      <span class="d">{{ p.sub }}</span>
    </RouterLink>
    <RouterLink :to="coding.to" class="exam-section coding go">
      <span class="t">문제 목록 열기 →</span>
      <span class="d">{{ coding.count }}문제, {{ solved }}문제 통과</span>
      <span class="bar"><i :style="{ width: `${Math.round(solved / coding.count * 100)}%` }" /></span>
    </RouterLink>
  </div>
</template>
