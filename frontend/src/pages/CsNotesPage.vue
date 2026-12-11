<script setup>
import { computed, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { account } from '../sync';
import { useAccountToken } from '../hooks/useAccountToken';
import NotesWorkspace from './NotesWorkspace.vue';

const token = useAccountToken();
const route = useRoute();
const router = useRouter();
// 이 화면의 주소. 다른 화면으로 떠나는 중에 바뀐 #을 이 화면 것으로 읽지 않게 한다
const path = route.path;
// 예전 웹노트 주소(#web-…)는 웹 필수지식 화면으로 보낸다(원본의 <Navigate replace>)
const movedToWeb = computed(() => route.path === path && route.hash.startsWith('#web-'));
watch(movedToWeb, moved => { if (moved) router.replace(`/web-essentials${route.hash}`); }, { immediate: true });
// 계정이 바뀌면 key로 기록 화면을 새로 만든다
const user = computed(() => (token.value ? account() : null));
</script>

<template>
  <NotesWorkspace v-if="!movedToWeb" :key="token" :user="user" />
</template>
