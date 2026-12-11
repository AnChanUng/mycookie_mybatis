<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue';
import { explanationFor } from '../data/explanationLookup';
import { detailFor, loadMoreDetails, moreDetailsLoaded } from '../data/questionDetails';
import DetailedExplanation from './DetailedExplanation.vue';

const props = defineProps({
  q: { type: Object, required: true },
});

// 기업별 문제집 해설은 처음 펼칠 때 불러온다. 다 오면 다시 그려 보기별 이유를 보여 준다
const loaded = ref(moreDetailsLoaded());
// 그리는 사이에 다른 문항이 먼저 다 불러왔어도 여기서 한 번 더 그리도록 늘 기다린다(이미 불러왔으면 바로 끝난다)
let alive = true;
onMounted(() => {
  loadMoreDetails().then(() => { if (alive) loaded.value = true; }).catch(() => {});
});
onUnmounted(() => { alive = false; });

const story = computed(() => explanationFor(props.q));
// detailFor 는 반응형 값이 아니라서, 불러오기가 끝났다는 표시(loaded)를 읽어 두어 다시 계산되게 한다
const rich = computed(() => { void loaded.value; return detailFor(props.q); });
</script>

<template>
  <DetailedExplanation v-if="rich" :q="q" :detail="rich" :story="story || ''" />
  <section v-else-if="story" class="exam-explanation" aria-label="문항별 상세 해설">
    <h4>풀이 과정, 헷갈리기 쉬운 점</h4>
    <p v-for="(paragraph, i) in story.split('\n\n')" :key="i">{{ paragraph }}</p>
  </section>
</template>
