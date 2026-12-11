<script setup>
import { onMounted, onUnmounted, ref } from 'vue';
import api from '../api';
import { account } from '../sync';
import './RankWelcome.css';
import RankMedal from './RankMedal.vue';

const notices = ref([]);
let stop = () => {};

onMounted(() => {
  let active = true;
  let busy = false;
  const seen = new Set();
  try { JSON.parse(sessionStorage.getItem('rank-welcome-seen') || '[]').forEach(id => seen.add(id)); } catch { /* optional storage */ }
  const poll = async () => {
    if (document.hidden || busy) return;
    busy = true;
    try {
      const token = account()?.token;
      const { data } = await api.post('/rank/welcome', {}, {
        timeout: 10000, headers: token ? { Authorization: `Bearer ${token}` } : {},
      });
      if (!active) return;
      const fresh = (data.notices || []).filter(n => !seen.has(n.id));
      fresh.forEach(n => seen.add(n.id));
      if (fresh.length) {
        notices.value = [...notices.value, ...fresh.map(n => ({ ...n, expires: Date.now() + 10000 }))].slice(-5);
        try { sessionStorage.setItem('rank-welcome-seen', JSON.stringify([...seen].slice(-100))); } catch { /* optional storage */ }
      }
    } catch { /* notices must not interrupt studying */ }
    finally { busy = false; }
  };
  poll();
  const timer = setInterval(poll, 15000);
  const expiry = setInterval(() => {
    // 지난 공지가 있을 때만 바꾼다(매초 다시 그리지 않게)
    if (notices.value.some(n => n.expires <= Date.now())) notices.value = notices.value.filter(n => n.expires > Date.now());
  }, 1000);
  document.addEventListener('visibilitychange', poll);
  stop = () => { active = false; clearInterval(timer); clearInterval(expiry); document.removeEventListener('visibilitychange', poll); };
});
onUnmounted(() => stop());

const dismiss = id => { notices.value = notices.value.filter(x => x.id !== id); };
</script>

<template>
  <Teleport to="body">
    <div class="rank-welcome" role="status" aria-live="polite">
      <div v-for="n in notices" :key="n.id" class="rank-welcome-item">
        <span class="rank-welcome-text"><RankMedal :rank="n.rank" /> {{ n.rank }}위 <strong>{{ n.nickname }}</strong>님, 환영합니다!</span>
        <button type="button" aria-label="환영 공지 닫기" @click="dismiss(n.id)">×</button>
      </div>
    </div>
  </Teleport>
</template>
