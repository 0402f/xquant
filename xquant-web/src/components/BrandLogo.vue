<template>
  <span class="brand-logo">
    <svg class="brand-mark" :width="markWidth" :height="markHeight" viewBox="0 0 36 13" aria-hidden="true">
      <path class="brand-mark-path" pathLength="60"
        d="M1 11.5 L9 2 L14 7.5 L19 0.8 L24.5 11.5 L28.5 5 L35 11.5"
        fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" />
    </svg>
    <span class="brand-text" :style="{ fontSize, color }">{{ text }}</span>
  </span>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  size: { type: Number, default: 30 },
  text: { type: String, default: 'Ridge' },
  fontSize: { type: String, default: '18px' },
  color: { type: String, default: 'inherit' }
})

const markWidth = computed(() => Math.round(props.size * 1.15))
const markHeight = computed(() => Math.round((markWidth.value * 13) / 36))
</script>

<style scoped>
.brand-logo {
  --brand-mark: var(--xq-primary);
  display: inline-flex;
  align-items: center;
  gap: 10px;
}

.brand-mark {
  flex-shrink: 0;
  color: var(--brand-mark);
}

.brand-mark-path {
  stroke-dasharray: 60;
  stroke-dashoffset: 60;
  animation: brand-draw 1.2s cubic-bezier(0.55, 0.06, 0.25, 0.99) 0.15s forwards;
}

@keyframes brand-draw {
  to {
    stroke-dashoffset: 0;
  }
}

@media (prefers-reduced-motion: reduce) {
  .brand-mark-path {
    animation: none;
    stroke-dashoffset: 0;
  }
}

.brand-text {
  font-family: var(--xq-serif);
  font-weight: 700;
  letter-spacing: 0.02em;
  line-height: 1;
}
</style>
