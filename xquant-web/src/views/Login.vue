<template>
  <div class="auth-page">
    <svg class="auth-ridge" viewBox="0 0 900 240" preserveAspectRatio="xMidYMax slice" aria-hidden="true">
      <path d="M0 228 L140 96 L248 178 L370 42 L492 168 L610 74 L740 204 L900 88"
        fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" />
      <circle cx="370" cy="42" r="5" fill="#b45309" opacity="0.55" />
    </svg>
    <div class="auth-card">
      <div class="auth-brand">
        <BrandLogo :size="34" font-size="20px" />
      </div>
      <h2 class="auth-title">欢迎回来</h2>
      <p class="auth-subtitle">登录你的 Ridge 账号</p>

      <el-form :model="form" @keyup.enter="submit">
        <el-form-item>
          <el-input v-model="form.username" placeholder="用户名" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password />
        </el-form-item>
        <el-button type="primary" size="large" class="auth-btn" :loading="loading" @click="submit">
          登 录
        </el-button>
      </el-form>

      <div class="auth-footer">
        <span>还没有账号？</span>
        <router-link to="/register" class="auth-link">立即注册</router-link>
        <router-link to="/" class="auth-link back-link">返回首页</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import BrandLogo from '../components/BrandLogo.vue'

const store = useUserStore()
const router = useRouter()
const route = useRoute()

const form = reactive({ username: '', password: '' })
const loading = ref(false)

const submit = async () => {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    await store.login({ username: form.username, password: form.password })
    ElMessage.success('登录成功')
    router.push(route.query.redirect || (store.isAdmin ? '/admin' : '/'))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--xq-paper);
  padding: 24px;
  overflow: hidden;
}

.auth-ridge {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  width: 100%;
  height: 240px;
  color: var(--xq-primary);
  opacity: 0.08;
  pointer-events: none;
}

.auth-card {
  position: relative;
  width: 384px;
  background: var(--xq-sheet);
  border: 1px solid var(--xq-line);
  border-radius: 12px;
  padding: 40px 36px 30px;
  box-shadow: 0 22px 48px rgba(32, 42, 36, 0.1);
}

.auth-brand {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24px;
}

.auth-title {
  text-align: center;
  margin: 0 0 8px;
  font-family: var(--xq-serif);
  font-size: 27px;
  font-weight: 700;
  color: var(--xq-ink);
}

.auth-subtitle {
  text-align: center;
  color: var(--xq-ink-muted);
  font-size: 13.5px;
  letter-spacing: 0.04em;
  margin: 0 0 28px;
}

.auth-card :deep(.el-input__wrapper) {
  height: 44px;
  background: var(--xq-sheet);
  border: 1px solid var(--xq-line-strong);
  border-radius: 6px;
  box-shadow: none;
}

.auth-card :deep(.el-input__wrapper.is-focus) {
  border-color: var(--xq-primary);
  box-shadow: 0 0 0 1px rgba(20, 83, 45, 0.18);
}

.auth-btn {
  width: 100%;
  height: 44px;
  margin-top: 4px;
  font-size: 15px;
  letter-spacing: 0.3em;
}

.auth-footer {
  margin-top: 24px;
  text-align: center;
  font-size: 13.5px;
  color: var(--xq-ink-muted);
}

.auth-link {
  margin-left: 6px;
  color: var(--xq-primary);
  font-weight: 600;
  border-bottom: 1px solid rgba(20, 83, 45, 0.35);
}

.auth-link:hover {
  border-bottom-color: var(--xq-primary);
}

.back-link {
  margin-left: 18px;
  color: var(--xq-ink-muted);
  font-weight: 400;
  border-bottom-color: transparent;
}

.back-link:hover {
  color: var(--xq-primary);
  border-bottom-color: transparent;
}
</style>
