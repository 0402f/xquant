<template>
  <span class="brand-logo" :style="{ color, fontSize }">
    <svg :width="size * 1.25" :height="size" viewBox="0 0 40 32" fill="currentColor" aria-hidden="true">
      <path d="M1 27 15 4a1.3 1.3 0 0 1 2.2 0l4.3 7L12 27H1Zm15 0L28 7.4a1 1 0 0 1 1.8 0L40 27H16Z"/>
      <path d="m22 27 6.9-11.6L35 27Z" fill="var(--logo-cut, #87adff)"/>
    </svg>
    {{ text }}
  </span>
</template>

<script setup>
defineProps({
  size: { type: Number, default: 30 },
  text: { type: String, default: 'Ridge' },
  fontSize: { type: String, default: '23px' },
  color: { type: String, default: 'inherit' }
})
</script>

<style scoped>
.brand-logo {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-family: var(--xq-sans);
  font-weight: 750;
  letter-spacing: -.035em;
  line-height: 1;
  white-space: nowrap;
}
.brand-logo svg { color: var(--brand-mark, currentColor); }
</style>
