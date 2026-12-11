<script setup>
import Row from './Row.vue';
import '../styles/hub-list.css';

/**
 * 한 묶음. grid면 넓은 화면에서 두 칸으로 촘촘하게 보여 준다
 * rows: [{ key, title, meta, score, acts: [{ label, to | href, small, look: 'line'|'done'|'off' }], more: 주소 }]
 */
// Vue: 원본 HubList.jsx의 HubSection(Hub.jsx의 같은 이름 컴포넌트가 아니다)
defineProps({
  title: { type: String, default: '' },
  note: { type: String, default: '' },
  rows: { type: Array, required: true },
  grid: { type: Boolean, default: false },
});
</script>

<template>
  <section v-if="rows.length" :aria-label="title">
    <div class="eh-group"><h2>{{ title }}</h2><span v-if="note">{{ note }}</span></div>
    <div class="eh-list">
      <div v-if="grid" class="eh-grid"><Row v-for="r in rows" :key="r.key || r.title" :r="r" /></div>
      <template v-else><Row v-for="r in rows" :key="r.key || r.title" :r="r" /></template>
    </div>
  </section>
</template>
