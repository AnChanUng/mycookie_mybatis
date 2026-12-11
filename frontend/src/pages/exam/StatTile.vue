<script setup>
defineProps({
  k: { type: String, default: '' },
  v: { type: [Number, String], default: undefined },
  of: { type: Number, default: undefined },
  unit: { type: String, default: undefined },
});
</script>

<template>
  <div class="exam-stat">
    <div class="k">{{ k }}</div>
    <div class="v">{{ v }}<small>{{ of !== undefined ? ` / ${of}` : unit }}</small></div>
  </div>
</template>
