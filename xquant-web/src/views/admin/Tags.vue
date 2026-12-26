<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left">
        <span class="tally">标签 <b>{{ list.length }}</b></span>
        <el-input v-model="keyword" clearable placeholder="查找标签" style="width:170px" />
      </div>
      <div class="add-row">
        <el-input v-model="newName" placeholder="输入标签名" maxlength="50" style="width: 180px"
          @keyup.enter="add" />
        <el-button type="primary" :loading="saving" @click="add">新增标签</el-button>
      </div>
    </div>

    <div v-loading="loading" class="tag-grid">
      <div v-for="tag in results" :key="tag.id" class="tag-item">
        <span class="tag-name">{{ tag.name }}</span>
        <el-popconfirm title="删除后将解除文章关联，确认删除？" @confirm="remove(tag)">
          <template #reference>
            <el-button link type="danger" size="small">删除</el-button>
          </template>
        </el-popconfirm>
      </div>
      <el-empty v-if="!loading && !results.length" description="暂无匹配的标签" :image-size="80" />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminCreateTagApi, adminDeleteTagApi, adminGetTagsApi } from '../../api'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const keyword = ref('')
const results = computed(() => list.value.filter(item => item.name.toLowerCase().includes(keyword.value.trim().toLowerCase())))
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
    keyword.value = ''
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
.add-row { display: flex; gap: 8px; }
.tag-grid { display: flex; flex-wrap: wrap; gap: 12px; min-height: 72px; align-items: flex-start; }
.tag-item {
  display: inline-flex;
  align-items: center;
  gap: 14px;
  padding: 8px 12px;
  border-radius: 12px;
  background: #f2f6fe;
  border: 1px solid var(--line);
  transition: border-color .2s, transform .2s;
}
.tag-item:hover { transform: translateY(-2px); border-color: #c0cff5; }
.tag-name { font-weight: 500; overflow-wrap: anywhere; }
.tag-name::before { content: '#'; color: var(--accent); padding-right: 5px; }
.el-empty { width: 100%; }
</style>
