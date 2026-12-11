<script setup>
// 학습 분석의 숫자 칸 (WeakPage 전용)
defineProps({ k: String, v: [Number, String], sub: String, unit: String });
</script>

<template>
  <div class="exam-stat">
    <div class="k">{{ k }}</div>
    <div class="v">{{ v }}<small>{{ unit }}</small></div>
    <div class="admin-sub">{{ sub }}</div>
  </div>
</template>
