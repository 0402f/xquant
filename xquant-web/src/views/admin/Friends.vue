<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="view-tabs">
        <button type="button" class="view-tab" :class="{ 'is-active': tab === 'links' }" @click="tab = 'links'">
          友链列表
          <span class="tab-count">{{ list.length }}</span>
        </button>
        <button type="button" class="view-tab" :class="{ 'is-active': tab === 'applies' }" @click="switchToApplies">
          申请审核
          <span v-if="pendingCount" class="tab-badge">{{ pendingCount }}</span>
        </button>
      </div>
      <el-button v-if="tab === 'links'" type="primary" @click="openDialog()">新增友链</el-button>
      <el-button v-else plain :loading="appliesLoading" @click="loadApplies">刷新申请</el-button>
    </div>

    <p class="page-hint">
      <template v-if="tab === 'links'">友链展示在前台「友链」页的明信片墙，按排序值升序排列</template>
      <template v-else>访客在前台「驿路友邻」寄出的明信片，通过后自动加入友链墙末尾</template>
    </p>

    <el-table class="stack" v-if="tab === 'applies'" :data="applies" v-loading="appliesLoading" stripe empty-text="还没有访客寄来明信片">
      <el-table-column class-name="main-cell" label="站点" min-width="170">
        <template #default="{ row }">
          <div class="site-cell">
            <el-image v-if="row.logoUrl" :src="row.logoUrl" class="site-logo" fit="cover" :preview-src-list="[row.logoUrl]" preview-teleported>
              <template #error>
                <span class="site-mono">{{ monoOf(row.name) }}</span>
              </template>
            </el-image>
            <span v-else class="site-mono">{{ monoOf(row.name) }}</span>
            <span class="site-name">{{ row.name }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column class-name="wide" label="地址" min-width="180">
        <template #default="{ row }">
          <a class="site-url" :href="row.url" target="_blank" rel="noopener">{{ row.url }}</a>
        </template>
      </el-table-column>
      <el-table-column prop="description" class-name="wide" label="介绍" min-width="180" show-overflow-tooltip />
      <el-table-column class-name="contact wide" label="联系方式" min-width="130" show-overflow-tooltip>
        <template #default="{ row }">{{ row.contact || '—' }}</template>
      </el-table-column>
      <el-table-column label="申请时间" width="160">
        <template #default="{ row }">{{ format(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column class-name="state" label="状态" width="92">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)" effect="plain" size="small" disable-transitions>
            {{ statusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column class-name="actions" label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <template v-if="row.status === 0">
            <el-popconfirm title="通过后该站点将出现在前台友链墙" width="240" @confirm="approve(row)">
              <template #reference>
                <el-button link type="primary" size="small">通过</el-button>
              </template>
            </el-popconfirm>
            <el-popconfirm title="确认拒绝这条申请？" width="220" @confirm="reject(row)">
              <template #reference>
                <el-button link type="danger" size="small">拒绝</el-button>
              </template>
            </el-popconfirm>
          </template>
          <el-popconfirm v-else title="删除这条申请记录？" width="220" @confirm="removeApply(row)">
            <template #reference>
              <el-button link type="danger" size="small">删除记录</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-table class="stack" v-else :data="list" v-loading="loading" stripe>
      <el-table-column class-name="main-cell" label="站点" min-width="180">
        <template #default="{ row }">
          <div class="site-cell">
            <el-image v-if="row.logoUrl" :src="row.logoUrl" class="site-logo" fit="cover" :preview-src-list="[row.logoUrl]" preview-teleported>
              <template #error>
                <span class="site-mono">{{ monoOf(row.name) }}</span>
              </template>
            </el-image>
            <span v-else class="site-mono">{{ monoOf(row.name) }}</span>
            <span class="site-name">{{ row.name }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column class-name="wide" label="地址" min-width="200">
        <template #default="{ row }">
          <a class="site-url" :href="row.url" target="_blank" rel="noopener">{{ row.url }}</a>
        </template>
      </el-table-column>
      <el-table-column prop="description" class-name="wide" label="介绍" min-width="200" show-overflow-tooltip />
      <el-table-column prop="sort" class-name="order-cell" label="排序值" width="90" />
      <el-table-column class-name="state" label="状态" width="90">
        <template #default="{ row }">
          <el-switch :model-value="row.status === 1" @change="(val) => toggleStatus(row, val)" />
        </template>
      </el-table-column>
      <el-table-column label="创建时间" width="170">
        <template #default="{ row }">{{ format(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column class-name="actions" label="操作" width="130" fixed="right">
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
import { inject, computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import {
  adminApproveFriendApplyApi,
  adminCreateFriendLinkApi,
  adminDeleteFriendApplyApi,
  adminDeleteFriendLinkApi,
  adminGetFriendAppliesApi,
  adminGetFriendLinksApi,
  adminRejectFriendApplyApi,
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

const tab = ref('links')
const applies = ref([])
const appliesLoading = ref(false)
const pendingCount = computed(() => applies.value.filter((item) => item.status === 0).length)

const format = (date) => (date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '')
const monoOf = (name) => (name || '?').trim().charAt(0).toUpperCase() || '?'
const statusText = (status) => (status === 0 ? '待审核' : status === 1 ? '已通过' : '已拒绝')
const statusTagType = (status) => (status === 0 ? 'warning' : status === 1 ? 'success' : 'info')

const load = async () => {
  loading.value = true
  try {
    list.value = await adminGetFriendLinksApi()
  } finally {
    loading.value = false
  }
}

const loadApplies = async () => {
  appliesLoading.value = true
  try {
    applies.value = await adminGetFriendAppliesApi()
  } finally {
    appliesLoading.value = false
  }
}

const switchToApplies = () => {
  tab.value = 'applies'
  loadApplies()
}

const refreshBadges = inject('refreshAdminBadges')
const approve = async (row) => {
  await adminApproveFriendApplyApi(row.id)
  refreshBadges()
  ElMessage.success('已通过，明信片已上墙')
  await Promise.all([load(), loadApplies()])
}

const reject = async (row) => {
  await adminRejectFriendApplyApi(row.id)
  refreshBadges()
  ElMessage.success('已拒绝这条申请')
  loadApplies()
}

const removeApply = async (row) => {
  await adminDeleteFriendApplyApi(row.id)
  refreshBadges()
  ElMessage.success('已删除记录')
  loadApplies()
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

onMounted(() => {
  load()
  loadApplies()
})
</script>

<style scoped>
.page-hint {
  margin: 0 0 14px;
  font-size: 13px;
  color: var(--xq-text-secondary);
}

.view-tabs {
  display: flex;
  gap: 6px;
}

.view-tab {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  border: 1px solid var(--xq-line);
  border-radius: 8px;
  background: var(--xq-paper);
  color: var(--xq-ink-muted);
  font: inherit;
  font-size: 13px;
  letter-spacing: 0.04em;
  cursor: pointer;
  transition: background 0.18s, border-color 0.18s, color 0.18s;
}

.view-tab:hover {
  border-color: var(--xq-line-strong);
  color: var(--xq-ink);
}

.view-tab.is-active {
  background: var(--xq-primary);
  border-color: var(--xq-primary);
  color: #fffdf7;
}

.tab-count {
  font-family: var(--xq-mono);
  font-size: 11.5px;
  opacity: 0.7;
}

.tab-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  border-radius: 999px;
  background: var(--xq-amber);
  color: #fffdf7;
  font-family: var(--xq-mono);
  font-size: 11px;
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
@media (max-width: 700px) {
  .form-row { grid-template-columns: minmax(0,1fr); }
  .logo-row { flex-wrap: wrap; }
  .site-name, .site-url { white-space: normal; overflow-wrap: anywhere; }
  .view-tab { padding-inline: 9px; }
}
</style>
