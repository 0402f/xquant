<template>
  <div class="front-layout">
    <header class="site-header" :class="headerClass" :style="headerStyle">
      <div class="xq-container header-inner">
        <router-link to="/" class="brand">
          <BrandLogo />
        </router-link>
        <nav class="nav">
          <router-link to="/" class="nav-link" :class="{ 'is-active': isLanding }">首页</router-link>
          <router-link to="/blog" class="nav-link" :class="{ 'is-active': isBlogRoute }">博客</router-link>
          <router-link to="/works" class="nav-link">作品</router-link>
          <router-link to="/gallery" class="nav-link">画廊</router-link>
          <router-link to="/music" class="nav-link">音乐</router-link>
          <router-link to="/moments" class="nav-link">说说</router-link>
          <router-link to="/friends" class="nav-link">友链</router-link>
        </nav>
        <div class="user-area">
          <el-tooltip :content="isDark ? '切换到浅色主题' : '切换到深色主题'" placement="bottom" :show-after="360" :disabled="!canHover">
            <button
              type="button"
              class="theme-toggle"
              :class="{ 'is-dark': isDark }"
              :aria-label="isDark ? '切换到浅色主题' : '切换到深色主题'"
              :aria-pressed="isDark"
              @click="onToggleColorMode"
            >
              <span class="theme-toggle-core" aria-hidden="true">
                <el-icon class="tt-icon tt-sun"><Sunny /></el-icon>
                <el-icon class="tt-icon tt-moon"><Moon /></el-icon>
              </span>
            </button>
          </el-tooltip>
          <el-button v-if="store.isAdmin" text class="admin-entry" @click="$router.push('/admin')">
            管理后台
          </el-button>
          <template v-if="store.isLogin">
            <el-dropdown @command="handleCommand">
              <span class="user-chip">
                <el-avatar :size="26" :src="store.user?.avatar">{{ store.user?.nickname?.[0] || 'U' }}</el-avatar>
                <span class="user-name">{{ store.user?.nickname || store.user?.username }}</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button text class="login-entry" @click="openAuthDialog('login')">登录</el-button>
            <el-button type="primary" size="small" class="register-btn" @click="openAuthDialog('register')">
              注册
            </el-button>
          </template>
          <HeaderMusic />
        </div>
      </div>
    </header>

    <main class="site-main">
      <router-view />
    </main>

    <footer v-if="!route.meta.landing && !route.meta.hideFooter" class="site-footer">
      <div class="xq-container footer-inner">
        <svg class="footer-ridge" width="36" height="13" viewBox="0 0 36 13" aria-hidden="true">
          <path d="M1 11.5 L9 2 L14 7.5 L19 0.8 L24.5 11.5 L28.5 5 L35 11.5" fill="none"
            stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" />
        </svg>
        <div class="footer-text">Ridge · 在知识山脊上，持续前行</div>
        <div class="footer-sub">Powered by Spring Boot + Vue 3</div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Moon, Sunny } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { openAuthDialog } from '../stores/authDialog'
import { themeState, loadTheme } from '../stores/theme'
import { heroState, loadHero } from '../stores/hero'
import { colorMode, toggleColorMode } from '../stores/colorMode'
import BrandLogo from '../components/BrandLogo.vue'
import HeaderMusic from '../components/HeaderMusic.vue'

const store = useUserStore()
const router = useRouter()
const route = useRoute()
// 触屏设备没有鼠标移出事件，tooltip 会在点按后一直悬挂，直接禁用
const canHover = !(window.matchMedia?.('(hover: none)').matches ?? false)
const isBlogRoute = computed(() => ['blog', 'article'].includes(route.name))
// 深色报头元素：博客页取 .band，文章页取 .cover-band，画廊页取 .memoir-bar，友链页取 .friends-bar，作品页取 .works-bar，音乐页取 .sound-bar
const bandSelector = computed(() => ({ blog: '.band', article: '.cover-band', gallery: '.memoir-bar', friends: '.friends-bar', works: '.works-bar', music: '.sound-bar' }[route.name] || null))

const bandBottom = ref(-1)
const landingCovered = ref(false)
const refreshBand = () => {
  if (isLanding.value) {
    const about = document.querySelector('.about')
    landingCovered.value = !!about && about.getBoundingClientRect().top <= 64
    return
  }
  const band = bandSelector.value ? document.querySelector(bandSelector.value) : null
  bandBottom.value = band ? band.getBoundingClientRect().bottom : -1
}
const onViewportChange = () => {
  refreshBand()
}

onMounted(() => {
  loadTheme()
  if (isLanding.value) loadHero()
  refreshBand()
  window.addEventListener('scroll', onViewportChange, { passive: true })
  window.addEventListener('resize', onViewportChange, { passive: true })
})

onBeforeUnmount(() => {
  window.removeEventListener('scroll', onViewportChange)
  window.removeEventListener('resize', onViewportChange)
})

watch(() => route.fullPath, () => {
  nextTick(() => requestAnimationFrame(refreshBand))
})

function hexLuminance(hex) {
  const m = /^#([0-9a-fA-F]{6})$/.exec(hex || '')
  if (!m) return 0
  const n = parseInt(m[1], 16)
  const [r, g, b] = [(n >> 16) & 255, (n >> 8) & 255, n & 255].map((v) => {
    const c = v / 255
    return c <= 0.03928 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4
  })
  return 0.2126 * r + 0.7152 * g + 0.0722 * b
}

const isLightText = computed(() => {
  if (themeState.navStyle === 'glass') {
    if (isLanding.value) return true
    // 封面随主题换面：亮色纸面用墨字，暗色墨面用米字；滚动后深色玻璃底始终米字
    return !navClear.value || colorMode.value === 'dark'
  }
  if (themeState.navStyle === 'custom') return hexLuminance(themeState.navColor) < 0.45
  return false
})
const isLanding = computed(() => !!route.meta.landing)
const navClear = computed(() => {
  if (themeState.navStyle !== 'glass') return false
  // 首页：仅首屏大图时全透明；「关于我」滑到页头下方后恢复深色玻璃底
  if (isLanding.value) return ['video', 'image'].includes(heroState.type) && !landingCovered.value
  // 博客/画廊页：封面仍在导航下方时全透明融合，滚过之后恢复玻璃底
  return !!bandSelector.value && bandBottom.value > 64
})
const headerClass = computed(() => [
  themeState.navStyle === 'glass' ? 'nav-glass' : '',
  navClear.value ? 'nav-glass-clear' : '',
  themeState.navStyle === 'glass' && !isLightText.value ? 'nav-ink' : '',
  themeState.navStyle === 'custom' ? 'nav-custom' : '',
  themeState.navStyle === 'custom' && !isLightText.value ? 'nav-fixed-ink' : '',
  isLightText.value ? 'nav-light' : ''
])
const headerStyle = computed(() =>
  themeState.navStyle === 'custom' ? { background: themeState.navColor } : {}
)

const handleCommand = (command) => {
  if (command === 'logout') {
    store.logout()
    router.push('/')
  }
}

const isDark = computed(() => colorMode.value === 'dark')
const onToggleColorMode = (event) => {
  const rect = event.currentTarget.getBoundingClientRect()
  const point = event.detail === 0
    ? { x: rect.left + rect.width / 2, y: rect.top + rect.height / 2 }
    : { x: event.clientX, y: event.clientY }
  toggleColorMode(route.path, point)
}
</script>

<style scoped>
.front-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.site-header {
  position: sticky;
  top: 0;
  z-index: 20;
  background: rgba(245, 241, 230, 0.9);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid var(--xq-line);
  transition: background 0.22s, border-color 0.22s;
}

.site-header.nav-glass {
  background: rgba(14, 22, 17, 0.62);
  border-bottom-color: rgba(255, 253, 247, 0.14);
  backdrop-filter: blur(14px);
}

.site-header.nav-glass-clear {
  background: transparent;
  border-bottom-color: transparent;
  backdrop-filter: none;
}

.site-header.nav-light {
  color: #fffdf7;
  --hm-ink: rgba(255, 253, 247, 0.92);
  --hm-muted: rgba(255, 253, 247, 0.6);
  --hm-line: rgba(255, 253, 247, 0.28);
  --hm-chip: rgba(255, 253, 247, 0.08);
}

.nav-light .brand {
  color: #fffdf7;
}

.nav-light :deep(.brand-logo) {
  --brand-mark: #fffdf7;
}

.nav-light .nav-link {
  color: rgba(255, 253, 247, 0.72);
}

.nav-light .nav-link:hover {
  color: #fffdf7;
}

.nav-light .nav-link.router-link-exact-active,
.nav-light .nav-link.is-active {
  color: #fffdf7;
}

.nav-light .admin-entry,
.nav-light .login-entry {
  color: rgba(255, 253, 247, 0.78);
}

.nav-light .admin-entry:hover,
.nav-light .login-entry:hover {
  color: #fffdf7;
}

.nav-light .user-chip {
  background: rgba(255, 253, 247, 0.08);
  border-color: rgba(255, 253, 247, 0.3);
}

.nav-light .user-chip:hover {
  border-color: rgba(255, 253, 247, 0.55);
}

.nav-light .user-name {
  color: #fffdf7;
}

.header-inner {
  max-width: 1440px;
  height: 64px;
  display: flex;
  align-items: center;
  gap: 34px;
}

.brand {
  display: flex;
  align-items: center;
}

.nav {
  flex: 1;
  display: flex;
  justify-content: safe center;
  min-width: 0;
  overflow-x: auto;
  scrollbar-width: none;
  gap: clamp(2px, .6vw, 12px);
}

.nav-link {
  position: relative;
  padding: 8px clamp(8px, 1vw, 16px);
  border-radius: 24px;
  color: var(--xq-ink-muted);
  font-size: 14.5px;
  letter-spacing: 0.06em;
  white-space: nowrap;
  transition: color 0.18s;
}

.nav-link:hover {
  color: var(--xq-primary);
}

.nav-link.router-link-exact-active,
.nav-link.is-active {
  color: var(--xq-ink);
  font-weight: 600;
}

.site-header .nav-link:is(.router-link-exact-active, .is-active, :hover) {
  background: color-mix(in srgb, currentColor 10%, transparent);
}
.site-header.nav-light .nav-link:is(.router-link-exact-active, .is-active, :hover) {
  background: #ffffff30;
}
.nav-link:focus-visible { outline-offset: -2px; }

.user-area {
  display: flex;
  align-items: center;
  gap: 6px;
}

.theme-toggle {
  position: relative;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: 1px solid var(--xq-line);
  background: var(--xq-sheet);
  color: var(--xq-ink-muted);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: color 0.18s, border-color 0.18s, background 0.18s, transform 0.12s ease;
}

.theme-toggle:hover {
  color: var(--xq-primary);
  border-color: var(--xq-line-strong);
}

.theme-toggle:active {
  transform: scale(0.9);
}

.theme-toggle:focus-visible {
  outline: 2px solid var(--xq-primary);
  outline-offset: 2px;
}

.theme-toggle-core {
  position: relative;
  display: block;
  width: 16px;
  height: 16px;
}

.tt-icon {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 15px;
  transition: transform 0.5s cubic-bezier(0.34, 1.56, 0.64, 1), opacity 0.24s ease;
}

.tt-moon {
  opacity: 1;
  transform: rotate(0deg) scale(1);
}

.tt-sun {
  opacity: 0;
  transform: rotate(-90deg) scale(0.3);
}

.theme-toggle.is-dark .tt-moon {
  opacity: 0;
  transform: rotate(90deg) scale(0.3);
}

.theme-toggle.is-dark .tt-sun {
  opacity: 1;
  transform: rotate(0deg) scale(1);
}

.nav-light .theme-toggle {
  background: rgba(255, 253, 247, 0.08);
  border-color: rgba(255, 253, 247, 0.3);
  color: rgba(255, 253, 247, 0.78);
}

.nav-light .theme-toggle:hover {
  color: #fffdf7;
  border-color: rgba(255, 253, 247, 0.55);
}

/* 墨字导航：自定义浅色导航 / 亮色主题下的纸面封面 */
.nav-fixed-ink,
.nav-ink {
  --hm-ink: rgba(32, 42, 36, 0.78);
  --hm-muted: rgba(32, 42, 36, 0.55);
  --hm-line: rgba(32, 42, 36, 0.22);
  --hm-chip: rgba(255, 253, 247, 0.4);
}

.nav-fixed-ink .brand,
.nav-fixed-ink .nav-link.router-link-exact-active,
.nav-fixed-ink .nav-link.is-active,
.nav-fixed-ink .user-name,
.nav-ink .brand,
.nav-ink .nav-link.router-link-exact-active,
.nav-ink .nav-link.is-active,
.nav-ink .user-name {
  color: #202a24;
}

.nav-fixed-ink .nav-link,
.nav-ink .nav-link {
  color: rgba(32, 42, 36, 0.68);
}

.nav-fixed-ink .nav-link:hover,
.nav-ink .nav-link:hover {
  color: #14532d;
}

.nav-fixed-ink :deep(.brand-logo),
.nav-ink :deep(.brand-logo) {
  --brand-mark: #14532d;
}

.nav-fixed-ink .admin-entry,
.nav-fixed-ink .login-entry,
.nav-ink .admin-entry,
.nav-ink .login-entry {
  color: rgba(32, 42, 36, 0.68);
}

.nav-fixed-ink .admin-entry:hover,
.nav-fixed-ink .login-entry:hover,
.nav-ink .admin-entry:hover,
.nav-ink .login-entry:hover {
  color: #14532d;
}

.admin-entry,
.login-entry {
  color: var(--xq-ink-muted);
}

.admin-entry:hover,
.login-entry:hover {
  color: var(--xq-primary);
}

.register-btn {
  padding: 7px 16px;
  letter-spacing: 0.14em;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 12px 4px 5px;
  border-radius: 999px;
  border: 1px solid var(--xq-line);
  background: var(--xq-sheet);
  transition: border-color 0.18s;
}

.user-chip:hover {
  border-color: var(--xq-line-strong);
}

.user-name {
  font-size: 13px;
  color: var(--xq-ink);
  max-width: 110px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.site-main {
  flex: 1;
}

.site-footer {
  border-top: 1px solid var(--xq-line);
  padding: 30px 0 34px;
  color: var(--xq-ink-muted);
}

.footer-inner {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.footer-ridge {
  color: var(--xq-primary);
  opacity: 0.65;
}

.footer-text {
  font-size: 13px;
  letter-spacing: 0.08em;
}

.footer-sub {
  font-size: 12px;
  letter-spacing: 0.06em;
  opacity: 0.75;
}

@media (max-width: 640px) {
  .header-inner {
    gap: 10px;
    padding: 0 14px;
  }

  .nav {
    gap: 10px;
  }

  .nav-link {
    font-size: 14px;
  }

  .user-area {
    gap: 2px;
  }

  .login-entry {
    padding: 8px 6px;
  }

  .register-btn {
    padding: 6px 10px;
  }

  /* 移动端只留头像，避免登录态导航横向溢出 */
  .user-name {
    display: none;
  }

  .user-chip {
    padding: 4px 5px;
  }
}

/* 窄屏收紧导航；空间不足时导航可横向滑动，主题切换保留 */
@media (max-width: 480px) {
  .header-inner {
    gap: 7px;
    padding: 0 10px;
  }

  /* 品牌不被导航挤压；导航超出时横向滑动 */
  .brand {
    flex: none;
  }

  .nav {
    gap: 5px;
    min-width: 0;
    overflow-x: auto;
    scrollbar-width: none;
  }

  .nav::-webkit-scrollbar {
    display: none;
  }

  .nav-link {
    font-size: 12.5px;
    letter-spacing: 0.01em;
  }

  .theme-toggle {
    width: 30px;
    height: 30px;
  }

  .login-entry {
    padding: 7px 3px;
  }

  .register-btn {
    padding: 5px 9px;
    font-size: 12px;
  }
}

@media (max-width: 380px) {
  .nav {
    gap: 8px;
  }

  .nav-link {
    font-size: 13.5px;
  }
}
</style>
