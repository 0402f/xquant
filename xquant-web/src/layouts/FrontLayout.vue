<template>
  <div class="front-layout">
    <header class="site-header">
      <div class="xq-container header-inner">
        <router-link to="/" class="brand">
          <span class="brand-mark">X</span>
          <span class="brand-name">XQuant</span>
        </router-link>
        <nav class="nav">
          <router-link to="/" class="nav-link">首页</router-link>
        </nav>
        <div class="user-area">
          <el-button v-if="store.isAdmin" text @click="$router.push('/admin')">管理后台</el-button>
          <template v-if="store.isLogin">
            <el-dropdown @command="handleCommand">
              <span class="user-chip">
                <el-avatar :size="28" :src="store.user?.avatar">{{ store.user?.nickname?.[0] || 'U' }}</el-avatar>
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
            <el-button text @click="$router.push('/login')">登录</el-button>
            <el-button type="primary" round size="small" @click="$router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </header>

    <main class="site-main">
      <router-view />
    </main>

    <footer class="site-footer">
      <div class="xq-container">
        <span>XQuant · 个人知识空间</span>
        <span class="footer-divider">|</span>
        <span>Powered by Spring Boot + Vue 3</span>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'

const store = useUserStore()
const router = useRouter()

const handleCommand = (command) => {
  if (command === 'logout') {
    store.logout()
    router.push('/')
  }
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
  background: rgba(255, 255, 255, 0.82);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--xq-border);
}

.header-inner {
  height: 60px;
  display: flex;
  align-items: center;
  gap: 28px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
}

.brand-mark {
  width: 30px;
  height: 30px;
  border-radius: 9px;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: #fff;
  font-weight: 800;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
}

.brand-name {
  font-size: 18px;
  font-weight: 800;
  letter-spacing: 0.5px;
}

.nav {
  flex: 1;
  display: flex;
  gap: 8px;
}

.nav-link {
  padding: 6px 14px;
  border-radius: 8px;
  color: var(--xq-text-secondary);
  font-size: 14px;
  transition: all 0.2s;
}

.nav-link:hover,
.nav-link.router-link-exact-active {
  color: var(--xq-primary);
  background: #eef0ff;
}

.user-area {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 10px 4px 4px;
  border-radius: 999px;
  border: 1px solid var(--xq-border);
  background: #fff;
}

.user-name {
  font-size: 13px;
  color: var(--xq-text);
  max-width: 110px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.site-main {
  flex: 1;
}

.site-footer {
  border-top: 1px solid var(--xq-border);
  padding: 22px 0;
  color: var(--xq-text-secondary);
  font-size: 13px;
  text-align: center;
}

.footer-divider {
  margin: 0 10px;
  opacity: 0.4;
}
</style>
