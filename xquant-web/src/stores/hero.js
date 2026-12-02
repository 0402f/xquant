import { reactive } from 'vue'
import { getHeroSettingApi } from '../api'

export const heroState = reactive({ type: 'default', color: '', imageUrl: '', videoUrl: '' })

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
