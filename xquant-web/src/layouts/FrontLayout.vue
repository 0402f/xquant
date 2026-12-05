<template>
  <div class="front-layout">
    <header class="site-header" :class="headerClass" :style="headerStyle">
      <div class="xq-container header-inner">
        <router-link to="/" class="brand">
          <BrandLogo />
        </router-link>
        <nav class="nav">
          <router-link to="/" class="nav-link">首页</router-link>
          <router-link to="/blog" class="nav-link" :class="{ 'is-active': isBlogRoute }">博客</router-link>
          <router-link to="/gallery" class="nav-link">画廊</router-link>
          <router-link to="/moments" class="nav-link">说说</router-link>
        </nav>
        <div class="user-area">
          <el-tooltip :content="isDark ? '切换到亮色' : '切换到暗色'" placement="bottom" :show-after="360">
            <button
              type="button"
              class="theme-toggle"
              :aria-label="isDark ? '切换到亮色主题' : '切换到暗色主题'"
              @click="onToggleColorMode"
            >
              <el-icon><Sunny v-if="isDark" /><Moon v-else /></el-icon>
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
const isBlogRoute = computed(() => ['blog', 'article'].includes(route.name))
// 深色报头元素：博客页取 .band，画廊页取 .memoir-bar
const bandSelector = computed(() => ({ blog: '.band', gallery: '.memoir-bar' }[route.name] || null))

const bandBottom = ref(-1)
const refreshBand = () => {
  const band = bandSelector.value ? document.querySelector(bandSelector.value) : null
  bandBottom.value = band ? band.getBoundingClientRect().bottom : -1
}
const onViewportChange = () => {
  if (bandSelector.value) refreshBand()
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
  if (themeState.navStyle === 'glass') return true
  if (themeState.navStyle === 'custom') return hexLuminance(themeState.navColor) < 0.45
  return false
})
const isLanding = computed(() => !!route.meta.landing)
const navClear = computed(() => {
  if (themeState.navStyle !== 'glass') return false
  if (isLanding.value) return ['video', 'image'].includes(heroState.type)
  // 博客/画廊页：深色报头仍在导航下方时全透明融合，滚过之后恢复玻璃底
  return !!bandSelector.value && bandBottom.value > 64
})
const headerClass = computed(() => [
  themeState.navStyle === 'glass' ? 'nav-glass' : '',
  navClear.value ? 'nav-glass-clear' : '',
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
const onToggleColorMode = () => toggleColorMode(route.path)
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
  gap: 24px;
}

.nav-link {
  position: relative;
  padding: 6px 2px;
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

.nav-link.router-link-exact-active::after,
.nav-link.is-active::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: -1px;
  height: 2px;
  background: var(--xq-amber);
}

.user-area {
  display: flex;
  align-items: center;
  gap: 6px;
}

.theme-toggle {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  border: 1px solid var(--xq-line);
  background: var(--xq-sheet);
  color: var(--xq-ink-muted);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 15px;
  cursor: pointer;
  transition: color 0.18s, border-color 0.18s, background 0.18s;
}

.theme-toggle:hover {
  color: var(--xq-primary);
  border-color: var(--xq-line-strong);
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

/* 自定义浅色导航：暗色主题下仍钉住墨色文字 */
.nav-fixed-ink {
  --hm-ink: rgba(32, 42, 36, 0.78);
  --hm-muted: rgba(32, 42, 36, 0.55);
  --hm-line: rgba(32, 42, 36, 0.22);
  --hm-chip: rgba(255, 253, 247, 0.4);
}

.nav-fixed-ink .brand,
.nav-fixed-ink .nav-link.router-link-exact-active,
.nav-fixed-ink .nav-link.is-active,
.nav-fixed-ink .user-name {
  color: #202a24;
}

.nav-fixed-ink .nav-link {
  color: rgba(32, 42, 36, 0.68);
}

.nav-fixed-ink .nav-link:hover {
  color: #14532d;
}

.nav-fixed-ink :deep(.brand-logo) {
  --brand-mark: #14532d;
}

.nav-fixed-ink .admin-entry,
.nav-fixed-ink .login-entry {
  color: rgba(32, 42, 36, 0.68);
}

.nav-fixed-ink .admin-entry:hover,
.nav-fixed-ink .login-entry:hover {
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

/* 窄屏隐藏主题切换，保住导航不横向溢出 */
@media (max-width: 480px) {
  .theme-toggle {
    display: none;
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
