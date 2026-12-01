<template>
  <div class="home">
    <!-- 报头：默认米纸报头，可在后台换成纯色 / 图片 / 视频 -->
    <section class="hero" :class="{ 'hero-band': isHeroBand }" :style="heroStyle">
      <video v-if="isHeroVideo" class="hero-media" :src="hero.videoUrl" autoplay muted loop playsinline></video>
      <div v-if="isHeroBand" class="hero-mask"></div>
      <svg v-if="!isHeroBand" class="hero-ridge" viewBox="0 0 560 150" aria-hidden="true">
        <path d="M0 142 L96 18 L168 88 L256 0 L338 96 L420 34 L470 96 L560 26"
          fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" />
      </svg>
      <div class="hero-inner xq-container">
        <div class="masthead">
          <div class="masthead-main">
            <div class="eyebrow">
              <span class="eyebrow-dot"></span>
              RIDGE · 知识山脊
            </div>
            <h1 class="hero-title">记录技术与思考</h1>
            <p class="hero-subtitle">文章 · 笔记 · 量化探索</p>
            <div class="hero-search">
              <el-input v-model="keyword" class="search-input" placeholder="搜索文章标题或摘要…" clearable
                @keyup.enter="applySearch" @clear="applySearch">
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-button type="primary" class="search-btn" @click="applySearch">搜索</el-button>
            </div>
          </div>
          <aside class="masthead-issue">
            <div class="issue-row">
              <span class="issue-label">期次</span>
              <span class="issue-value">{{ issueLabel }}</span>
            </div>
            <div class="issue-row">
              <span class="issue-label">收录</span>
              <span class="issue-value">{{ siteTotal ?? total }} 篇</span>
            </div>
            <div class="issue-row">
              <span class="issue-label">最近更新</span>
              <span class="issue-value">{{ siteLatest || latestDate || '—' }}</span>
            </div>
          </aside>
        </div>
      </div>
    </section>

    <div class="xq-container content-grid">
      <!-- 文章索引 -->
      <div class="article-column">
        <div class="column-head">
          <span class="column-title">{{ activeFilterLabel }}</span>
          <span class="column-count">{{ total }} 篇</span>
        </div>

        <div v-if="loading" class="loading-wrap">
          <el-skeleton :rows="6" animated />
        </div>
        <div v-else-if="loadError" class="empty-wrap">
          <div class="empty-state">
            <svg class="empty-ridge" viewBox="0 0 120 34" aria-hidden="true">
              <path d="M2 31 L30 6 L46 20 L64 2 L82 26 L96 10 L118 30" fill="none" stroke="currentColor"
                stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
            </svg>
            <p class="empty-text">文章列表加载失败，请检查网络后重试</p>
            <el-button type="primary" plain size="small" @click="load">重新加载</el-button>
          </div>
        </div>
        <template v-else>
          <div v-if="articles.length === 0" class="empty-wrap">
            <div class="empty-state">
              <svg class="empty-ridge" viewBox="0 0 120 34" aria-hidden="true">
                <path d="M2 31 L30 6 L46 20 L64 2 L82 26 L96 10 L118 30" fill="none" stroke="currentColor"
                  stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
              </svg>
              <p class="empty-text">{{ emptyState.text }}</p>
              <el-button v-if="emptyState.action" plain size="small" @click="emptyState.handler()">
                {{ emptyState.action }}
              </el-button>
            </div>
          </div>
          <div v-else class="index-list">
            <article v-for="(item, idx) in articles" :key="item.id" class="index-row" tabindex="0" role="link"
              :style="{ '--d': idx }" @click="goDetail(item)" @keydown.enter="goDetail(item)">
              <span class="index-no">{{ rowNo(idx) }}</span>
              <div class="index-body">
                <h2 class="index-title">
                  <span v-if="item.isTop === 1" class="pin">置顶</span>{{ item.title }}
                </h2>
                <p class="index-summary">{{ item.summary || '暂无摘要' }}</p>
                <div class="index-meta">
                  <span>{{ categoryName(item.categoryId) }}</span>
                  <span class="dot">·</span>
                  <span>{{ formatDate(item.publishedAt || item.createdAt) }}</span>
                  <span class="dot">·</span>
                  <span class="views"><el-icon><View /></el-icon>{{ item.viewCount }}</span>
                </div>
              </div>
              <div v-if="item.coverUrl" class="index-thumb">
                <img :src="item.coverUrl" alt="" loading="lazy" />
              </div>
              <span class="row-arrow" aria-hidden="true">→</span>
            </article>
          </div>

          <div v-if="total > 0" class="pagination-wrap">
            <el-pagination background layout="prev, pager, next" :total="total" :page-size="query.size"
              :current-page="query.page" @current-change="changePage" />
          </div>
        </template>
      </div>

      <!-- 右栏 -->
      <aside class="sidebar">
        <section class="rail-block rail-about">
          <svg class="rail-ridge" width="44" height="16" viewBox="0 0 44 16" aria-hidden="true">
            <path d="M1 14.5 L11 2 L17 9 L23 0.6 L29.5 14 L34.5 6 L43 14"
              fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
          <div class="rail-name">Ridge</div>
          <p class="rail-desc">一个记录技术与思考的个人空间</p>
          <p class="rail-motto">在知识山脊上，持续前行</p>
        </section>

        <section class="rail-block">
          <div class="rail-title">分类</div>
          <ul class="cat-list">
            <li tabindex="0" role="button" :class="{ active: !query.categoryId }"
              @click="selectCategory(null)" @keydown.enter="selectCategory(null)">全部文章</li>
            <li v-for="cat in categories" :key="cat.id" tabindex="0" role="button"
              :class="{ active: query.categoryId === cat.id }" @click="selectCategory(cat.id)"
              @keydown.enter="selectCategory(cat.id)">
              {{ cat.name }}
            </li>
          </ul>
        </section>

        <section class="rail-block">
          <div class="rail-title">标签</div>
          <div class="tag-links">
            <button v-for="tag in tags" :key="tag.id" class="tag-link"
              :class="{ active: query.tagId === tag.id }" @click="selectTag(tag.id)">
              #{{ tag.name }}
            </button>
          </div>
        </section>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import dayjs from 'dayjs'
import { Search, View } from '@element-plus/icons-vue'
import { getArticlesApi, getCategoriesApi, getHeroSettingApi, getTagsApi } from '../../api'

const loading = ref(true)
const loadError = ref(false)
const articles = ref([])
const categories = ref([])
const tags = ref([])
const total = ref(0)
const siteTotal = ref(null)
const siteLatest = ref('')
const keyword = ref('')
const query = reactive({ page: 1, size: 6, categoryId: null, tagId: null })

const hero = reactive({ type: 'default', color: '', imageUrl: '', videoUrl: '' })
const isHeroVideo = computed(() => hero.type === 'video' && !!hero.videoUrl)
const isHeroBand = computed(() =>
  isHeroVideo.value ||
  (hero.type === 'image' && !!hero.imageUrl) ||
  (hero.type === 'color' && !!hero.color)
)
const heroStyle = computed(() => {
  if (hero.type === 'color' && hero.color) return { background: hero.color }
  if (hero.type === 'image' && hero.imageUrl) return { backgroundImage: `url("${hero.imageUrl}")` }
  return {}
})

const issueLabel = computed(() => dayjs().format('YY · MM'))
const latestDate = computed(() => {
  const first = articles.value[0]
  return first ? dayjs(first.publishedAt || first.createdAt).format('YYYY-MM-DD') : ''
})
const activeFilterLabel = computed(() => {
  if (keyword.value) return `搜索 · ${keyword.value}`
  if (query.tagId) {
    const tag = tags.value.find((t) => t.id === query.tagId)
    return tag ? `标签 · ${tag.name}` : '文章索引'
  }
  if (query.categoryId) {
    const cat = categories.value.find((c) => c.id === query.categoryId)
    return cat ? `分类 · ${cat.name}` : '文章索引'
  }
  return '文章索引'
})
const emptyState = computed(() => {
  if (keyword.value) {
    return { text: `未找到与「${keyword.value}」相关的文章`, action: '清除搜索', handler: clearKeyword }
  }
  if (query.categoryId || query.tagId) {
    return { text: '这里还没有文章，换个分类或标签看看', action: '查看全部文章', handler: resetFilter }
  }
  return { text: '站点还没有发布文章', action: '', handler: null }
})

const rowNo = (idx) => String((query.page - 1) * query.size + idx + 1).padStart(2, '0')
const formatDate = (date) => (date ? dayjs(date).format('YYYY-MM-DD') : '')
const categoryName = (id) => categories.value.find((c) => c.id === id)?.name || '未分类'

const router = useRouter()
const goDetail = (item) => router.push(`/article/${item.id}`)

const load = async () => {
  loading.value = true
  loadError.value = false
  try {
    const data = await getArticlesApi({
      page: query.page,
      size: query.size,
      categoryId: query.categoryId || undefined,
      tagId: query.tagId || undefined,
      keyword: keyword.value || undefined
    })
    articles.value = data.records
    total.value = data.total
  } catch (e) {
    loadError.value = true
  } finally {
    loading.value = false
  }
}

const loadSummary = async () => {
  try {
    const data = await getArticlesApi({ page: 1, size: 1 })
    siteTotal.value = data.total
    const first = data.records[0]
    siteLatest.value = first ? dayjs(first.publishedAt || first.createdAt).format('YYYY-MM-DD') : ''
  } catch (e) {
    // 统计失败时沿用当前列表数据
  }
}

const applySearch = () => {
  query.page = 1
  load()
}

const clearKeyword = () => {
  keyword.value = ''
  query.page = 1
  load()
}

const resetFilter = () => {
  query.categoryId = null
  query.tagId = null
  keyword.value = ''
  query.page = 1
  load()
}

const selectCategory = (id) => {
  query.categoryId = id
  keyword.value = ''
  query.page = 1
  load()
}

const selectTag = (id) => {
  query.tagId = query.tagId === id ? null : id
  keyword.value = ''
  query.page = 1
  load()
}

const changePage = (page) => {
  query.page = page
  load()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const loadHero = async () => {
  try {
    Object.assign(hero, await getHeroSettingApi())
  } catch (e) {
    // 接口异常时保持默认米纸报头
  }
}

onMounted(async () => {
  loadHero()
  loadSummary()
  load()
  const [catList, tagList] = await Promise.all([getCategoriesApi(), getTagsApi()])
  categories.value = catList
  tags.value = tagList
})
</script>

<style scoped>
/* ---------- 报头 ---------- */
.hero {
  position: relative;
  overflow: hidden;
  background: var(--xq-paper-deep);
  background-size: cover;
  background-position: center;
  border-bottom: 1px solid var(--xq-line);
}

.hero-media {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hero-mask {
  position: absolute;
  inset: 0;
  background: rgba(14, 22, 17, 0.45);
}

.hero-ridge {
  position: absolute;
  right: -40px;
  bottom: -10px;
  width: 560px;
  color: var(--xq-primary);
  opacity: 0.1;
  pointer-events: none;
}

.hero-inner {
  position: relative;
  z-index: 1;
  padding-top: 52px;
  padding-bottom: 44px;
}

.masthead {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 280px;
  gap: 56px;
  align-items: end;
}

.eyebrow {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  letter-spacing: 0.22em;
  color: var(--xq-ink-muted);
  margin-bottom: 18px;
}

.eyebrow-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--xq-amber);
}

.hero-title {
  margin: 0 0 14px;
  font-family: var(--xq-serif);
  font-size: 44px;
  font-weight: 700;
  line-height: 1.18;
  letter-spacing: 0.01em;
  color: var(--xq-ink);
}

.hero-subtitle {
  margin: 0 0 30px;
  font-size: 14.5px;
  letter-spacing: 0.3em;
  color: var(--xq-ink-muted);
}

.hero-search {
  display: flex;
  gap: 10px;
  max-width: 520px;
}

.search-input {
  flex: 1;
}

.search-input :deep(.el-input__wrapper) {
  height: 46px;
  padding: 4px 14px;
  background: var(--xq-sheet);
  border: 1px solid var(--xq-line-strong);
  border-radius: 6px;
  box-shadow: none;
}

.search-input :deep(.el-input__wrapper.is-focus) {
  border-color: var(--xq-primary);
  box-shadow: 0 0 0 1px rgba(20, 83, 45, 0.18);
}

.search-input :deep(.el-input__inner) {
  font-size: 15px;
  color: var(--xq-ink);
}

.search-input :deep(.el-input__prefix) {
  color: var(--xq-ink-muted);
}

.search-btn {
  height: 46px;
  padding: 0 24px;
  letter-spacing: 0.12em;
}

/* 报头右侧期刊信息 */
.masthead-issue {
  display: flex;
  flex-direction: column;
  gap: 16px;
  border-left: 1px solid var(--xq-line-strong);
  padding-left: 30px;
  padding-bottom: 6px;
}

.issue-row {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.issue-label {
  font-size: 12px;
  letter-spacing: 0.18em;
  color: var(--xq-ink-muted);
}

.issue-value {
  font-size: 15px;
  font-weight: 600;
  color: var(--xq-ink);
  font-variant-numeric: tabular-nums;
}

/* 媒体 / 纯色模式下转白字 */
.hero-band .hero-title,
.hero-band .issue-value {
  color: var(--xq-sheet);
}

.hero-band .hero-subtitle,
.hero-band .eyebrow,
.hero-band .issue-label {
  color: rgba(255, 253, 247, 0.78);
}

.hero-band .masthead-issue {
  border-left-color: rgba(255, 253, 247, 0.35);
}

.hero-band .search-input :deep(.el-input__wrapper) {
  background: rgba(255, 253, 247, 0.12);
  border-color: rgba(255, 253, 247, 0.42);
}

.hero-band .search-input :deep(.el-input__wrapper.is-focus) {
  border-color: rgba(255, 253, 247, 0.85);
  box-shadow: none;
}

.hero-band .search-input :deep(.el-input__inner) {
  color: var(--xq-sheet);
}

.hero-band .search-input :deep(.el-input__inner::placeholder) {
  color: rgba(255, 253, 247, 0.65);
}

.hero-band .search-input :deep(.el-input__prefix) {
  color: rgba(255, 253, 247, 0.7);
}

/* ---------- 正文区 ---------- */
.content-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 280px;
  gap: 56px;
  padding-top: 36px;
  padding-bottom: 64px;
  align-items: start;
}

.article-column {
  min-width: 0;
}

.column-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--xq-line-strong);
  margin-bottom: 4px;
}

.column-title {
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.2em;
  color: var(--xq-ink-muted);
}

.column-count {
  font-size: 12.5px;
  color: var(--xq-ink-muted);
  font-variant-numeric: tabular-nums;
}

/* 目次式索引行 */
.index-row {
  position: relative;
  display: flex;
  align-items: flex-start;
  gap: 20px;
  padding: 24px 0;
  border-bottom: 1px solid var(--xq-line);
  cursor: pointer;
}

.index-no {
  flex-shrink: 0;
  width: 34px;
  padding-top: 4px;
  font-family: var(--xq-serif);
  font-size: 15px;
  color: var(--xq-amber);
  opacity: 0.85;
  font-variant-numeric: tabular-nums;
}

.index-body {
  flex: 1;
  min-width: 0;
}

.index-title {
  margin: 0 0 8px;
  font-family: var(--xq-serif);
  font-size: 21px;
  font-weight: 700;
  line-height: 1.4;
  color: var(--xq-ink);
  transition: color 0.18s;
}

.index-row:hover .index-title {
  color: var(--xq-primary);
}

.pin {
  display: inline-block;
  margin-right: 8px;
  padding: 1px 6px;
  border: 1px solid var(--xq-amber);
  border-radius: 3px;
  font-family: var(--xq-sans);
  font-size: 11px;
  font-weight: 500;
  letter-spacing: 0.1em;
  color: var(--xq-amber);
  vertical-align: 3px;
}

.index-summary {
  margin: 0 0 10px;
  font-size: 14px;
  line-height: 1.7;
  color: var(--xq-ink-muted);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.index-meta {
  display: flex;
  align-items: center;
  gap: 7px;
  font-size: 12.5px;
  color: var(--xq-ink-muted);
  font-variant-numeric: tabular-nums;
}

.index-meta .el-icon {
  vertical-align: -2px;
  margin-right: 3px;
}

.dot {
  opacity: 0.5;
}

.index-thumb {
  flex-shrink: 0;
  width: 136px;
  height: 86px;
  border: 1px solid var(--xq-line);
  border-radius: 4px;
  overflow: hidden;
}

.index-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.row-arrow {
  position: absolute;
  right: 0;
  bottom: 22px;
  font-size: 15px;
  color: var(--xq-primary);
  opacity: 0;
  transform: translateX(-6px);
  transition: opacity 0.18s, transform 0.18s;
}

.index-row:hover .row-arrow {
  opacity: 1;
  transform: translateX(0);
}

.index-row:focus-visible,
.cat-list li:focus-visible {
  outline: 2px solid var(--xq-primary);
  outline-offset: 2px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: 26px 0 0;
}

.pagination-wrap :deep(.el-pagination.is-background .el-pager li) {
  background: transparent;
  color: var(--xq-ink-muted);
  font-weight: 500;
}

.pagination-wrap :deep(.el-pagination.is-background .el-pager li:hover) {
  color: var(--xq-primary);
}

.pagination-wrap :deep(.el-pagination.is-background .el-pager li.is-active) {
  background: var(--xq-primary);
  color: var(--xq-sheet);
}

.pagination-wrap :deep(.el-pagination.is-background .btn-prev),
.pagination-wrap :deep(.el-pagination.is-background .btn-next) {
  background: transparent;
  color: var(--xq-ink-muted);
}

.loading-wrap,
.empty-wrap {
  padding: 20px 0;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 14px;
  padding: 56px 0 48px;
  text-align: center;
}

.empty-ridge {
  width: 104px;
  color: var(--xq-primary);
  opacity: 0.4;
}

.empty-text {
  margin: 0;
  font-size: 14.5px;
  color: var(--xq-ink-muted);
}

/* ---------- 开卷入场 ---------- */
@keyframes xq-rise {
  from {
    opacity: 0;
    transform: translateY(10px);
  }

  to {
    opacity: 1;
    transform: none;
  }
}

.masthead-main {
  animation: xq-rise 0.5s ease-out both;
}

.masthead-issue {
  animation: xq-rise 0.5s 0.12s ease-out both;
}

.column-head {
  animation: xq-rise 0.45s 0.2s ease-out both;
}

.index-row {
  animation: xq-rise 0.45s ease-out both;
  animation-delay: calc(0.26s + var(--d, 0) * 70ms);
}

.sidebar {
  animation: xq-rise 0.5s 0.34s ease-out both;
}

@media (prefers-reduced-motion: reduce) {
  .masthead-main,
  .masthead-issue,
  .column-head,
  .index-row,
  .sidebar {
    animation: none;
  }
}

/* ---------- 右栏 ---------- */
.sidebar {
  position: sticky;
  top: 92px;
  display: flex;
  flex-direction: column;
}

.rail-block {
  padding: 4px 0;
}

.rail-block + .rail-block {
  margin-top: 28px;
  padding-top: 26px;
  border-top: 1px solid var(--xq-line);
}

.rail-ridge {
  color: var(--xq-primary);
  margin-bottom: 14px;
}

.rail-name {
  font-family: var(--xq-serif);
  font-size: 20px;
  font-weight: 700;
  margin-bottom: 8px;
}

.rail-desc {
  margin: 0 0 12px;
  font-size: 13.5px;
  line-height: 1.75;
  color: var(--xq-ink-muted);
}

.rail-motto {
  margin: 0;
  font-size: 12.5px;
  letter-spacing: 0.12em;
  color: var(--xq-amber);
}

.rail-title {
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.2em;
  color: var(--xq-ink-muted);
  margin-bottom: 14px;
}

.cat-list {
  list-style: none;
  margin: 0;
  padding: 0;
}

.cat-list li {
  position: relative;
  padding: 9px 0 9px 16px;
  font-size: 14px;
  color: var(--xq-ink-muted);
  cursor: pointer;
  transition: color 0.15s;
}

.cat-list li:hover {
  color: var(--xq-primary);
}

.cat-list li.active {
  color: var(--xq-ink);
  font-weight: 600;
}

.cat-list li.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 11px;
  bottom: 11px;
  width: 2px;
  background: var(--xq-amber);
}

.tag-links {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 16px;
}

.tag-link {
  padding: 0;
  border: none;
  background: none;
  font-family: var(--xq-sans);
  font-size: 13.5px;
  color: var(--xq-ink-muted);
  cursor: pointer;
  border-bottom: 1px solid transparent;
  transition: color 0.15s, border-color 0.15s;
}

.tag-link:hover {
  color: var(--xq-primary);
}

.tag-link.active {
  color: var(--xq-primary);
  font-weight: 600;
  border-bottom-color: var(--xq-amber);
}

/* ---------- 响应式 ---------- */
@media (max-width: 980px) {
  .masthead {
    grid-template-columns: 1fr;
    gap: 26px;
  }

  .masthead-issue {
    flex-direction: row;
    gap: 36px;
    border-left: none;
    border-top: 1px solid var(--xq-line-strong);
    padding-left: 0;
    padding-top: 18px;
  }

  .hero-ridge {
    display: none;
  }
}

@media (max-width: 900px) {
  .content-grid {
    grid-template-columns: 1fr;
    gap: 40px;
  }

  .sidebar {
    position: static;
  }
}

@media (max-width: 640px) {
  .hero-inner {
    padding-top: 36px;
    padding-bottom: 32px;
  }

  .hero-title {
    font-size: 32px;
  }

  .hero-subtitle {
    margin-bottom: 22px;
  }

  .index-no {
    width: 24px;
    font-size: 13px;
  }

  .index-title {
    font-size: 18px;
  }

  .index-thumb {
    display: none;
  }

  .masthead-issue {
    gap: 24px;
  }
}
</style>
