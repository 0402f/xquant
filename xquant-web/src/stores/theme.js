import { computed, reactive, ref } from 'vue'
import { getThemeSettingApi } from '../api'
import { visibleNav } from '../layouts/frontNav'

export const themeState = reactive({ navStyle: 'paper', navColor: '#14532d', hiddenTabs: [] })
const ready = ref(false)
// 首次读取完成前不展示可配置入口，避免已隐藏的栏目在刷新时闪现。
export const visibleTabs = computed(() => ready.value ? visibleNav(themeState.hiddenTabs) : [])

export function isTabVisible(name) {
  return visibleTabs.value.some(tab => tab.name === name)
}

let pending = null

export function loadTheme() {
  if (pending) return pending
  pending = getThemeSettingApi()
    .then((t) => {
      if (t && typeof t === 'object') applyTheme(t)
    })
    .catch(() => {})
    .finally(() => {
      ready.value = true
      pending = null
    })
  return pending
}

export function applyTheme(theme) {
  themeState.navStyle = theme?.navStyle || 'paper'
  themeState.navColor = theme?.navColor || '#14532d'
  themeState.hiddenTabs = Array.isArray(theme?.hiddenTabs) ? [...theme.hiddenTabs] : []
  ready.value = true
}
