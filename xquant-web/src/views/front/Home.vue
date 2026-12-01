<template>
  <div class="home">
    <!-- Hero -->
    <section class="hero" :style="heroStyle">
      <video v-if="isHeroVideo" class="hero-media" :src="hero.videoUrl" autoplay muted loop playsinline></video>
      <div v-if="isHeroMedia" class="hero-mask"></div>
      <div class="hero-inner xq-container">
        <h1 class="hero-title">记录技术与思考</h1>
        <p class="hero-subtitle">文章 · 笔记 · 量化探索</p>
        <div class="hero-search">
          <el-input v-model="keyword" placeholder="搜索文章标题或摘要…" clearable size="large"
            @keyup.enter="applySearch" @clear="applySearch">
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" size="large" class="search-btn" @click="applySearch">搜索</el-button>
        </div>
      </div>
    </section>

    <div class="xq-container content-grid">
      <!-- 文章列表 -->
      <div class="article-column">
        <div v-if="loading" class="loading-wrap">
          <el-skeleton :rows="6" animated />
        </div>
        <template v-else>
          <div v-if="articles.length === 0" class="empty-wrap">
            <el-empty description="暂无文章，去后台发布第一篇吧" />
          </div>
          <div v-for="item in articles" :key="item.id" class="article-card" @click="$router.push(`/article/${item.id}`)">
            <div class="card-cover" :style="coverStyle(item)">
              <img v-if="item.coverUrl" :src="item.coverUrl" class="cover-img" />
              <span v-else class="cover-letter">{{ item.title?.[0] }}</span>
              <span v-if="item.isTop === 1" class="top-badge">置顶</span>
            </div>
            <div class="card-body">
              <h2 class="card-title">{{ item.title }}</h2>
              <p class="card-summary">{{ item.summary || '暂无摘要' }}</p>
              <div class="card-meta">
                <span>{{ categoryName(item.categoryId) }}</span>
                <span class="meta-dot">·</span>
                <span>{{ formatDate(item.publishedAt || item.createdAt) }}</span>
                <span class="meta-dot">·</span>
                <span><el-icon><View /></el-icon> {{ item.viewCount }}</span>
              </div>
            </div>
          </div>

          <div class="pagination-wrap">
            <el-pagination background layout="prev, pager, next" :total="total" :page-size="query.size"
              :current-page="query.page" @current-change="changePage" />
          </div>
        </template>
      </div>

      <!-- 侧边栏 -->
      <aside class="sidebar">
        <div class="side-card profile-card">
          <div class="profile-avatar">R</div>
          <div class="profile-name">Ridge</div>
          <div class="profile-desc">一个记录技术与思考的个人空间</div>
        </div>

        <div class="side-card">
          <div class="side-title">分类</div>
          <div class="side-list">
            <div class="side-item" :class="{ active: !query.categoryId }" @click="selectCategory(null)">
              全部文章
            </div>
            <div v-for="cat in categories" :key="cat.id" class="side-item"
              :class="{ active: query.categoryId === cat.id }" @click="selectCategory(cat.id)">
              {{ cat.name }}
            </div>
          </div>
        </div>

        <div class="side-card">
          <div class="side-title">标签</div>
          <div class="tag-cloud">
            <span v-for="tag in tags" :key="tag.id" class="tag-chip"
              :class="{ active: query.tagId === tag.id }" @click="selectTag(tag.id)">
              {{ tag.name }}
            </span>
          </div>
        </div>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import dayjs from 'dayjs'
import { Search, View } from '@element-plus/icons-vue'
import { getArticlesApi, getCategoriesApi, getHeroSettingApi, getTagsApi } from '../../api'

const loading = ref(true)
const articles = ref([])
const categories = ref([])
const tags = ref([])
const total = ref(0)
const keyword = ref('')
const query = reactive({ page: 1, size: 6, categoryId: null, tagId: null })

const hero = reactive({ type: 'default', color: '', imageUrl: '', videoUrl: '' })
const isHeroVideo = computed(() => hero.type === 'video' && !!hero.videoUrl)
const isHeroMedia = computed(() => (hero.type === 'image' && !!hero.imageUrl) || isHeroVideo.value)
const heroStyle = computed(() => {
  if (hero.type === 'color' && hero.color) return { background: hero.color }
  if (hero.type === 'image' && hero.imageUrl) return { backgroundImage: `url("${hero.imageUrl}")` }
  return {}
})

const coverGradients = [
  'linear-gradient(135deg, #6366f1, #8b5cf6)',
  'linear-gradient(135deg, #0ea5e9, #6366f1)',
  'linear-gradient(135deg, #f59e0b, #ef4444)',
  'linear-gradient(135deg, #10b981, #0ea5e9)'
]

const coverStyle = (item) => {
  if (item.coverUrl) return {}
  return { background: coverGradients[item.id % coverGradients.length] }
}

const formatDate = (date) => (date ? dayjs(date).format('YYYY-MM-DD') : '')
const categoryName = (id) => categories.value.find((c) => c.id === id)?.name || '未分类'

const load = async () => {
  loading.value = true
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
  } finally {
    loading.value = false
  }
}

const applySearch = () => {
  query.page = 1
  load()
}

const selectCategory = (id) => {
  query.categoryId = id
  query.page = 1
  load()
}

const selectTag = (id) => {
  query.tagId = query.tagId === id ? null : id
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
    // 接口异常时保持默认渐变背景
  }
}

onMounted(async () => {
  loadHero()
  load()
  const [catList, tagList] = await Promise.all([getCategoriesApi(), getTagsApi()])
  categories.value = catList
  tags.value = tagList
})
</script>

<style scoped>
.hero {
  position: relative;
  overflow: hidden;
  background: linear-gradient(160deg, #1e1b4b 0%, #4338ca 55%, #7c3aed 100%);
  background-size: cover;
  background-position: center;
  padding: 64px 0 72px;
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
  background: rgba(15, 23, 42, 0.45);
}

.hero-inner {
  position: relative;
  z-index: 1;
  text-align: center;
  color: #fff;
}

.hero-title {
  font-size: 36px;
  font-weight: 800;
  margin: 0 0 12px;
  letter-spacing: 1px;
}

.hero-subtitle {
  margin: 0 0 28px;
  opacity: 0.75;
  font-size: 15px;
  letter-spacing: 2px;
}

.hero-search {
  max-width: 520px;
  margin: 0 auto;
  display: flex;
  gap: 10px;
}

.search-btn {
  flex-shrink: 0;
}

.content-grid {
  display: grid;
  grid-template-columns: 1fr 280px;
  gap: 24px;
  margin-top: -40px;
  padding-bottom: 48px;
  align-items: start;
}

.article-column {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.article-card {
  background: var(--xq-card-bg);
  border-radius: 14px;
  overflow: hidden;
  cursor: pointer;
  border: 1px solid var(--xq-border);
  display: flex;
  transition: transform 0.2s, box-shadow 0.2s;
}

.article-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 28px rgba(79, 70, 229, 0.12);
}

.card-cover {
  width: 190px;
  min-height: 128px;
  flex-shrink: 0;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  position: absolute;
  inset: 0;
}

.cover-letter {
  color: rgba(255, 255, 255, 0.85);
  font-size: 44px;
  font-weight: 800;
}

.top-badge {
  position: absolute;
  top: 10px;
  left: 10px;
  background: rgba(0, 0, 0, 0.35);
  backdrop-filter: blur(4px);
  color: #fbbf24;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 999px;
}

.card-body {
  padding: 18px 20px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  min-width: 0;
}

.card-title {
  margin: 0 0 8px;
  font-size: 18px;
  font-weight: 700;
}

.card-summary {
  margin: 0 0 12px;
  color: var(--xq-text-secondary);
  font-size: 13.5px;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--xq-text-secondary);
  font-size: 12.5px;
}

.card-meta .el-icon {
  vertical-align: -2px;
}

.meta-dot {
  opacity: 0.45;
}

.sidebar {
  display: flex;
  flex-direction: column;
  gap: 16px;
  position: sticky;
  top: 80px;
}

.side-card {
  background: var(--xq-card-bg);
  border-radius: 14px;
  border: 1px solid var(--xq-border);
  padding: 18px;
}

.profile-card {
  text-align: center;
  padding: 26px 18px;
}

.profile-avatar {
  width: 56px;
  height: 56px;
  margin: 0 auto 12px;
  border-radius: 16px;
  background: linear-gradient(135deg, #166534, #0f3d24);
  color: #fff;
  font-size: 26px;
  font-weight: 800;
  display: flex;
  align-items: center;
  justify-content: center;
}

.profile-name {
  font-weight: 700;
  margin-bottom: 6px;
}

.profile-desc {
  font-size: 12.5px;
  color: var(--xq-text-secondary);
  line-height: 1.6;
}

.side-title {
  font-size: 14px;
  font-weight: 700;
  margin-bottom: 12px;
}

.side-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.side-item {
  padding: 8px 12px;
  border-radius: 8px;
  font-size: 13.5px;
  color: var(--xq-text-secondary);
  cursor: pointer;
  transition: all 0.15s;
}

.side-item:hover {
  background: #f3f4f8;
}

.side-item.active {
  background: #eef0ff;
  color: var(--xq-primary);
  font-weight: 600;
}

.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag-chip {
  padding: 5px 12px;
  border-radius: 999px;
  background: #f3f4f8;
  font-size: 12.5px;
  color: var(--xq-text-secondary);
  cursor: pointer;
  transition: all 0.15s;
}

.tag-chip:hover {
  background: #e5e7f5;
}

.tag-chip.active {
  background: var(--xq-primary);
  color: #fff;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: 12px 0;
}

.loading-wrap,
.empty-wrap {
  background: var(--xq-card-bg);
  border-radius: 14px;
  border: 1px solid var(--xq-border);
  padding: 24px;
}

@media (max-width: 900px) {
  .content-grid {
    grid-template-columns: 1fr;
  }

  .sidebar {
    position: static;
  }

  .card-cover {
    width: 120px;
  }
}
</style>
