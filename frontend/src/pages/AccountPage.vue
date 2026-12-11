<script setup>
import { computed, onUnmounted, ref } from 'vue';
import { useRoute } from 'vue-router';
import { account, onAccountChange } from '../sync';
import AccountDashboard from './AccountDashboard.vue';
import './AccountPage.css';

const snapshot = () => (account() ? `${account().token}:${account().nickname}` : '');

// 로그인, 로그아웃, 닉네임 변경, 다른 탭의 계정 변경을 따라간다(useSyncExternalStore 자리)
const snap = ref(snapshot());
onUnmounted(onAccountChange(() => { snap.value = snapshot(); }));
const route = useRoute();
const user = computed(() => (snap.value ? account() : null));
const openForgot = computed(() => route.query.forgot === '1');
// 비밀번호를 바꾸면 토큰만 새로 받으므로 계정이 같으면 화면 상태(안내 문구)를 유지한다
const dashboardKey = computed(() => `${user.value ? user.value.id : ''}:${openForgot.value}`);
</script>

<template>
  <AccountDashboard :key="dashboardKey" :user="user" :open-forgot="openForgot" />
</template>
