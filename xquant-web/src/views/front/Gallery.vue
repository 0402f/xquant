<template>
  <div class="gallery-page">
    <!-- 曲面墙模式 -->
    <div
      v-if="mode === 'wall'"
      class="wall-stage"
      @mousemove="onMouseMove"
      @mouseleave="onMouseLeave"
      @wheel.prevent="onWheel"
    >
      <div class="wall-persp">
        <div class="wall-world" :style="worldStyle">
          <button
            v-for="card in wallCards"
            :key="card.key"
            type="button"
            class="w-card"
            :style="cardStyle(card)"
            @mouseenter="targetSpeed = 0.22"
            @mouseleave="targetSpeed = 1"
            @click="openDetail(card.art)"
          >
            <span class="w-card-mat">
              <span class="w-card-art">
                <img :src="card.art.img" :alt="card.art.title" draggable="false"
                  :style="{ filter: `hue-rotate(${card.hue}deg) saturate(1.04) brightness(1.14)` }" />
              </span>
              <span class="w-card-cap">{{ card.art.title }}</span>
            </span>
          </button>
        </div>
      </div>

      <div class="wall-vignette" aria-hidden="true"></div>

      <header class="wall-head">
        <p class="w-kicker">RIDGE · PRINT WALL</p>
        <h1 class="w-title">曲面画廊</h1>
        <p class="w-sub">滚动向里推进 · 停下自动漫游 · 悬停减速 · 点击放大查看</p>
      </header>

      <div class="wall-tools">
        <div class="mode-switch">
          <button type="button" :class="{ active: mode === 'wall' }" @click="switchMode('wall')">曲面</button>
          <button type="button" :class="{ active: mode === 'list' }" @click="switchMode('list')">列表</button>
        </div>
      </div>
    </div>

    <!-- 列表模式 -->
    <div v-else class="list-view">
      <header class="list-head xq-container">
        <p class="w-kicker">RIDGE · PRINT WALL</p>
        <h1 class="list-title">全部作品</h1>
        <p class="w-sub">{{ artworks.length }} 幅 · 点击放大查看</p>
      </header>
      <div class="list-grid xq-container">
        <button v-for="art in artworks" :key="art.id" type="button" class="list-card" @click="openDetail(art)">
          <span class="list-frame">
            <img :src="art.img" :alt="art.title" loading="lazy" />
          </span>
          <span class="list-meta">
            <span class="list-name">{{ art.title }}</span>
            <span class="list-go">查看 →</span>
          </span>
        </button>
      </div>
      <div class="wall-tools">
        <div class="mode-switch">
          <button type="button" :class="{ active: mode === 'wall' }" @click="switchMode('wall')">曲面</button>
          <button type="button" :class="{ active: mode === 'list' }" @click="switchMode('list')">列表</button>
        </div>
      </div>
    </div>
  </div>

  <!-- 放大查看 -->
  <Teleport to="body">
    <Transition name="zoom-fade">
      <div v-if="current" class="zoom-overlay" @click.self="closeDetail">
        <div class="zoom-topbar">
          <span class="zoom-brand">RIDGE · PRINT WALL</span>
          <span class="zoom-counter">{{ currentNo }} / {{ totalNo }}</span>
          <button type="button" class="zoom-close" aria-label="关闭" @click="closeDetail">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.8"
              stroke-linecap="round" aria-hidden="true">
              <path d="M6 6l12 12M18 6L6 18" />
            </svg>
          </button>
        </div>

        <div class="zoom-stage">
          <div class="zoom-card">
            <img :src="current.img" :alt="current.title" />
            <span class="zoom-card-cap">{{ current.title }}</span>
          </div>
        </div>

        <aside class="zoom-index">
          <p class="zoom-index-head">Index</p>
          <button
            v-for="(art, i) in artworks"
            :key="art.id"
            type="button"
            class="zoom-index-item"
            :class="{ active: art.id === current.id }"
            @click="current = art"
          >
            <span class="idx-line"></span>
            <span class="idx-no">{{ String(i + 1).padStart(2, '0') }}</span>
            <span class="idx-name">{{ art.title }}</span>
          </button>
        </aside>

        <div class="zoom-info">
          <h2 class="zoom-title">{{ current.title }}</h2>
          <p class="zoom-desc">{{ current.desc }}</p>
          <div class="zoom-nav">
            <button type="button" class="nav-btn" @click="stepArt(-1)">← 上一幅</button>
            <button type="button" class="nav-btn" @click="stepArt(1)">下一幅 →</button>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'

const PALETTES = [
  { sky1: '#0e2018', sky2: '#27412f', sun: '#e8c48c', m1: '#3d5a47', m2: '#22382c', m3: '#0c1712' },
  { sky1: '#101c2c', sky2: '#2c4a63', sun: '#e6d5a8', m1: '#44627a', m2: '#263f52', m3: '#0b1520' },
  { sky1: '#241a12', sky2: '#5a3b22', sun: '#f0c987', m1: '#6b4a2e', m2: '#43301f', m3: '#16100a' },
  { sky1: '#1a1420', sky2: '#453055', sun: '#e9c9a0', m1: '#59406b', m2: '#38294a', m3: '#120d18' },
  { sky1: '#0f1d1f', sky2: '#1f4a4e', sun: '#dfc089', m1: '#2f6367', m2: '#1c4145', m3: '#081416' },
  { sky1: '#20140f', sky2: '#54251c', sun: '#f2b87e', m1: '#6e352a', m2: '#472019', m3: '#150c09' },
  { sky1: '#14201b', sky2: '#33524a', sun: '#e8d3a4', m1: '#4a6e63', m2: '#2c453e', m3: '#0d1814' },
  { sky1: '#181818', sky2: '#3c3c3c', sun: '#d9c9a8', m1: '#555555', m2: '#363636', m3: '#101010' },
  { sky1: '#101724', sky2: '#223147', sun: '#e6c089', m1: '#334a66', m2: '#1f3145', m3: '#0a1119' }
]

function artSvg(seed, pal) {
  const w = 600
  const h = 780
  let s = seed * 97 + 13
  const rnd = () => {
    s = (s * 9301 + 49297) % 233280
    return s / 233280
  }
  const ridge = (y0, amp, n) => {
    let d = `M0 ${h} L0 ${y0}`
    for (let i = 1; i <= n; i++) {
      const x = Math.round((w / n) * i)
      const y = Math.round(y0 - amp * (0.25 + rnd() * 0.75) * (i % 2 ? 1 : 0.45))
      d += ` L${x} ${y}`
    }
    return `${d} L${w} ${h} Z`
  }
  return `<svg xmlns="http://www.w3.org/2000/svg" width="${w}" height="${h}" viewBox="0 0 ${w} ${h}">` +
    `<defs><linearGradient id="g" x1="0" y1="0" x2="0" y2="1">` +
    `<stop offset="0" stop-color="${pal.sky1}"/><stop offset="1" stop-color="${pal.sky2}"/>` +
    `</linearGradient><radialGradient id="v" cx="0.5" cy="0.42" r="0.9">` +
    `<stop offset="0.55" stop-color="rgba(0,0,0,0)"/><stop offset="1" stop-color="rgba(0,0,0,0.38)"/>` +
    `</radialGradient></defs>` +
    `<rect width="${w}" height="${h}" fill="url(#g)"/>` +
    `<circle cx="${Math.round(90 + rnd() * 380)}" cy="${Math.round(110 + rnd() * 130)}" r="${Math.round(48 + rnd() * 36)}" fill="${pal.sun}" opacity="0.82"/>` +
    `<path d="${ridge(h * 0.52, 150, 7)}" fill="${pal.m1}" opacity="0.85"/>` +
    `<path d="${ridge(h * 0.66, 120, 9)}" fill="${pal.m2}" opacity="0.92"/>` +
    `<path d="${ridge(h * 0.8, 80, 11)}" fill="${pal.m3}"/>` +
    `<rect width="${w}" height="${h}" fill="url(#v)"/></svg>`
}

const TITLES = [
  ['山脊晨曦', '清晨第一束光翻过垭口，群峰像被唤醒的脊背。'],
  ['雾中松林', '雾把松针磨成细密的笔触，只在风经过时露出墨色。'],
  ['苔原阶地', '苔藓顺着等高线生长，山把时间叠成了台阶。'],
  ['暮色垭口', '最后一抹琥珀色停在垭口的刀刃上。'],
  ['溪谷回声', '水声在谷底折返，悬成一条看不见的线。'],
  ['雪线之上', '雪线是一条沉默的分界，上方只有风的声音。'],
  ['风的形状', '看不见风，只能看见它练习过的山形。'],
  ['岩层纪事', '每一层岩石，都是大地写给自己的编年史。'],
  ['归途灯火', '山脚亮起第一盏灯时，山脊就成了归途的标尺。']
]

const artworks = TITLES.map(([title, desc], i) => ({
  id: `ridge-${i + 1}`,
  no: `NO.${String(i + 1).padStart(2, '0')}`,
  title,
  desc,
  img: `data:image/svg+xml,${encodeURIComponent(artSvg(i + 3, PALETTES[i]))}`
}))

/* ---------- 曲面墙几何 ---------- */
const ARC_LEN = 3600
const COL_GAP = 200
const COLS = 18
const ROW_YS = [-840, -560, -280, 0, 280, 560, 840]
const CURVE_RADIUS = 2400
const LEFT_X = -1150
const Z_BASE = 120
const AUTO_SPEED = 150

const mode = ref('wall')
const flow = ref(0)
const boost = ref(0)
const reveal = ref(0)
const targetSpeed = ref(1)
let speedFactor = 1
const cam = reactive({ rx: 0, ry: 0 })
const camTarget = reactive({ x: 0, y: 0 })

const wallCards = computed(() => {
  const cards = []
  for (let c = 0; c < COLS; c++) {
    for (let r = 0; r < ROW_YS.length; r++) {
      const idx = c * ROW_YS.length + r
      const art = artworks[idx % artworks.length]
      const stagger = (r % 2) * 130 + ((idx * 31) % 40)
      const s = ((((c * COL_GAP + stagger - flow.value) % ARC_LEN) + ARC_LEN) % ARC_LEN)
      const theta = s / CURVE_RADIUS
      const x = LEFT_X + CURVE_RADIUS * Math.sin(theta) + (((idx * 37) % 36) - 18)
      const z = Z_BASE - CURVE_RADIUS * (1 - Math.cos(theta))
      const y = ROW_YS[r] + (((idx * 29) % 30) - 15)
      const ry = -(theta * 180) / Math.PI
      const w = 150 + ((idx * 53) % 46)
      const h = Math.round(w * 1.32)
      let opacity = Math.min(1, s / 240, (ARC_LEN - s) / 700)
      const delay = (c + r) * 28
      const rev = Math.min(1, Math.max(0, (reveal.value * 1400 - delay) / 900))
      opacity *= rev
      if (opacity < 0.02) continue
      cards.push({
        key: idx, art, x, y, z, ry, w, h,
        hue: ((idx * 47) % 40) - 20,
        opacity
      })
    }
  }
  return cards
})

const cardStyle = (c) => ({
  width: `${c.w}px`,
  height: `${c.h}px`,
  transform: `translate(-50%, -50%) translate3d(${c.x.toFixed(1)}px, ${c.y.toFixed(1)}px, ${c.z.toFixed(1)}px) rotateY(${c.ry.toFixed(1)}deg)`,
  opacity: c.opacity.toFixed(3)
})

const worldStyle = computed(() => ({
  transform: `rotateX(${cam.rx.toFixed(2)}deg) rotateY(${(cam.ry - 20).toFixed(2)}deg)`
}))

const onMouseMove = (e) => {
  const rect = e.currentTarget.getBoundingClientRect()
  const dx = (e.clientX - rect.left) / rect.width - 0.5
  const dy = (e.clientY - rect.top) / rect.height - 0.5
  camTarget.x = dy * -2
  camTarget.y = dx * 2.6
}

const onMouseLeave = () => {
  camTarget.x = 0
  camTarget.y = 0
  targetSpeed.value = 1
}

const onWheel = (e) => {
  boost.value = Math.min(1600, boost.value + Math.abs(e.deltaY) * 1.8)
}

/* ---------- 放大查看 ---------- */
const current = ref(null)
const currentIndex = computed(() =>
  current.value ? artworks.findIndex((a) => a.id === current.value.id) : -1
)
const currentNo = computed(() => String(currentIndex.value + 1).padStart(2, '0'))
const totalNo = computed(() => String(artworks.length).padStart(2, '0'))

const openDetail = (art) => {
  current.value = art
  targetSpeed.value = 1
}
const closeDetail = () => {
  current.value = null
}
const stepArt = (dir) => {
  const len = artworks.length
  if (!len) return
  const next = (currentIndex.value + dir + len) % len
  current.value = artworks[next]
}

const switchMode = (next) => {
  if (mode.value === next) return
  mode.value = next
  window.scrollTo({ top: 0 })
}

const onKeydown = (e) => {
  if (!current.value) return
  if (e.key === 'Escape') current.value = null
  else if (e.key === 'ArrowLeft') stepArt(-1)
  else if (e.key === 'ArrowRight') stepArt(1)
}

/* ---------- 动画循环 ---------- */
let rafId = 0
let lastTs = 0
const tick = (ts) => {
  rafId = requestAnimationFrame(tick)
  if (!lastTs) {
    lastTs = ts
    return
  }
  const dt = Math.min(64, ts - lastTs)
  lastTs = ts
  if (mode.value !== 'wall' || document.hidden) return
  if (reveal.value < 1) reveal.value = Math.min(1, reveal.value + dt / 1100)
  if (!current.value) {
    speedFactor += (targetSpeed.value - speedFactor) * Math.min(1, dt / 160)
    flow.value += ((AUTO_SPEED * speedFactor + boost.value) * dt) / 1000
    boost.value *= Math.exp(-dt / 450)
  } else {
    flow.value += ((AUTO_SPEED * 0.12) * dt) / 1000
  }
  cam.rx += (camTarget.x - cam.rx) * Math.min(1, dt / 240)
  cam.ry += (camTarget.y - cam.ry) * Math.min(1, dt / 240)
}

onMounted(() => {
  const narrow = window.matchMedia?.('(max-width: 768px)').matches
  const reduceMotion = window.matchMedia?.('(prefers-reduced-motion: reduce)').matches
  if (narrow || reduceMotion) mode.value = 'list'
  window.addEventListener('keydown', onKeydown)
  rafId = requestAnimationFrame(tick)
})

onBeforeUnmount(() => {
  cancelAnimationFrame(rafId)
  window.removeEventListener('keydown', onKeydown)
})
</script>

<style scoped>
.gallery-page {
  background: #0b1410;
  min-height: calc(100vh - 64px);
}

/* ---------- 曲面墙 ---------- */
.wall-stage {
  position: relative;
  height: calc(100vh - 64px);
  min-height: 520px;
  overflow: hidden;
  background:
    radial-gradient(1100px 600px at 30% 46%, rgba(28, 60, 43, 0.42), transparent 62%),
    linear-gradient(180deg, #060b08 0%, #0b1410 52%, #050907 100%);
}

.wall-persp {
  position: absolute;
  inset: 0;
  perspective: 1300px;
  perspective-origin: 42% 46%;
}

.wall-world {
  position: absolute;
  inset: 0;
  transform-style: preserve-3d;
  will-change: transform;
}

.w-card {
  position: absolute;
  left: 50%;
  top: 46%;
  padding: 0;
  border: none;
  background: none;
  cursor: pointer;
  will-change: transform, opacity;
}

.w-card-mat {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100%;
  padding: 7px 7px 0;
  background: #ece6d8;
  border: 1px solid rgba(120, 95, 60, 0.5);
  box-shadow:
    0 16px 40px rgba(0, 0, 0, 0.5),
    inset 0 0 0 1px rgba(255, 252, 240, 0.5);
  transition: box-shadow 0.25s, filter 0.25s;
}

.w-card:hover .w-card-mat {
  box-shadow:
    0 22px 54px rgba(217, 160, 91, 0.3),
    0 0 0 1px rgba(217, 160, 91, 0.6);
  filter: brightness(1.05);
}

.w-card-art {
  display: block;
  flex: 1;
  min-height: 0;
  background: #0d1a12;
}

.w-card-art img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.w-card-cap {
  flex: none;
  padding: 5px 2px 6px;
  font-size: 9px;
  letter-spacing: 0.22em;
  color: #4a3b26;
  text-align: center;
  white-space: nowrap;
  overflow: hidden;
}

.wall-vignette {
  position: absolute;
  inset: 0;
  pointer-events: none;
  background:
    linear-gradient(90deg, transparent 72%, rgba(3, 6, 4, 0.5) 100%),
    radial-gradient(120% 90% at 36% 46%, transparent 56%, rgba(3, 6, 4, 0.82) 100%),
    linear-gradient(180deg, rgba(4, 8, 5, 0.5), transparent 18%, transparent 82%, rgba(4, 8, 5, 0.62));
}

.wall-head {
  position: absolute;
  top: 30px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 5;
  width: 100%;
  text-align: center;
  color: rgba(245, 241, 230, 0.82);
  pointer-events: none;
}

.w-kicker {
  margin: 0;
  font-size: 11px;
  letter-spacing: 0.34em;
  color: var(--xq-amber);
}

.w-title {
  margin: 12px 0 8px;
  font-family: var(--xq-serif);
  font-size: clamp(28px, 3.8vw, 42px);
  letter-spacing: 0.16em;
  color: #fffdf7;
}

.w-sub {
  margin: 0;
  font-size: 12px;
  letter-spacing: 0.16em;
  color: rgba(245, 241, 230, 0.42);
}

.wall-tools {
  position: absolute;
  right: max(20px, calc((100vw - 1440px) / 2 + 20px));
  top: 20px;
  z-index: 6;
}

.mode-switch {
  display: flex;
  padding: 3px;
  border-radius: 999px;
  border: 1px solid rgba(245, 241, 230, 0.18);
  background: rgba(11, 20, 16, 0.72);
  backdrop-filter: blur(8px);
}

.mode-switch button {
  padding: 7px 16px;
  border: none;
  border-radius: 999px;
  background: none;
  font-size: 12.5px;
  letter-spacing: 0.14em;
  color: rgba(245, 241, 230, 0.55);
  cursor: pointer;
  transition: background 0.2s, color 0.2s;
}

.mode-switch button.active {
  background: var(--xq-amber);
  color: #14231a;
  font-weight: 600;
}

/* ---------- 列表 ---------- */
.list-view {
  position: relative;
  padding: 56px 0 72px;
  background:
    radial-gradient(900px 420px at 50% -10%, rgba(28, 62, 44, 0.45), transparent 65%),
    #0b1410;
  min-height: calc(100vh - 64px);
}

.list-view .wall-tools {
  top: 76px;
}

.list-head {
  color: rgba(245, 241, 230, 0.82);
}

.list-title {
  margin: 12px 0 8px;
  font-family: var(--xq-serif);
  font-size: clamp(30px, 4vw, 44px);
  letter-spacing: 0.12em;
  color: #fffdf7;
}

.list-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 34px 30px;
  margin-top: 44px;
}

.list-card {
  display: block;
  padding: 0;
  border: none;
  background: none;
  cursor: pointer;
  text-align: left;
}

.list-frame {
  display: block;
  padding: 10px;
  background: linear-gradient(145deg, #7d5b36, #4c3720 55%, #6a4c2c);
  box-shadow: 0 18px 40px rgba(0, 0, 0, 0.45);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.list-frame img {
  display: block;
  width: 100%;
  aspect-ratio: 10 / 13;
  object-fit: cover;
}

.list-card:hover .list-frame {
  transform: translateY(-6px);
  box-shadow: 0 26px 50px rgba(217, 160, 91, 0.22);
}

.list-meta {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  margin-top: 14px;
}

.list-name {
  font-family: var(--xq-serif);
  font-size: 17px;
  letter-spacing: 0.08em;
  color: #f2efe4;
}

.list-go {
  font-size: 12px;
  letter-spacing: 0.1em;
  color: rgba(230, 192, 137, 0.75);
  white-space: nowrap;
}

/* ---------- 放大查看 ---------- */
.zoom-overlay {
  position: fixed;
  inset: 0;
  z-index: 95;
  background: rgba(4, 8, 5, 0.5);
  backdrop-filter: blur(5px);
}

.zoom-topbar {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 16px 26px;
  color: rgba(245, 241, 230, 0.6);
}

.zoom-brand {
  font-size: 12px;
  letter-spacing: 0.26em;
  color: rgba(245, 241, 230, 0.72);
}

.zoom-counter {
  margin-left: auto;
  font-family: var(--xq-mono);
  font-size: 12.5px;
  letter-spacing: 0.12em;
  color: rgba(240, 196, 137, 0.85);
}

.zoom-close {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border: 1px solid rgba(245, 241, 230, 0.22);
  border-radius: 50%;
  background: rgba(11, 20, 16, 0.5);
  color: rgba(245, 241, 230, 0.75);
  cursor: pointer;
  transition: color 0.2s, border-color 0.2s;
}

.zoom-close:hover {
  color: #fffdf7;
  border-color: rgba(245, 241, 230, 0.5);
}

.zoom-stage {
  position: absolute;
  top: 58px;
  left: 5%;
  right: 330px;
  bottom: 168px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.zoom-card {
  display: flex;
  flex-direction: column;
  width: min(78%, 620px);
  max-height: 100%;
  padding: 12px 12px 0;
  background: #ece6d8;
  border: 1px solid rgba(120, 95, 60, 0.5);
  box-shadow: 0 46px 120px rgba(0, 0, 0, 0.7);
}

.zoom-card img {
  display: block;
  width: 100%;
  min-height: 0;
  aspect-ratio: 10 / 13;
  object-fit: cover;
  max-height: calc(100vh - 320px);
}

.zoom-card-cap {
  padding: 10px 2px 12px;
  font-size: 10.5px;
  letter-spacing: 0.28em;
  color: #4a3b26;
  text-align: center;
}

.zoom-index {
  position: absolute;
  top: 74px;
  right: 26px;
  bottom: 190px;
  width: 272px;
  padding-left: 22px;
  border-left: 1px dashed rgba(245, 241, 230, 0.14);
  overflow-y: auto;
}

.zoom-index-head {
  margin: 0 0 16px;
  font-size: 11px;
  letter-spacing: 0.3em;
  color: rgba(245, 241, 230, 0.4);
}

.zoom-index-item {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
  padding: 7px 0;
  border: none;
  background: none;
  text-align: left;
  font-size: 13px;
  letter-spacing: 0.08em;
  color: rgba(245, 241, 230, 0.45);
  cursor: pointer;
  transition: color 0.18s;
}

.zoom-index-item:hover {
  color: rgba(245, 241, 230, 0.8);
}

.zoom-index-item .idx-line {
  width: 18px;
  height: 1px;
  background: rgba(245, 241, 230, 0.25);
  transition: width 0.2s, background 0.2s;
}

.zoom-index-item .idx-no {
  font-family: var(--xq-mono);
  font-size: 10.5px;
  opacity: 0.7;
}

.zoom-index-item.active {
  color: #f0c489;
}

.zoom-index-item.active .idx-line {
  width: 30px;
  background: var(--xq-amber);
}

.zoom-info {
  position: absolute;
  left: 5%;
  right: 340px;
  bottom: 26px;
}

.zoom-title {
  margin: 0 0 8px;
  font-family: var(--xq-serif);
  font-size: clamp(26px, 3.4vw, 44px);
  letter-spacing: 0.1em;
  color: #fffdf7;
}

.zoom-desc {
  margin: 0 0 14px;
  max-width: 620px;
  font-size: 13px;
  line-height: 1.8;
  color: rgba(245, 241, 230, 0.5);
}

.zoom-nav {
  display: flex;
  gap: 10px;
}

.nav-btn {
  padding: 8px 17px;
  border: 1px solid rgba(245, 241, 230, 0.22);
  border-radius: 999px;
  background: none;
  font-size: 12.5px;
  letter-spacing: 0.12em;
  color: rgba(245, 241, 230, 0.72);
  cursor: pointer;
  transition: border-color 0.2s, color 0.2s;
}

.nav-btn:hover {
  border-color: var(--xq-amber);
  color: #f0c489;
}

/* ---------- 过渡 ---------- */
.zoom-fade-enter-active,
.zoom-fade-leave-active {
  transition: opacity 0.28s ease;
}

.zoom-fade-enter-active .zoom-card,
.zoom-fade-leave-active .zoom-card {
  transition: transform 0.34s cubic-bezier(0.22, 0.61, 0.36, 1);
}

.zoom-fade-enter-from,
.zoom-fade-leave-to {
  opacity: 0;
}

.zoom-fade-enter-from .zoom-card,
.zoom-fade-leave-to .zoom-card {
  transform: scale(0.92) translateY(10px);
}

/* ---------- 响应式 ---------- */
@media (max-width: 1100px) {
  .zoom-index {
    display: none;
  }

  .zoom-stage,
  .zoom-info {
    right: 5%;
  }
}

@media (max-width: 980px) {
  .list-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 26px 20px;
  }
}

@media (max-width: 640px) {
  .list-grid {
    grid-template-columns: 1fr;
  }

  .zoom-stage {
    bottom: 200px;
  }

  .zoom-card {
    width: 92%;
  }
}
</style>
