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
                <button
                  v-for="(img, i) in moment.images"
                  :key="img"
                  type="button"
                  class="moment-image"
                  :aria-label="`查看第 ${i + 1} 张配图`"
                  @click="openPreview(moment, i)"
                >
                  <img :src="img" alt="" loading="lazy" />
                </button>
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
      <el-tooltip v-if="store.isAdmin" content="发布说说" placement="left" :show-after="240" :disabled="!canHover">
        <button type="button" class="fab-publish" aria-label="发布说说" @click="openComposer()">
          <el-icon><EditPen /></el-icon>
        </button>
      </el-tooltip>
    </transition>

    <el-dialog
      v-model="composerVisible"
      class="moment-dialog"
      modal-class="moment-modal"
      width="min(600px, calc(100vw - 40px))"
      append-to-body
      align-center
      :close-on-click-modal="false"
      @opened="onDialogOpened"
      @closed="resetDraft"
    >
      <template #header>
        <div class="dialog-head">
          <div class="dialog-head-row">
            <span class="dialog-kicker">MOMENT · 说说</span>
            <span class="dialog-head-rule" aria-hidden="true"></span>
            <span class="dialog-date">{{ dialogDate }}</span>
          </div>
          <span class="dialog-title">{{ editingId ? '编辑这条说说' : '记录此刻' }}</span>
          <svg class="dialog-swash" viewBox="0 0 100 8" preserveAspectRatio="none" aria-hidden="true">
            <path d="M1.5 4.8 C 18 7.2, 34 6.8, 50 4.8 C 66 2.8, 82 2.4, 98.5 4.4"
              fill="none" stroke="currentColor" stroke-width="1.2" stroke-linecap="round" vector-effect="non-scaling-stroke" />
          </svg>
        </div>
      </template>
      <div class="composer">
        <div class="writing-sheet">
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
        </div>
        <div class="draft-section">
          <div class="draft-head">
            <span class="draft-label">配图</span>
            <span class="draft-rule" aria-hidden="true"></span>
            <span class="draft-count">{{ draftImages.length }} / 9</span>
          </div>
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
      </div>
      <template #footer>
        <span class="composer-hint">
          <kbd>Ctrl</kbd><i>+</i><kbd>Enter</kbd>
          <em>{{ editingId ? '保存' : '发布' }}</em>
        </span>
        <el-button text class="dialog-cancel" @click="composerVisible = false">取消</el-button>
        <el-button type="primary" class="dialog-submit" :loading="saving" @click="submit">
          {{ editingId ? '保存修改' : '发布' }}
        </el-button>
      </template>
    </el-dialog>

    <Teleport to="body">
      <transition name="preview">
        <div v-if="preview.open" class="photo-viewer" @click.self="closePreview">
          <figure class="photo-card" role="dialog" aria-modal="true" aria-label="说说配图预览">
            <header class="photo-head">
              <span class="photo-kicker">MOMENT · 说说</span>
              <span class="photo-head-rule" aria-hidden="true"></span>
              <time class="photo-date">{{ preview.date }}</time>
              <span v-if="preview.images.length > 1" class="photo-count">{{ preview.index + 1 }} / {{ preview.images.length }}</span>
              <button type="button" class="photo-close" aria-label="关闭预览" @click="closePreview">
                <svg viewBox="0 0 16 16" aria-hidden="true">
                  <path d="M3.5 3.5 L12.5 12.5 M12.5 3.5 L3.5 12.5" fill="none"
                    stroke="currentColor" stroke-width="1.5" stroke-linecap="round" />
                </svg>
              </button>
            </header>
            <div class="photo-stage">
              <button v-if="preview.images.length > 1" type="button" class="photo-nav is-prev"
                aria-label="上一张" @click="stepPreview(-1)">
                <svg viewBox="0 0 16 16" aria-hidden="true">
                  <path d="M10 3 L5 8 L10 13" fill="none"
                    stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" />
                </svg>
              </button>
              <transition name="photo-swap" mode="out-in">
                <img :key="preview.images[preview.index]" class="photo-img"
                  :src="preview.images[preview.index]" alt="" />
              </transition>
              <button v-if="preview.images.length > 1" type="button" class="photo-nav is-next"
                aria-label="下一张" @click="stepPreview(1)">
                <svg viewBox="0 0 16 16" aria-hidden="true">
                  <path d="M6 3 L11 8 L6 13" fill="none"
                    stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" />
                </svg>
              </button>
            </div>
            <footer v-if="preview.text || preview.images.length > 1" class="photo-foot">
              <p v-if="preview.text" class="photo-caption">{{ preview.text }}</p>
              <span class="photo-tip">
                <template v-if="preview.images.length > 1"><kbd>←</kbd><kbd>→</kbd> 切换<i>·</i></template>
                <kbd>Esc</kbd> 关闭
              </span>
            </footer>
          </figure>
        </div>
      </transition>
    </Teleport>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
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

// 触屏设备点按后无鼠标移出事件，tooltip 会一直悬挂，直接禁用
const canHover = !(window.matchMedia?.('(hover: none)').matches ?? false)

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
const dialogDate = ref('')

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
    dialogDate.value = formatDate(moment.createdAt)
  } else {
    resetDraft()
    dialogDate.value = dayjs().format('YYYY.MM.DD')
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

const preview = ref({ open: false, images: [], index: 0, date: '', text: '' })

const openPreview = (moment, index) => {
  preview.value = {
    open: true,
    images: moment.images,
    index,
    date: formatDate(moment.createdAt),
    text: moment.content
  }
}

const closePreview = () => {
  preview.value = { ...preview.value, open: false }
}

const stepPreview = (dir) => {
  if (!preview.value.open) return
  const len = preview.value.images.length
  preview.value = { ...preview.value, index: (preview.value.index + dir + len) % len }
}

const onPreviewKey = (event) => {
  if (!preview.value.open) return
  const key = event.key
  if (key === 'Escape') closePreview()
  else if (key === 'ArrowLeft') stepPreview(-1)
  else if (key === 'ArrowRight') stepPreview(1)
}

watch(() => preview.value.open, (open) => {
  document.body.style.overflow = open ? 'hidden' : ''
})

onMounted(() => {
  fetchPage(1, false)
  window.addEventListener('keydown', onPreviewKey)
})

onBeforeUnmount(() => {
  window.removeEventListener('keydown', onPreviewKey)
  document.body.style.overflow = ''
})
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
  display: block;
  width: 100%;
  aspect-ratio: 1 / 1;
  padding: 0;
  border: 1px solid var(--xq-line);
  border-radius: 8px;
  overflow: hidden;
  background: var(--xq-paper);
  cursor: zoom-in;
}

.moment-image img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.45s cubic-bezier(0.2, 0.6, 0.3, 1);
}

.moment-image:hover img {
  transform: scale(1.045);
}

.moment-image:focus-visible {
  outline: 2px solid var(--xq-primary);
  outline-offset: 2px;
}

.moment-images.is-single .moment-image {
  aspect-ratio: 4 / 3;
}

/* ---------- 配图卡片式预览 ---------- */
.photo-viewer {
  position: fixed;
  inset: 0;
  z-index: 3000;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background: rgba(10, 16, 12, 0.66);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  overscroll-behavior: contain;
}

.photo-card {
  position: relative;
  margin: 0;
  display: flex;
  flex-direction: column;
  width: min(940px, calc(100vw - 48px));
  max-height: calc(100vh - 48px);
  border: 1px solid color-mix(in srgb, var(--xq-line) 75%, transparent);
  border-radius: 18px;
  background: var(--xq-sheet);
  box-shadow: 0 34px 90px -20px rgba(8, 14, 10, 0.55), 0 10px 28px rgba(8, 14, 10, 0.22);
  overflow: hidden;
}

.photo-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  z-index: 1;
  background: linear-gradient(90deg, var(--xq-amber), var(--xq-primary) 55%, transparent 94%);
  opacity: 0.75;
}

.photo-head {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 13px 14px 11px 20px;
  border-bottom: 1px solid var(--xq-line);
}

.photo-kicker {
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.22em;
  color: var(--xq-amber);
  white-space: nowrap;
}

.photo-head-rule {
  flex: 1;
  height: 1px;
  background: var(--xq-line);
}

.photo-date {
  font-family: var(--xq-mono);
  font-size: 11px;
  letter-spacing: 0.08em;
  color: var(--xq-ink-muted);
  white-space: nowrap;
}

.photo-count {
  padding: 3px 9px;
  border: 1px solid var(--xq-line);
  border-radius: 999px;
  font-family: var(--xq-mono);
  font-size: 10.5px;
  letter-spacing: 0.08em;
  color: var(--xq-ink-muted);
  white-space: nowrap;
}

.photo-close {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border: 1px solid transparent;
  border-radius: 50%;
  background: none;
  color: var(--xq-ink-muted);
  cursor: pointer;
  transition: color 0.2s ease, background 0.2s ease, border-color 0.2s ease;
}

.photo-close svg {
  width: 13px;
  height: 13px;
}

.photo-close:hover {
  color: var(--xq-primary);
  background: color-mix(in srgb, var(--xq-primary) 9%, transparent);
  border-color: var(--xq-line);
}

.photo-stage {
  position: relative;
  flex: 1 1 auto;
  min-height: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 18px 62px;
  background: var(--xq-paper);
}

.photo-img {
  display: block;
  max-width: 100%;
  max-height: min(60vh, calc(100vh - 230px), 620px);
  border: 1px solid var(--xq-line);
  border-radius: 10px;
  background: var(--xq-sheet);
  box-shadow: 0 18px 44px -16px rgba(14, 22, 17, 0.35);
}

.photo-nav {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  display: flex;
  align-items: center;
  justify-content: center;
  width: 38px;
  height: 38px;
  border: 1px solid var(--xq-line);
  border-radius: 50%;
  background: var(--xq-sheet);
  color: var(--xq-ink-soft);
  cursor: pointer;
  box-shadow: 0 6px 16px rgba(14, 22, 17, 0.14);
  transition: color 0.2s ease, border-color 0.2s ease, transform 0.2s ease;
}

.photo-nav svg {
  width: 14px;
  height: 14px;
}

.photo-nav.is-prev {
  left: 12px;
}

.photo-nav.is-next {
  right: 12px;
}

.photo-nav:hover {
  color: var(--xq-primary);
  border-color: color-mix(in srgb, var(--xq-primary) 45%, var(--xq-line));
  transform: translateY(-50%) scale(1.06);
}

.photo-foot {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 11px 20px 13px;
  border-top: 1px solid var(--xq-line);
}

.photo-caption {
  flex: 1;
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  font-size: 12.5px;
  line-height: 1.7;
  color: var(--xq-ink-muted);
  word-break: break-word;
}

.photo-tip {
  margin-left: auto;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 10.5px;
  color: var(--xq-ink-muted);
  white-space: nowrap;
}

.photo-tip kbd {
  font-family: var(--xq-mono);
  font-size: 10px;
  padding: 1px 6px;
  border: 1px solid var(--xq-line-strong);
  border-bottom-width: 2px;
  border-radius: 5px;
  background: var(--xq-sheet);
}

.photo-tip i {
  margin: 0 2px;
  font-style: normal;
  opacity: 0.55;
}

.preview-enter-active,
.preview-leave-active {
  transition: opacity 0.26s ease;
}

.preview-enter-active .photo-card,
.preview-leave-active .photo-card {
  transition: transform 0.3s cubic-bezier(0.2, 0.65, 0.3, 1), opacity 0.26s ease;
}

.preview-enter-from,
.preview-leave-to {
  opacity: 0;
}

.preview-enter-from .photo-card,
.preview-leave-to .photo-card {
  transform: translateY(16px) scale(0.965);
  opacity: 0;
}

.photo-swap-enter-active,
.photo-swap-leave-active {
  transition: opacity 0.16s ease;
}

.photo-swap-enter-from,
.photo-swap-leave-to {
  opacity: 0;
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
  color: #fffdf7;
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
/* el-dialog 是 Teleport 根：作用域属性挂不到弹窗根元素，
   弹窗根与内部 EP 结构必须用 :global 锚定 */
:global(.moment-dialog) {
  --el-dialog-width: min(600px, calc(100vw - 40px));
  --el-dialog-padding-primary: 0;
  border-radius: 18px;
  border: 1px solid color-mix(in srgb, var(--xq-line) 75%, transparent);
  background: var(--xq-sheet);
  overflow: hidden;
  box-shadow: 0 26px 70px -18px rgba(14, 22, 17, 0.4), 0 6px 20px rgba(14, 22, 17, 0.12);
}

:global(.moment-dialog::before) {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, var(--xq-amber), var(--xq-primary) 55%, transparent 94%);
  opacity: 0.75;
}

:global(.moment-dialog .el-dialog__header) {
  padding: 24px 58px 0 26px;
  margin-right: 0;
}

:global(.moment-dialog .el-dialog__headerbtn) {
  top: 16px;
  right: 16px;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  transition: background 0.18s ease;
}

:global(.moment-dialog .el-dialog__headerbtn:hover) {
  background: color-mix(in srgb, var(--xq-primary) 10%, transparent);
}

:global(.moment-dialog .el-dialog__headerbtn .el-dialog__close) {
  color: var(--xq-ink-muted);
  font-size: 15px;
  transition: color 0.18s ease;
}

:global(.moment-dialog .el-dialog__headerbtn:hover .el-dialog__close) {
  color: var(--xq-primary);
}

:global(.moment-dialog .el-dialog__body) {
  padding: 16px 26px 2px;
}

:global(.moment-dialog .el-dialog__footer) {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  margin-top: 18px;
  padding: 15px 26px 20px;
  border-top: 1px solid var(--xq-line);
}

.dialog-head {
  display: flex;
  flex-direction: column;
}

.dialog-head-row {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.dialog-kicker {
  white-space: nowrap;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.26em;
  color: var(--xq-amber);
}

.dialog-head-rule {
  flex: 1;
  height: 1px;
  background: var(--xq-line);
  transform: translateY(-3px);
}

.dialog-date {
  white-space: nowrap;
  font-family: var(--xq-mono);
  font-size: 10.5px;
  letter-spacing: 0.16em;
  color: var(--xq-ink-muted);
}

.dialog-title {
  margin-top: 6px;
  font-family: var(--xq-serif);
  font-size: 22px;
  font-weight: 700;
  line-height: 1.2;
  color: var(--xq-ink);
}

.dialog-swash {
  display: block;
  width: 78px;
  height: 5px;
  margin-top: 7px;
  color: var(--xq-amber);
  opacity: 0.85;
}

/* 信纸书写区：横格线 + 聚焦光圈 */
.writing-sheet {
  --xq-rule-line: color-mix(in srgb, var(--xq-line) 60%, transparent);
  position: relative;
  border: 1px solid var(--xq-line);
  border-radius: 14px;
  background: var(--xq-paper);
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}

.writing-sheet:focus-within {
  border-color: color-mix(in srgb, var(--xq-primary) 50%, var(--xq-line));
  box-shadow: 0 0 0 4px color-mix(in srgb, var(--xq-primary) 9%, transparent);
}

.composer :deep(.el-textarea__inner) {
  padding: 16px 20px 32px;
  font-family: inherit;
  font-size: 15px;
  line-height: 28px;
  color: var(--xq-ink-soft);
  background: transparent;
  background-image: repeating-linear-gradient(to bottom, transparent 0 27px, var(--xq-rule-line) 27px 28px);
  background-position: 0 16px;
  border: none;
  border-radius: 14px;
  box-shadow: none;
  resize: none;
}

.composer :deep(.el-textarea__inner:hover),
.composer :deep(.el-textarea__inner:focus) {
  box-shadow: none;
}

.composer :deep(.el-textarea__inner::placeholder) {
  font-family: var(--xq-serif);
  letter-spacing: 0.05em;
  color: var(--xq-ink-muted);
  opacity: 0.7;
}

.composer :deep(.el-input__count) {
  right: 12px;
  bottom: 8px;
  padding: 1px 7px;
  border-radius: 999px;
  background: var(--xq-paper);
  font-family: var(--xq-mono);
  font-size: 10px;
  letter-spacing: 0.08em;
  color: var(--xq-ink-muted);
  line-height: 1.6;
}

.draft-section {
  margin-top: 16px;
}

.draft-head {
  display: flex;
  align-items: baseline;
  gap: 10px;
  margin-bottom: 10px;
}

.draft-label {
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.22em;
  color: var(--xq-ink-muted);
}

.draft-rule {
  flex: 1;
  height: 1px;
  background: var(--xq-line);
  transform: translateY(-3px);
}

.draft-count {
  font-family: var(--xq-mono);
  font-size: 10.5px;
  letter-spacing: 0.1em;
  color: var(--xq-ink-muted);
  opacity: 0.8;
}

.draft-images {
  display: flex;
  flex-wrap: wrap;
  gap: 9px;
}

.draft-img {
  position: relative;
  width: 72px;
  height: 72px;
  border-radius: 10px;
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
  width: 17px;
  height: 17px;
  border: none;
  border-radius: 50%;
  background: rgba(14, 22, 17, 0.62);
  color: #fffdf7;
  font-size: 11px;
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
  width: 72px;
  height: 72px;
  border: 1px dashed var(--xq-line-strong);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 17px;
  color: var(--xq-ink-muted);
  cursor: pointer;
  transition: color 0.18s, border-color 0.18s, background 0.18s;
}

.draft-add:hover {
  color: var(--xq-primary);
  border-color: color-mix(in srgb, var(--xq-primary) 55%, var(--xq-line-strong));
  background: color-mix(in srgb, var(--xq-primary) 5%, transparent);
}

.draft-add .el-icon {
  transition: transform 0.22s ease;
}

.draft-add:not(.is-uploading):hover .el-icon {
  transform: rotate(90deg);
}

.draft-add.is-uploading {
  cursor: wait;
}

.composer-hint {
  margin-right: auto;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 11px;
  color: var(--xq-ink-muted);
  opacity: 0.85;
}

.composer-hint kbd {
  font-family: var(--xq-mono);
  font-size: 10px;
  letter-spacing: 0.04em;
  padding: 2px 6px;
  border: 1px solid var(--xq-line-strong);
  border-bottom-width: 2px;
  border-radius: 5px;
  background: var(--xq-sheet);
  color: var(--xq-ink-soft);
}

.composer-hint i {
  font-style: normal;
  opacity: 0.6;
}

.composer-hint em {
  font-style: normal;
  margin-left: 2px;
  letter-spacing: 0.06em;
}

.dialog-cancel {
  color: var(--xq-ink-muted);
  letter-spacing: 0.06em;
}

.dialog-cancel:hover {
  color: var(--xq-ink);
  background: color-mix(in srgb, var(--xq-primary) 8%, transparent);
}

.dialog-submit {
  height: 38px;
  padding: 0 26px;
  border-radius: 999px;
  font-weight: 600;
  letter-spacing: 0.12em;
  box-shadow: 0 8px 18px -6px color-mix(in srgb, var(--xq-primary) 45%, transparent);
}

:global(.moment-modal) {
  backdrop-filter: blur(4px);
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

  .photo-viewer {
    padding: 12px;
  }

  .photo-card {
    width: calc(100vw - 24px);
    max-height: calc(100vh - 24px);
    border-radius: 14px;
  }

  .photo-head {
    gap: 8px;
    padding: 11px 10px 10px 14px;
  }

  .photo-kicker {
    font-size: 9px;
    letter-spacing: 0.16em;
  }

  .photo-stage {
    padding: 12px 46px;
  }

  .photo-img {
    max-height: min(56vh, calc(100vh - 210px));
    border-radius: 8px;
  }

  .photo-nav {
    width: 32px;
    height: 32px;
  }

  .photo-nav.is-prev {
    left: 7px;
  }

  .photo-nav.is-next {
    right: 7px;
  }

  .photo-foot {
    padding: 10px 14px 12px;
  }

  .photo-tip {
    display: none;
  }
}

@media (max-width: 560px) {
  :global(.moment-dialog .el-dialog__header) {
    padding: 20px 54px 0 20px;
  }

  :global(.moment-dialog .el-dialog__body) {
    padding: 14px 20px 0;
  }

  :global(.moment-dialog .el-dialog__footer) {
    margin-top: 14px;
    padding: 13px 20px 16px;
  }

  .dialog-title {
    font-size: 20px;
  }

  .composer-hint {
    display: none;
  }

  .draft-img,
  .draft-add {
    width: 64px;
    height: 64px;
  }
}
</style>
