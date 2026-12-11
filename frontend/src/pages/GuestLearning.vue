<script setup>
import { computed } from 'vue';
import { RouterLink } from 'vue-router';
import { TIER_NAMES, useMembership } from '../membership';
import MyLearning from './MyLearning.vue';

// 로그인하지 않은 방문자의 내 학습(/account#records)
const { membership, error } = useMembership(0);
const tierName = computed(() => (membership.value ? (membership.value.tierName || TIER_NAMES[membership.value.tier]) : null));
</script>

<template>
  <div class="account-page mylearn-guest fade-in">
    <div class="mypage-main">
      <h1 class="mypage-title">내 학습</h1>
      <section class="mypage-card mylearn-login">
        <p>지금은 이 브라우저에만 저장돼요. 로그인하면 여러 기기에서 이어져요.</p>
        <RouterLink class="ds-btn ds-btn--primary ds-btn--sm" to="/account" :aria-current="undefined">로그인</RouterLink>
      </section>
      <MyLearning :user="null" :m="membership" :tier-name="tierName" :tier-error="error" :retry-count="0" :loading="false" />
    </div>
  </div>
</template>
