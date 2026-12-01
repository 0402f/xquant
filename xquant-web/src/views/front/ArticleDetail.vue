<template>
  <div class="detail-page xq-container">
    <div v-if="loading" class="detail-card">
      <el-skeleton :rows="8" animated />
    </div>
    <template v-else-if="article">
      <article class="detail-card">
        <div class="detail-head">
          <div class="detail-tags">
            <el-tag v-if="article.isTop === 1" type="warning" effect="plain" size="small">置顶</el-tag>
            <el-tag v-for="tag in tags" :key="tag.id" effect="plain" size="small">{{ tag.name }}</el-tag>
          </div>
          <h1 class="detail-title">{{ article.title }}</h1>
          <div class="detail-meta">
            <span>{{ formatDate(article.publishedAt || article.createdAt) }}</span>
            <span class="meta-dot">·</span>
            <span><el-icon><View /></el-icon> {{ article.viewCount }} 次阅读</span>
          </div>
        </div>
        <div class="markdown-body" v-html="renderedContent"></div>
      </article>

      <section class="comments-card">
        <h3 class="comments-title">评论（{{ commentCount }}）</h3>
        <div v-if="!store.isLogin" class="login-tip">
          <span>登录后即可参与评论</span>
          <el-button type="primary" size="small" round
            @click="$router.push({ path: '/login', query: { redirect: $route.fullPath } })">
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
            <el-button type="primary" round :loading="submitting" @click="submitComment">发表评论</el-button>
          </div>
        </div>

        <div v-if="comments.length === 0" class="no-comments">还没有评论，来抢沙发～</div>
        <div v-else class="comment-list">
          <CommentNode v-for="item in comments" :key="item.id" :comment="item" @reply="startReply" />
        </div>
      </section>
    </template>
    <div v-else class="detail-card">
      <el-empty description="文章不存在或未发布" />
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

const renderedContent = computed(() => (article.value ? marked.parse(article.value.content || '') : ''))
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
  padding: 32px 20px 48px;
}

.detail-card,
.comments-card {
  background: var(--xq-card-bg);
  border: 1px solid var(--xq-border);
  border-radius: 16px;
  padding: 36px 42px;
  max-width: 860px;
  margin: 0 auto;
}

.comments-card {
  margin-top: 20px;
  padding: 28px 42px;
}

.detail-head {
  border-bottom: 1px solid var(--xq-border);
  padding-bottom: 22px;
  margin-bottom: 26px;
}

.detail-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 14px;
}

.detail-title {
  margin: 0 0 14px;
  font-size: 30px;
  line-height: 1.35;
  font-weight: 800;
}

.detail-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--xq-text-secondary);
  font-size: 13px;
}

.meta-dot {
  opacity: 0.45;
}

.comments-title {
  margin: 0 0 8px;
  font-size: 18px;
}

.login-tip {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 0;
  color: var(--xq-text-secondary);
  font-size: 14px;
}

.comment-form {
  padding: 10px 0 6px;
}

.reply-hint {
  font-size: 13px;
  color: var(--xq-primary);
  margin-bottom: 8px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 10px;
}

.no-comments {
  padding: 26px 0;
  text-align: center;
  color: var(--xq-text-secondary);
  font-size: 14px;
}

.comment-list {
  border-top: 1px solid var(--xq-border);
  margin-top: 8px;
}

@media (max-width: 900px) {
  .detail-card,
  .comments-card {
    padding: 24px 20px;
  }

  .detail-title {
    font-size: 24px;
  }
}
</style>
