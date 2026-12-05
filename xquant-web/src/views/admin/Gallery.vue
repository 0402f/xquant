<template>
  <div class="page-card">
    <div class="card-head">
      <div class="page-hint">
        上传你拍的照片，设置拍摄日期后，前台「画廊」会按年份和月份生成照片回忆录。
      </div>
      <el-upload multiple accept="image/*" :show-file-list="false" :http-request="handleUpload">
        <el-button type="primary" :loading="uploading > 0">
          {{ uploading > 0 ? `上传中（${uploading}）` : '上传照片' }}
        </el-button>
      </el-upload>
    </div>

    <div class="tabs-wrap">
      <div v-if="yearList.length" class="tab-row">
        <button v-for="y in yearList" :key="y.year" type="button" class="tab year-tab"
          :class="{ active: y.year === activeYear }" @click="selectYear(y.year)">
          {{ y.year }}<em>{{ y.count }}</em>
        </button>
      </div>
      <div v-if="activeMonths.length" class="tab-row">
        <button v-for="m in activeMonths" :key="m.month" type="button" class="tab month-tab"
          :class="{ active: m.month === activeMonth }" @click="activeMonth = m.month">
          {{ m.label }}<em>{{ m.items.length }}</em>
        </button>
      </div>
      <div v-if="viewPhotos.length" class="batch-bar">
        <el-button size="small" text type="primary" @click="toggleSelectAll">
          {{ allSelected ? '取消全选' : '全选本月' }}
        </el-button>
        <template v-if="selected.size">
          <span class="batch-count">已选 {{ selected.size }} 张</span>
          <el-button size="small" type="danger" plain :loading="batchRemoving" @click="removeSelected">
            批量删除
          </el-button>
          <el-button size="small" text @click="selected.clear()">取消选择</el-button>
        </template>
      </div>
    </div>

    <div v-loading="loading" class="photo-grid">
      <div v-for="row in viewPhotos" :key="row.id" class="cell">
        <img class="cell-thumb" :src="thumb(row.imageUrl)" :alt="row.title" loading="lazy"
          @click="openPreview(row)" @error="onThumbError($event, row.imageUrl)" />
        <span v-if="row.videoUrl" class="live-badge">LIVE</span>
        <el-checkbox class="cell-check" size="small" :model-value="selected.has(row.id)"
          @click.stop @change="(val) => toggleSelect(row.id, val)" />
        <div class="cell-meta">
          <span class="cell-title" :title="row.title">{{ row.title || '未命名' }}</span>
          <span class="cell-date">{{ row.shotDate || '—' }}</span>
        </div>
        <div class="cell-actions">
          <el-switch size="small" :model-value="row.status === 1" :disabled="row._busy"
            @change="(val) => toggleStatus(row, val)" />
          <span class="action-links">
            <el-button size="small" text type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" text type="danger" @click="remove(row)">删除</el-button>
          </span>
        </div>
      </div>
      <el-empty v-if="!loading && !viewPhotos.length" description="这个月份还没有照片" :image-size="72"
        class="grid-empty" />
    </div>

    <Teleport to="body">
      <Transition name="ap-fade">
        <div v-if="preview.open && previewRow" class="ap-overlay" @click.self="preview.open = false">
          <div class="ap-stage">
            <span v-if="previewRow.videoUrl" class="ap-live">
              <img :src="thumb(previewRow.imageUrl, 1600)" :alt="previewRow.title"
                @error="onThumbError($event, previewRow.imageUrl)" />
              <video :key="previewRow.id" :src="previewRow.videoUrl" :poster="thumb(previewRow.imageUrl, 1600)"
                autoplay muted loop playsinline controls></video>
            </span>
            <img v-else :key="previewRow.id" :src="thumb(previewRow.imageUrl, 1600)" :alt="previewRow.title"
              @error="onThumbError($event, previewRow.imageUrl)" />
          </div>
          <button type="button" class="ap-nav is-prev" aria-label="上一张" @click="stepPreview(-1)">‹</button>
          <button type="button" class="ap-nav is-next" aria-label="下一张" @click="stepPreview(1)">›</button>
          <div class="ap-bar">
            <span class="ap-title">{{ previewRow.title || '未命名' }}</span>
            <span class="ap-date">{{ previewRow.shotDate || '—' }}</span>
            <span class="ap-count">{{ preview.index + 1 }} / {{ viewPhotos.length }}</span>
            <el-button size="small" text type="primary" @click="editFromPreview">编辑</el-button>
            <button type="button" class="ap-close" aria-label="关闭" @click="preview.open = false">✕</button>
          </div>
        </div>
      </Transition>
    </Teleport>

    <el-dialog v-model="dialog.open" title="编辑照片" width="480px" destroy-on-close>
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="form.title" maxlength="120" show-word-limit placeholder="给这张照片起个名字" />
        </el-form-item>
        <el-form-item label="拍摄日期">
          <el-date-picker v-model="form.shotDate" type="date" value-format="YYYY-MM-DD"
            placeholder="选择拍摄日期（决定年月分组）" style="width: 100%" />
        </el-form-item>
        <el-form-item label="地点">
          <el-input v-model="form.location" maxlength="120" placeholder="例如：青海 · 茶卡盐湖" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" maxlength="500" show-word-limit
            placeholder="记录当时的光线、心情或故事" />
        </el-form-item>
        <el-form-item label="展示">
          <el-switch v-model="form.show" />
        </el-form-item>
        <el-form-item label="照片">
          <img class="dialog-thumb" :src="thumb(form.imageUrl, 640)" alt="" @error="onThumbError($event, form.imageUrl)" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog.open = false">取消</el-button>
        <el-button type="primary" :loading="dialog.saving" @click="saveEdit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import {
  adminCreateGalleryPhotoApi,
  adminDeleteGalleryPhotoApi,
  adminGetGalleryPhotosApi,
  adminUpdateGalleryPhotoApi,
  uploadFileApi
} from '../../api'

const loading = ref(false)
const uploading = ref(0)
const list = ref([])
const activeYear = ref('')
const activeMonth = ref('')

const thumb = (url, width = 360) =>
  url && url.includes('aliyuncs.com') && !url.includes('x-oss-process')
    ? `${url}?x-oss-process=image/resize,w_${width}/quality,q_78`
    : url

const onThumbError = (e, originalUrl) => {
  const img = e.currentTarget
  if (img.dataset.fallback || !originalUrl) return
  img.dataset.fallback = '1'
  img.src = originalUrl
}

const yearList = computed(() => {
  const map = new Map()
  for (const photo of list.value) {
    const year = photo.shotDate ? photo.shotDate.slice(0, 4) : '未标年份'
    const month = photo.shotDate ? photo.shotDate.slice(0, 7) : 'unknown'
    if (!map.has(year)) map.set(year, new Map())
    const months = map.get(year)
    if (!months.has(month)) months.set(month, [])
    months.get(month).push(photo)
  }
  const result = [...map.entries()].map(([year, monthMap]) => {
    const months = [...monthMap.entries()]
      .map(([month, items]) => ({
        month,
        label: month === 'unknown' ? '未标月份' : `${Number(month.slice(5))} 月`,
        items: items.slice().sort((a, b) => (b.shotDate || '').localeCompare(a.shotDate || '') || b.id - a.id)
      }))
      .sort((a, b) => {
        if (a.month === 'unknown') return 1
        if (b.month === 'unknown') return -1
        return b.month.localeCompare(a.month)
      })
    const count = months.reduce((sum, m) => sum + m.items.length, 0)
    return { year, count, months }
  })
  result.sort((a, b) => {
    if (a.year === '未标年份') return 1
    if (b.year === '未标年份') return -1
    return b.year.localeCompare(a.year)
  })
  return result
})

const activeMonths = computed(
  () => yearList.value.find((y) => y.year === activeYear.value)?.months || []
)
const viewPhotos = computed(
  () => activeMonths.value.find((m) => m.month === activeMonth.value)?.items || []
)

const selectYear = (year) => {
  activeYear.value = year
  const months = yearList.value.find((y) => y.year === year)?.months || []
  activeMonth.value = months[0]?.month || ''
}

const ensureActive = (preferDate) => {
  const today = preferDate || dayjs().format('YYYY-MM-DD')
  const year = today.slice(0, 4)
  const month = today.slice(0, 7)
  const hasYear = yearList.value.some((y) => y.year === year)
  if (hasYear) {
    activeYear.value = year
    const months = yearList.value.find((y) => y.year === year).months
    activeMonth.value = months.some((m) => m.month === month) ? month : months[0]?.month || ''
  } else {
    activeYear.value = yearList.value[0]?.year || ''
    activeMonth.value = yearList.value[0]?.months[0]?.month || ''
  }
}

const load = async (keepView = false) => {
  loading.value = true
  try {
    list.value = (await adminGetGalleryPhotosApi()).map((item) => ({ ...item, _busy: false }))
    if (!keepView || !yearList.value.some((y) => y.year === activeYear.value)) {
      ensureActive()
    }
  } finally {
    loading.value = false
  }
}

const handleUpload = async ({ file }) => {
  uploading.value += 1
  try {
    const record = await uploadFileApi(file, 'gallery')
    const baseName = (file.name || '照片').replace(/\.[^.]+$/, '')
    const shotDate = dayjs().format('YYYY-MM-DD')
    await adminCreateGalleryPhotoApi({
      title: baseName,
      imageUrl: record.url,
      shotDate,
      status: 1
    })
    ElMessage.success(`「${baseName}」已上传`)
    await load()
    ensureActive(shotDate)
  } catch (e) {
    // 错误提示由请求拦截器统一处理
  } finally {
    uploading.value -= 1
  }
}

const toggleStatus = async (row, val) => {
  row._busy = true
  try {
    await adminUpdateGalleryPhotoApi(row.id, {
      title: row.title,
      description: row.description,
      location: row.location,
      shotDate: row.shotDate,
      imageUrl: row.imageUrl,
      status: val ? 1 : 0
    })
    row.status = val ? 1 : 0
    ElMessage.success(val ? '已设为展示' : '已隐藏此照片')
  } finally {
    row._busy = false
  }
}

const remove = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除「${row.title || '未命名'}」这张照片吗？`, '删除照片', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  await adminDeleteGalleryPhotoApi(row.id)
  ElMessage.success('已删除')
  load(true)
}

const dialog = reactive({ open: false, saving: false })
const form = reactive({
  id: null, title: '', description: '', location: '', shotDate: '', imageUrl: '', videoUrl: '', show: true
})

const openEdit = (row) => {
  Object.assign(form, {
    id: row.id,
    title: row.title,
    description: row.description,
    location: row.location,
    shotDate: row.shotDate || '',
    imageUrl: row.imageUrl,
    videoUrl: row.videoUrl || '',
    show: row.status === 1
  })
  dialog.open = true
}

const saveEdit = async () => {
  dialog.saving = true
  try {
    await adminUpdateGalleryPhotoApi(form.id, {
      title: form.title,
      description: form.description,
      location: form.location,
      shotDate: form.shotDate || null,
      imageUrl: form.imageUrl,
      videoUrl: form.videoUrl || '',
      status: form.show ? 1 : 0
    })
    ElMessage.success('已保存')
    dialog.open = false
    load(true)
  } finally {
    dialog.saving = false
  }
}

const selected = reactive(new Set())
const batchRemoving = ref(false)
const allSelected = computed(
  () => viewPhotos.value.length > 0 && viewPhotos.value.every((p) => selected.has(p.id))
)

watch([activeYear, activeMonth], () => selected.clear())

const toggleSelect = (id, checked) => {
  if (checked) selected.add(id)
  else selected.delete(id)
}

const toggleSelectAll = () => {
  if (allSelected.value) {
    selected.clear()
  } else {
    viewPhotos.value.forEach((p) => selected.add(p.id))
  }
}

const removeSelected = async () => {
  const ids = [...selected]
  if (!ids.length) return
  try {
    await ElMessageBox.confirm(`确定删除所选的 ${ids.length} 张照片吗？此操作不可恢复。`, '批量删除', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  batchRemoving.value = true
  let ok = 0
  let fail = 0
  const queue = [...ids]
  const worker = async () => {
    while (queue.length) {
      const id = queue.shift()
      try {
        await adminDeleteGalleryPhotoApi(id)
        ok += 1
      } catch {
        fail += 1
      }
    }
  }
  await Promise.all(Array.from({ length: 3 }, () => worker()))
  batchRemoving.value = false
  selected.clear()
  if (fail) ElMessage.warning(`删除完成：成功 ${ok} 张，失败 ${fail} 张`)
  else ElMessage.success(`已删除 ${ok} 张照片`)
  load(true)
}

const preview = reactive({ open: false, index: 0 })
const previewRow = computed(() => viewPhotos.value[preview.index] || null)

const openPreview = (row) => {
  const idx = viewPhotos.value.findIndex((p) => p.id === row.id)
  preview.index = idx >= 0 ? idx : 0
  preview.open = true
}

const stepPreview = (dir) => {
  const len = viewPhotos.value.length
  if (!len) return
  preview.index = (preview.index + dir + len) % len
}

const editFromPreview = () => {
  const row = previewRow.value
  preview.open = false
  if (row) openEdit(row)
}

const onPreviewKeydown = (e) => {
  if (!preview.open) return
  if (e.key === 'Escape') preview.open = false
  else if (e.key === 'ArrowLeft') stepPreview(-1)
  else if (e.key === 'ArrowRight') stepPreview(1)
}

onMounted(() => {
  load()
  window.addEventListener('keydown', onPreviewKeydown)
})

onBeforeUnmount(() => {
  window.removeEventListener('keydown', onPreviewKeydown)
})
</script>

<style scoped>
.page-card {
  background: var(--xq-sheet);
  border: 1px solid var(--xq-border);
  border-radius: 10px;
  padding: 18px 20px;
}

.card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 12px;
}

.page-hint {
  font-size: 13px;
  line-height: 1.7;
  color: var(--xq-text-secondary);
}

.tabs-wrap {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding-bottom: 14px;
  border-bottom: 1px solid var(--xq-border);
  margin-bottom: 16px;
}

.tab-row {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.tab {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 5px 13px;
  border: 1px solid var(--xq-border);
  border-radius: 999px;
  background: none;
  font-size: 13px;
  color: var(--xq-text-secondary);
  cursor: pointer;
  transition: border-color 0.16s, color 0.16s, background 0.16s;
}

.tab em {
  font-style: normal;
  font-size: 11px;
  opacity: 0.65;
}

.tab:hover {
  border-color: var(--xq-primary);
  color: var(--xq-primary);
}

.tab.active {
  border-color: var(--xq-primary);
  background: var(--xq-primary);
  color: #fffdf7;
}

.month-tab {
  padding: 4px 11px;
  font-size: 12.5px;
}

.batch-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-top: 3px;
  min-height: 24px;
}

.batch-count {
  font-size: 12.5px;
  color: var(--xq-text-secondary);
}

.cell-check {
  position: absolute;
  top: 6px;
  right: 6px;
  z-index: 2;
  padding: 2px 4px;
  border-radius: 50%;
  background: rgba(255, 253, 247, 0.88);
}

.photo-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 14px;
  min-height: 160px;
}

.cell {
  position: relative;
  border: 1px solid var(--xq-border);
  border-radius: 10px;
  overflow: hidden;
  background: var(--xq-sheet);
}

.live-badge {
  position: absolute;
  top: 8px;
  left: 8px;
  padding: 2px 7px;
  border-radius: 3px;
  border: 1px solid rgba(240, 196, 137, 0.55);
  background: rgba(11, 20, 16, 0.72);
  font-size: 9px;
  letter-spacing: 0.18em;
  color: #f0c489;
  pointer-events: none;
}

.cell-thumb {
  display: block;
  width: 100%;
  aspect-ratio: 4 / 3;
  object-fit: cover;
  background: var(--xq-paper-deep);
  cursor: zoom-in;
}

.cell-meta {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 8px;
  padding: 8px 10px 2px;
}

.cell-title {
  font-size: 12.5px;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.cell-date {
  font-size: 11px;
  color: var(--xq-text-secondary);
  white-space: nowrap;
}

.cell-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 6px 4px 10px;
}

.action-links :deep(.el-button + .el-button) {
  margin-left: 0;
}

.grid-empty {
  grid-column: 1 / -1;
}

.dialog-thumb {
  max-width: 100%;
  max-height: 180px;
  border-radius: 8px;
  border: 1px solid var(--xq-border);
}

/* ---------- 预览大图 ---------- */
.ap-overlay {
  position: fixed;
  inset: 0;
  z-index: 3000;
  display: flex;
  flex-direction: column;
  background: rgba(5, 10, 7, 0.88);
  backdrop-filter: blur(6px);
}

.ap-stage {
  flex: 1;
  min-height: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px 70px 8px;
}

.ap-stage img {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
  background: #ece6d8;
  padding: 10px;
  box-shadow: 0 40px 100px rgba(0, 0, 0, 0.6);
}

.ap-live {
  position: relative;
  display: inline-block;
  line-height: 0;
}

.ap-live video {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: contain;
  background: rgba(0, 0, 0, 0.25);
}

.ap-bar {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  padding: 12px 24px 20px;
  color: rgba(245, 241, 230, 0.85);
}

.ap-title {
  font-size: 14px;
  font-weight: 600;
}

.ap-date {
  font-size: 12px;
  opacity: 0.6;
}

.ap-count {
  font-size: 12px;
  opacity: 0.6;
  font-variant-numeric: tabular-nums;
}

.ap-bar :deep(.el-button) {
  color: #e6c089;
}

.ap-close {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  border: 1px solid rgba(245, 241, 230, 0.3);
  background: none;
  color: rgba(245, 241, 230, 0.8);
  cursor: pointer;
}

.ap-close:hover {
  color: #fff;
  border-color: rgba(245, 241, 230, 0.6);
}

.ap-nav {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 44px;
  height: 44px;
  border-radius: 50%;
  border: 1px solid rgba(245, 241, 230, 0.25);
  background: rgba(11, 20, 16, 0.55);
  color: rgba(245, 241, 230, 0.8);
  font-size: 24px;
  line-height: 1;
  cursor: pointer;
}

.ap-nav:hover {
  color: #fff;
  border-color: var(--xq-amber);
}

.ap-nav.is-prev {
  left: 18px;
}

.ap-nav.is-next {
  right: 18px;
}

.ap-fade-enter-active,
.ap-fade-leave-active {
  transition: opacity 0.22s ease;
}

.ap-fade-enter-from,
.ap-fade-leave-to {
  opacity: 0;
}
</style>
