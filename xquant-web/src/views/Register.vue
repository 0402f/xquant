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
      <h2 class="auth-title">创建账号</h2>
      <p class="auth-subtitle">注册后即可评论与互动</p>

      <el-form :model="form" @keyup.enter="submit">
        <el-form-item>
          <el-input v-model="form.username" placeholder="用户名（4-20 位）" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.nickname" placeholder="昵称（可选）" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="密码（6-32 位）" size="large" show-password />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.confirmPassword" type="password" placeholder="确认密码" size="large" show-password />
        </el-form-item>
        <el-button type="primary" size="large" class="auth-btn" :loading="loading" @click="submit">
          注 册
        </el-button>
      </el-form>

      <div class="auth-footer">
        <span>已有账号？</span>
        <router-link to="/login" class="auth-link">直接登录</router-link>
        <router-link to="/" class="auth-link back-link">返回首页</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { registerApi } from '../api'
import BrandLogo from '../components/BrandLogo.vue'

const router = useRouter()

const form = reactive({ username: '', nickname: '', password: '', confirmPassword: '' })
const loading = ref(false)

const submit = async () => {
  if (!form.username || !form.password) {
    ElMessage.warning('请填写用户名和密码')
    return
  }
  if (form.password !== form.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  loading.value = true
  try {
    await registerApi({
      username: form.username,
      password: form.password,
      nickname: form.nickname || undefined
    })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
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
