<template>
  <el-container class="admin-layout">
    <el-aside width="220px" class="admin-aside">
      <div class="aside-brand">
        <BrandLogo :size="28" text="Ridge Admin" font-size="15px" />
      </div>
      <el-menu :default-active="activeMenu" router class="admin-menu" background-color="transparent"
        text-color="#a3b0a4" active-text-color="#fffdf7">
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataLine /></el-icon><span>数据看板</span>
        </el-menu-item>
        <el-menu-item index="/admin/articles">
          <el-icon><Document /></el-icon><span>文章管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/categories">
          <el-icon><FolderOpened /></el-icon><span>分类管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/tags">
          <el-icon><PriceTag /></el-icon><span>标签管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/comments">
          <el-icon><ChatDotRound /></el-icon><span>评论管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <el-icon><User /></el-icon><span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/files">
          <el-icon><Picture /></el-icon><span>文件管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/settings">
          <el-icon><Setting /></el-icon><span>站点设置</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="admin-header">
        <div class="header-title">{{ pageTitle }}</div>
        <div class="header-right">
          <el-button text @click="$router.push('/')">回到前台</el-button>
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
      </el-header>
      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { DataLine, Document, FolderOpened, PriceTag, ChatDotRound, User, Picture, Setting } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import BrandLogo from '../components/BrandLogo.vue'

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
const activeMenu = computed(() => {
  if (route.name === 'adminArticleEdit') return '/admin/articles'
  return route.path
})

const handleCommand = (command) => {
  if (command === 'logout') {
    store.logout()
    router.push('/')
  }
}
</script>

<style scoped>
.admin-layout {
  height: 100vh;
  overflow: hidden;
}

.admin-aside {
  background: #101f17;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
}

.aside-brand {
  height: 60px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  color: #f2efe4;
}

.aside-brand :deep(.brand-logo) {
  --brand-mark: #f2efe4;
}

.admin-menu {
  border-right: none;
  padding: 8px;
}

.admin-menu .el-menu-item {
  border-radius: 6px;
  margin-bottom: 4px;
  height: 44px;
}

.admin-menu .el-menu-item:hover {
  background: rgba(255, 253, 247, 0.07);
}

.admin-menu .el-menu-item.is-active {
  background: #1b4332;
}

.admin-header {
  height: 60px;
  background: var(--xq-sheet);
  border-bottom: 1px solid var(--xq-line);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-title {
  font-size: 16px;
  font-weight: 700;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.user-name {
  font-size: 13px;
}

.admin-main {
  padding: 20px;
  background: var(--xq-paper);
  overflow-y: auto;
}
</style>
