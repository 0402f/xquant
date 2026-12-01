<template>
  <div class="comment-node">
    <div class="comment-main">
      <el-avatar :size="32" :src="comment.avatar">{{ comment.nickname?.[0] || 'U' }}</el-avatar>
      <div class="comment-body">
        <div class="comment-head">
          <span class="comment-name">{{ comment.nickname }}</span>
          <span class="comment-time">{{ formatTime(comment.createdAt) }}</span>
        </div>
        <div class="comment-content">{{ comment.content }}</div>
        <el-button text size="small" class="reply-btn" @click="$emit('reply', comment)">回复</el-button>
      </div>
    </div>
    <div v-if="comment.children?.length" class="comment-children">
      <CommentNode v-for="child in comment.children" :key="child.id" :comment="child" @reply="$emit('reply', $event)" />
    </div>
  </div>
</template>

<script setup>
import dayjs from 'dayjs'

defineOptions({ name: 'CommentNode' })
defineProps({ comment: { type: Object, required: true } })
defineEmits(['reply'])

const formatTime = (time) => (time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '')
</script>

<style scoped>
.comment-node {
  border-bottom: 1px solid var(--xq-line);
}

.comment-node:last-child {
  border-bottom: none;
}

.comment-main {
  display: flex;
  gap: 12px;
  padding: 18px 0;
}

.comment-body {
  flex: 1;
  min-width: 0;
}

.comment-head {
  display: flex;
  align-items: baseline;
  gap: 10px;
  margin-bottom: 6px;
}

.comment-name {
  font-size: 13.5px;
  font-weight: 600;
  color: var(--xq-ink);
}

.comment-time {
  font-size: 12px;
  color: var(--xq-ink-muted);
  font-variant-numeric: tabular-nums;
}

.comment-content {
  font-size: 14.5px;
  line-height: 1.75;
  color: var(--xq-ink-soft);
  word-break: break-word;
}

.reply-btn {
  padding: 0;
  margin-top: 6px;
  height: auto;
  font-size: 12.5px;
  color: var(--xq-primary);
}

.reply-btn:hover {
  color: var(--xq-primary-deep);
}

.comment-children {
  margin-left: 44px;
  border-left: 1px solid var(--xq-line);
  padding-left: 16px;
}
</style>
