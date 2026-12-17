<script setup>
// 이름, 막대, 퍼센트 한 줄(오답노트 학습 분석)
defineProps({ name: String, pct: Number, meta: String });
</script>

<template>
  <li>
    <span class="weak-bar-name">{{ name }}<small>{{ meta }}</small></span>
    <span :class="`weak-bar ${pct < 50 ? 'low' : pct < 80 ? 'mid' : 'high'}`" aria-hidden="true"><i :style="{ width: `${pct}%` }" /></span>
    <b class="weak-bar-pct">{{ pct }}%</b>
  </li>
</template>
