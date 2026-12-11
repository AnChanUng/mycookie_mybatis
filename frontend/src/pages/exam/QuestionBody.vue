<script setup>
import Code from '../../components/Code.vue';
import Rich from './Rich.vue';

defineProps({
  q: { type: Object, required: true },
  className: { type: String, default: 'exam-qtext' },
});
</script>

<template>
  <div v-if="q.ctx" class="exam-ctx"><Rich :text="q.ctx" /></div>
  <Code v-if="q.code" :code="q.code" />
  <p :class="className"><Rich :text="q.q" /></p>
</template>
