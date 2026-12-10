<template>
  <div class="cosmos-page">
    <div class="cosmos-bar" aria-hidden="true"></div>
    <canvas ref="canvasRef" class="cosmos-canvas" aria-hidden="true"></canvas>
    <div class="cosmos-vignette" aria-hidden="true"></div>
    <div class="cosmos-noise" aria-hidden="true"></div>

    <Transition name="cosmos-loader-fade">
      <div v-if="loading" class="cosmos-loader" role="status">
        <span class="sr-only">加载中</span>
        <div class="particle-track" aria-hidden="true">
          <i v-for="n in 48" :key="n" :style="{ animationDelay: `${n * 19 - 780}ms` }"></i>
        </div>
      </div>
    </Transition>

    <section class="cosmos-stage cosmos-first" data-cosmos-stage>
      <div class="cosmos-copy">
        <p class="cosmos-kicker"><span class="kicker-line"></span>Ridge · 星野观测</p>
        <h1 class="cosmos-title">山脊之上</h1>
        <div class="cosmos-subline">
          <span class="subline-rule"></span>
          <p>越过群峰的夜，是最辽阔的纸</p>
        </div>
        <p class="cosmos-lede">三万颗微尘聚成一条山路，通往应许的荧光。</p>
      </div>
      <a class="cosmos-scroll-cue" href="#starway" aria-label="向下滚动">
        <svg viewBox="0 0 24 24" aria-hidden="true">
          <path d="M5 9.5 12 16l7-6.5" fill="none" stroke="currentColor" stroke-width="1.25" stroke-linecap="round" stroke-linejoin="round" />
          <path d="M8 9.5 12 13l4-3.5" fill="none" stroke="currentColor" stroke-width=".75" stroke-linecap="round" stroke-linejoin="round" opacity=".45" />
        </svg>
      </a>
    </section>

    <section id="starway" class="cosmos-stage cosmos-mid" data-cosmos-stage>
      <div class="cosmos-mid-inner">
        <p class="cosmos-kicker cosmos-kicker-center"><span class="kicker-line"></span>第二夜 · 星河落成山</p>
        <blockquote class="cosmos-quote">
          <p>仰观宇宙之大，</p>
          <p>俯察品类之盛。</p>
        </blockquote>
        <cite class="cosmos-credit"><span class="credit-rule"></span>王羲之 · 兰亭集序<span class="credit-rule"></span></cite>
      </div>
    </section>

    <section class="cosmos-stage cosmos-last" data-cosmos-stage>
      <div class="cosmos-last-inner">
        <p class="cosmos-kicker"><span class="kicker-line"></span>终章 · 归港</p>
        <h2 class="cosmos-last-title">沿着山脊，回到文字里</h2>
        <div class="cosmos-entries">
          <router-link v-for="e in entries" :key="e.to" :to="e.to" class="cosmos-entry">
            <span class="entry-no">{{ e.no }}</span>
            <span class="entry-name">{{ e.name }}</span>
            <span class="entry-arrow" aria-hidden="true">↗</span>
          </router-link>
        </div>
        <p class="cosmos-footnote">粒子随鼠标轻推而散，点按任意处泛起涟漪。</p>
      </div>
    </section>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { createCosmosField } from '../../utils/cosmosField'

const canvasRef = ref(null)
const loading = ref(true)
let field = null
let loaderTimer = 0
let mountTimer = 0

const entries = [
  { no: '01', name: '博客', to: '/blog' },
  { no: '02', name: '作品', to: '/works' },
  { no: '03', name: '画廊', to: '/gallery' },
  { no: '04', name: '音乐', to: '/music' },
  { no: '05', name: '说说', to: '/moments' },
  { no: '06', name: '友链', to: '/friends' }
]

const onReady = () => {
  clearTimeout(loaderTimer)
  loaderTimer = window.setTimeout(() => {
    loading.value = false
  }, 700)
}

onMounted(() => {
  mountTimer = window.setTimeout(() => {
    field = createCosmosField(canvasRef.value, { onReady })
    if (!field) loading.value = false
    else loaderTimer = window.setTimeout(() => { loading.value = false }, 5200)
  }, 40)
})

onBeforeUnmount(() => {
  clearTimeout(mountTimer)
  clearTimeout(loaderTimer)
  if (field) field.destroy()
  field = null
})
</script>

<style scoped>
.cosmos-page {
  position: relative;
  margin-top: -65px;
  background: #03050b;
  color: #e8e4d6;
  overflow: clip;
}

.cosmos-bar {
  position: absolute;
  top: 0;
  left: 0;
  width: 1px;
  height: 200vh;
  pointer-events: none;
}

.cosmos-canvas {
  position: fixed;
  inset: 0;
  z-index: 0;
  display: block;
}

.cosmos-vignette {
  position: fixed;
  inset: 0;
  z-index: 1;
  pointer-events: none;
  background: radial-gradient(ellipse at center, transparent 45%, rgba(0, 0, 0, 0.42) 100%);
}

.cosmos-noise {
  position: fixed;
  inset: 0;
  z-index: 2;
  pointer-events: none;
  opacity: 0.032;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='160' height='160'%3E%3Cfilter id='n'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='0.9' numOctaves='2' stitchTiles='stitch'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23n)'/%3E%3C/svg%3E");
}

.cosmos-loader {
  position: fixed;
  inset: 0;
  z-index: 60;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #03050b;
}

.particle-track {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: clamp(9rem, 48vw, 13rem);
  height: 2rem;
}

.particle-track i {
  --drift: -5px;
  width: 2px;
  height: 2px;
  border-radius: 50%;
  background: currentColor;
  opacity: 0.3;
  animation: particle-drift 1.55s ease-in-out infinite;
}

.particle-track i:nth-child(2n) { --drift: 4px; }
.particle-track i:nth-child(3n) { --drift: -2px; }
.particle-track i:nth-child(5n) { --drift: 7px; }

@keyframes particle-drift {
  0%, 100% { opacity: 0.23; transform: translateY(var(--drift)) scale(0.75); }
  38% { opacity: 1; transform: translateY(0) scale(1.5); }
  62% { opacity: 0.7; transform: translateY(0); }
}

.cosmos-loader-fade-leave-active {
  transition: opacity 0.64s ease-in-out;
}
.cosmos-loader-fade-leave-to {
  opacity: 0;
}

.cosmos-stage {
  position: relative;
  z-index: 10;
  min-height: 100vh;
  min-height: 100svh;
  display: flex;
  flex-direction: column;
}

.cosmos-first {
  justify-content: center;
  padding: 0 clamp(24px, 6vw, 96px);
}

.cosmos-copy {
  max-width: 560px;
  transform: translateY(-6vh);
}

.cosmos-kicker {
  display: flex;
  align-items: center;
  gap: 16px;
  margin: 0 0 30px;
  font-family: var(--xq-mono);
  font-size: 10px;
  letter-spacing: 0.4em;
  text-transform: uppercase;
  color: rgba(232, 228, 214, 0.55);
}

.kicker-line {
  width: 40px;
  height: 1px;
  background: rgba(232, 228, 214, 0.3);
}

.cosmos-title {
  margin: 0;
  font-family: var(--xq-serif);
  font-size: clamp(56px, 9vw, 104px);
  font-weight: 300;
  letter-spacing: 0.08em;
  line-height: 1.05;
  color: #f4efe0;
}

.cosmos-subline {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-top: 40px;
}

.subline-rule {
  flex: 0 0 120px;
  height: 1px;
  background: linear-gradient(90deg, rgba(232, 228, 214, 0.25), transparent);
}

.cosmos-subline p {
  margin: 0;
  font-family: var(--xq-mono);
  font-size: 10px;
  letter-spacing: 0.3em;
  text-transform: uppercase;
  color: rgba(232, 228, 214, 0.5);
}

.cosmos-lede {
  margin: 32px 0 0;
  max-width: 420px;
  font-family: var(--xq-serif);
  font-size: 16px;
  letter-spacing: 0.1em;
  line-height: 2;
  color: rgba(232, 228, 214, 0.72);
}

.cosmos-scroll-cue {
  position: absolute;
  left: 50%;
  bottom: 34px;
  transform: translateX(-50%);
  width: 34px;
  height: 34px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(232, 228, 214, 0.55);
  animation: cue-bob 2.4s ease-in-out infinite;
}

.cosmos-scroll-cue svg {
  width: 24px;
  height: 24px;
}

@keyframes cue-bob {
  0%, 100% { transform: translateX(-50%) translateY(0); opacity: 0.55; }
  50% { transform: translateX(-50%) translateY(8px); opacity: 0.9; }
}

.cosmos-mid {
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 0 clamp(24px, 6vw, 96px);
}

.cosmos-mid-inner {
  max-width: 760px;
}

.cosmos-kicker-center {
  justify-content: center;
}

.cosmos-quote {
  margin: 0;
  font-family: var(--xq-serif);
  font-size: clamp(30px, 4.6vw, 54px);
  font-weight: 300;
  letter-spacing: 0.12em;
  line-height: 1.6;
  color: rgba(244, 239, 224, 0.92);
  text-shadow: 0 2px 30px rgba(0, 0, 0, 0.45);
}

.cosmos-quote p {
  margin: 0;
}

.cosmos-credit {
  display: inline-flex;
  align-items: center;
  gap: 16px;
  margin-top: 48px;
  font-family: var(--xq-mono);
  font-size: 10px;
  font-style: normal;
  letter-spacing: 0.35em;
  text-transform: uppercase;
  color: rgba(232, 228, 214, 0.55);
}

.credit-rule {
  width: 40px;
  height: 1px;
  background: rgba(232, 228, 214, 0.25);
}

.cosmos-last {
  align-items: center;
  justify-content: center;
}

.cosmos-last-inner {
  width: min(640px, 88vw);
  transform: translateY(-2vh);
}

.cosmos-last-title {
  margin: 0 0 36px;
  font-family: var(--xq-serif);
  font-size: clamp(28px, 3.6vw, 42px);
  font-weight: 300;
  letter-spacing: 0.08em;
  color: #f4efe0;
}

.cosmos-entries {
  border-top: 1px solid rgba(232, 228, 214, 0.14);
}

.cosmos-entry {
  display: flex;
  align-items: baseline;
  gap: 24px;
  padding: 18px 2px;
  border-bottom: 1px solid rgba(232, 228, 214, 0.14);
  color: rgba(232, 228, 214, 0.82);
  transition: color 0.4s, padding-left 0.4s;
}

.cosmos-entry:hover {
  color: #fffdf0;
  padding-left: 12px;
}

.entry-no {
  font-family: var(--xq-mono);
  font-size: 10px;
  letter-spacing: 0.2em;
  color: rgba(232, 228, 214, 0.4);
}

.entry-name {
  font-family: var(--xq-serif);
  font-size: 22px;
  font-weight: 300;
  letter-spacing: 0.1em;
}

.entry-arrow {
  margin-left: auto;
  font-size: 13px;
  color: rgba(232, 228, 214, 0.35);
  transition: transform 0.4s, color 0.4s;
}

.cosmos-entry:hover .entry-arrow {
  color: rgba(232, 228, 214, 0.8);
  transform: translate(3px, -3px);
}

.cosmos-footnote {
  margin: 30px 0 0;
  font-family: var(--xq-mono);
  font-size: 10px;
  letter-spacing: 0.22em;
  color: rgba(232, 228, 214, 0.38);
}

.sr-only {
  position: absolute;
  width: 1px;
  height: 1px;
  padding: 0;
  margin: -1px;
  overflow: hidden;
  clip: rect(0 0 0 0);
  white-space: nowrap;
  border: 0;
}

@media (max-width: 768px) {
  .cosmos-copy {
    transform: translateY(-4vh);
  }
  .cosmos-lede {
    font-size: 15px;
  }
  .cosmos-entry {
    padding: 16px 2px;
  }
  .entry-name {
    font-size: 19px;
  }
}
</style>
