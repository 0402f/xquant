<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-segmented v-model="status" :options="statuses" />
        <el-input v-model="query.keyword" placeholder="搜索标题" clearable style="width: 220px"
          @keyup.enter="reload" @clear="reload" />
        <el-button @click="reload">查询</el-button>
      </div>
      <span class="tally">共 <b>{{ total.toLocaleString() }}</b> 篇</span>
    </div>

    <div v-if="compact" class="article-list" v-loading="loading">
      <el-empty v-if="!loading && !list.length" description="暂无文章" />
      <article v-for="row in list" :key="row.id">
        <div class="status-line">
          <span>#{{ row.id }}</span>
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '已发布' : '草稿' }}
          </el-tag>
          <el-tag v-if="row.isTop === 1" type="warning" size="small">置顶</el-tag>
        </div>
        <div class="post-title">
          <MediaThumb :src="row.coverUrl" :alt="row.title" :width="180" />
          <router-link :to="'/admin/articles/edit/' + row.id">{{ row.title }}</router-link>
        </div>
        <div class="status-line">
          <span>{{ (row.viewCount ?? 0).toLocaleString() }} 次浏览</span>
          <time v-if="row.publishedAt">{{ format(row.publishedAt) }}</time>
        </div>
        <div class="row-actions">
          <ArticleActions :row="row" @status="toggleStatus(row, $event)" @pin="toggleTop(row)" @remove="remove(row)" />
        </div>
      </article>
    </div>
    <el-table v-else :data="list" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="封面与标题" min-width="240">
        <template #default="{ row }">
          <div class="post-title">
            <MediaThumb :src="row.coverUrl" :alt="row.title" :width="180" />
            <router-link :to="'/admin/articles/edit/' + row.id" :title="row.title">{{ row.title }}</router-link>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '已发布' : '草稿' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="置顶" width="80">
        <template #default="{ row }">
          <el-tag v-if="row.isTop === 1" type="warning" size="small">置顶</el-tag>
          <span v-else class="muted">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="viewCount" label="浏览" width="95" :formatter="row => (row.viewCount ?? 0).toLocaleString()" />
      <el-table-column label="发布时间" width="170">
        <template #default="{ row }">{{ row.publishedAt ? format(row.publishedAt) : '-' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="222" fixed="right">
        <template #default="{ row }">
          <ArticleActions :row="row" @status="toggleStatus(row, $event)" @pin="toggleTop(row)" @remove="remove(row)" />
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination background layout="total, prev, pager, next" :total="total" :page-size="query.size"
        :current-page="query.page" @current-change="changePage" />
    </div>
  </div>
</template>

<script setup>
import { useStatusFilter } from './useStatusFilter'
import MediaThumb from './MediaThumb.vue'
import { onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import ArticleActions from './ArticleActions.vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { adminDeleteArticleApi, adminGetArticlesApi, adminUpdateArticleStatusApi } from '../../api'

const screen = window.matchMedia('(max-width: 700px)')
const compact = ref(screen.matches)
const resize = () => { compact.value = screen.matches }
onMounted(() => screen.addEventListener('change', resize))
onBeforeUnmount(() => screen.removeEventListener('change', resize))

const loading = ref(false)
const list = ref([])
const total = ref(0)
const statuses = [{ label: '全部', value: -1 }, { label: '已发布', value: 1 }, { label: '草稿', value: 0 }]
const query = reactive({ page: 1, size: 10, keyword: '' })

const format = (date) => dayjs(date).format('YYYY-MM-DD HH:mm')

let lastRequest = 0
const load = async () => {
  const request = ++lastRequest
  loading.value = true
  try {
    const data = await adminGetArticlesApi({
      page: query.page,
      size: query.size,
      status: status.value === -1 ? undefined : status.value,
      keyword: query.keyword || undefined
    })
    if (request !== lastRequest) return
    list.value = data.records
    total.value = data.total
  } finally {
    if (request === lastRequest) loading.value = false
  }
}

const reload = () => {
  query.page = 1
  load()
}

const status = useStatusFilter(statuses, reload)

const changePage = (page) => {
  query.page = page
  load()
}

const toggleStatus = async (row, status) => {
  await adminUpdateArticleStatusApi(row.id, { status })
  ElMessage.success(status === 1 ? '已发布' : '已下架')
  load()
}

const toggleTop = async (row) => {
  await adminUpdateArticleStatusApi(row.id, { isTop: row.isTop === 1 ? 0 : 1 })
  ElMessage.success('操作成功')
  load()
}

const remove = async (row) => {
  await adminDeleteArticleApi(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.post-title { display: flex; gap: 12px; align-items: center; }
.post-title .media-thumb { width: 68px; height: 45px; }
.post-title a { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; color: var(--ink); font-size: 14px; font-weight: 600; }
.post-title a:hover { color: var(--accent); }
.muted { color: #a6b2c6; }
.article-list { display: grid; gap: 12px; min-height: 90px; }
.article-list article {
  background: var(--xq-glass-bg-strong);
  border: 1px solid var(--xq-glass-border);
  border-radius: 16px;
  padding: 16px 16px 8px;
}
.article-list .post-title { margin: 12px 0; }
.article-list .post-title a { white-space: normal; overflow-wrap: anywhere; }
.status-line { display: flex; flex-wrap: wrap; align-items: center; gap: 10px; color: var(--xq-ink-muted); font-size: 12px; }
.row-actions { display: flex; justify-content: space-between; border-top: 1px solid var(--xq-line); margin-top: 12px; padding-top: 4px; }
.row-actions :deep(.el-button) { min-height: 38px; font-size: 13px; margin: 0; }
@media (max-width: 700px) {
  .page-card .toolbar-left { width: 100%; display: grid; grid-template-columns: 1fr auto; }
  .toolbar-left :deep(.el-segmented) { grid-column: span 2; }
  .toolbar-left :deep(.el-input) { width: 100% !important; }
  .tally { display: none; }
}
</style>
