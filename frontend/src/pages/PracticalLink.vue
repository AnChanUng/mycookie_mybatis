<script setup>
import { RouterLink } from 'vue-router';
// 오답노트 맨 아래: 개념을 실무 상황에 적용해 보는 실무형 문제로 이어 준다
</script>

<template>
  <RouterLink to="/web/practical" class="weak-practical">
    <span><b>실무에서는 이렇게 나와요</b><small>실제 코드를 읽고 무엇이 문제인지 찾는 실무형 문제</small></span>
    <span aria-hidden="true">→</span>
  </RouterLink>
</template>
