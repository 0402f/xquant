<template>
  <Transition name="player-rise">
    <div v-if="playerState.visible && playerState.song" class="player-bar">
      <div class="player-song">
        <img v-if="playerState.song.coverUrl" class="player-cover" :src="playerState.song.coverUrl" alt="" />
        <div v-else class="player-cover is-empty">
          <el-icon><Headset /></el-icon>
        </div>
        <div class="player-meta">
          <p class="player-name" :title="playerState.song.name">{{ playerState.song.name }}</p>
          <p class="player-artist" :title="playerState.song.artists">{{ playerState.song.artists }}</p>
        </div>
        <span v-if="playerState.trial" class="chip is-trial">试听</span>
        <span v-else-if="levelText" class="chip">{{ levelText }}</span>
      </div>

      <div class="player-controls">
        <button class="ctrl-btn" type="button" title="上一首" @click="prevSong">
          <el-icon><DArrowLeft /></el-icon>
        </button>
        <button class="ctrl-btn is-main" type="button" :title="playerState.playing ? '暂停' : '播放'" @click="togglePlay">
          <el-icon v-if="playerState.loading" class="is-spin"><Loading /></el-icon>
          <el-icon v-else-if="playerState.playing"><VideoPause /></el-icon>
          <el-icon v-else><VideoPlay /></el-icon>
        </button>
        <button class="ctrl-btn" type="button" title="下一首" @click="nextSong">
          <el-icon><DArrowRight /></el-icon>
        </button>
      </div>

      <div class="player-progress">
        <span class="time">{{ fmt(playerState.currentTime) }}</span>
        <el-slider v-model="sliderValue" class="progress-slider" :max="progressMax"
          :show-tooltip="false" :disabled="!progressMax" />
        <span class="time">{{ fmt(progressMax) }}</span>
      </div>

      <div class="player-actions">
        <div class="volume-group">
          <el-icon class="vol-icon"><Mute v-if="playerState.volume === 0" /><Headset v-else /></el-icon>
          <el-slider v-model="volumeValue" class="volume-slider" :max="1" :step="0.05" :show-tooltip="false" />
        </div>
        <button class="ctrl-btn is-lyric" :class="{ active: playerState.lyricOpen }" type="button" title="歌词"
          @click="toggleLyric">词</button>
        <button class="ctrl-btn" type="button" title="关闭播放器" @click="closePlayer">
          <el-icon><Close /></el-icon>
        </button>
      </div>
    </div>
  </Transition>

  <Teleport to="body">
    <Transition name="lyric-fade">
      <div v-if="playerState.lyricOpen && playerState.song" class="lyric-overlay" @click.self="closeLyric">
        <aside class="lyric-drawer">
          <header class="lyric-head">
            <div class="lyric-head-text">
              <p class="lyric-kicker">LYRIC · 歌词</p>
              <h3 class="lyric-title">{{ playerState.song.name }}</h3>
              <p class="lyric-sub">{{ playerState.song.artists }} · {{ playerState.song.album }}</p>
            </div>
            <button class="ctrl-btn" type="button" title="收起歌词" @click="closeLyric">
              <el-icon><Close /></el-icon>
            </button>
          </header>

          <div ref="lyricScroll" class="lyric-body">
            <div v-if="playerState.lyricLoading" class="lyric-state">歌词加载中…</div>
            <div v-else-if="!playerState.lyric.hasLyric" class="lyric-state">
              暂无歌词<br /><span>纯音乐，请欣赏</span>
            </div>
            <template v-else>
              <div v-for="(line, i) in playerState.lyric.lines" :key="i" class="lyric-line"
                :class="{ active: i === activeIndex, passed: activeIndex >= 0 && i < activeIndex }"
                @click="seekLine(line)">
                <p class="line-text">{{ line.text || '♪' }}</p>
                <p v-if="line.translation" class="line-trans">{{ line.translation }}</p>
              </div>
            </template>
          </div>
        </aside>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { computed, nextTick, ref, watch } from 'vue'
import {
  Close,
  DArrowLeft,
  DArrowRight,
  Headset,
  Loading,
  Mute,
  VideoPause,
  VideoPlay
} from '@element-plus/icons-vue'
import {
  closeLyric,
  closePlayer,
  nextSong,
  openLyric,
  playerState,
  prevSong,
  seek,
  setVolume,
  togglePlay
} from '../stores/musicPlayer'

const LEVEL_LABELS = {
  standard: '128K',
  higher: '192K',
  exhigh: '320K',
  lossless: '无损',
  hires: 'Hi-Res'
}

const levelText = computed(() => LEVEL_LABELS[playerState.level] || '')

// el-slider 受控封装：点击/拖动经 computed setter 落到 seek/setVolume
const sliderValue = computed({
  get: () => playerState.currentTime,
  set: (value) => seek(value)
})

const volumeValue = computed({
  get: () => playerState.volume,
  set: (value) => setVolume(value)
})

const progressMax = computed(() => {
  if (playerState.duration > 0) return playerState.duration
  return (playerState.song?.duration || 0) / 1000
})

const activeIndex = computed(() => {
  const lines = playerState.lyric.lines
  if (!lines?.length) return -1
  const t = playerState.currentTime * 1000
  let index = -1
  for (let i = 0; i < lines.length; i++) {
    if (lines[i].time <= t) index = i
    else break
  }
  return index
})

const lyricScroll = ref(null)

const scrollToActive = () => {
  const container = lyricScroll.value
  if (!container || activeIndex.value < 0) return
  const line = container.querySelectorAll('.lyric-line')[activeIndex.value]
  if (!line) return
  const top = line.offsetTop - container.clientHeight / 2 + line.offsetHeight / 2
  container.scrollTo({ top: Math.max(0, top), behavior: 'smooth' })
}

watch(activeIndex, scrollToActive)

watch(() => playerState.lyricOpen, (open) => {
  if (open) nextTick(scrollToActive)
})

watch(() => playerState.lyricSongId, () => {
  if (playerState.lyricOpen) nextTick(scrollToActive)
})

const toggleLyric = () => {
  if (playerState.lyricOpen) closeLyric()
  else openLyric()
}

const seekLine = (line) => {
  seek(line.time / 1000 + 0.01)
}

const fmt = (seconds) => {
  const total = Math.floor(seconds || 0)
  return `${Math.floor(total / 60)}:${String(total % 60).padStart(2, '0')}`
}
</script>

<style scoped>
.player-bar {
  position: fixed;
  left: 224px;
  right: 0;
  bottom: 0;
  z-index: 80;
  display: grid;
  grid-template-columns: minmax(200px, 300px) auto minmax(220px, 1fr) auto;
  align-items: center;
  gap: 20px;
  height: 76px;
  padding: 0 20px;
  background: linear-gradient(180deg, #11291c 0%, #0b1a12 100%);
  border-top: 1px solid rgba(217, 160, 91, 0.28);
  box-shadow: 0 -12px 30px rgba(8, 18, 12, 0.28);
  color: #f2efe4;
}

/* ---------- 歌曲信息 ---------- */
.player-song {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.player-cover {
  flex: none;
  width: 44px;
  height: 44px;
  border-radius: 8px;
  object-fit: cover;
  border: 1px solid rgba(242, 239, 228, 0.14);
  background: rgba(255, 253, 247, 0.06);
}

.player-cover.is-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(242, 239, 228, 0.4);
  font-size: 18px;
}

.player-meta {
  min-width: 0;
  flex: 1;
}

.player-name {
  margin: 0;
  font-size: 13.5px;
  font-weight: 600;
  color: #fffdf7;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.player-artist {
  margin: 3px 0 0;
  font-size: 12px;
  color: rgba(242, 239, 228, 0.5);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.chip {
  flex: none;
  padding: 1px 7px;
  border: 1px solid rgba(242, 239, 228, 0.22);
  border-radius: 4px;
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0.08em;
  color: rgba(242, 239, 228, 0.66);
}

.chip.is-trial {
  border-color: rgba(217, 160, 91, 0.55);
  color: #e6c089;
}

/* ---------- 控制按钮 ---------- */
.player-controls {
  display: flex;
  align-items: center;
  gap: 10px;
}

.ctrl-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  padding: 0;
  border: none;
  border-radius: 50%;
  background: transparent;
  color: rgba(242, 239, 228, 0.72);
  font-size: 16px;
  cursor: pointer;
  transition: background-color 0.18s ease, color 0.18s ease;
}

.ctrl-btn:hover {
  background: rgba(255, 253, 247, 0.09);
  color: #fffdf7;
}

.ctrl-btn.is-main {
  width: 42px;
  height: 42px;
  font-size: 20px;
  background: linear-gradient(135deg, #e0b072, #c28a3e);
  color: #14231a;
  box-shadow: 0 4px 14px rgba(217, 160, 91, 0.35);
}

.ctrl-btn.is-main:hover {
  background: linear-gradient(135deg, #e8bd85, #cf9a4f);
  color: #14231a;
}

.ctrl-btn.is-lyric {
  font-family: var(--xq-serif);
  font-size: 13.5px;
  font-weight: 700;
}

.ctrl-btn.is-lyric.active {
  background: rgba(217, 160, 91, 0.2);
  color: #e6c089;
  box-shadow: inset 0 0 0 1px rgba(217, 160, 91, 0.45);
}

.is-spin {
  animation: player-spin 0.9s linear infinite;
}

@keyframes player-spin {
  to {
    transform: rotate(360deg);
  }
}

/* ---------- 进度 ---------- */
.player-progress {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.time {
  flex: none;
  font-family: var(--xq-mono);
  font-size: 11px;
  letter-spacing: 0.04em;
  color: rgba(242, 239, 228, 0.5);
}

.progress-slider {
  flex: 1;
  --el-slider-height: 4px;
  --el-slider-button-size: 12px;
  --el-slider-button-wrapper-size: 24px;
  --el-slider-main-bg-color: #d9a05b;
  --el-slider-runway-bg-color: rgba(242, 239, 228, 0.16);
  --el-slider-stop-bg-color: rgba(242, 239, 228, 0.3);
}

.progress-slider :deep(.el-slider__button) {
  border: 2px solid #e6c089;
  background: #14231a;
}

.player-progress :deep(.el-slider.is-disabled) {
  opacity: 0.5;
}

/* ---------- 右侧操作 ---------- */
.player-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.volume-group {
  display: flex;
  align-items: center;
  gap: 6px;
}

.vol-icon {
  color: rgba(242, 239, 228, 0.55);
  font-size: 15px;
}

.volume-slider {
  width: 84px;
  --el-slider-height: 3px;
  --el-slider-button-size: 10px;
  --el-slider-button-wrapper-size: 18px;
  --el-slider-main-bg-color: #d9a05b;
  --el-slider-runway-bg-color: rgba(242, 239, 228, 0.16);
}

/* ---------- 歌词抽屉 ---------- */
.lyric-overlay {
  position: fixed;
  inset: 0;
  z-index: 90;
  display: flex;
  justify-content: flex-end;
  background: rgba(8, 16, 11, 0.45);
  backdrop-filter: blur(2px);
}

.lyric-drawer {
  display: flex;
  flex-direction: column;
  width: 430px;
  max-width: 92vw;
  height: 100%;
  background: linear-gradient(165deg, #0f2518 0%, #0a1710 100%);
  border-left: 1px solid rgba(217, 160, 91, 0.25);
  box-shadow: -18px 0 50px rgba(0, 0, 0, 0.4);
}

.lyric-head {
  flex: none;
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  padding: 22px 24px 16px;
  border-bottom: 1px dashed rgba(242, 239, 228, 0.14);
}

.lyric-head-text {
  min-width: 0;
}

.lyric-kicker {
  margin: 0;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.24em;
  color: #d9a05b;
}

.lyric-title {
  margin: 7px 0 4px;
  font-family: var(--xq-serif);
  font-size: 20px;
  font-weight: 700;
  color: #fffdf7;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.lyric-sub {
  margin: 0;
  font-size: 12px;
  color: rgba(242, 239, 228, 0.5);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.lyric-body {
  position: relative;
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 30px 30px 120px;
  scrollbar-width: thin;
  scrollbar-color: rgba(242, 239, 228, 0.2) transparent;
}

.lyric-line {
  padding: 9px 0;
  cursor: pointer;
}

.line-text {
  margin: 0;
  font-size: 15px;
  line-height: 1.55;
  color: rgba(242, 239, 228, 0.42);
  transform-origin: left center;
  transition: color 0.2s ease, transform 0.2s ease, opacity 0.2s ease;
}

.line-trans {
  margin: 4px 0 0;
  font-size: 12.5px;
  line-height: 1.5;
  color: rgba(242, 239, 228, 0.3);
}

.lyric-line:hover .line-text {
  color: rgba(242, 239, 228, 0.75);
}

.lyric-line.active .line-text {
  color: #f0c489;
  font-weight: 700;
  transform: scale(1.04);
}

.lyric-line.active .line-trans {
  color: rgba(240, 196, 137, 0.6);
}

.lyric-state {
  padding: 70px 0;
  text-align: center;
  font-size: 14px;
  line-height: 2;
  color: rgba(242, 239, 228, 0.5);
}

.lyric-state span {
  font-size: 12px;
  color: rgba(242, 239, 228, 0.32);
}

/* ---------- 过渡 ---------- */
.player-rise-enter-active,
.player-rise-leave-active {
  transition: transform 0.3s ease, opacity 0.3s ease;
}

.player-rise-enter-from,
.player-rise-leave-to {
  transform: translateY(100%);
  opacity: 0;
}

.lyric-fade-enter-active,
.lyric-fade-leave-active {
  transition: opacity 0.25s ease;
}

.lyric-fade-enter-active .lyric-drawer,
.lyric-fade-leave-active .lyric-drawer {
  transition: transform 0.28s ease;
}

.lyric-fade-enter-from,
.lyric-fade-leave-to {
  opacity: 0;
}

.lyric-fade-enter-from .lyric-drawer,
.lyric-fade-leave-to .lyric-drawer {
  transform: translateX(100%);
}

@media (max-width: 1180px) {
  .volume-group {
    display: none;
  }

  .player-bar {
    grid-template-columns: minmax(160px, 240px) auto minmax(160px, 1fr) auto;
    gap: 12px;
  }
}
</style>
