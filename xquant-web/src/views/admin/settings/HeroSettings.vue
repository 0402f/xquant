<template>
  <div v-loading="loading">
    <section class="settings-card hero-card">
      <header class="card-head">
        <span class="card-kicker">01 · HERO</span>
        <h3 class="card-title">首页 Hero 背景与文案</h3>
        <p class="card-sub">配置首页顶部报头的背景样式：默认米纸报头、纯色、图片或视频，文案留空时使用内置默认值。右侧为实时预览。</p>
      </header>

      <div class="hero-layout">
        <div class="hero-controls">
          <el-form label-position="top">
            <el-form-item label="背景类型">
              <el-radio-group v-model="hero.type">
                <el-radio-button value="default">默认报头</el-radio-button>
                <el-radio-button value="color">纯色</el-radio-button>
                <el-radio-button value="image">图片</el-radio-button>
                <el-radio-button value="video">视频</el-radio-button>
              </el-radio-group>
            </el-form-item>

            <el-form-item v-if="hero.type === 'color'" label="背景颜色">
              <div class="field-row">
                <el-color-picker v-model="hero.color" :predefine="presetColors" />
                <span class="hint">当前：{{ hero.color }}</span>
              </div>
            </el-form-item>

            <template v-if="hero.type === 'image'">
              <el-form-item label="图片地址">
                <el-input v-model="hero.imageUrl" placeholder="https://…（可直接粘贴地址或使用下方上传）" clearable />
              </el-form-item>
              <el-form-item label="上传图片">
                <div class="upload-block">
                  <el-upload :show-file-list="false" :http-request="uploadImage" accept="image/*">
                    <el-button :loading="uploadingImage">选择图片</el-button>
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
                    <el-button :loading="uploadingVideo">选择视频</el-button>
                  </el-upload>
                  <video v-if="hero.videoUrl" :src="hero.videoUrl" class="preview-video" muted loop autoplay playsinline />
                </div>
              </el-form-item>
              <p class="field-hint">视频将静音自动循环播放，建议 10MB 以内、深色画面以保证文字可读。</p>
            </template>

            <el-divider content-position="left">Hero 文案</el-divider>
            <el-form-item label="眉标小字">
              <el-input v-model="hero.eyebrow" maxlength="40" show-word-limit
                placeholder="RIDGE · 知识山脊（留空使用默认）" clearable />
            </el-form-item>
            <el-form-item label="主标题">
              <el-input v-model="hero.title" maxlength="60" show-word-limit
                placeholder="记录技术与思考（留空使用默认）" clearable />
            </el-form-item>
            <el-form-item label="副标语">
              <el-input v-model="hero.slogan" maxlength="80" show-word-limit
                placeholder="在知识山脊上，持续前行（留空使用默认）" clearable />
            </el-form-item>

            <div class="form-actions">
              <el-button type="primary" :loading="saving" @click="save">保存配置</el-button>
            </div>
          </el-form>
        </div>

        <aside class="hero-preview">
          <div class="hero-mini" :class="{ 'is-band': miniBand }" :style="miniStyle">
            <video v-if="hero.type === 'video' && hero.videoUrl" class="mini-media" :src="hero.videoUrl" autoplay muted
              loop playsinline></video>
            <div v-if="miniBand" class="mini-mask"></div>
            <svg v-if="!miniBand" class="mini-ridge" viewBox="0 0 560 150" aria-hidden="true">
              <path d="M0 142 L96 18 L168 88 L256 0 L338 96 L420 34 L470 96 L560 26" fill="none" stroke="currentColor"
                stroke-width="2" stroke-linecap="round" stroke-linejoin="round" />
            </svg>
            <div class="mini-inner">
              <div class="mini-eyebrow">{{ hero.eyebrow || HERO_TEXT_DEFAULTS.eyebrow }}</div>
              <div class="mini-title">{{ hero.title || HERO_TEXT_DEFAULTS.title }}</div>
              <div class="mini-slogan">{{ hero.slogan || HERO_TEXT_DEFAULTS.slogan }}</div>
              <div class="mini-meta">
                <span class="mini-search">搜索文章标题或摘要…</span>
                <span class="mini-issue">期次 26 · 12</span>
              </div>
            </div>
          </div>
          <p class="preview-hint">实时预览，保存后与首页一致</p>
        </aside>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { adminGetHeroSettingApi, adminSaveHeroSettingApi, uploadFileApi } from '../../../api'
import { HERO_TEXT_DEFAULTS } from '../../../stores/hero'

const loading = ref(false)
const saving = ref(false)
const uploadingImage = ref(false)
const uploadingVideo = ref(false)

const hero = reactive({
  type: 'default',
  color: '#14532d',
  imageUrl: '',
  videoUrl: '',
  ...HERO_TEXT_DEFAULTS
})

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

onMounted(load)
</script>

<style scoped>
.hero-layout {
  display: grid;
  grid-template-columns: minmax(0, 0.92fr) minmax(0, 1.08fr);
  gap: 36px;
  align-items: start;
}

/* 实时报头预览 */
.hero-preview {
  position: sticky;
  top: 16px;
}

.hero-mini {
  position: relative;
  aspect-ratio: 16 / 9;
  border: 1px solid var(--xq-line);
  border-radius: 10px;
  overflow: hidden;
  background: var(--xq-paper-deep) center / cover no-repeat;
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
  background: rgba(14, 22, 17, 0.32);
}

.mini-ridge {
  position: absolute;
  right: -30px;
  bottom: -8px;
  width: 420px;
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
  padding: 0 38px;
}

.mini-eyebrow {
  font-size: 10.5px;
  letter-spacing: 0.22em;
  color: var(--xq-ink-muted);
  margin-bottom: 8px;
}

.mini-title {
  font-family: var(--xq-serif);
  font-size: 34px;
  font-weight: 700;
  color: var(--xq-ink);
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.mini-slogan {
  font-size: 12.5px;
  letter-spacing: 0.12em;
  color: var(--xq-ink-muted);
  margin-bottom: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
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
.is-band .mini-slogan,
.is-band .mini-issue {
  color: rgba(255, 253, 247, 0.88);
}

.is-band .mini-search {
  background: rgba(255, 253, 247, 0.12);
  border-color: rgba(255, 253, 247, 0.42);
  color: rgba(255, 253, 247, 0.65);
}

@media (max-width: 1100px) {
  .hero-layout {
    grid-template-columns: minmax(0, 1fr);
  }

  .hero-preview {
    position: static;
  }
}
</style>
