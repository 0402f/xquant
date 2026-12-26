<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left">
        <span class="tally">作品 <b>{{ results.length }}</b></span>
        <el-input v-model="search" clearable placeholder="搜索名称、分类或技术栈" style="width:208px" />
        <el-segmented v-model="mode" :options="['网格', '列表']" />
      </div>
      <el-button type="primary" @click="openDialog()">新增作品</el-button>
    </div>

    <div v-if="mode === '网格'" v-loading="loading" class="project-grid">
      <article v-for="row in results" :key="row.id">
        <MediaThumb :src="row.coverUrl" :alt="row.title" :width="640" />
        <h3>{{ row.title }}</h3>
        <p>{{ [row.category, row.year, row.techStack].filter(Boolean).join(' · ') || row.summary || '未分类' }}</p>
        <footer>
          <el-switch size="small" active-text="主推" :model-value="row.featured === 1" :disabled="row._busy"
            @change="toggleFeatured(row, $event)" />
          <el-switch size="small" active-text="展示" :model-value="row.status === 1" :disabled="row._busy"
            @change="toggleStatus(row, $event)" />
          <el-button link type="primary" size="small" @click="openDialog(row)">编辑</el-button>
          <el-popconfirm title="确认删除该作品？" width="200" @confirm="remove(row)">
            <template #reference><el-button link type="danger" size="small">删除</el-button></template>
          </el-popconfirm>
        </footer>
      </article>
      <el-empty v-if="!loading && !results.length" description="暂无匹配的作品" />
    </div>
    <el-table class="stack" v-else :data="results" v-loading="loading" stripe empty-text="还没有作品，先添上第一件造物">
      <el-table-column class-name="wide" label="作品" min-width="240">
        <template #default="{ row }">
          <div class="work-cell">
            <MediaThumb class="work-thumb" :src="row.coverUrl" :alt="row.title" :width="160" />
            <div class="work-text">
              <span class="work-title">{{ row.title }}</span>
              <span class="work-summary">{{ row.summary || '—' }}</span>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="分类" width="110">
        <template #default="{ row }">
          <el-tag v-if="row.category" effect="plain" size="small" disable-transitions>{{ row.category }}</el-tag>
          <span v-else class="dim">—</span>
        </template>
      </el-table-column>
      <el-table-column prop="year" label="年份" width="80">
        <template #default="{ row }">{{ row.year || '—' }}</template>
      </el-table-column>
      <el-table-column class-name="featured" label="主推" width="80">
        <template #default="{ row }">
          <el-switch :model-value="row.featured === 1" :disabled="row._busy"
            @change="(val) => toggleFeatured(row, val)" />
        </template>
      </el-table-column>
      <el-table-column prop="sort" class-name="order-cell" label="排序值" width="86" />
      <el-table-column class-name="visible" label="展示" width="80">
        <template #default="{ row }">
          <el-switch :model-value="row.status === 1" :disabled="row._busy"
            @change="(val) => toggleStatus(row, val)" />
        </template>
      </el-table-column>
      <el-table-column class-name="actions" label="操作" width="130" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" size="small" @click="openDialog(row)">编辑</el-button>
          <el-popconfirm title="确认删除该作品？" width="200" @confirm="remove(row)">
            <template #reference>
              <el-button link type="danger" size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑作品' : '新增作品'" width="640px" destroy-on-close>
      <el-form label-position="top">
        <div class="form-row">
          <el-form-item label="作品名称" required>
            <el-input v-model="dialogForm.title" maxlength="100" placeholder="如：Ridge 山脊志" />
          </el-form-item>
          <el-form-item label="分类">
            <el-select v-model="dialogForm.category" filterable allow-create default-first-option
              placeholder="选择或输入分类" style="width: 100%">
              <el-option v-for="c in categoryOptions" :key="c" :label="c" :value="c" />
            </el-select>
          </el-form-item>
        </div>
        <el-form-item label="一句话简介">
          <el-input v-model="dialogForm.summary" maxlength="300" show-word-limit
            placeholder="一句话说明它是什么，会显示在卡片上" />
        </el-form-item>
        <el-form-item label="作品档案">
          <el-input v-model="dialogForm.description" type="textarea" :rows="5" maxlength="20000" show-word-limit
            placeholder="展开讲讲背景、思路与亮点，支持换行" />
        </el-form-item>
        <el-form-item label="封面图">
          <div class="cover-row">
            <span class="cover-preview">
              <img v-if="dialogForm.coverUrl" :src="thumb(dialogForm.coverUrl, 320)" alt="" />
              <span v-else class="thumb-mono">{{ monoOf(dialogForm.title) }}</span>
            </span>
            <el-input v-model="dialogForm.coverUrl" maxlength="500" placeholder="粘贴图片 URL，或直接上传" clearable />
            <el-upload :show-file-list="false" accept="image/*" :http-request="onUploadCover">
              <el-button plain :loading="uploadingCover">上传</el-button>
            </el-upload>
          </div>
          <p class="field-hint">留空则使用字母封面（作品名首字 + 山脊线）</p>
        </el-form-item>
        <div class="form-row">
          <el-form-item label="在线地址">
            <el-input v-model="dialogForm.projectUrl" maxlength="500" placeholder="https://…（可空）" />
          </el-form-item>
          <el-form-item label="源码地址">
            <el-input v-model="dialogForm.repoUrl" maxlength="500" placeholder="https://…（可空）" />
          </el-form-item>
        </div>
        <div class="form-row">
          <el-form-item label="技术栈">
            <el-input v-model="dialogForm.techStack" maxlength="200"
              placeholder="逗号分隔，如：Vue 3, Spring Boot, MySQL" />
          </el-form-item>
          <el-form-item label="年份">
            <el-input-number v-model="dialogForm.year" :min="1990" :max="2100" placeholder="创作年份" style="width: 100%" />
          </el-form-item>
        </div>
        <div class="form-row form-row-3">
          <el-form-item label="排序值（越小越靠前）">
            <el-input-number v-model="dialogForm.sort" :min="0" :max="9999" style="width: 100%" />
          </el-form-item>
          <el-form-item label="主推作品">
            <el-switch v-model="dialogForm.featured" :active-value="1" :inactive-value="0" />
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
import MediaThumb from './MediaThumb.vue'
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  adminCreateProjectApi,
  adminDeleteProjectApi,
  adminGetProjectsApi,
  adminUpdateProjectApi,
  uploadFileApi
} from '../../api'

const loading = ref(false)
const saving = ref(false)
const uploadingCover = ref(false)
const list = ref([])
const mode = ref('网格')
const search = ref('')
const results = computed(() => list.value.filter(row =>
  [row.title, row.category, row.techStack].join(' ').toLowerCase().includes(search.value.trim().toLowerCase())))
const dialogVisible = ref(false)
const editing = ref(null)

const emptyForm = () => ({
  title: '', summary: '', description: '', coverUrl: '', projectUrl: '', repoUrl: '',
  techStack: '', category: '', year: null, featured: 0, sort: 0, status: 1
})
const dialogForm = reactive(emptyForm())

const thumb = (url, width = 320) =>
  url && url.includes('aliyuncs.com') && !url.includes('x-oss-process')
    ? `${url}?x-oss-process=image/resize,w_${width}/format,webp/quality,q_78`
    : url

const monoOf = (name) => (name || '?').trim().charAt(0).toUpperCase() || '?'

const categoryOptions = computed(() => {
  const set = new Set()
  for (const item of list.value) {
    const c = (item.category || '').trim()
    if (c) set.add(c)
  }
  return [...set]
})

const load = async () => {
  loading.value = true
  try {
    list.value = (await adminGetProjectsApi() || []).map((item) => ({ ...item, _busy: false }))
  } finally {
    loading.value = false
  }
}

const payloadOf = (row) => ({
  title: row.title,
  summary: row.summary || '',
  description: row.description || '',
  coverUrl: row.coverUrl || '',
  projectUrl: row.projectUrl || '',
  repoUrl: row.repoUrl || '',
  techStack: row.techStack || '',
  category: row.category || '',
  year: row.year ?? null,
  featured: row.featured ?? 0,
  sort: row.sort ?? 0,
  status: row.status
})

const openDialog = (row = null) => {
  editing.value = row
  Object.assign(dialogForm, emptyForm(), row ? payloadOf(row) : {})
  dialogVisible.value = true
}

const onUploadCover = async ({ file }) => {
  uploadingCover.value = true
  try {
    const record = await uploadFileApi(file, 'project')
    dialogForm.coverUrl = record.url
    ElMessage.success('上传成功')
  } finally {
    uploadingCover.value = false
  }
}

const isHttp = (value) => /^https?:\/\//.test((value || '').trim())

const save = async () => {
  if (!dialogForm.title.trim()) {
    ElMessage.warning('请填写作品名称')
    return
  }
  for (const [label, value] of [['在线地址', dialogForm.projectUrl], ['源码地址', dialogForm.repoUrl]]) {
    if (value && value.trim() && !isHttp(value)) {
      ElMessage.warning(`${label}需以 http(s):// 开头`)
      return
    }
  }
  if (dialogForm.coverUrl && dialogForm.coverUrl.trim() && !isHttp(dialogForm.coverUrl)) {
    ElMessage.warning('封面图地址需以 http(s):// 开头')
    return
  }
  saving.value = true
  try {
    const data = {
      title: dialogForm.title.trim(),
      summary: dialogForm.summary.trim(),
      description: dialogForm.description.trim(),
      coverUrl: dialogForm.coverUrl.trim(),
      projectUrl: dialogForm.projectUrl.trim(),
      repoUrl: dialogForm.repoUrl.trim(),
      techStack: dialogForm.techStack.trim(),
      category: dialogForm.category.trim(),
      year: dialogForm.year ?? null,
      featured: dialogForm.featured,
      sort: dialogForm.sort ?? 0,
      status: dialogForm.status
    }
    if (editing.value) {
      await adminUpdateProjectApi(editing.value.id, data)
    } else {
      await adminCreateProjectApi(data)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

const toggleFeatured = async (row, val) => {
  row._busy = true
  try {
    await adminUpdateProjectApi(row.id, { ...payloadOf(row), featured: val ? 1 : 0 })
    row.featured = val ? 1 : 0
    ElMessage.success(val ? '已设为主推' : '已取消主推')
  } catch {
    load()
  } finally {
    row._busy = false
  }
}

const toggleStatus = async (row, val) => {
  row._busy = true
  try {
    await adminUpdateProjectApi(row.id, { ...payloadOf(row), status: val ? 1 : 0 })
    row.status = val ? 1 : 0
    ElMessage.success(val ? '已在前台展示' : '已从前台隐藏')
  } catch {
    load()
  } finally {
    row._busy = false
  }
}

const remove = async (row) => {
  await adminDeleteProjectApi(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.work-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.work-cell .work-thumb { width: 60px; height: 40px; }
.project-grid { display: grid; grid-template-columns: repeat(auto-fill,minmax(min(100%,290px),1fr)); gap: 16px; min-height: 130px; }
.project-grid .el-empty { grid-column: 1 / -1; }
.project-grid article { padding: 8px; border: 1px solid var(--line); border-radius: 16px; min-width: 0; transition: box-shadow .2s; }
.project-grid article:hover { box-shadow: 0 7px 16px #233d7914; }
.project-grid .media-thumb { height: auto; aspect-ratio: 16/9; }
.project-grid h3, .project-grid p { margin: 12px 6px 0; font-size: 16px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.project-grid p { color: var(--muted); margin-top: 5px; font-size: 12px; }
.project-grid footer { display: flex; flex-wrap: wrap; gap: 10px; margin: 12px 5px 2px; border-top: 1px solid var(--line); padding-top: 9px; }
.project-grid footer .el-button { margin: 0; }
.project-grid footer > .el-button:first-of-type { margin-left: auto; }
.thumb-mono {
  font-family: var(--xq-serif);
  font-size: 17px;
  color: var(--xq-primary);
}

.work-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.work-title {
  font-size: 13.5px;
  font-weight: 600;
  color: var(--xq-ink);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.work-summary {
  font-size: 12px;
  color: var(--xq-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dim {
  color: var(--xq-text-secondary);
  opacity: 0.6;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 18px;
}

.form-row-3 {
  grid-template-columns: 1.2fr 1fr 1fr;
}

.cover-row {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
}

.cover-preview {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 88px;
  height: 56px;
  border-radius: 6px;
  border: 1px dashed var(--xq-line-strong);
  background: var(--xq-paper);
  overflow: hidden;
  flex-shrink: 0;
}

.cover-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.field-hint {
  width: 100%;
  margin: 6px 0 0;
  font-size: 12px;
  color: var(--xq-text-secondary);
  line-height: 1.6;
}
@media (max-width: 600px) {
  .form-row { grid-template-columns: minmax(0,1fr); }
  .cover-row { flex-wrap: wrap; }
  .toolbar-left { display: contents; }
}
</style>
