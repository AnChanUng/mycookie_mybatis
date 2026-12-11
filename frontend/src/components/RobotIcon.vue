<script setup>
defineProps({ size: { type: Number, default: undefined } });
</script>

<template>
  <svg class="cookie-help-robot" :width="size" :height="size" viewBox="0 0 40 40" aria-hidden="true" focusable="false">
    <path d="M20 12V7" stroke="currentColor" stroke-width="2" stroke-linecap="round" />
    <circle cx="20" cy="6" r="2.7" class="cookie-help-robot-accent" />
    <rect x="4" y="18" width="32" height="11" rx="5.5" class="cookie-help-robot-accent" />
    <rect x="7" y="11" width="26" height="23" rx="9.5" class="cookie-help-robot-face" />
    <circle cx="15.5" cy="21" r="1.9" fill="currentColor" />
    <circle cx="24.5" cy="21" r="1.9" fill="currentColor" />
    <ellipse cx="12.5" cy="26" rx="2.2" ry="1.25" class="cookie-help-robot-cheek" />
    <ellipse cx="27.5" cy="26" rx="2.2" ry="1.25" class="cookie-help-robot-cheek" />
    <path d="M17.5 25.5a2.5 2.5 0 0 0 5 0" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" />
  </svg>
</template>
