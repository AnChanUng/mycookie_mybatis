<script setup>
defineProps({ item: { type: Object, required: true } });
</script>

<template>
  <a
    class="cert-tile" :href="item.href" target="_blank" rel="noopener noreferrer"
    :aria-label="`${item.name} 공식 접수 사이트 (새 탭에서 열림)`"
  >
    <span class="cert-tile-head">
      <span class="cert-tile-name">{{ item.name }}</span>
      <span class="cert-tile-go" aria-hidden="true">↗</span>
    </span>
    <span class="cert-tile-desc">{{ item.description }}</span>
    <span class="cert-tile-meta">
      <span class="cert-tile-provider">{{ item.provider }}</span>
      <span v-if="item.extra" class="cert-tile-extra">입문</span>
    </span>
  </a>
</template>
