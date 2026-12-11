<script setup>
import { onMounted, ref } from 'vue';
import { RouterLink, useRoute } from 'vue-router';
import TierBadge from '../components/TierBadge.vue';
import { refreshMembership } from '../membership';
import { confirmTierPayment } from '../tierPayment';
import './TierShopPage.css';

// 토스 결제창에서 돌아오는 화면. 성공이면 서버에 최종 승인을 요청하고, 실패면 이유를 보여 준다
// ok는 라우트가 준다(/payments/success → true, /payments/fail → false)
const props = defineProps({ ok: { type: Boolean, default: false } });
const route = useRoute();
// 같은 이름이 여러 번 오면 첫 값, 없으면 null(URLSearchParams.get과 같다)
const param = name => { const value = route.query[name]; return (Array.isArray(value) ? value[0] : value) ?? null; };
const paymentKey = param('paymentKey'), orderId = param('orderId'), amount = param('amount');
const valid = props.ok && paymentKey && orderId && amount;
const state = ref(valid ? { status: 'confirming' }
  : { status: 'failed', message: props.ok ? '결제 정보가 올바르지 않아요.' : param('message') || '결제가 취소되었거나 실패했어요.' });

// 승인은 화면이 뜰 때 한 번만 요청한다
onMounted(() => {
  if (!valid) return;
  confirmTierPayment({ paymentKey, orderId, amount })
    .then(data => { refreshMembership(); state.value = { status: 'done', data }; })
    .catch(error => { state.value = { status: 'failed', message: error?.response?.data?.error || '결제를 승인하지 못했어요. 잠시 후 다시 시도해 주세요.' }; });
});
</script>

<template>
  <div class="ts fade-in">
    <div class="ts-result">
      <template v-if="state.status === 'confirming'"><b>결제를 확인하고 있어요…</b><p>창을 닫지 말고 잠시만 기다려 주세요.</p></template>
      <template v-if="state.status === 'done'">
        <TierBadge :tier="state.data.membership.tier" :division="state.data.membership.division" />
        <b>{{ state.data.tierName }} 등급이 적용됐어요!</b>
        <p>지금 내 등급은 {{ state.data.membership.tierName }}이에요.</p>
        <div class="ts-result-actions"><RouterLink to="/" class="ts-buy">홈으로</RouterLink><RouterLink to="/account" class="ts-link">내 계정 보기</RouterLink></div>
      </template>
      <template v-if="state.status === 'failed'">
        <b>결제가 완료되지 않았어요</b>
        <p>{{ state.message }}</p>
        <p class="ts-sub">돈이 빠져나갔는데 등급이 바뀌지 않았다면 <RouterLink to="/feedback">건의와 제보</RouterLink>로 알려 주세요.</p>
        <div class="ts-result-actions"><RouterLink to="/tiers" class="ts-buy">다시 시도하기</RouterLink></div>
      </template>
    </div>
  </div>
</template>
