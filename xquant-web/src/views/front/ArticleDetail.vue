<template>
  <div class="detail-page">
    <div class="article-wrap">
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
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { View } from '@element-plus/icons-vue'
import { marked } from 'marked'
import dayjs from 'dayjs'
import { addCommentApi, getArticleDetailApi, getCommentsApi } from '../../api'
import { useUserStore } from '../../stores/user'
import { openAuthDialog } from '../../stores/authDialog'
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

const issueLabel = computed(() => dayjs().format('YY · MM'))
// 正文若以一级标题开头则省略，避免与报头标题重复
const renderedContent = computed(() => {
  if (!article.value) return ''
  const md = (article.value.content || '').replace(/^\s*#\s+.*(?:\r?\n|$)/, '')
  return marked.parse(md)
})
const commentCount = computed(() => {
  const count = (list) => list.reduce((sum, item) => sum + 1 + count(item.children || []), 0)
  return count(comments.value)
})

const formatDate = (date) => (date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '')

const load = async () => {
  loading.value = true
  article.value = null
  comments.value = []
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

onMounted(load)
</script>

<style scoped>
.detail-page {
  padding: 40px 20px 64px;
}

.article-wrap {
  max-width: 800px;
  margin: 0 auto;
}

.sheet {
  background: var(--xq-sheet);
  border: 1px solid var(--xq-line);
  border-radius: 10px;
  padding: 40px 44px;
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

.dot {
  opacity: 0.5;
}

/* ---------- 评论 ---------- */
.comments-section {
  margin-top: 44px;
  padding: 8px 56px 0;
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
  background: var(--xq-sheet);
  border: 1px solid var(--xq-line-strong);
  border-radius: 6px;
  box-shadow: none;
  font-size: 14.5px;
  line-height: 1.7;
  padding: 12px 14px;
}

.comment-form :deep(.el-textarea__inner:focus) {
  border-color: var(--xq-primary);
  box-shadow: 0 0 0 1px rgba(20, 83, 45, 0.15);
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
}
</style>
