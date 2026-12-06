<template>
  <div class="header-music">
    <el-tooltip :content="toggleTip" placement="bottom" :show-after="320" :disabled="!canHover">
      <button
        type="button"
        class="music-toggle"
        :class="{ 'is-playing': playerState.playing, 'is-busy': playerState.loading || starting }"
        :aria-label="toggleTip"
        @click="onToggle"
      >
        <el-icon v-if="playerState.loading || starting" class="spin-icon"><Loading /></el-icon>
        <el-icon v-else>
          <VideoPause v-if="playerState.playing" />
          <VideoPlay v-else />
        </el-icon>
      </button>
    </el-tooltip>

    <div
      class="lyric-strip"
      :class="{ 'is-live': playerState.playing, 'is-paused': !playerState.playing }"
      :title="stripTip"
      aria-hidden="true"
    >
      <span class="strip-dot"></span>
      <div class="strip-window">
        <div
          :key="activeTicker.key"
          class="strip-track"
          :class="{ 'is-marquee': marquee, 'is-placeholder': !playerState.song }"
          :style="marqueeStyle"
        >
          <span ref="lineRef" class="strip-line">{{ tickerText }}</span>
          <span v-if="marquee" class="strip-line strip-clone" aria-hidden="true">{{ tickerText }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Loading, VideoPause, VideoPlay } from '@element-plus/icons-vue'
import { musicFrontSongApi } from '../api'
import { ensureLyric, playerState, playSong, togglePlay } from '../stores/musicPlayer'

const starting = ref(false)
const lineRef = ref(null)
const marquee = ref(false)
const marqueeStyle = ref({})
// 触屏设备点按后无鼠标移出事件，tooltip 会一直悬挂，直接禁用
const canHover = !(window.matchMedia?.('(hover: none)').matches ?? false)

const toggleTip = computed(() => {
  if (playerState.loading || starting.value) return '正在接通山脊电台…'
  if (!playerState.song) return '收听山脊电台'
  return playerState.playing ? '暂停' : '继续播放'
})

const activeTicker = computed(() => {
  const song = playerState.song
  if (!song) return { text: '山脊电台 · 按 ▸ 开始收听', key: 'idle' }
  const lines = playerState.lyric?.lines || []
  const now = playerState.currentTime * 1000 + 120
  let idx = -1
  let text = ''
  for (let i = 0; i < lines.length; i++) {
    if (lines[i].time > now) break
    idx = i
    text = lines[i].text || '♪'
  }
  if (idx >= 0 && text) return { text, key: `l${idx}` }
  return { text: song.artists ? `${song.name} · ${song.artists}` : song.name, key: 'song' }
})

const tickerText = computed(() => activeTicker.value.text)

const stripTip = computed(() => {
  const song = playerState.song
  return song ? `${song.name} — ${song.artists}` : '山脊电台'
})

const MARQUEE_GAP = 48

const measure = () => {
  const el = lineRef.value
  if (!el) return
  const windowWidth = el.closest('.strip-window')?.clientWidth || 0
  const textWidth = el.offsetWidth
  if (playerState.song && textWidth - windowWidth > 4) {
    marquee.value = true
    marqueeStyle.value = {
      '--dur': `${Math.max(8, (textWidth + MARQUEE_GAP) / 32).toFixed(1)}s`
    }
  }
}

const remeasure = () => {
  marquee.value = false
  marqueeStyle.value = {}
  nextTick(measure)
}

watch(tickerText, remeasure)

watch(
  () => playerState.song?.songId,
  (songId) => {
    if (songId) ensureLyric()
  }
)

const onToggle = async () => {
  if (starting.value || playerState.loading) return
  if (playerState.song) {
    togglePlay()
    return
  }
  starting.value = true
  try {
    const song = await musicFrontSongApi()
    if (!song) {
      ElMessage('山脊电台暂未开播，稍后再来听听')
      return
    }
    await playSong(song, [song])
  } finally {
    starting.value = false
  }
}

onMounted(() => {
  if (playerState.song) ensureLyric()
  window.addEventListener('resize', remeasure)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', remeasure)
})
</script>

<style scoped>
.header-music {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: 4px;
}

.music-toggle {
  width: 30px;
  height: 30px;
  flex: none;
  border-radius: 50%;
  border: 1px solid var(--hm-line, var(--xq-line));
  background: var(--hm-chip, var(--xq-sheet));
  color: var(--hm-ink, var(--xq-ink-muted));
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 15px;
  cursor: pointer;
  transition: color 0.18s, border-color 0.18s, background 0.18s, box-shadow 0.3s;
}

.music-toggle:hover {
  color: var(--xq-amber);
  border-color: var(--xq-amber);
}

.music-toggle.is-playing {
  color: var(--xq-amber);
  border-color: var(--xq-amber);
  box-shadow: 0 0 0 3px rgba(176, 118, 44, 0.13);
}

.music-toggle.is-busy {
  cursor: wait;
}

.spin-icon {
  animation: hm-spin 1s linear infinite;
}

@keyframes hm-spin {
  to {
    transform: rotate(360deg);
  }
}

.lyric-strip {
  display: flex;
  align-items: center;
  gap: 7px;
  height: 30px;
  width: clamp(180px, 23vw, 330px);
  padding: 0 12px 0 10px;
  border: 1px solid var(--hm-line, var(--xq-line));
  border-radius: 999px;
  background: var(--hm-chip, var(--xq-sheet));
  transition: border-color 0.18s, background 0.18s;
}

.strip-dot {
  flex: none;
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: var(--hm-muted, var(--xq-ink-muted));
  opacity: 0.5;
}

.lyric-strip.is-live .strip-dot {
  background: var(--xq-amber);
  opacity: 1;
  animation: hm-pulse 1.6s ease-out infinite;
}

@keyframes hm-pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(176, 118, 44, 0.45);
  }
  70% {
    box-shadow: 0 0 0 5px rgba(176, 118, 44, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(176, 118, 44, 0);
  }
}

.strip-window {
  flex: 1;
  min-width: 0;
  overflow: hidden;
}

.strip-track {
  display: inline-flex;
  align-items: center;
  gap: 48px;
  white-space: nowrap;
  color: var(--hm-ink, var(--xq-ink-soft));
  animation: hm-fade-in 0.3s ease;
  will-change: transform;
}

.strip-track.is-placeholder {
  color: var(--hm-muted, var(--xq-ink-muted));
  letter-spacing: 0.12em;
}

.strip-track.is-marquee {
  animation: hm-fade-in 0.3s ease, hm-marquee-loop var(--dur, 10s) linear 0.9s infinite;
}

.is-paused .strip-track.is-marquee {
  animation-play-state: running, paused;
}

.strip-line {
  display: inline-block;
  font-size: 12.5px;
  letter-spacing: 0.06em;
  line-height: 1.2;
  white-space: nowrap;
}

@keyframes hm-fade-in {
  from {
    opacity: 0;
    transform: translateY(6px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 无缝右→左循环：轨道为「文本 + 48px 间隔 + 克隆文本」，
   位移一段文本宽 + 间隔后克隆正好接上首帧位置 */
@keyframes hm-marquee-loop {
  0% {
    transform: translateX(0);
  }
  100% {
    transform: translateX(calc(-50% - 24px));
  }
}

@media (prefers-reduced-motion: reduce) {
  .strip-track {
    display: block;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .strip-track.is-marquee {
    animation: none;
  }

  .strip-clone {
    display: none;
  }

  .lyric-strip.is-live .strip-dot {
    animation: none;
  }
}

@media (max-width: 860px) {
  .lyric-strip {
    display: none;
  }
}

@media (max-width: 480px) {
  .header-music {
    display: none;
  }
}
</style>
