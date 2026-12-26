<template>
  <div v-loading="loading">
    <section class="settings-card carousel-card">
      <header class="card-head">
        <span class="card-kicker">04 · BLOG CAROUSEL</span>
        <h3 class="card-title">博客轮播图</h3>
        <p class="card-sub">最多添加 8 张，按列表顺序播放。站内文章直达详情，外链在新窗口打开，纯图片仅展示。</p>
      </header>

      <div v-if="slides.length" class="slide-list">
        <article v-for="(slide, i) in slides" :key="slide.key" class="slide-item">
          <div class="slide-thumb">
            <MediaThumb v-if="slide.imageUrl" :src="slide.imageUrl" :alt="slide.title || '轮播图'" />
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
import MediaThumb from '../MediaThumb.vue'
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  adminGetArticleApi, adminGetArticlesApi, adminGetCarouselSettingApi, adminSaveCarouselSettingApi, uploadFileApi
} from '../../../api'

const loading = ref(false)
const savingCarousel = ref(false)
const slides = ref([])
const articleOptions = ref([])
const articleLoading = ref(false)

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

const load = async () => {
  loading.value = true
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
  } finally {
    loading.value = false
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

onMounted(load)
</script>

<style scoped>
.slide-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.slide-item {
  display: grid;
  grid-template-columns: clamp(152px, 18vw, 276px) minmax(0, 1fr) auto;
  gap: 16px;
  align-items: start;
  padding: 14px;
  border: 1px solid var(--xq-border);
  border-radius: 10px;
  background: #f5f8fe;
}

.slide-thumb {
  position: relative;
  aspect-ratio: 16/9;
  border-radius: 6px;
  overflow: hidden;
  border: 1px solid var(--xq-line);
  background: var(--xq-paper-deep);
}

.slide-order { pointer-events: none; }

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
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 16px;
}

@media (max-width: 640px) {
  .slide-item {
    grid-template-columns: minmax(0, 1fr);
  }

  .slide-thumb {
    width: 100%;
    max-height: 180px;
  }

  .slide-ops {
    flex-direction: row;
  }
}
</style>
