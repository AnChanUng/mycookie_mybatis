<script setup>
import { computed } from 'vue';
import Markdown from './Markdown.vue';

const props = defineProps({
  entry: { type: Object, required: true },
});

// 원본은 react-markdown(remark-gfm, rehype-raw, rehype-sanitize)으로 그렸다. Markdown.vue 가 같은 일을 한다
const markdown = computed(() => (props.entry.answerMarkdown || '').replace(/<\/br\s*>/gi, '<br>'));
</script>

<template>
  <div class="notes-answer">
    <h4>
      <template v-if="entry.answerLabel">{{ entry.answerLabel }}</template>
      <template v-else>
        <template v-if="entry.revised">보완 답변</template><template v-if="entry.revised && entry.sourceUrl">, </template><a
          v-if="entry.sourceUrl" class="notes-original" :href="entry.sourceUrl" target="_blank" rel="noreferrer" title="원문으로 이동 (새 탭)"
        >{{ entry.revised ? '원문' : '원문 답변' }}</a><template v-else-if="!entry.revised">핵심 답변</template>
      </template>
    </h4>
    <Markdown v-if="entry.answerMarkdown" class="notes-markdown" :source="markdown" />
    <p v-else>{{ entry.answer }}</p>
    <div v-if="entry.references?.length" class="notes-answer-references">
      <strong>참고 자료</strong>
      <ul>
        <li v-for="item in entry.references" :key="item.url"><a :href="item.url" target="_blank" rel="noreferrer">{{ item.title }} ↗</a></li>
      </ul>
    </div>
  </div>
</template>
