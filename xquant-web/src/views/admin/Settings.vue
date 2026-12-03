<template>
  <div class="settings-page" v-loading="loading">
    <header class="page-head">
      <div class="page-head-text">
        <p class="page-kicker">SITE SETTINGS · 前台呈现</p>
        <p class="page-desc">首页 Hero、导航主题、作者档案与博客轮播——改动即时预览，保存后全站生效。</p>
      </div>
      <el-button class="page-preview-btn" @click="preview">预览首页<span class="arrow">→</span></el-button>
    </header>

    <section class="settings-card hero-card">
      <header class="card-head">
        <span class="card-kicker">01 · HERO</span>
        <h3 class="card-title">首页 Hero 背景</h3>
        <p class="card-sub">配置首页顶部报头的背景样式：默认米纸报头、纯色、图片或视频</p>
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
              <el-button @click="preview">预览首页</el-button>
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

    <div class="settings-grid">
      <section class="settings-card theme-card">
        <header class="card-head">
          <span class="card-kicker">02 · NAVIGATION</span>
          <h3 class="card-title">导航栏主题</h3>
          <p class="card-sub">米纸默认可弱化存在感；深色玻璃在首页背景为视频/图片时自动全透明悬浮，与画面融合，其他页面保持玻璃底；也可自定义颜色</p>
        </header>

        <div class="nav-mini" :class="navMiniClass" :style="navMiniStyle">
          <BrandLogo :size="22" font-size="14px" />
          <span class="nav-mini-links">
            <span class="on">首页</span>
            <span>博客</span>
          </span>
          <span class="nav-mini-user">登录 / 注册</span>
        </div>
        <p class="preview-hint">实时预览，保存后全站导航一致</p>

        <el-form label-position="top">
          <el-form-item label="导航样式">
            <el-radio-group v-model="theme.navStyle">
              <el-radio-button value="paper">米纸</el-radio-button>
              <el-radio-button value="glass">深色玻璃</el-radio-button>
              <el-radio-button value="custom">自定义颜色</el-radio-button>
            </el-radio-group>
          </el-form-item>

          <el-form-item v-if="theme.navStyle === 'custom'" label="导航颜色">
            <div class="field-row">
              <el-color-picker v-model="theme.navColor" :predefine="presetColors" />
              <span class="hint">当前：{{ theme.navColor }}（深色自动配白字）</span>
            </div>
          </el-form-item>

          <div class="form-actions">
            <el-button type="primary" :loading="savingTheme" @click="saveTheme">保存主题</el-button>
          </div>
        </el-form>
      </section>

      <section class="settings-card author-settings-card">
        <header class="card-head">
          <span class="card-kicker">03 · PROFILE</span>
          <h3 class="card-title">作者信息</h3>
          <p class="card-sub">首页下滑后「山脊档案」章节展示的作者介绍：昵称、身份、简介与标签</p>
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

    <section class="settings-card carousel-card">
      <header class="card-head">
        <span class="card-kicker">04 · BLOG CAROUSEL</span>
        <h3 class="card-title">博客轮播图</h3>
        <p class="card-sub">博客页顶部左侧轮播：站内文章点击直达详情，外链卡片在新窗口打开，纯图片仅展示。最多 8 张，按列表顺序播放；不配置时博客页显示默认报头。</p>
      </header>

      <div v-if="slides.length" class="slide-list">
        <article v-for="(slide, i) in slides" :key="slide.key" class="slide-item">
          <div class="slide-thumb">
            <img v-if="slide.imageUrl" :src="slide.imageUrl" alt="" loading="lazy" />
            <span v-else class="thumb-empty">IMAGE</span>
            <span class="slide-order">{{ String(i + 1).padStart(2, '0') }}</span>
          </div>
          <div class="slide-fields">
            <div class="slide-row">
              <el-select v-model="slide.type" class="slide-type" @change="onSlideTypeChange(slide)">
                <el-option value="article" label="站内文章" />
                <el-option value="link" label="图片 + 外链" />
                <el-option value="image" label="纯图片" />
              </el-select>
              <el-input v-model="slide.title" maxlength="40" class="grow" placeholder="轮播标题（纯图片可留空）" />
            </div>
            <div v-if="slide.type === 'article'" class="slide-row">
              <el-select v-model="slide.articleId" class="grow" filterable remote :remote-method="searchArticles"
                :loading="articleLoading" placeholder="搜索并选择已发布文章（自动带出封面）" @change="onArticlePick(slide)">
                <el-option v-for="a in articleOptions" :key="a.id" :label="a.title" :value="a.id" />
              </el-select>
            </div>
            <div v-if="slide.type === 'link'" class="slide-row">
              <el-input v-model="slide.linkUrl" class="grow" placeholder="外链地址 https://…（点击新窗口打开）" clearable />
            </div>
            <div class="slide-row">
              <el-input v-model="slide.imageUrl" class="grow" placeholder="图片地址 https://…（可直接粘贴或上传）" clearable />
              <el-upload :show-file-list="false" :http-request="(opts) => uploadSlideImage(opts, slide)" accept="image/*">
                <el-button :loading="slide.uploading">{{ slide.imageUrl ? '更换图' : '上传图' }}</el-button>
              </el-upload>
            </div>
            <p v-if="slide.type === 'article' && slide.articleId && !slide.imageUrl" class="slide-tip">
              该文章暂无封面，请上传或填写图片地址
            </p>
          </div>
          <div class="slide-ops">
            <el-button size="small" text :disabled="i === 0" @click="moveSlide(i, -1)">↑</el-button>
            <el-button size="small" text :disabled="i === slides.length - 1" @click="moveSlide(i, 1)">↓</el-button>
            <el-button size="small" text type="danger" @click="removeSlide(i)">删除</el-button>
          </div>
        </article>
      </div>
      <div v-else class="carousel-empty">还没有轮播内容，博客页将展示默认报头。</div>

      <div class="carousel-actions">
        <el-button :disabled="slides.length >= 8" @click="addSlide">＋ 添加一张（{{ slides.length }}/8）</el-button>
        <el-button type="primary" :loading="savingCarousel" @click="saveCarousel">保存轮播</el-button>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import BrandLogo from '../../components/BrandLogo.vue'
import {
  adminGetArticleApi, adminGetArticlesApi, adminGetAuthorSettingApi, adminGetCarouselSettingApi,
  adminGetHeroSettingApi, adminGetThemeSettingApi, adminSaveAuthorSettingApi, adminSaveCarouselSettingApi,
  adminSaveHeroSettingApi, adminSaveThemeSettingApi, uploadFileApi
} from '../../api'
import { applyTheme } from '../../stores/theme'
import { HERO_TEXT_DEFAULTS } from '../../stores/hero'

const router = useRouter()

const loading = ref(false)
const saving = ref(false)
const savingTheme = ref(false)
const savingAuthor = ref(false)
const savingCarousel = ref(false)
const uploadingImage = ref(false)
const uploadingVideo = ref(false)
const uploadingAvatar = ref(false)
const slides = ref([])
const articleOptions = ref([])
const articleLoading = ref(false)

const hero = reactive({
  type: 'default',
  color: '#14532d',
  imageUrl: '',
  videoUrl: '',
  ...HERO_TEXT_DEFAULTS
})
const theme = reactive({ navStyle: 'paper', navColor: '#14532d' })
const author = reactive({
  name: '', role: '', location: '', avatarUrl: '', bio: '', tagsText: '',
  profileKicker: '', profileTitle: ''
})

const presetColors = ['#14532d', '#0f766e', '#1e3a2f', '#365314', '#9a3412', '#1e293b', '#0f172a']

function hexLuminance(hex) {
  const m = /^#([0-9a-fA-F]{6})$/.exec(hex || '')
  if (!m) return 1
  const n = parseInt(m[1], 16)
  const [r, g, b] = [(n >> 16) & 255, (n >> 8) & 255, n & 255].map((v) => {
    const c = v / 255
    return c <= 0.03928 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4
  })
  return 0.2126 * r + 0.7152 * g + 0.0722 * b
}

const navMiniLight = computed(() => {
  if (theme.navStyle === 'glass') return true
  if (theme.navStyle === 'custom') return hexLuminance(theme.navColor) < 0.45
  return false
})
const navMiniClass = computed(() => [
  theme.navStyle === 'glass' ? 'mini-glass' : '',
  navMiniLight.value ? 'mini-light' : ''
])
const navMiniStyle = computed(() =>
  theme.navStyle === 'custom' ? { background: theme.navColor } : {}
)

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

const loadThemeSetting = async () => {
  try {
    Object.assign(theme, await adminGetThemeSettingApi())
  } catch (e) {
    // 读取失败时保持默认米纸导航
  }
}

const saveTheme = async () => {
  savingTheme.value = true
  try {
    const saved = await adminSaveThemeSettingApi({ ...theme })
    applyTheme(saved)
    ElMessage.success('导航主题已保存')
  } finally {
    savingTheme.value = false
  }
}

const loadAuthorSetting = async () => {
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

/* ---------- 博客轮播 ---------- */
let slideSeed = 0
const createSlide = (s = {}) => ({
  key: `slide-${++slideSeed}`,
  type: s.type || 'image',
  imageUrl: s.imageUrl || '',
  articleId: s.articleId ?? null,
  title: s.title || '',
  linkUrl: s.linkUrl || '',
  uploading: false
})

const loadCarouselSetting = async () => {
  try {
    const data = await adminGetCarouselSettingApi()
    slides.value = (Array.isArray(data?.slides) ? data.slides : []).map(createSlide)
    const articleSlides = slides.value.filter((s) => s.type === 'article' && s.articleId)
    for (const s of articleSlides) {
      if (articleOptions.value.some((o) => o.id === s.articleId)) continue
      let coverUrl = ''
      try {
        const detail = await adminGetArticleApi(s.articleId)
        coverUrl = detail?.article?.coverUrl || ''
      } catch (e) {
        // 详情读取失败时仍回填标题
      }
      articleOptions.value.push({ id: s.articleId, title: s.title || `文章 #${s.articleId}`, coverUrl })
    }
  } catch (e) {
    // 读取失败保持空列表
  }
}

const searchArticles = async (keyword) => {
  articleLoading.value = true
  try {
    const data = await adminGetArticlesApi({ page: 1, size: 20, status: 1, keyword: keyword || undefined })
    const merged = (data?.records || []).map((a) => ({ id: a.id, title: a.title, coverUrl: a.coverUrl || '' }))
    slides.value.forEach((s) => {
      if (s.type === 'article' && s.articleId && !merged.some((o) => o.id === s.articleId)) {
        const picked = articleOptions.value.find((o) => o.id === s.articleId)
        if (picked) merged.push(picked)
      }
    })
    articleOptions.value = merged
  } catch (e) {
    // 搜索失败保留原选项
  } finally {
    articleLoading.value = false
  }
}

const onArticlePick = (slide) => {
  const picked = articleOptions.value.find((o) => o.id === slide.articleId)
  if (!picked) return
  if (!slide.title.trim()) slide.title = picked.title
  if (picked.coverUrl) slide.imageUrl = picked.coverUrl
}

const onSlideTypeChange = (slide) => {
  if (slide.type !== 'article') slide.articleId = null
  if (slide.type !== 'link') slide.linkUrl = ''
}

const addSlide = () => {
  if (slides.value.length < 8) slides.value.push(createSlide())
}

const removeSlide = (index) => {
  slides.value.splice(index, 1)
}

const moveSlide = (index, dir) => {
  const target = index + dir
  if (target < 0 || target >= slides.value.length) return
  const list = slides.value
  ;[list[index], list[target]] = [list[target], list[index]]
}

const uploadSlideImage = async ({ file }, slide) => {
  slide.uploading = true
  try {
    const record = await uploadFileApi(file, 'carousel')
    slide.imageUrl = record.url
    ElMessage.success('图片已上传')
  } finally {
    slide.uploading = false
  }
}

const isHttpUrl = (url) => /^https?:\/\//.test(url || '')

const saveCarousel = async () => {
  for (let i = 0; i < slides.value.length; i++) {
    const s = slides.value[i]
    const no = `第 ${i + 1} 张轮播`
    if (!isHttpUrl(s.imageUrl.trim())) {
      ElMessage.warning(`${no}：请填写图片地址（https:// 开头）`)
      return
    }
    if (s.type === 'article' && !s.articleId) {
      ElMessage.warning(`${no}：请选择关联文章`)
      return
    }
    if (s.type !== 'image' && !s.title.trim()) {
      ElMessage.warning(`${no}：请填写标题`)
      return
    }
    if (s.type === 'link' && !isHttpUrl(s.linkUrl.trim())) {
      ElMessage.warning(`${no}：请填写外链地址（https:// 开头）`)
      return
    }
  }
  savingCarousel.value = true
  try {
    await adminSaveCarouselSettingApi({
      slides: slides.value.map((s) => ({
        type: s.type,
        imageUrl: s.imageUrl.trim(),
        articleId: s.type === 'article' ? s.articleId : null,
        title: s.title.trim(),
        linkUrl: s.type === 'link' ? s.linkUrl.trim() : ''
      }))
    })
    ElMessage.success('博客轮播已保存')
  } finally {
    savingCarousel.value = false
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

onMounted(() => {
  load()
  loadThemeSetting()
  loadAuthorSetting()
  loadCarouselSetting()
})
</script>

<style scoped>
.settings-page {
  max-width: 1180px;
  margin: 0 auto;
}

/* 页头 */
.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 22px;
  padding-bottom: 18px;
  border-bottom: 1px solid var(--xq-border);
}

.page-kicker {
  margin: 0 0 8px;
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.24em;
  color: var(--xq-amber);
}

.page-desc {
  margin: 0;
  font-size: 13.5px;
  color: var(--xq-text-secondary);
}

.page-preview-btn .arrow {
  margin-left: 6px;
  transition: transform 0.2s;
}

.page-preview-btn:hover .arrow {
  transform: translateX(3px);
}

/* 卡片 */
.settings-card {
  background: var(--xq-sheet);
  border: 1px solid var(--xq-border);
  border-radius: 12px;
  padding: 24px 28px 28px;
  box-shadow: 0 1px 2px rgba(32, 42, 36, 0.04);
}

.card-head {
  margin-bottom: 20px;
}

.card-kicker {
  display: inline-block;
  margin-bottom: 8px;
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.2em;
  color: var(--xq-amber);
}

.card-title {
  margin: 0 0 6px;
  font-size: 16.5px;
  font-weight: 700;
}

.card-sub {
  margin: 0;
  max-width: 640px;
  font-size: 13px;
  line-height: 1.65;
  color: var(--xq-text-secondary);
}

.hint {
  font-size: 12.5px;
  color: var(--xq-text-secondary);
}

/* Hero：表单 + 大预览 左右分栏 */
.hero-layout {
  display: grid;
  grid-template-columns: minmax(0, 0.92fr) minmax(0, 1.08fr);
  gap: 36px;
  align-items: start;
}

.hero-controls :deep(.el-form-item__label) {
  padding-bottom: 4px;
  font-weight: 600;
  color: var(--xq-ink);
}

.field-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.field-hint {
  margin: -8px 0 16px;
  font-size: 12.5px;
  line-height: 1.6;
  color: var(--xq-text-secondary);
}

.form-actions {
  display: flex;
  gap: 10px;
  margin-top: 4px;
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

.preview-hint {
  margin: 10px 2px 0;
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

/* 主题 / 作者 双列 */
.settings-grid {
  display: grid;
  grid-template-columns: minmax(0, 0.92fr) minmax(0, 1.08fr);
  gap: 20px;
  margin-top: 20px;
  align-items: start;
}

.nav-mini {
  display: flex;
  align-items: center;
  gap: 20px;
  height: 58px;
  padding: 0 18px;
  border: 1px solid var(--xq-line);
  border-radius: 8px;
  background: rgba(245, 241, 230, 0.9);
  color: var(--xq-ink);
  overflow: hidden;
  transition: background 0.2s, border-color 0.2s;
}

.nav-mini-links {
  display: flex;
  gap: 16px;
  font-size: 12.5px;
  color: var(--xq-ink-muted);
}

.nav-mini-links .on {
  color: var(--xq-ink);
  font-weight: 600;
  padding-bottom: 2px;
  border-bottom: 2px solid var(--xq-amber);
}

.nav-mini-user {
  margin-left: auto;
  font-size: 12px;
  color: var(--xq-ink-muted);
}

.nav-mini.mini-glass {
  background: rgba(14, 22, 17, 0.62);
  border-color: rgba(255, 253, 247, 0.16);
  backdrop-filter: blur(10px);
}

.nav-mini.mini-light {
  color: var(--xq-sheet);
}

.nav-mini.mini-light :deep(.brand-logo) {
  --brand-mark: var(--xq-sheet);
}

.nav-mini.mini-light .nav-mini-links,
.nav-mini.mini-light .nav-mini-user {
  color: rgba(255, 253, 247, 0.75);
}

.nav-mini.mini-light .nav-mini-links .on {
  color: var(--xq-sheet);
}

.theme-card :deep(.el-form) {
  margin-top: 16px;
}

.theme-card :deep(.el-form-item__label),
.author-settings-card :deep(.el-form-item__label) {
  padding-bottom: 4px;
  font-weight: 600;
  color: var(--xq-ink);
}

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

/* 博客轮播 */
.carousel-card {
  margin-top: 20px;
}

.slide-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.slide-item {
  display: grid;
  grid-template-columns: 152px minmax(0, 1fr) auto;
  gap: 16px;
  align-items: start;
  padding: 14px;
  border: 1px solid var(--xq-border);
  border-radius: 10px;
  background: rgba(245, 241, 230, 0.55);
}

.slide-thumb {
  position: relative;
  height: 86px;
  border-radius: 6px;
  overflow: hidden;
  border: 1px solid var(--xq-line);
  background: var(--xq-paper-deep);
}

.slide-thumb img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.thumb-empty {
  position: absolute;
  inset: 0;
  display: grid;
  place-items: center;
  font-size: 11px;
  letter-spacing: 0.18em;
  color: var(--xq-ink-muted);
}

.slide-order {
  position: absolute;
  top: 4px;
  left: 4px;
  padding: 1px 6px;
  border-radius: 3px;
  background: rgba(11, 20, 16, 0.62);
  font-size: 11px;
  letter-spacing: 0.08em;
  color: rgba(255, 253, 247, 0.9);
  font-variant-numeric: tabular-nums;
}

.slide-fields {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
}

.slide-row {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.slide-type {
  width: 128px;
  flex: none;
}

.slide-tip {
  margin: 0;
  font-size: 12px;
  color: var(--xq-amber);
}

.grow {
  flex: 1;
  min-width: 0;
}

.slide-ops {
  display: flex;
  flex-direction: column;
  align-items: stretch;
  gap: 2px;
}

.slide-ops :deep(.el-button) {
  margin-left: 0;
}

.carousel-empty {
  padding: 32px;
  border: 1px dashed var(--xq-line-strong);
  border-radius: 10px;
  text-align: center;
  font-size: 13px;
  color: var(--xq-text-secondary);
}

.carousel-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 16px;
}

@media (max-width: 1100px) {
  .hero-layout,
  .settings-grid {
    grid-template-columns: minmax(0, 1fr);
  }

  .hero-preview {
    position: static;
  }
}

@media (max-width: 640px) {
  .author-form-grid {
    grid-template-columns: minmax(0, 1fr);
  }

  .page-head {
    flex-direction: column;
    align-items: flex-start;
  }

  .slide-item {
    grid-template-columns: minmax(0, 1fr);
  }

  .slide-thumb {
    height: 130px;
  }

  .slide-ops {
    flex-direction: row;
  }
}
</style>
