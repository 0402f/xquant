<template>
  <div class="settings-shell">
    <nav class="settings-nav" aria-label="站点设置">
      <router-link v-for="tab in settingsTabs" :key="tab.path" :to="tab.path">
        <el-icon><component :is="tab.icon" /></el-icon>{{ tab.label }}
      </router-link>
      <router-link class="preview" to="/" target="_blank">预览首页 ↗</router-link>
    </nav>
    <router-view />
  </div>
</template>

<script setup>
import { settingsTabs } from '../../layouts/adminNav'
import '../../styles/admin-settings.css'
</script>

<style scoped>
.settings-nav {
  display: flex;
  align-items: center;
  gap: 4px;
  background: #ffffffbf;
  padding: 6px;
  border-radius: 15px;
  margin-bottom: 16px;
  border: 1px solid white;
  overflow-x: auto;
}
.settings-nav a {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  font-size: 14px;
  color: var(--muted);
  padding: 9px 16px;
  border-radius: 10px;
  white-space: nowrap;
}
.settings-nav a:hover { background: #eef3ff; }
.settings-nav a.router-link-active { background: var(--accent); color: white; }
.settings-nav .preview { margin-left: auto; color: var(--accent); }
@media (max-width: 680px) {
  .settings-nav { display: grid; grid-template-columns: repeat(4,1fr); }
  .settings-nav a { font-size: 12px; justify-content: center; padding: 9px 0; }
  .settings-nav .preview, .settings-nav .el-icon { display: none; }
}
</style>
