<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 130px" @change="reload">
          <el-option label="已发布" :value="1" />
          <el-option label="草稿" :value="0" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="搜索标题" clearable style="width: 220px"
          @keyup.enter="reload" @clear="reload" />
        <el-button @click="reload">查询</el-button>
      </div>
      <el-button type="primary" @click="$router.push('/admin/articles/edit')">写文章</el-button>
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
        <h2>{{ row.title }}</h2>
        <div class="status-line">
          <span>{{ row.viewCount ?? 0 }} 次浏览</span>
          <time v-if="row.publishedAt">{{ format(row.publishedAt) }}</time>
        </div>
        <div class="row-actions">
          <ArticleActions :row="row" @status="toggleStatus(row, $event)" @pin="toggleTop(row)" @remove="remove(row)" />
        </div>
      </article>
    </div>
    <el-table v-else :data="list" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="title" label="标题" min-width="220" show-overflow-tooltip />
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
      <el-table-column prop="viewCount" label="浏览" width="80" />
      <el-table-column label="发布时间" width="170">
        <template #default="{ row }">{{ row.publishedAt ? format(row.publishedAt) : '-' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="260" fixed="right">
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
const query = reactive({ page: 1, size: 10, status: null, keyword: '' })

const format = (date) => dayjs(date).format('YYYY-MM-DD HH:mm')

const load = async () => {
  loading.value = true
  try {
    const data = await adminGetArticlesApi({
      page: query.page,
      size: query.size,
      status: query.status ?? undefined,
      keyword: query.keyword || undefined
    })
    list.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const reload = () => {
  query.page = 1
  load()
}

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
.page-card {
  background: var(--xq-sheet);
  border: 1px solid var(--xq-border);
  border-radius: 10px;
  padding: 18px 20px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  gap: 12px;
  flex-wrap: wrap;
}

.toolbar-left {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.muted {
  color: #c0c4cf;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.article-list { display: grid; gap: 12px; min-height: 90px; }
.article-list article {
  background: var(--xq-glass-bg-strong);
  border: 1px solid var(--xq-glass-border);
  border-radius: 16px;
  padding: 16px 16px 8px;
}
.article-list h2 { font-size: 16px; line-height: 1.45; margin: 10px 0; overflow-wrap: anywhere; }
.status-line { display: flex; flex-wrap: wrap; align-items: center; gap: 10px; color: var(--xq-ink-muted); font-size: 12px; }
.row-actions { display: flex; justify-content: space-between; border-top: 1px solid var(--xq-line); margin-top: 12px; padding-top: 4px; }
.row-actions :deep(.el-button) { min-height: 38px; font-size: 13px; margin: 0; }
@media (max-width: 700px) {
  .toolbar, .toolbar-left { display: grid; gap: 10px; grid-template-columns: minmax(0,1fr) auto; }
  .toolbar-left { display: contents; }
  .toolbar-left :deep(.el-input), .toolbar-left :deep(.el-select) { width: 100% !important; }
  .toolbar-left :deep(.el-input) { grid-row: 2; grid-column: 1; }
  .toolbar-left .el-button { grid-row: 2; grid-column: 2; }
}
</style>
