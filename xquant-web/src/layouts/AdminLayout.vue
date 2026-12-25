<template>
  <div class="admin-shell" @keydown.esc="menuOpen = false">
    <div v-if="menuOpen" class="aside-mask" @click="menuOpen = false"></div>
    <aside id="console-nav" class="admin-aside" :class="{ open: menuOpen }">
      <div class="aside-brand">
        <BrandLogo :size="27" text="Ridge Admin" font-size="15px" />
      </div>

      <p class="aside-label">工作台 · CONSOLE</p>
      <nav class="aside-nav">
        <template v-for="group in adminNav" :key="group.key">
          <button v-if="!group.tabs.length" type="button" class="nav-item"
            :class="{ active: isGroupActive(group) }" :aria-current="isGroupActive(group) ? 'page' : undefined"
            @click="go(group.path)">
            <el-icon class="nav-icon"><component :is="group.icon" /></el-icon>
            <span class="nav-label">{{ group.label }}</span>
            <span v-if="groupBadgeCount(group)" class="nav-badge">{{ groupBadgeCount(group) }}</span>
          </button>

          <template v-else>
            <button type="button" class="nav-item nav-parent"
              :class="{ 'is-current': isGroupActive(group), 'is-open': isExpanded(group.key) }"
              :aria-expanded="isExpanded(group.key)"
              @click="toggleGroup(group)">
              <el-icon class="nav-icon"><component :is="group.icon" /></el-icon>
              <span class="nav-label">{{ group.label }}</span>
              <el-icon class="nav-arrow"><ArrowRight /></el-icon>
            </button>
            <div class="nav-subs" :class="{ open: isExpanded(group.key) }">
              <div class="nav-subs-inner">
                <button v-for="tab in group.tabs" :key="tab.path" type="button" class="nav-sub"
                  :class="{ active: isTabActive(tab) }" :aria-current="isTabActive(tab) ? 'page' : undefined"
                  @click="go(tab.path)">
                  <span class="sub-dot" aria-hidden="true"></span>
                  <span class="sub-label">{{ tab.label }}</span>
                  <span v-if="tab.badge && badges[tab.badge]" class="sub-badge">
                    {{ badges[tab.badge] > 99 ? '99+' : badges[tab.badge] }}
                  </span>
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
        <button type="button" class="menu-control" aria-controls="console-nav" :aria-expanded="menuOpen"
          aria-label="切换后台导航" @click="menuOpen = !menuOpen"><el-icon><Expand /></el-icon></button>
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

      <main ref="mainRef" class="admin-main" :class="{ 'has-player': playerState.visible }">
        <router-view v-slot="{ Component }">
          <transition name="adm-page" mode="out-in">
            <component :is="Component" :key="pageKey" />
          </transition>
        </router-view>
      </main>
    </div>

    <MusicPlayerBar />
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowRight, Expand } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { playerState } from '../stores/musicPlayer'
import BrandLogo from '../components/BrandLogo.vue'
import MusicPlayerBar from '../components/MusicPlayerBar.vue'
import { adminNav } from './adminNav'
import { adminGetCommentsApi, adminGetFriendAppliesApi } from '../api'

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
  adminProjects: '作品管理',
  adminMusic: '我喜欢的音乐',
  adminFriends: '友链管理',
  adminSettings: '站点设置',
  adminSettingsHero: '首页 Hero',
  adminSettingsTheme: '导航主题',
  adminSettingsAuthor: '作者档案',
  adminSettingsCarousel: '博客轮播'
}

const pageTitle = computed(() => titles[route.name] || '管理后台')

const activeGroup = computed(() =>
  adminNav.find((group) => group.names.includes(route.name)) || adminNav[0]
)

const isGroupActive = (group) => group.key === activeGroup.value.key
const isTabActive = (tab) => tab.names.includes(route.name)

const menuOpen = ref(false)
const expandedKeys = reactive(new Set())
const isExpanded = (key) => expandedKeys.has(key)

watch(() => activeGroup.value.key, () => {
  expandedKeys.clear()
  if (activeGroup.value.tabs.length) expandedKeys.add(activeGroup.value.key)
}, { immediate: true })

const go = (path) => {
  menuOpen.value = false
  if (route.path !== path) router.push(path)
}

const toggleGroup = (group) => {
  if (expandedKeys.has(group.key)) {
    expandedKeys.delete(group.key)
    return
  }
  expandedKeys.clear()
  expandedKeys.add(group.key)
  if (!menuOpen.value && !isGroupActive(group)) go(group.tabs[0].path)
}

/* ---------- 侧栏待审徽标 ---------- */
const badges = reactive({ comments: 0, applies: 0 })

const groupBadgeCount = (group) => {
  const total = group.tabs.reduce((sum, tab) => sum + (tab.badge ? badges[tab.badge] || 0 : 0), 0)
  return total > 99 ? '99+' : total || 0
}

const loadBadges = async () => {
  const [commentsRes, appliesRes] = await Promise.allSettled([
    adminGetCommentsApi({ page: 1, size: 1, status: 0 }),
    adminGetFriendAppliesApi()
  ])
  if (commentsRes.status === 'fulfilled') badges.comments = Number(commentsRes.value?.total) || 0
  if (appliesRes.status === 'fulfilled') {
    badges.applies = (appliesRes.value || []).filter((item) => item?.status === 0).length
  }
}

/* ---------- 页面切换 ---------- */
const mainRef = ref(null)
const pageKey = computed(() => route.matched[1]?.path || route.fullPath)

watch(() => route.fullPath, () => {
  mainRef.value?.scrollTo({ top: 0 })
  loadBadges()
})

onMounted(loadBadges)

const handleCommand = (command) => {
  if (command === 'logout') {
    store.logout()
    router.push('/')
  }
}
</script>

<style scoped>
.admin-shell {
  --adm-side-top: #183a66de;
  --adm-side-bottom: #0b1e40f5;
  --adm-cream: #f4f8ff;
  --adm-amber: #9ecaff;
  display: flex;
  height: 100dvh;
  overflow: hidden;
  padding: 14px;
  gap: 16px;
  background: var(--xq-cover-scene);
}

/* ---------- 侧栏 ---------- */
.admin-aside {
  position: relative;
  flex: none;
  display: flex;
  flex-direction: column;
  width: 224px;
  border-radius: 24px;
  overflow: hidden;
  box-shadow: var(--xq-glass-shadow);
  background: linear-gradient(180deg, var(--adm-side-top) 0%, var(--adm-side-bottom) 72%), url(/ridge.webp) 75% center / cover;
  color: var(--adm-cream);
}

.admin-aside::before {
  content: '';
  position: absolute;
  inset: 0;
  background: radial-gradient(360px 220px at 0% 0%, rgba(44, 118, 238, 0.55), transparent 70%);
  pointer-events: none;
}

.admin-aside::after {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  width: 1px;
  background: rgba(255, 255, 255, 0.08);
}

.aside-brand {
  position: relative;
  flex: none;
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.07);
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
  color: rgba(229, 240, 255, 0.64);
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
  height: 46px;
  padding: 0 12px;
  border: 1px solid transparent;
  border-radius: 14px;
  background: none;
  color: rgba(229, 240, 255, 0.8);
  font-size: 13.5px;
  letter-spacing: 0.03em;
  cursor: pointer;
  transition: background-color 0.18s ease, color 0.18s ease, border-color 0.18s ease;
}

.nav-item:hover {
  background: rgba(255, 255, 255, 0.06);
  color: var(--adm-cream);
}

.nav-item.active {
  background: linear-gradient(90deg, rgba(44, 118, 238, 0.92), rgba(56, 117, 225, 0.55));
  border-color: rgba(255, 255, 255, 0.09);
  box-shadow: inset 2px 0 0 var(--adm-amber), 0 6px 16px rgba(0, 0, 0, 0.22);
  color: #fffdf7;
}

.nav-icon {
  font-size: 16px;
  color: rgba(229, 240, 255, 0.76);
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

.nav-badge {
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 999px;
  background: var(--adm-amber);
  color: #21160a;
  font-family: var(--xq-mono);
  font-size: 10.5px;
  font-weight: 700;
  line-height: 1;
}

/* 有子项的分组父级：当前分组时轻量高亮，不抢子项的指示条 */
.nav-item.nav-parent.is-current {
  background: rgba(255, 255, 255, 0.05);
  border-color: rgba(255, 255, 255, 0.08);
  color: #fffdf7;
}

.nav-arrow {
  font-size: 12px;
  color: rgba(229, 240, 255, 0.3);
  transition: transform 0.22s ease, color 0.18s ease;
}

.nav-item.nav-parent:hover .nav-arrow {
  color: rgba(229, 240, 255, 0.55);
}

.nav-item.nav-parent.is-open .nav-arrow {
  transform: rotate(90deg);
  color: rgba(229, 240, 255, 0.55);
}

/* 二级菜单：展开/收起 + 缩进子项，左侧细引导线 */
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
  position: relative;
  margin-left: 25px;
  padding-left: 9px;
}

.nav-subs-inner::before {
  content: '';
  position: absolute;
  left: 0;
  top: 5px;
  bottom: 5px;
  width: 1px;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.14), rgba(255, 255, 255, 0.04));
}

.nav-sub {
  display: flex;
  align-items: center;
  gap: 9px;
  height: 36px;
  padding: 0 10px 0 12px;
  border: 1px solid transparent;
  border-radius: 7px;
  background: none;
  color: rgba(229, 240, 255, 0.76);
  font-size: 13px;
  letter-spacing: 0.03em;
  cursor: pointer;
  text-align: left;
  transition: background-color 0.18s ease, color 0.18s ease, border-color 0.18s ease;
}

.nav-sub:hover {
  background: rgba(255, 255, 255, 0.05);
  color: var(--adm-cream);
}

.nav-sub.active {
  background: linear-gradient(90deg, rgba(44, 118, 238, 0.7), rgba(56, 117, 225, 0.3));
  border-color: rgba(255, 255, 255, 0.07);
  color: #fffdf7;
  font-weight: 600;
}

.sub-dot {
  flex: none;
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: rgba(229, 240, 255, 0.22);
  transition: background-color 0.18s ease, box-shadow 0.18s ease;
}

.nav-sub:hover .sub-dot {
  background: rgba(229, 240, 255, 0.45);
}

.nav-sub.active .sub-dot {
  background: var(--adm-amber);
  box-shadow: 0 0 6px rgba(94, 164, 255, 0.5);
}

.sub-label {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.sub-badge {
  min-width: 17px;
  height: 17px;
  padding: 0 4px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 999px;
  background: rgba(94, 164, 255, 0.9);
  color: #21160a;
  font-family: var(--xq-mono);
  font-size: 10px;
  font-weight: 700;
  line-height: 1;
}

.aside-foot {
  position: relative;
  margin-top: auto;
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 16px 22px 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.07);
}

.foot-ridge {
  width: 84px;
  color: #9bc7ff;
  opacity: 0.45;
}

.aside-foot p {
  margin: 0;
  font-size: 11px;
  letter-spacing: 0.12em;
  color: rgba(229, 240, 255, 0.32);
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
  background: var(--xq-glass-bg);
  border: 1px solid var(--xq-glass-border);
  border-radius: 20px;
  box-shadow: var(--xq-glass-shadow);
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
  padding: 18px 4px 28px;
  transition: padding-bottom 0.3s ease;
}

.admin-main.has-player {
  padding-bottom: 104px;
}

/* 页面切换 */
.adm-page-enter-active {
  transition: opacity 0.24s ease, transform 0.24s cubic-bezier(0.22, 0.9, 0.34, 1);
}

.adm-page-leave-active {
  transition: opacity 0.14s ease, transform 0.14s ease;
}

.adm-page-enter-from {
  opacity: 0;
  transform: translateY(12px);
}

.adm-page-leave-to {
  opacity: 0;
  transform: translateY(-5px);
}

@media (prefers-reduced-motion: reduce) {
  .nav-item,
  .nav-sub,
  .nav-arrow,
  .nav-subs,
  .adm-page-enter-active,
  .adm-page-leave-active {
    transition: none;
  }

  .adm-page-enter-from,
  .adm-page-leave-to {
    transform: none;
  }
}

.menu-control, .aside-mask { display: none; }
.admin-main :deep(:is(.page-card, .settings-card, .stat-card, .chart-card)) {
  background: var(--xq-glass-bg);
  border: 1px solid var(--xq-glass-border);
  border-radius: 20px;
  box-shadow: var(--xq-glass-shadow);
}
.admin-main :deep(.el-table) {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
}
.admin-main :deep(.el-table td.el-table-fixed-column--right) { background: var(--xq-sheet); }
.admin-main :deep(.el-table .cell) { padding-block: 4px; }
.admin-main :deep(.pager) { overflow: auto; }
@media (max-width: 900px) {
  .admin-shell { padding: 9px; }
  .admin-aside { position: fixed; inset: 9px auto 9px 9px; display: none; z-index: 101; }
  .admin-aside.open { display: flex; }
  .aside-mask { display: block; position: fixed; inset: 0; background: #0e1e384d; backdrop-filter: blur(6px); z-index: 100; }
  .menu-control {
    display: grid; place-items: center; width: 38px; height: 38px; color: var(--xq-primary);
    font-size: 20px; border: none; border-radius: 13px; background: var(--xq-sheet); cursor: pointer;
  }
  .admin-topbar { gap: 10px; padding: 10px; }
  .crumb-title { font-size: 17px; }
  .topbar-actions { margin-left: auto; gap: 4px; }
  .crumb-kicker, .topbar-sep, .user-name { display: none; }
  .admin-main :deep(.page-card) { padding: 14px; }
  .admin-main :deep(.pager) { justify-content: start; }
  .admin-main :deep(.el-table .el-table-fixed-column--right) { position: static; }
  .admin-main :deep(.el-table .el-table-fixed-column--right::before) { display: none; }
}
</style>
