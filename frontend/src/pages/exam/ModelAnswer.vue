<script setup>
defineProps({
  q: { type: Object, required: true },
});
</script>

<template>
  <div class="exam-model">
    <div class="lab">모범답안</div>
    <div class="ans">{{ q.ans }}</div>
    <template v-if="q.pts">
      <div class="lab">채점 포인트</div>
      <ul><li v-for="p in q.pts" :key="p">{{ p }}</li></ul>
    </template>
  </div>
</template>
