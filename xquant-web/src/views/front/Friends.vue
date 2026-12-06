<template>
  <div class="friends-page">
    <div class="friends-main">
      <header class="friends-bar">
        <div class="bar-title">
          <span class="f-kicker">RIDGE · FRIEND WAYPOINTS</span>
          <h1 class="f-title">驿路友邻</h1>
          <p class="f-sub">山脊不孤，往来皆友。这些站点是同行的旅人，循着他们的灯火，可以看到更远的路。</p>
        </div>
        <div class="bar-meta">
          <span v-if="!loading && links.length" class="f-count">{{ links.length }} 位旅人 · POSTCARDS</span>
        </div>
        <svg class="bar-mark" viewBox="0 0 140 140" aria-hidden="true">
          <circle cx="70" cy="70" r="64" fill="none" stroke="currentColor" stroke-width="1.2"
            stroke-dasharray="4 4.6" />
          <circle cx="70" cy="70" r="48" fill="none" stroke="currentColor" stroke-width="0.9" opacity="0.75" />
          <text class="mark-cn" x="70" y="66" text-anchor="middle">山脊驿</text>
          <text class="mark-en" x="70" y="86" text-anchor="middle">RIDGE POST</text>
        </svg>
      </header>

      <div v-if="loading" class="friends-state xq-container">
        <el-skeleton :rows="8" animated />
      </div>

      <div v-else-if="loadError" class="friends-state xq-container">
        <p class="state-text">友链加载失败，请稍后重试</p>
        <el-button type="primary" plain size="small" @click="load">重新加载</el-button>
      </div>

      <template v-else>
        <div class="wall-head xq-container">
          <span class="wall-kicker">POSTCARDS · 往来明信片</span>
          <span class="wall-line" aria-hidden="true"></span>
          <span class="wall-hint">点击明信片 · 去往他们的山脊</span>
        </div>

        <div v-if="!links.length" class="friends-state xq-container">
          <svg class="state-ridge" viewBox="0 0 120 34" aria-hidden="true">
            <path d="M2 31 L30 6 L46 20 L64 2 L82 26 L96 10 L118 30" fill="none" stroke="currentColor"
              stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
          <p class="state-text">驿路上还没有明信片</p>
          <p class="state-hint">写下你的站点，寄出驿路的第一张明信片</p>
          <el-button plain size="small" class="state-apply-btn" @click="applyOpen = true">寄一张明信片</el-button>
        </div>

        <div v-else class="postcard-wall xq-container">
          <a v-for="(link, i) in links" :key="link.id" class="postcard" :href="link.url" target="_blank"
            rel="noopener" :style="{ '--rot': rotOf(i), '--i': Math.min(i, 12) }">
            <span class="pc-tape" aria-hidden="true"></span>
            <div class="pc-main">
              <p class="pc-kicker">AIR MAIL · 驿路</p>
              <h2 class="pc-name">{{ link.name }}</h2>
              <p v-if="link.description" class="pc-desc">{{ link.description }}</p>
              <div class="pc-foot">
                <span class="pc-domain">{{ domainOf(link.url) }}</span>
                <span class="pc-go">启程 <i>→</i></span>
              </div>
            </div>
            <div class="pc-side">
              <span class="pc-stamp">
                <img v-if="link.logoUrl && !failedLogos.has(link.id)" :src="link.logoUrl" alt="" loading="lazy"
                  @error="failedLogos.add(link.id)" />
                <span v-else class="pc-mono">{{ monoOf(link.name) }}</span>
              </span>
              <svg class="pc-postmark" viewBox="0 0 84 84" aria-hidden="true">
                <defs>
                  <path :id="`pm-arc-${link.id}`" d="M42 8 a34 34 0 1 1 -0.01 0" fill="none" />
                </defs>
                <circle cx="42" cy="42" r="38" fill="none" stroke="currentColor" stroke-width="1.2"
                  stroke-dasharray="3 2.6" />
                <circle cx="42" cy="42" r="27" fill="none" stroke="currentColor" stroke-width="0.9" opacity="0.7" />
                <text class="pm-ring">
                  <textPath :href="`#pm-arc-${link.id}`">RIDGE POST · 山脊驿 · 驿路相连 ·</textPath>
                </text>
                <text class="pm-date" x="42" y="40" text-anchor="middle">{{ dateOf(link.createdAt) }}</text>
                <text class="pm-sub" x="42" y="51" text-anchor="middle">POSTAGE PAID</text>
              </svg>
              <span class="pc-to">TO · 山脊旅人</span>
              <span class="pc-lines" aria-hidden="true"></span>
            </div>
          </a>

          <button type="button" class="postcard apply-card" :style="{ '--rot': '1.3deg', '--i': Math.min(links.length, 12) }"
            @click="applyOpen = true">
            <span class="apply-airmail" aria-hidden="true"></span>
            <div class="apply-body">
              <p class="pc-kicker">SEND A POSTCARD · 投递</p>
              <h2 class="pc-name">寄一张明信片</h2>
              <p class="apply-text">想和山脊交换友链？写下你的站点，投进驿路的邮筒；审核通过后，它会带着邮戳出现在这里。</p>
              <span class="pc-go">写一张明信片 <i>→</i></span>
              <span v-if="appliedAt" class="apply-pending">信已在途 · {{ appliedAt }} 寄出 · 待审核</span>
            </div>
          </button>
        </div>
      </template>
    </div>

    <FriendApplyDialog v-model="applyOpen" @submitted="onSubmitted" />

    <footer class="friends-foot xq-container">
      <svg width="36" height="13" viewBox="0 0 36 13" aria-hidden="true">
        <path d="M1 11.5 L9 2 L14 7.5 L19 0.8 L24.5 11.5 L28.5 5 L35 11.5" fill="none" stroke="currentColor"
          stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" />
      </svg>
      <span>Ridge · 山高路远，信至如归</span>
    </footer>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import dayjs from 'dayjs'
import { getFriendLinksApi } from '../../api'
import FriendApplyDialog from '../../components/FriendApplyDialog.vue'

const links = ref([])
const loading = ref(true)
const loadError = ref(false)
const failedLogos = reactive(new Set())
const applyOpen = ref(false)
const appliedAt = ref('')

const ROTS = ['-1.6deg', '1.1deg', '-0.7deg', '1.8deg', '-1.2deg', '0.6deg']
const rotOf = (i) => ROTS[i % ROTS.length]
const domainOf = (url) => {
  try {
    return new URL(url).hostname.replace(/^www\./, '')
  } catch {
    return url
  }
}
const monoOf = (name) => (name || '?').trim().charAt(0).toUpperCase() || '?'
const dateOf = (value) => (value ? dayjs(value).format('YYYY.MM.DD') : '')

const load = async () => {
  loading.value = true
  loadError.value = false
  try {
    links.value = await getFriendLinksApi()
  } catch {
    loadError.value = true
  } finally {
    loading.value = false
  }
}

const restoreApplied = () => {
  try {
    const raw = localStorage.getItem('xquant_friend_apply')
    const data = raw ? JSON.parse(raw) : null
    if (data?.at) appliedAt.value = dayjs(data.at).format('YYYY.MM.DD')
  } catch {
    // 忽略损坏的本地记录
  }
}

const onSubmitted = (payload) => {
  if (payload?.at) appliedAt.value = dayjs(payload.at).format('YYYY.MM.DD')
}

onMounted(() => {
  restoreApplied()
  load()
})
</script>

<style scoped>
.friends-page {
  /* 上提 65px 让封面底延伸到粘性导航下方，配合玻璃导航透明融合 */
  margin-top: -65px;
  padding-top: 65px;
  background: var(--xq-cover-scene);
  min-height: calc(100vh - 64px);
  color: var(--xq-cover-ink-soft);
  padding-bottom: 24px;
  overflow-x: clip;
}

/* 主内容至少占满首屏，页脚收在首屏之下，向下滚动才露出 */
.friends-main {
  min-height: calc(100vh - 65px);
}

/* ---------- 头部 ---------- */
.friends-bar {
  position: relative;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px 28px;
  flex-wrap: wrap;
  padding: 28px 24px 8px;
}

.f-kicker {
  display: block;
  margin: 0 0 8px;
  font-size: 10.5px;
  letter-spacing: 0.3em;
  color: var(--xq-amber);
}

.f-title {
  margin: 0;
  font-family: var(--xq-serif);
  font-size: clamp(26px, 3vw, 34px);
  letter-spacing: 0.14em;
  line-height: 1.2;
  color: var(--xq-cover-ink);
}

.f-sub {
  margin: 12px 0 0;
  max-width: 540px;
  font-size: 12.5px;
  line-height: 1.9;
  letter-spacing: 0.03em;
  color: var(--xq-cover-ink-muted);
}

.bar-meta {
  padding-bottom: 4px;
}

.f-count {
  font-size: 12px;
  letter-spacing: 0.14em;
  color: var(--xq-cover-ink-faint);
}

.bar-mark {
  position: absolute;
  right: 36px;
  top: 16px;
  width: 112px;
  height: 112px;
  color: var(--xq-cover-ink);
  opacity: 0.15;
  pointer-events: none;
}

.bar-mark text {
  fill: currentColor;
  font-family: var(--xq-serif);
}

.mark-cn {
  font-size: 17px;
  letter-spacing: 0.3em;
}

.mark-en {
  font-size: 8.5px;
  letter-spacing: 0.22em;
  font-family: var(--xq-mono);
}

/* ---------- 状态 ---------- */
.friends-state {
  padding: 60px 20px 90px;
  text-align: center;
}

.state-ridge {
  width: 104px;
  color: var(--xq-primary);
  opacity: 0.4;
  margin-bottom: 10px;
}

.state-text {
  margin: 8px 0;
  font-size: 15px;
  color: var(--xq-cover-ink-muted);
}

.state-hint {
  margin: 0 0 16px;
  font-size: 12.5px;
  color: var(--xq-cover-ink-faint);
}

/* ---------- 明信片墙 ---------- */
.wall-head {
  display: flex;
  align-items: center;
  gap: 14px;
  padding-top: 30px;
  padding-bottom: 6px;
}

.wall-kicker {
  font-size: 10.5px;
  letter-spacing: 0.3em;
  color: var(--xq-cover-ink-faint);
  white-space: nowrap;
}

.wall-line {
  flex: 1;
  height: 1px;
  background: linear-gradient(90deg, var(--xq-cover-line-strong), transparent);
}

.wall-hint {
  font-size: 11.5px;
  letter-spacing: 0.08em;
  color: var(--xq-cover-ink-faint);
  white-space: nowrap;
}

.postcard-wall {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 30px 22px;
  padding-top: 26px;
  padding-bottom: 46px;
}

.postcard {
  --rot: 0deg;
  position: relative;
  display: grid;
  grid-template-columns: minmax(0, 1fr) 92px;
  background: var(--xq-cover-card);
  border: 1px solid var(--xq-cover-line-strong);
  border-radius: 5px;
  box-shadow: 0 12px 26px rgba(20, 42, 30, 0.09);
  color: inherit;
  text-decoration: none;
  transform: rotate(var(--rot));
  transition: transform 0.32s cubic-bezier(0.22, 0.9, 0.34, 1), box-shadow 0.32s, border-color 0.32s;
  animation: pc-in 0.6s cubic-bezier(0.22, 0.9, 0.34, 1) backwards;
  animation-delay: calc(var(--i, 0) * 70ms);
}

.postcard:hover,
.postcard:focus-visible {
  transform: rotate(0deg) translateY(-6px);
  border-color: var(--xq-cover-accent-soft);
  box-shadow: 0 22px 44px rgba(20, 42, 30, 0.16);
  z-index: 2;
}

.postcard:focus-visible {
  outline: 2px solid var(--xq-cover-accent);
  outline-offset: 3px;
}

:global(html.xq-dark) .postcard {
  box-shadow: 0 14px 32px rgba(0, 0, 0, 0.4);
}

:global(html.xq-dark) .postcard:hover,
:global(html.xq-dark) .postcard:focus-visible {
  box-shadow: 0 24px 52px rgba(0, 0, 0, 0.55);
}

@keyframes pc-in {
  from {
    opacity: 0;
    transform: translateY(18px) rotate(0deg);
  }

  to {
    opacity: 1;
    transform: translateY(0) rotate(var(--rot));
  }
}

.pc-tape {
  position: absolute;
  top: -11px;
  left: 50%;
  width: 86px;
  height: 22px;
  transform: translateX(-50%) rotate(-2.4deg);
  background: linear-gradient(180deg, rgba(224, 205, 155, 0.82), rgba(214, 192, 138, 0.62));
  border-left: 1px dashed rgba(120, 100, 60, 0.25);
  border-right: 1px dashed rgba(120, 100, 60, 0.25);
  box-shadow: 0 2px 5px rgba(60, 50, 20, 0.08);
  z-index: 1;
}

:global(html.xq-dark) .pc-tape {
  background: linear-gradient(180deg, rgba(150, 128, 80, 0.42), rgba(112, 94, 56, 0.3));
  border-left-color: rgba(20, 16, 8, 0.35);
  border-right-color: rgba(20, 16, 8, 0.35);
}

.pc-main {
  display: flex;
  flex-direction: column;
  min-height: 178px;
  padding: 24px 16px 18px 22px;
}

.pc-kicker {
  margin: 0 0 10px;
  font-family: var(--xq-mono);
  font-size: 9px;
  letter-spacing: 0.26em;
  color: var(--xq-cover-accent-soft);
}

.pc-name {
  margin: 0;
  font-family: var(--xq-art);
  font-size: 21px;
  font-weight: 500;
  letter-spacing: 0.05em;
  line-height: 1.35;
  color: var(--xq-cover-ink);
}

.pc-desc {
  margin: 9px 0 0;
  font-size: 12.5px;
  line-height: 1.78;
  color: var(--xq-cover-ink-muted);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.pc-foot {
  margin-top: auto;
  padding-top: 14px;
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 10px;
}

.pc-domain {
  font-family: var(--xq-mono);
  font-size: 10.5px;
  letter-spacing: 0.04em;
  color: var(--xq-cover-ink-faint);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.pc-go {
  font-size: 12px;
  letter-spacing: 0.12em;
  color: var(--xq-cover-accent);
  white-space: nowrap;
}

.pc-go i {
  font-style: normal;
  display: inline-block;
  transition: transform 0.25s;
}

.postcard:hover .pc-go i {
  transform: translateX(4px);
}

/* 右侧：邮票 + 邮戳 + 收件人 */
.pc-side {
  position: relative;
  border-left: 1px dashed var(--xq-cover-line-strong);
  padding: 16px 12px 14px;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.pc-stamp {
  width: 50px;
  height: 60px;
  padding: 4px;
  background: #f3eedd;
  border: 1px dashed rgba(32, 42, 36, 0.45);
  box-shadow: 0 1px 3px rgba(60, 50, 20, 0.12);
  transform: rotate(2.4deg);
}

.pc-stamp img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.pc-mono {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background: #fffdf7;
  font-family: var(--xq-serif);
  font-size: 20px;
  color: #14532d;
}

.pc-postmark {
  width: 58px;
  height: 58px;
  margin: -15px -6px 0 auto;
  color: var(--xq-cover-accent-soft);
  transform: rotate(-14deg);
  opacity: 0.8;
}

.pm-ring {
  font-family: var(--xq-mono);
  font-size: 6.2px;
  letter-spacing: 0.06em;
  fill: currentColor;
}

.pm-date {
  font-family: var(--xq-mono);
  font-size: 7.6px;
  letter-spacing: 0.04em;
  fill: currentColor;
}

.pm-sub {
  font-family: var(--xq-mono);
  font-size: 5.4px;
  letter-spacing: 0.12em;
  opacity: 0.75;
  fill: currentColor;
}

.pc-to {
  margin-top: 8px;
  font-family: var(--xq-art);
  font-size: 10.5px;
  letter-spacing: 0.08em;
  color: var(--xq-cover-ink-muted);
  white-space: nowrap;
}

.pc-lines {
  width: 100%;
  height: 13px;
  margin-top: 4px;
  background: repeating-linear-gradient(180deg, transparent 0 5px, var(--xq-cover-line) 5px 6px);
}

/* ---------- 投递卡片 ---------- */
.apply-card {
  grid-template-columns: 1fr;
  border: 1.5px dashed var(--xq-cover-line-strong);
  background: transparent;
  box-shadow: none;
  appearance: none;
  font: inherit;
  text-align: left;
  color: inherit;
  cursor: pointer;
}

.apply-card:hover,
.apply-card:focus-visible {
  border-color: var(--xq-cover-accent-soft);
  box-shadow: 0 16px 34px rgba(20, 42, 30, 0.1);
}

:global(html.xq-dark) .apply-card:hover,
:global(html.xq-dark) .apply-card:focus-visible {
  box-shadow: 0 18px 40px rgba(0, 0, 0, 0.42);
}

.apply-airmail {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 5px;
  border-radius: 5px 5px 0 0;
  background: repeating-linear-gradient(-45deg, rgba(180, 35, 24, 0.5) 0 7px, transparent 7px 13px,
      rgba(45, 75, 150, 0.4) 13px 20px, transparent 20px 26px);
}

.apply-body {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  padding: 28px 26px 22px;
}

.apply-text {
  margin: 10px 0 18px;
  font-size: 12.5px;
  line-height: 1.85;
  color: var(--xq-cover-ink-muted);
}

.apply-pending {
  position: relative;
  margin-top: 12px;
  padding-left: 14px;
  font-size: 11px;
  letter-spacing: 0.08em;
  color: var(--xq-cover-accent);
}

.apply-pending::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  width: 6px;
  height: 6px;
  margin-top: -3px;
  border-radius: 50%;
  background: currentColor;
  opacity: 0.75;
}

.state-apply-btn {
  margin-top: 2px;
}

/* ---------- 尾注 ---------- */
.friends-foot {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding-top: 26px;
  padding-bottom: 18px;
  border-top: 1px solid var(--xq-cover-line);
  font-size: 12.5px;
  letter-spacing: 0.1em;
  color: var(--xq-cover-ink-faint);
}

.friends-foot svg {
  color: var(--xq-cover-ink-faint);
  opacity: 0.8;
}

/* ---------- 响应式 ---------- */
@media (max-width: 960px) {
  .bar-mark {
    display: none;
  }
}

@media (max-width: 720px) {
  .friends-bar {
    padding: 20px 16px 6px;
  }

  .wall-head {
    padding-left: 16px;
    padding-right: 16px;
  }

  .wall-hint {
    display: none;
  }

  .postcard-wall {
    grid-template-columns: 1fr;
    gap: 26px 16px;
    padding-left: 16px;
    padding-right: 16px;
  }

  .friends-foot {
    padding-left: 16px;
    padding-right: 16px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .postcard {
    animation: none;
    transition: none;
  }

  .postcard:hover,
  .postcard:focus-visible {
    transform: none;
  }
}
</style>
