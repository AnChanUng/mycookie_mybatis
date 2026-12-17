<script setup>
import { computed, ref, useId, useTemplateRef, watch } from 'vue';
import { renderMarkdown } from '../markdown';

const props = defineProps({ turn: { type: Object, required: true } });

const expanded = ref(null);
const id = useId();
const body = useTemplateRef('body');
const sources = computed(() => (props.turn.grounded ? props.turn.sources ?? [] : []));
const selected = computed(() => sources.value.find(source => source.n === expanded.value));

// Only a verified, line-final citation is presentation markup. Code and links are literal.
// 정리된 HTML을 DOM으로 읽어 링크와 코드 블록을 같은 규칙으로 고친다
function citationMarkers(root, list) {
  const doc = root.ownerDocument;
  const numbers = new Set(list.map(source => source.n));
  function marker(number) {
    const source = list.find(item => item.n === Number(number));
    const label = list.indexOf(source) + 1;
    const button = doc.createElement('button');
    button.setAttribute('type', 'button');
    button.className = 'cookie-citation';
    button.dataset.n = String(source.n);
    button.setAttribute('aria-label', `출처 ${label}, ${source.title} 인용문`);
    button.setAttribute('aria-expanded', 'false');
    button.setAttribute('aria-controls', id);
    button.textContent = String(label);
    return button;
  }
  function visit(parent) {
    if (['PRE', 'CODE', 'A'].includes(parent.nodeName)) return;
    for (const child of [...parent.childNodes]) {
      if (child.nodeType !== 3) {
        if (child.nodeType === 1) visit(child);
        continue;
      }
      const value = child.nodeValue;
      const next = child.nextSibling;
      const parts = [];
      let start = 0;
      for (const match of value.matchAll(/[ \t]+\[([1-9]\d?)\](\.?)(?=\n|$)/g)) {
        const end = match.index + match[0].length;
        if (!numbers.has(Number(match[1]))) continue;
        if (end === value.length && next && next.nodeName !== 'BR') continue;
        parts.push(doc.createTextNode(value.slice(start, match.index) + match[2]));
        if (list.length > 1) parts.push(marker(match[1]));
        start = end;
      }
      if (!parts.length) continue;
      parts.push(doc.createTextNode(value.slice(start)));
      child.replaceWith(...parts);
    }
  }
  visit(root);
}

// 답변 본문: 글 안의 HTML은 버리고(skipHtml), 링크는 글자만 남기고(<span>), 이미지는 지우고, 인용 번호 버튼을 끼워 넣는다
const html = computed(() => {
  const clean = renderMarkdown(props.turn.answer, { gfm: false, skipHtml: true });
  if (!clean || typeof DOMParser === 'undefined') return clean;
  // DOMParser로 읽은 문서는 화면과 떨어져 있어 이미지를 받아 오거나 스크립트를 돌리지 않는다
  const doc = new DOMParser().parseFromString(`<body>${clean}</body>`, 'text/html');
  const root = doc.body;
  if (sources.value.length) citationMarkers(root, sources.value);
  root.querySelectorAll('img').forEach(node => node.remove());
  root.querySelectorAll('a').forEach(link => {
    const span = doc.createElement('span');
    span.append(...link.childNodes);
    link.replaceWith(span);
  });
  return root.innerHTML;
});

// 인용 번호 버튼은 v-html 안에 있어 누름을 바깥에서 받아 처리한다
function onClick(event) {
  const button = event.target.closest?.('button.cookie-citation');
  if (!button || !body.value?.contains(button)) return;
  const n = Number(button.dataset.n);
  expanded.value = expanded.value === n ? null : n;
}

// 펼침 상태는 본문을 다시 그리지 않고 속성만 바꾼다(다시 그리면 누른 버튼의 초점이 사라진다)
watch([html, expanded], () => {
  body.value?.querySelectorAll('button.cookie-citation').forEach(button => {
    button.setAttribute('aria-expanded', String(Number(button.dataset.n) === expanded.value));
  });
}, { flush: 'post' });
</script>

<template>
  <div class="cookie-answer">
    <!-- eslint-disable-next-line vue/no-v-html -- renderMarkdown이 DOMPurify로 정리한 HTML을 고친 것만 넣는다 -->
    <div ref="body" class="cookie-answer-body" @click="onClick" v-html="html" />
    <!-- 사이트 자료로 확인하지 못한 개념 설명은 그렇다고 알린다 -->
    <small v-if="turn.status === 'ANSWERED' && !turn.grounded">사이트 자료에서 출처를 찾지 못한 일반 설명이에요.</small>
    <div v-if="sources.length > 0" class="cookie-sources">
      <small>출처</small>
      <ul>
        <li v-for="(source, index) in sources" :key="source.n">
          <a :href="source.url">{{ sources.length > 1 ? `${index + 1}. ` : '' }}{{ source.title }}</a>
        </li>
      </ul>
      <div v-if="sources.length > 1" :id="id" :hidden="!selected">
        <blockquote v-if="selected">{{ selected.excerpt }}</blockquote>
      </div>
    </div>
  </div>
</template>
