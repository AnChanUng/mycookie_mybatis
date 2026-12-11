<script setup>
import { onMounted, onUnmounted, ref, useTemplateRef } from 'vue';
import SearchIcon from './SearchIcon.vue';
import SearchPanel from './SearchPanel.vue';
import './HeaderSearch.css';

// 머리말 오른쪽 돋보기. 누르거나 '/', Ctrl+K(맥은 Cmd+K)를 누르면 화면 위에 검색창이 뜨고,
// 입력하면 서버 검색(GET /api/v1/search)으로 종류마다 앞의 몇 건을 바로 보여 준다. 전체는 검색 화면(/search)에서 본다.
// 서버를 쓸 수 없으면 검색 화면으로 보낸다(그 화면은 브라우저 검색으로 대신한다)
const isTyping = el => el && (el.isContentEditable || ['INPUT', 'TEXTAREA', 'SELECT'].includes(el.tagName));

const open = ref(false);
const buttonRef = useTemplateRef('buttonRef');
const close = () => {
  open.value = false;
  buttonRef.value?.focus();
};

const onKey = e => {
  const combo = (e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'k';
  if (combo || (e.key === '/' && !isTyping(e.target))) {
    e.preventDefault();
    open.value = true;
  }
};
onMounted(() => window.addEventListener('keydown', onKey));
onUnmounted(() => window.removeEventListener('keydown', onKey));
</script>

<template>
  <button ref="buttonRef" type="button" :class="['hsearch-btn', { on: open }]" aria-label="검색 (단축키 /)" title="검색 (/ 또는 Ctrl+K)"
    aria-haspopup="dialog" :aria-expanded="open" @click="open = true">
    <SearchIcon />
  </button>
  <SearchPanel v-if="open" @close="close" />
</template>
