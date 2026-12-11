<script setup>
import LineIcon from '../components/LineIcon.vue';

// 내 계정 카드 안의 한 줄: 아이콘, 이름, 값, 오른쪽 버튼(#action 슬롯). 기본 슬롯은 줄 아래에 펼쳐지는 내용
defineProps({
  icon: { type: String, required: true },
  label: { type: String, required: true },
  value: { type: [String, Number], default: '' },
});
</script>

<template>
  <li class="mypage-row">
    <div class="mypage-row-line">
      <LineIcon :name="icon" :size="18" class="mypage-row-icon" />
      <span class="mypage-row-label">{{ label }}</span>
      <span class="mypage-row-value">{{ value }}</span>
      <slot name="action" />
    </div>
    <slot />
  </li>
</template>
