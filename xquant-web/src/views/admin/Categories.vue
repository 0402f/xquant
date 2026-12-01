<template>
  <div class="page-card">
    <div class="toolbar">
      <span class="page-hint">分类用于文章归类，删除前需先清空该分类下的文章</span>
      <el-button type="primary" @click="openDialog()">新增分类</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="分类名称" min-width="160" />
      <el-table-column prop="sort" label="排序值" width="100" />
      <el-table-column label="创建时间" width="180">
        <template #default="{ row }">{{ format(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" size="small" @click="openDialog(row)">编辑</el-button>
          <el-popconfirm title="确认删除该分类？" @confirm="remove(row)">
            <template #reference>
              <el-button link type="danger" size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑分类' : '新增分类'" width="420px">
      <el-form label-position="top">
        <el-form-item label="分类名称" required>
          <el-input v-model="dialogForm.name" maxlength="50" placeholder="如：技术笔记" />
        </el-form-item>
        <el-form-item label="排序值（升序）">
          <el-input-number v-model="dialogForm.sort" :min="0" :max="9999" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import {
  adminCreateCategoryApi,
  adminDeleteCategoryApi,
  adminGetCategoriesApi,
  adminUpdateCategoryApi
} from '../../api'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const dialogVisible = ref(false)
const editing = ref(null)
const dialogForm = reactive({ name: '', sort: 0 })

const format = (date) => (date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '')

const load = async () => {
  loading.value = true
  try {
    list.value = await adminGetCategoriesApi()
  } finally {
    loading.value = false
  }
}

const openDialog = (row = null) => {
  editing.value = row
  dialogForm.name = row?.name || ''
  dialogForm.sort = row?.sort ?? 0
  dialogVisible.value = true
}

const save = async () => {
  if (!dialogForm.name.trim()) {
    ElMessage.warning('请填写分类名称')
    return
  }
  saving.value = true
  try {
    if (editing.value) {
      await adminUpdateCategoryApi(editing.value.id, { name: dialogForm.name, sort: dialogForm.sort })
    } else {
      await adminCreateCategoryApi({ name: dialogForm.name, sort: dialogForm.sort })
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

const remove = async (row) => {
  await adminDeleteCategoryApi(row.id)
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
}

.page-hint {
  font-size: 13px;
  color: var(--xq-text-secondary);
}
</style>
