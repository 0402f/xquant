<template>
  <div class="works-page">
    <header class="works-bar">
      <div class="bar-title">
        <span class="w-kicker">RIDGE · WORKS &amp; EXPERIMENTS</span>
        <h1 class="w-title">山脊造物</h1>
        <p class="w-sub">代码、像素与想法淬成的物件。有的在线上运转，有的停在实验田里；它们记录着把念头做成东西的每一段路。</p>
      </div>
      <div class="bar-meta">
        <span v-if="!loading && projects.length" class="w-count">
          {{ projects.length }} 件造物<template v-if="categories.length"> · {{ categories.length }} 个分类</template>
        </span>
      </div>
      <svg class="bar-mark" viewBox="0 0 140 140" aria-hidden="true">
        <circle cx="70" cy="70" r="64" fill="none" stroke="currentColor" stroke-width="1.2"
          stroke-dasharray="4 4.6" />
        <circle cx="70" cy="70" r="48" fill="none" stroke="currentColor" stroke-width="0.9" opacity="0.75" />
        <text class="mark-cn" x="70" y="66" text-anchor="middle">造物</text>
        <text class="mark-en" x="70" y="86" text-anchor="middle">RIDGE WORKS</text>
      </svg>
    </header>

    <div v-if="loading" class="works-state xq-container">
      <el-skeleton :rows="8" animated />
    </div>

    <div v-else-if="loadError" class="works-state xq-container">
      <p class="state-text">作品加载失败，请稍后重试</p>
      <el-button type="primary" plain size="small" @click="load">重新加载</el-button>
    </div>

    <div v-else-if="!projects.length" class="works-state xq-container">
      <svg class="state-ridge" viewBox="0 0 120 34" aria-hidden="true">
        <path d="M2 31 L30 6 L46 20 L64 2 L82 26 L96 10 L118 30" fill="none" stroke="currentColor"
          stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
      </svg>
      <p class="state-text">展墙还是空的</p>
      <p class="state-hint">登录后台「作品管理」添上第一件造物，这里就会陈列你的作品与项目</p>
    </div>

    <template v-else>
      <div class="wall-head xq-container">
        <div class="wall-filter">
          <button type="button" class="chip" :class="{ active: activeCategory === '' }" @click="activeCategory = ''">
            全部<em>{{ projects.length }}</em>
          </button>
          <button v-for="c in categories" :key="c.name" type="button" class="chip"
            :class="{ active: activeCategory === c.name }" @click="activeCategory = c.name">
            {{ c.name }}<em>{{ c.count }}</em>
          </button>
        </div>
        <span class="wall-line" aria-hidden="true"></span>
        <span class="wall-hint">点击造物 · 翻阅档案</span>
      </div>

      <div class="works-wall xq-container">
        <button v-for="(p, i) in filtered" :key="p.id" type="button"
          class="work-card" :class="{ 'is-featured': p.featured === 1 }"
          :style="{ '--i': Math.min(i, 12) }" @click="openArchive(p)">
          <span class="card-cover">
            <img v-if="p.coverUrl && !failedCovers.has(p.id)" :src="ossThumb(p.coverUrl, 900)" :alt="p.title"
              loading="lazy" decoding="async" @error="failedCovers.add(p.id)" />
            <span v-else class="cover-mono">
              <span class="mono-letter">{{ letterOf(p.title) }}</span>
              <svg class="mono-ridge" viewBox="0 0 120 34" aria-hidden="true">
                <path d="M2 31 L30 6 L46 20 L64 2 L82 26 L96 10 L118 30" fill="none" stroke="currentColor"
                  stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
              </svg>
            </span>
            <span class="cover-tag">{{ p.category || '造物' }}</span>
            <span v-if="p.featured === 1" class="cover-featured">主推</span>
            <span v-if="p.year" class="cover-year">{{ p.year }}</span>
          </span>
          <span class="card-body">
            <span class="card-head">
              <span class="card-title">{{ p.title }}</span>
              <span class="card-no">No. {{ noOf(p.id) }}</span>
            </span>
            <span v-if="p.summary" class="card-summary">{{ p.summary }}</span>
            <span class="card-foot">
              <span class="card-tech">
                <span v-for="t in techList(p.techStack).slice(0, 3)" :key="t" class="tech-chip">{{ t }}</span>
                <span v-if="techList(p.techStack).length > 3" class="tech-more">+{{ techList(p.techStack).length - 3 }}</span>
              </span>
              <span class="card-go">翻阅档案 <i>→</i></span>
            </span>
          </span>
        </button>

        <div v-if="!filtered.length" class="wall-empty">
          <p>这个分类下还没有造物</p>
          <button type="button" class="state-apply-btn" @click="activeCategory = ''">看全部</button>
        </div>
      </div>

      <footer class="works-foot xq-container">
        <svg width="36" height="13" viewBox="0 0 36 13" aria-hidden="true">
          <path d="M1 11.5 L9 2 L14 7.5 L19 0.8 L24.5 11.5 L28.5 5 L35 11.5" fill="none" stroke="currentColor"
            stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" />
        </svg>
        <span>Ridge · 造物不止，山脊常新</span>
      </footer>
    </template>
  </div>

  <Teleport to="body">
    <Transition name="archive-fade">
      <div v-if="current" class="archive-overlay" @click.self="closeArchive">
        <div class="archive-topbar">
          <span class="archive-brand">RIDGE · WORKS ARCHIVE</span>
          <span class="archive-counter">{{ currentNo }} / {{ totalNo }}</span>
          <button type="button" class="archive-close" aria-label="关闭" @click="closeArchive">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.8"
              stroke-linecap="round" aria-hidden="true">
              <path d="M6 6l12 12M18 6L6 18" />
            </svg>
          </button>
        </div>

        <div class="archive-scroll" @click.self="closeArchive">
          <div class="archive-frame" :key="current.id">
            <div class="archive-plate">
              <div class="plate-mat">
                <img v-if="current.coverUrl && !failedCovers.has(current.id)" :src="ossThumb(current.coverUrl, 1400)"
                  :alt="current.title" @error="failedCovers.add(current.id)" />
                <div v-else class="cover-mono plate-mono">
                  <span class="mono-letter">{{ letterOf(current.title) }}</span>
                  <svg class="mono-ridge" viewBox="0 0 120 34" aria-hidden="true">
                    <path d="M2 31 L30 6 L46 20 L64 2 L82 26 L96 10 L118 30" fill="none" stroke="currentColor"
                      stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
                  </svg>
                </div>
              </div>
              <span class="plate-label">ARCHIVE No. {{ noOf(current.id) }} · {{ current.category || '作品' }}<template
                  v-if="current.year"> · {{ current.year }}</template></span>
            </div>

            <div class="archive-sheet">
              <p class="sheet-kicker">{{ current.category || '造物档案' }} · No. {{ noOf(current.id) }}</p>
              <h2 class="sheet-title">{{ current.title }}</h2>
              <div class="sheet-meta">
                <span v-if="current.year" class="meta-item">年份 · {{ current.year }}</span>
                <span class="meta-item">技术 · {{ techList(current.techStack).length || '—' }} 项</span>
                <span v-if="current.featured === 1" class="meta-item is-amber">主推造物</span>
              </div>
              <p v-if="current.summary" class="sheet-lead">{{ current.summary }}</p>
              <div v-if="current.description" class="sheet-desc">{{ current.description }}</div>
              <div v-if="techList(current.techStack).length" class="sheet-tech">
                <span v-for="t in techList(current.techStack)" :key="t" class="tech-chip">{{ t }}</span>
              </div>
              <div class="sheet-links">
                <a v-if="current.projectUrl" :href="current.projectUrl" target="_blank" rel="noopener"
                  class="sheet-link is-primary">访问作品 <i>↗</i></a>
                <a v-if="current.repoUrl" :href="current.repoUrl" target="_blank" rel="noopener"
                  class="sheet-link">查看源码 <i>↗</i></a>
                <span v-if="!current.projectUrl && !current.repoUrl" class="sheet-link-hint">此造物暂未公开线上地址</span>
              </div>
              <div class="sheet-nav">
                <button type="button" class="nav-btn" @click="step(-1)">← 上一件</button>
                <button type="button" class="nav-btn" @click="step(1)">下一件 →</button>
                <span class="nav-hint">ESC 关闭 · ←/→ 切换</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { getProjectsApi } from '../../api'

const loading = ref(true)
const loadError = ref(false)
const projects = ref([])
const failedCovers = reactive(new Set())
const activeCategory = ref('')
const archiveId = ref(null)

const ossThumb = (url, width = 640) =>
  url && url.includes('aliyuncs.com') && !url.includes('x-oss-process')
    ? `${url}?x-oss-process=image/resize,w_${width}/format,webp/quality,q_80`
    : url

const letterOf = (title) => (title || '?').trim().charAt(0) || '?'
const noOf = (id) => String(id).padStart(2, '0')
const techList = (stack) =>
  (stack || '').split(/[,，、]/).map((t) => t.trim()).filter(Boolean)

const categories = computed(() => {
  const map = new Map()
  for (const p of projects.value) {
    const name = (p.category || '').trim()
    if (!name) continue
    map.set(name, (map.get(name) || 0) + 1)
  }
  return [...map.entries()].map(([name, count]) => ({ name, count })).sort((a, b) => b.count - a.count)
})

const filtered = computed(() =>
  activeCategory.value ? projects.value.filter((p) => (p.category || '').trim() === activeCategory.value) : projects.value
)

const currentIndex = computed(() => filtered.value.findIndex((p) => p.id === archiveId.value))
const current = computed(() => (currentIndex.value >= 0 ? filtered.value[currentIndex.value] : null))
const currentNo = computed(() => String(currentIndex.value + 1).padStart(2, '0'))
const totalNo = computed(() => String(filtered.value.length).padStart(2, '0'))

const load = async () => {
  loading.value = true
  loadError.value = false
  try {
    projects.value = (await getProjectsApi()) || []
  } catch {
    loadError.value = true
  } finally {
    loading.value = false
  }
}

const openArchive = (p) => {
  archiveId.value = p.id
}

const closeArchive = () => {
  archiveId.value = null
}

const step = (dir) => {
  const len = filtered.value.length
  if (!len || currentIndex.value < 0) return
  archiveId.value = filtered.value[(currentIndex.value + dir + len) % len].id
}

watch(archiveId, (val) => {
  document.body.style.overflow = val ? 'hidden' : ''
})

const onKeydown = (e) => {
  if (!archiveId.value) return
  if (e.key === 'Escape') closeArchive()
  else if (e.key === 'ArrowLeft') step(-1)
  else if (e.key === 'ArrowRight') step(1)
}

onMounted(() => {
  load()
  window.addEventListener('keydown', onKeydown)
})

onBeforeUnmount(() => {
  window.removeEventListener('keydown', onKeydown)
  document.body.style.overflow = ''
})
</script>

<style scoped>
.works-page {
  /* 上提 65px 让封面底延伸到粘性导航下方，配合玻璃导航透明融合 */
  margin-top: -65px;
  padding-top: 65px;
  background: var(--xq-cover-scene);
  min-height: calc(100vh - 64px);
  color: var(--xq-cover-ink-soft);
  padding-bottom: 24px;
  overflow-x: clip;
}

/* ---------- 头部 ---------- */
.works-bar {
  position: relative;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px 28px;
  flex-wrap: wrap;
  padding: 30px 24px 10px;
}

.w-kicker {
  display: block;
  margin: 0 0 8px;
  font-size: 10.5px;
  letter-spacing: 0.3em;
  color: var(--xq-amber);
}

.w-title {
  margin: 0;
  font-family: var(--xq-serif);
  font-size: clamp(26px, 3vw, 34px);
  letter-spacing: 0.14em;
  line-height: 1.2;
  color: var(--xq-cover-ink);
}

.w-sub {
  margin: 12px 0 0;
  max-width: 560px;
  font-size: 12.5px;
  line-height: 1.9;
  letter-spacing: 0.03em;
  color: var(--xq-cover-ink-muted);
}

.bar-meta {
  padding-bottom: 4px;
}

.w-count {
  font-size: 12px;
  letter-spacing: 0.14em;
  color: var(--xq-cover-ink-faint);
}

.bar-mark {
  position: absolute;
  right: 36px;
  top: 18px;
  width: 112px;
  height: 112px;
  color: var(--xq-cover-ink);
  opacity: 0.15;
  pointer-events: none;
}

.bar-mark text {
  fill: currentColor;
  font-family: var(--xq-serif);
}

.mark-cn {
  font-size: 17px;
  letter-spacing: 0.3em;
}

.mark-en {
  font-size: 8.5px;
  letter-spacing: 0.22em;
  font-family: var(--xq-mono);
}

/* ---------- 状态 ---------- */
.works-state {
  padding: 60px 20px 90px;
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
  color: var(--xq-cover-ink-muted);
}

.state-hint {
  margin: 0 0 16px;
  font-size: 12.5px;
  color: var(--xq-cover-ink-faint);
}

/* ---------- 展墙筛选栏 ---------- */
.wall-head {
  display: flex;
  align-items: center;
  gap: 14px;
  padding-top: 26px;
  padding-bottom: 6px;
  flex-wrap: wrap;
}

.wall-filter {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.chip {
  display: inline-flex;
  align-items: baseline;
  gap: 6px;
  padding: 5px 14px;
  border: 1px solid var(--xq-cover-line-strong);
  border-radius: 999px;
  background: none;
  font-size: 12.5px;
  letter-spacing: 0.04em;
  color: var(--xq-cover-ink-muted);
  cursor: pointer;
  transition: border-color 0.2s, color 0.2s, background-color 0.2s;
}

.chip em {
  font-style: normal;
  font-family: var(--xq-mono);
  font-size: 10.5px;
  opacity: 0.6;
}

.chip:hover {
  border-color: var(--xq-cover-accent);
  color: var(--xq-cover-accent-soft);
}

.chip.active {
  background: var(--xq-primary);
  border-color: var(--xq-primary);
  color: #fffdf7;
}

.chip.active em {
  opacity: 0.8;
}

.wall-line {
  flex: 1;
  min-width: 40px;
  height: 1px;
  background: linear-gradient(90deg, var(--xq-cover-line-strong), transparent);
}

.wall-hint {
  font-size: 11.5px;
  letter-spacing: 0.08em;
  color: var(--xq-cover-ink-faint);
  white-space: nowrap;
}

/* ---------- 展墙 ---------- */
.works-wall {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 28px 24px;
  padding-top: 24px;
  padding-bottom: 48px;
}

.work-card {
  position: relative;
  display: flex;
  flex-direction: column;
  padding: 13px 13px 0;
  border: 1px solid var(--xq-cover-line-strong);
  border-radius: 4px;
  background: var(--xq-cover-card);
  box-shadow: 0 12px 26px rgba(20, 42, 30, 0.08);
  text-align: left;
  color: inherit;
  font: inherit;
  cursor: pointer;
  transition: transform 0.32s cubic-bezier(0.22, 0.9, 0.34, 1), box-shadow 0.32s, border-color 0.32s;
  animation: work-in 0.6s cubic-bezier(0.22, 0.9, 0.34, 1) backwards;
  animation-delay: calc(var(--i, 0) * 60ms);
}

.work-card:hover,
.work-card:focus-visible {
  transform: translateY(-6px);
  border-color: var(--xq-cover-accent-soft);
  box-shadow: 0 24px 46px rgba(20, 42, 30, 0.16);
  z-index: 2;
}

.work-card:focus-visible {
  outline: 2px solid var(--xq-cover-accent);
  outline-offset: 3px;
}

:global(html.xq-dark) .work-card {
  box-shadow: 0 14px 32px rgba(0, 0, 0, 0.38);
}

:global(html.xq-dark) .work-card:hover,
:global(html.xq-dark) .work-card:focus-visible {
  box-shadow: 0 26px 54px rgba(0, 0, 0, 0.52);
}

@keyframes work-in {
  from {
    opacity: 0;
    transform: translateY(18px);
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.card-cover {
  position: relative;
  display: block;
  aspect-ratio: 16 / 10;
  overflow: hidden;
  border-radius: 2px;
  background: var(--xq-paper-deep);
}

.card-cover img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s cubic-bezier(0.22, 0.9, 0.34, 1);
}

.work-card:hover .card-cover img {
  transform: scale(1.045);
}

.cover-mono {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  background:
    radial-gradient(320px 200px at 82% -10%, var(--xq-cover-glow-green), transparent 70%),
    var(--xq-paper-deep);
}

.mono-letter {
  font-family: var(--xq-serif);
  font-size: 56px;
  line-height: 1;
  color: var(--xq-cover-ink-ghost);
}

.mono-ridge {
  width: 92px;
  color: var(--xq-primary);
  opacity: 0.32;
}

.cover-tag,
.cover-featured,
.cover-year {
  position: absolute;
  z-index: 1;
}

.cover-tag {
  top: 10px;
  left: 10px;
  padding: 3px 9px;
  border-radius: 3px;
  border: 1px solid rgba(240, 196, 137, 0.4);
  background: rgba(11, 20, 16, 0.7);
  font-size: 10px;
  letter-spacing: 0.16em;
  color: #f0c489;
}

.cover-featured {
  top: 10px;
  right: 10px;
  padding: 3px 9px;
  border-radius: 3px;
  background: var(--xq-cover-accent);
  font-size: 10px;
  letter-spacing: 0.14em;
  color: #fffdf7;
}

.cover-year {
  right: 10px;
  bottom: 10px;
  padding: 2px 8px;
  border-radius: 3px;
  background: rgba(11, 20, 16, 0.62);
  font-family: var(--xq-mono);
  font-size: 10.5px;
  letter-spacing: 0.1em;
  color: rgba(245, 241, 230, 0.85);
}

.card-body {
  display: flex;
  flex-direction: column;
  flex: 1;
  padding: 15px 5px 17px;
}

.card-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
}

.card-title {
  font-family: var(--xq-art);
  font-size: 19px;
  font-weight: 500;
  letter-spacing: 0.04em;
  line-height: 1.35;
  color: var(--xq-cover-ink);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-no {
  flex: none;
  font-family: var(--xq-mono);
  font-size: 10.5px;
  letter-spacing: 0.08em;
  color: var(--xq-cover-ink-faint);
}

.card-summary {
  margin-top: 8px;
  font-size: 12.5px;
  line-height: 1.8;
  color: var(--xq-cover-ink-muted);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: auto;
  padding-top: 14px;
}

.card-tech {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 5px;
  min-width: 0;
}

.tech-chip {
  padding: 2px 8px;
  border: 1px solid var(--xq-cover-line);
  border-radius: 999px;
  font-family: var(--xq-mono);
  font-size: 10px;
  letter-spacing: 0.04em;
  color: var(--xq-cover-ink-faint);
  white-space: nowrap;
}

.tech-more {
  font-family: var(--xq-mono);
  font-size: 10px;
  color: var(--xq-cover-ink-faint);
}

.card-go {
  flex: none;
  font-size: 12px;
  letter-spacing: 0.06em;
  color: var(--xq-cover-accent-soft);
  white-space: nowrap;
}

.card-go i {
  font-style: normal;
  transition: transform 0.24s;
  display: inline-block;
}

.work-card:hover .card-go i {
  transform: translateX(3px);
}

.wall-empty {
  grid-column: 1 / -1;
  padding: 70px 0 90px;
  text-align: center;
  color: var(--xq-cover-ink-muted);
  font-size: 14px;
}

.state-apply-btn {
  margin-top: 12px;
  padding: 7px 20px;
  border: 1px solid var(--xq-cover-line-strong);
  border-radius: 999px;
  background: none;
  font: inherit;
  font-size: 12.5px;
  letter-spacing: 0.06em;
  color: var(--xq-cover-ink-muted);
  cursor: pointer;
  transition: border-color 0.2s, color 0.2s;
}

.state-apply-btn:hover {
  border-color: var(--xq-cover-accent);
  color: var(--xq-cover-accent-soft);
}

.works-foot {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding-top: 26px;
  padding-bottom: 26px;
  border-top: 1px solid var(--xq-cover-line);
  font-size: 12px;
  letter-spacing: 0.1em;
  color: var(--xq-cover-ink-faint);
}

.works-foot svg {
  color: var(--xq-primary);
  opacity: 0.6;
}

/* ---------- 作品档案浮层 ---------- */
.archive-overlay {
  position: fixed;
  inset: 0;
  z-index: 3000;
  display: flex;
  flex-direction: column;
  background: rgba(5, 10, 7, 0.9);
  backdrop-filter: blur(7px);
}

.archive-topbar {
  flex: none;
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 24px;
  color: rgba(245, 241, 230, 0.8);
}

.archive-brand {
  font-family: var(--xq-mono);
  font-size: 10.5px;
  letter-spacing: 0.24em;
  opacity: 0.7;
}

.archive-counter {
  margin-left: auto;
  font-family: var(--xq-mono);
  font-size: 11.5px;
  letter-spacing: 0.1em;
  opacity: 0.65;
}

.archive-close {
  width: 32px;
  height: 32px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  border: 1px solid rgba(245, 241, 230, 0.3);
  background: none;
  color: rgba(245, 241, 230, 0.8);
  cursor: pointer;
  transition: color 0.2s, border-color 0.2s;
}

.archive-close:hover {
  color: #fff;
  border-color: rgba(245, 241, 230, 0.6);
}

.archive-scroll {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 8px 24px 48px;
}

.archive-frame {
  max-width: 1060px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: minmax(0, 1.05fr) minmax(0, 0.95fr);
  background: var(--xq-sheet);
  border: 1px solid var(--xq-line);
  box-shadow: 0 40px 100px rgba(0, 0, 0, 0.5);
  animation: frame-in 0.4s cubic-bezier(0.22, 0.9, 0.34, 1);
}

@keyframes frame-in {
  from {
    opacity: 0;
    transform: translateY(16px) scale(0.985);
  }

  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.archive-plate {
  display: flex;
  flex-direction: column;
  padding: 26px 26px 18px;
  background: var(--xq-paper-deep);
  border-right: 1px solid var(--xq-line);
}

.plate-mat {
  position: relative;
  flex: 1;
  min-height: 320px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--xq-paper);
  border: 1px solid var(--xq-line);
  overflow: hidden;
}

.plate-mat img {
  display: block;
  width: 100%;
  height: 100%;
  max-height: 62vh;
  object-fit: contain;
}

.plate-mono {
  position: absolute;
  inset: 0;
}

.plate-mono .mono-letter {
  font-size: 84px;
}

.plate-label {
  padding-top: 12px;
  font-family: var(--xq-mono);
  font-size: 10.5px;
  letter-spacing: 0.16em;
  color: var(--xq-ink-muted);
}

.archive-sheet {
  display: flex;
  flex-direction: column;
  padding: 38px 36px 28px;
  color: var(--xq-ink-soft);
}

.sheet-kicker {
  margin: 0 0 10px;
  font-family: var(--xq-mono);
  font-size: 10.5px;
  letter-spacing: 0.22em;
  color: var(--xq-amber);
}

.sheet-title {
  margin: 0;
  font-family: var(--xq-serif);
  font-size: clamp(24px, 2.6vw, 30px);
  letter-spacing: 0.06em;
  line-height: 1.3;
  color: var(--xq-ink);
}

.sheet-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 6px 16px;
  margin-top: 12px;
  padding-bottom: 14px;
  border-bottom: 1px solid var(--xq-line);
  font-size: 11.5px;
  letter-spacing: 0.1em;
  color: var(--xq-ink-muted);
}

.meta-item.is-amber {
  color: var(--xq-amber);
}

.sheet-lead {
  margin: 16px 0 0;
  font-size: 14.5px;
  line-height: 1.9;
  color: var(--xq-ink-soft);
}

.sheet-desc {
  margin-top: 12px;
  font-size: 13px;
  line-height: 1.95;
  color: var(--xq-ink-muted);
  white-space: pre-line;
}

.sheet-tech {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 18px;
}

.sheet-tech .tech-chip {
  border-color: var(--xq-line);
  color: var(--xq-ink-muted);
  font-size: 10.5px;
  padding: 3px 10px;
}

.sheet-links {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 22px;
}

.sheet-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 9px 20px;
  border: 1px solid var(--xq-line-strong);
  border-radius: 999px;
  font-size: 12.5px;
  letter-spacing: 0.08em;
  color: var(--xq-ink-soft);
  text-decoration: none;
  transition: border-color 0.2s, color 0.2s, background-color 0.2s;
}

.sheet-link i {
  font-style: normal;
  font-size: 11px;
}

.sheet-link:hover {
  border-color: var(--xq-primary);
  color: var(--xq-primary);
}

.sheet-link.is-primary {
  background: var(--xq-primary);
  border-color: var(--xq-primary);
  color: #fffdf7;
}

.sheet-link.is-primary:hover {
  background: var(--xq-primary-deep);
  border-color: var(--xq-primary-deep);
  color: #fffdf7;
}

.sheet-link-hint {
  font-size: 12px;
  color: var(--xq-ink-muted);
  opacity: 0.8;
}

.sheet-nav {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: auto;
  padding-top: 26px;
}

.nav-btn {
  padding: 7px 16px;
  border: 1px solid var(--xq-line);
  border-radius: 999px;
  background: none;
  font: inherit;
  font-size: 12px;
  letter-spacing: 0.04em;
  color: var(--xq-ink-muted);
  cursor: pointer;
  transition: border-color 0.2s, color 0.2s;
}

.nav-btn:hover {
  border-color: var(--xq-primary);
  color: var(--xq-primary);
}

.nav-hint {
  margin-left: auto;
  font-family: var(--xq-mono);
  font-size: 10px;
  letter-spacing: 0.08em;
  color: var(--xq-ink-muted);
  opacity: 0.6;
}

.archive-fade-enter-active,
.archive-fade-leave-active {
  transition: opacity 0.24s ease;
}

.archive-fade-enter-from,
.archive-fade-leave-to {
  opacity: 0;
}

/* ---------- 响应式 ---------- */
@media (max-width: 860px) {
  .works-bar {
    padding: 24px 18px 8px;
  }

  .bar-mark {
    width: 84px;
    height: 84px;
    right: 18px;
    top: 12px;
  }

  .wall-head {
    padding-left: 18px;
    padding-right: 18px;
  }

  .works-wall {
    padding-left: 18px;
    padding-right: 18px;
    grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
    gap: 22px 16px;
  }

  .archive-scroll {
    padding: 4px 12px 32px;
  }

  .archive-frame {
    grid-template-columns: 1fr;
  }

  .archive-plate {
    border-right: none;
    border-bottom: 1px solid var(--xq-line);
    padding: 16px 16px 12px;
  }

  .plate-mat {
    min-height: 200px;
  }

  .plate-mat img {
    max-height: 44vh;
  }

  .archive-sheet {
    padding: 24px 20px 22px;
  }

  .archive-topbar {
    padding: 12px 14px;
  }
}

@media (max-width: 520px) {
  .works-wall {
    grid-template-columns: 1fr;
  }

  .wall-hint {
    display: none;
  }

  .nav-hint {
    display: none;
  }
}

@media (prefers-reduced-motion: reduce) {
  .work-card,
  .archive-frame {
    animation: none;
  }

  .work-card,
  .card-cover img,
  .card-go i,
  .archive-fade-enter-active,
  .archive-fade-leave-active {
    transition: none;
  }
}
</style>
