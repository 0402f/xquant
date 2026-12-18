<template>
  <div class="detail-page">
    <div class="detail-wrap" :class="{ 'has-toc': toc.length }">
      <div class="detail-topbar">
        <el-button text class="back-btn" @click="$router.push('/blog')">← 返回博客</el-button>
      </div>
      <div class="article-col">
      <div v-if="loading" class="sheet">
        <el-skeleton :rows="8" animated />
      </div>
      <template v-else-if="article">
        <article class="sheet article-paper">
          <header class="article-head">
            <div class="article-kicker">
              <span class="kicker-issue">RIDGE · {{ issueLabel }}</span>
              <span v-if="article.isTop === 1" class="pin">置顶</span>
              <span v-for="tag in tags" :key="tag.id" class="kicker-tag">#{{ tag.name }}</span>
            </div>
            <h1 class="article-title">{{ article.title }}</h1>
            <div class="article-meta">
              <span>{{ formatDate(article.publishedAt || article.createdAt) }}</span>
              <span class="dot">·</span>
              <span class="views"><el-icon><View /></el-icon>{{ article.viewCount }} 次阅读</span>
            </div>
          </header>
          <img v-if="article.coverUrl" class="article-cover" :src="article.coverUrl" alt="封面" />
          <details v-if="toc.length" class="toc-mobile">
            <summary>目录 · {{ toc.length }} 节</summary>
            <nav class="toc-mobile-nav">
              <button v-for="h in toc" :key="h.id" type="button" class="toc-link"
                :style="{ paddingLeft: `${10 + (Math.min(h.level, 4) - 1) * 12}px` }"
                @click="scrollToHeading(h.id)">
                {{ h.text }}
              </button>
            </nav>
          </details>
          <div class="markdown-body" v-html="renderedContent"></div>
        </article>

        <section class="comments-section">
          <div class="comments-head">
            <h3 class="comments-title">评论</h3>
            <span class="comments-count">{{ commentCount }}</span>
          </div>
          <div v-if="!store.isLogin" class="login-tip">
            <span>登录后即可参与评论</span>
            <el-button type="primary" size="small" plain
              @click="openAuthDialog('login', route.fullPath)">
              去登录
            </el-button>
          </div>
          <div v-else class="comment-form">
            <div v-if="replyTarget" class="reply-hint">
              回复 @{{ replyTarget.nickname }}
              <el-button text size="small" @click="replyTarget = null">取消</el-button>
            </div>
            <el-input v-model="newComment" type="textarea" :rows="3" maxlength="1000" show-word-limit
              :placeholder="replyTarget ? `回复 @${replyTarget.nickname}…` : '写下你的评论…'" />
            <div class="form-actions">
              <el-button type="primary" :loading="submitting" @click="submitComment">发表评论</el-button>
            </div>
          </div>

          <div v-if="comments.length === 0" class="no-comments">还没有评论，写下第一条。</div>
          <div v-else class="comment-list">
            <CommentNode v-for="item in comments" :key="item.id" :comment="item" @reply="startReply" />
          </div>
        </section>
      </template>
      <div v-else class="sheet not-found">
        <svg class="nf-ridge" viewBox="0 0 120 34" aria-hidden="true">
          <path d="M2 31 L30 6 L46 20 L64 2 L82 26 L96 10 L118 30" fill="none" stroke="currentColor"
            stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
        </svg>
        <p class="nf-title">这篇文章不存在或未发布</p>
        <el-button plain @click="$router.push('/blog')">回到文章索引</el-button>
      </div>
      </div>

      <aside v-if="!loading && article && toc.length" class="toc-aside">
        <div class="toc-card">
          <div class="toc-head">目录</div>
          <nav class="toc-nav">
            <button v-for="h in toc" :key="h.id" type="button" class="toc-link"
              :class="{ active: activeTocId === h.id }"
              :style="{ paddingLeft: `${10 + (Math.min(h.level, 4) - 1) * 12}px` }"
              @click="scrollToHeading(h.id)">
              {{ h.text }}
            </button>
          </nav>
        </div>
      </aside>

      <aside v-if="!loading && article" class="side-rail">
        <div class="rail-card rail-author">
          <img v-if="author.avatarUrl && !avatarBroken" class="rail-avatar" :src="author.avatarUrl"
            :alt="author.name" @error="avatarBroken = true" />
          <span v-else class="rail-avatar rail-avatar-fallback">{{ author.name?.[0] || 'R' }}</span>
          <div class="rail-author-info">
            <div class="rail-author-name">{{ author.name }}</div>
            <div v-if="author.role" class="rail-author-role">{{ author.role }}</div>
          </div>
        </div>

        <div class="rail-card">
          <div class="rail-head">本篇</div>
          <div class="rail-meta">
            <div class="rail-row">
              <span class="rail-key">期次</span>
              <span class="rail-val">RIDGE · {{ issueLabel }}</span>
            </div>
            <div class="rail-row">
              <span class="rail-key">发布</span>
              <span class="rail-val">{{ formatDate(article.publishedAt || article.createdAt) }}</span>
            </div>
            <div class="rail-row">
              <span class="rail-key">阅读</span>
              <span class="rail-val">{{ article.viewCount }} 次</span>
            </div>
          </div>
          <div v-if="tags.length" class="rail-tags">
            <span v-for="tag in tags" :key="tag.id" class="rail-tag">#{{ tag.name }}</span>
          </div>
        </div>

        <div class="rail-card rail-motto">
          <svg class="rail-ridge" viewBox="0 0 120 34" aria-hidden="true">
            <path d="M2 31 L30 6 L46 20 L64 2 L82 26 L96 10 L118 30" fill="none" stroke="currentColor"
              stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
          <p>在知识山脊上，持续前行。</p>
        </div>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { View } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import { addCommentApi, getArticleDetailApi, getAuthorSettingApi, getCommentsApi } from '../../api'
import { useUserStore } from '../../stores/user'
import { openAuthDialog } from '../../stores/authDialog'
import { renderMarkdown } from '../../utils/markdown'
import CommentNode from './CommentNode.vue'

const route = useRoute()
const store = useUserStore()

const loading = ref(true)
const article = ref(null)
const tags = ref([])
const comments = ref([])
const newComment = ref('')
const submitting = ref(false)
const replyTarget = ref(null)

const author = reactive({
  name: '山脊主人',
  role: '记录技术与思考的人',
  avatarUrl: ''
})
const avatarBroken = ref(false)

const loadAuthor = async () => {
  try {
    const saved = await getAuthorSettingApi()
    if (saved && typeof saved === 'object') {
      if (saved.name) author.name = saved.name
      if (saved.role) author.role = saved.role
      author.avatarUrl = saved.avatarUrl || ''
    }
  } catch {}
}

const issueLabel = computed(() => dayjs().format('YY · MM'))
const rendered = computed(() => {
  if (!article.value) return { html: '', headings: [] }
  return renderMarkdown(article.value.content || '')
})
const renderedContent = computed(() => rendered.value.html)
const toc = computed(() => rendered.value.headings)
const activeTocId = ref('')

const scrollToHeading = (id) => {
  // 先收起移动端目录，避免折叠面板高度变化导致定位偏移
  document.querySelector('.toc-mobile[open]')?.removeAttribute('open')
  const el = document.getElementById(id)
  if (!el) return
  window.scrollTo({ top: window.scrollY + el.getBoundingClientRect().top - 80, behavior: 'smooth' })
  activeTocId.value = id
}

const onWindowScroll = () => {
  const headings = toc.value
  if (!headings.length) return
  let current = ''
  for (const h of headings) {
    const el = document.getElementById(h.id)
    if (el && el.getBoundingClientRect().top <= 96) current = h.id
  }
  // 滚动到底时高亮最后一节
  if (window.innerHeight + window.scrollY >= document.documentElement.scrollHeight - 4) {
    current = headings[headings.length - 1].id
  }
  activeTocId.value = current
}
const commentCount = computed(() => {
  const count = (list) => list.reduce((sum, item) => sum + 1 + count(item.children || []), 0)
  return count(comments.value)
})

const formatDate = (date) => (date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '')

const load = async () => {
  loading.value = true
  article.value = null
  comments.value = []
  activeTocId.value = ''
  try {
    const data = await getArticleDetailApi(route.params.id)
    article.value = data.article
    tags.value = data.tags
    comments.value = await getCommentsApi(route.params.id)
  } catch (e) {
    article.value = null
  } finally {
    loading.value = false
  }
}

const startReply = (comment) => {
  replyTarget.value = comment
  newComment.value = ''
}

const submitComment = async () => {
  if (!newComment.value.trim()) {
    ElMessage.warning('评论内容不能为空')
    return
  }
  submitting.value = true
  try {
    await addCommentApi(article.value.id, {
      content: newComment.value.trim(),
      parentId: replyTarget.value?.id || 0
    })
    ElMessage.success('评论已提交，待管理员审核后展示')
    newComment.value = ''
    replyTarget.value = null
  } finally {
    submitting.value = false
  }
}

watch(() => route.params.id, () => {
  if (route.name === 'article') load()
})

onMounted(() => {
  load()
  loadAuthor()
  window.addEventListener('scroll', onWindowScroll, { passive: true })
})

onBeforeUnmount(() => {
  window.removeEventListener('scroll', onWindowScroll)
})
</script>

<style scoped>
.detail-page {
  position: relative;
  isolation: isolate;
  padding: 40px 20px 64px;
}

/* 环境光晕：与博客首页共用一套玻璃折射底 */
.detail-page::before {
  content: '';
  position: absolute;
  inset: 0;
  z-index: -1;
  background: var(--xq-ambient);
  pointer-events: none;
}

.detail-wrap {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 268px;
  grid-template-areas:
    'top top'
    'article side';
  gap: 0 24px;
  align-items: start;
  max-width: 1240px;
  margin: 0 auto;
}

.detail-wrap.has-toc {
  grid-template-columns: 236px minmax(0, 1fr) 268px;
  grid-template-areas:
    'top top top'
    'toc article side';
  max-width: 1460px;
}

.detail-topbar {
  grid-area: top;
  padding: 0 0 14px;
}

.back-btn {
  padding: 0;
  font-size: 13px;
  color: var(--xq-ink-muted);
}

.back-btn:hover {
  color: var(--xq-primary);
}

.article-col {
  grid-area: article;
  min-width: 0;
}

.sheet {
  position: relative;
  isolation: isolate;
  background: var(--xq-glass-bg-strong);
  border: 1px solid var(--xq-glass-border);
  border-radius: 14px;
  padding: 40px 44px;
  box-shadow: var(--xq-glass-shadow);
  backdrop-filter: var(--xq-glass-blur);
  -webkit-backdrop-filter: var(--xq-glass-blur);
}

/* 顶部斜向高光，与博客卡片同源的玻璃反光 */
.sheet::before {
  content: '';
  position: absolute;
  inset: 0;
  z-index: -1;
  border-radius: inherit;
  background: linear-gradient(160deg, var(--xq-glass-sheen), transparent 36%);
  opacity: 0.45;
  pointer-events: none;
}

.article-paper {
  padding: 48px 56px 52px;
  animation: xq-rise 0.45s ease-out both;
}

@keyframes xq-rise {
  from {
    opacity: 0;
    transform: translateY(10px);
  }

  to {
    opacity: 1;
    transform: none;
  }
}

@media (prefers-reduced-motion: reduce) {
  .article-paper {
    animation: none;
  }
}

.article-head {
  padding-bottom: 26px;
  margin-bottom: 32px;
  border-bottom: 1px solid var(--xq-line);
}

.article-kicker {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 14px;
  margin-bottom: 16px;
}

.pin {
  padding: 1px 6px;
  border: 1px solid var(--xq-amber);
  border-radius: 3px;
  font-size: 11px;
  letter-spacing: 0.1em;
  color: var(--xq-amber);
}

.kicker-issue {
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.18em;
  color: var(--xq-primary);
}

.kicker-tag {
  font-size: 13px;
  letter-spacing: 0.04em;
  color: var(--xq-ink-muted);
}

.article-title {
  margin: 0 0 16px;
  font-family: var(--xq-serif);
  font-size: 34px;
  font-weight: 700;
  line-height: 1.3;
  color: var(--xq-ink);
}

.article-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--xq-ink-muted);
  font-variant-numeric: tabular-nums;
}

.article-meta .el-icon {
  vertical-align: -2px;
  margin-right: 4px;
}

.article-cover {
  display: block;
  width: 100%;
  max-height: 380px;
  object-fit: cover;
  border-radius: 8px;
  margin-bottom: 30px;
}

.dot {
  opacity: 0.5;
}

/* ---------- 评论 ---------- */
.comments-section {
  position: relative;
  isolation: isolate;
  margin-top: 24px;
  padding: 24px 40px 28px;
  border: 1px solid var(--xq-glass-border);
  border-radius: 14px;
  background: var(--xq-glass-bg);
  box-shadow: var(--xq-glass-shadow);
  backdrop-filter: var(--xq-glass-blur);
  -webkit-backdrop-filter: var(--xq-glass-blur);
}

.comments-head {
  display: flex;
  align-items: baseline;
  gap: 12px;
  padding-bottom: 14px;
  border-bottom: 1px solid var(--xq-line-strong);
}

.comments-title {
  margin: 0;
  font-family: var(--xq-serif);
  font-size: 20px;
  font-weight: 700;
  color: var(--xq-ink);
}

.comments-count {
  font-size: 13px;
  color: var(--xq-ink-muted);
  font-variant-numeric: tabular-nums;
}

.login-tip {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 22px 0;
  color: var(--xq-ink-muted);
  font-size: 14px;
}

.comment-form {
  padding: 20px 0 6px;
}

.comment-form :deep(.el-textarea__inner) {
  background: var(--xq-glass-bg);
  border: 1px solid var(--xq-glass-border);
  border-radius: 8px;
  box-shadow: 0 1px 2px rgba(14, 22, 17, 0.06);
  font-size: 14.5px;
  line-height: 1.7;
  padding: 12px 14px;
  color: var(--xq-ink);
}

.comment-form :deep(.el-textarea__inner:focus) {
  border-color: var(--xq-primary);
  box-shadow: 0 0 0 3px color-mix(in srgb, var(--xq-primary) 16%, transparent);
}

.reply-hint {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--xq-primary);
  margin-bottom: 10px;
}

.reply-hint .el-button {
  padding: 0;
  height: auto;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 12px;
}

.no-comments {
  padding: 40px 0;
  text-align: center;
  color: var(--xq-ink-muted);
  font-size: 14px;
}

.comment-list {
  margin-top: 4px;
}

/* ---------- 目录 ---------- */
.toc-aside {
  grid-area: toc;
  position: sticky;
  top: 89px;
}

/* ---------- 右侧信息栏 ---------- */
.side-rail {
  grid-area: side;
  position: sticky;
  top: 89px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.rail-card {
  position: relative;
  isolation: isolate;
  padding: 16px;
  background: var(--xq-glass-bg);
  border: 1px solid var(--xq-glass-border);
  border-radius: 14px;
  box-shadow: var(--xq-glass-shadow);
  backdrop-filter: var(--xq-glass-blur);
  -webkit-backdrop-filter: var(--xq-glass-blur);
}

.rail-card::before {
  content: '';
  position: absolute;
  inset: 0;
  z-index: -1;
  border-radius: inherit;
  background: linear-gradient(160deg, var(--xq-glass-sheen), transparent 38%);
  opacity: 0.4;
  pointer-events: none;
}

.rail-author {
  display: flex;
  align-items: center;
  gap: 12px;
}

.rail-avatar {
  flex: none;
  width: 44px;
  height: 44px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid var(--xq-line);
}

.rail-avatar-fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--xq-primary);
  color: #fffdf7;
  font-family: var(--xq-serif);
  font-size: 18px;
  border: none;
}

.rail-author-info {
  min-width: 0;
}

.rail-author-name {
  font-family: var(--xq-serif);
  font-size: 16px;
  font-weight: 700;
  color: var(--xq-ink);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.rail-author-role {
  margin-top: 2px;
  font-size: 12px;
  color: var(--xq-ink-muted);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.rail-head {
  padding-bottom: 10px;
  margin-bottom: 10px;
  border-bottom: 1px dashed var(--xq-line);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.18em;
  color: var(--xq-ink-muted);
}

.rail-meta {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.rail-row {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 10px;
  font-size: 12.5px;
  color: var(--xq-ink-soft);
}

.rail-key {
  flex: none;
  color: var(--xq-ink-muted);
}

.rail-val {
  text-align: right;
  font-variant-numeric: tabular-nums;
}

.rail-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 12px;
}

.rail-tag {
  padding: 2px 8px;
  border: 1px solid var(--xq-line);
  border-radius: 999px;
  font-size: 11.5px;
  color: var(--xq-ink-muted);
}

.rail-motto {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 18px 16px;
}

.rail-ridge {
  width: 96px;
  color: var(--xq-primary);
  opacity: 0.5;
}

.rail-motto p {
  margin: 0;
  font-size: 12px;
  letter-spacing: 0.06em;
  color: var(--xq-ink-muted);
}

.toc-card {
  position: relative;
  isolation: isolate;
  display: flex;
  flex-direction: column;
  max-height: calc(100vh - 120px);
  padding: 14px 10px 10px;
  background: var(--xq-glass-bg);
  border: 1px solid var(--xq-glass-border);
  border-radius: 14px;
  box-shadow: var(--xq-glass-shadow);
  backdrop-filter: var(--xq-glass-blur);
  -webkit-backdrop-filter: var(--xq-glass-blur);
}

.toc-head {
  flex: none;
  padding: 0 8px 10px;
  margin-bottom: 6px;
  border-bottom: 1px dashed var(--xq-line);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.18em;
  color: var(--xq-ink-muted);
}

.toc-nav {
  display: flex;
  flex-direction: column;
  min-height: 0;
  overflow-y: auto;
}

.toc-link {
  padding: 5px 8px 5px 10px;
  border: none;
  border-left: 2px solid transparent;
  border-radius: 0 4px 4px 0;
  background: none;
  text-align: left;
  font-size: 12.8px;
  line-height: 1.6;
  color: var(--xq-ink-muted);
  cursor: pointer;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.toc-link:hover {
  background: rgba(20, 83, 45, 0.05);
  color: var(--xq-primary);
}

.toc-link.active {
  border-left-color: var(--xq-primary);
  background: rgba(20, 83, 45, 0.07);
  color: var(--xq-primary);
  font-weight: 600;
}

html.xq-dark .toc-link:hover {
  background: rgba(74, 155, 108, 0.08);
}

html.xq-dark .toc-link.active {
  background: rgba(74, 155, 108, 0.13);
}

.toc-mobile {
  display: none;
  margin: 0 0 26px;
  padding: 10px 14px;
  background: var(--xq-glass-bg);
  border: 1px solid var(--xq-glass-border);
  border-radius: 10px;
  backdrop-filter: var(--xq-glass-blur);
  -webkit-backdrop-filter: var(--xq-glass-blur);
}

.toc-mobile summary {
  cursor: pointer;
  font-size: 13.5px;
  font-weight: 600;
  color: var(--xq-ink-soft);
}

.toc-mobile-nav {
  display: flex;
  flex-direction: column;
  padding-top: 8px;
}

.toc-mobile .toc-link {
  white-space: normal;
}

.not-found {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 18px;
  padding: 72px 44px;
  text-align: center;
}

.nf-ridge {
  width: 120px;
  color: var(--xq-primary);
  opacity: 0.45;
}

.nf-title {
  margin: 0;
  font-family: var(--xq-serif);
  font-size: 18px;
  color: var(--xq-ink);
}

@media (max-width: 1240px) {
  .detail-wrap {
    grid-template-columns: minmax(0, 860px);
    grid-template-areas:
      'top'
      'article';
    justify-content: center;
    max-width: 1140px;
  }

  .detail-wrap.has-toc {
    grid-template-columns: 232px minmax(0, 820px);
    grid-template-areas:
      'top top'
      'toc article';
  }

  .side-rail {
    display: none;
  }
}

@media (max-width: 1100px) {
  .detail-wrap.has-toc {
    grid-template-columns: minmax(0, 820px);
    grid-template-areas:
      'top'
      'article';
  }

  .toc-aside {
    display: none;
  }

  .toc-mobile {
    display: block;
  }
}

@media (max-width: 900px) {
  .detail-page {
    padding: 24px 16px 48px;
  }

  .article-paper {
    padding: 28px 22px 32px;
  }

  .comments-section {
    padding: 8px 22px 0;
  }

  .sheet {
    padding: 24px 20px;
  }

  .article-title {
    font-size: 26px;
  }

  .article-kicker {
    gap: 10px;
  }

  .article-cover {
    max-height: 220px;
    margin-bottom: 22px;
  }
}
</style>
