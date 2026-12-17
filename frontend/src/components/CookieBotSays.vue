<script setup>
import RobotIcon from './RobotIcon.vue';

// 도우미 말풍선: 왼쪽 프로필, 위에 이름, 옆에 시간("오전 10:02")
defineProps({ time: { type: String, default: '' } });
</script>

<template>
  <div class="cookie-bot">
    <span class="cookie-avatar" aria-hidden="true"><RobotIcon :size="22" /></span>
    <div class="cookie-bot-body">
      <span class="cookie-bot-name">쿠키 도우미</span>
      <div class="cookie-row"><slot /><time v-if="time" class="cookie-time">{{ time }}</time></div>
    </div>
  </div>
</template>
