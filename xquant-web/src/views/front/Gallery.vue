<template>
  <div class="gallery-page">
    <!-- 隧道模式 -->
    <div
      v-if="mode === 'tunnel'"
      class="tunnel-stage"
      @mousemove="onMouseMove"
      @mouseleave="onMouseLeave"
    >
      <div class="tunnel-persp">
        <div class="tunnel-world" :style="worldStyle">
          <button
            v-for="card in ringCards"
            :key="card.key"
            type="button"
            class="t-card"
            :style="cardStyle(card)"
            @mouseenter="targetSpeed = 0.18"
            @mouseleave="targetSpeed = 1"
            @click="openDetail(card.art)"
          >
            <span class="t-card-mat">
              <span class="t-card-art">
                <img :src="card.art.img" :alt="card.art.title" draggable="false"
                  :style="{ filter: `hue-rotate(${card.hue}deg) saturate(1.05)` }" />
              </span>
              <span class="t-card-cap">{{ card.art.title }}</span>
            </span>
          </button>
        </div>
      </div>

      <div class="tunnel-vignette" aria-hidden="true"></div>

      <header class="tunnel-head">
        <p class="t-kicker">RIDGE · PRINT TUNNEL</p>
        <h1 class="t-title">画廊隧道</h1>
        <p class="t-sub">移动鼠标环顾 · 悬停减速 · 点击画作查看详情</p>
      </header>

      <div class="tunnel-tools">
        <div class="mode-switch">
          <button type="button" :class="{ active: mode === 'tunnel' }" @click="switchMode('tunnel')">隧道</button>
          <button type="button" :class="{ active: mode === 'list' }" @click="switchMode('list')">列表</button>
        </div>
      </div>
    </div>

    <!-- 列表模式 -->
    <div v-else class="list-view">
      <header class="list-head xq-container">
        <p class="t-kicker">RIDGE · PRINT TUNNEL</p>
        <h1 class="list-title">全部作品</h1>
        <p class="t-sub">{{ artworks.length }} 幅 · 点击查看作品详情</p>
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
      <div class="tunnel-tools">
        <div class="mode-switch">
          <button type="button" :class="{ active: mode === 'tunnel' }" @click="switchMode('tunnel')">隧道</button>
          <button type="button" :class="{ active: mode === 'list' }" @click="switchMode('list')">列表</button>
        </div>
      </div>
    </div>
  </div>

  <!-- 作品详情 -->
  <Teleport to="body">
    <Transition name="art-fade">
      <div v-if="current" class="detail-overlay" @click.self="closeDetail">
        <div class="detail-panel">
          <button type="button" class="detail-close" aria-label="关闭" @click="closeDetail">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.8"
              stroke-linecap="round" aria-hidden="true">
              <path d="M6 6l12 12M18 6L6 18" />
            </svg>
          </button>

          <div class="detail-stage">
            <div class="detail-frame">
              <img :src="current.img" :alt="current.title" />
            </div>
          </div>

          <div class="detail-info">
            <p class="t-kicker">RIDGE ORIGINAL · {{ current.no }}</p>
            <h2 class="detail-name">{{ current.title }}</h2>
            <p class="detail-desc">{{ current.desc }}</p>
            <p class="detail-note">限量版画 · Ridge 工作室</p>

            <div class="detail-nav">
              <button type="button" class="nav-btn" @click="stepArt(-1)">← 上一幅</button>
              <button type="button" class="nav-btn" @click="stepArt(1)">下一幅 →</button>
            </div>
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

/* ---------- 隧道几何 ---------- */
const RING_COUNT = 13
const CARDS_PER_RING = 8
const RING_GAP = 430
const DEPTH = RING_COUNT * RING_GAP
const NEAR_Z = 320
const RADIUS_X = 620
const RADIUS_Y = 420

const mode = ref('tunnel')
const progress = ref(0)
const targetSpeed = ref(1)
let speedFactor = 1
const cam = reactive({ rx: 0, ry: 0 })
const camTarget = reactive({ x: 0, y: 0 })
const stageEl = ref(null)

const FAR_Z = -DEPTH + NEAR_Z

const ringCards = computed(() => {
  const cards = []
  for (let r = 0; r < RING_COUNT; r++) {
    const z = ((((r * RING_GAP - progress.value) % DEPTH) + DEPTH) % DEPTH) - DEPTH + NEAR_Z
    if (z > NEAR_Z) continue
    let ringOpacity = 1
    if (z < FAR_Z + 820) ringOpacity = Math.max(0, (z - FAR_Z) / 820)
    else if (z > 120) ringOpacity = Math.max(0.06, 1 - ((z - 120) / (NEAR_Z - 120)) * 0.94)
    if (ringOpacity < 0.02) continue
    for (let j = 0; j < CARDS_PER_RING; j++) {
      const idx = r * CARDS_PER_RING + j
      const art = artworks[idx % artworks.length]
      const angle = (j / CARDS_PER_RING) * Math.PI * 2 + r * 0.42
      const x = Math.cos(angle) * RADIUS_X
      const y = Math.sin(angle) * RADIUS_Y + 24
      const rot = (angle * 180) / Math.PI
      const w = 158 + ((idx * 53) % 64)
      const h = Math.round(w * 1.33)
      cards.push({
        key: idx,
        art,
        x, y, z, rot, w, h,
        hue: ((idx * 47) % 44) - 22,
        opacity: ringOpacity
      })
    }
  }
  return cards
})

const cardStyle = (c) => ({
  width: `${c.w}px`,
  height: `${c.h}px`,
  transform: `translate(-50%, -50%) translate3d(${c.x.toFixed(1)}px, ${c.y.toFixed(1)}px, ${c.z.toFixed(1)}px) rotateZ(${c.rot.toFixed(1)}deg)`,
  opacity: c.opacity
})

const worldStyle = computed(() => ({
  transform: `rotateX(${cam.rx.toFixed(2)}deg) rotateY(${cam.ry.toFixed(2)}deg)`
}))

const onMouseMove = (e) => {
  const rect = e.currentTarget.getBoundingClientRect()
  const dx = (e.clientX - rect.left) / rect.width - 0.5
  const dy = (e.clientY - rect.top) / rect.height - 0.5
  camTarget.x = dy * -2.4
  camTarget.y = dx * 3
}

const onMouseLeave = () => {
  camTarget.x = 0
  camTarget.y = 0
  targetSpeed.value = 1
}

/* ---------- 详情 ---------- */
const current = ref(null)
const currentIndex = computed(() =>
  current.value ? artworks.findIndex((a) => a.id === current.value.id) : -1
)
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
  if (mode.value !== 'tunnel' || current.value || document.hidden) return
  speedFactor += (targetSpeed.value - speedFactor) * Math.min(1, dt / 160)
  progress.value += dt * 0.105 * speedFactor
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

/* ---------- 隧道 ---------- */
.tunnel-stage {
  position: relative;
  height: calc(100vh - 64px);
  min-height: 520px;
  overflow: hidden;
  background:
    radial-gradient(900px 480px at 50% 42%, rgba(30, 66, 47, 0.5), transparent 62%),
    radial-gradient(1400px 700px at 50% 120%, rgba(9, 18, 13, 0.9), transparent 70%),
    linear-gradient(180deg, #081009 0%, #0b1410 55%, #060b08 100%);
}

.tunnel-persp {
  position: absolute;
  inset: 0;
  perspective: 1150px;
  perspective-origin: 50% 44%;
}

.tunnel-world {
  position: absolute;
  inset: 0;
  transform-style: preserve-3d;
  will-change: transform;
}

.t-card {
  position: absolute;
  left: 50%;
  top: 44%;
  padding: 0;
  border: none;
  background: none;
  cursor: pointer;
  will-change: transform, opacity;
}

.t-card-mat {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100%;
  padding: 8px 8px 0;
  background: #ece6d8;
  border: 1px solid rgba(120, 95, 60, 0.5);
  box-shadow:
    0 18px 44px rgba(0, 0, 0, 0.5),
    inset 0 0 0 1px rgba(255, 252, 240, 0.5);
  transition: box-shadow 0.25s, filter 0.25s;
}

.t-card:hover .t-card-mat {
  box-shadow:
    0 22px 54px rgba(217, 160, 91, 0.3),
    0 0 0 1px rgba(217, 160, 91, 0.6);
  filter: brightness(1.05);
}

.t-card-art {
  display: block;
  flex: 1;
  min-height: 0;
  background: #0d1a12;
}

.t-card-art img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.t-card-cap {
  flex: none;
  padding: 6px 2px 7px;
  font-size: 9.5px;
  letter-spacing: 0.24em;
  color: #4a3b26;
  text-align: center;
  white-space: nowrap;
  overflow: hidden;
}

.tunnel-vignette {
  position: absolute;
  inset: 0;
  pointer-events: none;
  background:
    radial-gradient(120% 90% at 50% 44%, transparent 52%, rgba(4, 8, 5, 0.88) 100%),
    linear-gradient(180deg, rgba(6, 11, 8, 0.65), transparent 22%, transparent 78%, rgba(6, 11, 8, 0.75));
}

.tunnel-head {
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

.t-kicker {
  margin: 0;
  font-size: 11px;
  letter-spacing: 0.34em;
  color: var(--xq-amber);
}

.t-title {
  margin: 12px 0 8px;
  font-family: var(--xq-serif);
  font-size: clamp(28px, 3.8vw, 42px);
  letter-spacing: 0.16em;
  color: #fffdf7;
}

.t-sub {
  margin: 0;
  font-size: 12px;
  letter-spacing: 0.16em;
  color: rgba(245, 241, 230, 0.42);
}

.tunnel-tools {
  position: absolute;
  right: max(20px, calc((100vw - 1440px) / 2 + 20px));
  top: 20px;
  z-index: 6;
}

.tunnel-stage .mode-switch,
.list-view .mode-switch {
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

.list-view .tunnel-tools {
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

/* ---------- 详情 ---------- */
.detail-overlay {
  position: fixed;
  inset: 0;
  z-index: 95;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 28px;
  background: rgba(5, 10, 7, 0.78);
  backdrop-filter: blur(8px);
}

.detail-panel {
  position: relative;
  display: grid;
  grid-template-columns: minmax(0, 1.15fr) minmax(0, 1fr);
  width: min(1040px, 100%);
  max-height: calc(100vh - 56px);
  border: 1px solid rgba(217, 160, 91, 0.28);
  background: linear-gradient(165deg, #0f2518 0%, #0a1710 100%);
  box-shadow: 0 40px 100px rgba(0, 0, 0, 0.6);
  overflow: hidden;
}

.detail-close {
  position: absolute;
  top: 14px;
  right: 14px;
  z-index: 3;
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

.detail-close:hover {
  color: #fffdf7;
  border-color: rgba(245, 241, 230, 0.5);
}

.detail-stage {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px 40px;
  background:
    radial-gradient(520px 400px at 50% 42%, rgba(34, 74, 52, 0.42), transparent 70%),
    #0a130e;
}

.detail-frame {
  width: min(76%, 400px);
  padding: 12px;
  background: #ece6d8;
  border: 1px solid rgba(120, 95, 60, 0.5);
  box-shadow: 0 30px 70px rgba(0, 0, 0, 0.6);
}

.detail-frame img {
  display: block;
  width: 100%;
  aspect-ratio: 10 / 13;
  object-fit: cover;
}

.detail-info {
  display: flex;
  flex-direction: column;
  gap: 14px;
  padding: 46px 42px 36px;
  overflow-y: auto;
}

.detail-name {
  margin: 0;
  font-family: var(--xq-serif);
  font-size: 30px;
  letter-spacing: 0.1em;
  color: #fffdf7;
}

.detail-desc {
  margin: 0;
  font-size: 14px;
  line-height: 1.95;
  color: rgba(245, 241, 230, 0.62);
}

.detail-note {
  margin: 0;
  font-size: 12px;
  letter-spacing: 0.12em;
  color: rgba(245, 241, 230, 0.32);
}

.detail-nav {
  display: flex;
  gap: 10px;
  margin-top: auto;
  padding-top: 22px;
  border-top: 1px dashed rgba(245, 241, 230, 0.14);
}

.nav-btn {
  padding: 9px 18px;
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
.art-fade-enter-active,
.art-fade-leave-active {
  transition: opacity 0.25s ease;
}

.art-fade-enter-active .detail-panel,
.art-fade-leave-active .detail-panel {
  transition: transform 0.3s ease;
}

.art-fade-enter-from,
.art-fade-leave-to {
  opacity: 0;
}

.art-fade-enter-from .detail-panel,
.art-fade-leave-to .detail-panel {
  transform: translateY(14px) scale(0.985);
}

/* ---------- 响应式 ---------- */
@media (max-width: 980px) {
  .detail-panel {
    grid-template-columns: 1fr;
    overflow-y: auto;
  }

  .detail-stage {
    padding: 40px 32px 20px;
  }

  .detail-info {
    padding: 24px 32px 32px;
    overflow: visible;
  }

  .detail-nav {
    margin-top: 8px;
  }

  .list-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 26px 20px;
  }
}

@media (max-width: 640px) {
  .detail-overlay {
    padding: 14px;
  }

  .list-grid {
    grid-template-columns: 1fr;
  }
}
</style>
