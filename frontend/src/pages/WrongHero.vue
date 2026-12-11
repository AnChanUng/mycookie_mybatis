<script setup>
import { RouterLink } from 'vue-router';

// 틀렸던 문제 전체를 한 번에 다시 풀게 하는 입구. 풀이 엔진은 '전체 오답 다시 풀기'(/account/retry)를 그대로 쓴다
defineProps({ total: { type: Number, required: true }, banks: { type: Array, required: true } });
</script>

<template>
  <section class="weak-hero">
    <p class="weak-hero-k">지금까지 틀린 문제</p>
    <p class="weak-hero-n"><b>{{ total.toLocaleString() }}</b>문제</p>
    <RouterLink v-if="total > 0" class="weak-hero-cta" to="/account/retry">틀린 문제 다시 풀기<span aria-hidden="true">→</span></RouterLink>
    <p v-else class="weak-hero-empty">아직 틀린 문제가 없어요. 문제를 풀다 틀리면 여기에 모입니다.</p>
    <ul v-if="banks.length > 0" class="weak-hero-list" aria-label="문제집별 틀린 문제">
      <li v-for="b in banks" :key="b.key"><RouterLink :to="b.to"><span>{{ b.name }}</span><b>{{ b.ever }}</b></RouterLink></li>
    </ul>
  </section>
</template>
