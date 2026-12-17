<script setup>
import { RouterLink } from 'vue-router';
import Act from './Act.vue';

// 목록의 한 줄: 이름과 설명, 오른쪽에 바로 시작 버튼들
// 메뉴 목록의 한 줄(class는 styles/hub-list.css)
defineProps({ r: { type: Object, required: true } });
</script>

<template>
  <div class="eh-row">
    <div class="eh-info">
      <!-- 이름을 누르면 문제집 화면(오답노트, 이어서 풀기)으로 간다. 줄에는 바로 푸는 버튼만 둔다 -->
      <RouterLink v-if="r.more" :to="r.more" class="eh-name">{{ r.title }}</RouterLink>
      <b v-else>{{ r.title }}</b>
      <small v-if="r.meta || r.score">{{ r.meta }}{{ r.meta && r.score ? ', ' : '' }}<span v-if="r.score" class="eh-score">{{ r.score }}</span></small>
    </div>
    <div class="eh-acts">
      <Act v-for="a in r.acts" :key="a.label" :a="a" />
    </div>
  </div>
</template>
