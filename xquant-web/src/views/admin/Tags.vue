<template>
  <div class="page-card">
    <div class="toolbar">
      <span class="page-hint">标签用于文章的多维度标记，删除标签会同时解除文章关联</span>
      <div class="add-row">
        <el-input v-model="newName" placeholder="输入标签名" maxlength="50" style="width: 180px"
          @keyup.enter="add" />
        <el-button type="primary" :loading="saving" @click="add">新增标签</el-button>
      </div>
    </div>

    <div v-loading="loading" class="tag-grid">
      <div v-for="tag in list" :key="tag.id" class="tag-item">
        <span class="tag-name">{{ tag.name }}</span>
        <el-popconfirm title="确认删除该标签？" @confirm="remove(tag)">
          <template #reference>
            <el-button link type="danger" size="small">删除</el-button>
          </template>
        </el-popconfirm>
      </div>
      <el-empty v-if="!loading && list.length === 0" description="还没有标签" :image-size="80" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminCreateTagApi, adminDeleteTagApi, adminGetTagsApi } from '../../api'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const newName = ref('')

const load = async () => {
  loading.value = true
  try {
    list.value = await adminGetTagsApi()
  } finally {
    loading.value = false
  }
}

const add = async () => {
  if (!newName.value.trim()) {
    ElMessage.warning('请输入标签名')
    return
  }
  saving.value = true
  try {
    await adminCreateTagApi({ name: newName.value.trim() })
    ElMessage.success('已添加')
    newName.value = ''
    load()
  } finally {
    saving.value = false
  }
}

const remove = async (tag) => {
  await adminDeleteTagApi(tag.id)
  ElMessage.success('已删除')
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

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
  flex-wrap: wrap;
  gap: 12px;
}

.page-hint {
  font-size: 13px;
  color: var(--xq-text-secondary);
}

.add-row {
  display: flex;
  gap: 10px;
}

.tag-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(170px, 1fr));
  gap: 12px;
  min-height: 120px;
}

.tag-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border: 1px solid var(--xq-border);
  border-radius: 10px;
  padding: 10px 14px;
}

.tag-name {
  font-size: 14px;
  font-weight: 600;
}
</style>
