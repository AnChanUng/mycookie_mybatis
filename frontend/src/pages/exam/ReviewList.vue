<script setup>
import { computed, ref } from 'vue';
import ReviewCard from '../ReviewCard.vue';

const props = defineProps({
  studyBank: { type: String, default: undefined },
  items: { type: Array, required: true },
  sections: { type: Object, required: true },
  defaultFilter: { type: String, default: 'all' },
  marks: { type: Object, default: undefined },
});
const emit = defineEmits(['mark']);

const filter = ref(props.defaultFilter);
const wrongs = computed(() => props.items.filter(x => !x.ok));
const list = computed(() => (filter.value === 'wrong' ? wrongs.value : props.items));
</script>

<template>
  <div class="exam-filters">
    <button :class="`exam-btn sm ${filter === 'wrong' ? 'on' : ''}`" @click="filter = 'wrong'">오답 {{ wrongs.length }}</button>
    <button :class="`exam-btn sm ${filter === 'all' ? 'on' : ''}`" @click="filter = 'all'">전체 {{ items.length }}</button>
  </div>
  <div v-if="list.length === 0" class="empty"><div class="empty-icon">🎉</div>틀린 문제가 없습니다. 전부 정답입니다.</div>
  <div v-else class="exam-review">
    <ReviewCard
      v-for="it in list" :key="it.q.id"
      :study-bank="studyBank" :q="it.q" :a="it.a" :sections="sections" :marked="!!marks?.[it.q.id]?.on"
      @mark="emit('mark', $event)"
    />
  </div>
</template>
