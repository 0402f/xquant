<template>
  <div class="page-card">
    <div class="toolbar">
      <span class="page-hint">友链展示在前台「友链」页的明信片墙，按排序值升序排列</span>
      <el-button type="primary" @click="openDialog()">新增友链</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe>
      <el-table-column label="站点" min-width="180">
        <template #default="{ row }">
          <div class="site-cell">
            <el-image v-if="row.logoUrl" :src="row.logoUrl" class="site-logo" fit="cover">
              <template #error>
                <span class="site-mono">{{ monoOf(row.name) }}</span>
              </template>
            </el-image>
            <span v-else class="site-mono">{{ monoOf(row.name) }}</span>
            <span class="site-name">{{ row.name }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="地址" min-width="200">
        <template #default="{ row }">
          <a class="site-url" :href="row.url" target="_blank" rel="noopener">{{ row.url }}</a>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="介绍" min-width="200" show-overflow-tooltip />
      <el-table-column prop="sort" label="排序值" width="90" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-switch :model-value="row.status === 1" @change="(val) => toggleStatus(row, val)" />
        </template>
      </el-table-column>
      <el-table-column label="创建时间" width="170">
        <template #default="{ row }">{{ format(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="130" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" size="small" @click="openDialog(row)">编辑</el-button>
          <el-popconfirm title="确认删除该友链？" @confirm="remove(row)">
            <template #reference>
              <el-button link type="danger" size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑友链' : '新增友链'" width="480px">
      <el-form label-position="top">
        <el-form-item label="站点名称" required>
          <el-input v-model="dialogForm.name" maxlength="50" placeholder="如：山脊手记" />
        </el-form-item>
        <el-form-item label="站点地址" required>
          <el-input v-model="dialogForm.url" maxlength="500" placeholder="https://example.com" />
        </el-form-item>
        <el-form-item label="站点图标">
          <div class="logo-row">
            <span class="logo-preview">
              <img v-if="dialogForm.logoUrl" :src="dialogForm.logoUrl" alt="" />
              <span v-else>{{ monoOf(dialogForm.name) }}</span>
            </span>
            <el-input v-model="dialogForm.logoUrl" maxlength="500" placeholder="粘贴图片 URL，或直接上传" clearable />
            <el-upload :show-file-list="false" accept="image/*" :http-request="onUploadLogo">
              <el-button plain :loading="uploadingLogo">上传</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="一句话介绍">
          <el-input v-model="dialogForm.description" type="textarea" :rows="3" maxlength="200" show-word-limit
            placeholder="一句话描述这个站点，会印在明信片上" />
        </el-form-item>
        <div class="form-row">
          <el-form-item label="排序值（越小越靠前）">
            <el-input-number v-model="dialogForm.sort" :min="0" :max="9999" />
          </el-form-item>
          <el-form-item label="前台展示">
            <el-switch v-model="dialogForm.status" :active-value="1" :inactive-value="0" />
          </el-form-item>
        </div>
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
  adminCreateFriendLinkApi,
  adminDeleteFriendLinkApi,
  adminGetFriendLinksApi,
  adminUpdateFriendLinkApi,
  uploadFileApi
} from '../../api'

const loading = ref(false)
const saving = ref(false)
const uploadingLogo = ref(false)
const list = ref([])
const dialogVisible = ref(false)
const editing = ref(null)
const dialogForm = reactive({ name: '', url: '', logoUrl: '', description: '', sort: 0, status: 1 })

const format = (date) => (date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '')
const monoOf = (name) => (name || '?').trim().charAt(0).toUpperCase() || '?'

const load = async () => {
  loading.value = true
  try {
    list.value = await adminGetFriendLinksApi()
  } finally {
    loading.value = false
  }
}

const payloadOf = (row) => ({
  name: row.name,
  url: row.url,
  logoUrl: row.logoUrl || '',
  description: row.description || '',
  sort: row.sort ?? 0,
  status: row.status
})

const openDialog = (row = null) => {
  editing.value = row
  dialogForm.name = row?.name || ''
  dialogForm.url = row?.url || ''
  dialogForm.logoUrl = row?.logoUrl || ''
  dialogForm.description = row?.description || ''
  dialogForm.sort = row?.sort ?? 0
  dialogForm.status = row?.status ?? 1
  dialogVisible.value = true
}

const onUploadLogo = async ({ file }) => {
  uploadingLogo.value = true
  try {
    const record = await uploadFileApi(file, 'friend')
    dialogForm.logoUrl = record.url
    ElMessage.success('上传成功')
  } finally {
    uploadingLogo.value = false
  }
}

const save = async () => {
  if (!dialogForm.name.trim()) {
    ElMessage.warning('请填写站点名称')
    return
  }
  if (!/^https?:\/\//.test(dialogForm.url.trim())) {
    ElMessage.warning('站点地址需以 http(s):// 开头')
    return
  }
  saving.value = true
  try {
    const data = {
      name: dialogForm.name.trim(),
      url: dialogForm.url.trim(),
      logoUrl: dialogForm.logoUrl.trim(),
      description: dialogForm.description.trim(),
      sort: dialogForm.sort ?? 0,
      status: dialogForm.status
    }
    if (editing.value) {
      await adminUpdateFriendLinkApi(editing.value.id, data)
    } else {
      await adminCreateFriendLinkApi(data)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

const toggleStatus = async (row, val) => {
  const status = val ? 1 : 0
  try {
    await adminUpdateFriendLinkApi(row.id, { ...payloadOf(row), status })
    row.status = status
    ElMessage.success(status === 1 ? '已在前台展示' : '已从前台隐藏')
  } catch {
    load()
  }
}

const remove = async (row) => {
  await adminDeleteFriendLinkApi(row.id)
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

.site-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.site-logo {
  width: 32px;
  height: 32px;
  border-radius: 6px;
  border: 1px solid var(--xq-line);
  flex-shrink: 0;
}

.site-mono {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 6px;
  border: 1px dashed var(--xq-line-strong);
  background: var(--xq-paper);
  font-family: var(--xq-serif);
  font-size: 15px;
  color: var(--xq-primary);
  flex-shrink: 0;
}

.site-name {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.site-url {
  display: inline-block;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  vertical-align: middle;
  font-family: var(--xq-mono);
  font-size: 12px;
  color: var(--xq-primary);
}

.site-url:hover {
  text-decoration: underline;
}

.logo-row {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
}

.logo-preview {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 6px;
  border: 1px dashed var(--xq-line-strong);
  background: var(--xq-paper);
  font-family: var(--xq-serif);
  font-size: 17px;
  color: var(--xq-primary);
  flex-shrink: 0;
  overflow: hidden;
}

.logo-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 18px;
}
</style>
