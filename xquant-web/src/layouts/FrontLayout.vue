<template>
  <div class="front-layout" :class="{ immersive: route.meta.landing && atTop }">
    <header class="site-header" :class="['nav-' + themeState.navStyle, { 'light-text': lightText }]"
      :style="themeState.navStyle === 'custom' ? { '--nav-bg': themeState.navColor } : {}"
      @keydown.esc="closeMenu" @focusout="onFocusOut">
      <router-link to="/" class="brand" aria-label="Ridge 首页"><BrandLogo /></router-link>
      <nav ref="navigation" id="site-nav" class="nav" aria-label="站点导航" :class="{ expanded: menuOpen }">
        <router-link v-for="item in links" :key="item.name" :to="{ name: item.name }"
          class="nav-link" :class="{ active: route.name === item.name || (item.name === 'blog' && route.name === 'article') }"
          @click="menuOpen = false">
          <el-icon><component :is="item.icon" /></el-icon>{{ item.label }}
        </router-link>
      </nav>
      <div class="user-area">
        <HeaderMusic />
        <button class="tool" type="button" :aria-label="isDark ? '切换浅色主题' : '切换深色主题'"
          :title="isDark ? '切换浅色主题' : '切换深色主题'" @click="onToggleColorMode">
          <el-icon><Sunny v-if="isDark" /><Moon v-else /></el-icon>
        </button>
        <el-dropdown v-if="store.isLogin" @command="handleCommand">
          <button type="button" class="tool account" aria-label="用户菜单">
            <el-avatar :size="30" :src="store.user?.avatar">{{ store.user?.nickname?.[0] || 'U' }}</el-avatar>
            <span>{{ store.user?.nickname || store.user?.username }}</span>
          </button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item v-if="store.isAdmin" command="admin">管理后台</el-dropdown-item>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <button v-else type="button" class="tool login" @click="openAuthDialog('login')">
          <el-icon><User /></el-icon>登录
        </button>
        <button ref="menuButton" type="button" class="tool menu-button" aria-controls="site-nav"
          :aria-expanded="menuOpen" :aria-label="menuOpen ? '关闭导航' : '打开导航'" @click="toggleMenu">
          <el-icon><Close v-if="menuOpen" /><Menu v-else /></el-icon>
        </button>
      </div>
    </header>
    <div v-if="menuOpen" class="menu-backdrop" @click="closeMenu"></div>
    <main class="site-main"><router-view /></main>
    <footer v-if="!route.meta.landing && !route.meta.hideFooter" class="site-footer">
      <router-link to="/"><BrandLogo :size="20" font-size="16px" /></router-link>
      <span>© {{ new Date().getFullYear() }} Ridge</span>
    </footer>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Moon, Sunny, User, Close, Menu, House, Reading, FolderOpened, Picture, Headset, ChatDotRound, Link } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { openAuthDialog } from '../stores/authDialog'
import { themeState, loadTheme } from '../stores/theme'
import { colorMode, toggleColorMode } from '../stores/colorMode'
import BrandLogo from '../components/BrandLogo.vue'
import HeaderMusic from '../components/HeaderMusic.vue'

const store = useUserStore()
const router = useRouter()
const route = useRoute()
const links = [
  { name: 'landing', label: '首页', icon: House },
  { name: 'blog', label: '博客', icon: Reading },
  { name: 'works', label: '作品', icon: FolderOpened },
  { name: 'gallery', label: '画廊', icon: Picture },
  { name: 'music', label: '音乐', icon: Headset },
  { name: 'moments', label: '说说', icon: ChatDotRound },
  { name: 'friends', label: '友链', icon: Link }
]
const menuButton = ref(null)
const navigation = ref(null)
const menuOpen = ref(false)
async function toggleMenu() {
  menuOpen.value = !menuOpen.value
  if (menuOpen.value) {
    await nextTick()
    navigation.value?.querySelector('.active')?.focus()
  }
}
const atTop = ref(window.scrollY < 60)
function onScroll() { atTop.value = window.scrollY < 60 }
function closeMenu() {
  if (menuOpen.value) menuButton.value?.focus()
  menuOpen.value = false
}
function onFocusOut(event) {
  if (event.relatedTarget && !event.currentTarget.contains(event.relatedTarget)) menuOpen.value = false
}
watch(() => route.fullPath, () => { menuOpen.value = false })
onMounted(() => {
  loadTheme()
  window.addEventListener('scroll', onScroll, { passive: true })
})
onBeforeUnmount(() => window.removeEventListener('scroll', onScroll))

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

const lightText = computed(() => themeState.navStyle === 'custom'
  ? hexLuminance(themeState.navColor) < .45
  : themeState.navStyle === 'glass' || (route.meta.landing && atTop.value))

const handleCommand = (command) => {
  if (command === 'admin') router.push('/admin')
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
  --page-width: min(90%, 1240px);
  min-height: 100svh;
  display: flex;
  flex-direction: column;
}
.site-main { flex: 1; min-width: 0; }
.site-header {
  --nav-bg: var(--xq-glass-bg-strong);
  --nav-text: var(--xq-ink);
  --nav-line: var(--xq-glass-border);
  --nav-shadow: var(--xq-glass-shadow);
  --nav-active: var(--el-color-primary);
  --active-text: white;
  height: 65px;
  width: var(--page-width);
  margin: 0 auto;
  position: sticky;
  z-index: 50;
  top: 0;
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  transition: transform .28s ease;
  align-items: center;
  color: var(--nav-text);
}
.light-text {
  --nav-bg: rgb(22 40 75 / .7);
  --nav-text: #fff;
  --nav-line: #ffffff52;
  --nav-shadow: 0 6px 20px #10254e15;
  --nav-active: #fff;
  --active-text: #1a3558;
}
.immersive .nav-paper { --nav-bg: rgb(32 61 113 / .26); }
.immersive .site-header { transform: translateY(18px); }

.brand, .tool, .nav, .user-area, .nav-link {
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
.brand, .tool, .nav, .user-area :deep(.music-toggle) {
  background: var(--nav-bg);
  color: var(--nav-text);
  border: 1px solid var(--nav-line);
  box-shadow: inset 0 1px 1px #ffffff26, var(--nav-shadow);
  border-radius: 50px;
  backdrop-filter: blur(25px) saturate(155%);
  -webkit-backdrop-filter: blur(25px) saturate(155%);
}
.brand { justify-self: start; height: 46px; padding: 0 18px; }
.immersive .nav-paper .brand {
  background: transparent;
  border-color: transparent;
  backdrop-filter: none;
  box-shadow: none;
  padding: 0;
  text-shadow: 0 2px 12px #15255155;
}
.nav { padding: 5px; gap: 2px; }
.nav-link {
  height: 36px;
  min-width: clamp(56px, 4.9vw, 76px);
  border-radius: 30px;
  font-size: 14px;
  font-weight: 500;
  transition: background .2s, color .2s;
}
.nav-link .el-icon { display: none; }
.nav-link:hover { background: color-mix(in srgb, currentColor 11%, transparent); }
.nav-link.active {
  background: var(--nav-active);
  box-shadow: 0 3px 10px #10254e1f;
  color: var(--active-text);
  font-weight: 650;
}
.user-area { justify-self: end; gap: 10px; }
.tool, .user-area :deep(.music-toggle) {
  cursor: pointer;
  height: 42px;
  width: 42px;
  font: 500 18px var(--xq-sans);
  transition: transform .2s, box-shadow .2s;
}
.tool:hover, .user-area :deep(.music-toggle:hover) { transform: translateY(-2px); }
.user-area :deep(.music-toggle.is-playing) { color: var(--active-text); background: var(--nav-active); }
.user-area :deep(.header-music) { position: relative; margin: 0; display: flex; }
.user-area :deep(.lyric-strip) {
  display: none;
  position: absolute;
  right: 0;
  top: 50px;
  color: var(--xq-ink);
  background: var(--xq-glass-bg-strong);
  backdrop-filter: var(--xq-glass-blur);
}
.user-area :deep(.header-music:is(:hover, :focus-within) .lyric-strip.is-live) { display: flex; }
.login, .account { width: auto; font-size: 14px; gap: 7px; padding-inline: 17px; }
.account { padding-inline: 5px 14px; }
.account > span:last-child { max-width: 70px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.login .el-icon { font-size: 16px; }
.menu-button, .menu-backdrop { display: none; }
.site-footer {
  width: var(--page-width);
  margin: 48px auto 0;
  padding: 24px 0;
  border-top: 1px solid var(--xq-line);
  color: var(--xq-ink-muted);
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 13px;
}
@media (max-width: 980px) {
  .site-header { grid-template-columns: auto 1fr; }
  .immersive .site-header { transform: translateY(6px); }
  .menu-button { display: flex; }
  .menu-backdrop { display: block; position: fixed; inset: 0; background: #081a3336; z-index: 49; }
  .nav {
    position: absolute;
    right: 0;
    top: 100%;
    display: none;
    width: min(360px, 90vw);
    max-height: calc(100dvh - 86px);
    overflow: auto;
    border-radius: 24px;
    padding: 10px;
    background: var(--xq-glass-bg-strong);
    color: var(--xq-ink);
    --nav-active: var(--el-color-primary);
    --active-text: white;
  }
  .nav.expanded { display: grid; grid-template-columns: 1fr 1fr; gap: 6px; }
  .nav-link { height: 48px; gap: 10px; border-radius: 15px; }
  .nav-link .el-icon { display: inline-flex; font-size: 19px; }
}
@media (max-width: 600px) {
  .user-area { gap: 6px; }
  .user-area :deep(.lyric-strip) { right: auto; left: 0; transform: translateX(-45%); }
  .brand { height: 40px; padding: 0 12px; }
  .brand :deep(.brand-logo) { font-size: 19px !important; gap: 5px; }
  .brand :deep(svg) { width: 28px; }
  .tool, .user-area :deep(.music-toggle) { height: 38px; min-width: 38px; }
  .tool:not(.login), .user-area :deep(.music-toggle) { width: 38px; }
  .account { padding: 0; }
  .account > span:last-child, .login .el-icon { display: none; }
  .login { padding-inline: 13px; }
}
@media (max-width: 340px) {
  .user-area :deep(.header-music) { display: none; }
}
</style>
