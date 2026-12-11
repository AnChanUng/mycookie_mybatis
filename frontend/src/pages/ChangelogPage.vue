<script setup>
import { CHANGELOG } from '../data/changelog';
import './InfoPages.css';
// 공개 패치노트. 연 · 월별로 무엇이 바뀌었는지 보여 준다
</script>

<template>
  <article class="info-page">
    <header class="info-hero">
      <p class="info-eyebrow">Patch Notes</p>
      <h1>패치노트</h1>
      <p>나의쿠키가 언제 무엇을 바꿨는지 모았어요.</p>
    </header>
    <section v-for="y in CHANGELOG" :key="y.year" class="changelog-year" :aria-labelledby="`year-${y.year}`">
      <h2 :id="`year-${y.year}`">{{ y.year }}년</h2>
      <ol class="changelog-months">
        <li v-for="(m, i) in y.months" :key="`${m.month}-${m.version || i}`" class="changelog-month">
          <div class="changelog-when">{{ m.month }}월</div>
          <div class="changelog-body">
            <h3><span v-if="m.version" class="changelog-version">v{{ m.version }}</span>{{ m.title }}</h3>
            <ul><li v-for="(it, j) in m.items" :key="j">{{ it }}</li></ul>
          </div>
        </li>
      </ol>
    </section>
  </article>
</template>
