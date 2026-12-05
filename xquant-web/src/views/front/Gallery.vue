<template>
  <div class="memoir-page">
    <header class="memoir-bar">
      <div class="bar-title">
        <span class="m-kicker">RIDGE · PHOTO MEMOIR</span>
        <h1 class="m-title">影像回忆录</h1>
      </div>
      <div class="bar-meta">
        <span v-if="!loading && photos.length" class="m-count">
          {{ photos.length }} 张<template v-if="years.length > 1"> · {{ years.length }} 个年份</template>
        </span>
        <nav v-if="years.length > 1" class="year-nav">
          <button v-for="y in years" :key="y.year" type="button" class="year-chip" @click="jumpYear(y.year)">
            {{ y.year }}
          </button>
        </nav>
      </div>
    </header>

    <div v-if="loading" class="memoir-state xq-container">
      <el-skeleton :rows="8" animated />
    </div>

    <div v-else-if="loadError" class="memoir-state xq-container">
      <p class="state-text">照片加载失败，请稍后重试</p>
      <el-button type="primary" plain size="small" @click="load">重新加载</el-button>
    </div>

    <div v-else-if="!photos.length" class="memoir-state xq-container">
      <svg class="state-ridge" viewBox="0 0 120 34" aria-hidden="true">
        <path d="M2 31 L30 6 L46 20 L64 2 L82 26 L96 10 L118 30" fill="none" stroke="currentColor"
          stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
      </svg>
      <p class="state-text">还没有照片</p>
      <p class="state-hint">登录后台「相册管理」上传第一组照片，这里就会按年份生成你的回忆录</p>
    </div>

    <template v-else>
      <template v-for="y in years" :key="y.year">
        <section class="year-scene" :data-year="y.year">
          <div class="scene-head">
            <div class="scene-titles">
              <p class="scene-kicker">YEAR IN REVIEW · 年度回忆</p>
              <h2 class="band-year">{{ y.year }}</h2>
            </div>
            <span class="band-count">{{ y.count }} 张</span>
            <span class="band-line" aria-hidden="true"></span>
            <button type="button" class="explore-btn" @click="openBrowse(y)">
              <span class="explore-dot"></span>环形浏览
            </button>
            <span class="scene-hint">自动流动 · 悬停暂停</span>
          </div>
          <div class="reel-rows">
            <div v-for="(row, ri) in y.reelRows" :key="ri" class="reel-row"
              @pointerenter="pauseRow" @pointerleave="resumeRow">
              <div class="reel-track" :data-dir="ri % 2 === 0 ? 1 : -1" :data-speed="ri % 2 === 0 ? 34 : 44">
                <button v-for="p in row" :key="p.id" type="button" class="reel-item" @click="openDetail(p)">
                  <img :src="ossThumb(p.imageUrl, 320)" :alt="p.title || '照片'" loading="lazy" decoding="async"
                    @load="onReelImgLoad" @error="onImgError($event, p.imageUrl)" />
                </button>
              </div>
            </div>
          </div>
          <div class="scene-foot">下滑浏览 {{ y.year }} 月度影像 ↓</div>
        </section>

        <section class="months-scene">
          <div class="scene-head months-scene-head">
            <div class="scene-titles">
              <p class="scene-kicker">MONTHLY · 月度影像</p>
              <h2 class="months-title">{{ y.year }} 年</h2>
            </div>
            <span class="band-count">{{ y.months.length }} 个月</span>
            <span class="band-line" aria-hidden="true"></span>
          </div>

          <div v-for="m in y.months" :key="`${y.year}-${m.month}`" class="month-block">
            <div class="month-head">
              <span class="month-label">{{ m.label }}</span>
              <span class="month-count">{{ m.items.length }} 张</span>
              <span class="month-line" aria-hidden="true"></span>
            </div>
            <div class="wall">
              <button v-for="p in m.items" :key="p.id" type="button" class="wall-item"
                :class="{ 'is-live': !!p.videoUrl }" :title="p.title || p.shotDate || ''"
                @click="openDetail(p)">
                <template v-if="p.videoUrl">
                  <span class="live-box">
                    <img :src="ossThumb(p.imageUrl)" :alt="p.title || '照片'" loading="lazy" decoding="async"
                      @load="onImgLoad" @error="onImgError($event, p.imageUrl)" />
                    <video class="wall-video" :src="p.videoUrl" :poster="ossThumb(p.imageUrl)" muted loop
                      playsinline preload="none" @mouseenter="playLive" @mouseleave="resetLive"></video>
                  </span>
                  <span class="live-badge">LIVE</span>
                </template>
                <img v-else :src="ossThumb(p.imageUrl)" :alt="p.title || '照片'" loading="lazy" decoding="async"
                  @load="onImgLoad" @error="onImgError($event, p.imageUrl)" />
              </button>
            </div>
          </div>
        </section>
      </template>

      <footer class="memoir-foot xq-container">
        <svg width="36" height="13" viewBox="0 0 36 13" aria-hidden="true">
          <path d="M1 11.5 L9 2 L14 7.5 L19 0.8 L24.5 11.5 L28.5 5 L35 11.5" fill="none" stroke="currentColor"
            stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" />
        </svg>
        <span>Ridge · 每一帧，都是走过的路</span>
      </footer>
    </template>
  </div>

  <!-- 照片详情 -->
  <Teleport to="body">
    <Transition name="photo-fade">
      <div v-if="current" class="photo-overlay" @click.self="closeDetail">
        <div class="photo-topbar">
          <span class="photo-brand">RIDGE · PHOTO MEMOIR</span>
          <span class="photo-counter">{{ currentNo }} / {{ totalNo }}</span>
          <button type="button" class="photo-close" aria-label="关闭" @click="closeDetail">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.8"
              stroke-linecap="round" aria-hidden="true">
              <path d="M6 6l12 12M18 6L6 18" />
            </svg>
          </button>
        </div>

        <div class="photo-stage">
          <div class="photo-frame">
            <span v-if="current.videoUrl" class="detail-live" :class="{ 'is-playing': livePlaying }"
              @mousedown.prevent="startLive"
              @mouseup="stopLive" @mouseleave="stopLive"
              @touchstart.prevent="startLive"
              @touchend="stopLive" @touchcancel="stopLive">
              <img :src="ossThumb(current.imageUrl, 1600)" :alt="current.title || '照片'"
                @error="onImgError($event, current.imageUrl)" />
              <video ref="detailVideo" :key="current.id" :src="current.videoUrl"
                :poster="ossThumb(current.imageUrl, 1600)" muted loop playsinline preload="metadata"></video>
              <span class="live-hint">{{ isTouchDevice ? '长按查看实况' : '按住查看实况' }}</span>
            </span>
            <img v-else :key="current.id" :src="ossThumb(current.imageUrl, 1600)" :alt="current.title || '照片'"
              @error="onImgError($event, current.imageUrl)" />
          </div>
        </div>

        <div class="photo-info">
          <div class="photo-meta">
            <span v-if="current.shotDate" class="meta-chip">{{ current.shotDate }}</span>
            <span v-if="current.location" class="meta-chip">{{ current.location }}</span>
          </div>
          <h2 class="photo-title">{{ current.title || '未命名照片' }}</h2>
          <p v-if="current.description" class="photo-desc">{{ current.description }}</p>
          <div class="photo-nav">
            <button type="button" class="nav-btn" @click="step(-1)">← 上一张</button>
            <button type="button" class="nav-btn" @click="step(1)">下一张 →</button>
            <span class="nav-hint">ESC 关闭 · ←/→ 切换</span>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>

  <!-- 环形浏览 -->
  <Teleport to="body">
    <Transition name="browse-fade">
      <div v-if="browse.open" class="browse-overlay">
        <button type="button" class="browse-close" aria-label="关闭" @click="closeBrowse">✕</button>

        <Transition name="phase">
          <section v-if="browse.phase === 'ring'" key="ring" class="ring-stage">
            <div class="ring-head">
              <p class="ring-kicker">YEAR IN REVIEW · {{ browse.year }}</p>
              <h2 class="ring-title">影像环游</h2>
            </div>
            <div class="ring-viewport">
              <div ref="ringSpinEl" class="ring-stage3d">
                <div v-for="(p, i) in ringPhotos" :key="p.id" :ref="(el) => setRingCard(el, i)" class="ring-card">
                  <img :src="ossThumb(p.imageUrl, 320)" alt="" decoding="async" />
                </div>
              </div>
            </div>
            <p class="ring-hint">即将展开为照片墙…</p>
          </section>

          <section v-else key="grid" class="browse-grid-view">
            <header class="browse-head">
              <div>
                <p class="scene-kicker">YEAR IN REVIEW · {{ browse.year }}</p>
                <h2 class="browse-title">
                  {{ browse.month === 'all' ? '全部影像' : monthLabelOf(browse.month) }}<em>{{ gridPhotos.length }} 张</em>
                </h2>
              </div>
              <div class="month-chips">
                <button type="button" class="chip" :class="{ active: browse.month === 'all' }"
                  @click="browse.month = 'all'">全部<em>{{ browse.photos.length }}</em></button>
                <button v-for="m in browseMonths" :key="m.month" type="button" class="chip"
                  :class="{ active: browse.month === m.month }" @click="browse.month = m.month">
                  {{ m.label }}<em>{{ m.items.length }}</em>
                </button>
              </div>
            </header>
            <div class="browse-scroll">
              <div :key="browse.month" class="browse-grid">
                <button v-for="(p, idx) in gridPhotos" :key="p.id" type="button" class="browse-cell"
                  :style="{ animationDelay: Math.min(idx, 30) * 16 + 'ms' }" @click="openDetail(p)">
                  <img :src="ossThumb(p.imageUrl)" :alt="p.title || '照片'" loading="lazy" decoding="async"
                    @load="onImgLoad" @error="onImgError($event, p.imageUrl)" />
                  <span v-if="p.videoUrl" class="live-badge">LIVE</span>
                </button>
              </div>
            </div>
          </section>
        </Transition>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { getGalleryPhotosApi } from '../../api'

const loading = ref(true)
const loadError = ref(false)
const photos = ref([])
const isTouchDevice = window.matchMedia?.('(pointer: coarse)').matches ?? false

const ossThumb = (url, width = 480) =>
  url && url.includes('aliyuncs.com') && !url.includes('x-oss-process')
    ? `${url}?x-oss-process=image/resize,w_${width}/quality,q_80`
    : url

const load = async () => {
  loading.value = true
  loadError.value = false
  try {
    const data = await getGalleryPhotosApi()
    photos.value = Array.isArray(data) ? data : []
  } catch (e) {
    loadError.value = true
  } finally {
    loading.value = false
  }
}

const years = computed(() => {
  const map = new Map()
  for (const photo of photos.value) {
    const year = photo.shotDate ? photo.shotDate.slice(0, 4) : '未标年份'
    const month = photo.shotDate ? photo.shotDate.slice(0, 7) : 'unknown'
    if (!map.has(year)) map.set(year, new Map())
    const months = map.get(year)
    if (!months.has(month)) months.set(month, [])
    months.get(month).push(photo)
  }
  const result = [...map.entries()].map(([year, monthMap]) => {
    const months = [...monthMap.entries()]
      .map(([month, items]) => ({
        month,
        label: month === 'unknown' ? '未标月份' : `${Number(month.slice(5))} 月`,
        items: items.slice().sort((a, b) => (a.shotDate || '').localeCompare(b.shotDate || '') || a.id - b.id)
      }))
      .sort((a, b) => {
        if (a.month === 'unknown') return 1
        if (b.month === 'unknown') return -1
        return a.month.localeCompare(b.month)
      })
    const count = months.reduce((sum, m) => sum + m.items.length, 0)
    const all = months.flatMap((m) => m.items)
    const buckets = [[], [], []]
    all.forEach((p, i) => buckets[i % 3].push(p))
    const reelRows = buckets.filter((row) => row.length)
    return { year, count, months, reelRows }
  })
  result.sort((a, b) => {
    if (a.year === '未标年份') return 1
    if (b.year === '未标年份') return -1
    return b.year.localeCompare(a.year)
  })
  return result
})

const flatPhotos = computed(() => years.value.flatMap((y) => y.months.flatMap((m) => m.items)))

const reelMaxCache = new WeakMap()
const reelPaused = new WeakSet()
const scenesInView = new Set()
let sceneObserver = null
let reelResizeObserver = null
let measureScheduled = false

const measureReels = () => {
  measureScheduled = false
  document.querySelectorAll('.reel-track').forEach((track) => {
    const row = track.parentElement
    reelMaxCache.set(track, Math.max(0, track.scrollWidth - (row?.clientWidth || 0)))
  })
}
const scheduleMeasure = () => {
  if (!measureScheduled) {
    measureScheduled = true
    requestAnimationFrame(measureReels)
  }
}

const pauseRow = (e) => {
  const track = e.currentTarget.querySelector('.reel-track')
  if (track) reelPaused.add(track)
}
const resumeRow = (e) => {
  const track = e.currentTarget.querySelector('.reel-track')
  if (track) reelPaused.delete(track)
}

let reelRaf = 0
let reelLastTs = 0
const tickReels = (ts) => {
  reelRaf = requestAnimationFrame(tickReels)
  if (!reelLastTs) {
    reelLastTs = ts
    return
  }
  const dt = Math.min(64, ts - reelLastTs)
  reelLastTs = ts
  if (document.hidden || current.value || !scenesInView.size) return
  document.querySelectorAll('.reel-row').forEach((row) => {
    const scene = row.closest('.year-scene')
    if (!scene || !scenesInView.has(scene)) return
    const track = row.querySelector('.reel-track')
    if (!track || reelPaused.has(track)) return
    const max = reelMaxCache.get(track) || 0
    if (max <= 0) return
    const speed = Number(track.dataset.speed || 38)
    const dir = Number(track.dataset.dir || 1)
    let pos = (Number(track.dataset.pos) || 0) + (speed * dt) / 1000
    const span = max * 2
    if (pos > span) pos -= span
    track.dataset.pos = pos
    const tri = pos <= max ? pos : span - pos
    const x = dir > 0 ? -tri : -(max - tri)
    track.style.transform = `translateX(${x.toFixed(1)}px)`
  })
}

const onImgLoad = (e) => {
  e.currentTarget.classList.add('is-loaded')
}

const onReelImgLoad = (e) => {
  e.currentTarget.classList.add('is-loaded')
  scheduleMeasure()
}

const playLive = (e) => {
  e.currentTarget.play().catch(() => {})
}
const resetLive = (e) => {
  const video = e.currentTarget
  video.pause()
  video.currentTime = 0
}

const onImgError = (e, originalUrl) => {
  const img = e.currentTarget
  if (img.dataset.fallback || !originalUrl) return
  img.dataset.fallback = '1'
  img.src = originalUrl
}

const jumpYear = (year) => {
  document.querySelector(`[data-year="${year}"]`)?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

/* ---------- 环形浏览 ---------- */
const browse = reactive({ open: false, year: '', phase: 'ring', month: 'all', photos: [] })
let ringTimer = 0
let ringStopTimer = 0

/** 环上最多放多少张：太多会挤成一团，28 张刚好可读 */
const ringMax = ref(14)
const ringPhotos = computed(() => {
  const total = browse.photos.length
  if (!total) return []
  const n = Math.min(ringMax.value, total)
  if (total === n) return browse.photos.slice()
  const out = new Array(n)
  for (let i = 0; i < n; i++) out[i] = browse.photos[Math.floor((i * total) / n)]
  return out
})

const ringSpinEl = ref(null)
const ringCards = []
const setRingCard = (el, i) => {
  ringCards[i] = el || null
}

/**
 * 半弧形照片带：所有卡片正面朝观众，沿一条圆弧排布 —— 弧心在屏幕后下方，
 * 于是中间那张最低最近（放大、清晰），两端向上翘起并后退（缩小、淡出）。
 * 卡片沿弧线持续流动，走到一端时在淡出处回卷到另一端，看不到跳帧。
 */
const ringGeo = { R: 700, span: 146, step: 1, rise: 200, cosHalf: 0.9, yOffset: 100, scale: 1, halfDeg: 73 }
const syncRingGeometry = () => {
  const n = Math.max(1, ringPhotos.value.length)
  const vw = window.innerWidth
  const compact = vw < 768
  const vpH = ringSpinEl.value?.parentElement?.clientHeight || window.innerHeight * 0.7
  const cardHalf = compact ? 56 : 100

  const span = compact ? 120 : 146
  const halfRad = ((span / 2) * Math.PI) / 180
  // 弧的横向跨度铺到屏幕两侧之外一点，半径由半张角反解
  const R = (vw * (compact ? 0.47 : 0.52)) / Math.sin(halfRad)
  // 两端相对中间抬起的像素：可用高度内尽量高，但不能让中间那张顶出可视区
  const avail = Math.max(50, vpH / 2 - cardHalf - 12)
  const rise = Math.min(avail * 2, compact ? 190 : 340)

  ringGeo.R = R
  ringGeo.span = span
  ringGeo.step = span / n
  ringGeo.halfDeg = span / 2
  ringGeo.cosHalf = Math.cos(halfRad)
  ringGeo.rise = rise
  ringGeo.yOffset = rise / 2 // 整条弧上下居中
  ringGeo.scale = avail * 2 >= 60 ? 1 : 0.8
}

let ringRaf = 0
let ringLastTs = 0
let ringStartTs = 0
let ringTravel = 0
const RING_DPS = 7.5 // 弧上流速：中段约 100px/s，约 19 秒走完一条弧

const tickRing = (ts) => {
  ringRaf = requestAnimationFrame(tickRing)
  if (document.hidden) return
  if (!ringStartTs) {
    ringStartTs = ts
    ringLastTs = ts
    return
  }
  const dt = Math.min(56, ts - ringLastTs)
  ringLastTs = ts
  const t = (ts - ringStartTs) / 1000
  const ramp = 1 - Math.exp(-t / 0.5) // 起转缓入，避免开屏突兀
  const open = 1 - Math.pow(1 - Math.min(1, t / 0.75), 3) // 场景展开缓动
  const { R, span, step, rise, cosHalf, yOffset, scale, halfDeg } = ringGeo
  ringTravel = (ringTravel + (RING_DPS * ramp * dt) / 1000) % span

  const n = ringPhotos.value.length
  if (!n) return
  const stage = ringSpinEl.value
  if (stage) stage.style.transform = `scale(${(scale * (0.86 + 0.14 * open)).toFixed(4)})`

  for (let i = 0; i < n; i++) {
    const el = ringCards[i]
    if (!el) continue
    const rel = ((((i * step - ringTravel) % span) + span) % span) - span / 2
    const rad = (rel * Math.PI) / 180
    const c = Math.cos(rad)
    const x = R * Math.sin(rad)
    const z = R * (c - 1) // 中间 0（最近），两端负数（后退）
    const y = (-rise * (1 - c)) / (1 - cosHalf) + yOffset
    el.style.transform = `translate3d(${x.toFixed(1)}px, ${y.toFixed(1)}px, ${z.toFixed(1)}px)`
    // 两端淡出，正好让回卷的那一下看不见；再叠一层随弧深度的明暗
    const edge = Math.min(1, Math.max(0, (halfDeg - Math.abs(rel)) / (span * 0.14)))
    const ease = edge * edge * (3 - 2 * edge)
    const enter = Math.min(1, Math.max(0, (t - i * 0.03) / 0.45))
    el.style.opacity = (Math.pow(ease, 1.6) * (0.55 + 0.45 * c) * enter).toFixed(3)
  }
}

const stopRing = () => {
  if (ringRaf) cancelAnimationFrame(ringRaf)
  ringRaf = 0
}

const startRing = () => {
  stopRing()
  ringTravel = 0
  ringLastTs = 0
  ringStartTs = 0
  syncRingGeometry()
  ringRaf = requestAnimationFrame(tickRing)
}

const browseMonths = computed(
  () => years.value.find((y) => y.year === browse.year)?.months || []
)
const gridPhotos = computed(() => {
  if (browse.month === 'all') return browse.photos
  return browseMonths.value.find((m) => m.month === browse.month)?.items || []
})
const monthLabelOf = (month) => browseMonths.value.find((m) => m.month === month)?.label || ''

const openBrowse = (y) => {
  browse.year = y.year
  browse.photos = y.months.flatMap((m) => m.items)
  browse.phase = 'ring'
  browse.month = 'all'
  ringMax.value = window.innerWidth < 768 ? 6 : 14
  ringCards.length = 0 // 先清空，DOM 挂载时由函数式 ref 重新登记
  browse.open = true
  clearTimeout(ringTimer)
  clearTimeout(ringStopTimer)
  nextTick(() => {
    startRing()
    ringTimer = setTimeout(() => {
      browse.phase = 'grid' // 交叉淡出：环放大消散，照片墙推入，不再硬切
      ringStopTimer = setTimeout(stopRing, 1400)
    }, 2600)
  })
}
const closeBrowse = () => {
  browse.open = false
  clearTimeout(ringTimer)
  clearTimeout(ringStopTimer)
  stopRing()
}

const current = ref(null)
const detailVideo = ref(null)
const livePlaying = ref(false)
const currentIndex = computed(() =>
  current.value ? flatPhotos.value.findIndex((p) => p.id === current.value.id) : -1
)
const currentNo = computed(() => String(currentIndex.value + 1).padStart(2, '0'))
const totalNo = computed(() => String(flatPhotos.value.length).padStart(2, '0'))

const startLive = async () => {
  const video = detailVideo.value
  if (!video) return
  video.currentTime = 0
  video.muted = false
  livePlaying.value = true
  try {
    await video.play()
  } catch {
    video.muted = true
    video.play().catch(() => {})
  }
}

const stopLive = () => {
  const video = detailVideo.value
  livePlaying.value = false
  if (!video) return
  video.pause()
  video.currentTime = 0
}

const openDetail = (photo) => {
  current.value = photo
  livePlaying.value = false
}

watch(current, () => {
  if (!current.value) livePlaying.value = false
})
const closeDetail = () => {
  current.value = null
}
const step = (dir) => {
  const len = flatPhotos.value.length
  if (!len) return
  const next = (currentIndex.value + dir + len) % len
  current.value = flatPhotos.value[next]
}

const onKeydown = (e) => {
  if (!current.value) {
    if (browse.open && e.key === 'Escape') closeBrowse()
    return
  }
  if (e.key === 'Escape') current.value = null
  else if (e.key === 'ArrowLeft') step(-1)
  else if (e.key === 'ArrowRight') step(1)
}

onMounted(async () => {
  window.addEventListener('keydown', onKeydown)
  sceneObserver = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) scenesInView.add(entry.target)
        else scenesInView.delete(entry.target)
      })
    },
    { rootMargin: '120px' }
  )
  reelResizeObserver = new ResizeObserver(scheduleMeasure)
  await load()
  await nextTick()
  document.querySelectorAll('.year-scene').forEach((el) => sceneObserver.observe(el))
  document.querySelectorAll('.reel-track').forEach((el) => reelResizeObserver.observe(el))
  measureReels()
  reelRaf = requestAnimationFrame(tickReels)
})

onBeforeUnmount(() => {
  window.removeEventListener('keydown', onKeydown)
  sceneObserver?.disconnect()
  reelResizeObserver?.disconnect()
  cancelAnimationFrame(reelRaf)
  clearTimeout(ringTimer)
  clearTimeout(ringStopTimer)
  stopRing()
})
</script>

<style scoped>
.memoir-page {
  background:
    radial-gradient(1000px 500px at 78% -8%, rgba(28, 62, 44, 0.4), transparent 62%),
    linear-gradient(180deg, #081009 0%, #0b1410 40%, #060b08 100%);
  min-height: calc(100vh - 64px);
  color: rgba(245, 241, 230, 0.8);
  padding-bottom: 20px;
}

/* ---------- 头部（紧凑栏） ---------- */
.memoir-bar {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px 28px;
  flex-wrap: wrap;
  padding: 22px 24px 6px;
}

.m-kicker {
  display: block;
  margin: 0 0 6px;
  font-size: 10.5px;
  letter-spacing: 0.3em;
  color: var(--xq-amber);
}

.m-title {
  margin: 0;
  font-family: var(--xq-serif);
  font-size: clamp(24px, 2.6vw, 30px);
  letter-spacing: 0.12em;
  line-height: 1.2;
  color: #fffdf7;
}

.bar-meta {
  display: flex;
  align-items: center;
  gap: 12px 18px;
  flex-wrap: wrap;
  padding-bottom: 2px;
}

.m-count {
  font-size: 12px;
  letter-spacing: 0.12em;
  color: rgba(245, 241, 230, 0.42);
}

.year-nav {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.year-chip {
  padding: 6px 16px;
  border: 1px solid rgba(245, 241, 230, 0.2);
  border-radius: 999px;
  background: none;
  font-family: var(--xq-mono);
  font-size: 12.5px;
  letter-spacing: 0.1em;
  color: rgba(245, 241, 230, 0.6);
  cursor: pointer;
  transition: border-color 0.2s, color 0.2s;
}

.year-chip:hover {
  border-color: var(--xq-amber);
  color: #f0c489;
}

/* ---------- 状态 ---------- */
.memoir-state {
  padding: 60px 20px 100px;
  text-align: center;
}

.state-ridge {
  width: 104px;
  color: var(--xq-primary);
  opacity: 0.4;
  margin-bottom: 10px;
}

.state-text {
  margin: 8px 0;
  font-size: 15px;
  color: rgba(245, 241, 230, 0.6);
}

.state-hint {
  margin: 0 0 16px;
  font-size: 12.5px;
  color: rgba(245, 241, 230, 0.32);
}

/* ---------- 年度回忆（独立全屏场景） ---------- */
.year-scene {
  min-height: calc(100vh - 64px);
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 26px;
  padding: 34px 0 26px;
  border-top: 1px solid rgba(245, 241, 230, 0.05);
}

.scene-head {
  display: flex;
  align-items: flex-end;
  gap: 14px;
  padding: 0 24px;
}

.scene-kicker {
  margin: 0 0 8px;
  font-size: 10.5px;
  letter-spacing: 0.3em;
  color: var(--xq-amber);
}

.band-year {
  margin: 0;
  font-family: var(--xq-serif);
  font-size: clamp(30px, 3.4vw, 44px);
  letter-spacing: 0.08em;
  line-height: 1;
  color: #fffdf7;
}

.band-count {
  font-size: 12px;
  letter-spacing: 0.14em;
  color: rgba(245, 241, 230, 0.4);
  padding-bottom: 4px;
}

.band-line {
  flex: 1;
  height: 1px;
  margin-bottom: 12px;
  background: linear-gradient(90deg, rgba(217, 160, 91, 0.4), rgba(245, 241, 230, 0.06));
}

.scene-hint {
  margin-bottom: 4px;
  font-size: 11px;
  letter-spacing: 0.16em;
  color: rgba(245, 241, 230, 0.3);
  white-space: nowrap;
}

.reel-rows {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.reel-row {
  overflow: hidden;
  width: 100%;
}

.reel-track {
  display: flex;
  gap: 16px;
  width: max-content;
  will-change: transform;
}

.reel-item {
  flex: none;
  height: 210px;
  padding: 7px;
  border: none;
  background: #ece6d8;
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.38);
  cursor: zoom-in;
  transition: box-shadow 0.2s;
}

.reel-item:hover {
  box-shadow: 0 16px 36px rgba(217, 160, 91, 0.26);
}

.reel-item img {
  display: block;
  height: 100%;
  width: auto;
  min-width: 84px;
  max-width: 520px;
  object-fit: cover;
  opacity: 0;
  transition: opacity 0.35s ease;
  background: #d8d1c0;
}

.reel-item img.is-loaded {
  opacity: 1;
}

.scene-foot {
  text-align: center;
  font-size: 11px;
  letter-spacing: 0.3em;
  color: rgba(245, 241, 230, 0.3);
}

/* ---------- 月度影像（独立分区） ---------- */
.months-scene {
  border-top: 1px dashed rgba(245, 241, 230, 0.16);
  padding: 10px 0 26px;
}

.months-scene-head {
  padding-top: 34px;
}

.months-title {
  margin: 0;
  font-family: var(--xq-serif);
  font-size: clamp(22px, 2.4vw, 30px);
  letter-spacing: 0.1em;
  color: #fffdf7;
}

.month-block {
  padding-top: 12px;
}

.month-head {
  display: flex;
  align-items: baseline;
  gap: 10px;
  padding: 8px 24px 10px;
}

.month-label {
  font-family: var(--xq-serif);
  font-size: 16px;
  letter-spacing: 0.16em;
  color: rgba(240, 196, 137, 0.9);
}

.month-count {
  font-size: 11.5px;
  letter-spacing: 0.12em;
  color: rgba(245, 241, 230, 0.35);
}

.month-line {
  flex: 1;
  height: 1px;
  background: rgba(245, 241, 230, 0.08);
}

/* ---------- 瀑布流照片墙（无重复） ---------- */
.wall {
  columns: 6 190px;
  column-gap: 12px;
  padding: 0 24px 18px;
}

.wall-item {
  position: relative;
  display: block;
  width: 100%;
  margin: 0 0 12px;
  padding: 5px;
  border: none;
  background: #ece6d8;
  box-shadow: 0 10px 26px rgba(0, 0, 0, 0.35);
  cursor: zoom-in;
  break-inside: avoid;
  transition: transform 0.22s ease, box-shadow 0.22s ease;
}

.live-box {
  position: relative;
  display: block;
}

.wall-video {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  opacity: 0;
  transition: opacity 0.25s ease;
  background: transparent;
}

.wall-item.is-live:hover .wall-video {
  opacity: 1;
}

.live-badge {
  position: absolute;
  top: 10px;
  left: 10px;
  padding: 2px 7px;
  border-radius: 3px;
  border: 1px solid rgba(240, 196, 137, 0.55);
  background: rgba(11, 20, 16, 0.72);
  font-size: 9px;
  letter-spacing: 0.18em;
  color: #f0c489;
  pointer-events: none;
}

.wall-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 16px 34px rgba(217, 160, 91, 0.22);
}

.wall-item img {
  display: block;
  width: 100%;
  height: auto;
  min-height: 60px;
  object-fit: cover;
  opacity: 0;
  transition: opacity 0.35s ease;
}

.wall-item img.is-loaded {
  opacity: 1;
}

/* ---------- 底部 ---------- */
.memoir-foot {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding-top: 40px;
  padding-bottom: 36px;
  font-size: 12.5px;
  letter-spacing: 0.12em;
  color: rgba(245, 241, 230, 0.35);
}

.memoir-foot svg {
  color: rgba(245, 241, 230, 0.4);
}

/* ---------- 照片详情 ---------- */
.photo-overlay {
  position: fixed;
  inset: 0;
  z-index: 95;
  background: rgba(3, 6, 4, 0.93);
  display: flex;
  flex-direction: column;
}

.photo-topbar {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 16px 26px;
}

.photo-brand {
  font-size: 11.5px;
  letter-spacing: 0.26em;
  color: rgba(245, 241, 230, 0.6);
}

.photo-counter {
  margin-left: auto;
  font-family: var(--xq-mono);
  font-size: 12.5px;
  letter-spacing: 0.12em;
  color: rgba(240, 196, 137, 0.85);
}

.photo-close {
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

.photo-close:hover {
  color: #fffdf7;
  border-color: rgba(245, 241, 230, 0.5);
}

.photo-stage {
  flex: 1;
  min-height: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 8px 60px;
}

.photo-frame {
  max-width: min(1200px, 92vw);
  max-height: 100%;
  padding: 14px;
  background: #ece6d8;
  box-shadow: 0 46px 120px rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
}

.photo-frame img {
  display: block;
  max-width: 100%;
  max-height: calc(100vh - 290px);
  object-fit: contain;
}

.detail-live {
  position: relative;
  display: block;
  line-height: 0;
  overflow: hidden;
  cursor: pointer;
  touch-action: none;
  -webkit-touch-callout: none;
  user-select: none;
}

.detail-live video {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  background: transparent;
  opacity: 0;
  visibility: hidden;
  transition: opacity 0.15s ease;
}

.detail-live.is-playing video {
  opacity: 1;
  visibility: visible;
}

.live-hint {
  position: absolute;
  left: 50%;
  bottom: 16px;
  transform: translateX(-50%);
  display: inline-flex;
  align-items: center;
  gap: 7px;
  padding: 5px 13px 5px 9px;
  border-radius: 999px;
  background: rgba(8, 14, 10, 0.55);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.28);
  font-size: 10.5px;
  letter-spacing: 0.12em;
  color: rgba(245, 241, 230, 0.82);
  pointer-events: none;
  transition: opacity 0.2s ease;
  white-space: nowrap;
}

.live-hint::before {
  content: '';
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: radial-gradient(circle at 35% 35%, #f5d9a8, #c9954f);
  animation: live-pulse 2.2s ease-in-out infinite;
}

@keyframes live-pulse {
  0%,
  100% {
    box-shadow: 0 0 0 3px rgba(240, 196, 137, 0.16);
  }
  50% {
    box-shadow: 0 0 0 5px rgba(240, 196, 137, 0.05);
  }
}

.detail-live.is-playing .live-hint {
  opacity: 0;
}

.photo-info {
  flex: none;
  padding: 10px 8vw 34px;
}

.photo-meta {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.meta-chip {
  padding: 3px 10px;
  border: 1px solid rgba(245, 241, 230, 0.22);
  border-radius: 999px;
  font-size: 11.5px;
  letter-spacing: 0.1em;
  color: rgba(245, 241, 230, 0.6);
}

.photo-title {
  margin: 12px 0 8px;
  font-family: var(--xq-serif);
  font-size: clamp(22px, 2.6vw, 32px);
  letter-spacing: 0.1em;
  color: #fffdf7;
}

.photo-desc {
  margin: 0 0 16px;
  max-width: 720px;
  font-size: 13.5px;
  line-height: 1.9;
  color: rgba(245, 241, 230, 0.55);
}

.photo-nav {
  display: flex;
  align-items: center;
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

.nav-hint {
  margin-left: 8px;
  font-size: 11px;
  letter-spacing: 0.08em;
  color: rgba(245, 241, 230, 0.3);
}

/* ---------- 过渡 ---------- */
.photo-fade-enter-active,
.photo-fade-leave-active {
  transition: opacity 0.26s ease;
}

.photo-fade-enter-active .photo-frame,
.photo-fade-leave-active .photo-frame {
  transition: transform 0.32s cubic-bezier(0.22, 0.61, 0.36, 1);
}

.photo-fade-enter-from,
.photo-fade-leave-to {
  opacity: 0;
}

.photo-fade-enter-from .photo-frame,
.photo-fade-leave-to .photo-frame {
  transform: scale(0.94);
}

/* ---------- 环形浏览入口 ---------- */
.explore-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 2px;
  padding: 7px 16px;
  border-radius: 999px;
  border: 1px solid rgba(240, 196, 137, 0.55);
  background: rgba(240, 196, 137, 0.08);
  color: #f0c489;
  font-size: 12px;
  letter-spacing: 0.14em;
  cursor: pointer;
  transition: background 0.2s, border-color 0.2s;
}

.explore-btn:hover {
  background: rgba(240, 196, 137, 0.16);
  border-color: #f0c489;
}

.explore-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: radial-gradient(circle at 35% 35%, #f5d9a8, #c9954f);
}

/* ---------- 环形浏览覆盖层 ---------- */
.browse-overlay {
  position: fixed;
  inset: 0;
  z-index: 90;
  background: rgba(3, 6, 4, 0.96);
  color: rgba(245, 241, 230, 0.85);
  overflow: hidden;
}

.browse-close {
  position: absolute;
  top: 18px;
  right: 22px;
  z-index: 5;
  width: 34px;
  height: 34px;
  border-radius: 50%;
  border: 1px solid rgba(245, 241, 230, 0.25);
  background: rgba(11, 20, 16, 0.5);
  color: rgba(245, 241, 230, 0.8);
  font-size: 14px;
  cursor: pointer;
}

.browse-close:hover {
  color: #fff;
  border-color: rgba(245, 241, 230, 0.6);
}

.browse-fade-enter-active {
  transition: opacity 0.42s ease-out;
}

.browse-fade-leave-active {
  transition: opacity 0.34s ease-in;
}

.browse-fade-enter-from,
.browse-fade-leave-to {
  opacity: 0;
}

/* 环形阶段 */
.ring-stage {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 5.5vh 0 6vh;
  overflow: hidden;
}

.ring-head {
  position: relative;
  z-index: 3;
  flex: none;
  text-align: center;
}

.ring-kicker {
  margin: 0;
  font-size: 10.5px;
  letter-spacing: 0.3em;
  color: var(--xq-amber);
}

.ring-title {
  margin: 6px 0 0;
  font-family: var(--xq-serif);
  font-size: clamp(24px, 3vw, 34px);
  letter-spacing: 0.16em;
  color: #fffdf7;
  text-shadow: 0 2px 24px rgba(6, 12, 8, 0.8);
}

.ring-viewport {
  flex: 1;
  min-height: 0;
  width: 100%;
  display: grid;
  place-items: center;
  perspective: 2200px;
  perspective-origin: 50% 50%;
  overflow: hidden;
}

.ring-stage3d {
  position: relative;
  width: 0;
  height: 0;
  transform-style: preserve-3d;
  will-change: transform;
}

.ring-card {
  position: absolute;
  left: 0;
  top: 0;
  width: 150px;
  height: 200px;
  margin: -100px 0 0 -75px;
  padding: 5px;
  background: #ece6d8;
  box-shadow: 0 16px 40px rgba(0, 0, 0, 0.55);
  backface-visibility: hidden;
  transform-origin: 50% 50%;
  will-change: transform, opacity;
  opacity: 0;
}

.ring-card img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.ring-hint {
  flex: none;
  margin-top: 10px;
  font-size: 11px;
  letter-spacing: 0.24em;
  color: rgba(245, 241, 230, 0.35);
}

/* 环 → 墙：环轻微推近后隐去；照片墙连同一层渐变遮罩推入，遮罩比照片先到，
   避免两层照片同时半透明造成"双重曝光"的糊感 */
.phase-enter-active {
  transition: opacity 0.42s ease-out, background-color 0.6s ease-out,
    transform 0.9s cubic-bezier(0.16, 0.84, 0.24, 1);
}

.phase-leave-active {
  transition: opacity 0.7s ease, transform 1.1s cubic-bezier(0.3, 0.8, 0.3, 1);
}

.phase-enter-from {
  opacity: 0;
  transform: scale(0.985) translateY(8px);
}

/* 比基础规则更具体，才能让遮罩从全透明开始渐变 */
.phase-enter-from.browse-grid-view {
  background-color: rgba(6, 11, 8, 0);
}

.phase-leave-to {
  opacity: 0;
  transform: scale(1.1);
}

/* 环的标题先退场，避免与照片墙标题重叠 */
.phase-leave-active .ring-head,
.phase-leave-active .ring-hint {
  opacity: 0;
  transition: opacity 0.2s ease;
}

/* 平铺阶段 */
/* 平铺阶段 */
.browse-grid-view {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  background-color: rgba(6, 11, 8, 0.95);
}

.browse-head {
  flex: none;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 14px 18px;
  flex-wrap: wrap;
  padding: 24px 26px 14px;
  border-bottom: 1px solid rgba(245, 241, 230, 0.1);
}

.browse-title {
  margin: 6px 0 0;
  font-family: var(--xq-serif);
  font-size: clamp(20px, 2.2vw, 28px);
  letter-spacing: 0.1em;
  color: #fffdf7;
}

.browse-title em {
  font-style: normal;
  font-size: 13px;
  margin-left: 10px;
  color: rgba(245, 241, 230, 0.4);
  letter-spacing: 0.1em;
}

.month-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  justify-content: flex-end;
  max-width: 62%;
}

.chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 5px 12px;
  border-radius: 999px;
  border: 1px solid rgba(245, 241, 230, 0.2);
  background: none;
  color: rgba(245, 241, 230, 0.6);
  font-size: 12px;
  letter-spacing: 0.08em;
  cursor: pointer;
  transition: border-color 0.18s, color 0.18s, background 0.18s;
}

.chip em {
  font-style: normal;
  font-size: 10.5px;
  opacity: 0.6;
}

.chip:hover {
  border-color: var(--xq-amber);
  color: #f0c489;
}

.chip.active {
  background: var(--xq-amber);
  border-color: var(--xq-amber);
  color: #14231a;
  font-weight: 600;
}

.chip.active em {
  opacity: 0.8;
}

.browse-scroll {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}

.browse-grid {
  columns: 7 170px;
  column-gap: 10px;
  padding: 18px 26px 50px;
}

.browse-cell {
  position: relative;
  display: block;
  width: 100%;
  margin: 0 0 10px;
  padding: 5px;
  border: none;
  background: #ece6d8;
  box-shadow: 0 8px 22px rgba(0, 0, 0, 0.32);
  cursor: zoom-in;
  break-inside: avoid;
  animation: cell-in 0.45s ease both;
}

@keyframes cell-in {
  from {
    opacity: 0;
    transform: translateY(12px);
  }
  to {
    opacity: 1;
    transform: none;
  }
}

.browse-cell img {
  display: block;
  width: 100%;
  height: auto;
  min-height: 60px;
  object-fit: cover;
  opacity: 0;
  transition: opacity 0.3s ease;
  background: #d8d1c0;
}

.browse-cell img.is-loaded {
  opacity: 1;
}

/* ---------- 响应式 ---------- */
@media (max-width: 1100px) {
  .wall {
    columns: 4 170px;
  }

  .browse-grid {
    columns: 5 160px;
  }
}

@media (max-width: 768px) {
  .wall {
    columns: 3 130px;
    column-gap: 9px;
    padding: 0 14px 18px;
  }

  .reel-item {
    height: 132px;
  }

  .scene-head {
    padding: 0 14px;
    flex-wrap: wrap;
  }

  .scene-hint {
    display: none;
  }

  .month-head {
    padding: 8px 14px 10px;
  }

  .explore-btn {
    padding: 6px 12px;
    font-size: 11px;
  }

  .browse-head {
    padding: 18px 16px 12px;
  }

  .month-chips {
    max-width: 100%;
    justify-content: flex-start;
  }

  .browse-grid {
    columns: 3 120px;
    padding: 14px 16px 40px;
  }

  .ring-card {
    width: 84px;
    height: 112px;
    margin: -56px 0 0 -42px;
  }

  .wall-item {
    margin-bottom: 9px;
  }

  .photo-stage {
    padding: 8px 18px;
  }

  .photo-info {
    padding: 10px 20px 28px;
  }

  .nav-hint {
    display: none;
  }
}

@media (max-width: 480px) {
  .wall {
    columns: 2 140px;
  }
}
</style>
