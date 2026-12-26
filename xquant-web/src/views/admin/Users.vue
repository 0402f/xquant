<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-input v-model="query.keyword" placeholder="搜索用户名或昵称" clearable style="width: 220px"
          @keyup.enter="reload" @clear="reload" />
        <el-button @click="reload">查询</el-button>
      </div>
      <span class="tally">共 <b>{{ total.toLocaleString() }}</b> 位用户</span>
    </div>

    <el-table class="stack" :data="list" v-loading="loading" stripe>
      <el-table-column class-name="id-cell" prop="id" label="ID" width="70" />
      <el-table-column class-name="main-cell" label="用户 / 昵称" min-width="188">
        <template #default="{ row }">
          <div class="identity">
            <el-avatar :size="38" :src="row.avatar">{{ (row.nickname || row.username)?.[0] }}</el-avatar>
            <div><strong>{{ row.username }}</strong><small>{{ row.nickname }}</small></div>
          </div>
        </template>
      </el-table-column>
      <el-table-column class-name="wide" prop="email" label="邮箱" min-width="170" />
      <el-table-column class-name="state" label="角色" width="100">
        <template #default="{ row }">
          <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'" size="small">{{ row.role }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
            {{ row.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="注册时间" width="160">
        <template #default="{ row }">{{ format(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column class-name="actions" label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 1" link type="danger" size="small" @click="toggle(row, 0)">
            禁用
          </el-button>
          <el-button v-else link type="success" size="small" @click="toggle(row, 1)">
            启用
          </el-button>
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
import { adminGetUsersApi, adminUpdateUserStatusApi } from '../../api'
import { useUserStore } from '../../stores/user'

const store = useUserStore()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, keyword: '' })

const format = (date) => (date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '')

const load = async () => {
  loading.value = true
  try {
    const data = await adminGetUsersApi({
      page: query.page,
      size: query.size,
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

const toggle = async (row, status) => {
  if (row.id === store.user?.id) {
    ElMessage.warning('不能操作自己的账号')
    return
  }
  await adminUpdateUserStatusApi(row.id, status)
  ElMessage.success(status === 1 ? '已启用' : '已禁用')
  load()
}

onMounted(load)
</script>

<style scoped>
.identity { display: flex; align-items: center; gap: 12px; overflow-wrap: anywhere; }
.identity small { display: block; color: var(--muted); }
.identity .el-avatar { background: #e7eeff; color: var(--accent); }
.toolbar-left .el-input { max-width: 60vw; }
</style>
