<template>
  <div class="admin-shell">
    <aside class="admin-aside">
      <div class="aside-brand">
        <BrandLogo :size="27" text="Ridge Admin" font-size="15px" />
      </div>

      <p class="aside-label">工作台 · CONSOLE</p>
      <nav class="aside-nav">
        <template v-for="group in adminNav" :key="group.key">
          <button v-if="!group.tabs.length" type="button" class="nav-item"
            :class="{ active: isGroupActive(group) }" @click="go(group.path)">
            <el-icon class="nav-icon"><component :is="group.icon" /></el-icon>
            <span class="nav-label">{{ group.label }}</span>
          </button>

          <template v-else>
            <button type="button" class="nav-item nav-parent"
              :class="{ 'is-current': isGroupActive(group), 'is-open': isExpanded(group.key) }"
              @click="toggleGroup(group)">
              <el-icon class="nav-icon"><component :is="group.icon" /></el-icon>
              <span class="nav-label">{{ group.label }}</span>
              <el-icon class="nav-arrow"><ArrowRight /></el-icon>
            </button>
            <div class="nav-subs" :class="{ open: isExpanded(group.key) }">
              <div class="nav-subs-inner">
                <button v-for="tab in group.tabs" :key="tab.path" type="button" class="nav-sub"
                  :class="{ active: isTabActive(tab) }" @click="go(tab.path)">
                  <span class="sub-dot" aria-hidden="true"></span>{{ tab.label }}
                </button>
              </div>
            </div>
          </template>
        </template>
      </nav>

      <div class="aside-foot">
        <svg class="foot-ridge" viewBox="0 0 120 34" aria-hidden="true">
          <path d="M2 31 L30 6 L46 20 L64 2 L82 26 L96 10 L118 30" fill="none" stroke="currentColor"
            stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
        </svg>
        <p>在知识山脊上，持续前行</p>
      </div>
    </aside>

    <div class="admin-body">
      <header class="admin-topbar">
        <div class="topbar-crumb">
          <p class="crumb-kicker">{{ activeGroup.en }} · {{ activeGroup.label }}</p>
          <h1 class="crumb-title">{{ pageTitle }}</h1>
        </div>
        <div class="topbar-actions">
          <el-button text class="front-link" @click="$router.push('/')">回到前台</el-button>
          <span class="topbar-sep" aria-hidden="true"></span>
          <el-dropdown @command="handleCommand">
            <span class="user-chip">
              <el-avatar :size="26" :src="store.user?.avatar">{{ store.user?.nickname?.[0] || 'A' }}</el-avatar>
              <span class="user-name">{{ store.user?.nickname || store.user?.username }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="admin-main" :class="{ 'has-player': playerState.visible }">
        <router-view />
      </main>
    </div>

    <MusicPlayerBar />
  </div>
</template>

<script setup>
import { computed, reactive, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowRight } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { playerState } from '../stores/musicPlayer'
import BrandLogo from '../components/BrandLogo.vue'
import MusicPlayerBar from '../components/MusicPlayerBar.vue'
import { adminNav } from './adminNav'

const store = useUserStore()
const route = useRoute()
const router = useRouter()

const titles = {
  dashboard: '数据看板',
  adminArticles: '文章管理',
  adminArticleEdit: '编辑文章',
  adminCategories: '分类管理',
  adminTags: '标签管理',
  adminComments: '评论管理',
  adminUsers: '用户管理',
  adminFiles: '文件管理',
  adminGallery: '相册管理',
  adminMusic: '我喜欢的音乐',
  adminSettings: '站点设置'
}

const pageTitle = computed(() => titles[route.name] || '管理后台')

const activeGroup = computed(() => {
  const name = route.name
  return adminNav.find((group) => (group.tabs.length
    ? group.tabs.some((tab) => tab.names.includes(name))
    : group.key === 'dashboard' && name === 'dashboard')) || adminNav[0]
})

const isGroupActive = (group) => group.key === activeGroup.value.key
const isTabActive = (tab) => tab.names.includes(route.name)

const expandedKeys = reactive(new Set())
const isExpanded = (key) => expandedKeys.has(key)

watch(() => activeGroup.value.key, (key) => {
  if (!activeGroup.value.tabs.length) return
  expandedKeys.clear()
  expandedKeys.add(key)
}, { immediate: true })

const go = (path) => {
  if (route.path !== path) router.push(path)
}

const toggleGroup = (group) => {
  if (expandedKeys.has(group.key)) {
    expandedKeys.delete(group.key)
    return
  }
  expandedKeys.clear()
  expandedKeys.add(group.key)
  if (!isGroupActive(group)) go(group.tabs[0].path)
}

const handleCommand = (command) => {
  if (command === 'logout') {
    store.logout()
    router.push('/')
  }
}
</script>

<style scoped>
.admin-shell {
  --adm-side-top: #0e2317;
  --adm-side-bottom: #091510;
  --adm-cream: #f2efe4;
  --adm-amber: #d9a05b;
  display: flex;
  height: 100vh;
  overflow: hidden;
  background: var(--xq-paper);
}

/* ---------- 侧栏 ---------- */
.admin-aside {
  position: relative;
  flex: none;
  display: flex;
  flex-direction: column;
  width: 224px;
  background: linear-gradient(180deg, var(--adm-side-top) 0%, var(--adm-side-bottom) 72%);
  color: var(--adm-cream);
}

.admin-aside::before {
  content: '';
  position: absolute;
  inset: 0;
  background: radial-gradient(360px 220px at 0% 0%, rgba(27, 67, 50, 0.55), transparent 70%);
  pointer-events: none;
}

.admin-aside::after {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  width: 1px;
  background: rgba(255, 253, 247, 0.08);
}

.aside-brand {
  position: relative;
  flex: none;
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  border-bottom: 1px solid rgba(255, 253, 247, 0.07);
}

.aside-brand :deep(.brand-logo) {
  --brand-mark: var(--adm-cream);
}

.aside-label {
  position: relative;
  margin: 18px 22px 8px;
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0.24em;
  color: rgba(242, 239, 228, 0.32);
}

.aside-nav {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 2px 12px;
  overflow-y: auto;
  min-height: 0;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 11px;
  height: 42px;
  padding: 0 12px;
  border: 1px solid transparent;
  border-radius: 8px;
  background: none;
  color: rgba(242, 239, 228, 0.62);
  font-size: 13.5px;
  letter-spacing: 0.03em;
  cursor: pointer;
  transition: background-color 0.18s ease, color 0.18s ease, border-color 0.18s ease;
}

.nav-item:hover {
  background: rgba(255, 253, 247, 0.06);
  color: var(--adm-cream);
}

.nav-item.active {
  background: linear-gradient(90deg, rgba(27, 67, 50, 0.92), rgba(20, 53, 38, 0.55));
  border-color: rgba(255, 253, 247, 0.09);
  box-shadow: inset 2px 0 0 var(--adm-amber), 0 6px 16px rgba(0, 0, 0, 0.22);
  color: #fffdf7;
}

.nav-icon {
  font-size: 16px;
  color: rgba(242, 239, 228, 0.5);
  transition: color 0.18s ease;
}

.nav-item:hover .nav-icon {
  color: var(--adm-cream);
}

.nav-item.active .nav-icon,
.nav-item.nav-parent.is-current .nav-icon {
  color: var(--adm-amber);
}

.nav-label {
  flex: 1;
  text-align: left;
}

/* 有子项的分组父级：当前分组时轻量高亮，不抢子项的指示条 */
.nav-item.nav-parent.is-current {
  background: rgba(255, 253, 247, 0.05);
  border-color: rgba(255, 253, 247, 0.08);
  color: #fffdf7;
}

.nav-arrow {
  font-size: 12px;
  color: rgba(242, 239, 228, 0.3);
  transition: transform 0.22s ease, color 0.18s ease;
}

.nav-item.nav-parent:hover .nav-arrow {
  color: rgba(242, 239, 228, 0.55);
}

.nav-item.nav-parent.is-open .nav-arrow {
  transform: rotate(90deg);
  color: rgba(242, 239, 228, 0.55);
}

/* 二级菜单：展开/收起 + 缩进子项 */
.nav-subs {
  display: grid;
  grid-template-rows: 0fr;
  transition: grid-template-rows 0.22s ease;
}

.nav-subs.open {
  grid-template-rows: 1fr;
}

.nav-subs-inner {
  min-height: 0;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.nav-sub {
  display: flex;
  align-items: center;
  gap: 9px;
  height: 36px;
  padding: 0 12px 0 27px;
  border: 1px solid transparent;
  border-radius: 7px;
  background: none;
  color: rgba(242, 239, 228, 0.5);
  font-size: 13px;
  letter-spacing: 0.03em;
  cursor: pointer;
  text-align: left;
  transition: background-color 0.18s ease, color 0.18s ease, border-color 0.18s ease;
}

.nav-sub:hover {
  background: rgba(255, 253, 247, 0.05);
  color: var(--adm-cream);
}

.nav-sub.active {
  background: linear-gradient(90deg, rgba(27, 67, 50, 0.7), rgba(20, 53, 38, 0.3));
  border-color: rgba(255, 253, 247, 0.07);
  color: #fffdf7;
  font-weight: 600;
}

.sub-dot {
  flex: none;
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: rgba(242, 239, 228, 0.22);
  transition: background-color 0.18s ease, box-shadow 0.18s ease;
}

.nav-sub:hover .sub-dot {
  background: rgba(242, 239, 228, 0.45);
}

.nav-sub.active .sub-dot {
  background: var(--adm-amber);
  box-shadow: 0 0 6px rgba(217, 160, 91, 0.5);
}

.aside-foot {
  position: relative;
  margin-top: auto;
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 16px 22px 20px;
  border-top: 1px solid rgba(255, 253, 247, 0.07);
}

.foot-ridge {
  width: 84px;
  color: #7ea78d;
  opacity: 0.45;
}

.aside-foot p {
  margin: 0;
  font-size: 11px;
  letter-spacing: 0.12em;
  color: rgba(242, 239, 228, 0.32);
}

/* ---------- 顶栏 ---------- */
.admin-body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.admin-topbar {
  flex: none;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  height: 64px;
  padding: 0 24px;
  background: var(--xq-sheet);
  border-bottom: 1px solid var(--xq-line);
}

.topbar-crumb {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.crumb-kicker {
  margin: 0;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.24em;
  color: var(--xq-amber);
}

.crumb-title {
  margin: 0;
  font-family: var(--xq-serif);
  font-size: 19px;
  font-weight: 700;
  line-height: 1.2;
  color: var(--xq-ink);
}

.topbar-actions {
  display: flex;
  align-items: center;
  gap: 14px;
}

.front-link {
  font-size: 13px;
  color: var(--xq-ink-muted);
}

.front-link:hover {
  color: var(--xq-primary);
}

.topbar-sep {
  width: 1px;
  height: 18px;
  background: var(--xq-line);
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 10px 4px 4px;
  border: 1px solid transparent;
  border-radius: 999px;
  cursor: pointer;
  transition: border-color 0.18s ease, background-color 0.18s ease;
}

.user-chip:hover {
  background: var(--xq-paper);
  border-color: var(--xq-line);
}

.user-name {
  font-size: 13px;
  color: var(--xq-ink-soft);
}

/* ---------- 内容区 ---------- */
.admin-main {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 20px 24px 28px;
  background: var(--xq-paper);
  transition: padding-bottom 0.3s ease;
}

.admin-main.has-player {
  padding-bottom: 104px;
}
</style>
