<script setup>
import { onBeforeUnmount, onMounted, useTemplateRef } from 'vue';

// 확인 문제 창. 열리면 뒤 화면이 스크롤되지 않게 막고, 닫히면 열었던 버튼으로 초점을 돌려준다
// Vue: 원본 TodayCs.jsx 안에 있던 컴포넌트를 따로 뺐다. children은 기본 슬롯, onClose는 close 이벤트,
// trigger는 창을 연 버튼 요소(부모의 템플릿 ref가 풀려서 넘어온다)
const props = defineProps({
  id: { type: String, required: true },
  fact: { type: Object, required: true },
  date: { type: String, default: '' },
  trigger: { type: Object, default: null },
});
const emit = defineEmits(['close']);

const dialog = useTemplateRef('dialog');
let opener = null;
let overflow;
onMounted(() => {
  opener = props.trigger;
  const body = document.body;
  overflow = body?.style.overflow;
  dialog.value?.showModal();
  if (body) body.style.overflow = 'hidden';
});
onBeforeUnmount(() => {
  const body = document.body;
  dialog.value?.close();
  if (body) body.style.overflow = overflow;
  opener?.focus();
});
</script>

<template>
  <dialog :id="id" ref="dialog" class="today-cs-dialog" :aria-labelledby="`${id}-title`" :aria-describedby="`${id}-summary`"
    @cancel.prevent="emit('close')" @click.self="emit('close')">
    <div class="today-cs-dialog-inner">
      <header class="today-cs-dialog-header">
        <div><span class="today-cs-date">{{ date }} 오늘의 CS</span><h2 :id="`${id}-title`">오늘 배운 내용 확인하기</h2></div>
        <button type="button" class="exam-btn sm" aria-label="확인 문제 닫기" @click="emit('close')">✕ 닫기</button>
      </header>
      <h3>{{ fact.t }}</h3><p :id="`${id}-summary`" class="today-cs-dialog-summary">{{ fact.s }}</p>
      <slot />
    </div>
  </dialog>
</template>
