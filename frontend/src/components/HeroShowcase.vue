<script setup>
import { computed, ref, watch } from 'vue';
import { buildNotes } from '../heroNotes';
import HomeRank from './HomeRank.vue';
import Phone from './Phone.vue';
import './HeroShowcase.css';

// 첫 화면 히어로 오른쪽: 실시간 순위와 "휴대폰 잠금화면 알림"을 10초마다 번갈아 보여 준다.
// 알림은 마이쿠키가 해 주는 일을 소개한다(heroNotes.js). 휴대폰 화면이 다시 나올 때마다 다음 세 가지로 넘어간다.
// 마우스를 올리거나 키보드로 들어오면 멈추고, 움직임 줄이기 설정이면 자동으로 넘기지 않는다
// 휴대폰 화면은 Phone.vue에 있다

const SWITCH_MS = 10000;
const TABS = [['rank', '실시간 순위'], ['phone', '마이쿠키 알림']];

const view = ref('rank');
// 휴대폰 화면이 나온 횟수. 나올 때마다 소개할 기능 세 가지를 바꾼다
const round = ref(0);
const notes = computed(() => buildNotes(round.value));
const show = next => { view.value = next; if (next === 'phone') round.value += 1; };
const hold = ref(false);
const calm = typeof window !== 'undefined' && !!window.matchMedia?.('(prefers-reduced-motion: reduce)').matches;

watch([view, hold], (_value, _old, onCleanup) => {
  if (hold.value || calm) return;
  const timer = setTimeout(() => show(view.value === 'rank' ? 'phone' : 'rank'), SWITCH_MS);
  onCleanup(() => clearTimeout(timer));
}, { immediate: true });

const stop = () => { hold.value = true; };
const go = () => { hold.value = false; };
// 키보드로 들어온 초점일 때만 멈춘다(마우스로 버튼을 누른 뒤에는 다시 자동으로 넘어간다)
const focusIn = e => { if (e.target.matches?.(':focus-visible')) stop(); };
</script>

<template>
  <!-- 안쪽 요소의 초점도 받아야 하므로 focusin, focusout으로 받는다 -->
  <div :class="['hsc', { hold }]" @mouseenter="stop" @mouseleave="go" @focusin="focusIn" @focusout="go">
    <div class="hsc-tabs" role="group" aria-label="오른쪽 화면 고르기">
      <button v-for="[key, label] in TABS" :key="key" type="button" :class="view === key ? 'on' : ''" :aria-pressed="view === key"
        @click="key !== view && show(key)">
        {{ label }}<i v-if="view === key && !calm" :key="`${view}${hold}`" class="hsc-bar" aria-hidden="true" />
      </button>
    </div>
    <div class="hsc-stage">
      <div :class="['hsc-pane', { on: view === 'rank' }]" :inert="view !== 'rank'"><HomeRank /></div>
      <div :class="['hsc-pane hsc-pane--phone', { on: view === 'phone' }]" :inert="view !== 'phone'">
        <Phone :notes="view === 'phone' ? notes : []" />
      </div>
    </div>
  </div>
</template>
