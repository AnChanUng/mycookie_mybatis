<script setup>
import './RankMedal.css';

// 1~3위 순위 배지: 금, 은, 동 색 원에 순위 숫자. 4위부터는 숫자만.
// 쿠키 그림은 등급(TierBadge)만 뜻하게 두고, 순위는 색 숫자로 구분한다
// class 는 그냥 붙여도 되고(바깥 span 에 합쳐진다), 원본처럼 className 으로 줘도 된다
defineProps({
  rank: { type: null, default: undefined },
  className: { type: String, default: '' },
});
</script>

<template>
  <span v-if="!(rank >= 1 && rank <= 3)" :class="className">{{ rank }}</span>
  <span v-else :class="`rank-medal m${rank} ${className}`" :aria-label="`${rank}위`">{{ rank }}</span>
</template>
