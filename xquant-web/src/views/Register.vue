<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="auth-brand">
        <span class="brand-mark">X</span>
        <span class="brand-name">XQuant</span>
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
        已有账号？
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
