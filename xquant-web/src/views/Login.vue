<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="auth-brand">
        <span class="brand-mark">X</span>
        <span class="brand-name">XQuant</span>
      </div>
      <h2 class="auth-title">欢迎回来</h2>
      <p class="auth-subtitle">登录你的 XQuant 账号</p>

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
        还没有账号？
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
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(160deg, #1e1b4b 0%, #4338ca 55%, #7c3aed 100%);
  padding: 20px;
}

.auth-card {
  width: 380px;
  background: #fff;
  border-radius: 18px;
  padding: 38px 34px 28px;
  box-shadow: 0 24px 60px rgba(15, 15, 60, 0.35);
}

.auth-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  justify-content: center;
  margin-bottom: 22px;
}

.brand-mark {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: #fff;
  font-weight: 800;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 17px;
}

.brand-name {
  font-size: 20px;
  font-weight: 800;
}

.auth-title {
  text-align: center;
  margin: 0 0 6px;
  font-size: 22px;
}

.auth-subtitle {
  text-align: center;
  color: var(--xq-text-secondary);
  font-size: 13.5px;
  margin: 0 0 26px;
}

.auth-btn {
  width: 100%;
  margin-top: 4px;
}

.auth-footer {
  margin-top: 22px;
  text-align: center;
  font-size: 13.5px;
  color: var(--xq-text-secondary);
}

.auth-link {
  color: var(--xq-primary);
  font-weight: 600;
}

.back-link {
  margin-left: 16px;
  color: var(--xq-text-secondary);
  font-weight: 400;
}
</style>
