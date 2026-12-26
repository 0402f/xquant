<template>
  <div class="admin-shell" @keydown.esc="menuOpen = false">
    <div v-if="menuOpen" class="aside-mask" @click="menuOpen = false"></div>
    <aside ref="sidebar" id="console-nav" class="admin-aside" :class="{ open: menuOpen }">
      <router-link class="aside-brand" to="/admin/dashboard" @click="menuOpen = false">
        <BrandLogo :size="27" font-size="22px" /><span>ADMIN</span>
      </router-link>
      <nav aria-label="后台导航">
        <section v-for="group in adminNav" :key="group.label">
          <h2>{{ group.label }}</h2>
          <router-link v-for="item in group.items" :key="item.path" :to="item.path"
            :class="{ selected: active === item }" :aria-current="active === item ? 'page' : undefined"
            @click="menuOpen = false">
            <el-icon><component :is="item.icon" /></el-icon>{{ item.label }}
            <b v-if="badges[item.badge]">{{ badges[item.badge] > 99 ? '99+' : badges[item.badge] }}</b>
          </router-link>
        </section>
      </nav>
    </aside>

    <div class="admin-body" :inert="menuOpen && narrow">
      <header class="admin-topbar">
        <button type="button" ref="menuButton" class="mobile-menu" aria-controls="console-nav" :aria-expanded="menuOpen"
          aria-label="打开后台导航" @click="menuOpen = true"><el-icon><Expand /></el-icon></button>
        <span class="section-name">{{ group.label }} <el-icon><ArrowRight /></el-icon></span>
        <h1>{{ editing ? (route.params.id ? '编辑文章' : '写文章') : active.label }}</h1>
        <el-select ref="jump" class="jump" filterable automatic-dropdown :model-value="null" :placeholder="editing ? '快速前往' : '快速前往    Ctrl K'"
          no-match-text="没有匹配的页面" @change="router.push($event)">
          <template #prefix><el-icon><Search /></el-icon></template>
          <el-option v-for="item in destinations" :key="item.path" :value="item.path" :label="item.label">
            <el-icon style="vertical-align: middle; margin-right: 10px"><component :is="item.icon" /></el-icon>{{ item.label }}
          </el-option>
        </el-select>
        <router-link class="front-link" to="/" target="_blank" title="查看前台">
          <el-icon><House /></el-icon><span>查看前台</span>
        </router-link>
        <router-link v-if="!editing" to="/admin/articles/edit" class="compose" aria-label="写文章">
          <el-icon><Plus /></el-icon><span>写文章</span>
        </router-link>
        <el-dropdown trigger="click" @command="logout">
          <button class="user-chip" aria-label="账户菜单">
            <el-avatar :size="32" :src="store.user?.avatar">{{ username[0] }}</el-avatar>
            <span>{{ username }}</span><el-icon><ArrowDown /></el-icon>
          </button>
          <template #dropdown>
            <el-dropdown-menu><el-dropdown-item command="logout">退出登录</el-dropdown-item></el-dropdown-menu>
          </template>
        </el-dropdown>
      </header>
      <main ref="mainRef" class="admin-main" :class="{ 'has-player': playerState.visible }">
        <router-view v-slot="{ Component }">
          <transition name="adm-page" mode="out-in">
            <component :is="Component" :key="pageKey" />
          </transition>
        </router-view>
      </main>
    </div>
    <MusicPlayerBar />
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, onBeforeUnmount, provide, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowRight, ArrowDown, Expand, House, Plus, Search } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { playerState } from '../stores/musicPlayer'
import BrandLogo from '../components/BrandLogo.vue'
import MusicPlayerBar from '../components/MusicPlayerBar.vue'
import { adminNav, settingsTabs } from './adminNav'
import { adminGetCommentsApi, adminGetFriendAppliesApi } from '../api'
import '../styles/admin.css'

const store = useUserStore()
const route = useRoute()
const router = useRouter()
const username = computed(() => store.user?.nickname || store.user?.username || '管理员')
const editing = computed(() => route.name === 'adminArticleEdit')
const matches = item => route.path.startsWith(item.match || item.path)
const group = computed(() => adminNav.find(g => g.items.some(matches)) || adminNav[0])
const active = computed(() => group.value.items.find(matches) || group.value.items[0])
const destinations = [...adminNav.flatMap(g => g.items).filter(item => !item.match), ...settingsTabs]
const pageKey = computed(() => editing.value ? route.path : route.matched[1]?.path)
const mainRef = ref(null)
const jump = ref(null)
const menuOpen = ref(false)
const sidebar = ref(null)
const menuButton = ref(null)
watch(menuOpen, async open => {
  await nextTick()
  if (!narrow.value) return
  if (open) sidebar.value?.querySelector('.selected')?.focus()
  else menuButton.value?.focus()
})
const screen = window.matchMedia('(max-width: 850px)')
const narrow = ref(screen.matches)
const resize = () => {
  narrow.value = screen.matches
  menuOpen.value = false
}
const shortcut = event => {
  if (!narrow.value && !editing.value && (event.ctrlKey || event.metaKey) && event.key.toLowerCase() === 'k') {
    event.preventDefault()
    jump.value?.focus()
  }
}
const badges = reactive({ comments: 0, applies: 0 })
let badgeRequest = 0
const loadBadges = async () => {
  const request = ++badgeRequest
  const [commentsRes, appliesRes] = await Promise.allSettled([
    adminGetCommentsApi({ page: 1, size: 1, status: 0 }),
    adminGetFriendAppliesApi()
  ])
  if (request !== badgeRequest) return
  if (commentsRes.status === 'fulfilled') badges.comments = Number(commentsRes.value?.total) || 0
  if (appliesRes.status === 'fulfilled') {
    badges.applies = (appliesRes.value || []).filter((item) => item?.status === 0).length
  }
}

provide('refreshAdminBadges', loadBadges)
watch(() => route.path, () => {
  mainRef.value?.scrollTo({ top: 0 })
  menuOpen.value = false
  loadBadges()
})
onMounted(() => {
  loadBadges()
  screen.addEventListener('change', resize)
  window.addEventListener('keydown', shortcut)
})
onBeforeUnmount(() => {
  screen.removeEventListener('change', resize)
  window.removeEventListener('keydown', shortcut)
})
const logout = () => {
  store.logout()
  router.push('/')
}
</script>
