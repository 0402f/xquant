<template>
  <div class="moments-page">
    <div class="xq-container moments-wrap">
      <header class="moments-head">
        <p class="head-kicker">MOMENTS · 说说</p>
        <h1 class="head-title">随手记下的山间碎语</h1>
        <p class="head-desc">不构成文章的念头、片段与瞬间，都放在这里。</p>
      </header>

      <section v-if="store.isAdmin" class="composer">
        <p class="composer-label">{{ editingId ? '编辑这条说说' : '记录此刻' }}</p>
        <el-input
          v-model="draft"
          type="textarea"
          :autosize="{ minRows: 3, maxRows: 8 }"
          maxlength="1000"
          show-word-limit
          placeholder="想发什么发什么…"
          @keydown.ctrl.enter.prevent="submit"
        />
        <div v-if="draftImages.length" class="composer-images">
          <div v-for="(img, i) in draftImages" :key="img" class="draft-img">
            <img :src="img" alt="" />
            <button type="button" class="draft-img-remove" title="移除图片" @click="draftImages.splice(i, 1)">×</button>
          </div>
        </div>
        <div class="composer-actions">
          <el-upload
            :show-file-list="false"
            accept="image/*"
            :http-request="uploadImage"
            :disabled="uploading || draftImages.length >= 9"
          >
            <el-button text :loading="uploading" :disabled="draftImages.length >= 9">
              添加图片（{{ draftImages.length }}/9）
            </el-button>
          </el-upload>
          <span class="composer-hint">Ctrl + Enter {{ editingId ? '保存' : '发布' }}</span>
          <el-button v-if="editingId" text @click="cancelEdit">取消编辑</el-button>
          <el-button type="primary" :loading="saving" @click="submit">
            {{ editingId ? '保存修改' : '发布' }}
          </el-button>
        </div>
      </section>

      <section class="feed">
        <article v-for="moment in moments" :key="moment.id" class="moment">
          <header class="moment-meta">
            <time class="moment-date" :datetime="moment.createdAt">{{ formatDate(moment.createdAt) }}</time>
            <span class="moment-clock">{{ formatClock(moment.createdAt) }}</span>
            <span class="moment-rule" aria-hidden="true"></span>
            <span v-if="editingId === moment.id" class="moment-editing">正在编辑</span>
            <span v-if="store.isAdmin" class="moment-tools">
              <button type="button" @click="startEdit(moment)">编辑</button>
              <button type="button" class="danger" @click="remove(moment)">删除</button>
            </span>
          </header>
          <p class="moment-content">{{ moment.content }}</p>
          <div v-if="moment.images.length" class="moment-images" :class="{ 'is-single': moment.images.length === 1 }">
            <el-image
              v-for="(img, i) in moment.images"
              :key="img"
              :src="img"
              fit="cover"
              loading="lazy"
              :preview-src-list="moment.images"
              :initial-index="i"
              preview-teleported
              hide-on-click-modal
              class="moment-image"
            />
          </div>
        </article>

        <div v-if="!loading && !moments.length" class="feed-empty">
          <svg width="86" height="30" viewBox="0 0 120 34" aria-hidden="true">
            <path d="M2 31 L30 6 L46 20 L64 2 L82 26 L96 10 L118 30" fill="none"
              stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
          <p class="empty-title">山脊上还没有留下声音</p>
          <p class="empty-sub">{{ store.isAdmin ? '第一条说说，从此刻开始' : '不久会有新的碎片飘上来' }}</p>
        </div>

        <div v-if="moments.length < total" class="feed-more">
          <el-button text :loading="loading" @click="loadMore">继续往下 →</el-button>
        </div>
        <p v-else-if="moments.length" class="feed-end">— 已经到底了 —</p>
      </section>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import dayjs from 'dayjs'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../../stores/user'
import {
  getMomentsApi,
  adminCreateMomentApi,
  adminUpdateMomentApi,
  adminDeleteMomentApi,
  uploadFileApi
} from '../../api'

const PAGE_SIZE = 8

const store = useUserStore()
const moments = ref([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)
const saving = ref(false)
const uploading = ref(false)
const draft = ref('')
const draftImages = ref([])
const editingId = ref(null)

const formatDate = (value) => (value ? dayjs(value).format('YYYY.MM.DD') : '')
const formatClock = (value) => (value ? dayjs(value).format('HH:mm') : '')

const fetchPage = async (target, append) => {
  loading.value = true
  try {
    const data = await getMomentsApi({ page: target, size: PAGE_SIZE })
    total.value = data.total
    page.value = data.current
    moments.value = append ? [...moments.value, ...data.records] : data.records
  } finally {
    loading.value = false
  }
}

const loadMore = () => fetchPage(page.value + 1, true)

const uploadImage = async ({ file }) => {
  if (draftImages.value.length >= 9) return
  uploading.value = true
  try {
    const record = await uploadFileApi(file, 'moment')
    draftImages.value.push(record.url)
  } finally {
    uploading.value = false
  }
}

const submit = async () => {
  if (saving.value) return
  const content = draft.value.trim()
  if (!content) {
    ElMessage.warning('写点什么再发布吧')
    return
  }
  saving.value = true
  try {
    if (editingId.value) {
      await adminUpdateMomentApi(editingId.value, { content, images: draftImages.value })
      ElMessage.success('已保存修改')
    } else {
      await adminCreateMomentApi({ content, images: draftImages.value })
      ElMessage.success('已发布')
    }
    cancelEdit()
    await fetchPage(1, false)
  } finally {
    saving.value = false
  }
}

const startEdit = (moment) => {
  editingId.value = moment.id
  draft.value = moment.content
  draftImages.value = [...moment.images]
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const cancelEdit = () => {
  editingId.value = null
  draft.value = ''
  draftImages.value = []
}

const remove = async (moment) => {
  try {
    await ElMessageBox.confirm('删除后不可恢复，确定删除这条说说吗？', '删除说说', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch {
    return
  }
  await adminDeleteMomentApi(moment.id)
  ElMessage.success('已删除')
  if (editingId.value === moment.id) cancelEdit()
  await fetchPage(1, false)
}

onMounted(() => fetchPage(1, false))
</script>

<style scoped>
.moments-page {
  padding: 6px 0 64px;
}

.moments-wrap {
  max-width: 760px;
}

.moments-head {
  padding: 40px 0 6px;
}

.head-kicker {
  margin: 0 0 10px;
  font-size: 10.5px;
  font-weight: 700;
  letter-spacing: 0.26em;
  color: var(--xq-amber);
}

.head-title {
  margin: 0 0 8px;
  font-family: var(--xq-serif);
  font-size: 30px;
  font-weight: 700;
  line-height: 1.25;
  color: var(--xq-ink);
}

.head-desc {
  margin: 0;
  font-size: 14px;
  letter-spacing: 0.04em;
  color: var(--xq-ink-muted);
}

/* ---------- 发布框 ---------- */
.composer {
  margin-top: 26px;
  padding: 16px 18px;
  background: var(--xq-sheet);
  border: 1px solid var(--xq-line);
  border-radius: 12px;
}

.composer-label {
  margin: 0 0 10px;
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.22em;
  color: var(--xq-ink-muted);
}

.composer :deep(.el-textarea__inner) {
  font-size: 14.5px;
  line-height: 1.8;
  box-shadow: 0 0 0 1px var(--xq-line) inset;
}

.composer-images {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
}

.draft-img {
  position: relative;
  width: 76px;
  height: 76px;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid var(--xq-line);
}

.draft-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.draft-img-remove {
  position: absolute;
  top: 3px;
  right: 3px;
  width: 18px;
  height: 18px;
  border: none;
  border-radius: 50%;
  background: rgba(14, 22, 17, 0.62);
  color: #fffdf7;
  font-size: 12px;
  line-height: 1;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}

.draft-img-remove:hover {
  background: rgba(14, 22, 17, 0.85);
}

.composer-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 10px;
}

.composer-hint {
  margin-left: auto;
  font-size: 11px;
  letter-spacing: 0.05em;
  color: var(--xq-ink-muted);
  opacity: 0.7;
}

/* ---------- 时间流 ---------- */
.feed {
  margin-top: 34px;
}

.moment {
  padding: 20px 2px 22px;
  border-bottom: 1px dashed var(--xq-line-strong);
}

.moment-meta {
  display: flex;
  align-items: baseline;
  gap: 10px;
}

.moment-date {
  font-family: var(--xq-mono);
  font-size: 13px;
  letter-spacing: 0.08em;
  color: var(--xq-ink-soft);
}

.moment-clock {
  font-family: var(--xq-mono);
  font-size: 11.5px;
  letter-spacing: 0.05em;
  color: var(--xq-ink-muted);
}

.moment-rule {
  flex: 1;
  height: 1px;
  background: var(--xq-line);
  transform: translateY(-3px);
}

.moment-editing {
  font-size: 11px;
  letter-spacing: 0.08em;
  color: var(--xq-amber);
}

.moment-tools {
  display: flex;
  gap: 2px;
  opacity: 0;
  transition: opacity 0.15s ease;
}

.moment:hover .moment-tools {
  opacity: 1;
}

.moment-tools button {
  padding: 2px 7px;
  border: none;
  border-radius: 4px;
  background: none;
  font-size: 12px;
  letter-spacing: 0.04em;
  color: var(--xq-ink-muted);
  cursor: pointer;
}

.moment-tools button:hover {
  color: var(--xq-primary);
  background: #eef4ee;
}

.moment-tools button.danger:hover {
  color: var(--el-color-danger);
  background: #f7ece9;
}

.moment-content {
  margin: 10px 0 0;
  font-size: 15.5px;
  line-height: 1.9;
  color: var(--xq-ink-soft);
  white-space: pre-wrap;
  word-break: break-word;
}

.moment-images {
  margin-top: 12px;
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 8px;
  max-width: 432px;
}

.moment-images.is-single {
  grid-template-columns: 1fr;
  max-width: 300px;
}

.moment-image {
  width: 100%;
  aspect-ratio: 1 / 1;
  border-radius: 8px;
  border: 1px solid var(--xq-line);
  overflow: hidden;
  cursor: zoom-in;
}

.moment-images.is-single .moment-image {
  aspect-ratio: 4 / 3;
}

/* ---------- 空态与翻页 ---------- */
.feed-empty {
  padding: 64px 0 26px;
  text-align: center;
  color: var(--xq-ink-muted);
}

.feed-empty svg {
  color: var(--xq-primary);
  opacity: 0.45;
  margin-bottom: 14px;
}

.empty-title {
  margin: 0 0 6px;
  font-family: var(--xq-serif);
  font-size: 16px;
  letter-spacing: 0.06em;
}

.empty-sub {
  margin: 0;
  font-size: 12.5px;
  opacity: 0.75;
}

.feed-more {
  text-align: center;
  margin-top: 24px;
}

.feed-end {
  margin: 26px 0 0;
  text-align: center;
  font-size: 11px;
  letter-spacing: 0.2em;
  color: var(--xq-ink-muted);
  opacity: 0.55;
}

@media (max-width: 640px) {
  .moments-head {
    padding-top: 28px;
  }

  .head-title {
    font-size: 24px;
  }

  .moment-tools {
    opacity: 1;
  }

  .composer-hint {
    display: none;
  }

  .moment-images {
    grid-template-columns: repeat(3, minmax(0, 96px));
  }
}
</style>
