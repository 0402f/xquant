import { reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { musicLyricApi, musicSongUrlApi } from '../api'

/**
 * 山脊电台播放器：模块级单例，audio 元素常驻，
 * 管理后台与公共页面共用，切换路由播放不中断。
 * 走公共 /api/music 接口（后台接口同源同实现，无需区分）。
 */
export const playerState = reactive({
  visible: false,
  loading: false,
  playing: false,
  song: null,
  queue: [],
  index: -1,
  currentTime: 0,
  duration: 0,
  volume: 0.8,
  level: '',
  trial: false,
  lyricOpen: false,
  lyricLoading: false,
  lyricSongId: null,
  lyric: { hasLyric: false, lines: [] }
})

const audio = new Audio()
audio.preload = 'auto'
audio.volume = playerState.volume

audio.addEventListener('timeupdate', () => {
  playerState.currentTime = audio.currentTime
})
audio.addEventListener('play', () => {
  playerState.playing = true
})
audio.addEventListener('pause', () => {
  playerState.playing = false
})
audio.addEventListener('durationchange', () => {
  if (Number.isFinite(audio.duration) && audio.duration > 0) {
    playerState.duration = audio.duration
  }
})
audio.addEventListener('ended', () => {
  playAt(playerState.index + 1)
})
audio.addEventListener('error', () => {
  if (!audio.getAttribute('src') || !playerState.song) return
  playerState.playing = false
  ElMessage.error('音频播放失败，请稍后重试')
})

const resetLyric = () => {
  playerState.lyric = { hasLyric: false, lines: [] }
  playerState.lyricSongId = null
}

let lyricPendingId = null

const loadLyric = async (songId) => {
  if (!songId || playerState.lyricSongId === songId || lyricPendingId === songId) return
  lyricPendingId = songId
  playerState.lyricLoading = true
  try {
    const data = await musicLyricApi(songId)
    if (playerState.song?.songId !== songId) return
    playerState.lyric = data
    playerState.lyricSongId = songId
  } catch (e) {
    // 歌词获取失败不打断播放，错误提示由 request 拦截器处理
  } finally {
    if (lyricPendingId === songId) lyricPendingId = null
    playerState.lyricLoading = false
  }
}

export const ensureLyric = () => {
  if (playerState.song) loadLyric(playerState.song.songId)
}

const load = async (song) => {
  playerState.song = song
  playerState.visible = true
  playerState.loading = true
  playerState.trial = false
  playerState.level = ''
  playerState.currentTime = 0
  playerState.duration = (song.duration || 0) / 1000
  resetLyric()
  if (playerState.lyricOpen) loadLyric(song.songId)
  audio.loop = playerState.queue.length <= 1
  try {
    const data = await musicSongUrlApi(song.songId)
    if (playerState.song?.songId !== song.songId) return
    playerState.level = data.level || ''
    playerState.trial = !!data.trial
    audio.src = data.url
    await audio.play()
  } catch (e) {
    // 地址获取失败（会员/无版权）时错误提示已由 request 拦截器弹出
  } finally {
    if (playerState.song?.songId === song.songId) {
      playerState.loading = false
    }
  }
}

export const playSong = (song, queue) => {
  const list = (queue && queue.length ? queue : [song]).slice()
  const index = list.findIndex((item) => item.songId === song.songId)
  playerState.queue = list
  playerState.index = index >= 0 ? index : 0
  return load(song)
}

export const playAt = (index) => {
  const list = playerState.queue
  if (!list.length) return
  const wrapped = ((index % list.length) + list.length) % list.length
  playerState.index = wrapped
  return load(list[wrapped])
}

export const nextSong = () => playAt(playerState.index + 1)

export const prevSong = () => playAt(playerState.index - 1)

export const togglePlay = () => {
  if (!playerState.song) return
  if (!audio.getAttribute('src')) {
    load(playerState.song)
    return
  }
  if (audio.paused) audio.play().catch(() => {})
  else audio.pause()
}

export const seek = (seconds) => {
  if (!Number.isFinite(seconds)) return
  const max = audio.duration || playerState.duration || 0
  if (!max) return
  audio.currentTime = Math.min(Math.max(0, seconds), Math.max(0, max - 0.3))
  playerState.currentTime = audio.currentTime
}

export const setVolume = (value) => {
  playerState.volume = value
  audio.volume = value
}

export const openLyric = () => {
  if (!playerState.song) return
  playerState.lyricOpen = true
  loadLyric(playerState.song.songId)
}

export const closeLyric = () => {
  playerState.lyricOpen = false
}

export const closePlayer = () => {
  audio.pause()
  audio.removeAttribute('src')
  audio.load()
  playerState.visible = false
  playerState.playing = false
  playerState.loading = false
  playerState.song = null
  playerState.queue = []
  playerState.index = -1
  playerState.currentTime = 0
  playerState.duration = 0
  playerState.level = ''
  playerState.trial = false
  playerState.lyricOpen = false
  resetLyric()
}
