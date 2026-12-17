<template>
  <div class="cat-page">
    <div class="cat-head">
      <div class="head-main">
        <span class="head-kicker">CATEGORIES · 分类管理</span>
        <h2 class="head-title">分类档案</h2>
        <p class="head-desc">为每个分类配一枚图标，它会展现在文章筛选、卡片与归档中。排序值越小越靠前。</p>
      </div>
      <el-button type="primary" @click="openDialog()">新增分类</el-button>
    </div>

    <div v-loading="loading" class="cat-grid">
      <article v-for="cat in list" :key="cat.id" class="cat-card" :style="{ '--i': cat.sort ?? 0 }">
        <div class="card-top">
          <span class="card-icon" :class="{ 'has-img': !!cat.iconUrl }">
            <img v-if="cat.iconUrl" :src="cat.iconUrl" :alt="cat.name" loading="lazy"
              @error="onIconError(cat)" />
            <span v-else class="icon-mono">{{ monoOf(cat.name) }}</span>
          </span>
          <div class="card-title-wrap">
            <h3 class="card-name">{{ cat.name }}</h3>
            <span class="card-order">No. {{ String(cat.sort ?? 0).padStart(2, '0') }} · 排序 {{ cat.sort ?? 0 }}</span>
          </div>
          <span class="card-actions">
            <button type="button" class="act-btn" aria-label="编辑" @click="openDialog(cat)">
              <el-icon><EditPen /></el-icon>
            </button>
            <el-popconfirm title="确认删除该分类？" width="200" @confirm="remove(cat)">
              <template #reference>
                <button type="button" class="act-btn is-danger" aria-label="删除">
                  <el-icon><Delete /></el-icon>
                </button>
              </template>
            </el-popconfirm>
          </span>
        </div>
        <div class="card-meta">
          <span class="meta-time">{{ format(cat.createdAt) }}</span>
          <span v-if="cat.iconUrl" class="meta-flag">已配置图标</span>
          <span v-else class="meta-flag is-off">默认字母</span>
        </div>
      </article>

      <button type="button" class="cat-card is-add" @click="openDialog()">
        <span class="add-plus">＋</span>
        <span class="add-text">新增分类</span>
      </button>

      <div v-if="!loading && list.length === 0" class="cat-empty">
        <p>还没有分类，点击「新增分类」或上方卡片添上第一枚。</p>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑分类' : '新增分类'" width="480px"
      destroy-on-close class="cat-dialog">
      <div class="icon-editor">
        <div class="icon-preview">
          <span class="preview-ring">
            <img v-if="dialogForm.iconUrl" :src="dialogForm.iconUrl" alt="" @error="previewError = true" />
            <span v-else class="icon-mono">{{ monoOf(dialogForm.name) }}</span>
          </span>
          <span class="preview-hint">图标预览</span>
        </div>
        <div class="icon-fields">
          <div class="icon-field-label">分类图标 <span class="label-sub">支持 JPG / PNG / WebP / GIF / SVG</span></div>
          <div class="icon-upload-row">
            <el-upload :show-file-list="false" accept="image/*" :http-request="onUploadIcon" :disabled="uploadingIcon">
              <el-button plain :loading="uploadingIcon">
                <el-icon class="btn-ico"><Upload /></el-icon>{{ dialogForm.iconUrl ? '更换图标' : '上传图标' }}
              </el-button>
            </el-upload>
            <el-button v-if="dialogForm.iconUrl" link type="danger" @click="clearIcon">移除</el-button>
          </div>
          <el-input v-model="dialogForm.iconUrl" maxlength="500" placeholder="或粘贴图片 URL（http(s)://）" clearable
            @input="previewError = false" />
          <p v-if="previewError" class="icon-error">图标地址无法加载，请检查链接</p>
        </div>
      </div>

      <el-form label-position="top" class="cat-form">
        <el-form-item label="分类名称" required>
          <el-input v-model="dialogForm.name" maxlength="50" show-word-limit placeholder="如：技术笔记" />
        </el-form-item>
        <el-form-item label="排序值（升序，越小越靠前）">
          <el-input-number v-model="dialogForm.sort" :min="0" :max="9999" controls-position="right" />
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
import { Delete, EditPen, Upload } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import {
  adminCreateCategoryApi,
  adminDeleteCategoryApi,
  adminGetCategoriesApi,
  adminUpdateCategoryApi,
  uploadFileApi
} from '../../api'

const loading = ref(false)
const saving = ref(false)
const uploadingIcon = ref(false)
const previewError = ref(false)
const list = ref([])
const dialogVisible = ref(false)
const editing = ref(null)
const dialogForm = reactive({ name: '', iconUrl: '', sort: 0 })

const format = (date) => (date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '')
const monoOf = (name) => (name || '?').trim().charAt(0).toUpperCase() || '?'

const onIconError = (cat) => {
  cat.iconUrl = ''
}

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
  dialogForm.iconUrl = row?.iconUrl || ''
  dialogForm.sort = row?.sort ?? 0
  previewError.value = false
  dialogVisible.value = true
}

const onUploadIcon = async ({ file }) => {
  uploadingIcon.value = true
  previewError.value = false
  try {
    const record = await uploadFileApi(file, 'category')
    dialogForm.iconUrl = record.url
    ElMessage.success('图标已上传')
  } finally {
    uploadingIcon.value = false
  }
}

const clearIcon = () => {
  dialogForm.iconUrl = ''
  previewError.value = false
}

const save = async () => {
  if (!dialogForm.name.trim()) {
    ElMessage.warning('请填写分类名称')
    return
  }
  const iconUrl = (dialogForm.iconUrl || '').trim()
  if (iconUrl && !/^https?:\/\//.test(iconUrl)) {
    ElMessage.warning('图标地址需以 http(s):// 开头')
    return
  }
  saving.value = true
  try {
    const data = { name: dialogForm.name.trim(), iconUrl, sort: dialogForm.sort ?? 0 }
    if (editing.value) {
      await adminUpdateCategoryApi(editing.value.id, data)
    } else {
      await adminCreateCategoryApi(data)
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
.cat-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.cat-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  padding: 18px 22px;
  background: var(--xq-sheet);
  border: 1px solid var(--xq-border);
  border-radius: 12px;
}

.head-kicker {
  display: block;
  font-size: 11px;
  letter-spacing: 0.22em;
  color: var(--xq-primary);
  opacity: 0.75;
  margin-bottom: 6px;
}

.head-title {
  margin: 0 0 6px;
  font-family: var(--xq-serif);
  font-size: 22px;
  font-weight: 600;
  color: var(--xq-ink);
}

.head-desc {
  margin: 0;
  font-size: 13px;
  line-height: 1.7;
  color: var(--xq-text-secondary);
  max-width: 560px;
}

.cat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 14px;
  min-height: 120px;
}

.cat-card {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 16px 18px 14px;
  background: var(--xq-sheet);
  border: 1px solid var(--xq-border);
  border-radius: 12px;
  transition: border-color 0.18s, box-shadow 0.18s, transform 0.18s;
}

.cat-card:hover {
  border-color: var(--xq-primary);
  box-shadow: 0 6px 20px rgba(20, 83, 45, 0.08);
  transform: translateY(-1px);
}

.card-top {
  display: flex;
  align-items: center;
  gap: 12px;
}

.card-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 48px;
  height: 48px;
  border-radius: 12px;
  border: 1px solid var(--xq-line);
  background: var(--xq-paper);
  overflow: hidden;
  flex-shrink: 0;
}

.card-icon.has-img {
  border-radius: 50%;
  border-color: var(--xq-line-strong);
  padding: 0;
}

.card-icon img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.icon-mono {
  font-family: var(--xq-serif);
  font-size: 20px;
  font-weight: 600;
  color: var(--xq-primary);
}

.card-title-wrap {
  min-width: 0;
  flex: 1;
}

.card-name {
  margin: 0 0 2px;
  font-size: 15px;
  font-weight: 600;
  color: var(--xq-ink);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-order {
  font-size: 11.5px;
  letter-spacing: 0.04em;
  color: var(--xq-text-secondary);
}

.card-actions {
  display: flex;
  gap: 4px;
  flex-shrink: 0;
}

.act-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border: none;
  border-radius: 7px;
  background: transparent;
  color: var(--xq-text-secondary);
  cursor: pointer;
  transition: background 0.15s, color 0.15s;
}

.act-btn:hover {
  background: var(--xq-paper-deep);
  color: var(--xq-primary);
}

.act-btn.is-danger:hover {
  color: #c0392b;
}

.card-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-top: 10px;
  border-top: 1px dashed var(--xq-line);
  font-size: 11.5px;
  color: var(--xq-text-secondary);
}

.meta-flag {
  margin-left: auto;
  padding: 2px 8px;
  border-radius: 999px;
  background: rgba(20, 83, 45, 0.08);
  color: var(--xq-primary);
  font-size: 11px;
}

.meta-flag.is-off {
  background: transparent;
  color: var(--xq-text-secondary);
  opacity: 0.7;
}

.cat-card.is-add {
  align-items: center;
  justify-content: center;
  gap: 8px;
  min-height: 128px;
  border-style: dashed;
  color: var(--xq-text-secondary);
  background: transparent;
  cursor: pointer;
  font-family: inherit;
}

.cat-card.is-add:hover {
  color: var(--xq-primary);
  background: var(--xq-sheet);
}

.add-plus {
  font-size: 26px;
  line-height: 1;
}

.add-text {
  font-size: 13px;
}

.cat-empty {
  grid-column: 1 / -1;
  text-align: center;
  padding: 20px 0;
  color: var(--xq-text-secondary);
  font-size: 13px;
}

/* ---------- 弹窗 ---------- */
.icon-editor {
  display: flex;
  gap: 18px;
  padding: 14px 16px;
  background: var(--xq-paper);
  border: 1px solid var(--xq-line);
  border-radius: 10px;
  margin-bottom: 16px;
}

.icon-preview {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.preview-ring {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 72px;
  height: 72px;
  border-radius: 50%;
  border: 1px solid var(--xq-line-strong);
  background: var(--xq-sheet);
  overflow: hidden;
}

.preview-ring img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.preview-hint {
  font-size: 11px;
  color: var(--xq-text-secondary);
}

.icon-fields {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.icon-field-label {
  font-size: 13px;
  font-weight: 600;
  color: var(--xq-ink);
}

.label-sub {
  margin-left: 6px;
  font-weight: 400;
  font-size: 11.5px;
  color: var(--xq-text-secondary);
}

.icon-upload-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.btn-ico {
  margin-right: 4px;
}

.icon-error {
  margin: 0;
  font-size: 12px;
  color: #c0392b;
}

.cat-form :deep(.el-form-item) {
  margin-bottom: 14px;
}
</style>
