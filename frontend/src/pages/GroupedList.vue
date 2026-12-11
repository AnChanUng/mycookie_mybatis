<script setup>
import { computed } from 'vue';
import { newsDateGroup } from '../newsFormat';
import ArticleRow from './ArticleRow.vue';

// 날짜 묶음(오늘 · 어제 · 최근 7일 …)마다 제목을 달아 보여 준다.
// rowProps(item) 은 { saved, read } 를 돌려주고, 원본에서 같이 넘기던 onOpen · onToggleSave 는 open · toggle-save 이벤트로 올린다
const props = defineProps({ items: { type: Array, required: true }, now: Number, rowProps: { type: Function, required: true } });
const emit = defineEmits(['open', 'toggle-save']);
const groups = computed(() => {
  const list = [];
  for (const item of props.items) {
    const label = newsDateGroup(item.publishedAt, props.now);
    if (list.at(-1)?.label === label) list.at(-1).items.push(item);
    else list.push({ label, items: [item] });
  }
  return list;
});
</script>

<template>
  <section v-for="g in groups" :key="g.label" class="tb-group" :aria-label="g.label">
    <h2 class="tb-group-title">{{ g.label }}<span>{{ g.items.length }}</span></h2>
    <ul class="tb-list">
      <ArticleRow v-for="item in g.items" :key="item.url" :item="item" :now="now" v-bind="rowProps(item)"
        @open="emit('open', $event)" @toggle-save="emit('toggle-save', $event)" />
    </ul>
  </section>
</template>
