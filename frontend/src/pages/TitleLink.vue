<script setup>
// 원문 링크. 누르면(가운데 버튼 포함) 읽은 글로 표시한다.
// 원본의 className prop 은 Vue 에서 class 속성이 <a> 에 그대로 붙으므로 따로 받지 않는다. onOpen 은 open 이벤트
defineProps({ item: { type: Object, required: true } });
const emit = defineEmits(['open']);
</script>

<template>
  <a :href="item.url" target="_blank" rel="noopener noreferrer"
    @click="emit('open', item)" @auxclick="e => { if (e.button === 1) emit('open', item); }">{{ item.title }}<span class="sr-only"> (새 탭에서 열림)</span></a>
</template>
