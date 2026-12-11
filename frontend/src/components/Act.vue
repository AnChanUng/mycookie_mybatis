<script setup>
import { computed } from 'vue';
import { RouterLink } from 'vue-router';

// 줄 오른쪽의 버튼 하나: 누를 수 없는 표시(look: 'off'), 바깥 주소(href, 새 탭), 사이트 안 주소(to)
// Vue: 원본 HubList.jsx 안에 있던 컴포넌트를 따로 뺐다(class는 styles/hub-list.css)
const props = defineProps({ a: { type: Object, required: true } });
const cls = computed(() => `eh-btn${props.a.look ? ` ${props.a.look}` : ''}`);
</script>

<template>
  <span v-if="a.look === 'off'" :class="cls">{{ a.label }}<small v-if="a.small">{{ a.small }}</small></span>
  <a v-else-if="a.href" :class="cls" :href="a.href" target="_blank" rel="noopener noreferrer" :title="a.title" :aria-label="`${a.title || a.label} (새 탭에서 열림)`">{{ a.label }}<small v-if="a.small">{{ a.small }}</small> ↗</a>
  <RouterLink v-else :class="cls" :to="a.to" :title="a.title">{{ a.label }}<small v-if="a.small">{{ a.small }}</small></RouterLink>
</template>
