<template>
  <div class="settings-page" v-loading="loading">
    <div class="settings-card">
      <div class="card-head">
        <h3 class="card-title">首页 Hero 背景</h3>
        <p class="card-sub">配置首页顶部报头的背景样式：默认米纸报头、纯色、图片或视频</p>
      </div>

      <div class="hero-mini" :class="{ 'is-band': miniBand }" :style="miniStyle">
        <video v-if="hero.type === 'video' && hero.videoUrl" class="mini-media" :src="hero.videoUrl" autoplay muted
          loop playsinline></video>
        <div v-if="miniBand" class="mini-mask"></div>
        <svg v-if="!miniBand" class="mini-ridge" viewBox="0 0 560 150" aria-hidden="true">
          <path d="M0 142 L96 18 L168 88 L256 0 L338 96 L420 34 L470 96 L560 26" fill="none" stroke="currentColor"
            stroke-width="2" stroke-linecap="round" stroke-linejoin="round" />
        </svg>
        <div class="mini-inner">
          <div class="mini-eyebrow">RIDGE · 知识山脊</div>
          <div class="mini-title">记录技术与思考</div>
          <div class="mini-meta">
            <span class="mini-search">搜索文章标题或摘要…</span>
            <span class="mini-issue">期次 26 · 12</span>
          </div>
        </div>
      </div>
      <p class="preview-hint">实时预览，保存后与首页一致</p>

      <el-form label-width="90px" class="settings-form">
        <el-form-item label="背景类型">
          <el-radio-group v-model="hero.type">
            <el-radio-button value="default">默认报头</el-radio-button>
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
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { adminGetHeroSettingApi, adminSaveHeroSettingApi, uploadFileApi } from '../../api'

const router = useRouter()

const loading = ref(false)
const saving = ref(false)
const uploadingImage = ref(false)
const uploadingVideo = ref(false)

const hero = reactive({ type: 'default', color: '#14532d', imageUrl: '', videoUrl: '' })

const presetColors = ['#14532d', '#0f766e', '#1e3a2f', '#365314', '#9a3412', '#1e293b', '#0f172a']

const miniBand = computed(() =>
  (hero.type === 'video' && !!hero.videoUrl) ||
  (hero.type === 'image' && !!hero.imageUrl) ||
  (hero.type === 'color' && !!hero.color)
)
const miniStyle = computed(() => {
  if (hero.type === 'color' && hero.color) return { background: hero.color }
  if (hero.type === 'image' && hero.imageUrl) return { backgroundImage: `url("${hero.imageUrl}")` }
  return {}
})

watch(() => hero.type, (type) => {
  if (type === 'color' && !hero.color) hero.color = '#14532d'
})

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
  background: var(--xq-sheet);
  border: 1px solid var(--xq-border);
  border-radius: 10px;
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

/* 实时报头预览 */
.hero-mini {
  position: relative;
  height: 168px;
  margin-bottom: 10px;
  border: 1px solid var(--xq-line);
  border-radius: 8px;
  overflow: hidden;
  background: var(--xq-paper-deep);
  background-size: cover;
  background-position: center;
}

.mini-media {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.mini-mask {
  position: absolute;
  inset: 0;
  background: rgba(14, 22, 17, 0.45);
}

.mini-ridge {
  position: absolute;
  right: -30px;
  bottom: -8px;
  width: 380px;
  color: var(--xq-primary);
  opacity: 0.12;
  pointer-events: none;
}

.mini-inner {
  position: relative;
  z-index: 1;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 0 32px;
}

.mini-eyebrow {
  font-size: 10px;
  letter-spacing: 0.22em;
  color: var(--xq-ink-muted);
  margin-bottom: 8px;
}

.mini-title {
  font-family: var(--xq-serif);
  font-size: 30px;
  font-weight: 700;
  color: var(--xq-ink);
  margin-bottom: 14px;
}

.mini-meta {
  display: flex;
  align-items: center;
  gap: 18px;
}

.mini-search {
  flex: 0 1 300px;
  padding: 8px 12px;
  font-size: 12px;
  color: var(--xq-ink-muted);
  background: var(--xq-sheet);
  border: 1px solid var(--xq-line-strong);
  border-radius: 5px;
}

.mini-issue {
  font-size: 11.5px;
  letter-spacing: 0.1em;
  color: var(--xq-ink-muted);
  font-variant-numeric: tabular-nums;
}

.is-band .mini-title {
  color: var(--xq-sheet);
}

.is-band .mini-eyebrow,
.is-band .mini-issue {
  color: rgba(255, 253, 247, 0.78);
}

.is-band .mini-search {
  background: rgba(255, 253, 247, 0.12);
  border-color: rgba(255, 253, 247, 0.42);
  color: rgba(255, 253, 247, 0.65);
}

.preview-hint {
  margin: 0 0 14px;
  font-size: 12px;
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
