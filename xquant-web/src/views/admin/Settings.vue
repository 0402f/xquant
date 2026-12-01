<template>
  <div class="settings-page" v-loading="loading">
    <div class="settings-card">
      <div class="card-head">
        <h3 class="card-title">首页 Hero 背景</h3>
        <p class="card-sub">配置首页顶部横幅的背景样式：默认渐变、纯色、图片或视频</p>
      </div>

      <el-form label-width="90px" class="settings-form">
        <el-form-item label="背景类型">
          <el-radio-group v-model="hero.type">
            <el-radio-button value="default">默认渐变</el-radio-button>
            <el-radio-button value="color">纯色</el-radio-button>
            <el-radio-button value="image">图片</el-radio-button>
            <el-radio-button value="video">视频</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item v-if="hero.type === 'color'" label="背景颜色">
          <el-color-picker v-model="hero.color" :predefine="presetColors" />
          <span class="hint">当前：{{ hero.color }}</span>
        </el-form-item>

        <template v-if="hero.type === 'image'">
          <el-form-item label="图片地址">
            <el-input v-model="hero.imageUrl" placeholder="https://…（可直接粘贴地址或使用下方上传）" clearable />
          </el-form-item>
          <el-form-item label="上传图片">
            <div class="upload-block">
              <el-upload :show-file-list="false" :http-request="uploadImage" accept="image/*">
                <el-button :loading="uploadingImage">上传图片</el-button>
              </el-upload>
              <img v-if="hero.imageUrl" :src="hero.imageUrl" class="preview-img" />
            </div>
          </el-form-item>
        </template>

        <template v-if="hero.type === 'video'">
          <el-form-item label="视频地址">
            <el-input v-model="hero.videoUrl" placeholder="https://…（mp4 / webm，可直接粘贴地址或使用下方上传）" clearable />
          </el-form-item>
          <el-form-item label="上传视频">
            <div class="upload-block">
              <el-upload :show-file-list="false" :http-request="uploadVideo" accept="video/mp4,video/webm">
                <el-button :loading="uploadingVideo">上传视频</el-button>
              </el-upload>
              <video v-if="hero.videoUrl" :src="hero.videoUrl" class="preview-video" muted loop autoplay playsinline />
            </div>
          </el-form-item>
          <el-form-item>
            <span class="hint">视频将静音自动循环播放，建议 10MB 以内、深色画面以保证文字可读</span>
          </el-form-item>
        </template>

        <el-form-item>
          <el-button type="primary" :loading="saving" @click="save">保存配置</el-button>
          <el-button @click="preview">预览首页</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { adminGetHeroSettingApi, adminSaveHeroSettingApi, uploadFileApi } from '../../api'

const router = useRouter()

const loading = ref(false)
const saving = ref(false)
const uploadingImage = ref(false)
const uploadingVideo = ref(false)

const hero = reactive({ type: 'default', color: '#4338ca', imageUrl: '', videoUrl: '' })

const presetColors = ['#1e1b4b', '#4338ca', '#7c3aed', '#14532d', '#0f766e', '#9a3412', '#0f172a']

const load = async () => {
  loading.value = true
  try {
    Object.assign(hero, await adminGetHeroSettingApi())
  } finally {
    loading.value = false
  }
}

const uploadImage = async ({ file }) => {
  uploadingImage.value = true
  try {
    const record = await uploadFileApi(file, 'hero')
    hero.imageUrl = record.url
    ElMessage.success('上传成功')
  } finally {
    uploadingImage.value = false
  }
}

const uploadVideo = async ({ file }) => {
  uploadingVideo.value = true
  try {
    const record = await uploadFileApi(file, 'hero')
    hero.videoUrl = record.url
    ElMessage.success('上传成功')
  } finally {
    uploadingVideo.value = false
  }
}

const save = async () => {
  if (hero.type === 'image' && !hero.imageUrl.trim()) {
    ElMessage.warning('请填写或上传图片')
    return
  }
  if (hero.type === 'video' && !hero.videoUrl.trim()) {
    ElMessage.warning('请填写或上传视频')
    return
  }
  saving.value = true
  try {
    await adminSaveHeroSettingApi({ ...hero })
    ElMessage.success('配置已保存')
  } finally {
    saving.value = false
  }
}

const preview = () => {
  router.push('/')
}

onMounted(load)
</script>

<style scoped>
.settings-page {
  max-width: 860px;
  margin: 0 auto;
}

.settings-card {
  background: #fff;
  border: 1px solid var(--xq-border);
  border-radius: 14px;
  padding: 22px 26px 26px;
}

.card-head {
  margin-bottom: 18px;
}

.card-title {
  margin: 0 0 6px;
  font-size: 16px;
  font-weight: 700;
}

.card-sub {
  margin: 0;
  font-size: 13px;
  color: var(--xq-text-secondary);
}

.hint {
  margin-left: 10px;
  font-size: 12.5px;
  color: var(--xq-text-secondary);
}

.upload-block {
  display: flex;
  align-items: flex-start;
  gap: 14px;
}

.preview-img {
  width: 220px;
  height: 110px;
  object-fit: cover;
  border-radius: 8px;
  border: 1px solid var(--xq-border);
}

.preview-video {
  width: 260px;
  max-height: 150px;
  border-radius: 8px;
  border: 1px solid var(--xq-border);
  background: #000;
}
</style>
