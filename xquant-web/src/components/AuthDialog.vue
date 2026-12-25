<template>
  <el-dialog v-model="state.visible" width="min(92vw, 412px)" align-center append-to-body :show-close="false"
    class="auth-dialog" @closed="onClosed">
    <div class="auth-body">
      <button class="auth-close" type="button" aria-label="关闭" @click="state.visible = false">×</button>
      <svg class="auth-ridge" viewBox="0 0 900 240" preserveAspectRatio="xMidYMax slice" aria-hidden="true">
        <path d="M0 228 L140 96 L248 178 L370 42 L492 168 L610 74 L740 204 L900 88"
          fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" />
        <circle cx="370" cy="42" r="5" fill="#b45309" opacity="0.55" />
      </svg>

      <div class="auth-brand">
        <BrandLogo :size="32" font-size="19px" />
      </div>

      <div class="auth-tabs">
        <button type="button" class="auth-tab" :class="{ on: state.mode === 'login' }"
          @click="state.mode = 'login'">登 录</button>
        <button type="button" class="auth-tab" :class="{ on: state.mode === 'register' }"
          @click="state.mode = 'register'">注 册</button>
      </div>
      <p class="auth-subtitle">
        {{ state.mode === 'login' ? '欢迎回来，登录你的 Ridge 账号' : '注册后即可评论与互动' }}
      </p>

      <el-form v-if="state.mode === 'login'" :model="loginForm" @keyup.enter="submitLogin">
        <el-form-item>
          <el-input ref="usernameInput" v-model="loginForm.username" placeholder="用户名" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="loginForm.password" type="password" placeholder="密码" size="large" show-password />
        </el-form-item>
        <el-button type="primary" size="large" round class="auth-btn" :loading="loginLoading" @click="submitLogin">
          登 录
        </el-button>
      </el-form>

      <el-form v-else :model="registerForm" @keyup.enter="submitRegister">
        <el-form-item>
          <el-input v-model="registerForm.username" placeholder="用户名（4-20 位）" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="registerForm.nickname" placeholder="昵称（可选）" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="registerForm.password" type="password" placeholder="密码（6-32 位）" size="large" show-password />
        </el-form-item>
        <el-form-item>
          <el-input v-model="registerForm.confirmPassword" type="password" placeholder="确认密码" size="large" show-password />
        </el-form-item>
        <el-button type="primary" size="large" class="auth-btn" :loading="registerLoading" @click="submitRegister">
          注 册
        </el-button>
      </el-form>

      <p class="auth-switch">
        <template v-if="state.mode === 'login'">
          还没有账号？<button type="button" class="auth-link" @click="state.mode = 'register'">立即注册</button>
        </template>
        <template v-else>
          已有账号？<button type="button" class="auth-link" @click="state.mode = 'login'">直接登录</button>
        </template>
      </p>
    </div>
  </el-dialog>
</template>

<script setup>
import { nextTick, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { registerApi } from '../api'
import { useUserStore } from '../stores/user'
import { authDialogState as state } from '../stores/authDialog'
import BrandLogo from './BrandLogo.vue'

const store = useUserStore()
const router = useRouter()

const loginForm = reactive({ username: '', password: '' })
const registerForm = reactive({ username: '', nickname: '', password: '', confirmPassword: '' })
const loginLoading = ref(false)
const registerLoading = ref(false)
const usernameInput = ref(null)

watch(
  () => state.visible,
  (visible) => {
    if (visible && state.mode === 'login') {
      nextTick(() => usernameInput.value?.focus())
    }
  }
)

function onClosed() {
  loginForm.password = ''
  registerForm.password = ''
  registerForm.confirmPassword = ''
}

async function submitLogin() {
  if (!loginForm.username || !loginForm.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loginLoading.value = true
  try {
    await store.login({ username: loginForm.username, password: loginForm.password })
    ElMessage.success('登录成功')
    const redirect = state.redirect
    state.redirect = ''
    state.visible = false
    if (redirect) router.push(redirect)
  } finally {
    loginLoading.value = false
  }
}

async function submitRegister() {
  if (!registerForm.username || !registerForm.password) {
    ElMessage.warning('请填写用户名和密码')
    return
  }
  if (registerForm.password !== registerForm.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  registerLoading.value = true
  try {
    await registerApi({
      username: registerForm.username,
      password: registerForm.password,
      nickname: registerForm.nickname || undefined
    })
    ElMessage.success('注册成功，请登录')
    loginForm.username = registerForm.username
    registerForm.password = ''
    registerForm.confirmPassword = ''
    state.mode = 'login'
  } finally {
    registerLoading.value = false
  }
}
</script>

<style>
.auth-dialog.el-dialog {
  --el-dialog-padding-primary: 0;
  background: var(--xq-glass-bg-strong);
  backdrop-filter: var(--xq-glass-blur);
  border: 1px solid var(--xq-glass-border);
  border-radius: 28px;
  overflow: hidden;
  box-shadow: 0 24px 64px rgba(32, 42, 36, 0.24);
}

.auth-dialog .el-dialog__header {
  display: none;
}

.auth-dialog .el-dialog__body {
  padding: 0;
}
</style>

<style scoped>
.auth-body {
  position: relative;
  padding: 34px 36px 30px;
  overflow: hidden;
}

.auth-ridge {
  position: absolute;
  left: 0;
  right: 0;
  bottom: -24px;
  width: 100%;
  height: 150px;
  color: var(--xq-primary);
  opacity: 0.07;
  pointer-events: none;
}

.auth-close {
  position: absolute;
  z-index: 2;
  top: 8px;
  right: 12px;
  padding: 6px;
  border: none;
  background: none;
  font-size: 22px;
  line-height: 1;
  color: var(--xq-ink-muted);
  cursor: pointer;
  transition: color 0.2s;
}

.auth-close:hover {
  color: var(--xq-ink);
}

.auth-brand {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20px;
}

.auth-tabs {
  position: relative;
  display: flex;
  justify-content: center;
  gap: 4px;
  padding: 4px;
  border-radius: 16px;
  background: var(--xq-glass-line);
}

.auth-tab {
  position: relative;
  padding: 9px;
  flex: 1;
  border-radius: 12px;
  border: none;
  background: none;
  font-size: 14px;
  letter-spacing: 0.28em;
  color: var(--xq-ink-muted);
  cursor: pointer;
  transition: color 0.2s;
}

.auth-tab:hover {
  color: var(--xq-ink);
}

.auth-tab.on {
  color: var(--xq-primary);
  font-weight: 600;
  background: var(--xq-sheet);
  box-shadow: var(--xq-glass-shadow);
}

.auth-subtitle {
  margin: 14px 0 22px;
  text-align: center;
  font-size: 12.5px;
  letter-spacing: 0.04em;
  color: var(--xq-ink-muted);
}

.auth-body :deep(.el-input__wrapper) {
  height: 44px;
  background: var(--xq-sheet);
  border: 1px solid var(--xq-line-strong);
  border-radius: 14px;
  box-shadow: none;
}

.auth-body :deep(.el-input__wrapper.is-focus) {
  border-color: var(--xq-primary);
  box-shadow: 0 0 0 1px rgba(20, 98, 214, 0.18);
}

.auth-btn {
  width: 100%;
  height: 44px;
  margin-top: 4px;
  font-size: 15px;
  letter-spacing: 0.3em;
}

.auth-switch {
  margin: 18px 0 0;
  text-align: center;
  font-size: 13px;
  color: var(--xq-ink-muted);
}

.auth-link {
  padding: 0;
  border: none;
  background: none;
  font-size: inherit;
  color: var(--xq-primary);
  font-weight: 600;
  border-bottom: 1px solid rgba(20, 83, 45, 0.35);
  cursor: pointer;
}

.auth-link:hover {
  border-bottom-color: var(--xq-primary);
}
</style>
