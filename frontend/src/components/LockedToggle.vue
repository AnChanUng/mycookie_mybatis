<script setup>
// 프로필 꾸미기에서 잠긴 테마, 테두리를 펼치고 접는 버튼(ProfileEditor 안에서만 쓴다)
defineProps({
  count: { type: Number, default: 0 },
  shown: { type: Boolean, default: false },
  noun: { type: String, required: true },
});
defineEmits(['toggle']);
</script>

<template>
  <button v-if="count" type="button" class="profile-locked-toggle" :aria-expanded="shown" @click="$emit('toggle')">
    {{ shown ? `잠긴 ${noun} 접기` : `잠긴 ${noun} ${count}개 보기` }}
  </button>
</template>
