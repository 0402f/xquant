<template>
  <div class="detail-page">
    <header class="hero" :class="{ 'hero-plain': !article?.coverUrl }">
      <img v-if="article?.coverUrl" class="hero-img" :src="article.coverUrl" alt="" />
      <span class="hero-shade" aria-hidden="true"></span>
      <div class="hero-inner">
        <div class="hero-top">
          <button type="button" class="back-btn" @click="$router.push('/blog')">← 返回博客</button>
        </div>
        <div v-if="loading" class="hero-loading">
          <span class="hero-skel-line w-40"></span>
          <span class="hero-skel-line w-80"></span>
          <span class="hero-skel-line w-60"></span>
        </div>
        <div v-else-if="article" class="hero-content">
          <div class="hero-cats">
            <span v-if="categoryName" class="hero-cat">
              <img v-if="categoryIcon && !iconBroken" class="hero-cat-icon" :src="categoryIcon" alt=""
                @error="iconBroken = true" />
              {{ categoryName }}
            </span>
            <span v-if="article.isTop === 1" class="pin">置顶</span>
          </div>
          <h1 class="hero-title">{{ article.title }}</h1>
          <div class="hero-meta">
            <span class="hero-stat"><i class="stat-ico ico-view"><el-icon><View /></el-icon></i>{{ article.viewCount }}</span>
            <span class="hero-stat">
              <i class="stat-ico ico-clock"><el-icon><Clock /></el-icon></i>约 {{ readMinutes }} 分钟 · {{ wordCount }} 字
            </span>
            <span class="hero-stat">
              <i class="stat-ico ico-chat"><el-icon><ChatDotRound /></el-icon></i>{{ commentCount }}
            </span>
            <span class="hero-stat">
              <i class="stat-ico ico-date"><el-icon><Calendar /></el-icon></i>{{ formatDate(article.publishedAt || article.createdAt) }}
            </span>
          </div>
        </div>
      </div>
    </header>

    <div class="detail-wrap" :class="{ 'has-toc': toc.length }">
      <div class="article-col">
        <div v-if="loading" class="sheet">
          <el-skeleton :rows="8" animated />
        </div>
        <template v-else-if="article">
          <article class="sheet article-paper">
            <blockquote v-if="article.summary" class="article-summary">
              <span class="summary-label">文章摘要</span>
              <p>{{ article.summary }}</p>
            </blockquote>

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

            <footer class="article-foot">
              <div v-if="tags.length" class="foot-tags">
                <svg class="tag-mark" viewBox="0 0 24 24" aria-hidden="true">
                  <path d="M20.6 13.4 12 22l-9-9V4h9l8.6 8.6a1 1 0 0 1 0 1.4ZM7.5 8.5a1 1 0 1 0 0-2 1 1 0 0 0 0 2Z"
                    fill="none" stroke="currentColor" stroke-width="1.6" stroke-linejoin="round" />
                </svg>
                <span v-for="tag in tags" :key="tag.id" class="foot-tag">#{{ tag.name }}</span>
              </div>
              <div class="foot-copy">
                <p>除特别声明外，版权均属作者所有，转载请注明出处。</p>
                <span>REPRINT PLEASE INDICATE SOURCE</span>
              </div>
            </footer>
          </article>

          <nav v-if="prev || next" class="article-nav" aria-label="相邻文章">
            <router-link v-if="prev" class="nav-card is-prev" :to="`/article/${prev.id}`">
              <span class="nav-dir">← 上一篇</span>
              <span class="nav-title">{{ prev.title }}</span>
            </router-link>
            <span v-else class="nav-card is-empty"></span>
            <router-link v-if="next" class="nav-card is-next" :to="`/article/${next.id}`">
              <span class="nav-dir">下一篇 →</span>
              <span class="nav-title">{{ next.title }}</span>
            </router-link>
            <span v-else class="nav-card is-empty"></span>
          </nav>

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

            <div v-if="comments.length === 0" class="no-comments">
              <svg class="nc-ridge" viewBox="0 0 120 34" aria-hidden="true">
                <path d="M2 31 L30 6 L46 20 L64 2 L82 26 L96 10 L118 30" fill="none" stroke="currentColor"
                  stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
              </svg>
              <span>评论列表为空，来留下第一条吧～</span>
            </div>
            <div v-else class="comment-list">
              <CommentNode v-for="item in comments" :key="item.id" :comment="item" @reply="startReply" />
            </div>
          </section>

          <section class="author-card">
            <img v-if="author.avatarUrl && !avatarBroken" class="author-avatar" :src="author.avatarUrl"
              :alt="author.name" @error="avatarBroken = true" />
            <span v-else class="author-avatar author-avatar-fallback">{{ author.name?.[0] || 'R' }}</span>
            <div class="author-body">
              <div class="author-line">
                <span class="author-name">{{ author.name }}</span>
                <span v-if="author.role" class="author-role">{{ author.role }}</span>
              </div>
              <p v-if="author.bio" class="author-bio">{{ author.bio }}</p>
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
              <span class="rail-key">分类</span>
              <span class="rail-val">{{ categoryName || '未分类' }}</span>
            </div>
            <div class="rail-row">
              <span class="rail-key">发布</span>
              <span class="rail-val">{{ formatDate(article.publishedAt || article.createdAt) }}</span>
            </div>
            <div class="rail-row">
              <span class="rail-key">阅读</span>
              <span class="rail-val">{{ article.viewCount }} 次</span>
            </div>
            <div class="rail-row">
              <span class="rail-key">篇幅</span>
              <span class="rail-val">{{ wordCount }} 字</span>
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
import { computed, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Calendar, ChatDotRound, Clock, View } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import {
  addCommentApi,
  getArticleDetailApi,
  getAuthorSettingApi,
  getCategoriesApi,
  getCommentsApi
} from '../../api'
import { useUserStore } from '../../stores/user'
import { openAuthDialog } from '../../stores/authDialog'
import { renderMarkdown } from '../../utils/markdown'
import CommentNode from './CommentNode.vue'

const route = useRoute()
const store = useUserStore()

const loading = ref(true)
const article = ref(null)
const tags = ref([])
const prev = ref(null)
const next = ref(null)
const categories = ref([])
const comments = ref([])
const newComment = ref('')
const submitting = ref(false)
const replyTarget = ref(null)
const iconBroken = ref(false)

const author = reactive({
  name: '山脊主人',
  role: '记录技术与思考的人',
  avatarUrl: '',
  bio: ''
})
const avatarBroken = ref(false)

const loadAuthor = async () => {
  try {
    const saved = await getAuthorSettingApi()
    if (saved && typeof saved === 'object') {
      if (saved.name) author.name = saved.name
      if (saved.role) author.role = saved.role
      author.avatarUrl = saved.avatarUrl || ''
      author.bio = saved.bio || ''
    }
  } catch {}
}

const loadCategories = async () => {
  try {
    const list = await getCategoriesApi()
    categories.value = Array.isArray(list) ? list : []
  } catch {}
}

const categoryName = computed(() =>
  categories.value.find((c) => c.id === article.value?.categoryId)?.name || '')
const categoryIcon = computed(() =>
  categories.value.find((c) => c.id === article.value?.categoryId)?.iconUrl || '')

const plainText = computed(() =>
  (article.value?.content || '')
    .replace(/```[\s\S]*?```/g, ' ')
    .replace(/!\[[^\]]*\]\([^)]*\)/g, ' ')
    .replace(/\[([^\]]*)\]\([^)]*\)/g, '$1')
    .replace(/[#>*_`~\-]+/g, ' '))
const wordCount = computed(() => plainText.value.replace(/\s+/g, '').length)
const readMinutes = computed(() => Math.max(1, Math.ceil(wordCount.value / 400)))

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
  prev.value = null
  next.value = null
  comments.value = []
  activeTocId.value = ''
  iconBroken.value = false
  try {
    const data = await getArticleDetailApi(route.params.id)
    article.value = data.article
    tags.value = data.tags || []
    prev.value = data.prev || null
    next.value = data.next || null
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
  if (route.name === 'article') {
    window.scrollTo({ top: 0 })
    load()
  }
})

onMounted(() => {
  load()
  loadAuthor()
  loadCategories()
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
  padding-bottom: 64px;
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

/* ---------- 头图：整幅封面 + 标题与元信息叠印 ---------- */
.hero {
  position: relative;
  overflow: hidden;
  min-height: clamp(340px, 40vw, 480px);
  display: flex;
  align-items: flex-end;
  background: #0b1410;
  color: #fffdf7;
}

.hero-plain {
  background: var(--xq-cover-scene);
  color: var(--xq-cover-ink);
}

.hero-img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transform: scale(1.02);
}

.hero-shade {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(180deg, rgba(8, 14, 10, 0.42) 0%, rgba(8, 14, 10, 0.18) 34%, rgba(8, 14, 10, 0.72) 100%),
    radial-gradient(900px 360px at 50% 110%, rgba(8, 14, 10, 0.55), transparent 70%);
}

.hero-inner {
  position: relative;
  width: 100%;
  max-width: 1120px;
  margin: 0 auto;
  padding: 22px 24px 44px;
}

.hero-top {
  position: absolute;
  top: 22px;
  left: 24px;
  right: 24px;
}

.back-btn {
  padding: 6px 14px 6px 10px;
  border: 1px solid rgba(255, 253, 247, 0.28);
  border-radius: 999px;
  background: rgba(10, 18, 13, 0.32);
  color: rgba(255, 253, 247, 0.9);
  font: inherit;
  font-size: 13px;
  letter-spacing: 0.06em;
  cursor: pointer;
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  transition: border-color 0.18s ease, background-color 0.18s ease, color 0.18s ease;
}

.back-btn:hover {
  border-color: rgba(255, 253, 247, 0.6);
  background: rgba(10, 18, 13, 0.48);
  color: #fffdf7;
}

.hero-plain .back-btn {
  border-color: var(--xq-cover-line-strong);
  background: var(--xq-cover-card);
  color: var(--xq-cover-ink-soft);
}

.hero-plain .back-btn:hover {
  color: var(--xq-cover-ink);
  border-color: var(--xq-cover-line-strong);
}

.hero-content {
  max-width: 860px;
  margin: 0 auto;
  text-align: center;
  padding-top: 46px;
  animation: hero-rise 0.6s cubic-bezier(0.22, 0.61, 0.36, 1) both;
}

@keyframes hero-rise {
  from {
    opacity: 0;
    transform: translateY(14px);
  }

  to {
    opacity: 1;
    transform: none;
  }
}

.hero-cats {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 14px;
}

.hero-cat {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 12px 4px 6px;
  border: 1px solid rgba(255, 253, 247, 0.26);
  border-radius: 999px;
  background: rgba(10, 18, 13, 0.3);
  font-size: 12.5px;
  letter-spacing: 0.06em;
  color: rgba(255, 253, 247, 0.94);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
}

.hero-cat-icon {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  object-fit: cover;
  background: rgba(255, 253, 247, 0.9);
}

.hero-plain .hero-cat {
  border-color: var(--xq-cover-line-strong);
  background: var(--xq-cover-card);
  color: var(--xq-cover-ink-soft);
}

.pin {
  padding: 3px 9px;
  border: 1px solid var(--xq-cover-accent, #d9a05b);
  border-radius: 999px;
  font-size: 11.5px;
  letter-spacing: 0.12em;
  color: #f0c48a;
  background: rgba(169, 72, 10, 0.28);
}

.hero-title {
  margin: 0 0 20px;
  font-family: var(--xq-serif);
  font-size: clamp(28px, 4vw, 44px);
  font-weight: 700;
  line-height: 1.24;
  letter-spacing: 0.02em;
  color: inherit;
  text-shadow: 0 2px 18px rgba(0, 0, 0, 0.35);
}

.hero-plain .hero-title {
  text-shadow: none;
}

.hero-meta {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
  gap: 8px 22px;
  font-size: 13px;
  letter-spacing: 0.03em;
  color: rgba(255, 253, 247, 0.84);
  font-variant-numeric: tabular-nums;
}

.hero-plain .hero-meta {
  color: var(--xq-cover-ink-muted);
}

.hero-stat {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  white-space: nowrap;
}

.stat-ico {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 22px;
  height: 22px;
  border-radius: 50%;
  font-size: 12px;
  color: #fffdf7;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.18);
}

.ico-view { background: #c0503f; }
.ico-clock { background: #6b4fb3; }
.ico-chat { background: #3f7f5a; }
.ico-date { background: #3f6ea8; }

.hero-plain .stat-ico {
  color: #fffdf7;
}

/* 加载态骨架 */
.hero-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 14px;
  padding: 70px 0 30px;
}

.hero-skel-line {
  height: 18px;
  border-radius: 6px;
  background: rgba(255, 253, 247, 0.18);
  animation: skel-pulse 1.4s ease-in-out infinite;
}

.hero-skel-line.w-40 { width: 40%; }
.hero-skel-line.w-60 { width: 60%; height: 14px; }
.hero-skel-line.w-80 { width: 78%; height: 34px; }

@keyframes skel-pulse {
  50% { opacity: 0.45; }
}

/* ---------- 主体网格 ---------- */
.detail-wrap {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 268px;
  grid-template-areas: 'article side';
  gap: 0 24px;
  align-items: start;
  max-width: 1240px;
  margin: -30px auto 0;
  padding: 0 20px;
  position: relative;
  z-index: 1;
}

.detail-wrap.has-toc {
  grid-template-columns: 236px minmax(0, 1fr) 268px;
  grid-template-areas: 'toc article side';
  max-width: 1460px;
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
  border-radius: 16px;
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
  padding: 40px 52px 40px;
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
  .article-paper,
  .hero-content,
  .hero-skel-line {
    animation: none;
  }
}

/* ---------- 摘要 ---------- */
.article-summary {
  position: relative;
  margin: 0 0 30px;
  padding: 16px 20px 16px 22px;
  border: 1px solid var(--xq-line);
  border-left: 3px solid var(--xq-primary);
  border-radius: 4px 12px 12px 4px;
  background: color-mix(in srgb, var(--xq-primary) 5%, var(--xq-sheet));
  overflow: hidden;
}

.summary-label {
  display: inline-block;
  margin-bottom: 6px;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.18em;
  color: var(--xq-primary);
}

.article-summary p {
  margin: 0;
  font-size: 14.5px;
  line-height: 1.85;
  letter-spacing: 0.02em;
  color: var(--xq-ink-soft);
}

.article-summary::after {
  content: '“';
  position: absolute;
  right: 14px;
  bottom: -26px;
  font-family: var(--xq-serif);
  font-size: 110px;
  line-height: 1;
  color: var(--xq-primary);
  opacity: 0.07;
  pointer-events: none;
}

/* ---------- 文末：标签与版权 ---------- */
.article-foot {
  margin-top: 40px;
  padding-top: 22px;
  border-top: 1px solid var(--xq-line);
}

.foot-tags {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 16px;
}

.tag-mark {
  width: 18px;
  height: 18px;
  color: var(--xq-primary);
  opacity: 0.8;
}

.foot-tag {
  padding: 3px 11px;
  border: 1px solid var(--xq-line-strong);
  border-radius: 999px;
  background: var(--xq-sheet);
  font-size: 12.5px;
  color: var(--xq-ink-soft);
  transition: border-color 0.18s ease, color 0.18s ease;
}

.foot-tag:hover {
  border-color: var(--xq-primary);
  color: var(--xq-primary);
}

.foot-copy p {
  margin: 0;
  font-size: 13px;
  color: var(--xq-ink-muted);
}

.foot-copy span {
  display: inline-block;
  margin-top: 4px;
  font-family: var(--xq-mono);
  font-size: 10px;
  letter-spacing: 0.22em;
  color: var(--xq-ink-muted);
  opacity: 0.7;
}

/* ---------- 上一篇 / 下一篇 ---------- */
.article-nav {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-top: 20px;
}

.nav-card {
  position: relative;
  isolation: isolate;
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 20px 22px;
  border: 1px solid var(--xq-glass-border);
  border-radius: 14px;
  background: var(--xq-glass-bg);
  box-shadow: var(--xq-glass-shadow);
  backdrop-filter: var(--xq-glass-blur);
  -webkit-backdrop-filter: var(--xq-glass-blur);
  transition: transform 0.28s cubic-bezier(0.22, 0.61, 0.36, 1), box-shadow 0.28s ease,
    border-color 0.2s ease;
}

.nav-card::before {
  content: '';
  position: absolute;
  inset: 0;
  z-index: -1;
  border-radius: inherit;
  background: linear-gradient(160deg, var(--xq-glass-sheen), transparent 42%);
  opacity: 0.36;
  pointer-events: none;
}

.nav-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--xq-glass-shadow-hover);
  border-color: color-mix(in srgb, var(--xq-primary) 34%, var(--xq-glass-border));
}

.nav-card.is-next {
  text-align: right;
  align-items: flex-end;
}

.nav-card.is-empty {
  visibility: hidden;
  pointer-events: none;
}

.nav-dir {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 12.5px;
  letter-spacing: 0.08em;
  color: var(--xq-ink-muted);
  transition: color 0.2s ease;
}

.nav-card:hover .nav-dir {
  color: var(--xq-primary);
}

.nav-title {
  font-family: var(--xq-serif);
  font-size: 17px;
  font-weight: 700;
  line-height: 1.5;
  color: var(--xq-ink);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  transition: color 0.2s ease;
}

.nav-card:hover .nav-title {
  color: var(--xq-primary);
}

/* ---------- 评论 ---------- */
.comments-section {
  position: relative;
  isolation: isolate;
  margin-top: 20px;
  padding: 24px 44px 28px;
  border: 1px solid var(--xq-glass-border);
  border-radius: 16px;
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
  padding: 22px 0 10px;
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
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 46px 0 40px;
  text-align: center;
  color: var(--xq-ink-muted);
  font-size: 14px;
  letter-spacing: 0.04em;
}

.nc-ridge {
  width: 104px;
  color: var(--xq-primary);
  opacity: 0.35;
}

.comment-list {
  margin-top: 4px;
}

/* ---------- 底部作者卡 ---------- */
.author-card {
  position: relative;
  isolation: isolate;
  display: flex;
  align-items: center;
  gap: 22px;
  margin-top: 20px;
  padding: 26px 36px;
  border: 1px solid var(--xq-glass-border);
  border-radius: 16px;
  background: var(--xq-glass-bg);
  box-shadow: var(--xq-glass-shadow);
  backdrop-filter: var(--xq-glass-blur);
  -webkit-backdrop-filter: var(--xq-glass-blur);
  overflow: hidden;
}

.author-card::before {
  content: '';
  position: absolute;
  inset: 0;
  z-index: -1;
  border-radius: inherit;
  background: linear-gradient(160deg, var(--xq-glass-sheen), transparent 40%);
  opacity: 0.36;
  pointer-events: none;
}

.author-avatar {
  flex: none;
  width: 76px;
  height: 76px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid var(--xq-glass-border);
  box-shadow: 0 10px 24px -12px rgba(14, 22, 17, 0.45);
}

.author-avatar-fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--xq-primary);
  color: #fffdf7;
  font-family: var(--xq-serif);
  font-size: 30px;
  border: none;
}

.author-body {
  min-width: 0;
  flex: 1;
}

.author-line {
  display: flex;
  align-items: baseline;
  flex-wrap: wrap;
  gap: 6px 12px;
  margin-bottom: 6px;
}

.author-name {
  font-family: var(--xq-serif);
  font-size: 19px;
  font-weight: 700;
  color: var(--xq-ink);
}

.author-role {
  font-size: 12.5px;
  letter-spacing: 0.06em;
  color: var(--xq-primary);
}

.author-bio {
  margin: 0;
  font-size: 13.5px;
  line-height: 1.8;
  color: var(--xq-ink-muted);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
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
    grid-template-areas: 'article';
    justify-content: center;
    max-width: 1140px;
  }

  .detail-wrap.has-toc {
    grid-template-columns: 232px minmax(0, 820px);
    grid-template-areas: 'toc article';
  }

  .side-rail {
    display: none;
  }
}

@media (max-width: 1100px) {
  .detail-wrap.has-toc {
    grid-template-columns: minmax(0, 820px);
    grid-template-areas: 'article';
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
    padding-bottom: 48px;
  }

  .hero {
    min-height: 300px;
  }

  .hero-inner {
    padding: 18px 16px 38px;
  }

  .hero-top {
    top: 18px;
    left: 16px;
    right: 16px;
  }

  .hero-content {
    padding-top: 40px;
  }

  .hero-meta {
    gap: 8px 14px;
    font-size: 12px;
  }

  .detail-wrap {
    padding: 0 16px;
    margin-top: -24px;
    gap: 0;
  }

  .article-paper {
    padding: 26px 22px 26px;
  }

  .comments-section {
    padding: 20px 22px 22px;
  }

  .author-card {
    padding: 20px 22px;
    gap: 16px;
  }

  .author-avatar {
    width: 58px;
    height: 58px;
  }

  .sheet {
    padding: 24px 20px;
  }

  .article-nav {
    grid-template-columns: 1fr;
    gap: 12px;
  }

  .nav-card.is-next {
    text-align: left;
    align-items: flex-start;
  }

  .nav-card.is-empty {
    display: none;
  }
}
</style>
