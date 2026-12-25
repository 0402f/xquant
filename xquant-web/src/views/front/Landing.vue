<template>
  <section class="landing" :class="{ 'is-band': isBand, 'landing-full': clearNav }" :style="landingStyle">
    <video v-if="isVideo" class="landing-media" :src="hero.videoUrl" autoplay muted loop playsinline></video>
    <div v-if="isVideo || isImage" class="landing-mask"></div>
    <RidgeScene v-if="!isBand" />
    <div class="landing-center">
      <div class="landing-eyebrow" :style="exitStyle(0)"><span class="dot"></span>{{ heroText.eyebrow }}</div>
      <h1 class="landing-title" :style="exitStyle(1)">{{ heroText.title }}</h1>
      <p class="landing-slogan" :style="exitStyle(2)">{{ heroText.slogan }}</p>
      <div class="landing-actions" :style="exitStyle(2)" :inert="progress > .68">
        <router-link to="/blog">阅读博客 <span aria-hidden="true">→</span></router-link>
        <router-link to="/works">浏览作品</router-link>
      </div>
    </div>
    <div class="landing-scroll" :style="{ opacity: String(Math.max(0, 1 - progress * 1.8)) }" aria-hidden="true">
      <span>继续下滑</span>
      <i></i>
    </div>
  </section>

  <section ref="aboutRef" class="about" :class="{ 'in-view': aboutVisible }">
    <svg class="about-ridge" viewBox="0 0 900 240" aria-hidden="true">
      <path d="M0 228 L150 30 L270 140 L410 0 L540 155 L670 55 L760 155 L860 78 L900 100"
        fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" />
    </svg>

    <div class="xq-container about-inner">
      <header class="about-head">
        <p class="about-kicker reveal" style="--d: 0.05s"><span class="kicker-line"></span>{{ profileKicker }}</p>
        <h2 class="about-title">
          <span class="title-mask"><span class="title-line" style="--d: 0.18s">{{ profileTitle }}</span></span>
        </h2>
      </header>

      <div class="about-grid">
        <aside class="author-card">
          <div class="avatar-wrap reveal" style="--d: 0.32s">
            <span class="avatar-ring" aria-hidden="true"></span>
            <img v-if="author.avatarUrl && !avatarBroken" class="avatar" :src="author.avatarUrl" :alt="author.name"
              @error="avatarBroken = true" />
            <span v-else class="avatar avatar-fallback">{{ author.name?.[0] || 'R' }}</span>
          </div>
          <h3 class="author-name reveal" style="--d: 0.42s">{{ author.name }}</h3>
          <p v-if="author.role" class="author-role reveal" style="--d: 0.5s">{{ author.role }}</p>
          <p v-if="author.location" class="author-loc reveal" style="--d: 0.56s">{{ author.location }}</p>
          <ul v-if="author.tags?.length" class="author-tags">
            <li v-for="(tag, i) in author.tags" :key="tag" class="tag" :style="{ '--d': `${0.62 + i * 0.08}s` }">{{ tag }}</li>
          </ul>
        </aside>

        <div class="author-body">
          <p v-for="(para, i) in bioParas" :key="i" class="bio reveal" :style="{ '--d': `${0.5 + i * 0.12}s` }">{{ para }}</p>

          <div class="author-stats reveal" style="--d: 0.78s">
            <div class="stat">
              <strong>{{ articleTotal ?? '—' }}</strong>
              <span>篇文章</span>
            </div>
            <i class="stat-sep"></i>
            <div class="stat">
              <strong>{{ categoryTotal ?? '—' }}</strong>
              <span>个分类</span>
            </div>
            <i class="stat-sep"></i>
            <div class="stat">
              <strong>∞</strong>
              <span>持续前行</span>
            </div>
          </div>

          <div class="about-actions reveal" style="--d: 0.9s">
            <router-link to="/blog" class="about-btn">去博客看看 <span class="arrow">→</span></router-link>
            <button class="about-top" type="button" @click="backTop">回到顶部 ↑</button>
          </div>
        </div>
      </div>

      <section class="stack">
        <header class="stack-head">
          <div>
            <p class="about-kicker reveal" style="--d: 0.04s"><span class="kicker-line"></span>山脊栈 · STACK</p>
            <h2 class="about-title stack-title">
              <span class="title-mask"><span class="title-line" style="--d: 0.16s">工具与语言</span></span>
            </h2>
          </div>
          <p class="stack-hint reveal" style="--d: 0.3s">拖拽旋转 · DRAG TO SPIN</p>
        </header>
        <div class="stack-stage reveal" style="--d: 0.24s">
          <span class="stack-glow" aria-hidden="true"></span>
          <span class="stack-orbit" aria-hidden="true"></span>
          <div ref="sphereRef" class="stack-sphere"></div>
        </div>
      </section>

      <footer class="about-foot reveal" style="--d: 1s">
        <svg width="36" height="13" viewBox="0 0 36 13" aria-hidden="true">
          <path d="M1 11.5 L9 2 L14 7.5 L19 0.8 L24.5 11.5 L28.5 5 L35 11.5" fill="none" stroke="currentColor"
            stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" />
        </svg>
        <span>Ridge · 在知识山脊上，持续前行</span>
        <span class="foot-year">© {{ year }}</span>
      </footer>
    </div>
  </section>
</template>

<script setup>
import RidgeScene from '../../components/RidgeScene.vue'
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import TagCloud from 'TagCloud'
import { getArticlesApi, getAuthorSettingApi, getCategoriesApi } from '../../api'
import { themeState } from '../../stores/theme'
import { HERO_TEXT_DEFAULTS, heroState as hero, loadHero } from '../../stores/hero'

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
const clearNav = computed(
  () => themeState.navStyle === 'glass' && ['video', 'image'].includes(hero.type)
)

const aboutRef = ref(null)
const sphereRef = ref(null)
const progress = ref(0)
const aboutVisible = ref(false)
const reduceMotion = window.matchMedia?.('(prefers-reduced-motion: reduce)').matches ?? false

const EXIT = [
  { start: 0, rise: 30, blur: 4 },
  { start: 0.07, rise: 54, blur: 6 },
  { start: 0.15, rise: 40, blur: 4 }
]

function exitStyle(i) {
  const cfg = EXIT[i]
  const raw = Math.min(1, Math.max(0, (progress.value - cfg.start) / 0.62))
  const t = raw * raw * (3 - 2 * raw)
  if (reduceMotion) return { opacity: (1 - t).toFixed(3) }
  return {
    opacity: (1 - t).toFixed(3),
    transform: `translateY(${(-cfg.rise * t).toFixed(1)}px) scale(${(1 - 0.04 * t).toFixed(3)})`,
    filter: t > 0.02 ? `blur(${(cfg.blur * t).toFixed(1)}px)` : 'none'
  }
}

let rafPending = false
function onScroll() {
  if (rafPending) return
  rafPending = true
  requestAnimationFrame(() => {
    rafPending = false
    progress.value = Math.min(1, Math.max(0, window.scrollY / (window.innerHeight * 0.55)))
  })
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

let observer = null
let tagCloud = null

const SPHERE_TAGS = [
  'Java', 'Spring Boot', 'MyBatis', 'Vue 3', 'TypeScript', 'JavaScript',
  'Node.js', 'MySQL', 'Redis', 'Docker', 'Jenkins', 'Nginx',
  'Linux', 'Git', 'Python', 'Go', 'SQL', 'Kafka'
]

function initSphere() {
  if (!sphereRef.value) return
  tagCloud = TagCloud(sphereRef.value, SPHERE_TAGS, {
    radius: 230,
    initSpeed: 'slow',
    maxSpeed: 'fast',
    direction: 135,
    keep: true,
    containerClass: 'stack-cloud',
    itemClass: 'stack-tag'
  })
  if (reduceMotion) tagCloud.pause()
}

onMounted(() => {
  window.addEventListener('scroll', onScroll, { passive: true })
  loadHero()
  onScroll()
  initSphere()

  if (aboutRef.value) {
    observer = new IntersectionObserver(
      (entries) => {
        if (entries.some((entry) => entry.isIntersecting)) {
          aboutVisible.value = true
          observer.disconnect()
        }
      },
      { threshold: 0.14 }
    )
    observer.observe(aboutRef.value)
  }

  getAuthorSettingApi()
    .then((saved) => {
      if (saved && typeof saved === 'object') Object.assign(author, saved)
    })
    .catch(() => {})
  getArticlesApi({ page: 1, size: 1 })
    .then((data) => {
      articleTotal.value = data?.total ?? 0
    })
    .catch(() => {})
  getCategoriesApi()
    .then((cats) => {
      categoryTotal.value = Array.isArray(cats) ? cats.length : 0
    })
    .catch(() => {})
})

onBeforeUnmount(() => {
  window.removeEventListener('scroll', onScroll)
  observer?.disconnect()
  tagCloud?.destroy()
})
</script>

<style scoped>
.landing {
  position: sticky;
  top: 65px;
  z-index: 0;
  height: calc(100vh - 65px);
  min-height: 480px;
  overflow: hidden;
  background: var(--xq-paper-deep) center / cover no-repeat;
}

.landing.landing-full {
  top: 0;
  height: 100vh;
  margin-top: -65px;
  padding-top: 65px;
}

.landing-media {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.landing-mask {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(1100px 700px at 80% -12%, var(--xq-hero-glow), transparent 62%),
    var(--xq-hero-veil);
}

.landing:not(.is-band) {
  background:
    radial-gradient(circle at 79% 34%, #ec995d 0 4vmin, transparent 4.2vmin),
    radial-gradient(ellipse at 79% 38%, #ffc28766, transparent 33%),
    linear-gradient(#c9e0de, #fff7e5 52%, #e2cdb2);
}
html.xq-dark .landing:not(.is-band) {
  background:
    radial-gradient(circle at 79% 34%, #fff1cb 0 4vmin, transparent 4.2vmin),
    radial-gradient(ellipse at 79% 38%, #88bfc433, transparent 34%),
    linear-gradient(#101e2b, #213d45 60%, #131e22);
}
.landing:not(.is-band) .landing-center { padding-bottom: 15vh; }
.landing:not(.is-band) .landing-scroll { color: #fff; text-shadow: 0 1px 5px #102d2b; }
.landing-actions { display: flex; gap: 12px; margin-top: clamp(22px,5vh,44px); }
.landing-actions a {
  display: inline-flex;
  align-items: center;
  gap: 14px;
  padding: 12px 22px;
  font-size: 14px;
  font-weight: 600;
  border-radius: 30px;
  background: var(--xq-glass-bg-strong);
  backdrop-filter: var(--xq-glass-blur);
  color: var(--xq-ink);
  box-shadow: var(--xq-glass-shadow);
  transition: transform .2s;
}
.landing-actions a:first-child { background: #164c40; color: white; }
.landing-actions a:hover { transform: translateY(-3px); }
@media (max-width: 700px) {
  .landing:not(.is-band) { background-position: 0 -16vh, center, center; }
  .landing .landing-title { font-size: clamp(28px, 8vw, 44px); }
  .landing .landing-slogan { letter-spacing: .12em; font-size: 14px; }
}

.landing-center {
  position: relative;
  z-index: 1;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  text-align: center;
  padding: 0 24px;
}

.landing-eyebrow,
.landing-title,
.landing-slogan {
  will-change: transform, opacity, filter;
}

.landing-eyebrow {
  display: flex;
  align-items: center;
  gap: 9px;
  font-family: var(--xq-art);
  font-size: 13px;
  letter-spacing: 0.26em;
  color: var(--xq-ink-muted);
  margin-bottom: 22px;
}

.landing-eyebrow .dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--xq-amber);
}

.landing-title {
  margin: 0 0 20px;
  font-family: var(--xq-art);
  font-size: clamp(42px, 6.4vw, 72px);
  font-weight: 700;
  line-height: 1.2;
  letter-spacing: 0.05em;
  color: var(--xq-ink);
}

.landing-slogan {
  margin: 0;
  font-family: var(--xq-art);
  font-size: 16px;
  letter-spacing: 0.36em;
  color: var(--xq-ink-muted);
}

.is-band .landing-title {
  color: #fffdf7;
  text-shadow: 0 2px 28px rgba(14, 22, 17, 0.55), 0 1px 4px rgba(14, 22, 17, 0.4);
}

.is-band .landing-slogan,
.is-band .landing-eyebrow {
  color: rgba(255, 253, 247, 0.88);
  text-shadow: 0 1px 12px rgba(14, 22, 17, 0.5);
}

.landing-scroll {
  position: absolute;
  left: 50%;
  bottom: 22px;
  transform: translateX(-50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  font-size: 11px;
  letter-spacing: 0.32em;
  color: rgba(32, 42, 36, 0.48);
  pointer-events: none;
  user-select: none;
}

.is-band .landing-scroll {
  color: rgba(255, 253, 247, 0.55);
}

.landing-scroll i {
  position: relative;
  width: 1px;
  height: 44px;
  background: linear-gradient(180deg, currentColor, transparent);
  opacity: 0.8;
}

.landing-scroll i::after {
  content: '';
  position: absolute;
  left: 50%;
  top: -5px;
  width: 5px;
  height: 5px;
  margin-left: -2.5px;
  border-radius: 50%;
  background: var(--xq-amber);
  animation: scroll-dot 2.1s cubic-bezier(0.45, 0, 0.55, 1) infinite;
}

@keyframes scroll-dot {
  0% {
    transform: translateY(0);
    opacity: 0;
  }
  18% {
    opacity: 1;
  }
  72% {
    opacity: 1;
  }
  100% {
    transform: translateY(44px);
    opacity: 0;
  }
}

.about {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  margin-top: -30px;
  border-radius: 26px 26px 0 0;
  padding: 86px 0 34px;
  overflow: hidden;
  color: var(--xq-cover-ink-soft);
  background:
    radial-gradient(1100px 520px at 84% -12%, var(--xq-cover-glow-green), transparent 62%),
    radial-gradient(900px 420px at -10% 110%, var(--xq-cover-glow-amber), transparent 60%),
    var(--xq-cover-bg);
  box-shadow: var(--xq-cover-elevation);
}

.about::before {
  content: '';
  position: absolute;
  inset: 0 0 auto;
  height: 1px;
  background: linear-gradient(90deg, transparent, var(--xq-cover-line-strong), transparent);
}

.about-ridge {
  position: absolute;
  right: -6%;
  bottom: -40px;
  width: min(920px, 90vw);
  color: var(--xq-cover-ridge);
  pointer-events: none;
}

.about-inner {
  position: relative;
  flex: 1;
  width: 100%;
  display: flex;
  flex-direction: column;
}

.about-kicker {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 0;
  font-family: var(--xq-art);
  font-size: 12.5px;
  letter-spacing: 0.34em;
  color: var(--xq-cover-ink-muted);
}

.kicker-line {
  display: inline-block;
  width: 34px;
  height: 1px;
  background: var(--xq-amber);
}

.about-title {
  margin: 26px 0 0;
  font-family: var(--xq-art);
  font-size: clamp(34px, 4.6vw, 58px);
  font-weight: 700;
  letter-spacing: 0.06em;
  line-height: 1.3;
  color: var(--xq-cover-ink);
}

.title-mask {
  display: block;
  overflow: hidden;
  padding-bottom: 4px;
}

.title-line {
  display: inline-block;
  padding-bottom: 2px;
  transform: translateY(112%);
  transition: transform 1s cubic-bezier(0.22, 0.61, 0.36, 1);
  transition-delay: var(--d, 0s);
}

.in-view .title-line {
  transform: translateY(0);
}

.about-grid {
  display: grid;
  grid-template-columns: 280px 1fr;
  gap: 84px;
  align-items: start;
  margin-top: 54px;
  margin-bottom: 56px;
}

.avatar-wrap {
  position: relative;
  width: 128px;
  height: 128px;
  margin-bottom: 26px;
  clip-path: circle(0% at 50% 50%);
  transition: opacity 0.8s ease, transform 0.9s cubic-bezier(0.22, 0.61, 0.36, 1),
    clip-path 1s cubic-bezier(0.5, 0, 0.2, 1);
  transition-delay: var(--d, 0s);
}

.in-view .avatar-wrap {
  clip-path: circle(76% at 50% 50%);
}

.avatar {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 128px;
  height: 128px;
  border-radius: 50%;
  overflow: hidden;
  object-fit: cover;
  border: 1px solid var(--xq-cover-line-strong);
  background: rgba(20, 83, 45, 0.55);
  color: #fffdf7;
  font-family: var(--xq-art);
  font-size: 50px;
}

.avatar-fallback {
  font-style: italic;
}

.avatar-ring {
  position: absolute;
  inset: -12px;
  border: 1px dashed var(--xq-cover-line-strong);
  border-radius: 50%;
  animation: ring-spin 50s linear infinite;
}

.avatar-ring::after {
  content: '';
  position: absolute;
  top: -2.5px;
  left: 50%;
  width: 5px;
  height: 5px;
  margin-left: -2.5px;
  border-radius: 50%;
  background: var(--xq-amber);
}

@keyframes ring-spin {
  to {
    transform: rotate(360deg);
  }
}

.author-name {
  margin: 0 0 10px;
  font-family: var(--xq-art);
  font-size: 28px;
  letter-spacing: 0.08em;
  color: var(--xq-cover-ink);
}

.author-role {
  margin: 0 0 6px;
  font-family: var(--xq-art);
  font-size: 14.5px;
  letter-spacing: 0.08em;
  color: var(--xq-cover-ink-muted);
}

.author-loc {
  margin: 0;
  font-family: var(--xq-art);
  font-size: 13px;
  letter-spacing: 0.12em;
  color: var(--xq-cover-ink-faint);
}

.author-tags {
  list-style: none;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin: 22px 0 0;
  padding: 0;
}

.tag {
  font-family: var(--xq-art);
  font-size: 12.5px;
  letter-spacing: 0.1em;
  padding: 5px 12px;
  border-radius: 999px;
  border: 1px solid var(--xq-cover-line-strong);
  color: var(--xq-cover-ink-muted);
  opacity: 0;
  transform: translateY(10px) scale(0.94);
  transition: opacity 0.6s ease, transform 0.7s cubic-bezier(0.22, 0.61, 0.36, 1);
  transition-delay: var(--d, 0s);
}

.in-view .tag {
  opacity: 1;
  transform: none;
}

.bio {
  max-width: 640px;
  margin: 0 0 22px;
  font-family: var(--xq-art);
  font-size: 16.5px;
  line-height: 2.05;
  letter-spacing: 0.03em;
  color: var(--xq-cover-ink-soft);
}

.bio:first-child::first-letter {
  float: left;
  margin: 8px 12px 0 0;
  font-family: var(--xq-art);
  font-size: 52px;
  line-height: 0.9;
  color: var(--xq-amber);
}

.author-stats {
  display: flex;
  align-items: center;
  gap: 30px;
  margin-top: 34px;
}

.stat {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.stat strong {
  font-family: var(--xq-art);
  font-size: 34px;
  font-weight: 700;
  line-height: 1;
  color: var(--xq-cover-ink);
}

.stat span {
  font-family: var(--xq-art);
  font-size: 12.5px;
  letter-spacing: 0.16em;
  color: var(--xq-cover-ink-faint);
}

.stat-sep {
  width: 1px;
  height: 36px;
  background: var(--xq-cover-line);
}

.about-actions {
  display: flex;
  align-items: center;
  gap: 22px;
  margin-top: 40px;
}

.about-btn {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  padding: 12px 26px;
  border: 1px solid var(--xq-cover-line-strong);
  color: var(--xq-cover-ink);
  font-family: var(--xq-art);
  font-size: 14px;
  letter-spacing: 0.16em;
  transition: background 0.25s, color 0.25s, border-color 0.25s;
}

.about-btn .arrow {
  transition: transform 0.25s;
}

.about-btn:hover {
  background: var(--xq-cover-btn-hover-bg);
  border-color: var(--xq-cover-btn-hover-bg);
  color: var(--xq-cover-btn-hover-ink);
}

.about-btn:hover .arrow {
  transform: translateX(4px);
}

.about-top {
  padding: 8px 2px;
  border: none;
  background: none;
  color: var(--xq-cover-ink-muted);
  font-family: var(--xq-art);
  font-size: 13.5px;
  letter-spacing: 0.16em;
  cursor: pointer;
  transition: color 0.2s;
}

.about-top:hover {
  color: var(--xq-cover-ink);
}

.about-foot {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: auto;
  padding-top: 24px;
  border-top: 1px solid var(--xq-cover-line);
  color: var(--xq-cover-ink-faint);
  font-family: var(--xq-art);
  font-size: 12.5px;
  letter-spacing: 0.1em;
}

.about-foot svg {
  color: var(--xq-cover-ink-muted);
}

.foot-year {
  margin-left: auto;
}

/* ---------- 山脊栈 · 3D 标签球 ---------- */
.stack {
  margin: 8px 0 64px;
}

.stack-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
}

.stack-title {
  font-size: clamp(26px, 3.4vw, 42px);
}

.stack-hint {
  margin: 0 0 8px;
  font-family: var(--xq-art);
  font-size: 12px;
  letter-spacing: 0.3em;
  color: var(--xq-cover-ink-faint);
  white-space: nowrap;
}

.stack-stage {
  position: relative;
  height: 570px;
  margin-top: 26px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stack-glow {
  position: absolute;
  left: 50%;
  top: 50%;
  width: 640px;
  height: 640px;
  transform: translate(-50%, -50%);
  border-radius: 50%;
  background: radial-gradient(circle, var(--xq-stack-glow), transparent 68%);
  pointer-events: none;
}

.stack-orbit {
  position: absolute;
  left: 50%;
  top: 50%;
  width: 560px;
  height: 560px;
  margin: -280px 0 0 -280px;
  border: 1px dashed var(--xq-cover-line);
  border-radius: 50%;
  animation: ring-spin 70s linear infinite;
  pointer-events: none;
}

.stack-orbit::after {
  content: '';
  position: absolute;
  top: 50%;
  right: -3px;
  width: 6px;
  height: 6px;
  margin-top: -3px;
  border-radius: 50%;
  background: var(--xq-amber);
  opacity: 0.8;
}

.stack-sphere {
  position: relative;
  z-index: 1;
  width: 460px;
  height: 460px;
  cursor: grab;
}

.stack-sphere:active {
  cursor: grabbing;
}

.stack-sphere :deep(.stack-tag) {
  font-family: var(--xq-art);
  letter-spacing: 0.06em;
  white-space: nowrap;
  user-select: none;
  color: var(--xq-cover-ink-soft);
  transition: color 0.2s;
}

.stack-sphere :deep(.stack-tag:nth-child(4n + 1)) {
  font-size: 18px;
  font-weight: 700;
}

.stack-sphere :deep(.stack-tag:nth-child(4n + 2)) {
  font-size: 15px;
}

.stack-sphere :deep(.stack-tag:nth-child(4n + 3)) {
  font-size: 12.5px;
  color: var(--xq-cover-tag-amber);
}

.stack-sphere :deep(.stack-tag:nth-child(4n)) {
  font-size: 14px;
  color: var(--xq-cover-tag-green);
}

.stack-sphere :deep(.stack-tag:hover) {
  color: var(--xq-cover-ink);
}

.reveal {
  opacity: 0;
  transform: translateY(26px);
  transition: opacity 0.8s ease, transform 0.9s cubic-bezier(0.22, 0.61, 0.36, 1);
  transition-delay: var(--d, 0s);
}

.in-view .reveal {
  opacity: 1;
  transform: translateY(0);
}

@media (max-width: 860px) {
  .about {
    margin-top: -22px;
    border-radius: 20px 20px 0 0;
    padding: 64px 0 30px;
  }

  .about-grid {
    grid-template-columns: 1fr;
    gap: 42px;
    margin-top: 40px;
    margin-bottom: 40px;
  }

  .avatar-wrap,
  .avatar {
    width: 96px;
    height: 96px;
  }

  .avatar {
    font-size: 36px;
  }

  .avatar-wrap {
    margin-bottom: 20px;
  }

  .author-stats {
    gap: 22px;
  }

  .stat strong {
    font-size: 26px;
  }

  .about-actions {
    flex-wrap: wrap;
    gap: 14px;
  }

  .bio {
    font-size: 14.5px;
    line-height: 1.95;
  }

  .about-foot {
    flex-wrap: wrap;
  }

  .stack {
    margin-bottom: 48px;
  }

  .stack-head {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .stack-hint {
    margin: 0;
  }

  .stack-stage {
    height: 470px;
  }

  .stack-sphere {
    transform: scale(0.72);
  }

  .stack-glow {
    width: 520px;
    height: 520px;
  }

  .stack-orbit {
    width: 440px;
    height: 440px;
    margin: -220px 0 0 -220px;
  }
}

@media (max-width: 640px) {
  .landing-slogan {
    letter-spacing: 0.24em;
  }

  .stack-stage {
    height: 360px;
  }

  .stack-sphere {
    transform: scale(0.56);
  }

  .stack-glow {
    width: 420px;
    height: 420px;
  }

  .stack-orbit {
    width: 330px;
    height: 330px;
    margin: -165px 0 0 -165px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .reveal,
  .tag,
  .avatar-wrap {
    clip-path: none;
    opacity: 1;
    transform: none;
    transition: none;
  }

  .title-line {
    transform: none;
    transition: none;
  }

  .avatar-ring {
    animation: none;
  }

  .stack-orbit {
    animation: none;
  }

  .landing-scroll i::after {
    animation: none;
  }
}
</style>
