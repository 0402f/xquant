<template>
  <span class="brand-logo">
    <svg :width="size" :height="size" viewBox="0 0 32 32" aria-hidden="true" class="brand-svg">
      <defs>
        <linearGradient :id="gradId" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0%" stop-color="#166534" />
          <stop offset="100%" stop-color="#0f3d24" />
        </linearGradient>
      </defs>
      <rect width="32" height="32" rx="9" :fill="`url(#${gradId})`" />
      <path d="M5 22.5 L12 11.5 L16.5 17 L21 7.5 L27 22.5" fill="none" stroke="#fff"
        stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round" />
      <circle cx="24.2" cy="5.4" r="1.8" fill="#fbbf24" />
    </svg>
    <span class="brand-text" :style="{ fontSize, color }">{{ text }}</span>
  </span>
</template>

<script setup>
import { useId } from 'vue'

defineProps({
  size: { type: Number, default: 30 },
  text: { type: String, default: 'Ridge' },
  fontSize: { type: String, default: '18px' },
  color: { type: String, default: 'inherit' }
})

const gradId = `ridge-grad-${useId().replace(/[^a-zA-Z0-9_-]/g, '')}`
</script>

<style scoped>
.brand-logo {
  display: inline-flex;
  align-items: center;
  gap: 10px;
}

.brand-svg {
  flex-shrink: 0;
}

.brand-text {
  font-weight: 800;
  letter-spacing: 0.5px;
  line-height: 1;
}
</style>
