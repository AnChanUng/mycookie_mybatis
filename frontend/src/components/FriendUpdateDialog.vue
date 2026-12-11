<script setup>
import { onBeforeUnmount, onMounted, useId, useTemplateRef } from 'vue';
import FriendUpdate from './FriendUpdate.vue';
import './FriendUpdateDialog.css';

const emit = defineEmits(['close']);
const dialog = useTemplateRef('dialog');
const titleId = useId();

onMounted(() => dialog.value.showModal());
// 요소가 지워지기 전에 닫는다
onBeforeUnmount(() => dialog.value?.close());

// 부모가 대화상자를 지우기 전에 먼저 닫아야 브라우저가 연 버튼으로 초점을 돌려준다
function dismiss() {
  dialog.value?.close();
  emit('close');
}
</script>

<template>
  <dialog ref="dialog" class="friend-update-dialog" :aria-labelledby="titleId" @cancel.prevent="dismiss">
    <header class="friend-update-header">
      <h2 :id="titleId">친구에게 근황 전하기</h2>
      <button type="button" class="ds-btn ds-btn--ghost ds-btn--sm" @click="dismiss">닫기</button>
    </header>
    <FriendUpdate />
  </dialog>
</template>
