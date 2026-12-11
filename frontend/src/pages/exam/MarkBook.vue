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
    .map(([k, t]) => ({ k, t, cnt: k === 'all' ? props.ids.length : props.ids.filter(id => props.Q.find(q => q.id === id).sec === k).length }))
    .filter(tab => tab.k === 'all' || tab.cnt);
});
const qs = computed(() => props.Q.filter(q => props.ids.includes(q.id) && (filter.value === 'all' || q.sec === filter.value))
  .sort((x, y) => (props.marks[y.id]?.at || 0) - (props.marks[x.id]?.at || 0)));
</script>

<template>
  <div v-if="!ids.length" class="empty"><div class="empty-icon">☆</div>아직 북마크한 문제가 없습니다. 문제를 풀다가 ☆ 버튼을 눌러 표시해 두세요.</div>
  <template v-else>
    <div class="exam-filters">
      <button v-for="tab in tabs" :key="tab.k" :class="`exam-btn sm ${filter === tab.k ? 'on' : ''}`" @click="filter = tab.k">{{ tab.t }} {{ tab.cnt }}</button>
    </div>
    <div class="exam-review">
      <ReviewCard
        v-for="q in qs" :key="q.id"
        :study-bank="studyBank" :q="q" :sections="sections" marked
        @mark="emit('mark', $event)"
      >
        <template #extra>
          <span v-if="stats[q.id]" :class="`exam-chip ${stats[q.id].last === 'w' ? 'wrong' : ''}`">{{ stats[q.id].last === 'w' ? `최근 오답, 지금까지 ${stats[q.id].w}번 틀림` : '최근 정답' }}</span>
          <span v-else class="exam-chip">아직 안 푼 문제</span>
        </template>
      </ReviewCard>
    </div>
  </template>
</template>
