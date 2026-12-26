<template>
  <div v-loading="loading">
    <el-result v-if="loadFailed" icon="warning" title="导航设置加载失败">
      <template #extra><el-button @click="load">重新加载</el-button></template>
    </el-result>
    <section v-else class="settings-card theme-card">
      <header class="card-head">
        <span class="card-kicker">02 · NAVIGATION</span>
        <h3 class="card-title">前台导航</h3>
        <p class="card-sub">选择要显示的栏目，保存后同步更新电脑导航、手机菜单和首页快捷入口。隐藏后仍可通过原链接访问。</p>
      </header>

      <div class="tab-heading">
        <strong>已显示 {{ preview.length }} / {{ frontNav.length }}</strong>
        <el-button link type="primary" :disabled="!theme.hiddenTabs.length || savingTheme"
          @click="theme.hiddenTabs = []">全部显示</el-button>
      </div>
      <div class="tab-options">
        <div v-for="tab in frontNav" :key="tab.name" class="tab-option" :class="{ off: theme.hiddenTabs.includes(tab.name) }">
          <el-icon><component :is="tab.icon" /></el-icon>
          <span>{{ tab.label }}</span>
          <el-switch :model-value="!theme.hiddenTabs.includes(tab.name)" :aria-label="'显示' + tab.label"
            :disabled="savingTheme" @change="setVisible(tab.name, $event)" />
        </div>
      </div>
      <p v-if="theme.hiddenTabs.includes('landing')" class="hint">隐藏首页标签后，点击站点标志仍可返回首页。</p>
      <p v-if="!preview.length" class="hint">所有栏目已隐藏，手机菜单按钮也将隐藏。</p>

      <h4>导航预览</h4>
      <div class="nav-mini" :class="navMiniClass" :style="navMiniStyle">
        <BrandLogo :size="22" font-size="14px" />
        <span v-if="preview.length" class="nav-mini-links">
          <span v-for="(tab, index) in preview" :key="tab.name" :class="{ on: index === 0 }">{{ tab.label }}</span>
        </span>
        <span class="nav-mini-user">登录</span>
      </div>

      <el-form label-position="top" :disabled="savingTheme">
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
          <el-button type="primary" :loading="savingTheme" :disabled="loading" @click="saveTheme">保存导航设置</el-button>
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
import { frontNav, visibleNav } from '../../../layouts/frontNav'

const loading = ref(true)
const loadFailed = ref(false)
const savingTheme = ref(false)
const theme = reactive({ navStyle: 'paper', navColor: '#14532d', hiddenTabs: [] })
const preview = computed(() => visibleNav(theme.hiddenTabs))

function setVisible(name, visible) {
  theme.hiddenTabs = visible
    ? theme.hiddenTabs.filter(tab => tab !== name)
    : [...theme.hiddenTabs, name]
}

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
  loadFailed.value = false
  try {
    const saved = await adminGetThemeSettingApi()
    Object.assign(theme, saved, { hiddenTabs: Array.isArray(saved.hiddenTabs) ? saved.hiddenTabs : [] })
  } catch {
    loadFailed.value = true
  } finally {
    loading.value = false
  }
}

const saveTheme = async () => {
  savingTheme.value = true
  try {
    const saved = await adminSaveThemeSettingApi({ ...theme })
    if (theme.hiddenTabs.length && !Array.isArray(saved.hiddenTabs)) {
      ElMessage.error('当前服务端尚不支持保存导航栏目，请更新后端后重试')
      return
    }
    applyTheme(saved)
    ElMessage.success('导航设置已保存')
  } finally {
    savingTheme.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.tab-heading, .tab-option { display: flex; align-items: center; gap: 10px; font-size: 14px; }
.tab-heading { justify-content: space-between; margin-bottom: 10px; }
.tab-options {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 10px;
}
.tab-option {
  padding: 10px 14px;
  border-radius: 16px;
  background: #f2f6ff;
  border: 1px solid #e3ebff;
  transition: border-color .2s, background .2s;
}
.tab-option:hover { border-color: #a5baff; }
.tab-option .el-icon { color: var(--xq-primary); font-size: 18px; }
.tab-option.off { color: var(--xq-ink-muted); background: var(--xq-glass-line); }
.tab-option.off .el-icon { color: inherit; }
.tab-option .el-switch { margin-left: auto; }
h4 { margin: 24px 0 10px; font-size: 14px; }
.nav-mini {
  display: flex;
  align-items: center;
  gap: 20px;
  min-height: 58px;
  padding: 10px 18px;
  border: 1px solid var(--xq-line);
  border-radius: 32px;
  background: var(--xq-glass-bg-strong);
  color: var(--xq-ink);
  overflow: hidden;
  transition: background 0.2s, border-color 0.2s;
}

.nav-mini-links {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 16px;
  white-space: nowrap;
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
  flex: none;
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

@media (max-width: 980px) {
  .tab-options { grid-template-columns: repeat(3,minmax(0,1fr)); }
}
@media (max-width: 640px) {
  .settings-shell .theme-card { padding: 18px 14px; }
  .tab-options { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .tab-option { padding: 7px 9px; gap: 5px; }
  .nav-mini { flex-wrap: wrap; gap: 12px; border-radius: 18px; }
  .nav-mini-links { order: 1; width: 100%; }
  .theme-card :deep(.el-radio-button__inner) { padding-inline: 9px; font-size: 12px; }
}
@media (max-width: 360px) {
  .tab-option .el-icon { display: none; }
}
</style>
