import { House, Reading, FolderOpened, Picture, Headset, ChatDotRound, Link } from '@element-plus/icons-vue'

// 以路由名作为配置键，导航、首页快捷入口和后台预览共用同一顺序。
export const frontNav = [
  { name: 'landing', label: '首页', icon: House },
  { name: 'blog', label: '博客', icon: Reading },
  { name: 'works', label: '作品', icon: FolderOpened, shortcut: '作品集', description: '项目与实验' },
  { name: 'gallery', label: '画廊', icon: Picture, shortcut: '影像画廊', description: '镜头下的日常' },
  { name: 'music', label: '音乐', icon: Headset, shortcut: '山脊电台', description: '收藏的旋律' },
  { name: 'moments', label: '说说', icon: ChatDotRound },
  { name: 'friends', label: '友链', icon: Link }
]

export function visibleNav(hiddenTabs) {
  return frontNav.filter(tab => !hiddenTabs.includes(tab.name))
}
