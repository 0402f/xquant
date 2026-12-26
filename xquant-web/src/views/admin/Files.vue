<template>
  <div class="page-card">
    <div class="toolbar">
      <span class="tally">媒体库 <b>{{ total.toLocaleString() }}</b> 个文件</span>
      <el-segmented v-model="mode" :options="['网格', '列表']" />
    </div>
    <div v-loading="loading" class="file-grid" :class="{ rows: mode === '列表' }">
      <article v-for="file in list" :key="file.id" class="file-item">
        <MediaThumb :src="file.url" :alt="file.originalName" :urls="urls" />
        <div class="file-info">
          <strong :title="file.originalName">{{ file.originalName }}</strong>
          <span>{{ formatSize(file.size) }} · {{ format(file.createdAt) }}</span>
        </div>
        <el-button size="small" text type="primary" @click="copyUrl(file.url)">复制链接</el-button>
      </article>
      <el-empty v-if="!loading && !list.length" description="还没有上传文件" />
    </div>
    <div class="pager">
      <el-pagination background layout="total, prev, pager, next" :total="total" :page-size="query.size"
        :current-page="query.page" @current-change="changePage" />
    </div>
  </div>
</template>

<script setup>
import MediaThumb from './MediaThumb.vue'
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { adminGetFilesApi } from '../../api'

const loading = ref(false)
const list = ref([])
const mode = ref('网格')
const urls = computed(() => list.value.map(file => file.url))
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
  const fullUrl = new URL(url, window.location.origin).href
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
.file-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(226px,1fr));
  gap: 14px;
  min-height: 140px;
}
.file-grid.rows { grid-template-columns: minmax(0,1fr); gap: 6px; }
.el-empty { grid-column: 1/-1; }
.file-item {
  display: grid;
  align-items: center;
  grid-template-columns: minmax(0,1fr) auto;
  gap: 10px 4px;
  background: white;
  border: 1px solid var(--line);
  border-radius: 14px;
  padding: 7px 7px 12px;
  transition: box-shadow .2s, border-color .2s;
}
.file-item:hover { box-shadow: 0 6px 18px #233e7512; border-color: #c2d3ff; }
.file-item .media-thumb { grid-column: span 2; aspect-ratio: 16/10; height: auto; }
.file-info { display: grid; gap: 5px; font-size: 13px; padding-left: 5px; }
.file-info strong { white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.file-info span { font-size: 11px; color: var(--muted); }
.rows .file-item { grid-template-columns: 80px minmax(0,1fr) auto; padding: 7px; }
.rows .media-thumb { grid-column: auto; }
@media (max-width: 600px) {
  .file-grid:not(.rows) { grid-template-columns: repeat(2,minmax(0,1fr)); gap: 7px; }
  .file-grid:not(.rows) .file-item { grid-template-columns: minmax(0,1fr); gap: 6px; padding: 5px; }
  .file-grid:not(.rows) .media-thumb { grid-column: auto; }
  .rows .file-item { grid-template-columns: 54px minmax(0,1fr) auto; }
}
</style>
