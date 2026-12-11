<script setup>
import { ref, watch } from 'vue';
import { RouterLink } from 'vue-router';
import api from '../api';
import { account } from '../sync';
import { membershipHeaders } from '../membership';
import { useAccountToken } from '../hooks/useAccountToken';
import './AutoAttend.css';

// 로그인한 채로 사이트에 들어오면 하루 한 번 자동으로 출석 포인트를 받는다.
// 서버가 하루 한 번만 주므로, 여기서는 같은 날 같은 계정으로 다시 부르지 않게 날짜만 기억한다
const KEY = 'points-attend:v1';
const today = () => new Intl.DateTimeFormat('en-CA', { timeZone: 'Asia/Seoul' }).format(new Date());

const token = useAccountToken();
const toast = ref(null);

watch(token, (now, _old, onCleanup) => {
  if (!now) return;
  const user = account()?.nickname || '';
  const mark = `${today()}:${user}`;
  try { if (localStorage.getItem(KEY) === mark) return; } catch { /* 저장소를 못 쓰면 서버가 중복을 막는다 */ }
  let alive = true;
  api.post('/points/attend', null, { headers: membershipHeaders(), timeout: 30000 })
    .then(({ data }) => {
      try { localStorage.setItem(KEY, mark); } catch { /* 기억 못 해도 서버가 하루 한 번만 준다 */ }
      if (alive && data?.earned > 0) toast.value = data;
    })
    .catch(() => { /* 서버가 깨어나는 중이면 다음 접속 때 다시 받는다 */ });
  onCleanup(() => { alive = false; });
}, { immediate: true });

watch(toast, (now, _old, onCleanup) => {
  if (!now) return;
  const timer = setTimeout(() => { toast.value = null; }, 5000);
  onCleanup(() => clearTimeout(timer));
});
</script>

<template>
  <div v-if="toast" class="auto-attend" role="status">
    <span aria-hidden="true">📅</span>
    <p><b>출석 완료 +{{ toast.earned }}P</b><small>{{ toast.streak }}일 연속 출석, 내 포인트 {{ toast.balance.toLocaleString() }}P</small></p>
    <RouterLink to="/shop" @click="toast = null">상점</RouterLink>
    <button type="button" aria-label="닫기" @click="toast = null">×</button>
  </div>
</template>
