import { reactive } from 'vue'
import { getThemeSettingApi } from '../api'

export const themeState = reactive({ navStyle: 'paper', navColor: '#14532d' })

let pending = null

export function loadTheme() {
  if (pending) return pending
  pending = getThemeSettingApi()
    .then((t) => {
      if (t && typeof t === 'object') applyTheme(t)
    })
    .catch(() => {})
    .finally(() => {
      pending = null
    })
  return pending
}

export function applyTheme(theme) {
  themeState.navStyle = theme?.navStyle || 'paper'
  themeState.navColor = theme?.navColor || '#14532d'
}
