<template>
  <header class="collection-heading xq-container">
    <div class="intro">
      <span class="icon" :class="kind" aria-hidden="true"><el-icon><component :is="icons[kind]" /></el-icon></span>
      <div>
        <h1>{{ title }}</h1>
        <p>{{ description }}</p>
      </div>
    </div>
    <div v-if="$slots.default" class="tools"><slot /></div>
  </header>
</template>

<script setup>
import { FolderOpened, Picture, ChatDotRound, Link } from '@element-plus/icons-vue'
const icons = { works: FolderOpened, gallery: Picture, moments: ChatDotRound, friends: Link }
defineProps({ title: String, description: String, kind: String })
</script>

<style scoped>
.collection-heading, .intro, .tools { display: flex; align-items: center; gap: 20px; }
.collection-heading { justify-content: space-between; flex-wrap: wrap; padding-block: clamp(30px, 5vw, 68px) 26px; }
.icon {
  display: grid;
  place-items: center;
  flex: none;
  height: 74px;
  width: 74px;
  border-radius: 24px;
  color: white;
  font-size: 36px;
  background: linear-gradient(150deg, #61caff, #1460ef);
  box-shadow: inset 0 2px 3px #ffffff8c, inset 0 -2px 4px #0a21603b, 0 9px 20px #213f8f2b;
}
.gallery { background: linear-gradient(145deg, #76c5d1, #3475bd); }
.moments { background: linear-gradient(145deg, #49dbcc, #0886af); }
.friends { background: linear-gradient(145deg, #c69fff, #6546e7); }
.tools { font-size: 14px; color: var(--xq-ink-muted); flex-wrap: wrap; }
h1 { margin: 0; font-size: clamp(28px, 3vw, 40px); color: var(--xq-ink); line-height: 1.25; }
p { margin: 7px 0 0; color: var(--xq-ink-muted); font-size: 15px; line-height: 1.5; }
@media (max-width: 600px) {
  .intro { gap: 14px; }
  .icon { width: 56px; height: 56px; border-radius: 18px; font-size: 28px; }
  p { font-size: 13px; }
}
</style>
