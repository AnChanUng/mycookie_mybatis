<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue';

// 휴대폰 잠금화면. 알림은 하나씩 아래에서 올라온다(화면이 보일 때마다 다시)
// 시계는 지금 시각(이 기기 기준)을 보여 주고, 분이 바뀌면 따라 바뀐다
// 소개 화면의 휴대폰 틀(class는 HeroShowcase.css)
defineProps({ notes: { type: Array, default: () => [] } });

const WEEKDAYS = ['일', '월', '화', '수', '목', '금', '토'];
const now = ref(new Date());
let timer;
onMounted(() => { timer = setInterval(() => { now.value = new Date(); }, 15000); });
onUnmounted(() => clearInterval(timer));
const time = computed(() => `${now.value.getHours()}:${String(now.value.getMinutes()).padStart(2, '0')}`);
</script>

<template>
  <div class="hph" :aria-label="`마이쿠키 기능 소개: ${notes.map(n => `${n.app}, ${n.text}`).join(' ')}`" role="img">
    <div class="hph-screen">
      <div class="hph-status"><b>{{ time }}</b><span class="hph-island" /><span class="hph-sys"><i /><i /><i /><i /><em /></span></div>
      <p class="hph-date">{{ now.getMonth() + 1 }}월 {{ now.getDate() }}일 {{ WEEKDAYS[now.getDay()] }}요일</p>
      <p class="hph-clock">{{ time }}</p>
      <ul class="hph-notes">
        <li v-for="(n, i) in notes" :key="n.app" class="hph-note" :style="{ '--i': i, '--tone': n.tone }">
          <img src="/brand-cookie.svg" alt="" width="30" height="30">
          <span class="hph-note-body">
            <span class="hph-note-head"><b>마이쿠키</b><em>{{ n.app }}</em><small>{{ n.when }}</small></span>
            <span class="hph-note-text">{{ n.text }}</span>
          </span>
        </li>
      </ul>
    </div>
  </div>
</template>
