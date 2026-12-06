<template>
  <div v-loading="loading">
    <section class="settings-card author-settings-card">
      <header class="card-head">
        <span class="card-kicker">03 · PROFILE</span>
        <h3 class="card-title">作者档案</h3>
        <p class="card-sub">首页下滑后「山脊档案」章节展示的作者介绍：昵称、身份、简介与标签，头像会用于站点多处展示。</p>
      </header>

      <el-form label-position="top">
        <div class="author-form-grid">
          <el-form-item label="档案眉标">
            <el-input v-model="author.profileKicker" maxlength="40" show-word-limit
              placeholder="山脊档案 · PROFILE（留空使用默认）" clearable />
          </el-form-item>
          <el-form-item label="档案标题">
            <el-input v-model="author.profileTitle" maxlength="60" show-word-limit
              placeholder="在山脊上写作的人（留空使用默认）" clearable />
          </el-form-item>
          <el-form-item label="昵称">
            <el-input v-model="author.name" maxlength="20" show-word-limit placeholder="山脊主人" />
          </el-form-item>
          <el-form-item label="身份签名">
            <el-input v-model="author.role" maxlength="40" placeholder="记录技术与思考的人" />
          </el-form-item>
          <el-form-item label="坐标">
            <el-input v-model="author.location" maxlength="30" placeholder="可留空，如：中国 · 杭州" />
          </el-form-item>
          <el-form-item label="头像">
            <div class="avatar-upload-row">
              <span class="avatar-preview">
                <img v-if="author.avatarUrl" :src="author.avatarUrl" alt="头像预览" />
                <span v-else class="avatar-empty">{{ author.name?.[0] || 'R' }}</span>
              </span>
              <div class="avatar-actions">
                <el-upload :show-file-list="false" :http-request="uploadAvatar" accept="image/*">
                  <el-button size="small" :loading="uploadingAvatar">{{ author.avatarUrl ? '更换头像' : '上传头像' }}</el-button>
                </el-upload>
                <el-button v-if="author.avatarUrl" size="small" link type="danger"
                  @click="author.avatarUrl = ''">移除</el-button>
              </div>
            </div>
          </el-form-item>
        </div>
        <el-form-item label="简介">
          <el-input v-model="author.bio" type="textarea" :rows="4" maxlength="600" show-word-limit
            placeholder="支持换行分段，首字会自动做成句首装饰" />
        </el-form-item>
        <el-form-item label="标签">
          <el-input v-model="author.tagsText" placeholder="用逗号分隔，最多 8 个，如：技术, 思考, 记录" />
        </el-form-item>
        <div class="form-actions">
          <el-button type="primary" :loading="savingAuthor" @click="saveAuthor">保存作者信息</el-button>
        </div>
      </el-form>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminGetAuthorSettingApi, adminSaveAuthorSettingApi, uploadFileApi } from '../../../api'

const loading = ref(false)
const savingAuthor = ref(false)
const uploadingAvatar = ref(false)

const author = reactive({
  name: '', role: '', location: '', avatarUrl: '', bio: '', tagsText: '',
  profileKicker: '', profileTitle: ''
})

const load = async () => {
  loading.value = true
  try {
    const data = await adminGetAuthorSettingApi()
    if (!data) return
    author.name = data.name || ''
    author.role = data.role || ''
    author.location = data.location || ''
    author.avatarUrl = data.avatarUrl || ''
    author.bio = data.bio || ''
    author.tagsText = Array.isArray(data.tags) ? data.tags.join('，') : ''
    author.profileKicker = data.profileKicker || ''
    author.profileTitle = data.profileTitle || ''
  } catch (e) {
    // 读取失败时保持空表单
  } finally {
    loading.value = false
  }
}

const uploadAvatar = async ({ file }) => {
  uploadingAvatar.value = true
  try {
    const record = await uploadFileApi(file, 'avatar')
    author.avatarUrl = record.url
    ElMessage.success('头像已上传')
  } finally {
    uploadingAvatar.value = false
  }
}

const saveAuthor = async () => {
  if (!author.name.trim()) {
    ElMessage.warning('请填写作者昵称')
    return
  }
  const tags = author.tagsText.split(/[,，、;；\s]+/).map((t) => t.trim()).filter(Boolean).slice(0, 8)
  savingAuthor.value = true
  try {
    await adminSaveAuthorSettingApi({
      name: author.name.trim(),
      role: author.role.trim(),
      location: author.location.trim(),
      avatarUrl: author.avatarUrl.trim(),
      bio: author.bio.trim(),
      tags,
      profileKicker: author.profileKicker.trim(),
      profileTitle: author.profileTitle.trim()
    })
    author.tagsText = tags.join('，')
    ElMessage.success('作者信息已保存')
  } finally {
    savingAuthor.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.author-form-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
  gap: 0 18px;
}

.avatar-upload-row {
  display: flex;
  align-items: center;
  gap: 14px;
}

.avatar-preview {
  flex: none;
  display: grid;
  place-items: center;
  width: 56px;
  height: 56px;
  border-radius: 50%;
  overflow: hidden;
  border: 1px solid var(--xq-border);
  background: var(--xq-paper-deep);
}

.avatar-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-empty {
  font-family: var(--xq-serif);
  font-size: 24px;
  font-style: italic;
  color: var(--xq-primary);
}

.avatar-actions {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 2px;
}

@media (max-width: 640px) {
  .author-form-grid {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
