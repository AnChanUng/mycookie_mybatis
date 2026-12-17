<script setup>
import { computed, onMounted, onUnmounted, ref, useTemplateRef, watch } from 'vue';
import CookieIcon from './CookieIcon.vue';
import { tierFromName } from '../membership';
import { TIER_COLORS } from '../profileLook';

// 승급 알림: 화면을 덮지 않는 작은 카드. 풀던 문제나 채점 결과를 가리지 않게 구석에 뜨고, 초점을 빼앗지 않는다
const SHOW_MS = 12000;
const SPARKS = [0, 1, 2, 3, 4, 5];

const props = defineProps({ notice: { type: Object, required: true } });
const emit = defineEmits(['dismiss']);
const tier = computed(() => tierFromName(props.notice.tierName) || 'GOLD');

const card = useTemplateRef('card');
// 마우스와 초점을 따로 기억한다. 한쪽만 빠져나가도 다른 쪽이 남아 있으면 계속 멈춰 둔다
const hovered = ref(false);
const focused = ref(false);
const paused = computed(() => hovered.value || focused.value);

let timer = null;
let outside = null;
// 마우스를 올리거나 초점이 들어와 있는 동안에는 닫히지 않는다
const schedule = () => {
  clearTimeout(timer);
  if (!paused.value) timer = setTimeout(() => emit('dismiss'), SHOW_MS);
};
watch(paused, schedule);

// 카드 안에 초점이 있을 때 닫으면, 카드 밖에서 마지막으로 초점이 있던 곳으로 돌려준다
const close = () => {
  if (card.value?.contains(document.activeElement) && outside?.isConnected) outside.focus?.();
  emit('dismiss');
};
const keydown = event => { if (event.key === 'Escape') close(); };
const focusin = event => { if (!card.value?.contains(event.target)) outside = event.target; };
const blur = event => { if (!event.currentTarget.contains(event.relatedTarget)) focused.value = false; };

onMounted(() => {
  outside = document.activeElement;
  document.addEventListener('keydown', keydown);
  document.addEventListener('focusin', focusin);
  schedule();
});
onUnmounted(() => {
  clearTimeout(timer);
  document.removeEventListener('keydown', keydown);
  document.removeEventListener('focusin', focusin);
});
</script>

<template>
  <aside ref="card" :class="['promotion-card', { 'is-paused': paused }]" role="status" aria-live="polite" aria-atomic="true"
    :style="{ '--tier-color': TIER_COLORS[tier] }"
    @mouseenter="hovered = true" @mouseleave="hovered = false" @focusin="focused = true" @focusout="blur">
    <div class="promotion-medal" aria-hidden="true">
      <CookieIcon :tier="tier" />
      <i v-for="i in SPARKS" :key="i" :style="{ '--i': i }" />
    </div>
    <div class="promotion-text">
      <span class="promotion-label">티어 승급</span>
      <strong class="promotion-tier">{{ notice.tierName }}</strong>
      <p>{{ notice.nickname }}님이 새 등급에 올랐어요. 축하해요!</p>
    </div>
    <button type="button" class="promotion-close" aria-label="승급 알림 닫기" @click="close">
      <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" aria-hidden="true" focusable="false"><path d="M6 6l12 12M18 6 6 18" /></svg>
    </button>
    <span class="promotion-timer" aria-hidden="true" />
  </aside>
</template>
