import { ref } from 'vue'

const STORAGE_KEY = 'xquant_color_mode'
const systemDark = window.matchMedia('(prefers-color-scheme: dark)')

const storedMode = localStorage.getItem(STORAGE_KEY)

export const colorMode = ref(
  storedMode === 'dark' || storedMode === 'light'
    ? storedMode
    : systemDark.matches
      ? 'dark'
      : 'light'
)

const syncMetaThemeColor = (dark) => {
  document
    .querySelector('meta[name="theme-color"]')
    ?.setAttribute('content', dark ? '#0d1424' : '#eff4fc')
}

export const applyColorMode = (path) => {
  const dark = colorMode.value === 'dark' && !String(path || '').startsWith('/admin')
  const root = document.documentElement
  root.classList.toggle('xq-dark', dark)
  root.style.colorScheme = dark ? 'dark' : 'light'
  syncMetaThemeColor(dark)
}

const prefersReducedMotion = () =>
  window.matchMedia('(prefers-reduced-motion: reduce)').matches

const commitWithFade = (commit) => {
  const root = document.documentElement
  root.classList.add('xq-theme-fade')
  commit()
  window.setTimeout(() => root.classList.remove('xq-theme-fade'), 420)
}

// point: 触发切换的屏幕坐标，新主题以该点为圆心径向扩散
export const toggleColorMode = (path, point) => {
  const next = colorMode.value === 'dark' ? 'light' : 'dark'
  const commit = () => {
    colorMode.value = next
    localStorage.setItem(STORAGE_KEY, next)
    applyColorMode(path)
  }

  if (prefersReducedMotion()) {
    commit()
    return
  }

  // 页面不可见时浏览器会中止过渡，直接切换避免无谓异常
  if (document.visibilityState === 'hidden') {
    commit()
    return
  }

  if (typeof document.startViewTransition !== 'function') {
    commitWithFade(commit)
    return
  }

  const x = point?.x ?? window.innerWidth - 48
  const y = point?.y ?? 36
  const radius = Math.hypot(
    Math.max(x, window.innerWidth - x),
    Math.max(y, window.innerHeight - y)
  )
  const root = document.documentElement
  root.style.setProperty('--xq-vt-x', `${x}px`)
  root.style.setProperty('--xq-vt-y', `${y}px`)
  root.style.setProperty('--xq-vt-r', `${radius}px`)
  const transition = document.startViewTransition(commit)
  transition.ready.catch(() => {})
  transition.finished.catch(() => {})
}

// 未手动选择过时跟随系统；其余标签页切换时同步
systemDark.addEventListener('change', (event) => {
  if (localStorage.getItem(STORAGE_KEY)) return
  colorMode.value = event.matches ? 'dark' : 'light'
  applyColorMode(location.pathname)
})

window.addEventListener('storage', (event) => {
  if (event.key !== STORAGE_KEY) return
  const next = event.newValue
  if ((next === 'dark' || next === 'light') && next !== colorMode.value) {
    colorMode.value = next
    applyColorMode(location.pathname)
  }
})
