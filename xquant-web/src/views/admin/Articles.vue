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

    <el-table :data="list" v-loading="loading" stripe>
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
          <el-button link type="primary" size="small" @click="$router.push(`/admin/articles/edit/${row.id}`)">
            编辑
          </el-button>
          <el-button v-if="row.status === 0" link type="success" size="small" @click="toggleStatus(row, 1)">
            发布
          </el-button>
          <el-button v-else link type="warning" size="small" @click="toggleStatus(row, 0)">
            下架
          </el-button>
          <el-button link size="small" @click="toggleTop(row)">
            {{ row.isTop === 1 ? '取消置顶' : '置顶' }}
          </el-button>
          <el-popconfirm title="确认删除这篇文章？" @confirm="remove(row)">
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
import { adminDeleteArticleApi, adminGetArticlesApi, adminUpdateArticleStatusApi } from '../../api'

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
</style>
