<script setup>
// 내 계정 메뉴(MemberMenu)의 학습 현황 한 칸
defineProps({ label: { type: String, default: '' }, value: { type: [String, Number], default: '' } });
</script>

<template>
  <div class="member-panel-stat"><span>{{ label }}</span><b>{{ value }}</b></div>
</template>
