<script setup>
import { computed } from 'vue';
import { renderMarkdown } from '../markdown';

// 마크다운 글을 그린다.
//   <Markdown :source="text" />          문단, 목록, 표, 코드 블록까지 (바깥은 <div>)
//   <Markdown :source="text" inline />   한 줄 안의 글자 꾸밈만 (바깥은 <span>)
// class는 이 컴포넌트에 주면 바깥 태그에 붙는다
const props = defineProps({
  source: { type: String, default: '' },
  inline: { type: Boolean, default: false },
  // 표, 취소선, 주소 자동 링크(GFM). 이 문법 없이 그릴 곳은 :gfm="false"
  gfm: { type: Boolean, default: true },
  // 글 안의 HTML 태그를 버린다
  skipHtml: { type: Boolean, default: false },
});

const html = computed(() => renderMarkdown(props.source, { inline: props.inline, gfm: props.gfm, skipHtml: props.skipHtml }));
</script>

<template>
  <!-- eslint-disable vue/no-v-html -- renderMarkdown이 DOMPurify로 정리한 HTML만 넣는다 -->
  <span v-if="inline" v-html="html" />
  <div v-else v-html="html" />
</template>
