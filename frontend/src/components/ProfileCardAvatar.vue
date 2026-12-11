<script setup>
import { computed } from 'vue';
import { SHOP_AVATAR_RARITY, rarityClass } from '../data/profileOptions';
import { frameOf, initialOf } from '../profileLook';
import '../styles/profile-frames.css';

// 대표 아이콘(고른 이모지 또는 닉네임 첫 글자)과 테두리. 카드, 내 계정 왼쪽 영역이 같이 쓴다.
// 원본은 ProfileCard.jsx 가 이름으로 내보내던 ProfileAvatar 다. components/ProfileAvatar.vue(다른 컴포넌트)와 이름이 겹쳐 파일 이름만 바꿨다
const props = defineProps({
  user: { type: Object, default: null },
  profile: { type: Object, default: null },
  className: { type: String, default: '' },
});
const frame = computed(() => frameOf(props.profile));
const rarity = computed(() => rarityClass(SHOP_AVATAR_RARITY[props.profile?.avatar]));
</script>

<template>
  <span :class="`profile-avatar${profile?.avatar ? ' emoji' : ''}${frame ? ` frame-${frame}` : ''}${rarity ? ` avatar-${rarity}` : ''}${className ? ` ${className}` : ''}`" aria-hidden="true">{{ profile?.avatar || initialOf(user) }}</span>
</template>
