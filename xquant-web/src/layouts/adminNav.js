import {
  DataAnalysis, Document, Folder, PriceTag, Grid, Picture, Files, Headset,
  ChatDotRound, Connection, User, Setting, Monitor, Menu, Postcard, Film
} from '@element-plus/icons-vue'

export const adminNav = [
  { label: '工作台', items: [
    { label: '数据看板', icon: DataAnalysis, path: '/admin/dashboard' },
    { label: '站点设置', icon: Setting, path: '/admin/settings/hero', match: '/admin/settings' }
  ] },
  { label: '内容', items: [
    { label: '文章管理', icon: Document, path: '/admin/articles' },
    { label: '分类管理', icon: Folder, path: '/admin/categories' },
    { label: '标签管理', icon: PriceTag, path: '/admin/tags' },
    { label: '作品管理', icon: Grid, path: '/admin/projects' }
  ] },
  { label: '媒体', items: [
    { label: '相册管理', icon: Picture, path: '/admin/gallery' },
    { label: '文件管理', icon: Files, path: '/admin/files' },
    { label: '音乐管理', icon: Headset, path: '/admin/music' }
  ] },
  { label: '社区', items: [
    { label: '评论管理', icon: ChatDotRound, path: '/admin/comments', badge: 'comments' },
    { label: '友链管理', icon: Connection, path: '/admin/friends', badge: 'applies' },
    { label: '用户管理', icon: User, path: '/admin/users' }
  ] }
]

export const settingsTabs = [
  { label: '首页背景', path: '/admin/settings/hero', icon: Monitor },
  { label: '导航设置', path: '/admin/settings/theme', icon: Menu },
  { label: '作者档案', path: '/admin/settings/author', icon: Postcard },
  { label: '博客轮播', path: '/admin/settings/carousel', icon: Film }
]
