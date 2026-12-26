<template>
  <div class="edit-page" v-loading="loading || saving" :element-loading-text="saving ? '正在保存' : '正在加载'">
    <header class="ws-top">
      <el-button text class="back-btn" @click="$router.push('/admin/articles')">← 返回列表</el-button>
      <div class="ws-doc">
        <el-tag size="small" effect="plain" :type="articleStatus === 1 ? 'success' : 'info'">
          {{ articleStatus === 1 ? '已发布' : '草稿' }}
        </el-tag>
        <span class="ws-doc-name">{{ form.title || '未命名文章' }}</span>
        <el-tag v-if="isDirty" size="small" type="warning" effect="plain">未保存</el-tag>
      </div>
      <el-button class="focus-mode" :type="focused ? 'primary' : 'default'" @click="focused = !focused">
        {{ focused ? '退出专注' : '专注写作' }}
      </el-button>
      <el-button class="settings-toggle" @click="settingsOpen = !settingsOpen">
        {{ settingsOpen ? '收起设置' : '发布设置' }}
      </el-button>
      <el-button class="mobile-settings" @click="showSettings = !showSettings">
        {{ showSettings ? '继续写作' : '发布设置' }}
      </el-button>
    </header>

    <div class="ws-body" :class="{ focused, configuring: showSettings, 'settings-closed': !settingsOpen }">
      <aside class="ws-pane ws-toc">
        <div class="pane-head">目录<span class="pane-count">{{ toc.length }}</span></div>
        <div class="toc-scroll">
          <div v-if="!toc.length" class="toc-empty">
            为文内增加标题（# / ## / ###），这里将生成目录
          </div>
          <button v-for="h in toc" :key="h.id" type="button" class="toc-item"
            :class="{ active: activeTocId === h.id }"
            :style="{ paddingLeft: `${14 + (Math.min(h.level, 4) - 1) * 12}px` }"
            @click="jumpTo(h)">
            {{ h.text }}
          </button>
        </div>
      </aside>

      <section class="ws-pane ws-main">
        <div class="ws-title-row">
          <el-input v-model="form.title" class="title-input" maxlength="200" placeholder="请输入文章标题" />
        </div>
        <div class="ws-toolbar">
          <div class="mode-hint">输入 # 加空格创建标题 · 支持粘贴或上传图片</div>
          <div class="mode-switch">
            <button type="button" class="mode-btn" :class="{ active: mode === 'edit' }" @click="mode = 'edit'">编辑</button>
            <button type="button" class="mode-btn" :class="{ active: mode === 'preview' }"
              @click="mode = 'preview'">预览</button>
          </div>
        </div>

        <div v-show="mode === 'edit'" class="ws-editor">
          <img v-if="form.coverUrl" class="editor-cover" :src="form.coverUrl" alt="封面" />
          <div ref="vditorBox" class="vditor-host"></div>
        </div>
        <div v-show="mode === 'preview'" ref="previewBox" class="ws-preview markdown-body"
          @scroll.passive="onPreviewScroll">
          <img v-if="form.coverUrl" class="preview-cover" :src="form.coverUrl" alt="封面" />
          <div v-if="!form.content.trim()" class="preview-empty">暂无内容，切换回编辑模式开始写作</div>
          <div v-else v-html="previewHtml"></div>
        </div>
      </section>

      <aside class="ws-pane ws-side">
        <div class="pane-head">发布设置</div>
        <el-scrollbar class="side-scroll">
          <div class="side-inner">
            <div class="side-field">
              <label class="side-label">分类 <i>*</i></label>
              <el-select v-model="form.categoryId" placeholder="选择分类" style="width: 100%">
                <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
              </el-select>
            </div>
            <div class="side-field">
              <label class="side-label">标签</label>
              <el-select v-model="form.tagIds" multiple placeholder="选择标签" style="width: 100%">
                <el-option v-for="tag in tags" :key="tag.id" :label="tag.name" :value="tag.id" />
              </el-select>
            </div>
            <div class="side-field side-inline">
              <label class="side-label">置顶文章</label>
              <el-switch v-model="form.isTopBool" />
            </div>
            <div class="side-field">
              <label class="side-label">摘要</label>
              <el-input v-model="form.summary" type="textarea" :rows="3" maxlength="500" show-word-limit
                placeholder="展示在文章列表中，留空则由正文自动截取" />
            </div>
            <div class="side-field">
              <label class="side-label">封面图</label>
              <div v-if="form.coverUrl" class="cover-preview">
                <img :src="form.coverUrl" />
                <el-button size="small" class="cover-remove" @click="form.coverUrl = ''">移除</el-button>
              </div>
              <el-upload :show-file-list="false" :http-request="handleUpload" accept="image/*">
                <el-button size="small" :loading="uploading">{{ form.coverUrl ? '更换封面' : '上传封面' }}</el-button>
              </el-upload>
            </div>
          </div>
        </el-scrollbar>
      </aside>
    </div>

    <footer class="ws-foot">
      <div class="foot-info">
        <span>{{ wordCount }} 字</span>
        <span class="foot-sep">·</span>
        <span>约 {{ readingMinutes }} 分钟阅读</span>
        <span class="foot-sep">·</span>
        <span class="foot-tip">Ctrl / ⌘ + S 保存</span>
      </div>
      <div class="foot-actions">
        <el-button :loading="saving" @click="save(articleStatus)">{{ articleStatus === 1 ? '保存修改' : '保存草稿' }}</el-button>
        <el-button v-if="articleStatus !== 1" type="primary" :loading="saving" @click="save(1)">发布文章</el-button>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { onBeforeRouteLeave, useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import Vditor from 'vditor'
import 'vditor/dist/index.css'
import {
  adminCreateArticleApi,
  adminGetArticleApi,
  adminGetCategoriesApi,
  adminGetTagsApi,
  adminUpdateArticleApi,
  uploadFileApi
} from '../../api'
import { renderMarkdown } from '../../utils/markdown'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const saving = ref(false)
const uploading = ref(false)
const focused = ref(false)
const settingsOpen = ref(true)
const showSettings = ref(false)
const mode = ref('edit')
const categories = ref([])
const tags = ref([])
const articleStatus = ref(0)
const activeTocId = ref('')
const vditorBox = ref(null)
const previewBox = ref(null)
let vditor = null

const form = reactive({
  title: '',
  summary: '',
  content: '',
  coverUrl: '',
  categoryId: null,
  tagIds: [],
  isTopBool: false
})

const snapshot = () => JSON.stringify({ ...form, tagIds: [...form.tagIds] })
const initialSnapshot = ref(snapshot())
const isDirty = computed(() => snapshot() !== initialSnapshot.value)

onBeforeRouteLeave(async () => {
  if (!isDirty.value) return true
  try {
    await ElMessageBox.confirm('当前修改尚未保存，离开后本次改动将丢失。', '有未保存的修改', {
      confirmButtonText: '放弃修改并离开',
      cancelButtonText: '留在此页',
      type: 'warning'
    })
    return true
  } catch {
    return false
  }
})

const handleBeforeUnload = (e) => {
  if (!isDirty.value) return
  e.preventDefault()
  e.returnValue = ''
}

const articleId = computed(() => route.params.id || null)
const rendered = computed(() => renderMarkdown(form.content))
const previewHtml = computed(() => rendered.value.html)
const toc = computed(() => rendered.value.headings)
const wordCount = computed(() => (form.content || '').replace(/\s+/g, '').length)
const readingMinutes = computed(() => Math.max(1, Math.ceil(wordCount.value / 400)))

const vditorToolbar = [
  'headings', 'bold', 'italic', 'strike', '|',
  'line', 'quote', 'list', 'ordered-list', 'check', 'code', 'inline-code',
  'link', 'table', 'upload', '|', 'undo', 'redo'
]

const handleVditorUpload = async (files) => {
  const lines = []
  const failed = []
  for (const file of files) {
    try {
      const record = await uploadFileApi(file, 'article')
      const alt = (file.name || '图片').replace(/\.[^.]+$/, '')
      lines.push(`![${alt}](${record.url})`)
    } catch {
      failed.push(file.name)
    }
  }
  if (lines.length) {
    vditor?.insertValue(`\n${lines.join('\n')}\n`, true)
    form.content = vditor?.getValue() ?? form.content
    ElMessage.success('图片已插入正文')
  }
  if (failed.length) ElMessage.error(`上传失败：${failed.join('、')}`)
  // Vditor 4.x 的 handler 返回字符串只会弹出提示，插入需由这里完成
  return null
}

const initVditor = () => {
  if (vditor || !vditorBox.value) return
  vditor = new Vditor(vditorBox.value, {
    mode: 'ir',
    lang: 'zh_CN',
    cdn: `${import.meta.env.BASE_URL}vditor`,
    height: '100%',
    value: form.content,
    placeholder: '开始写作… 输入 # 加空格即生成标题',
    cache: { enable: false },
    counter: { enable: false },
    outline: { enable: false },
    toolbarConfig: { pin: true },
    toolbar: vditorToolbar,
    upload: { accept: 'image/*', multiple: true, handler: handleVditorUpload },
    input: (value) => {
      form.content = value
    }
  })
}

const jumpTo = async (h) => {
  mode.value = 'preview'
  activeTocId.value = h.id
  await nextTick()
  const box = previewBox.value
  const target = box?.querySelector(`#${h.id}`)
  if (!box || !target) return
  const offset = target.getBoundingClientRect().top - box.getBoundingClientRect().top
  box.scrollTo({ top: box.scrollTop + offset - 12, behavior: 'smooth' })
}

const onPreviewScroll = () => {
  const box = previewBox.value
  if (!box) return
  const boxTop = box.getBoundingClientRect().top
  let current = ''
  box.querySelectorAll('h1,h2,h3,h4,h5,h6').forEach((el) => {
    if (el.id && el.getBoundingClientRect().top - boxTop <= 64) current = el.id
  })
  // 滚动到底时高亮最后一节
  if (box.scrollTop + box.clientHeight >= box.scrollHeight - 4) {
    const marked = box.querySelectorAll('h1[id],h2[id],h3[id],h4[id],h5[id],h6[id]')
    if (marked.length) current = marked[marked.length - 1].id
  }
  activeTocId.value = current
}

const loadArticle = async () => {
  if (!articleId.value) return
  loading.value = true
  try {
    const data = await adminGetArticleApi(articleId.value)
    const a = data.article
    form.title = a.title
    form.summary = a.summary || ''
    form.content = a.content || ''
    form.coverUrl = a.coverUrl || ''
    form.categoryId = a.categoryId
    form.tagIds = data.tagIds || []
    form.isTopBool = a.isTop === 1
    articleStatus.value = a.status ?? 0
    initialSnapshot.value = snapshot()
  } finally {
    loading.value = false
  }
}

const handleUpload = async ({ file }) => {
  uploading.value = true
  try {
    const record = await uploadFileApi(file, 'article')
    form.coverUrl = record.url
    ElMessage.success('上传成功')
  } finally {
    uploading.value = false
  }
}

const save = async (status) => {
  if (saving.value) return
  if (!form.title.trim()) {
    ElMessage.warning('请填写标题')
    return
  }
  if (!form.categoryId) {
    focused.value = false
    settingsOpen.value = true
    showSettings.value = true
    ElMessage.warning('请选择分类')
    return
  }
  if (!form.content.trim()) {
    ElMessage.warning('请填写正文')
    return
  }
  saving.value = true
  try {
    const payload = {
      title: form.title,
      summary: form.summary || null,
      content: form.content,
      coverUrl: form.coverUrl || null,
      categoryId: form.categoryId,
      status,
      isTop: form.isTopBool ? 1 : 0,
      tagIds: form.tagIds
    }
    let savedId = articleId.value
    if (savedId) {
      await adminUpdateArticleApi(articleId.value, payload)
    } else {
      savedId = await adminCreateArticleApi(payload)
    }
    initialSnapshot.value = snapshot()
    articleStatus.value = status
    ElMessage.success(status === 1 ? '文章已保存并发布' : '草稿已保存')
    if (!articleId.value && savedId) router.replace(`/admin/articles/edit/${savedId}`)
  } finally {
    saving.value = false
  }
}

const onKeydown = (e) => {
  if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 's') {
    e.preventDefault()
    save(articleStatus.value)
  }
}

onMounted(async () => {
  window.addEventListener('beforeunload', handleBeforeUnload)
  window.addEventListener('keydown', onKeydown)
  const [catList, tagList] = await Promise.all([adminGetCategoriesApi(), adminGetTagsApi()])
  categories.value = catList
  tags.value = tagList
  await loadArticle()
  initVditor()
})

onBeforeUnmount(() => {
  window.removeEventListener('beforeunload', handleBeforeUnload)
  window.removeEventListener('keydown', onKeydown)
  vditor?.destroy()
  vditor = null
})
</script>

<style scoped>
.edit-page {
  height: 100%;
  min-height: 460px;
  box-shadow: var(--elevation);
  display: flex;
  flex-direction: column;
  background: var(--xq-sheet);
  border: 1px solid var(--xq-line);
  border-radius: 19px;
  overflow: hidden;
}

.ws-top {
  flex: none;
  display: flex;
  align-items: center;
  gap: 16px;
  height: 52px;
  padding: 0 18px;
  border-bottom: 1px solid var(--xq-line);
}

.back-btn {
  padding: 0;
  flex: none;
}

.ws-doc {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
  font-size: 13px;
  color: var(--xq-ink-muted);
}

.ws-doc-name {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.ws-body {
  flex: 1;
  min-height: 0;
  display: grid;
  grid-template-columns: 230px minmax(0, 1fr) 300px;
}

.ws-pane {
  min-height: 0;
  display: flex;
  flex-direction: column;
}

.pane-head {
  flex: none;
  display: flex;
  align-items: baseline;
  gap: 8px;
  padding: 14px 16px 10px;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.14em;
  color: var(--xq-ink-muted);
}

.pane-count {
  font-weight: 400;
  letter-spacing: 0;
}

/* ---------- 左：目录 ---------- */
.ws-toc {
  border-right: 1px solid var(--xq-line);
  background: #fbf8ee;
}

.toc-scroll {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 0 8px 16px;
}

.toc-empty {
  padding: 18px 12px;
  font-size: 12.5px;
  line-height: 1.8;
  color: var(--xq-ink-muted);
}

.toc-item {
  display: block;
  width: 100%;
  padding: 6px 10px;
  border: none;
  border-left: 2px solid transparent;
  border-radius: 0 4px 4px 0;
  background: none;
  text-align: left;
  font-size: 13px;
  line-height: 1.5;
  color: var(--xq-ink-soft);
  cursor: pointer;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.toc-item:hover {
  background: rgba(20, 83, 45, 0.06);
  color: var(--xq-primary);
}

.toc-item.active {
  border-left-color: var(--xq-primary);
  background: rgba(20, 83, 45, 0.08);
  color: var(--xq-primary);
  font-weight: 600;
}

/* ---------- 中：编辑区 ---------- */
.ws-main {
  background: var(--xq-sheet);
}

.ws-title-row {
  flex: none;
  padding: 20px 28px 8px;
}

.title-input :deep(.el-input__wrapper) {
  box-shadow: none;
  background: transparent;
  padding: 0;
}

.title-input :deep(.el-input__inner) {
  height: 46px;
  font-family: var(--xq-serif);
  font-size: 28px;
  font-weight: 700;
  color: var(--xq-ink);
}

.title-input :deep(.el-input__inner::placeholder) {
  color: #b9b0a0;
  font-weight: 500;
}

.ws-toolbar {
  flex: none;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 6px 28px 10px;
  border-bottom: 1px solid var(--xq-line);
}

.mode-hint {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 12px;
  color: var(--xq-ink-muted);
}

.preview-cover {
  display: block;
  width: 100%;
  max-height: 300px;
  object-fit: cover;
  border-radius: 8px;
  margin-bottom: 24px;
}

.mode-switch {
  flex: none;
  display: flex;
  border: 1px solid var(--xq-line);
  border-radius: 6px;
  overflow: hidden;
}

.mode-btn {
  padding: 4px 14px;
  border: none;
  background: transparent;
  font-size: 12.5px;
  color: var(--xq-ink-muted);
  cursor: pointer;
}

.mode-btn.active {
  background: var(--xq-primary);
  color: #fffdf7;
}

.ws-editor {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.editor-cover {
  flex: none;
  display: block;
  width: calc(100% - 56px);
  max-height: 150px;
  object-fit: cover;
  border-radius: 6px;
  margin: 12px 28px 0;
}

.vditor-host {
  flex: 1;
  min-height: 0;
}

.vditor-host :deep(.vditor) {
  height: 100%;
  border: none;
  border-radius: 0;
  background: var(--xq-sheet);
}

.vditor-host :deep(.vditor-toolbar) {
  padding-left: 22px;
  background: var(--xq-sheet);
}

.vditor-host :deep(.vditor-ir .vditor-reset) {
  padding: 18px 28px 48px;
  font-size: 15px;
  line-height: 1.8;
  color: var(--xq-ink-soft);
  background: var(--xq-sheet);
}

.ws-preview {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 20px 32px 48px;
  position: relative;
}

.preview-empty {
  padding-top: 64px;
  text-align: center;
  font-size: 14px;
  color: var(--xq-ink-muted);
}

/* ---------- 右：发布设置 ---------- */
.ws-side {
  border-left: 1px solid var(--xq-line);
  background: #fbf8ee;
}

.side-scroll {
  flex: 1;
  min-height: 0;
}

.side-inner {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 4px 16px 24px;
}

.side-field {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.side-inline {
  flex-direction: row;
  align-items: center;
  justify-content: space-between;
}

.side-label {
  font-size: 12.5px;
  font-weight: 600;
  letter-spacing: 0.04em;
  color: var(--xq-ink-muted);
}

.side-label i {
  font-style: normal;
  color: var(--xq-amber);
}

.cover-preview {
  position: relative;
  width: fit-content;
}

.cover-preview img {
  display: block;
  width: 140px;
  height: 79px;
  object-fit: cover;
  border: 1px solid var(--xq-line);
  border-radius: 6px;
}

.cover-remove {
  position: absolute;
  top: 5px;
  right: 5px;
  opacity: 0.9;
}

/* ---------- 底栏 ---------- */
.ws-foot {
  flex: none;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 20px;
  border-top: 1px solid var(--xq-line);
}

.foot-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--xq-ink-muted);
  font-variant-numeric: tabular-nums;
}

.foot-sep {
  opacity: 0.5;
}

.foot-tip {
  font-size: 12px;
  opacity: 0.8;
}

.foot-actions {
  display: flex;
  gap: 10px;
}

@media (max-width: 1240px) {
  .ws-body {
    grid-template-columns: 200px minmax(0, 1fr) 270px;
  }
}

@media (max-width: 1080px) {
  .ws-body {
    grid-template-columns: minmax(0, 1fr) 270px;
  }

  .ws-toc {
    display: none;
  }
}
.focus-mode { margin-left: auto; }
.mobile-settings.el-button { display: none; }
.ws-top, .ws-foot { background: #f8faff; }
.ws-side, .ws-toc { background: #fbfcff; }
.ws-body.focused { grid-template-columns: minmax(0,1fr); }
.focused .ws-toc, .focused .ws-side { display: none; }
.ws-body.settings-closed { grid-template-columns: 230px minmax(0, 1fr); }
.settings-closed .ws-side { display: none; }
.focused .ws-side, .focused .ws-toc { display: none; }
.ws-body.focused.settings-closed { grid-template-columns: minmax(0,1fr); }
.title-input :deep(.el-input__inner::placeholder) { color: #a7b4ca; }
.toc-item:hover, .toc-item.active { background: #eaf0ff; }
.vditor-host :deep(.vditor-ir .vditor-reset) { max-width: 900px; margin: 0 auto; font-size: 16px; line-height: 1.9; }
@media (max-width: 1240px) { .ws-body.settings-closed { grid-template-columns: 200px minmax(0,1fr); } }
@media (max-width: 1080px) { .ws-body.settings-closed { grid-template-columns: minmax(0,1fr); } }
@media (max-width: 760px) {
  .ws-top, .ws-foot { gap: 6px; padding: 8px; }
  .ws-body { grid-template-columns: minmax(0,1fr); }
  .ws-side, .ws-doc-name, .focus-mode, .settings-toggle, .mode-hint, .foot-tip, .foot-sep, .configuring .ws-main { display: none; }
  .mobile-settings.el-button { display: flex; margin-left: auto; }
  .configuring .ws-side { display: flex; }
  .foot-info { flex-direction: column; align-items: flex-start; gap: 2px; font-size: 11px; }
  .foot-actions { gap: 4px; }
  .foot-actions .el-button { margin: 0; padding: 7px; }
}
</style>
