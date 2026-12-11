<script setup>
import { onMounted, onUnmounted, ref } from 'vue';
import { RouterLink } from 'vue-router';
import api from '../api';
import { usePageMeta } from '../seo';
import './ConceptPage.css';

// slug가 바뀌면 부모가 :key로 이 화면을 다시 만든다. 그래서 slug는 만들 때 한 번만 읽는다
const props = defineProps({ slug: { type: String, required: true } });

const data = ref(null);
const error = ref('');

let stale = false;
onMounted(() => {
  api.get(`/concepts/${encodeURIComponent(props.slug)}`)
    .then(({ data: body }) => { if (!stale) data.value = body; })
    .catch(e => {
      if (stale) return;
      error.value = e?.response?.status === 404
        ? (e.response.data?.error || '찾는 개념 설명이 없어요.')
        : '개념 설명을 불러오지 못했어요. 잠시 뒤 다시 열어 주세요.';
    });
});
onUnmounted(() => { stale = true; });

usePageMeta(() => ({ title: data.value?.term ? `${data.value.term} | 개념 정리` : undefined, description: data.value?.summary || undefined }));
</script>

<template>
  <div v-if="error" class="concept-page fade-in"><p role="alert">{{ error }}</p><RouterLink class="exam-btn sm" to="/">첫 화면으로</RouterLink></div>
  <div v-else-if="!data" class="concept-page fade-in"><p role="status">개념 설명을 불러오는 중…</p></div>

  <article v-else class="concept-page fade-in">
    <header class="page-header">
      <p class="concept-kicker">학습 메일 개념 정리</p>
      <h1>{{ data.term }}</h1>
    </header>

    <section class="concept-card concept-summary" aria-labelledby="concept-summary">
      <h2 id="concept-summary">한 줄 정리</h2>
      <p>{{ data.summary }}</p>
    </section>

    <section class="concept-card" aria-labelledby="concept-body">
      <h2 id="concept-body">자세히 알아보기</h2>
      <p v-for="(paragraph, i) in data.body" :key="i">{{ paragraph }}</p>
    </section>

    <section class="concept-card" aria-labelledby="concept-deeper">
      <h2 id="concept-deeper">심화 학습 질문</h2>
      <p class="concept-hint">답을 바로 찾기 전에 먼저 내 말로 설명해 보고, 아래 공식 문서로 확인해 보세요.</p>
      <ol class="concept-list">
        <li v-for="(question, i) in data.deeper" :key="i">{{ question }}</li>
      </ol>
    </section>

    <section class="concept-card" aria-labelledby="concept-sources">
      <h2 id="concept-sources">근거가 되는 공식 문서</h2>
      <ul class="concept-list">
        <li v-for="source in data.sources" :key="source.url">
          <a :href="source.url" target="_blank" rel="noopener noreferrer">{{ source.title }}</a>
        </li>
      </ul>
    </section>

    <section v-if="data.sets?.length > 0" class="concept-card" aria-labelledby="concept-sets">
      <h2 id="concept-sets">이 개념이 나온 문제</h2>
      <ul class="concept-list">
        <li v-for="set in data.sets" :key="set.day">
          <RouterLink :to="`/daily/${set.day}`">#{{ set.day }} {{ set.theme }}, {{ set.title }}</RouterLink>
          <span class="concept-muted"> (같은 주제 5문제 풀기)</span>
        </li>
      </ul>
    </section>

    <section v-if="data.related?.length > 0" class="concept-card" aria-labelledby="concept-related">
      <h2 id="concept-related">함께 보면 좋은 개념</h2>
      <div class="concept-chips">
        <RouterLink v-for="item in data.related" :key="item.slug" class="concept-chip" :to="`/concepts/${item.slug}`">{{ item.term }}</RouterLink>
      </div>
    </section>
  </article>
</template>
