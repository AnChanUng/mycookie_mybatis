<script setup>
import { onMounted, onUnmounted, shallowRef } from 'vue';
import api from '../api';
import { membershipHeaders, refreshMembership } from '../membership';
import './PromotionAnnouncements.css';
import Celebration from './Celebration.vue';

const notices = shallowRef([]);
const dismiss = () => { notices.value = notices.value.slice(1); };

let alive = true;
let source = null;
const seen = new Set();
const show = data => { if (alive) notices.value = [...notices.value, data]; };
const receive = event => {
  let data;
  try { data = JSON.parse(event.data); } catch { return; }
  if (!data || typeof data.id !== 'string' || typeof data.nickname !== 'string' || typeof data.tierName !== 'string' || seen.has(data.id)) return;
  seen.add(data.id);
  if (seen.size > 300) seen.delete(seen.values().next().value);
  // 등급 자체가 오른 승급(금, 다이아, 루비 등)만 모두에게 띄운다. 단계만 오른 승급은 내 것일 때만 띄운다
  if (data.major === false) {
    api.get('/membership', { headers: membershipHeaders(), timeout: 15000 })
      .then(({ data: me }) => { if (me?.nickname && me.nickname === data.nickname) { show(data); refreshMembership(); } })
      .catch(() => {});
    return;
  }
  show(data);
  refreshMembership();
};
onMounted(() => {
  if (typeof EventSource === 'undefined') return;
  source = new EventSource(`${api.defaults.baseURL}/promotions/stream`);
  source.addEventListener('promotion', receive);
});
onUnmounted(() => {
  alive = false;
  if (!source) return;
  source.removeEventListener('promotion', receive);
  source.close();
});
</script>

<template>
  <Celebration v-if="notices.length" :key="notices[0].id" :notice="notices[0]" @dismiss="dismiss" />
</template>
