import { ref } from 'vue'

const STORAGE_KEY = 'xquant_color_mode'

export const colorMode = ref(localStorage.getItem(STORAGE_KEY) === 'dark' ? 'dark' : 'light')

export const applyColorMode = (path) => {
  const dark = colorMode.value === 'dark' && !String(path || '').startsWith('/admin')
  document.documentElement.classList.toggle('xq-dark', dark)
}

export const toggleColorMode = (path) => {
  colorMode.value = colorMode.value === 'dark' ? 'light' : 'dark'
  localStorage.setItem(STORAGE_KEY, colorMode.value)
  applyColorMode(path)
}
