<template>
  <div class="page-card">
    <div class="page-hint">所有上传的图片文件，点击“复制链接”可粘贴到文章或封面中</div>

    <div v-loading="loading" class="file-grid">
      <div v-for="file in list" :key="file.id" class="file-item">
        <div class="file-thumb">
          <img :src="file.url" :alt="file.originalName" />
        </div>
        <div class="file-info">
          <div class="file-name" :title="file.originalName">{{ file.originalName }}</div>
          <div class="file-meta">{{ formatSize(file.size) }} · {{ format(file.createdAt) }}</div>
          <el-button size="small" text type="primary" @click="copyUrl(file.url)">复制链接</el-button>
        </div>
      </div>
      <el-empty v-if="!loading && list.length === 0" description="还没有上传文件" :image-size="80" />
    </div>

    <div class="pager">
      <el-pagination background layout="total, prev, pager, next" :total="total" :page-size="query.size"
        :current-page="query.page" @current-change="changePage" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { adminGetFilesApi } from '../../api'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 12 })

const format = (date) => (date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '')

const formatSize = (size) => {
  if (!size) return '0 B'
  if (size < 1024) return `${size} B`
  if (size < 1024 * 1024) return `${(size / 1024).toFixed(1)} KB`
  return `${(size / 1024 / 1024).toFixed(1)} MB`
}

const copyUrl = async (url) => {
  const fullUrl = `${window.location.origin}${url}`
  try {
    await navigator.clipboard.writeText(fullUrl)
    ElMessage.success('已复制')
  } catch (e) {
    ElMessage.warning(`复制失败，请手动复制：${fullUrl}`)
  }
}

const load = async () => {
  loading.value = true
  try {
    const data = await adminGetFilesApi({ page: query.page, size: query.size })
    list.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const changePage = (page) => {
  query.page = page
  load()
}

onMounted(load)
</script>

<style scoped>
.page-card {
  background: var(--xq-sheet);
  border: 1px solid var(--xq-border);
  border-radius: 10px;
  padding: 18px 20px;
}

.page-hint {
  font-size: 13px;
  color: var(--xq-text-secondary);
  margin-bottom: 16px;
}

.file-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(210px, 1fr));
  gap: 14px;
  min-height: 140px;
}

.file-item {
  border: 1px solid var(--xq-border);
  border-radius: 12px;
  overflow: hidden;
}

.file-thumb {
  height: 120px;
  background: var(--xq-paper-deep);
  display: flex;
  align-items: center;
  justify-content: center;
}

.file-thumb img {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
}

.file-info {
  padding: 10px 12px;
}

.file-name {
  font-size: 13px;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-meta {
  font-size: 12px;
  color: var(--xq-text-secondary);
  margin: 4px 0 2px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
