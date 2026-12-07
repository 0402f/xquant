<template>
  <div class="home">
    <!-- 报头：左轮播 + 右笔耕历 -->
    <section class="band">
      <svg class="band-ridge" viewBox="0 0 560 150" aria-hidden="true">
        <path d="M0 142 L96 18 L168 88 L256 0 L338 96 L420 34 L470 96 L560 26" pathLength="100"
          fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" />
      </svg>
      <div class="band-inner xq-container">
        <div class="band-main">
          <!-- 山门之窗：拱形画框轮播 -->
          <div v-if="slides.length" class="gallery" tabindex="0" role="region" aria-roledescription="轮播"
            aria-label="精选轮播，左右方向键切换"
            @mouseenter="hoverPause = true" @mouseleave="hoverPause = false"
            @focusin="hoverPause = true" @focusout="hoverPause = false"
            @keydown.left.prevent="prevSlide" @keydown.right.prevent="nextSlide">
            <div class="gallery-stage">
              <template v-for="(slide, i) in slides" :key="`${slide.type}-${i}`">
                <router-link v-if="slide.type === 'article'" class="g-slide" :class="{ active: i === current }"
                  :to="`/article/${slide.articleId}`" :tabindex="i === current ? 0 : -1"
                  :aria-hidden="i !== current">
                  <img class="g-img" :src="slide.imageUrl" :alt="slide.title" loading="lazy" />
                  <span class="g-shade"></span>
                  <span class="g-cap">
                    <span class="g-rule"></span>
                    <span class="g-kicker">精选文章</span>
                    <span class="g-title">{{ slide.title }}</span>
                    <span class="g-cta">阅读全文 <i>→</i></span>
                  </span>
                </router-link>
                <a v-else-if="slide.type === 'link'" class="g-slide" :class="{ active: i === current }"
                  :href="slide.linkUrl" target="_blank" rel="noopener noreferrer"
                  :tabindex="i === current ? 0 : -1" :aria-hidden="i !== current">
                  <img class="g-img" :src="slide.imageUrl" :alt="slide.title" loading="lazy" />
                  <span class="g-shade"></span>
                  <span class="g-cap">
                    <span class="g-rule"></span>
                    <span class="g-kicker">外部推荐</span>
                    <span class="g-title">{{ slide.title }}</span>
                    <span class="g-cta">访问外站 <i>↗</i></span>
                  </span>
                </a>
                <div v-else class="g-slide" :class="{ active: i === current }" :aria-hidden="i !== current">
                  <img class="g-img" :src="slide.imageUrl" :alt="slide.title || '轮播图'" loading="lazy" />
                  <template v-if="slide.title">
                    <span class="g-shade"></span>
                    <span class="g-cap">
                      <span class="g-rule"></span>
                      <span class="g-title">{{ slide.title }}</span>
                    </span>
                  </template>
                </div>
              </template>
              <span v-if="slides.length > 1 && !reduceMotion" :key="autoKey" class="g-progress"
                :class="{ paused: hoverPause }"></span>
            </div>

            <div v-if="slides.length > 1" class="g-rail" role="tablist" aria-label="轮播期号">
              <button v-for="(slide, i) in slides" :key="i" type="button" class="g-rail-btn"
                :class="{ active: i === current }" role="tab" :aria-selected="i === current"
                :aria-label="`第 ${i + 1} 张：${slide.title || '轮播图'}`" @click="goSlide(i)">
                <span class="g-rail-tick"></span>
                <span class="g-rail-no">{{ String(i + 1).padStart(2, '0') }}</span>
              </button>
            </div>

            <div v-if="slides.length > 1" class="g-nav">
              <button type="button" class="g-nav-btn" aria-label="上一张" @click="prevSlide">‹</button>
              <button type="button" class="g-nav-btn" aria-label="下一张" @click="nextSlide">›</button>
            </div>
          </div>
          <div v-else class="band-fallback">
            <div class="fallback-eyebrow">
              <span class="eyebrow-dot"></span>
              RIDGE · 知识山脊
            </div>
            <h1 class="fallback-title">记录技术与思考</h1>
            <p class="fallback-sub">文章 · 笔记 · 量化探索</p>
          </div>

          <aside class="band-calendar">
            <div class="cal-head">
              <div class="cal-head-title">
                <span class="cal-kicker">RIDGE ALMANAC · 笔耕历</span>
                <div class="cal-title-row" :key="`${calYear}-${calMonth}`">
                  <span class="cal-title">{{ calMonthCn }}</span>
                  <span class="cal-sub">{{ calMonthEn }} · {{ calYear }}</span>
                  <span class="cal-seal" aria-hidden="true">{{ calSeason }}</span>
                </div>
              </div>
              <div class="cal-nav">
                <button class="cal-nav-btn" aria-label="上个月" @click="changeMonth(-1)">‹</button>
                <button class="cal-nav-btn" aria-label="下个月" @click="changeMonth(1)">›</button>
              </div>
            </div>
            <div class="cal-weekdays">
              <span v-for="w in weekLabels" :key="w" class="cal-weekday">{{ w }}</span>
            </div>
            <div class="cal-grid" :key="`g-${calYear}-${calMonth}`">
              <template v-for="(cell, i) in calDays" :key="i">
                <el-tooltip v-if="!cell.outside && cell.posts.length" placement="top" :show-after="120" :offset="10" popper-class="cal-pop" :disabled="!canHover">
                  <template #content>
                    <div class="cal-tip">
                      <div class="cal-tip-date">{{ calMonth }} 月 {{ cell.d }} 日 · {{ cell.posts.length }} 篇</div>
                      <div v-for="p in cell.posts.slice(0, 3)" :key="p.id" class="cal-tip-title">{{ p.title }}</div>
                      <div v-if="cell.posts.length > 3" class="cal-tip-more">等 {{ cell.posts.length }} 篇…</div>
                      <div class="cal-tip-hint">点击阅读最新一篇 ↗</div>
                    </div>
                  </template>
                  <button
                    type="button"
                    class="cal-day has-post"
                    :class="{ weekend: i % 7 >= 5, today: isToday(cell), multi: cell.posts.length > 1 }"
                    :aria-label="`${cell.d} 日，${cell.posts.length} 篇文章`"
                    @click="openCalDay(cell)"
                  >{{ cell.d }}</button>
                </el-tooltip>
                <span
                  v-else
                  class="cal-day"
                  :class="{ outside: cell.outside, weekend: !cell.outside && i % 7 >= 5, today: isToday(cell) }"
                >{{ cell.d }}</span>
              </template>
            </div>
            <!-- 笔耕山径：按日成文数起伏的月内小径 -->
            <div class="cal-ridge" :key="`r-${calYear}-${calMonth}`" aria-hidden="true">
              <svg viewBox="0 0 252 30" preserveAspectRatio="none">
                <polyline class="cal-ridge-line" pathLength="100" :points="ridgePoints" />
                <circle v-for="(dot, i) in ridgeDots" :key="i" class="cal-ridge-dot" :cx="dot.cx" :cy="dot.cy" r="2" />
              </svg>
            </div>
            <div class="cal-foot">
              <span class="cal-legend"><i></i>{{ calFootText }}</span>
            </div>
            <p class="cal-motto">在知识山脊上，持续前行</p>
          </aside>
        </div>
      </div>
    </section>

    <div class="xq-container content-grid">
      <!-- 左栏：分类导航 -->
      <aside class="sidebar">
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

        <section class="rail-block rail-about">
          <svg class="rail-ridge" width="44" height="16" viewBox="0 0 44 16" aria-hidden="true">
            <path d="M1 14.5 L11 2 L17 9 L23 0.6 L29.5 14 L34.5 6 L43 14"
              fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
          <div class="rail-name">Ridge</div>
          <p class="rail-desc">一个记录技术与思考的个人空间</p>
          <p class="rail-motto">在知识山脊上，持续前行</p>
        </section>
      </aside>

      <!-- 文章索引 -->
      <div class="article-column">
        <div ref="headRef" class="column-head" :class="{ 'is-stuck': headStuck }">
          <div class="column-head-titles">
            <span class="column-title">{{ activeFilterLabel }}</span>
            <span class="column-count" :key="listToken">{{ total }} 篇</span>
          </div>
          <div class="search-bar">
            <el-input v-model="keyword" class="search-input" placeholder="搜索文章标题或摘要…" clearable
              @keyup.enter="applySearch" @clear="applySearch">
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-button type="primary" class="search-btn" @click="applySearch">搜索</el-button>
          </div>
          <span class="head-rail" :class="{ on: fetching }" aria-hidden="true"><i></i></span>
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
          <div v-else class="index-list" :key="`list-${listToken}`">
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
    </div>

    <transition name="totop">
      <button v-if="showTop" class="to-top" type="button" aria-label="回到顶部" @click="backToTop">
        <svg viewBox="0 0 24 24" aria-hidden="true">
          <path d="M12 19V5M5.5 11.5 12 5l6.5 6.5" fill="none" stroke="currentColor" stroke-width="1.8"
            stroke-linecap="round" stroke-linejoin="round" />
        </svg>
      </button>
    </transition>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import dayjs from 'dayjs'
import { Search, View } from '@element-plus/icons-vue'
import { getArticlesApi, getCarouselSettingApi, getCategoriesApi, getTagsApi } from '../../api'

const loading = ref(true)
const loadError = ref(false)
const articles = ref([])
const categories = ref([])
const tags = ref([])
const total = ref(0)
const keyword = ref('')
const query = reactive({ page: 1, size: 6, categoryId: null, tagId: null })

/* 列表换场与滚动交互 */
const fetching = ref(false)
const listToken = ref(0)
const headStuck = ref(false)
const showTop = ref(false)
const headRef = ref(null)

const slides = ref([])
const reduceMotion = window.matchMedia?.('(prefers-reduced-motion: reduce)').matches ?? false
// 触屏设备没有悬停，日历的笔耕提示直接禁用（点按即跳转）
const canHover = !(window.matchMedia?.('(hover: none)').matches ?? false)

/* 自绘轮播：悬停暂停、期号导航、进度线 */
const AUTO_MS = 5600
const current = ref(0)
const hoverPause = ref(false)
const autoKey = ref(0)
let autoTimer = null
const clearAuto = () => {
  if (autoTimer) {
    clearTimeout(autoTimer)
    autoTimer = null
  }
}
const armAuto = () => {
  clearAuto()
  if (reduceMotion || slides.value.length < 2 || hoverPause.value) return
  autoKey.value++
  autoTimer = setTimeout(() => {
    current.value = (current.value + 1) % slides.value.length
    armAuto()
  }, AUTO_MS)
}
const goSlide = (i) => {
  if (!slides.value.length) return
  current.value = (i + slides.value.length) % slides.value.length
  armAuto()
}
const prevSlide = () => goSlide(current.value - 1)
const nextSlide = () => goSlide(current.value + 1)
watch(hoverPause, (paused) => {
  if (paused) clearAuto()
  else armAuto()
})

/* 山脊笔耕历 */
const weekLabels = ['一', '二', '三', '四', '五', '六', '日']
const today = new Date()
const calYear = ref(today.getFullYear())
const calMonth = ref(today.getMonth() + 1)

const MONTH_CN = ['一月', '二月', '三月', '四月', '五月', '六月', '七月', '八月', '九月', '十月', '十一月', '十二月']
const MONTH_EN = ['JAN', 'FEB', 'MAR', 'APR', 'MAY', 'JUN', 'JUL', 'AUG', 'SEP', 'OCT', 'NOV', 'DEC']
const MONTH_SEASON = ['冬', '冬', '春', '春', '春', '夏', '夏', '夏', '秋', '秋', '秋', '冬']
const calMonthCn = computed(() => MONTH_CN[calMonth.value - 1])
const calMonthEn = computed(() => MONTH_EN[calMonth.value - 1])
const calSeason = computed(() => MONTH_SEASON[calMonth.value - 1])

const postMap = ref({})
const calDays = computed(() => {
  const y = calYear.value
  const m = calMonth.value
  const pad = (n) => String(n).padStart(2, '0')
  const lead = (new Date(y, m - 1, 1).getDay() + 6) % 7
  const daysInMonth = new Date(y, m, 0).getDate()
  const prevMonthDays = new Date(y, m - 1, 0).getDate()
  const cells = []
  for (let i = lead - 1; i >= 0; i--) cells.push({ d: prevMonthDays - i, outside: true, posts: [] })
  for (let d = 1; d <= daysInMonth; d++) {
    const date = `${y}-${pad(m)}-${pad(d)}`
    cells.push({ d, outside: false, posts: postMap.value[date] || [] })
  }
  const rem = cells.length % 7
  if (rem) for (let d = 1; d <= 7 - rem; d++) cells.push({ d, outside: true, posts: [] })
  return cells
})
const monthPosts = computed(() => {
  const prefix = `${calYear.value}-${String(calMonth.value).padStart(2, '0')}-`
  let count = 0
  let latest = ''
  for (const [date, list] of Object.entries(postMap.value)) {
    if (!date.startsWith(prefix)) continue
    count += list.length
    if (date > latest) latest = date
  }
  return { count, latest }
})
const calFootText = computed(() => {
  const { count, latest } = monthPosts.value
  if (!count) return '本月尚未落笔'
  return `本月落笔 ${count} 篇 · 最近 ${dayjs(latest).format('MM·DD')}`
})

/* 笔耕山径：逐日成文数 → 折线起伏（最高 3 篇封顶） */
const monthPulse = computed(() => {
  const prefix = `${calYear.value}-${String(calMonth.value).padStart(2, '0')}-`
  const days = new Date(calYear.value, calMonth.value, 0).getDate()
  return Array.from({ length: days }, (_, i) => (postMap.value[`${prefix}${String(i + 1).padStart(2, '0')}`] || []).length)
})
const ridgeX = (i) => 6 + (i * 240) / Math.max(monthPulse.value.length - 1, 1)
const ridgePoints = computed(() => monthPulse.value
  .map((count, i) => `${ridgeX(i).toFixed(1)},${(26 - Math.min(count, 3) * 6).toFixed(1)}`)
  .join(' '))
const ridgeDots = computed(() => monthPulse.value
  .map((count, i) => (count ? { cx: ridgeX(i).toFixed(1), cy: 26 - Math.min(count, 3) * 6 } : null))
  .filter(Boolean))
const isToday = (cell) => !cell.outside && calYear.value === today.getFullYear()
  && calMonth.value === today.getMonth() + 1 && cell.d === today.getDate()
const changeMonth = (delta) => {
  const d = new Date(calYear.value, calMonth.value - 1 + delta, 1)
  calYear.value = d.getFullYear()
  calMonth.value = d.getMonth() + 1
}
const openCalDay = (cell) => {
  const target = cell.posts?.[0]
  if (target) router.push(`/article/${target.id}`)
}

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
  // 首次加载用骨架屏；之后筛选/翻页保留旧列表，等新数据到达再整体换场
  if (!articles.value.length) loading.value = true
  fetching.value = true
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
    listToken.value++
  } catch (e) {
    loadError.value = true
  } finally {
    loading.value = false
    fetching.value = false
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

const loadCarousel = async () => {
  try {
    const data = await getCarouselSettingApi()
    slides.value = Array.isArray(data?.slides) ? data.slides : []
  } catch (e) {
    slides.value = []
  }
  current.value = 0
  armAuto()
}

const loadArchive = async () => {
  try {
    const map = {}
    for (let page = 1; page <= 10; page++) {
      const data = await getArticlesApi({ page, size: 100 })
      const records = data.records || []
      for (const item of records) {
        const d = dayjs(item.publishedAt || item.createdAt)
        if (!d.isValid()) continue
        const date = d.format('YYYY-MM-DD')
        ;(map[date] || (map[date] = [])).push({ id: item.id, title: item.title })
      }
      if (records.length < 100) break
    }
    postMap.value = map
  } catch (e) {
    // 日历标记静默失败，不影响页面
  }
}

const onScroll = () => {
  showTop.value = window.scrollY > 480
  headStuck.value = headRef.value ? headRef.value.getBoundingClientRect().top <= 66 : false
}

const backToTop = () => {
  window.scrollTo({ top: 0, behavior: reduceMotion ? 'auto' : 'smooth' })
}

onMounted(async () => {
  window.addEventListener('scroll', onScroll, { passive: true })
  onScroll()
  loadCarousel()
  load()
  loadArchive()
  const [catList, tagList] = await Promise.all([getCategoriesApi(), getTagsApi()])
  categories.value = catList
  tags.value = tagList
})

onBeforeUnmount(() => {
  window.removeEventListener('scroll', onScroll)
  clearAuto()
})
</script>

<style scoped>
/* ---------- 报头：深色期刊封面（博客专属，与首页 Hero 区分） ---------- */
.band {
  position: relative;
  overflow: hidden;
  /* 上提 65px 让封面底延伸到粘性导航下方，配合透明导航融合 */
  margin-top: -65px;
  padding-top: 65px;
  color: var(--xq-cover-ink-soft);
  background:
    radial-gradient(1100px 520px at 84% -12%, var(--xq-cover-glow-green), transparent 62%),
    radial-gradient(900px 420px at -10% 110%, var(--xq-cover-glow-amber), transparent 60%),
    var(--xq-cover-bg);
  border-bottom: 1px solid var(--xq-cover-line);
}

.band-ridge {
  position: absolute;
  right: -40px;
  bottom: -12px;
  width: 560px;
  color: var(--xq-cover-ridge);
  pointer-events: none;
}

/* 山脊线开场描线 */
.band-ridge path {
  stroke-dasharray: 100;
  stroke-dashoffset: 100;
  animation: ridge-draw 1.8s 0.15s cubic-bezier(0.4, 0, 0.2, 1) forwards;
}

@keyframes ridge-draw {
  to {
    stroke-dashoffset: 0;
  }
}

.band-inner {
  position: relative;
  z-index: 1;
  padding-top: 44px;
  padding-bottom: 44px;
}

.band-main {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 280px;
  gap: 28px;
  align-items: stretch;
}

/* 左：山门之窗（自绘拱形画框轮播） */
.gallery {
  position: relative;
  min-width: 0;
  border-radius: 170px 170px 14px 14px;
  outline: none;
}

.gallery:focus-visible {
  outline: 2px solid var(--xq-cover-accent);
  outline-offset: 4px;
}

.gallery-stage {
  position: relative;
  height: 400px;
  overflow: hidden;
  border-radius: inherit;
  border: 1px solid var(--xq-cover-line-strong);
  background: var(--xq-cover-card);
}

/* 内衬一圈发丝画框，像装裱的留边 */
.gallery-stage::after {
  content: '';
  position: absolute;
  inset: 10px;
  z-index: 3;
  border: 1px solid rgba(245, 241, 230, 0.16);
  border-radius: 160px 160px 6px 6px;
  pointer-events: none;
}

.g-slide {
  position: absolute;
  inset: 0;
  display: block;
  opacity: 0;
  pointer-events: none;
  transition: opacity 0.85s ease;
}

.g-slide.active {
  opacity: 1;
  pointer-events: auto;
  z-index: 1;
}

.g-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.g-slide.active .g-img {
  animation: g-ken 7.5s ease-out;
}

@keyframes g-ken {
  from {
    transform: scale(1.06);
  }

  to {
    transform: scale(1);
  }
}

.g-shade {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(120% 90% at 6% 100%, rgba(11, 20, 16, 0.5), transparent 55%),
    linear-gradient(180deg, rgba(11, 20, 16, 0) 42%, rgba(11, 20, 16, 0.82) 100%);
}

/* 展签式文案 */
.g-cap {
  position: absolute;
  left: 34px;
  right: 120px;
  bottom: 30px;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 9px;
}

.g-rule {
  width: 26px;
  height: 2px;
  background: var(--xq-cover-accent);
}

.g-kicker {
  font-size: 11px;
  letter-spacing: 0.22em;
  color: rgba(245, 241, 230, 0.82);
}

.g-title {
  font-family: var(--xq-serif);
  font-size: 27px;
  font-weight: 700;
  line-height: 1.35;
  color: #fffdf7;
  text-shadow: 0 2px 20px rgba(0, 0, 0, 0.4);
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.g-cta {
  display: inline-flex;
  align-items: baseline;
  gap: 7px;
  font-size: 12.5px;
  letter-spacing: 0.2em;
  color: var(--xq-cover-accent);
}

.g-cta i {
  font-style: normal;
  transition: transform 0.28s ease;
}

a.g-slide:hover .g-cta i {
  transform: translateX(5px);
}

/* 激活页的展签分层入场 */
.g-slide.active .g-rule {
  animation: cap-rise 0.5s 0.08s cubic-bezier(0.22, 0.61, 0.36, 1) backwards;
}

.g-slide.active .g-kicker {
  animation: cap-rise 0.55s 0.14s cubic-bezier(0.22, 0.61, 0.36, 1) backwards;
}

.g-slide.active .g-title {
  animation: cap-rise 0.6s 0.22s cubic-bezier(0.22, 0.61, 0.36, 1) backwards;
}

.g-slide.active .g-cta {
  animation: cap-rise 0.6s 0.34s cubic-bezier(0.22, 0.61, 0.36, 1) backwards;
}

@keyframes cap-rise {
  from {
    opacity: 0;
    transform: translateY(12px);
  }

  to {
    opacity: 1;
    transform: none;
  }
}

/* 右侧竖排期号 */
.g-rail {
  position: absolute;
  top: 50%;
  right: 22px;
  transform: translateY(-50%);
  z-index: 4;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 13px;
}

.g-rail-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 2px 0;
  border: none;
  background: none;
  cursor: pointer;
  color: rgba(245, 241, 230, 0.42);
  font-family: var(--xq-serif);
  font-size: 12.5px;
  letter-spacing: 0.08em;
  font-variant-numeric: tabular-nums;
  transition: color 0.2s;
}

.g-rail-btn:hover {
  color: rgba(245, 241, 230, 0.9);
}

.g-rail-btn.active {
  color: #fffdf7;
  font-weight: 700;
}

.g-rail-tick {
  width: 0;
  height: 1.5px;
  border-radius: 1px;
  background: var(--xq-cover-accent);
  transition: width 0.3s cubic-bezier(0.22, 0.61, 0.36, 1);
}

.g-rail-btn.active .g-rail-tick {
  width: 18px;
}

/* 右下换页箭钮 */
.g-nav {
  position: absolute;
  right: 16px;
  bottom: 16px;
  z-index: 4;
  display: flex;
  gap: 8px;
  opacity: 0;
  transform: translateY(4px);
  transition: opacity 0.25s, transform 0.25s;
}

.gallery:hover .g-nav,
.gallery:focus-within .g-nav {
  opacity: 1;
  transform: none;
}

.g-nav-btn {
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  border: 1px solid rgba(245, 241, 230, 0.3);
  border-radius: 50%;
  background: rgba(11, 20, 16, 0.45);
  backdrop-filter: blur(6px);
  color: #fffdf7;
  font-size: 16px;
  line-height: 1;
  cursor: pointer;
  transition: background 0.2s, border-color 0.2s;
}

.g-nav-btn:hover {
  background: var(--xq-primary);
  border-color: var(--xq-primary);
}

/* 自动翻阅进度线 */
.g-progress {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: 2px;
  z-index: 4;
  background: linear-gradient(90deg, var(--xq-cover-accent), rgba(245, 241, 230, 0.55));
  transform-origin: left;
  transform: scaleX(0);
  animation: g-progress 5.6s linear forwards;
}

.g-progress.paused {
  animation-play-state: paused;
}

@keyframes g-progress {
  to {
    transform: scaleX(1);
  }
}

/* 无轮播配置时回退为品牌标题 */
.band-fallback {
  display: flex;
  flex-direction: column;
  justify-content: center;
  min-height: 400px;
  padding: 8px 6px;
}

.fallback-eyebrow {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  letter-spacing: 0.22em;
  color: var(--xq-cover-ink-muted);
  margin-bottom: 18px;
}

.eyebrow-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--xq-amber);
}

.fallback-title {
  margin: 0 0 14px;
  font-family: var(--xq-serif);
  font-size: 44px;
  font-weight: 700;
  line-height: 1.18;
  color: var(--xq-cover-ink);
}

.fallback-sub {
  margin: 0;
  font-size: 14.5px;
  letter-spacing: 0.3em;
  color: var(--xq-cover-ink-muted);
}

/* 右：山脊笔耕历（台历） */
.band-calendar {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 18px 18px 12px;
  border: 1px solid var(--xq-cover-line);
  border-radius: 12px;
  background: var(--xq-cover-card);
  perspective: 760px;
}

.cal-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
}

.cal-head-title {
  display: flex;
  flex-direction: column;
  gap: 5px;
  min-width: 0;
}

.cal-kicker {
  font-family: var(--xq-mono);
  font-size: 9px;
  letter-spacing: 0.22em;
  color: var(--xq-cover-ink-faint);
  white-space: nowrap;
}

.cal-title-row {
  display: flex;
  align-items: baseline;
  gap: 8px;
  animation: cal-in 0.3s ease-out;
}

/* 换月像掀一页台历：绕顶边翻入 */
.cal-grid {
  animation: cal-flip 0.42s cubic-bezier(0.22, 0.61, 0.36, 1);
  transform-origin: top center;
}

@keyframes cal-in {
  from {
    opacity: 0;
    transform: translateY(5px);
  }

  to {
    opacity: 1;
    transform: none;
  }
}

@keyframes cal-flip {
  from {
    opacity: 0;
    transform: rotateX(-28deg) translateY(-3px);
  }

  to {
    opacity: 1;
    transform: rotateX(0);
  }
}

.cal-title {
  font-family: var(--xq-serif);
  font-size: 22px;
  font-weight: 700;
  letter-spacing: 0.06em;
  line-height: 1.1;
  color: var(--xq-cover-ink);
}

.cal-sub {
  font-family: var(--xq-mono);
  font-size: 9.5px;
  letter-spacing: 0.14em;
  color: var(--xq-cover-ink-faint);
  font-variant-numeric: tabular-nums;
}

/* 节气闲章：略歪的朱文小印 */
.cal-seal {
  align-self: center;
  width: 21px;
  height: 21px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border: 1.5px solid var(--xq-cover-accent);
  border-radius: 3px;
  box-shadow: inset 0 0 0 1px rgba(245, 241, 230, 0.14);
  color: var(--xq-cover-accent);
  font-family: var(--xq-serif);
  font-size: 11.5px;
  font-weight: 700;
  line-height: 1;
  transform: rotate(-7deg) translateY(-2px);
  user-select: none;
}

.cal-nav {
  display: flex;
  gap: 4px;
  padding-top: 2px;
}

.cal-nav-btn {
  width: 24px;
  height: 24px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  border: 1px solid var(--xq-cover-line-strong);
  border-radius: 4px;
  background: transparent;
  color: var(--xq-cover-ink-muted);
  font-size: 14px;
  line-height: 1;
  cursor: pointer;
  transition: color 0.15s, border-color 0.15s;
}

.cal-nav-btn:hover {
  color: var(--xq-cover-accent);
  border-color: var(--xq-cover-accent);
}

.cal-weekdays {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  padding-bottom: 7px;
  border-bottom: 1px solid var(--xq-cover-line);
}

.cal-weekday {
  text-align: center;
  font-size: 11px;
  letter-spacing: 0.08em;
  color: var(--xq-cover-ink-faint);
}

.cal-grid {
  flex: 1;
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  grid-auto-rows: 1fr;
  min-height: 0;
}

.cal-day {
  position: relative;
  width: 26px;
  height: 26px;
  margin: auto;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  border: none;
  border-radius: 50%;
  background: transparent;
  font-family: inherit;
  font-size: 12.5px;
  color: var(--xq-cover-ink-soft);
  font-variant-numeric: tabular-nums;
  transition: background 0.15s, transform 0.15s, color 0.15s;
}

button.cal-day:hover {
  transform: scale(1.12);
}

.cal-day.outside {
  color: var(--xq-cover-ink-ghost);
}

.cal-day.weekend {
  color: var(--xq-cover-accent-soft);
}

.cal-day.has-post {
  cursor: pointer;
  font-weight: 600;
}

/* 落笔日：一道手写般的琥珀短划 */
.cal-day.has-post::after {
  content: '';
  position: absolute;
  left: 50%;
  bottom: 2px;
  width: 8px;
  height: 2px;
  margin-left: -4px;
  border-radius: 2px;
  background: var(--xq-cover-accent);
  transform: rotate(-3deg);
  transition: width 0.2s ease, margin-left 0.2s ease;
}

.cal-day.has-post.multi::after {
  width: 12px;
  height: 2px;
  margin-left: -6px;
  box-shadow: 0 3px 0 -0.4px var(--xq-cover-accent);
}

.cal-day.has-post:hover::after {
  width: 13px;
  margin-left: -6.5px;
}

.cal-day.has-post:hover {
  background: var(--xq-cover-line);
}

.cal-day.today {
  color: var(--xq-cover-today-ink);
  background: var(--xq-amber);
  font-weight: 700;
}

/* 今日缓脉冲琥珀光环 */
.cal-day.today::before {
  content: '';
  position: absolute;
  inset: -4px;
  border: 1px solid var(--xq-amber);
  border-radius: 50%;
  pointer-events: none;
  animation: today-pulse 2.6s ease-out infinite;
}

@keyframes today-pulse {
  0% {
    transform: scale(0.72);
    opacity: 0.55;
  }

  65%,
  100% {
    transform: scale(1.18);
    opacity: 0;
  }
}

.cal-day.today:hover,
.cal-day.today.has-post:hover {
  background: var(--xq-amber);
}

.cal-day.today.has-post::after {
  background: var(--xq-cover-today-ink);
}

/* 笔耕山径：月内逐日成文起伏 */
.cal-ridge {
  margin-top: 2px;
}

.cal-ridge svg {
  display: block;
  width: 100%;
  height: 26px;
  overflow: visible;
}

.cal-ridge-line {
  fill: none;
  stroke: var(--xq-cover-accent);
  stroke-width: 1.3;
  stroke-linecap: round;
  stroke-linejoin: round;
  opacity: 0.85;
  stroke-dasharray: 100;
  stroke-dashoffset: 100;
  animation: ridge-pulse-draw 1s 0.12s ease-out forwards;
}

.cal-ridge-dot {
  fill: var(--xq-cover-accent);
  animation: dot-in 0.4s 0.55s both;
}

@keyframes ridge-pulse-draw {
  to {
    stroke-dashoffset: 0;
  }
}

@keyframes dot-in {
  from {
    opacity: 0;
  }

  to {
    opacity: 1;
  }
}

.cal-foot {
  display: flex;
  align-items: center;
  justify-content: center;
  padding-top: 8px;
  border-top: 1px solid var(--xq-cover-line);
}

.cal-legend {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-family: var(--xq-mono);
  font-size: 10px;
  letter-spacing: 0.08em;
  color: var(--xq-cover-ink-faint);
  font-variant-numeric: tabular-nums;
}

.cal-legend i {
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: var(--xq-cover-accent);
}

.cal-motto {
  margin: 0;
  text-align: center;
  font-size: 11px;
  letter-spacing: 0.12em;
  color: var(--xq-cover-accent-soft);
}

/* 笔耕历提示卡：米纸小笺（popper 挂载在 body，根样式需全局锚定） */
:global(.cal-pop) {
  padding: 10px 12px !important;
  background: var(--xq-sheet) !important;
  border: 1px solid var(--xq-line-strong) !important;
  border-radius: 8px !important;
  box-shadow: 0 18px 40px -24px rgba(14, 22, 17, 0.5) !important;
}

:global(.cal-pop .el-popper__arrow::before) {
  background: var(--xq-sheet) !important;
  border-color: var(--xq-line-strong) !important;
}

.cal-tip {
  max-width: 250px;
}

.cal-tip::before {
  content: '';
  display: block;
  width: 18px;
  height: 2px;
  margin-bottom: 7px;
  background: var(--xq-amber);
}

.cal-tip-date {
  margin-bottom: 6px;
  font-size: 10.5px;
  letter-spacing: 0.12em;
  color: var(--xq-ink-muted);
  font-variant-numeric: tabular-nums;
}

.cal-tip-title {
  font-size: 12.5px;
  line-height: 1.55;
  color: var(--xq-ink);
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
}

.cal-tip-more {
  margin-top: 3px;
  font-size: 11px;
  color: var(--xq-ink-muted);
}

.cal-tip-hint {
  margin-top: 8px;
  font-size: 10.5px;
  letter-spacing: 0.1em;
  color: var(--xq-amber);
}

/* 搜索栏（目次头部） */
.search-bar {
  display: flex;
  gap: 8px;
  width: min(380px, 100%);
}

.search-input {
  flex: 1;
}

.search-input :deep(.el-input__wrapper) {
  height: 36px;
  padding: 2px 12px;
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
  font-size: 14px;
  color: var(--xq-ink);
}

.search-input :deep(.el-input__prefix) {
  color: var(--xq-ink-muted);
}

.search-btn {
  height: 36px;
  padding: 0 18px;
  letter-spacing: 0.12em;
}

/* ---------- 正文区 ---------- */
.content-grid {
  display: grid;
  grid-template-columns: 228px minmax(0, 1fr);
  gap: 44px;
  padding-top: 36px;
  padding-bottom: 64px;
  align-items: start;
}

.article-column {
  min-width: 0;
}

/* 目次栏：滚动时吸顶；轻微负边距让背景与索引行的悬停卡片同宽 */
.column-head {
  position: sticky;
  top: 65px;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px 20px;
  flex-wrap: wrap;
  margin: 0 -14px 4px;
  padding: 12px 14px;
  border-bottom: 1px solid var(--xq-line-strong);
  transition: background 0.25s, box-shadow 0.25s, border-color 0.25s;
}

.column-head.is-stuck {
  background: color-mix(in srgb, var(--xq-paper) 90%, transparent);
  backdrop-filter: blur(12px);
  box-shadow: 0 16px 28px -24px rgba(14, 22, 17, 0.55);
  border-bottom-color: var(--xq-line);
}

/* 筛选/翻页请求中的细扫线 */
.head-rail {
  position: absolute;
  left: 0;
  right: 0;
  bottom: -1px;
  height: 2px;
  overflow: hidden;
  pointer-events: none;
  opacity: 0;
  transition: opacity 0.2s;
}

.head-rail.on {
  opacity: 1;
}

.head-rail i {
  position: absolute;
  top: 0;
  bottom: 0;
  width: 34%;
  background: linear-gradient(90deg, transparent, var(--xq-primary) 30%, var(--xq-amber) 70%, transparent);
}

.head-rail.on i {
  animation: rail-sweep 0.9s cubic-bezier(0.4, 0, 0.2, 1) infinite;
}

@keyframes rail-sweep {
  from {
    left: -38%;
  }

  to {
    left: 104%;
  }
}

.column-head-titles {
  display: flex;
  align-items: baseline;
  gap: 10px;
}

.column-title {
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.2em;
  color: var(--xq-ink-muted);
}

.column-count {
  display: inline-block;
  font-size: 12.5px;
  color: var(--xq-ink-muted);
  font-variant-numeric: tabular-nums;
  animation: count-pop 0.4s ease-out;
}

@keyframes count-pop {
  from {
    opacity: 0;
    transform: translateY(4px);
  }

  to {
    opacity: 1;
    transform: none;
  }
}

/* 目次式索引行 */
.index-row {
  position: relative;
  isolation: isolate;
  display: flex;
  align-items: flex-start;
  gap: 20px;
  padding: 24px 0;
  border-bottom: 1px solid var(--xq-line);
  cursor: pointer;
  transition: opacity 0.22s ease;
}

/* 悬停：其余行让焦，当前行浮起成纸卡 */
.index-list:hover .index-row:not(:hover) {
  opacity: 0.56;
}

.index-row::before {
  content: '';
  position: absolute;
  inset: 4px -14px;
  z-index: -1;
  border: 1px solid var(--xq-line);
  border-radius: 8px;
  background: linear-gradient(180deg, var(--xq-sheet), color-mix(in srgb, var(--xq-sheet) 90%, var(--xq-paper-deep)));
  box-shadow: 0 18px 36px -26px rgba(14, 22, 17, 0.45);
  opacity: 0;
  transform: translateY(4px);
  transition: opacity 0.22s ease, transform 0.22s ease;
  pointer-events: none;
}

.index-row:hover::before {
  opacity: 1;
  transform: none;
}

/* 底缘墨绿→琥珀扫线 */
.index-row::after {
  content: '';
  position: absolute;
  left: -14px;
  right: -14px;
  bottom: -1px;
  height: 2px;
  background: linear-gradient(90deg, var(--xq-primary), var(--xq-amber) 72%, transparent);
  transform: scaleX(0);
  transform-origin: left;
  transition: transform 0.32s cubic-bezier(0.22, 0.61, 0.36, 1);
  pointer-events: none;
}

.index-row:hover::after {
  transform: scaleX(1);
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
  transition: opacity 0.18s, transform 0.18s;
}

.index-row:hover .index-no {
  opacity: 1;
  transform: translateY(-1px);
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
  transition: border-color 0.25s;
}

.index-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  transition: transform 0.55s cubic-bezier(0.22, 0.61, 0.36, 1);
}

.index-row:hover .index-thumb {
  border-color: var(--xq-amber);
}

.index-row:hover .index-thumb img {
  transform: scale(1.06);
}

.row-arrow {
  position: absolute;
  right: 0;
  bottom: 22px;
  font-size: 15px;
  color: var(--xq-primary);
  opacity: 0;
  transform: translateX(-6px);
  transition: opacity 0.18s, transform 0.18s, color 0.18s;
}

.index-row:hover .row-arrow {
  opacity: 1;
  color: var(--xq-amber);
  transform: translateX(2px);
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
  color: #fffdf7;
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

.band-main {
  animation: xq-rise 0.5s ease-out both;
}

.band-calendar {
  animation: xq-rise 0.5s 0.12s ease-out both;
}

.column-head {
  animation: xq-rise 0.45s 0.2s ease-out both;
}

/* backwards 而非 both：动画结束后恢复常规 opacity，行悬停的让焦调光才生效 */
.index-row {
  animation: xq-rise 0.45s ease-out backwards;
  animation-delay: calc(0.26s + var(--d, 0) * 70ms);
}

.sidebar {
  animation: xq-rise 0.5s 0.34s ease-out both;
}

/* 回顶 */
.to-top {
  position: fixed;
  right: 28px;
  bottom: 30px;
  z-index: 30;
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  border: 1px solid var(--xq-line-strong);
  border-radius: 50%;
  background: var(--xq-sheet);
  color: var(--xq-primary);
  cursor: pointer;
  box-shadow: 0 16px 32px -20px rgba(14, 22, 17, 0.55);
  transition: background 0.2s, color 0.2s, transform 0.2s, border-color 0.2s;
}

.to-top svg {
  width: 18px;
  height: 18px;
}

.to-top:hover {
  background: var(--xq-primary);
  border-color: var(--xq-primary);
  color: #fffdf7;
  transform: translateY(-3px);
}

.to-top:active {
  transform: translateY(-1px) scale(0.96);
}

.totop-enter-active,
.totop-leave-active {
  transition: opacity 0.24s ease, transform 0.24s ease;
}

.totop-enter-from,
.totop-leave-to {
  opacity: 0;
  transform: translateY(10px) scale(0.9);
}

@media (prefers-reduced-motion: reduce) {
  .band-main,
  .band-calendar,
  .column-head,
  .index-row,
  .sidebar,
  .band-ridge path,
  .cal-title-row,
  .cal-grid,
  .column-count {
    animation: none;
  }

  .g-slide.active .g-img,
  .g-slide.active .g-rule,
  .g-slide.active .g-kicker,
  .g-slide.active .g-title,
  .g-slide.active .g-cta,
  .cal-day.today::before,
  .cal-ridge-line,
  .cal-ridge-dot,
  .head-rail.on i {
    animation: none;
  }

  .cal-ridge-line {
    stroke-dashoffset: 0;
  }

  .head-rail.on i {
    left: 0;
    width: 100%;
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
  .band-main {
    grid-template-columns: 1fr;
  }

  .band-calendar {
    gap: 8px;
    padding: 16px 18px 12px;
  }

  .cal-grid {
    grid-auto-rows: 34px;
  }

  .gallery {
    border-radius: 110px 110px 12px 12px;
  }

  .gallery-stage {
    height: 300px;
  }

  .gallery-stage::after {
    border-radius: 100px 100px 6px 6px;
  }

  .band-fallback {
    min-height: 300px;
  }

  .band-ridge {
    display: none;
  }
}

@media (max-width: 900px) {
  .content-grid {
    grid-template-columns: 1fr;
    gap: 28px;
  }

  /* 移动端：分类置顶，标签/关于沉底，正文紧跟分类 */
  .sidebar {
    display: contents;
  }

  .rail-block:nth-child(1) {
    order: 0;
  }

  .article-column {
    order: 1;
  }

  .rail-block:nth-child(2) {
    order: 2;
  }

  .rail-block:nth-child(3) {
    order: 3;
  }

  /* 移动端分类改为横向胶囊，避免占满首屏 */
  .cat-list {
    display: flex;
    flex-wrap: wrap;
    gap: 6px 12px;
  }

  .cat-list li {
    padding: 4px 12px;
    border: 1px solid var(--xq-line-strong);
    border-radius: 999px;
  }

  .cat-list li.active {
    border-color: var(--xq-primary);
  }

  .cat-list li.active::before {
    display: none;
  }
}

@media (max-width: 640px) {
  /* 窄屏目次栏不吸顶，避免占去过多可视高度 */
  .column-head {
    position: relative;
    top: auto;
  }

  .column-head.is-stuck {
    background: transparent;
    backdrop-filter: none;
    box-shadow: none;
    border-bottom-color: var(--xq-line-strong);
  }

  .to-top {
    right: 16px;
    bottom: 20px;
    width: 40px;
    height: 40px;
  }

  .band-inner {
    padding-top: 28px;
    padding-bottom: 28px;
  }

  .gallery {
    border-radius: 84px 84px 10px 10px;
  }

  .gallery-stage {
    height: 210px;
  }

  .gallery-stage::after {
    inset: 7px;
    border-radius: 76px 76px 5px 5px;
  }

  .g-cap {
    left: 18px;
    right: 58px;
    bottom: 13px;
    gap: 6px;
  }

  .g-rule {
    width: 18px;
  }

  .g-kicker {
    font-size: 10px;
  }

  .g-title {
    font-size: 18px;
  }

  .g-rail {
    right: 12px;
    gap: 9px;
  }

  .g-rail-btn {
    font-size: 11px;
  }

  .g-rail-tick {
    display: none;
  }

  .g-nav {
    display: none;
  }

  .band-fallback {
    min-height: 210px;
  }

  .fallback-title {
    font-size: 32px;
  }

  .search-bar {
    width: 100%;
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
}
</style>
