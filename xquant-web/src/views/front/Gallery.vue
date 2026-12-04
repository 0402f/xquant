<template>
  <div class="memoir-page">
    <header class="memoir-bar xq-container">
      <div class="bar-title">
        <span class="m-kicker">RIDGE · PHOTO MEMOIR</span>
        <h1 class="m-title">影像回忆录</h1>
      </div>
      <div class="bar-meta">
        <span v-if="!loading && photos.length" class="m-count">
          {{ photos.length }} 张<template v-if="groups.length > 1"> · {{ groups.length }} 个年份</template>
        </span>
        <nav v-if="groups.length > 1" class="year-nav">
          <button v-for="group in groups" :key="group.year" type="button" class="year-chip"
            @click="jumpYear(group.year)">
            {{ group.year }}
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
      <p class="state-hint">登录后台「相册管理」上传第一组照片，这里就会按年度生成你的回忆录</p>
    </div>

    <template v-else>
      <section v-for="group in groups" :key="group.year" class="year-band"
        :data-year="group.year">
        <header class="band-head xq-container">
          <h2 class="band-year">{{ group.year }}</h2>
          <span class="band-count">{{ group.items.length }} 张</span>
          <span class="band-line" aria-hidden="true"></span>
        </header>

        <div class="flow-rows">
          <div
            v-for="row in group.rows"
            :key="`${group.year}-${row.ri}`"
            class="flow-row"
            @mouseenter="hoverKey = `${group.year}-${row.ri}`"
            @mouseleave="hoverKey = ''"
          >
            <div class="flow-track" :style="{ transform: `translateX(${rowTf[`${group.year}-${row.ri}`] ?? '-0%'})` }">
              <button
                v-for="item in row.track"
                :key="item.key"
                type="button"
                class="flow-photo"
                :title="item.title || item.shotDate || ''"
                @click="openDetail(item)"
              >
                <img :src="ossThumb(item.imageUrl)" :alt="item.title || '照片'" decoding="async" draggable="false" />
              </button>
            </div>
          </div>
        </div>
      </section>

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
            <img :key="current.id" :src="ossThumb(current.imageUrl, 1600)" :alt="current.title || '照片'" />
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
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { getGalleryPhotosApi } from '../../api'

const loading = ref(true)
const loadError = ref(false)
const photos = ref([])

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

/* ---------- 年度分组与流动行 ---------- */
const MIN_SET = 7

const buildRows = (items) => {
  const rowCount = items.length >= 8 ? 3 : items.length >= 4 ? 2 : 1
  const buckets = Array.from({ length: rowCount }, () => [])
  items.forEach((item, i) => buckets[i % rowCount].push(item))
  return buckets.map((bucket, ri) => {
    const base = bucket.length ? bucket : items
    const filled = []
    const target = Math.max(MIN_SET, base.length)
    for (let i = 0; i < target; i++) filled.push(base[i % base.length])
    const track = [...filled, ...filled].map((item, i) => ({ ...item, key: `${item.id}-${ri}-${i}` }))
    return { ri, track }
  })
}

const groups = computed(() => {
  const map = new Map()
  for (const photo of photos.value) {
    const year = photo.shotDate ? photo.shotDate.slice(0, 4) : '未标年份'
    if (!map.has(year)) map.set(year, [])
    map.get(year).push(photo)
  }
  const result = [...map.entries()].map(([year, items]) => ({
    year,
    items,
    rows: buildRows(items)
  }))
  result.sort((a, b) => {
    if (a.year === '未标年份') return 1
    if (b.year === '未标年份') return -1
    return b.year.localeCompare(a.year)
  })
  return result
})

const hoverKey = ref('')
const rowTf = reactive({})
const rowPos = reactive({})
let boost = 0

const initRowPos = () => {
  for (const group of groups.value) {
    for (const row of group.rows) {
      const key = `${group.year}-${row.ri}`
      if (rowPos[key] === undefined) {
        rowPos[key] = ((group.year.charCodeAt(0) + row.ri * 37) % 100) / 100
      }
    }
  }
}

const onWheelBoost = () => {
  boost = Math.min(3, boost + 0.8)
}

const onScroll = () => {
  boost = Math.min(3.5, boost + 0.55)
}

const BASE_SPEED = 0.007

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
  if (document.hidden || current.value) return
  boost *= Math.exp(-dt / 700)
  for (const group of groups.value) {
    for (const row of group.rows) {
      const key = `${group.year}-${row.ri}`
      const dir = row.ri % 2 === 0 ? 1 : -1
      const paused = hoverKey.value === key
      if (!paused) {
        const speed = BASE_SPEED + boost * 0.012
        rowPos[key] = (rowPos[key] + dir * speed * (dt / 1000)) % 1
        if (rowPos[key] < 0) rowPos[key] += 1
      }
      const pos = rowPos[key] ?? 0
      const x = dir > 0 ? -(pos * 50) : -(50 - pos * 50)
      rowTf[key] = `${x.toFixed(3)}%`
    }
  }
}

const jumpYear = (year) => {
  const el = document.querySelector(`[data-year="${year}"]`)
  el?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

/* ---------- 详情 ---------- */
const current = ref(null)
const flatPhotos = computed(() => {
  const list = []
  for (const group of groups.value) {
    for (const item of group.items) list.push(item)
  }
  return list
})
const currentIndex = computed(() =>
  current.value ? flatPhotos.value.findIndex((p) => p.id === current.value.id) : -1
)
const currentNo = computed(() => String(currentIndex.value + 1).padStart(2, '0'))
const totalNo = computed(() => String(flatPhotos.value.length).padStart(2, '0'))

const openDetail = (photo) => {
  current.value = photo
}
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
  if (!current.value) return
  if (e.key === 'Escape') current.value = null
  else if (e.key === 'ArrowLeft') step(-1)
  else if (e.key === 'ArrowRight') step(1)
}

onMounted(() => {
  load().then(initRowPos)
  window.addEventListener('wheel', onWheelBoost, { passive: true })
  window.addEventListener('scroll', onScroll, { passive: true })
  window.addEventListener('keydown', onKeydown)
  rafId = requestAnimationFrame(tick)
})

onBeforeUnmount(() => {
  cancelAnimationFrame(rafId)
  window.removeEventListener('wheel', onWheelBoost)
  window.removeEventListener('scroll', onScroll)
  window.removeEventListener('keydown', onKeydown)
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
  padding-top: 22px;
  padding-bottom: 6px;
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

/* ---------- 年份区 ---------- */
.year-band {
  padding: 14px 0 26px;
}

.band-head {
  position: sticky;
  top: 64px;
  z-index: 3;
  display: flex;
  align-items: baseline;
  gap: 10px;
  padding-top: 12px;
  padding-bottom: 10px;
  margin-bottom: 4px;
  background: linear-gradient(180deg, rgba(8, 16, 9, 0.94), rgba(8, 16, 9, 0.75) 70%, transparent);
}

.band-year {
  margin: 0;
  font-family: var(--xq-serif);
  font-size: clamp(20px, 2vw, 24px);
  letter-spacing: 0.1em;
  color: #fffdf7;
}

.band-count {
  font-size: 12px;
  letter-spacing: 0.14em;
  color: rgba(245, 241, 230, 0.4);
}

.band-line {
  flex: 1;
  height: 1px;
  transform: translateY(-4px);
  background: linear-gradient(90deg, rgba(217, 160, 91, 0.4), rgba(245, 241, 230, 0.06));
}

/* ---------- 流动照片行 ---------- */
.flow-rows {
  display: flex;
  flex-direction: column;
  gap: 16px;
  overflow: hidden;
  padding: 8px 0;
}

.flow-row {
  overflow: hidden;
}

.flow-track {
  display: inline-flex;
  align-items: stretch;
  gap: 16px;
  will-change: transform;
}

.flow-photo {
  flex: none;
  height: 250px;
  padding: 6px;
  border: none;
  background: #ece6d8;
  box-shadow: 0 14px 34px rgba(0, 0, 0, 0.42);
  cursor: zoom-in;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}

.flow-photo:hover {
  transform: translateY(-4px);
  box-shadow: 0 20px 44px rgba(217, 160, 91, 0.24);
}

.flow-photo img {
  display: block;
  height: 100%;
  width: auto;
  min-width: 84px;
  max-width: 460px;
  object-fit: cover;
  background: #d8d1c0;
}

/* ---------- 底部 ---------- */
.memoir-foot {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding-top: 48px;
  padding-bottom: 40px;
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
  background: rgba(4, 8, 5, 0.78);
  backdrop-filter: blur(8px);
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
}

.photo-frame img {
  display: block;
  max-width: 100%;
  max-height: calc(100vh - 260px);
  object-fit: contain;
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

/* ---------- 响应式 ---------- */
@media (max-width: 1100px) {
  .flow-photo {
    height: 210px;
  }
}

@media (max-width: 768px) {
  .flow-photo {
    height: 160px;
  }

  .flow-track {
    gap: 12px;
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
</style>
