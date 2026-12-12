<template>
  <div class="settings-shell">
    <header class="set-banner">
      <div class="set-banner-main">
        <p class="set-banner-kicker">SITE SETTINGS · 站点设置</p>
        <h2 class="set-banner-title">站点设置</h2>
        <p class="set-banner-desc">全站外观与内容展示的配置中心：首页报头、导航主题、作者档案与博客轮播，逐项保存后立即生效。</p>
      </div>
      <div class="set-banner-side">
        <span class="set-current">
          <span class="set-current-no">{{ current.no }}</span>
          <span class="set-current-divider" aria-hidden="true"></span>
          <span class="set-current-label">{{ current.label }}</span>
        </span>
        <button type="button" class="set-preview-btn" @click="previewHome">
          预览首页 <span class="arrow">→</span>
        </button>
      </div>
      <svg class="set-banner-mark" viewBox="0 0 140 140" aria-hidden="true">
        <circle cx="70" cy="70" r="62" fill="none" stroke="currentColor" stroke-width="1.1"
          stroke-dasharray="4 5" />
        <circle cx="70" cy="70" r="44" fill="none" stroke="currentColor" stroke-width="0.8" opacity="0.7" />
        <text class="mark-cn" x="70" y="66" text-anchor="middle">山脊驿</text>
        <text class="mark-en" x="70" y="86" text-anchor="middle">ADMIN</text>
      </svg>
    </header>

    <nav class="set-tabs" aria-label="站点设置分页">
      <button v-for="tab in tabs" :key="tab.name" type="button" class="set-tab"
        :class="{ active: tab.name === route.name }"
        :aria-current="tab.name === route.name ? 'page' : undefined" @click="go(tab)">
        <span class="set-tab-no" aria-hidden="true">{{ tab.no }}</span>
        <span class="set-tab-text">
          <span class="set-tab-label">{{ tab.label }}</span>
          <span class="set-tab-en">{{ tab.en }}</span>
        </span>
      </button>
    </nav>

    <router-view v-slot="{ Component }">
      <transition name="set-page" mode="out-in">
        <component :is="Component" :key="route.path" />
      </transition>
    </router-view>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import '../../styles/admin-settings.css'

const route = useRoute()
const router = useRouter()

const tabs = [
  { name: 'adminSettingsHero', path: '/admin/settings/hero', no: '01', label: '首页 Hero', en: 'HERO' },
  { name: 'adminSettingsTheme', path: '/admin/settings/theme', no: '02', label: '导航主题', en: 'NAVIGATION' },
  { name: 'adminSettingsAuthor', path: '/admin/settings/author', no: '03', label: '作者档案', en: 'PROFILE' },
  { name: 'adminSettingsCarousel', path: '/admin/settings/carousel', no: '04', label: '博客轮播', en: 'CAROUSEL' }
]

const current = computed(() => tabs.find((tab) => tab.name === route.name) || tabs[0])

const go = (tab) => {
  if (route.name !== tab.name) router.push(tab.path)
}

const previewHome = () => router.push('/home')
</script>

<style scoped>
.set-banner {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 22px 28px;
  flex-wrap: wrap;
  padding: 26px 30px;
  border-radius: 14px;
  overflow: hidden;
  color: #f2efe4;
  background:
    radial-gradient(520px 260px at 88% -30%, rgba(217, 160, 91, 0.18), transparent 62%),
    radial-gradient(460px 280px at -4% 130%, rgba(27, 67, 50, 0.7), transparent 70%),
    linear-gradient(135deg, #0e2317, #0a1710);
  box-shadow: 0 16px 34px rgba(10, 23, 16, 0.2);
}

.set-banner-main {
  position: relative;
  z-index: 1;
  max-width: 640px;
}

.set-banner-kicker {
  margin: 0 0 8px;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.3em;
  color: #d9a05b;
}

.set-banner-title {
  margin: 0 0 8px;
  font-family: var(--xq-serif);
  font-size: 26px;
  font-weight: 700;
  letter-spacing: 0.1em;
  line-height: 1.25;
}

.set-banner-desc {
  margin: 0;
  font-size: 12.5px;
  line-height: 1.8;
  letter-spacing: 0.02em;
  color: rgba(242, 239, 228, 0.62);
}

.set-banner-side {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 14px;
}

.set-current {
  display: inline-flex;
  align-items: center;
  gap: 9px;
  padding: 7px 13px;
  border: 1px solid rgba(242, 239, 228, 0.16);
  border-radius: 999px;
  background: rgba(242, 239, 228, 0.05);
  font-size: 12px;
  letter-spacing: 0.08em;
  color: rgba(242, 239, 228, 0.82);
}

.set-current-no {
  font-family: var(--xq-mono);
  font-size: 11px;
  color: #d9a05b;
}

.set-current-divider {
  width: 1px;
  height: 11px;
  background: rgba(242, 239, 228, 0.22);
}

.set-preview-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 15px;
  border: 1px solid rgba(242, 239, 228, 0.3);
  border-radius: 8px;
  background: transparent;
  color: rgba(242, 239, 228, 0.88);
  font: inherit;
  font-size: 12.5px;
  letter-spacing: 0.08em;
  cursor: pointer;
  transition: border-color 0.18s ease, background-color 0.18s ease, transform 0.18s ease;
}

.set-preview-btn:hover {
  border-color: rgba(242, 239, 228, 0.6);
  background: rgba(242, 239, 228, 0.08);
}

.set-preview-btn .arrow {
  transition: transform 0.2s ease;
}

.set-preview-btn:hover .arrow {
  transform: translateX(3px);
}

.set-banner-mark {
  position: absolute;
  right: 26px;
  top: 50%;
  width: 128px;
  height: 128px;
  margin-top: -74px;
  color: #f2efe4;
  opacity: 0.1;
  pointer-events: none;
}

.set-banner-mark text {
  fill: currentColor;
  font-family: var(--xq-serif);
}

.mark-cn {
  font-size: 17px;
  letter-spacing: 0.3em;
}

.mark-en {
  font-family: var(--xq-mono);
  font-size: 8.5px;
  letter-spacing: 0.24em;
}

/* ---------- 设置分页签 ---------- */
.set-tabs {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin: 18px 0 20px;
}

.set-tab {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  padding: 9px 16px 9px 13px;
  border: 1px solid var(--xq-line);
  border-radius: 10px;
  background: var(--xq-sheet);
  color: var(--xq-ink-soft);
  font: inherit;
  cursor: pointer;
  transition: border-color 0.18s ease, background-color 0.18s ease, color 0.18s ease,
    transform 0.18s ease, box-shadow 0.18s ease;
}

.set-tab:hover {
  border-color: var(--xq-line-strong);
  transform: translateY(-1px);
}

.set-tab.active {
  background: var(--xq-primary);
  border-color: var(--xq-primary);
  color: #fffdf7;
  box-shadow: 0 10px 22px rgba(20, 83, 45, 0.2);
  transform: none;
}

.set-tab-no {
  font-family: var(--xq-mono);
  font-size: 11px;
  opacity: 0.55;
}

.set-tab.active .set-tab-no {
  color: #e8c48c;
  opacity: 1;
}

.set-tab-text {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 1px;
  line-height: 1.25;
}

.set-tab-label {
  font-size: 13.5px;
  letter-spacing: 0.04em;
}

.set-tab-en {
  font-family: var(--xq-mono);
  font-size: 8.5px;
  letter-spacing: 0.18em;
  opacity: 0.5;
}

.set-tab.active .set-tab-en {
  opacity: 0.7;
}

@media (max-width: 760px) {
  .set-banner {
    padding: 22px 20px;
  }

  .set-banner-mark {
    display: none;
  }

  .set-banner-side {
    width: 100%;
    justify-content: space-between;
  }

  .set-tabs {
    gap: 8px;
  }

  .set-tab {
    flex: 1 1 calc(50% - 8px);
    justify-content: flex-start;
  }
}
</style>
