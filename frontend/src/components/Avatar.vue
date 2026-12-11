<script setup>
import { computed } from 'vue';
import '../styles/profile-frames.css';

// 채팅 창 두 곳(전체 채팅 · 1:1 대화)이 함께 쓰는 작은 부품
// look: 프로필 꾸미기에서 고른 { avatar, frame }. 없으면 지금처럼 닉네임 첫 글자
const props = defineProps({
  name: { type: String, default: undefined },
  online: { type: Boolean, default: false },
  small: { type: Boolean, default: false },
  look: { type: Object, default: null },
});

// 닉네임마다 늘 같은 색을 준다
function hue(name = '') {
  let h = 0;
  for (const ch of name) h = (h * 31 + ch.codePointAt(0)) % 360;
  return h;
}

const initial = computed(() => [...(props.name || '?').trim()][0] || '?');
const frame = computed(() => (props.look?.frame && props.look.frame !== 'none'
  ? ` frame-${props.look.frame}${props.small ? ' pf-small' : ''}` : ''));
</script>

<template>
  <span :class="`chat-avatar${small ? ' small' : ''}${look?.avatar ? ' emoji' : ''}${frame}`" :style="{ '--avatar-hue': hue(name) }" aria-hidden="true">
    {{ look?.avatar || initial.toUpperCase() }}
    <i v-if="online" class="chat-online-dot" />
  </span>
</template>
