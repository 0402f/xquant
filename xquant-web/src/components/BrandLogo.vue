<template>
  <span class="brand-logo">
    <svg class="brand-mark" :width="markWidth" :height="markHeight" viewBox="0 0 36 13" aria-hidden="true">
      <path class="brand-mark-path" pathLength="60"
        d="M1 11.5 L9 2 L14 7.5 L19 0.8 L24.5 11.5 L28.5 5 L35 11.5"
        fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" />
    </svg>
    <span class="brand-word">
      <span class="brand-text" :style="{ fontSize, color }">
        <span v-for="(ch, i) in chars" :key="i" class="brand-char" :style="{ '--i': i }">{{ ch === ' ' ? '\u00A0' : ch }}</span>
      </span>
      <svg class="brand-swash" viewBox="0 0 100 8" preserveAspectRatio="none" aria-hidden="true">
        <path class="brand-swash-path" pathLength="100"
          d="M1.5 4.8 C 18 7.2, 34 6.8, 50 4.8 C 66 2.8, 82 2.4, 98.5 4.4"
          fill="none" stroke="currentColor" stroke-width="1.4" stroke-linecap="round" vector-effect="non-scaling-stroke" />
      </svg>
    </span>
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
const chars = computed(() => [...props.text])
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

.brand-word {
  display: inline-flex;
  flex-direction: column;
  gap: 2px;
}

.brand-text {
  font-family: var(--xq-serif);
  font-style: italic;
  font-weight: 700;
  letter-spacing: 0.015em;
  line-height: 1;
  white-space: nowrap;
}

.brand-char {
  display: inline-block;
  opacity: 0;
  transform: translateY(0.16em) skewX(-8deg);
  animation: brand-ink 0.55s cubic-bezier(0.2, 0.65, 0.3, 1) forwards;
  animation-delay: calc(0.85s + var(--i) * 0.085s);
}

@keyframes brand-ink {
  to {
    opacity: 1;
    transform: none;
  }
}

.brand-swash {
  display: block;
  height: 4px;
  color: var(--brand-mark);
  overflow: visible;
}

.brand-swash-path {
  stroke-dasharray: 100;
  stroke-dashoffset: 100;
  animation: brand-swash-draw 0.7s cubic-bezier(0.4, 0.1, 0.3, 1) 1.55s forwards;
}

@keyframes brand-swash-draw {
  to {
    stroke-dashoffset: 0;
  }
}

@media (prefers-reduced-motion: reduce) {
  .brand-mark-path,
  .brand-swash-path {
    animation: none;
    stroke-dashoffset: 0;
  }

  .brand-char {
    animation: none;
    opacity: 1;
    transform: none;
  }
}
</style>
