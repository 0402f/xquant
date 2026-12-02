import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const routes = [
  {
    path: '/',
    component: () => import('../layouts/FrontLayout.vue'),
    children: [
      { path: '', name: 'landing', component: () => import('../views/front/Landing.vue'), meta: { landing: true } },
      { path: 'blog', name: 'blog', component: () => import('../views/front/Home.vue') },
      { path: 'article/:id', name: 'article', component: () => import('../views/front/ArticleDetail.vue') }
    ]
  },
  { path: '/login', name: 'login', component: () => import('../views/Login.vue') },
  { path: '/register', name: 'register', component: () => import('../views/Register.vue') },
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
      { path: 'settings', name: 'adminSettings', component: () => import('../views/admin/Settings.vue') }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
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
      return { path: '/login', query: { redirect: to.fullPath } }
    }
    if (!store.isAdmin) {
      return { path: '/' }
    }
  }
})

export default router
