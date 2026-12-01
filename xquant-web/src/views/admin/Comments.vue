<template>
  <div class="page-card">
    <div class="toolbar">
      <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 140px" @change="reload">
        <el-option label="待审核" :value="0" />
        <el-option label="已通过" :value="1" />
        <el-option label="已拒绝" :value="2" />
      </el-select>
    </div>

    <el-table :data="list" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="content" label="评论内容" min-width="240" show-overflow-tooltip />
      <el-table-column prop="articleTitle" label="所属文章" min-width="180" show-overflow-tooltip />
      <el-table-column prop="nickname" label="评论人" width="120" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="时间" width="160">
        <template #default="{ row }">{{ format(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="190" fixed="right">
        <template #default="{ row }">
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
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { adminDeleteCommentApi, adminGetCommentsApi, adminUpdateCommentStatusApi } from '../../api'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, status: null })

const format = (date) => (date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '')
const statusText = (status) => ({ 0: '待审核', 1: '已通过', 2: '已拒绝' })[status] || '未知'
const statusType = (status) => ({ 0: 'info', 1: 'success', 2: 'danger' })[status] || 'info'

const load = async () => {
  loading.value = true
  try {
    const data = await adminGetCommentsApi({
      page: query.page,
      size: query.size,
      status: query.status ?? undefined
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

const updateStatus = async (row, status) => {
  await adminUpdateCommentStatusApi(row.id, status)
  ElMessage.success('操作成功')
  load()
}

const remove = async (row) => {
  await adminDeleteCommentApi(row.id)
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
  margin-bottom: 16px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
