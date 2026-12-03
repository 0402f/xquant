<template>
  <div class="admin-shell">
    <aside class="admin-aside">
      <div class="aside-brand">
        <BrandLogo :size="27" text="Ridge Admin" font-size="15px" />
      </div>

      <p class="aside-label">工作台 · CONSOLE</p>
      <nav class="aside-nav">
        <button v-for="group in adminNav" :key="group.key" type="button" class="nav-item"
          :class="{ active: group.key === activeGroup.key }" @click="go(group.path)">
          <el-icon class="nav-icon"><component :is="group.icon" /></el-icon>
          <span class="nav-label">{{ group.label }}</span>
          <span v-if="group.tabs.length" class="nav-count">{{ group.tabs.length }}</span>
        </button>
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

      <nav v-if="activeGroup.tabs.length" class="admin-tabs">
        <button v-for="tab in activeGroup.tabs" :key="tab.path" type="button" class="admin-tab"
          :class="{ active: isTabActive(tab) }" @click="go(tab.path)">
          <span class="tab-dot" aria-hidden="true"></span>{{ tab.label }}
        </button>
      </nav>

      <main class="admin-main">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import BrandLogo from '../components/BrandLogo.vue'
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
  adminSettings: '站点设置'
}

const pageTitle = computed(() => titles[route.name] || '管理后台')

const activeGroup = computed(() => {
  const name = route.name
  return adminNav.find((group) => (group.tabs.length
    ? group.tabs.some((tab) => tab.names.includes(name))
    : group.key === 'dashboard' && name === 'dashboard')) || adminNav[0]
})

const isTabActive = (tab) => tab.names.includes(route.name)

const go = (path) => {
  if (route.path !== path) router.push(path)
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

.nav-item.active .nav-icon {
  color: var(--adm-amber);
}

.nav-label {
  flex: 1;
  text-align: left;
}

.nav-count {
  font-family: var(--xq-mono);
  font-size: 10.5px;
  letter-spacing: 0.08em;
  color: rgba(242, 239, 228, 0.3);
}

.nav-item.active .nav-count {
  color: var(--adm-amber);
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

/* ---------- 二级 Tab ---------- */
.admin-tabs {
  flex: none;
  display: flex;
  align-items: stretch;
  gap: 28px;
  padding: 0 24px;
  background: var(--xq-sheet);
  border-bottom: 1px solid var(--xq-line);
  overflow-x: auto;
  scrollbar-width: none;
}

.admin-tabs::-webkit-scrollbar {
  display: none;
}

.admin-tab {
  position: relative;
  flex: none;
  padding: 12px 1px 11px;
  border: none;
  background: none;
  font-size: 13.5px;
  letter-spacing: 0.04em;
  color: var(--xq-ink-muted);
  cursor: pointer;
  white-space: nowrap;
  transition: color 0.18s ease;
}

.admin-tab::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: -1px;
  height: 2px;
  border-radius: 1px;
  background: transparent;
  transition: background-color 0.18s ease;
}

.admin-tab:hover {
  color: var(--xq-primary);
}

.admin-tab.active {
  color: var(--xq-ink);
  font-weight: 600;
}

.admin-tab.active::after {
  background: var(--xq-primary);
}

.tab-dot {
  display: none;
  width: 5px;
  height: 5px;
  margin-right: 7px;
  border-radius: 50%;
  background: var(--xq-amber);
  vertical-align: 2px;
}

.admin-tab.active .tab-dot {
  display: inline-block;
}

/* ---------- 内容区 ---------- */
.admin-main {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 20px 24px 28px;
  background: var(--xq-paper);
}
</style>
