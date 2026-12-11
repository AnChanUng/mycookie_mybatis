<script setup>
import { computed, ref } from 'vue';
import ReviewCard from '../ReviewCard.vue';

const props = defineProps({
  studyBank: { type: String, default: undefined },
  Q: { type: Array, required: true },
  ids: { type: Array, required: true },
  stats: { type: Object, required: true },
  sections: { type: Object, required: true },
  marks: { type: Object, default: undefined },
});
const emit = defineEmits(['mark']);

const filter = ref('all');
const tabs = computed(() => {
  const has = new Set(props.Q.filter(q => props.ids.includes(q.id)).map(q => q.sec)); // 문제가 있는 영역만 탭으로 낸다
  return [['all', '전체'], ...Object.entries(props.sections).filter(([k]) => has.has(k)).map(([k, v]) => [k, v.name])]
    .map(([k, t]) => ({ k, t, cnt: k === 'all' ? props.ids.length : props.ids.filter(id => props.Q.find(q => q.id === id).sec === k).length }));
});
const qs = computed(() => props.Q.filter(q => props.ids.includes(q.id) && (filter.value === 'all' || q.sec === filter.value))
  .sort((x, y) => props.stats[y.id].w - props.stats[x.id].w));
</script>

<template>
  <div v-if="!ids.length" class="empty"><div class="empty-icon">📋</div>아직 틀린 문제가 없습니다. 모의고사나 영역별 연습을 먼저 풀어보세요.</div>
  <template v-else>
    <div class="exam-filters">
      <button v-for="tab in tabs" :key="tab.k" :class="`exam-btn sm ${filter === tab.k ? 'on' : ''}`" @click="filter = tab.k">{{ tab.t }} {{ tab.cnt }}</button>
    </div>
    <div class="exam-review">
      <ReviewCard
        v-for="q in qs" :key="q.id"
        :study-bank="studyBank" :q="q" :sections="sections" :marked="!!marks?.[q.id]?.on"
        @mark="emit('mark', $event)"
      >
        <template #extra>
          <span class="exam-chip wrong">오답 {{ stats[q.id].w }}회</span><span class="exam-chip">{{ stats[q.id].last === 'r' ? '해결' : '미해결' }}</span>
        </template>
      </ReviewCard>
    </div>
  </template>
</template>
