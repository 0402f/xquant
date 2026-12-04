<template>
  <div class="page-card">
    <div class="card-head">
      <div class="page-hint">
        上传你拍的照片，设置拍摄日期后，前台「画廊」会按年度生成照片回忆录；点击照片可查看详情。
      </div>
      <el-upload
        multiple
        accept="image/*"
        :show-file-list="false"
        :http-request="handleUpload"
      >
        <el-button type="primary" :loading="uploading > 0">
          {{ uploading > 0 ? `上传中（${uploading}）` : '上传照片' }}
        </el-button>
      </el-upload>
    </div>

    <el-table v-loading="loading" :data="list" class="photo-table" row-key="id">
      <el-table-column label="照片" width="96">
        <template #default="{ row }">
          <img class="row-thumb" :src="row.imageUrl" :alt="row.title" @click="openEdit(row)" />
        </template>
      </el-table-column>
      <el-table-column label="标题" min-width="160">
        <template #default="{ row }">
          <span class="row-title">{{ row.title || '未命名' }}</span>
          <p v-if="row.description" class="row-desc">{{ row.description }}</p>
        </template>
      </el-table-column>
      <el-table-column label="拍摄日期" width="120">
        <template #default="{ row }">{{ row.shotDate || '—' }}</template>
      </el-table-column>
      <el-table-column label="地点" width="140">
        <template #default="{ row }">{{ row.location || '—' }}</template>
      </el-table-column>
      <el-table-column label="展示" width="80" align="center">
        <template #default="{ row }">
          <el-switch
            :model-value="row.status === 1"
            :disabled="row._switching"
            @change="(val) => toggleStatus(row, val)"
          />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" align="right">
        <template #default="{ row }">
          <el-button size="small" text type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" text type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
      <template #empty>
        <el-empty description="还没有照片，点右上角上传第一张吧" :image-size="80" />
      </template>
    </el-table>

    <el-dialog v-model="dialog.open" title="编辑照片" width="480px" destroy-on-close>
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="form.title" maxlength="120" show-word-limit placeholder="给这张照片起个名字" />
        </el-form-item>
        <el-form-item label="拍摄日期">
          <el-date-picker v-model="form.shotDate" type="date" value-format="YYYY-MM-DD"
            placeholder="选择拍摄日期（决定年度分组）" style="width: 100%" />
        </el-form-item>
        <el-form-item label="地点">
          <el-input v-model="form.location" maxlength="120" placeholder="例如：青海 · 茶卡盐湖" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" maxlength="500" show-word-limit
            placeholder="记录当时的光线、心情或故事" />
        </el-form-item>
        <el-form-item label="展示">
          <el-switch v-model="form.show" />
        </el-form-item>
        <el-form-item label="照片">
          <img class="dialog-thumb" :src="form.imageUrl" alt="" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog.open = false">取消</el-button>
        <el-button type="primary" :loading="dialog.saving" @click="saveEdit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import {
  adminCreateGalleryPhotoApi,
  adminDeleteGalleryPhotoApi,
  adminGetGalleryPhotosApi,
  adminUpdateGalleryPhotoApi,
  uploadFileApi
} from '../../api'

const loading = ref(false)
const uploading = ref(0)
const list = ref([])

const load = async () => {
  loading.value = true
  try {
    list.value = (await adminGetGalleryPhotosApi()).map((item) => ({ ...item, _switching: false }))
  } finally {
    loading.value = false
  }
}

const handleUpload = async ({ file }) => {
  uploading.value += 1
  try {
    const record = await uploadFileApi(file, 'gallery')
    const baseName = (file.name || '照片').replace(/\.[^.]+$/, '')
    await adminCreateGalleryPhotoApi({
      title: baseName,
      imageUrl: record.url,
      shotDate: dayjs().format('YYYY-MM-DD'),
      status: 1
    })
    ElMessage.success(`「${baseName}」已上传，可在列表中补充拍摄信息`)
    await load()
  } catch (e) {
    // 错误提示由请求拦截器统一处理
  } finally {
    uploading.value -= 1
  }
}

const toggleStatus = async (row, val) => {
  row._switching = true
  try {
    await adminUpdateGalleryPhotoApi(row.id, {
      title: row.title,
      description: row.description,
      location: row.location,
      shotDate: row.shotDate,
      imageUrl: row.imageUrl,
      status: val ? 1 : 0
    })
    row.status = val ? 1 : 0
    ElMessage.success(val ? '已设为展示' : '已隐藏此照片')
  } finally {
    row._switching = false
  }
}

const remove = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除「${row.title || '未命名'}」这张照片吗？`, '删除照片', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  await adminDeleteGalleryPhotoApi(row.id)
  ElMessage.success('已删除')
  load()
}

const dialog = reactive({ open: false, saving: false })
const form = reactive({ id: null, title: '', description: '', location: '', shotDate: '', imageUrl: '', show: true })

const openEdit = (row) => {
  Object.assign(form, {
    id: row.id,
    title: row.title,
    description: row.description,
    location: row.location,
    shotDate: row.shotDate || '',
    imageUrl: row.imageUrl,
    show: row.status === 1
  })
  dialog.open = true
}

const saveEdit = async () => {
  dialog.saving = true
  try {
    await adminUpdateGalleryPhotoApi(form.id, {
      title: form.title,
      description: form.description,
      location: form.location,
      shotDate: form.shotDate || null,
      imageUrl: form.imageUrl,
      status: form.show ? 1 : 0
    })
    ElMessage.success('已保存')
    dialog.open = false
    load()
  } finally {
    dialog.saving = false
  }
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

.card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.page-hint {
  font-size: 13px;
  line-height: 1.7;
  color: var(--xq-text-secondary);
}

.photo-table {
  width: 100%;
}

.row-thumb {
  width: 64px;
  height: 64px;
  object-fit: cover;
  border-radius: 8px;
  border: 1px solid var(--xq-border);
  cursor: zoom-in;
}

.row-title {
  font-weight: 600;
}

.row-desc {
  margin: 2px 0 0;
  font-size: 12px;
  color: var(--xq-text-secondary);
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.dialog-thumb {
  max-width: 100%;
  max-height: 160px;
  border-radius: 8px;
  border: 1px solid var(--xq-border);
}
</style>
