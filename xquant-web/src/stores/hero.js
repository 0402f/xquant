import { reactive } from 'vue'
import { getHeroSettingApi } from '../api'

export const HERO_TEXT_DEFAULTS = {
  eyebrow: 'RIDGE · 知识山脊',
  title: '记录技术与思考',
  slogan: '在知识山脊上，持续前行'
}

export const heroState = reactive({
  type: 'default',
  color: '',
  imageUrl: '',
  videoUrl: '',
  ...HERO_TEXT_DEFAULTS
})

let pending = null

export function loadHero() {
  if (pending) return pending
  pending = getHeroSettingApi()
    .then((h) => {
      if (h && typeof h === 'object') Object.assign(heroState, h)
    })
    .catch(() => {})
    .finally(() => {
      pending = null
    })
  return pending
}
