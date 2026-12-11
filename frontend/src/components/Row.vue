<script setup>
import { RouterLink } from 'vue-router';
import Act from './Act.vue';

// 목록의 한 줄: 이름과 설명, 오른쪽에 바로 시작 버튼들
// Vue: 원본 HubList.jsx 안에 있던 컴포넌트를 따로 뺐다(class는 styles/hub-list.css)
defineProps({ r: { type: Object, required: true } });
</script>

<template>
  <div class="eh-row">
    <div class="eh-info">
      <!-- 휴대폰에서는 영역, 오답 링크를 숨기므로 이름을 눌러도 문제집 화면으로 간다 -->
      <RouterLink v-if="r.more" :to="r.more" class="eh-name">{{ r.title }}</RouterLink>
      <b v-else>{{ r.title }}</b>
      <small v-if="r.meta || r.score">{{ r.meta }}{{ r.meta && r.score ? ', ' : '' }}<span v-if="r.score" class="eh-score">{{ r.score }}</span></small>
    </div>
    <div class="eh-acts">
      <Act v-for="a in r.acts" :key="a.label" :a="a" />
      <RouterLink v-if="r.more" :to="r.more" class="eh-more">영역, 오답 ›</RouterLink>
    </div>
  </div>
</template>
