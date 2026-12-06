import { ChatDotRound, Collection, DataLine, Headset, Setting } from '@element-plus/icons-vue'

export const adminNav = [
  {
    key: 'dashboard',
    label: '数据看板',
    en: 'OVERVIEW',
    icon: DataLine,
    path: '/admin/dashboard',
    tabs: []
  },
  {
    key: 'content',
    label: '内容管理',
    en: 'CONTENT',
    icon: Collection,
    path: '/admin/articles',
    tabs: [
      { label: '文章管理', path: '/admin/articles', names: ['adminArticles', 'adminArticleEdit'] },
      { label: '相册管理', path: '/admin/gallery', names: ['adminGallery'] },
      { label: '友链管理', path: '/admin/friends', names: ['adminFriends'] },
      { label: '分类管理', path: '/admin/categories', names: ['adminCategories'] },
      { label: '标签管理', path: '/admin/tags', names: ['adminTags'] }
    ]
  },
  {
    key: 'community',
    label: '社区管理',
    en: 'COMMUNITY',
    icon: ChatDotRound,
    path: '/admin/comments',
    tabs: [
      { label: '评论管理', path: '/admin/comments', names: ['adminComments'] },
      { label: '用户管理', path: '/admin/users', names: ['adminUsers'] }
    ]
  },
  {
    key: 'music',
    label: '音乐管理',
    en: 'MUSIC',
    icon: Headset,
    path: '/admin/music',
    tabs: [
      { label: '我喜欢的音乐', path: '/admin/music', names: ['adminMusic'] }
    ]
  },
  {
    key: 'system',
    label: '系统管理',
    en: 'SYSTEM',
    icon: Setting,
    path: '/admin/files',
    tabs: [
      { label: '文件管理', path: '/admin/files', names: ['adminFiles'] },
      { label: '站点设置', path: '/admin/settings', names: ['adminSettings'] }
    ]
  }
]
