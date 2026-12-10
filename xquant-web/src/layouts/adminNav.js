import { ChatDotRound, DataLine, Document, Headset, Setting } from '@element-plus/icons-vue'

export const adminNav = [
  {
    key: 'dashboard',
    label: '数据看板',
    en: 'OVERVIEW',
    icon: DataLine,
    path: '/admin/dashboard',
    names: ['dashboard'],
    tabs: []
  },
  {
    key: 'content',
    label: '内容管理',
    en: 'CONTENT',
    icon: Document,
    path: '/admin/articles',
    names: ['adminArticles', 'adminArticleEdit', 'adminCategories', 'adminTags', 'adminGallery', 'adminProjects', 'adminFriends', 'adminFiles'],
    tabs: [
      { label: '文章管理', path: '/admin/articles', names: ['adminArticles', 'adminArticleEdit'] },
      { label: '分类管理', path: '/admin/categories', names: ['adminCategories'] },
      { label: '标签管理', path: '/admin/tags', names: ['adminTags'] },
      { label: '相册管理', path: '/admin/gallery', names: ['adminGallery'] },
      { label: '作品管理', path: '/admin/projects', names: ['adminProjects'] },
      { label: '友链管理', path: '/admin/friends', names: ['adminFriends'], badge: 'applies' },
      { label: '文件管理', path: '/admin/files', names: ['adminFiles'] }
    ]
  },
  {
    key: 'community',
    label: '社区管理',
    en: 'COMMUNITY',
    icon: ChatDotRound,
    path: '/admin/comments',
    names: ['adminComments', 'adminUsers'],
    tabs: [
      { label: '评论管理', path: '/admin/comments', names: ['adminComments'], badge: 'comments' },
      { label: '用户管理', path: '/admin/users', names: ['adminUsers'] }
    ]
  },
  {
    key: 'music',
    label: '音乐管理',
    en: 'MUSIC',
    icon: Headset,
    path: '/admin/music',
    names: ['adminMusic'],
    tabs: []
  },
  {
    key: 'settings',
    label: '站点设置',
    en: 'SETTINGS',
    icon: Setting,
    path: '/admin/settings/hero',
    names: ['adminSettings', 'adminSettingsHero', 'adminSettingsTheme', 'adminSettingsAuthor', 'adminSettingsCarousel'],
    tabs: [
      { label: '首页 Hero', path: '/admin/settings/hero', names: ['adminSettingsHero'] },
      { label: '导航主题', path: '/admin/settings/theme', names: ['adminSettingsTheme'] },
      { label: '作者档案', path: '/admin/settings/author', names: ['adminSettingsAuthor'] },
      { label: '博客轮播', path: '/admin/settings/carousel', names: ['adminSettingsCarousel'] }
    ]
  }
]
