<script setup>
import { KINDS } from './examUtil';

defineProps({
  kind: { type: String, default: undefined },
});
</script>

<template>
  <span v-if="KINDS[kind]" :class="`exam-kind ${kind}`">{{ KINDS[kind] }}</span>
</template>
