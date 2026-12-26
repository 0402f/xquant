<template>
  <section class="landing" :style="landingStyle" :class="{ custom: isBand }">
    <video v-if="isVideo" class="landing-media" :src="hero.videoUrl" autoplay muted loop playsinline></video>
    <div class="landing-inner">
      <div class="landing-copy">
        <div class="eyebrow"><i></i>{{ heroText.eyebrow }}</div>
        <h1>{{ heroText.title }}</h1>
        <p>{{ heroText.slogan }}</p>
        <div class="actions">
          <router-link v-if="showBlog" to="/blog">阅读博客 <el-icon><Right /></el-icon></router-link>
          <button type="button" @click="showProfile"><el-icon><User /></el-icon>关于我</button>
        </div>
      </div>
      <ExploreDock />
      <button class="scroll" aria-label="继续浏览" type="button" @click="showProfile">
        <el-icon><ArrowDown /></el-icon>
      </button>
    </div>
  </section>

  <section ref="aboutRef" class="about xq-container">
    <div class="about-head">
      <p class="eyebrow"><i></i>{{ profileKicker }}</p>
      <h2>{{ profileTitle }}</h2>
    </div>
    <div class="profile-grid">
      <div class="profile glass">
        <div class="identity">
          <img v-if="author.avatarUrl && !avatarBroken" :src="author.avatarUrl" :alt="author.name" @error="avatarBroken = true" />
          <span v-else class="initial">{{ author.name?.[0] || 'R' }}</span>
          <div>
            <h3>{{ author.name }}</h3>
            <span>{{ [author.role, author.location].filter(Boolean).join(' · ') }}</span>
          </div>
        </div>
        <p v-for="(para,i) in bioParas" :key="i">{{ para }}</p>
        <div class="tags"><span v-for="tag in author.tags" :key="tag">{{ tag }}</span></div>
        <div v-if="showBlog" class="stats">
          <router-link to="/blog" v-if="articleTotal !== null"><b>{{ articleTotal }}</b> 篇文章</router-link>
          <router-link to="/blog" v-if="categoryTotal !== null"><b>{{ categoryTotal }}</b> 个分类</router-link>
        </div>
      </div>
      <section class="stack glass">
        <h3>工具与语言</h3>
        <div v-if="reduceMotion" class="stack-list tags">
          <span v-for="tag in SPHERE_TAGS" :key="tag">{{ tag }}</span>
        </div>
        <div v-else ref="sphereRef" class="sphere"></div>
      </section>
    </div>
    <section v-if="showBlog && posts.length" class="recent">
      <header><h2>文章选读</h2><router-link to="/blog">全部文章 →</router-link></header>
      <router-link v-for="post in posts" :key="post.id" :to="'/article/' + post.id" class="entry glass">
        <img v-if="post.coverUrl" :src="post.coverUrl" alt="" loading="lazy" />
        <div><h3>{{ post.title }}</h3><p v-if="post.summary">{{ post.summary }}</p></div>
        <el-icon><Right /></el-icon>
      </router-link>
    </section>
    <footer><span>© {{ year }} Ridge</span><button type="button" @click="backTop">回到顶部 ↑</button></footer>
  </section>
</template>

<script setup>
import ExploreDock from '../../components/ExploreDock.vue'
import { ArrowDown, Right, User } from '@element-plus/icons-vue'
import { computed, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import TagCloud from 'TagCloud'
import { getArticlesApi, getAuthorSettingApi, getCategoriesApi } from '../../api'
import { HERO_TEXT_DEFAULTS, heroState as hero, loadHero } from '../../stores/hero'
import { isTabVisible } from '../../stores/theme'

const heroText = computed(() => ({
  eyebrow: hero.eyebrow || HERO_TEXT_DEFAULTS.eyebrow,
  title: hero.title || HERO_TEXT_DEFAULTS.title,
  slogan: hero.slogan || HERO_TEXT_DEFAULTS.slogan
}))

const isVideo = computed(() => hero.type === 'video' && !!hero.videoUrl)
const isImage = computed(() => hero.type === 'image' && !!hero.imageUrl)
const isBand = computed(() => isVideo.value || isImage.value || (hero.type === 'color' && !!hero.color))
const heroBgUrl = computed(() => {
  const url = hero.imageUrl || ''
  return url.includes('aliyuncs.com') && !url.includes('x-oss-process')
    ? `${url}?x-oss-process=image/resize,w_1920/format,webp/quality,q_80`
    : url
})
const landingStyle = computed(() => {
  if (hero.type === 'color' && hero.color) return { background: hero.color }
  if (isImage.value) return { backgroundImage: `url("${heroBgUrl.value}")` }
  return {}
})

const showBlog = computed(() => isTabVisible('blog'))
const posts = ref([])
const aboutRef = ref(null)
const sphereRef = ref(null)
const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches

function showProfile() {
  aboutRef.value?.scrollIntoView({ behavior: reduceMotion ? 'auto' : 'smooth' })
}

const author = reactive({
  name: '山脊主人',
  role: '记录技术与思考的人',
  location: '',
  avatarUrl: '',
  bio: '这里记录技术实践与日常思考。\n\n写作是把散落的想法钉在山脊上的过程——每一篇文章，都是一段向上的路。',
  tags: ['技术', '思考', '记录'],
  profileKicker: '',
  profileTitle: ''
})
const avatarBroken = ref(false)
const profileKicker = computed(() => author.profileKicker || '山脊档案 · PROFILE')
const profileTitle = computed(() => author.profileTitle || '在山脊上写作的人')
const articleTotal = ref(null)
const categoryTotal = ref(null)
const year = new Date().getFullYear()

const bioParas = computed(() =>
  (author.bio || '').split(/\n+/).map((s) => s.trim()).filter(Boolean)
)

function backTop() {
  window.scrollTo({ top: 0, behavior: reduceMotion ? 'auto' : 'smooth' })
}

let tagCloud = null
let visibility = null

const SPHERE_TAGS = [
  'Java', 'Spring Boot', 'MyBatis', 'Vue 3', 'TypeScript', 'JavaScript',
  'Node.js', 'MySQL', 'Redis', 'Docker', 'Jenkins', 'Nginx',
  'Linux', 'Git', 'Python', 'Go', 'SQL', 'Kafka'
]

function initSphere() {
  if (!sphereRef.value) return
  tagCloud = TagCloud(sphereRef.value, SPHERE_TAGS, {
    radius: Math.min(176, sphereRef.value.clientWidth / 2 - 22),
    initSpeed: 'slow',
    maxSpeed: 'fast',
    direction: 135,
    keep: true,
    containerClass: 'stack-cloud',
    itemClass: 'stack-tag'
  })
  visibility = new IntersectionObserver(([entry]) => {
    if (entry.isIntersecting) tagCloud.resume()
    else tagCloud.pause()
  })
  visibility.observe(sphereRef.value)
}

onMounted(() => {
  loadHero()
  initSphere()
  getAuthorSettingApi()
    .then((saved) => {
      if (saved && typeof saved === 'object') Object.assign(author, saved)
    })
    .catch(() => {})
})

watch(showBlog, visible => {
  if (!visible) return
  getArticlesApi({ page: 1, size: 3 })
    .then((data) => {
      articleTotal.value = data?.total ?? 0
      posts.value = data?.records || []
    })
    .catch(() => {})
  getCategoriesApi()
    .then((cats) => {
      categoryTotal.value = Array.isArray(cats) ? cats.length : 0
    })
    .catch(() => {})
}, { immediate: true })

onBeforeUnmount(() => {
  visibility?.disconnect()
  tagCloud?.destroy()
})
</script>

<style scoped>
.landing {
  position: relative;
  isolation: isolate;
  margin-top: -65px;
  color: white;
  background: #183358 url('/ridge.webp') 55% center / cover no-repeat;
}
.landing-media, .landing::before {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  z-index: -2;
}
.landing:not(.custom) { background-color: #315a75; background-blend-mode: luminosity; }
.landing::before {
  content: '';
  z-index: -1;
  background: linear-gradient(90deg, #071e3a85, #17395455 55%, #17485b55),
    linear-gradient(#102f4c55, #12384c38 40%, #092c404d 75%, #061c344f);
}
.landing.custom::before { background: linear-gradient(110deg, #03173794, #0e254435 80%), #001e3714; }
html.xq-dark .landing::before {
  background: linear-gradient(105deg, #00082099, #040a2852), linear-gradient(transparent, #03091a80);
}
.landing-inner {
  width: var(--page-width);
  margin: auto;
  min-height: max(640px, 100svh);
  display: grid;
  grid-template-rows: 1fr auto auto;
  padding-top: 100px;
}
.landing-copy { align-self: center; padding: 48px 0; text-shadow: 0 3px 22px #04173744; }
.eyebrow { display: flex; align-items: center; gap: 14px; font-size: 13px; font-weight: 600; letter-spacing: .2em; }
.eyebrow i { width: 38px; height: 2px; background: currentColor; }
h1, h2, h3, p { margin: 0; overflow-wrap: anywhere; }
h1 {
  margin: 23px 0 18px;
  max-width: 14em;
  font-size: clamp(48px, 5.1vw, 80px);
  line-height: 1.18;
  font-weight: 700;
  text-wrap: balance;
}
.landing-copy p { font-size: clamp(17px, 1.38vw, 22px); letter-spacing: .1em; line-height: 1.6; }
button { border: 0; background: none; font: inherit; color: inherit; cursor: pointer; }
.actions { margin-top: clamp(28px, 5vh, 46px); display: flex; gap: 14px; }
.actions > * {
  display: inline-flex;
  align-items: center;
  gap: 11px;
  height: 50px;
  justify-content: center;
  padding: 0 26px;
  border-radius: 30px;
  font-weight: 600;
  font-size: 15px;
  text-shadow: none;
  transition: transform .25s, box-shadow .25s;
  box-shadow: 0 5px 24px #0a234129;
}
.actions .el-icon { font-size: 18px; }
.actions a { background: white; color: #152e52; }
.actions button { background: #ffffff21; border: 1px solid #ffffff75; backdrop-filter: blur(20px); }
.actions > :hover { transform: translateY(-3px); box-shadow: 0 10px 28px #07183755; }
.scroll { height: clamp(54px, 9vh, 98px); width: 58px; margin: auto; font-size: 22px; display: grid; place-items: center; }
.about { scroll-margin-top: 0; padding-block: clamp(84px, 7vw, 104px) 32px; }
.about .eyebrow, .recent a:not(.entry) { color: var(--xq-primary); }
h2 { margin: 14px 0 26px; font-size: clamp(26px, 3vw, 38px); }
.profile-grid { display: grid; grid-template-columns: 1.3fr 1fr; gap: 24px; }
.profile, .stack { padding: clamp(22px, 3vw, 42px); min-width: 0; }
.profile { display: flex; flex-direction: column; gap: 17px; justify-content: center; }
.identity, .stats, .tags, header, footer, .entry { display: flex; align-items: center; gap: 16px; }
.identity { margin-bottom: 10px; }
.identity img, .initial {
  flex: none;
  display: grid; place-items: center;
  width: 70px; height: 70px; border-radius: 50%; object-fit: cover;
  font-size: 26px; color: white; background: linear-gradient(#173b5966, #173b5966), #375fba url('/ridge.webp') center / cover;
}
.identity div span { display: block; margin-top: 6px; font-size: 14px; color: var(--xq-ink-muted); }
.about p:not(.eyebrow) { color: var(--xq-ink-soft); line-height: 1.85; }
.tags { flex-wrap: wrap; gap: 8px; }
.tags span { padding: 6px 12px; border-radius: 30px; background: var(--xq-explore-bg); color: var(--xq-primary); font-size: 13px; }
.stats { font-size: 14px; gap: 26px; color: var(--xq-ink-muted); }
.stats b { font-size: 24px; color: var(--xq-ink); }
.stack { overflow: hidden; background-image: radial-gradient(closest-side, var(--xq-stack-glow), transparent); }
.stack-list { margin-top: 24px; }
.sphere { display: grid; place-items: center; color: var(--xq-primary); min-height: 270px; }
.sphere :deep(.stack-tag) { white-space: nowrap; font-weight: 600; }
.recent { margin-top: 56px; }
header, footer { justify-content: space-between; }
.entry { padding: 16px 24px; margin-bottom: 12px; transition: transform .25s; }
.entry:hover { transform: translateY(-3px); }
.entry img { width: 100px; height: 76px; object-fit: cover; border-radius: 14px; }
.entry div { min-width: 0; flex: 1; }
.entry p { margin-top: 6px; font-size: 14px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
footer { margin-top: 48px; font-size: 14px; color: var(--xq-ink-muted); }
@media (max-width: 800px) {
  .profile-grid { grid-template-columns: 1fr; }
  .landing { background-position: 78% center; }
  .landing-inner { padding-top: 82px; }
  .landing-copy { padding-top: 100px; }
}
@media (max-width: 600px) {
  .landing::before { background: linear-gradient(#071d521f 15%, #02194277 49%, #04214442); }
  .landing-copy { text-align: center; }
  .landing-copy .eyebrow, .actions { justify-content: center; }
  .landing-copy .eyebrow::after { content: ''; width: 38px; height: 2px; background: currentColor; }
  h1 { font-size: 10vw; margin: 16px 0; }
  .landing-copy p { font-size: 16px; }
  .actions > * { padding-inline: 18px; height: 46px; font-size: 14px; }
  .entry { padding: 14px; gap: 12px; }
  .entry img { width: 65px; height: 65px; }
  .entry h3 { font-size: 16px; }
}
</style>
