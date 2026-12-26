<template>
  <div class="overview">
    <header class="overview-head">
      <h2>站点概览</h2>
      <span v-if="updated">{{ updated }} 更新</span>
      <el-button circle :icon="Refresh" :loading="loading" aria-label="刷新看板" @click="load" />
    </header>
    <el-alert v-if="failed.length" type="warning" :closable="false" :title="failed.join('、') + '加载失败，请刷新重试'" />
    <div class="metrics">
      <router-link v-for="item in metrics" :key="item.key" :to="'/admin/' + item.to"
        :style="{ '--tone': item.color }" class="panel metric">
        <div><el-icon><component :is="item.icon" /></el-icon>{{ item.label }}<el-icon><TopRight /></el-icon></div>
        <strong :title="format(item.key)">{{ format(item.key) }}</strong>
      </router-link>
    </div>
    <div v-if="loading && !stats" class="overview-grid">
      <el-skeleton v-for="n in 2" :key="n" class="panel" :rows="5" animated />
    </div>
    <div v-else class="overview-grid">
      <OverviewCharts v-if="stats" :stats="stats" />
      <section class="panel">
        <header><h2>最新文章</h2><router-link to="/admin/articles">全部文章 ↗</router-link></header>
        <div v-for="post in articles" :key="post.id" class="recent">
          <MediaThumb class="cover" :src="post.coverUrl" :alt="post.title" :width="160" />
          <router-link :to="'/admin/articles/edit/' + post.id" :title="post.title">{{ post.title }}</router-link>
          <el-tag size="small" :type="post.status ? 'success' : 'info'">{{ post.status ? '已发布' : '草稿' }}</el-tag>
          <span><el-icon><View /></el-icon>{{ (post.viewCount || 0).toLocaleString() }}</span>
          <time>{{ post.createdAt?.slice(5,10) }}</time>
        </div>
        <el-empty v-if="!articles.length" :description="loading ? '正在加载' : '暂无文章'" :image-size="66" />
      </section>
      <section class="panel">
        <header><h2>最近上传</h2><router-link to="/admin/files">文件管理 ↗</router-link></header>
        <div v-if="files.length" class="uploads">
          <MediaThumb v-for="file in files" :key="file.id" :src="file.url" :alt="file.originalName"
            :urls="urls" :width="360" />
        </div>
        <el-empty v-else :description="loading ? '正在加载' : '暂无上传记录'" :image-size="66" />
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, onBeforeUnmount, ref } from 'vue'
import { View, Document, ChatDotRound, User, EditPen, Refresh, TopRight } from '@element-plus/icons-vue'
import { adminGetDashboardApi, adminGetArticlesApi, adminGetFilesApi } from '../../api'
import MediaThumb from './MediaThumb.vue'
import OverviewCharts from './OverviewCharts.vue'

const metrics = [
  { label: '累计浏览', key: 'totalViews', icon: View, to: 'articles', color: '#ffffff' },
  { label: '已发布文章', key: 'articleCount', icon: Document, to: 'articles?status=1', color: '#356bf2' },
  { label: '已通过评论', key: 'commentCount', icon: ChatDotRound, to: 'comments?status=1', color: '#0aa589' },
  { label: '注册用户', key: 'userCount', icon: User, to: 'users', color: '#8559ee' },
  { label: '草稿', key: 'draftCount', icon: EditPen, to: 'articles?status=0', color: '#e98624' }
]
const stats = ref(null)
const articles = ref([])
const files = ref([])
const urls = computed(() => files.value.map(file => file.url))
const loading = ref(false)
const failed = ref([])
const updated = ref('')
const progress = ref(1)
const format = key => stats.value ? Math.round((stats.value[key] ?? 0) * progress.value).toLocaleString('zh-CN') : '—'
let frame
let disposed = false
function animate() {
  const start = performance.now()
  progress.value = 0
  function step(t) {
    progress.value = 1 - Math.max(0, 1 - Math.max(0, t - start) / 660) ** 3
    if (progress.value < 1) frame = requestAnimationFrame(step)
  }
  frame = requestAnimationFrame(step)
}
async function load() {
  loading.value = true
  failed.value = []
  const [summary, posts, media] = await Promise.allSettled([
    adminGetDashboardApi(), adminGetArticlesApi({ page: 1, size: 5 }), adminGetFilesApi({ page: 1, size: 6 })
  ])
  if (disposed) return
  if (summary.status === 'fulfilled') {
    if (!stats.value && !matchMedia('(prefers-reduced-motion: reduce)').matches) animate()
    stats.value = summary.value
    updated.value = new Date().toLocaleTimeString('zh-CN', { hour12: false })
  } else failed.value.push('统计')
  if (posts.status === 'fulfilled') articles.value = posts.value.records
  else failed.value.push('文章')
  if (media.status === 'fulfilled') files.value = media.value.records
  else failed.value.push('文件')
  loading.value = false
}
onMounted(load)
onBeforeUnmount(() => {
  disposed = true
  cancelAnimationFrame(frame)
})
</script>

<style scoped>
.overview { --gap: clamp(12px, 1.2vw, 22px); display: grid; gap: var(--gap); }
.overview :deep(header) { display: flex; align-items: center; gap: 10px; font-size: 12px; color: var(--muted); margin-bottom: 12px; }
.overview .overview-head { margin-bottom: 0; }
.overview :deep(h2) { font-size: 16px; margin: 0 auto 0 0; color: var(--ink); }
.overview :deep(header a) { color: var(--muted); }
.overview :deep(header a):hover, .recent a:hover { color: var(--accent); }
.metrics, .overview-grid { display: grid; gap: var(--gap); grid-template-columns: repeat(5, minmax(0, 1fr)); }
.overview-grid { grid-template-columns: minmax(0, 1.45fr) minmax(0, 1fr); }
.metrics .metric {
  color: var(--ink);
  padding: clamp(12px, 1.25vw, 24px);
  transition: transform .25s, box-shadow .25s;
  background: linear-gradient(120deg, white 40%, color-mix(in srgb, var(--tone) 6%, white));
}
.metrics .metric:first-child {
  background: linear-gradient(115deg, #164fdeeb, #3c54d96e), url(/ridge.webp) center 65% / cover;
  color: white;
  border-color: transparent;
  box-shadow: 0 6px 20px #3453d329;
}
.metric:hover { transform: translateY(-3px); box-shadow: 0 10px 20px #2a428017; }
.metric div { display: flex; align-items: center; gap: 8px; font-size: 13px; font-weight: 500; }
.metric .el-icon:first-child {
  background: color-mix(in srgb, var(--tone) 12%, transparent);
  color: var(--tone);
  width: 32px;
  height: 32px;
  font-size: 18px;
  border-radius: 10px;
}
.metric .el-icon:last-child { margin-left: auto; opacity: .38; transition: transform .2s; }
.metric:hover .el-icon:last-child { opacity: 1; transform: translate(2px,-2px); }
.metric strong { display: block; margin-top: 10px; font-size: clamp(24px, 2.3vw, 42px); letter-spacing: -.035em; overflow: hidden; text-overflow: ellipsis; }
.recent { display: flex; gap: 12px; align-items: center; height: 48px; }
.recent + .recent { border-top: 1px solid var(--line); }
.recent .cover { width: 55px; height: 35px; border-radius: 7px; }
.recent a { flex: 1; font-size: 14px; font-weight: 500; color: var(--ink); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.recent > span:not(.el-tag), .recent time { display: flex; align-items: center; gap: 4px; font-size: 12px; color: var(--muted); }
.recent > span:not(.el-tag) { width: 65px; }
.uploads { display: grid; grid-template-columns: repeat(3,1fr); grid-auto-rows: 115px; gap: 10px; }
@media (max-width: 1100px) {
  .overview-grid { grid-template-columns: minmax(0,1.15fr) minmax(0,1fr); }
  .metric .el-icon:last-child, .recent time { display: none; }
}
@media (max-width: 960px) {
  .overview-grid { grid-template-columns: minmax(0,1fr); }
  .metrics { grid-template-columns: repeat(6, minmax(0,1fr)); }
  .metrics .metric { grid-column: span 2; }
  .metrics .metric:nth-child(-n+2) { grid-column: span 3; }
}
@media (max-width: 580px) {
  .metric div { font-size: 12px; gap: 4px; }
  .metric .el-icon:first-child { width: 22px; height: 22px; border-radius: 6px; font-size: 14px; }
  .metrics { gap: 7px; }
  .metrics .metric { padding: 10px 7px; border-radius: 13px; }
  .metric strong { margin: 5px 0 0 4px; font-size: 22px; }
  .recent { gap: 8px; }
  .recent > span:not(.el-tag) { display: none; }
  .uploads { grid-auto-rows: 88px; gap: 6px; }
}
</style>
