<template>
  <div class="moments-page">
    <div class="xq-container moments-wrap">
      <header class="moments-head">
        <p class="head-kicker">MOMENTS · 说说</p>
        <h1 class="head-title">随手记下的山间碎语</h1>
        <p class="head-desc">不构成文章的念头、片段与瞬间，都放在这里。</p>
      </header>

      <section class="feed">
        <div v-if="moments.length" class="trail">
          <article v-for="moment in moments" :key="moment.id" class="moment">
            <span class="moment-node" aria-hidden="true"></span>
            <div class="moment-card">
              <header class="moment-meta">
                <time class="moment-date" :datetime="moment.createdAt">{{ formatDate(moment.createdAt) }}</time>
                <span class="moment-clock">{{ formatClock(moment.createdAt) }}</span>
                <span class="moment-rule" aria-hidden="true"></span>
                <span v-if="store.isAdmin" class="moment-tools">
                  <button type="button" @click="openComposer(moment)">编辑</button>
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
            </div>
          </article>
        </div>

        <div v-if="!loading && !moments.length" class="feed-empty">
          <svg width="86" height="30" viewBox="0 0 120 34" aria-hidden="true">
            <path d="M2 31 L30 6 L46 20 L64 2 L82 26 L96 10 L118 30" fill="none"
              stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
          <p class="empty-title">山脊上还没有留下声音</p>
          <p class="empty-sub">{{ store.isAdmin ? '点右下角的笔，写下第一条说说' : '不久会有新的碎片飘上来' }}</p>
        </div>

        <div v-if="moments.length < total" class="feed-more">
          <el-button text :loading="loading" @click="loadMore">继续往下 →</el-button>
        </div>
        <p v-else-if="moments.length" class="feed-end">— 已经到底了 —</p>
      </section>
    </div>

    <transition name="fab">
      <el-tooltip v-if="store.isAdmin" content="发布说说" placement="left" :show-after="240">
        <button type="button" class="fab-publish" aria-label="发布说说" @click="openComposer()">
          <el-icon><EditPen /></el-icon>
        </button>
      </el-tooltip>
    </transition>

    <el-dialog
      v-model="composerVisible"
      class="moment-dialog"
      append-to-body
      align-center
      :close-on-click-modal="false"
      @opened="onDialogOpened"
      @closed="resetDraft"
    >
      <template #header>
        <div class="dialog-head">
          <span class="dialog-kicker">MOMENT · 说说</span>
          <span class="dialog-title">{{ editingId ? '编辑这条说说' : '记录此刻' }}</span>
        </div>
      </template>
      <div class="composer">
        <el-input
          ref="contentInput"
          v-model="draft"
          type="textarea"
          :autosize="{ minRows: 3, maxRows: 8 }"
          maxlength="1000"
          show-word-limit
          placeholder="想发什么发什么…"
          @keydown.ctrl.enter.prevent="submit"
        />
        <div class="draft-images">
          <div v-for="(img, i) in draftImages" :key="img" class="draft-img">
            <img :src="img" alt="" />
            <button type="button" class="draft-img-remove" title="移除图片" @click="draftImages.splice(i, 1)">×</button>
          </div>
          <el-upload
            v-if="draftImages.length < 9"
            :show-file-list="false"
            accept="image/*"
            :http-request="uploadImage"
            :disabled="uploading"
          >
            <div class="draft-add" :class="{ 'is-uploading': uploading }">
              <el-icon v-if="!uploading"><Plus /></el-icon>
              <el-icon v-else class="is-loading"><Loading /></el-icon>
            </div>
          </el-upload>
        </div>
      </div>
      <template #footer>
        <span class="composer-hint">Ctrl + Enter {{ editingId ? '保存' : '发布' }}</span>
        <el-button @click="composerVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">
          {{ editingId ? '保存修改' : '发布' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import dayjs from 'dayjs'
import { EditPen, Loading, Plus } from '@element-plus/icons-vue'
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
const contentInput = ref(null)
const composerVisible = ref(false)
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

const openComposer = (moment) => {
  if (moment) {
    editingId.value = moment.id
    draft.value = moment.content
    draftImages.value = [...moment.images]
  } else {
    resetDraft()
  }
  composerVisible.value = true
}

const onDialogOpened = () => contentInput.value?.focus()

const resetDraft = () => {
  editingId.value = null
  draft.value = ''
  draftImages.value = []
}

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
      const target = moments.value.find((item) => item.id === editingId.value)
      if (target) {
        target.content = content
        target.images = [...draftImages.value]
      }
      ElMessage.success('已保存修改')
    } else {
      await adminCreateMomentApi({ content, images: draftImages.value })
      ElMessage.success('已发布')
      await fetchPage(1, false)
    }
    composerVisible.value = false
  } finally {
    saving.value = false
  }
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
  await fetchPage(1, false)
}

onMounted(() => fetchPage(1, false))
</script>

<style scoped>
.moments-page {
  padding: 6px 0 64px;
}

.moments-wrap {
  max-width: 880px;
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

/* ---------- 山径流：中轴虚线 + 左右交错的卡片 ---------- */
.feed {
  margin-top: 30px;
}

.trail {
  position: relative;
  padding: 4px 0 10px;
}

.trail::before {
  content: '';
  position: absolute;
  left: 50%;
  top: 0;
  bottom: 0;
  width: 1px;
  transform: translateX(-50%);
  background-image: linear-gradient(to bottom, var(--xq-line-strong) 0 5px, transparent 5px 11px);
  background-size: 1px 11px;
  -webkit-mask-image: linear-gradient(to bottom, transparent 0, #000 26px, #000 calc(100% - 34px), transparent 100%);
  mask-image: linear-gradient(to bottom, transparent 0, #000 26px, #000 calc(100% - 34px), transparent 100%);
}

.moment {
  position: relative;
  display: grid;
  grid-template-columns: minmax(0, 1fr) 76px minmax(0, 1fr);
  align-items: start;
  margin-bottom: 26px;
}

.moment:last-child {
  margin-bottom: 0;
}

.moment-node {
  grid-column: 2;
  justify-self: center;
  margin-top: 20px;
  position: relative;
  z-index: 1;
  width: 9px;
  height: 9px;
  background: var(--xq-amber);
  transform: rotate(45deg);
  box-shadow: 0 0 0 4px var(--xq-paper);
}

.moment-node::after {
  content: '';
  position: absolute;
  top: 50%;
  width: 30px;
  height: 1px;
  background: var(--xq-line-strong);
}

.moment:nth-child(odd) .moment-node::after {
  right: calc(50% + 6px);
}

.moment:nth-child(even) .moment-node::after {
  left: calc(50% + 6px);
}

.moment-card {
  grid-column: 1;
  background: var(--xq-sheet);
  border: 1px solid var(--xq-line);
  border-radius: 14px;
  padding: 15px 20px 17px;
  box-shadow: 0 1px 2px rgba(32, 42, 36, 0.05);
  transform: rotate(-0.4deg);
  transition: transform 0.22s ease, box-shadow 0.22s ease, border-color 0.22s ease;
}

.moment:nth-child(even) .moment-card {
  grid-column: 3;
  transform: rotate(0.4deg);
}

.moment:hover .moment-card {
  transform: rotate(0deg) translateY(-2px);
  box-shadow: 0 10px 24px rgba(32, 42, 36, 0.1);
  border-color: var(--xq-line-strong);
}

.trail .moment:only-child .moment-card {
  grid-column: 1 / -1;
  max-width: 620px;
  margin: 0 auto;
}

/* ---------- 卡片内容 ---------- */
.moment-meta {
  display: flex;
  align-items: baseline;
  gap: 10px;
}

.moment-date {
  font-family: var(--xq-mono);
  font-size: 12.5px;
  letter-spacing: 0.08em;
  color: var(--xq-ink-soft);
}

.moment-clock {
  font-family: var(--xq-mono);
  font-size: 11px;
  letter-spacing: 0.05em;
  color: var(--xq-ink-muted);
}

.moment-rule {
  flex: 1;
  height: 1px;
  background: var(--xq-line);
  transform: translateY(-3px);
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
  background: color-mix(in srgb, var(--xq-primary) 10%, transparent);
}

.moment-tools button.danger:hover {
  color: var(--el-color-danger);
  background: color-mix(in srgb, var(--el-color-danger) 10%, transparent);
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
  max-width: 100%;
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
  margin-top: 26px;
}

.feed-end {
  margin: 28px 0 0;
  text-align: center;
  font-size: 11px;
  letter-spacing: 0.2em;
  color: var(--xq-ink-muted);
  opacity: 0.55;
}

/* ---------- 右下角发布钮 ---------- */
.fab-publish {
  position: fixed;
  right: 30px;
  bottom: 34px;
  z-index: 15;
  width: 54px;
  height: 54px;
  border: none;
  border-radius: 50%;
  background: var(--xq-primary);
  color: var(--xq-sheet);
  font-size: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 12px 28px rgba(14, 22, 17, 0.3);
  transition: transform 0.2s ease, box-shadow 0.2s ease, background 0.2s ease;
}

.fab-publish:hover {
  transform: translateY(-2px) scale(1.04);
  box-shadow: 0 16px 34px rgba(14, 22, 17, 0.36);
  background: var(--xq-primary-deep);
}

.fab-enter-active,
.fab-leave-active {
  transition: opacity 0.22s ease, transform 0.22s ease;
}

.fab-enter-from,
.fab-leave-to {
  opacity: 0;
  transform: scale(0.6) translateY(10px);
}

/* ---------- 发布弹窗 ---------- */
.moment-dialog {
  --el-dialog-width: min(560px, calc(100vw - 40px));
  border-radius: 16px;
  background: var(--xq-sheet);
}

.moment-dialog :deep(.el-dialog__header) {
  padding: 20px 22px 6px;
  margin-right: 0;
}

.moment-dialog :deep(.el-dialog__body) {
  padding: 10px 22px 4px;
}

.moment-dialog :deep(.el-dialog__footer) {
  padding: 12px 22px 20px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.dialog-head {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.dialog-kicker {
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.26em;
  color: var(--xq-amber);
}

.dialog-title {
  font-family: var(--xq-serif);
  font-size: 19px;
  font-weight: 700;
  color: var(--xq-ink);
}

.composer :deep(.el-textarea__inner) {
  font-size: 14.5px;
  line-height: 1.8;
  background: var(--xq-paper);
  box-shadow: 0 0 0 1px var(--xq-line) inset;
}

.composer :deep(.el-textarea__inner:focus) {
  box-shadow: 0 0 0 1px var(--xq-primary) inset;
}

.draft-images {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
}

.draft-img {
  position: relative;
  width: 74px;
  height: 74px;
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

.draft-add {
  width: 74px;
  height: 74px;
  border: 1px dashed var(--xq-line-strong);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  color: var(--xq-ink-muted);
  cursor: pointer;
  transition: color 0.18s, border-color 0.18s;
}

.draft-add:hover {
  color: var(--xq-primary);
  border-color: var(--xq-primary);
}

.draft-add.is-uploading {
  cursor: wait;
}

.composer-hint {
  margin-right: auto;
  font-size: 11px;
  letter-spacing: 0.05em;
  color: var(--xq-ink-muted);
  opacity: 0.7;
}

/* ---------- 移动端：左轴单列 ---------- */
@media (max-width: 720px) {
  .trail::before {
    left: 13px;
  }

  .moment {
    display: block;
    padding-left: 38px;
    margin-bottom: 20px;
  }

  .moment-node {
    position: absolute;
    left: 13px;
    top: 19px;
    margin: 0;
    transform: translateX(-50%) rotate(45deg);
  }

  .moment-node::after {
    display: none;
  }

  .moment-card,
  .moment:nth-child(even) .moment-card,
  .trail .moment:only-child .moment-card {
    transform: none;
    max-width: none;
  }

  .moment-tools {
    opacity: 1;
  }

  .fab-publish {
    right: 20px;
    bottom: 24px;
    width: 50px;
    height: 50px;
  }
}

@media (max-width: 640px) {
  .moments-head {
    padding-top: 28px;
  }

  .head-title {
    font-size: 24px;
  }

  .moment-images {
    grid-template-columns: repeat(3, minmax(0, 96px));
  }
}
</style>
