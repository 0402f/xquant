<template>
  <div v-loading="loading">
    <section class="settings-card theme-card">
      <header class="card-head">
        <span class="card-kicker">02 · NAVIGATION</span>
        <h3 class="card-title">导航栏主题</h3>
        <p class="card-sub">自适应玻璃会随首页背景和明暗模式切换。也可以固定为深色玻璃，或为导航指定颜色。</p>
      </header>

      <div class="nav-mini" :class="navMiniClass" :style="navMiniStyle">
        <BrandLogo :size="22" font-size="14px" />
        <span class="nav-mini-links">
          <span class="on">首页</span>
          <span>博客</span>
        </span>
        <span class="nav-mini-user">登录</span>
      </div>
      <p class="preview-hint">导航颜色预览</p>

      <el-form label-position="top">
        <el-form-item label="导航样式">
          <el-radio-group v-model="theme.navStyle">
            <el-radio-button value="paper">自适应玻璃</el-radio-button>
            <el-radio-button value="glass">深色玻璃</el-radio-button>
            <el-radio-button value="custom">自定义颜色</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item v-if="theme.navStyle === 'custom'" label="导航颜色">
          <div class="field-row">
            <el-color-picker v-model="theme.navColor" :predefine="presetColors" />
            <span class="hint">当前：{{ theme.navColor }}（深色自动配白字）</span>
          </div>
        </el-form-item>

        <div class="form-actions">
          <el-button type="primary" :loading="savingTheme" @click="saveTheme">保存主题</el-button>
        </div>
      </el-form>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import BrandLogo from '../../../components/BrandLogo.vue'
import { adminGetThemeSettingApi, adminSaveThemeSettingApi } from '../../../api'
import { applyTheme } from '../../../stores/theme'

const loading = ref(false)
const savingTheme = ref(false)
const theme = reactive({ navStyle: 'paper', navColor: '#14532d' })

const presetColors = ['#14532d', '#0f766e', '#1e3a2f', '#365314', '#9a3412', '#1e293b', '#0f172a']

function hexLuminance(hex) {
  const m = /^#([0-9a-fA-F]{6})$/.exec(hex || '')
  if (!m) return 1
  const n = parseInt(m[1], 16)
  const [r, g, b] = [(n >> 16) & 255, (n >> 8) & 255, n & 255].map((v) => {
    const c = v / 255
    return c <= 0.03928 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4
  })
  return 0.2126 * r + 0.7152 * g + 0.0722 * b
}

const navMiniLight = computed(() => {
  if (theme.navStyle === 'glass') return true
  if (theme.navStyle === 'custom') return hexLuminance(theme.navColor) < 0.45
  return false
})
const navMiniClass = computed(() => [
  theme.navStyle === 'glass' ? 'mini-glass' : '',
  navMiniLight.value ? 'mini-light' : ''
])
const navMiniStyle = computed(() =>
  theme.navStyle === 'custom' ? { background: theme.navColor } : {}
)

const load = async () => {
  loading.value = true
  try {
    Object.assign(theme, await adminGetThemeSettingApi())
  } catch (e) {
    // 读取失败时保持默认米纸导航
  } finally {
    loading.value = false
  }
}

const saveTheme = async () => {
  savingTheme.value = true
  try {
    const saved = await adminSaveThemeSettingApi({ ...theme })
    applyTheme(saved)
    ElMessage.success('导航主题已保存')
  } finally {
    savingTheme.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.nav-mini {
  display: flex;
  align-items: center;
  gap: 20px;
  height: 58px;
  padding: 0 18px;
  border: 1px solid var(--xq-line);
  border-radius: 32px;
  background: var(--xq-glass-bg-strong);
  color: var(--xq-ink);
  overflow: hidden;
  transition: background 0.2s, border-color 0.2s;
}

.nav-mini-links {
  display: flex;
  gap: 16px;
  align-items: center;
  font-size: 12.5px;
  color: var(--xq-ink-muted);
}

.nav-mini-links .on {
  color: var(--xq-ink);
  font-weight: 600;
  padding: 8px 12px;
  border-radius: 22px;
  background: var(--xq-primary);
  color: white;
}

.nav-mini-user {
  margin-left: auto;
  font-size: 12px;
  color: var(--xq-ink-muted);
}

.nav-mini.mini-glass {
  background: rgb(22 40 75 / .7);
  border-color: rgba(255, 253, 247, 0.16);
  backdrop-filter: blur(10px);
}

.nav-mini.mini-light {
  color: var(--xq-sheet);
}

.nav-mini.mini-light :deep(.brand-logo) {
  --brand-mark: var(--xq-sheet);
}

.nav-mini.mini-light .nav-mini-links,
.nav-mini.mini-light .nav-mini-user {
  color: rgba(255, 253, 247, 0.75);
}

.nav-mini.mini-light .nav-mini-links .on {
  color: var(--xq-ink); background: white;
}

.theme-card :deep(.el-form) {
  margin-top: 16px;
}
</style>
