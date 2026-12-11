<script setup>
import { computed } from 'vue';
import { useRoute } from 'vue-router';
import Solo from './Solo.vue';
import Lobby from './Lobby.vue';
import Room from './Room.vue';
import './DuelPage.css';
import './DuelLobby.css';

// /duel 은 방 만들기, /duel/solo 는 혼자 풀기, /duel/:code 는 그 방에서 같은 문제를 풀고 점수를 겨루는 화면
const route = useRoute();
const code = computed(() => {
  const value = route.params.code;
  return typeof value === 'string' ? value : '';
});
</script>

<template>
  <Solo v-if="code.toLowerCase() === 'solo'" />
  <!-- 방이 바뀌면(재대결 등) key 로 Room 을 새로 만든다 -->
  <Room v-else-if="code" :key="code" :code="code.toUpperCase()" />
  <Lobby v-else />
</template>
