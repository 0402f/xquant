<template>
  <div class="header-music">
    <el-tooltip :content="toggleTip" placement="bottom" :show-after="320">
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
        <span
          :key="tickerText"
          ref="lineRef"
          class="strip-line"
          :class="{ 'is-marquee': marquee, 'is-placeholder': !playerState.song }"
          :style="marqueeStyle"
        >{{ tickerText }}</span>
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

const toggleTip = computed(() => {
  if (playerState.loading || starting.value) return '正在接通山脊电台…'
  if (!playerState.song) return '收听山脊电台'
  return playerState.playing ? '暂停' : '继续播放'
})

const activeLine = computed(() => {
  if (!playerState.song) return ''
  const lines = playerState.lyric?.lines || []
  const now = playerState.currentTime * 1000 + 120
  let text = ''
  for (const line of lines) {
    if (line.time > now) break
    text = line.text || '♪'
  }
  return text
})

const tickerText = computed(() => {
  const song = playerState.song
  if (!song) return '山脊电台 · 按 ▸ 开始收听'
  if (activeLine.value) return activeLine.value
  return song.artists ? `${song.name} · ${song.artists}` : song.name
})

const stripTip = computed(() => {
  const song = playerState.song
  return song ? `${song.name} — ${song.artists}` : '山脊电台'
})

const measure = () => {
  const el = lineRef.value
  if (!el) return
  const windowWidth = el.parentElement?.clientWidth || 0
  const overflow = el.offsetWidth - windowWidth
  if (overflow > 10) {
    marquee.value = true
    marqueeStyle.value = {
      '--shift': `-${Math.round(overflow + 6)}px`,
      '--dur': `${Math.max(7, overflow / 34 + 3).toFixed(1)}s`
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
  max-width: clamp(180px, 23vw, 330px);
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
  min-width: 0;
  overflow: hidden;
}

.strip-line {
  display: inline-block;
  font-size: 12.5px;
  letter-spacing: 0.06em;
  line-height: 1.2;
  white-space: nowrap;
  color: var(--hm-ink, var(--xq-ink-soft));
  animation: hm-fade-in 0.3s ease;
}

.strip-line.is-placeholder {
  color: var(--hm-muted, var(--xq-ink-muted));
  letter-spacing: 0.12em;
}

.strip-line.is-marquee {
  animation: hm-fade-in 0.3s ease, hm-marquee var(--dur, 8s) linear 0.3s infinite alternate;
}

.is-paused .strip-line.is-marquee {
  animation-play-state: running, paused;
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

@keyframes hm-marquee {
  0%,
  10% {
    transform: translateX(0);
  }
  90%,
  100% {
    transform: translateX(var(--shift, -40px));
  }
}

@media (prefers-reduced-motion: reduce) {
  .strip-line.is-marquee {
    animation: none;
    max-width: 100%;
    overflow: hidden;
    text-overflow: ellipsis;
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
