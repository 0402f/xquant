<template>
  <div class="page-card">
    <div class="toolbar">
      <el-segmented v-model="status" :options="statuses" />
      <span class="tally">共 <b>{{ total.toLocaleString() }}</b> 条</span>
    </div>

    <div v-loading="loading" class="reviews">
      <el-empty v-if="!list.length && !loading" description="没有符合条件的评论" />
      <article v-for="row in list" :key="row.id">
        <el-avatar :size="36" :src="row.avatar">{{ row.nickname?.[0] || '访' }}</el-avatar>
        <div class="review-text">
          <header>
            <strong>{{ row.nickname || '访客' }}</strong>
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
            <time>{{ format(row.createdAt) }}</time>
          </header>
          <p>{{ row.content }}</p>
          <small>#{{ row.id }} · {{ row.articleTitle || '未关联文章' }}</small>
        </div>
        <div class="review-actions">
          <el-button v-if="row.status !== 1" link type="success" size="small" @click="updateStatus(row, 1)">
            通过
          </el-button>
          <el-button v-if="row.status !== 2" link type="warning" size="small" @click="updateStatus(row, 2)">
            拒绝
          </el-button>
          <el-popconfirm title="确认删除这条评论？" @confirm="remove(row)">
            <template #reference>
              <el-button link type="danger" size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </div>
      </article>
    </div>

    <div class="pager">
      <el-pagination background layout="total, prev, pager, next" :total="total" :page-size="query.size"
        :current-page="query.page" @current-change="changePage" />
    </div>
  </div>
</template>

<script setup>
import { useStatusFilter } from './useStatusFilter'
import { inject, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { adminDeleteCommentApi, adminGetCommentsApi, adminUpdateCommentStatusApi } from '../../api'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const refreshBadges = inject('refreshAdminBadges')
const statuses = ['全部', '待审核', '已通过', '已拒绝'].map((label, i) => ({ label, value: i - 1 }))
const query = reactive({ page: 1, size: 10 })

const format = (date) => (date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '')
const statusText = (status) => ({ 0: '待审核', 1: '已通过', 2: '已拒绝' })[status] || '未知'
const statusType = (status) => ({ 0: 'info', 1: 'success', 2: 'danger' })[status] || 'info'

let lastRequest = 0
const load = async () => {
  const request = ++lastRequest
  loading.value = true
  try {
    const data = await adminGetCommentsApi({
      page: query.page,
      size: query.size,
      status: status.value === -1 ? undefined : status.value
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

const updateStatus = async (row, status) => {
  await adminUpdateCommentStatusApi(row.id, status)
  refreshBadges()
  ElMessage.success('操作成功')
  load()
}

const remove = async (row) => {
  await adminDeleteCommentApi(row.id)
  refreshBadges()
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.reviews { min-height: 100px; }
.reviews article { display: flex; align-items: flex-start; gap: 12px; padding: 15px 10px; border-top: 1px solid var(--line); }
.reviews article:hover { background: #f6f9ff; }
.reviews .el-avatar { background: #e2ebff; color: var(--accent); }
.review-text { flex: 1; overflow-wrap: anywhere; }
.review-text header { display: flex; align-items: center; gap: 9px; flex-wrap: wrap; }
.review-text time, small { color: var(--muted); font-size: 12px; }
.review-text p { margin: 6px 0; white-space: pre-wrap; line-height: 1.6; }
.review-actions { align-self: center; }
@media (max-width: 650px) {
  .reviews article { flex-wrap: wrap; padding: 13px 0; }
  .review-actions { width: 100%; text-align: right; }
}
</style>
