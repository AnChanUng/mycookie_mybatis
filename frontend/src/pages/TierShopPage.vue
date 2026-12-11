<script setup>
import { computed, ref, watch } from 'vue';
import { RouterLink } from 'vue-router';
import TierBadge from '../components/TierBadge.vue';
import { useAccountToken } from '../hooks/useAccountToken';
import { createTierOrder, isWidgetKey, mountWidgets, openPaymentWindow, tierLevel, tierProducts } from '../tierPayment';
import './TierShopPage.css';

// 등급 구매. 풀이 수로 오르는 기준은 그대로이고, 산 등급 아래로는 내려가지 않는다
const PERKS = {
  SILVER: '은 쿠키 배지와 은 쿠키 전용 기능',
  GOLD: '금 쿠키 배지와 금 쿠키 전용 기능',
  DIAMOND: '다이아 쿠키 배지와 다이아 전용 기능',
  RUBY: '최고 등급 루비 쿠키 배지와 모든 등급 기능',
};

const token = useAccountToken();
const data = ref({ loading: true, error: '', enabled: false, products: [], membership: null, clientKey: '' });
const busy = ref('');
const message = ref('');

// 처음과 로그인 상태가 바뀔 때 등급 정보를 다시 받는다
watch(token, (_token, _old, onCleanup) => {
  let alive = true;
  tierProducts()
    .then(d => { if (alive) data.value = { loading: false, error: '', ...d }; })
    .catch(() => { if (alive) data.value = { ...data.value, loading: false, error: '등급 정보를 불러오지 못했습니다. 새로고침해 주세요.' }; });
  onCleanup(() => { alive = false; });
}, { immediate: true });

const m = computed(() => data.value.membership);
const current = computed(() => (m.value ? tierLevel(m.value.tier, m.value.division) : -1));
const owned = product => current.value >= tierLevel(product.tier);

// 결제위젯 키일 때 화면에 펼치는 결제 칸. 주문이 생기면 위젯을 그린다
const checkout = ref(null);
let handle = null;
// 위젯을 넣을 칸(#ts-methods, #ts-agreement)이 그려진 뒤에 불러야 해서 flush: 'post'
watch([() => checkout.value?.order, () => data.value.clientKey], ([order, clientKey], _old, onCleanup) => {
  if (!order) return;
  let alive = true;
  handle = null;
  mountWidgets(order, clientKey, '#ts-methods', '#ts-agreement')
    .then(h => { if (alive) { handle = h; if (checkout.value) checkout.value = { ...checkout.value, ready: true }; } })
    .catch(error => { if (alive) { checkout.value = null; message.value = error?.message || '결제 화면을 불러오지 못했습니다.'; } });
  onCleanup(() => { alive = false; });
}, { flush: 'post' });

const fail = error => {
  // 결제창을 닫으면 토스가 USER_CANCEL 오류를 낸다. 그때는 조용히 넘어간다
  if (error?.code !== 'USER_CANCEL') message.value = error?.response?.data?.error || error?.message || '결제를 시작하지 못했습니다.';
};

async function buy(product) {
  busy.value = product.tier; message.value = '';
  try {
    const order = await createTierOrder(product.tier);
    if (isWidgetKey(data.value.clientKey)) checkout.value = { order, product, ready: false };
    else await openPaymentWindow(order, data.value.clientKey);
  } catch (error) { fail(error); }
  finally { busy.value = ''; }
}

async function pay() {
  busy.value = 'pay'; message.value = '';
  try { await handle?.pay(); } catch (error) { fail(error); } finally { busy.value = ''; }
}
</script>

<template>
  <div class="ts fade-in">
    <header class="page-header">
      <RouterLink to="/account" class="back-link">← 내 계정</RouterLink>
      <h1>등급 올리기</h1>
      <p>문제를 풀어 오르는 등급 기준은 그대로예요. 구매한 등급은 그 아래로 내려가지 않는 최소 등급이 되고, 순위는 지금처럼 푼 문제 수로 정해져요.</p>
    </header>

    <div v-if="m" class="ts-now"><TierBadge :tier="m.tier" :division="m.division" /><span>지금 내 등급 <b>{{ m.tierName }}</b>, 누적 {{ m.solvedCount.toLocaleString() }}문제</span></div>
    <p v-if="!token" class="ts-banner">등급은 계정에 저장돼요. <RouterLink to="/account#settings">로그인</RouterLink>한 뒤 구매할 수 있어요.</p>
    <p v-if="!data.loading && !data.error && !data.enabled" class="ts-banner">결제를 준비하고 있어요. 곧 열릴 예정이에요.</p>
    <p v-if="data.error" class="ts-banner" role="alert">{{ data.error }}</p>

    <div class="ts-grid">
      <div v-for="p in data.products" :key="p.tier" :class="['ts-card', { owned: owned(p) }]">
        <TierBadge :tier="p.tier" />
        <b class="ts-name">{{ p.name }}</b>
        <p class="ts-perk">{{ PERKS[p.tier] }}</p>
        <span class="ts-price">{{ p.price.toLocaleString() }}원</span>
        <button type="button" class="ts-buy" :disabled="owned(p) || !token || !data.enabled || !!busy || !!checkout" @click="buy(p)">
          {{ owned(p) ? '보유 중' : busy === p.tier ? '결제 준비 중…' : checkout?.product.tier === p.tier ? '아래에서 결제' : '구매하기' }}
        </button>
      </div>
      <p v-if="data.loading" role="status">등급 정보를 불러오는 중…</p>
    </div>
    <p v-if="message" class="ts-banner" role="alert">{{ message }}</p>

    <section v-if="checkout" class="ts-checkout" aria-label="결제">
      <div class="ts-checkout-head">
        <TierBadge :tier="checkout.product.tier" />
        <b>{{ checkout.order.orderName }}</b>
        <span class="ts-price">{{ checkout.order.amount.toLocaleString() }}원</span>
      </div>
      <div id="ts-methods" />
      <div id="ts-agreement" />
      <p v-if="!checkout.ready" class="ts-banner" role="status">결제 수단을 불러오는 중…</p>
      <div class="ts-checkout-actions">
        <button type="button" class="ts-link" :disabled="busy === 'pay'" @click="checkout = null">취소</button>
        <button type="button" class="ts-buy" :disabled="!checkout.ready || busy === 'pay'" @click="pay">
          {{ busy === 'pay' ? '결제 진행 중…' : `${checkout.order.amount.toLocaleString()}원 결제하기` }}
        </button>
      </div>
    </section>

    <ul class="ts-notes">
      <li>한 번 결제하면 기간 제한 없이 유지돼요. 문제를 더 풀어 더 높은 등급에 오르면 그 등급이 보여요.</li>
      <li>결제 즉시 등급이 적용되는 디지털 상품이라, 적용된 뒤에는 청약철회(환불)가 제한될 수 있어요. 결제 오류는 <RouterLink to="/feedback">건의와 제보</RouterLink>로 알려 주세요.</li>
      <li>결제는 토스페이먼츠가 처리하며, 나의쿠키는 카드 번호를 저장하지 않아요.</li>
    </ul>
  </div>
</template>
