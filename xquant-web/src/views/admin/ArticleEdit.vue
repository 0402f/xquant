<template>
  <div class="edit-page" v-loading="loading">
    <div class="edit-card">
      <div class="edit-head">
        <el-button text @click="$router.push('/admin/articles')">← 返回列表</el-button>
        <div class="edit-actions">
          <el-button :loading="saving" @click="save(0)">存为草稿</el-button>
          <el-button type="primary" :loading="saving" @click="save(1)">发布</el-button>
        </div>
      </div>

      <el-form label-position="top" class="edit-form">
        <el-form-item label="标题" required>
          <el-input v-model="form.title" maxlength="200" show-word-limit placeholder="文章标题" />
        </el-form-item>

        <div class="form-row">
          <el-form-item label="分类" required class="row-item">
            <el-select v-model="form.categoryId" placeholder="选择分类" style="width: 100%">
              <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="标签" class="row-item">
            <el-select v-model="form.tagIds" multiple placeholder="选择标签" style="width: 100%">
              <el-option v-for="tag in tags" :key="tag.id" :label="tag.name" :value="tag.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="置顶" class="row-item small">
            <el-switch v-model="form.isTopBool" />
          </el-form-item>
        </div>

        <el-form-item label="摘要">
          <el-input v-model="form.summary" maxlength="500" show-word-limit type="textarea" :rows="2"
            placeholder="文章摘要（展示在列表中）" />
        </el-form-item>

        <el-form-item label="封面图">
          <div class="cover-row">
            <div v-if="form.coverUrl" class="cover-preview">
              <img :src="form.coverUrl" />
              <el-button size="small" class="cover-remove" @click="form.coverUrl = ''">移除</el-button>
            </div>
            <el-upload :show-file-list="false" :http-request="handleUpload" accept="image/*">
              <el-button :loading="uploading">{{ form.coverUrl ? '更换封面' : '上传封面' }}</el-button>
            </el-upload>
          </div>
        </el-form-item>

        <el-form-item label="正文（Markdown）" required>
          <el-tabs v-model="activeTab" class="content-tabs">
            <el-tab-pane label="编辑" name="edit">
              <el-input v-model="form.content" type="textarea" :rows="18" placeholder="支持 Markdown 语法" />
            </el-tab-pane>
            <el-tab-pane label="预览" name="preview">
              <div class="markdown-body preview-body" v-html="renderedPreview"></div>
            </el-tab-pane>
          </el-tabs>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { onBeforeRouteLeave, useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { marked } from 'marked'
import {
  adminCreateArticleApi,
  adminGetArticleApi,
  adminGetCategoriesApi,
  adminGetTagsApi,
  adminUpdateArticleApi,
  uploadFileApi
} from '../../api'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const saving = ref(false)
const uploading = ref(false)
const activeTab = ref('edit')
const categories = ref([])
const tags = ref([])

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
const renderedPreview = computed(() => marked.parse(form.content || '*暂无内容*'))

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
  if (!form.title.trim()) {
    ElMessage.warning('请填写标题')
    return
  }
  if (!form.categoryId) {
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
    if (articleId.value) {
      await adminUpdateArticleApi(articleId.value, payload)
    } else {
      await adminCreateArticleApi(payload)
    }
    initialSnapshot.value = snapshot()
    ElMessage.success(status === 1 ? '已发布' : '已存为草稿')
    router.push('/admin/articles')
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  window.addEventListener('beforeunload', handleBeforeUnload)
  const [catList, tagList] = await Promise.all([adminGetCategoriesApi(), adminGetTagsApi()])
  categories.value = catList
  tags.value = tagList
  loadArticle()
})

onBeforeUnmount(() => {
  window.removeEventListener('beforeunload', handleBeforeUnload)
})
</script>

<style scoped>
.edit-card {
  background: var(--xq-sheet);
  border: 1px solid var(--xq-border);
  border-radius: 10px;
  padding: 18px 24px 28px;
  max-width: 980px;
  margin: 0 auto;
}

.edit-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.edit-actions {
  display: flex;
  gap: 10px;
}

.form-row {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.row-item {
  flex: 1;
  min-width: 220px;
}

.row-item.small {
  flex: 0;
  min-width: 90px;
}

.cover-row {
  display: flex;
  align-items: flex-end;
  gap: 14px;
}

.cover-preview {
  position: relative;
}

.cover-preview img {
  width: 160px;
  height: 90px;
  object-fit: cover;
  border-radius: 8px;
  border: 1px solid var(--xq-border);
}

.cover-remove {
  position: absolute;
  top: 6px;
  right: 6px;
  opacity: 0.9;
}

.content-tabs {
  width: 100%;
}

.preview-body {
  border: 1px solid var(--xq-border);
  border-radius: 8px;
  padding: 16px 20px;
  min-height: 380px;
  background: var(--xq-paper);
}
</style>
