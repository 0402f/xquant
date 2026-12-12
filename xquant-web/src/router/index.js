import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'
import { openAuthDialog } from '../stores/authDialog'
import { applyColorMode } from '../stores/colorMode'

const routes = [
  {
    path: '/',
    component: () => import('../layouts/FrontLayout.vue'),
    children: [
      { path: '', name: 'cosmos', alias: '/cosmos', component: () => import('../views/front/Cosmos.vue'), meta: { hideFooter: true, hideScrollbar: true } },
      { path: 'home', name: 'landing', component: () => import('../views/front/Landing.vue'), meta: { landing: true } },
      { path: 'blog', name: 'blog', component: () => import('../views/front/Home.vue'), meta: { hideScrollbar: true } },
      { path: 'works', name: 'works', component: () => import('../views/front/Works.vue'), meta: { hideFooter: true, hideScrollbar: true } },
      { path: 'article/:id', name: 'article', component: () => import('../views/front/ArticleDetail.vue'), meta: { hideScrollbar: true } },
      { path: 'moments', name: 'moments', component: () => import('../views/front/Moments.vue'), meta: { hideScrollbar: true } },
      { path: 'friends', name: 'friends', component: () => import('../views/front/Friends.vue'), meta: { hideFooter: true, hideScrollbar: true } },
      { path: 'gallery', name: 'gallery', component: () => import('../views/front/Gallery.vue'), meta: { hideFooter: true, hideScrollbar: true } },
      { path: 'music', name: 'music', component: () => import('../views/front/Music.vue'), meta: { hideScrollbar: true } }
    ]
  },
  {
    path: '/admin',
    component: () => import('../layouts/AdminLayout.vue'),
    meta: { requiresAdmin: true },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', name: 'dashboard', component: () => import('../views/admin/Dashboard.vue') },
      { path: 'articles', name: 'adminArticles', component: () => import('../views/admin/Articles.vue') },
      { path: 'articles/edit/:id?', name: 'adminArticleEdit', component: () => import('../views/admin/ArticleEdit.vue') },
      { path: 'categories', name: 'adminCategories', component: () => import('../views/admin/Categories.vue') },
      { path: 'tags', name: 'adminTags', component: () => import('../views/admin/Tags.vue') },
      { path: 'comments', name: 'adminComments', component: () => import('../views/admin/Comments.vue') },
      { path: 'users', name: 'adminUsers', component: () => import('../views/admin/Users.vue') },
      { path: 'files', name: 'adminFiles', component: () => import('../views/admin/Files.vue') },
      { path: 'music', name: 'adminMusic', component: () => import('../views/admin/Music.vue') },
      { path: 'gallery', name: 'adminGallery', component: () => import('../views/admin/Gallery.vue') },
      { path: 'projects', name: 'adminProjects', component: () => import('../views/admin/Projects.vue') },
      { path: 'friends', name: 'adminFriends', component: () => import('../views/admin/Friends.vue') },
      {
        path: 'settings',
        name: 'adminSettings',
        redirect: '/admin/settings/hero',
        component: () => import('../views/admin/SettingsLayout.vue'),
        children: [
          { path: 'hero', name: 'adminSettingsHero', component: () => import('../views/admin/settings/HeroSettings.vue') },
          { path: 'theme', name: 'adminSettingsTheme', component: () => import('../views/admin/settings/ThemeSettings.vue') },
          { path: 'author', name: 'adminSettingsAuthor', component: () => import('../views/admin/settings/AuthorSettings.vue') },
          { path: 'carousel', name: 'adminSettingsCarousel', component: () => import('../views/admin/settings/CarouselSettings.vue') }
        ]
      }
    ]
  },
  { path: '/:pathMatch(.*)*', component: { render: () => null }, beforeEnter: (to) => {
      if (to.path === '/login' || to.path === '/register') {
        const redirect = typeof to.query.redirect === 'string' ? to.query.redirect : ''
        openAuthDialog(to.path === '/register' ? 'register' : 'login', redirect)
      }
      return '/'
    }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    return savedPosition || { top: 0 }
  }
})

router.beforeEach((to) => {
  const store = useUserStore()
  if (to.meta.requiresAdmin) {
    if (!store.isLogin) {
      openAuthDialog('login', to.fullPath)
      return '/'
    }
    if (!store.isAdmin) {
      return '/'
    }
  }
})

router.afterEach((to) => {
  document.documentElement.classList.toggle('xq-no-scrollbar', !!to.meta.landing || !!to.meta.hideScrollbar)
  document.body.classList.toggle('xq-admin', to.path.startsWith('/admin'))
  applyColorMode(to.path)
})

export default router
