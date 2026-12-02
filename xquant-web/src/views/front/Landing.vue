<template>
  <div class="landing" :class="{ 'is-band': isBand, 'landing-full': clearNav }" :style="landingStyle">
    <video v-if="isVideo" class="landing-media" :src="hero.videoUrl" autoplay muted loop playsinline></video>
    <div v-if="isVideo || isImage" class="landing-mask"></div>
    <svg v-if="!isBand" class="landing-ridge" viewBox="0 0 900 240" aria-hidden="true">
      <path d="M0 228 L150 30 L270 140 L410 0 L540 155 L670 55 L760 155 L860 78 L900 100"
        fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round" />
    </svg>
    <div class="landing-center">
      <div class="landing-eyebrow"><span class="dot"></span>RIDGE · 知识山脊</div>
      <h1 class="landing-title">记录技术与思考</h1>
      <p class="landing-slogan">在知识山脊上，持续前行</p>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { themeState } from '../../stores/theme'
import { heroState as hero, loadHero } from '../../stores/hero'

const isVideo = computed(() => hero.type === 'video' && !!hero.videoUrl)
const isImage = computed(() => hero.type === 'image' && !!hero.imageUrl)
const isBand = computed(() => isVideo.value || isImage.value || (hero.type === 'color' && !!hero.color))
const landingStyle = computed(() => {
  if (hero.type === 'color' && hero.color) return { background: hero.color }
  if (isImage.value) return { backgroundImage: `url("${hero.imageUrl}")` }
  return {}
})

const clearNav = computed(
  () => themeState.navStyle === 'glass' && ['video', 'image'].includes(hero.type)
)

onMounted(loadHero)
</script>

<style scoped>
.landing {
  position: relative;
  height: calc(100vh - 65px);
  min-height: 480px;
  overflow: hidden;
  background: var(--xq-paper-deep) center / cover no-repeat;
}

.landing.landing-full {
  height: 100vh;
  margin-top: -65px;
  padding-top: 65px;
}

.landing-media {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.landing-mask {
  position: absolute;
  inset: 0;
  background: rgba(14, 22, 17, 0.45);
}

.landing-ridge {
  position: absolute;
  left: 50%;
  bottom: -26px;
  transform: translateX(-50%);
  width: min(1000px, 120vw);
  color: var(--xq-primary);
  opacity: 0.08;
  pointer-events: none;
}

.landing-center {
  position: relative;
  z-index: 1;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  text-align: center;
  padding: 0 24px;
}

.landing-eyebrow {
  display: flex;
  align-items: center;
  gap: 9px;
  font-size: 12.5px;
  letter-spacing: 0.26em;
  color: var(--xq-ink-muted);
  margin-bottom: 22px;
}

.landing-eyebrow .dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--xq-amber);
}

.landing-title {
  margin: 0 0 20px;
  font-family: var(--xq-serif);
  font-size: clamp(40px, 6vw, 66px);
  font-weight: 700;
  line-height: 1.2;
  letter-spacing: 0.04em;
  color: var(--xq-ink);
}

.landing-slogan {
  margin: 0;
  font-size: 15px;
  letter-spacing: 0.36em;
  color: var(--xq-ink-muted);
}

.is-band .landing-title {
  color: var(--xq-sheet);
  text-shadow: 0 2px 24px rgba(14, 22, 17, 0.35);
}

.is-band .landing-slogan,
.is-band .landing-eyebrow {
  color: rgba(255, 253, 247, 0.8);
}

@media (max-width: 640px) {
  .landing-slogan {
    letter-spacing: 0.24em;
  }
}
</style>
