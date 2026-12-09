<template>
  <div class="music-page">
    <!-- 报头：拾音成径 -->
    <section class="sound-bar">
      <svg class="bar-ridge" viewBox="0 0 560 150" aria-hidden="true">
        <path d="M0 142 L96 18 L168 88 L256 0 L338 96 L420 34 L470 96 L560 26" pathLength="100"
          fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" />
      </svg>
      <div class="xq-container bar-inner">
        <div class="bar-copy">
          <div class="bar-kicker-row">
            <span class="bar-kicker">RIDGE · SOUNDTRACK</span>
            <span v-if="syncText" class="bar-sync">LAST SYNC · {{ syncText }}</span>
          </div>
          <h1 class="bar-title">拾音成径</h1>
          <svg class="bar-stroke" viewBox="0 0 220 12" aria-hidden="true">
            <path d="M3 8 C 52 2.5, 128 2, 217 6" pathLength="100" fill="none" stroke="currentColor"
              stroke-width="2.4" stroke-linecap="round" />
          </svg>
          <p class="bar-sub">把反复播放的声音收成一条上山的路。深夜的鼓点、清晨的弦乐、偶然撞见的一整张专辑，都在这里。</p>

          <div v-if="songs.length" class="bar-stats">
            <div class="stat">
              <b class="stat-num">{{ shown.total }}</b>
              <span class="stat-label">首收藏</span>
            </div>
            <div class="stat">
              <b class="stat-num">{{ shown.artists }}</b>
              <span class="stat-label">位音乐人</span>
            </div>
            <div class="stat">
              <b class="stat-num">{{ shown.albums }}</b>
              <span class="stat-label">张专辑</span>
            </div>
            <div class="stat">
              <b class="stat-num stat-num-text">{{ durationText }}</b>
              <span class="stat-label">累计时长</span>
            </div>
          </div>

          <div v-if="songs.length" class="bar-actions">
            <button type="button" class="bar-play" @click="playRandom">
              <el-icon><Headset /></el-icon>
              随机播放一首
            </button>
            <button type="button" class="bar-jump" @click="scrollToList">浏览全部听单 ↓</button>
          </div>
        </div>

        <button type="button" class="vinyl-stage"
          :class="{ 'is-playing': playerState.playing, 'is-dragging': vinyl.dragging }"
          :aria-label="vinylActionLabel"
          @pointerenter="onStageEnter" @pointerleave="onStageLeave"
          @pointermove="onStageMove" @pointerdown="onStageDown"
          @pointerup="onStageUp" @pointercancel="onStageCancel"
          @keydown.enter.prevent="onStageKey" @keydown.space.prevent="onStageKey">
          <span class="vinyl-halo" aria-hidden="true"></span>
          <span class="vinyl-tilt" :style="vinylTiltStyle" aria-hidden="true">
            <span ref="discRef" class="vinyl" :style="{ transform: `rotate(${vinyl.angle.toFixed(2)}deg)` }">
              <span class="vinyl-grooves"></span>
              <img v-if="heroCover" class="vinyl-label" :src="heroCover" alt="" />
              <span v-else class="vinyl-label vinyl-label-empty">♪</span>
              <span class="vinyl-hole"></span>
            </span>
            <span class="vinyl-sheen"></span>
          </span>
          <span class="vinyl-cue" :class="{ show: cueVisible }" aria-hidden="true">
            <el-icon v-if="playerState.playing"><VideoPause /></el-icon>
            <el-icon v-else><VideoPlay /></el-icon>
          </span>
          <span class="tonearm" :class="{ dragging: arm.dragging, engaged: arm.contact }" :style="tonearmStyle" aria-hidden="true"
            @pointerdown.stop="onArmDown" @pointermove.stop="onArmMove"
            @pointerup.stop="onArmUp" @pointercancel.stop="onArmCancel">
            <span ref="armPivotRef" class="arm-pivot"></span>
            <span class="arm-rest" aria-hidden="true"></span>
            <span class="arm-swing">
              <svg class="arm-figure" viewBox="-40 -54 96 252" aria-hidden="true">
                <defs>
                  <linearGradient id="xqArmTube" x1="0" y1="0" x2="1" y2="0">
                    <stop offset="0" stop-color="#6b6353" />
                    <stop offset="0.32" stop-color="#f4eeda" />
                    <stop offset="0.55" stop-color="#c6bda6" />
                    <stop offset="0.8" stop-color="#8b8371" />
                    <stop offset="1" stop-color="#4d4739" />
                  </linearGradient>
                  <radialGradient id="xqArmWeight" cx="0.34" cy="0.28" r="0.9">
                    <stop offset="0" stop-color="#5d6459" />
                    <stop offset="0.55" stop-color="#252c23" />
                    <stop offset="1" stop-color="#0b100c" />
                  </radialGradient>
                  <linearGradient id="xqArmShell" x1="0" y1="0" x2="0.4" y2="1">
                    <stop offset="0" stop-color="#454d43" />
                    <stop offset="0.55" stop-color="#222a22" />
                    <stop offset="1" stop-color="#10160f" />
                  </linearGradient>
                  <linearGradient id="xqArmGold" x1="0" y1="0" x2="1" y2="1">
                    <stop offset="0" stop-color="#e5b877" />
                    <stop offset="1" stop-color="#a96f2c" />
                  </linearGradient>
                </defs>
                <!-- 配重与吊杆 -->
                <rect x="-14" y="-39" width="28" height="23" rx="9" fill="url(#xqArmWeight)"
                  stroke="rgba(245,241,230,0.18)" stroke-width="0.8" />
                <line x1="-7" y1="-32.5" x2="7" y2="-32.5" stroke="rgba(245,241,230,0.13)" stroke-width="0.8" />
                <line x1="-7" y1="-28" x2="7" y2="-28" stroke="rgba(245,241,230,0.09)" stroke-width="0.8" />
                <circle cx="0" cy="-39" r="2" fill="#0c120d" stroke="rgba(245,241,230,0.2)" stroke-width="0.7" />
                <rect x="-2.4" y="-18" width="4.8" height="20" rx="1.4" fill="#4a5248"
                  stroke="rgba(245,241,230,0.14)" stroke-width="0.6" />
                <!-- 转轴 -->
                <circle cx="0" cy="0" r="11" fill="url(#xqArmWeight)" stroke="rgba(245,241,230,0.26)" stroke-width="0.9" />
                <circle cx="0" cy="0" r="5.4" fill="#0d130e" stroke="rgba(229,184,119,0.5)" stroke-width="0.8" />
                <circle cx="0" cy="0" r="1.3" fill="#e5b877" opacity="0.85" />
                <!-- 锥形臂管 -->
                <path d="M -3 5 C -3.6 58 -2.8 110 -2.2 148 L 2.6 148 C 3.2 108 3.6 56 3 5 Z"
                  fill="url(#xqArmTube)" />
                <path d="M -0.9 12 L -0.4 144" stroke="rgba(255,253,247,0.4)" stroke-width="0.7" />
                <!-- 指拨杆 -->
                <path d="M 6.5 148 Q 15.5 145 17.5 134" fill="none" stroke="#cfc7b2" stroke-width="1.5"
                  stroke-linecap="round" />
                <!-- 唱头壳 -->
                <path d="M -7 146.5 L 9.5 146.5 L 11.5 158.5 L 2 177 L -7 169 Z" fill="url(#xqArmShell)"
                  stroke="rgba(229,184,119,0.55)" stroke-width="0.9" />
                <path d="M -4.6 152.5 L 7.4 152.5 L 8.6 158.6 L 1.4 168.4 L -4.6 164.4 Z" fill="#2b332a"
                  stroke="rgba(245,241,230,0.16)" stroke-width="0.6" />
                <!-- 针杆与针尖 -->
                <line x1="0.6" y1="173" x2="-1.6" y2="181.5" stroke="url(#xqArmGold)" stroke-width="1.5"
                  stroke-linecap="round" />
                <circle cx="-2" cy="182.5" r="1.6" fill="#f0c98c" />
                <circle cx="-2" cy="182.5" r="3.2" fill="none" stroke="rgba(229,184,119,0.28)" stroke-width="0.7" />
              </svg>
              <span class="arm-bar"></span>
              <span class="arm-head"></span>
            </span>
          </span>
          <span class="vinyl-note">{{ vinylNote }}</span>
        </button>
      </div>
    </section>

    <div class="xq-container sound-body">
      <div v-if="loading" class="panel loading-panel">
        <el-skeleton :rows="5" animated />
      </div>

      <template v-else-if="songs.length">
        <div class="music-grid">
          <!-- 主栏：完整听单 -->
          <section ref="listRef" class="panel list-panel" :class="{ flash: listFlash }">
            <header class="sec-head list-head">
              <div class="sec-titles">
                <span class="sec-kicker">THE PLAYLIST</span>
                <h2 class="sec-title">完整听单</h2>
              </div>
              <div class="list-tools">
                <button v-if="filterLabel" type="button" class="filter-chip" @click="clearArtist">
                  {{ filterLabel }}<span class="chip-x">×</span>
                </button>
                <span class="list-count">{{ filteredSongs.length }} 首</span>
              </div>
            </header>

            <div class="list-bar">
              <label class="track-search">
                <el-icon><Search /></el-icon>
                <input v-model.trim="searchQuery" type="search" placeholder="搜歌名 / 歌手 / 专辑"
                  aria-label="搜索听单" />
                <button v-if="searchQuery" type="button" class="search-clear" aria-label="清空搜索"
                  @click="searchQuery = ''">×</button>
              </label>
              <div class="artist-quick" role="group" aria-label="常听歌手快筛">
                <button v-for="a in quickArtists" :key="a.name" type="button" class="quick-chip"
                  :class="{ active: artistFilter === a.name }" @click="toggleArtist(a.name)">
                  {{ a.name }}<i>{{ a.count }}</i>
                </button>
              </div>
            </div>

            <ol class="track-list" :key="`track-${listToken}`">
              <template v-for="(s, i) in visibleSongs" :key="s.songId">
                <li class="track-row"
                  :class="{ playing: isCurrent(s), paused: isCurrent(s) && !playerState.playing }"
                  :style="{ '--d': i }" role="button" tabindex="0"
                  :aria-label="`播放 ${s.name} - ${s.artists}`" @click="toggleRow(s)"
                  @keydown.enter.prevent="toggleRow(s)">
                  <span class="track-no">{{ String(i + 1).padStart(2, '0') }}</span>
                  <span class="track-cover">
                    <img v-if="s.coverUrl" :src="s.coverUrl" alt="" loading="lazy" />
                    <span v-else class="track-cover-empty">♪</span>
                  </span>
                  <span class="track-main">
                    <span class="track-title-line">
                      <b class="track-name">{{ s.name }}</b>
                      <span class="track-leader" aria-hidden="true"></span>
                      <span class="track-dur">{{ fmtDuration(s.duration) }}</span>
                    </span>
                    <i class="track-sub">{{ s.artists || '未知歌手' }} · {{ s.album || '未知专辑' }}</i>
                  </span>
                  <span class="track-eq" :class="{ 'is-hidden': !isCurrent(s) }" aria-hidden="true"><i></i><i></i><i></i></span>
                  <span class="track-act">{{ isCurrent(s) ? (playerState.playing ? '暂停' : '继续') : '播放' }}</span>
                </li>
                <li v-if="expanded && i === 11 && filteredSongs.length > 12" class="side-mark" aria-hidden="true">
                  <span>SIDE B</span>
                </li>
              </template>
            </ol>

            <p v-if="!filteredSongs.length" class="list-empty">没有匹配的曲目，换个关键词或清掉筛选试试。</p>

            <button v-if="filteredSongs.length > 12" type="button" class="list-more" @click="toggleExpand">
              {{ expanded ? '收起听单' : `展开全部 ${filteredSongs.length} 首` }}
              <span class="more-arrow" :class="{ up: expanded }">↓</span>
            </button>

            <p class="sound-coda">音乐是山脊上流动的风。</p>
          </section>

          <!-- 侧栏：正在播放 + 常听歌手 -->
          <aside class="music-side">
            <section class="panel now-panel">
              <header class="now-head">
                <span class="sec-kicker">NOW SPINNING</span>
                <span class="now-live" :class="{ on: playerState.playing }" aria-hidden="true">
                  <i></i>{{ playerState.playing ? 'LIVE' : playerState.song ? 'PAUSED' : 'IDLE' }}
                </span>
              </header>

              <div v-if="playerState.song" class="now-body">
                <span class="now-cover">
                  <img v-if="playerState.song.coverUrl" :src="playerState.song.coverUrl" alt="" />
                  <span v-else class="now-cover-empty">♪</span>
                </span>
                <div class="now-info">
                  <b class="now-name">{{ playerState.song.name }}</b>
                  <i class="now-artists">{{ playerState.song.artists || '未知歌手' }}</i>
                  <span class="now-meta">{{ playerState.song.album || '未知专辑' }}</span>
                </div>
              </div>
              <p v-else class="now-empty">唱片还没放上唱盘。<br />从听单里点一首，把针落下去。</p>

              <div class="now-progress" aria-hidden="true"><span :style="{ width: nowPercent + '%' }"></span></div>
              <div class="now-times">
                <span>{{ fmtSeconds(playerState.currentTime) }}</span>
                <span>{{ fmtSeconds(playerState.duration) }}</span>
              </div>
              <div class="now-controls">
                <button type="button" class="now-btn" aria-label="上一首" :disabled="!playerState.song" @click="prevSong()">
                  <el-icon><ArrowLeft /></el-icon>
                </button>
                <button type="button" class="now-btn now-btn-main" :aria-label="playerState.playing ? '暂停' : '播放'"
                  :disabled="!playerState.song" @click="togglePlay()">
                  <el-icon v-if="playerState.playing"><VideoPause /></el-icon>
                  <el-icon v-else><VideoPlay /></el-icon>
                </button>
                <button type="button" class="now-btn" aria-label="下一首" :disabled="!playerState.song" @click="nextSong()">
                  <el-icon><ArrowRight /></el-icon>
                </button>
              </div>
            </section>

            <section class="panel chart-panel">
              <header class="chart-head">
                <span class="sec-kicker">FREQUENT VOICES</span>
                <h2 class="chart-title">常听歌手</h2>
                <p class="chart-hint">点一个名字，筛出 TA 的全部曲目</p>
              </header>
              <ol class="chart-list">
                <li v-for="(a, i) in chartArtists" :key="a.name">
                  <button type="button" class="chart-row" :class="{ active: artistFilter === a.name }"
                    @click="toggleArtist(a.name)">
                    <span class="chart-rank">№ {{ String(i + 1).padStart(2, '0') }}</span>
                    <span class="chart-name">{{ a.name }}</span>
                    <span class="chart-count">{{ a.count }} 首</span>
                    <span class="chart-bar" aria-hidden="true">
                      <i :style="{ width: `${Math.round((a.count / chartMax) * 100)}%` }"></i>
                    </span>
                  </button>
                </li>
              </ol>
              <div class="side-meta">
                <span><b>{{ shown.total }}</b> 首收藏</span>
                <span><b>{{ artistNames.size }}</b> 位音乐人</span>
                <span><b>{{ albumGroups.length }}</b> 张专辑</span>
              </div>
            </section>
          </aside>
        </div>
      </template>


      <div v-else class="panel empty-panel">
        <svg class="empty-ridge" viewBox="0 0 120 34" aria-hidden="true">
          <path d="M2 31 L30 6 L46 20 L64 2 L82 26 L96 10 L118 30" fill="none" stroke="currentColor"
            stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
        </svg>
        <p class="empty-text">听单还在山风里。等管理员同步网易云之后，这里会亮起来。</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import dayjs from 'dayjs'
import { ArrowLeft, ArrowRight, Headset, Search, VideoPause, VideoPlay } from '@element-plus/icons-vue'
import { musicLikedSongsApi } from '../../api'
import { nextSong, playerState, playSong, prevSong, togglePlay } from '../../stores/musicPlayer'

const songs = ref([])
const loading = ref(true)
const expanded = ref(false)
const listToken = ref(0)
const listFlash = ref(false)
const artistFilter = ref('')
const reduceMotion = window.matchMedia?.('(prefers-reduced-motion: reduce)').matches ?? false

const splitArtists = (text) => (text || '').split('/').map((x) => x.trim()).filter(Boolean)
const albumKeyOf = (s) => `${s.album || '未知专辑'}|${splitArtists(s.artists)[0] || ''}`

/* ---------- 统计 ---------- */
const artistNames = computed(() => {
  const set = new Set()
  for (const s of songs.value) for (const a of splitArtists(s.artists)) set.add(a)
  return set
})

const albumGroups = computed(() => {
  const map = new Map()
  for (const s of songs.value) {
    const key = albumKeyOf(s)
    const cur = map.get(key) || {
      key,
      album: s.album || '未知专辑',
      artist: splitArtists(s.artists)[0] || '未知歌手',
      cover: s.coverUrl || '',
      count: 0
    }
    cur.count++
    if (!cur.cover && s.coverUrl) cur.cover = s.coverUrl
    map.set(key, cur)
  }
  return [...map.values()]
})

const totalMs = computed(() => songs.value.reduce((sum, s) => sum + (s.duration || 0), 0))
const durationText = computed(() => {
  const minutes = Math.round(totalMs.value / 60000)
  if (!minutes) return '—'
  const h = Math.floor(minutes / 60)
  const m = minutes % 60
  if (!h) return `${m} 分`
  return m ? `${h} 时 ${m} 分` : `${h} 小时`
})
const syncText = computed(() => {
  const stamps = songs.value.map((s) => s.syncedAt).filter(Boolean)
  if (!stamps.length) return ''
  const latest = stamps.map((t) => dayjs(t)).filter((d) => d.isValid()).sort((a, b) => b.valueOf() - a.valueOf())[0]
  return latest ? latest.format('YYYY.MM.DD') : ''
})

const shown = reactive({ total: 0, artists: 0, albums: 0 })
const animateStats = () => {
  const targets = { total: songs.value.length, artists: artistNames.value.size, albums: albumGroups.value.length }
  if (reduceMotion) {
    Object.assign(shown, targets)
    return
  }
  const start = performance.now()
  const step = (now) => {
    const p = Math.min(1, (now - start) / 900)
    const e = 1 - Math.pow(1 - p, 3)
    shown.total = Math.round(targets.total * e)
    shown.artists = Math.round(targets.artists * e)
    shown.albums = Math.round(targets.albums * e)
    if (p < 1) requestAnimationFrame(step)
  }
  requestAnimationFrame(step)
}

const chartArtists = computed(() => {
  const map = new Map()
  for (const s of songs.value) {
    for (const name of splitArtists(s.artists)) {
      const cur = map.get(name) || { name, count: 0 }
      cur.count++
      map.set(name, cur)
    }
  }
  return [...map.values()].sort((a, b) => b.count - a.count).slice(0, 8)
})
const chartMax = computed(() => chartArtists.value[0]?.count || 1)
const quickArtists = computed(() => chartArtists.value.slice(0, 6))

/* ---------- 听单筛选 ---------- */
const searchQuery = ref('')
const filteredSongs = computed(() => {
  let list = songs.value
  if (artistFilter.value) {
    list = list.filter((s) => splitArtists(s.artists).includes(artistFilter.value))
  }
  const q = searchQuery.value.trim().toLowerCase()
  if (q) {
    list = list.filter((s) =>
      [s.name, s.artists, s.album].some((v) => (v || '').toLowerCase().includes(q))
    )
  }
  return list
})
const visibleSongs = computed(() => (expanded.value ? filteredSongs.value : filteredSongs.value.slice(0, 12)))
const filterLabel = computed(() => (artistFilter.value ? `歌手 · ${artistFilter.value}` : ''))

const listRef = ref(null)
const flashList = () => {
  listFlash.value = true
  setTimeout(() => { listFlash.value = false }, 800)
}
const scrollToList = () => {
  listRef.value?.scrollIntoView({ behavior: reduceMotion ? 'auto' : 'smooth', block: 'start' })
}
const toggleArtist = (name) => {
  const clearing = artistFilter.value === name
  artistFilter.value = clearing ? '' : name
  expanded.value = true
  listToken.value++
  if (!clearing) {
    flashList()
    scrollToList()
  }
}
const clearArtist = () => {
  artistFilter.value = ''
  expanded.value = false
  listToken.value++
}
const toggleExpand = () => {
  expanded.value = !expanded.value
  listToken.value++
}

/* ---------- 播放 ---------- */
const isCurrent = (song) => playerState.song?.songId === song.songId
const queueOf = () => (filteredSongs.value.length ? filteredSongs.value : songs.value)
const toggleRow = (song) => {
  if (isCurrent(song)) {
    togglePlay()
    return
  }
  playSong(song, queueOf())
}
const playRandom = () => {
  const pool = queueOf()
  if (!pool.length) return
  const pick = pool[Math.floor(Math.random() * pool.length)]
  playSong(pick, pool)
}
const heroCover = computed(() => playerState.song?.coverUrl || songs.value[0]?.coverUrl || '')

const nowPercent = computed(() => {
  const d = playerState.duration || 0
  return d ? Math.min(100, (playerState.currentTime / d) * 100) : 0
})
const fmtSeconds = (sec) => {
  const total = Math.round(sec || 0)
  return `${Math.floor(total / 60)}:${String(total % 60).padStart(2, '0')}`
}

/* ---------- 黑胶盘面：悬停倾斜 / 拖动打碟 / 惯性 ---------- */
const discRef = ref(null)
const vinyl = reactive({ angle: 0, dragging: false })
const tilt = reactive({ x: 0, y: 0 })
const cueHover = ref(false)
const cueVisible = computed(() => cueHover.value && !vinyl.dragging)
const SPIN_SPEED = 78 // 度/秒：接近 33⅓ 转的写意慢速
let spinRaf = null
let lastFrameTs = 0
let spinVelocity = 0 // 度/毫秒，松手后的惯性
let dragPointerId = null
let lastPointerAngle = 0
let dragTravel = 0
let lastMoveTs = 0

const spinFrame = (ts) => {
  const dt = Math.min(lastFrameTs ? ts - lastFrameTs : 16, 64)
  lastFrameTs = ts
  let keep = false
  if (!vinyl.dragging && !reduceMotion && Math.abs(spinVelocity) > 0.0005) {
    vinyl.angle = (vinyl.angle + spinVelocity * dt + 360) % 360
    spinVelocity *= Math.pow(0.93, dt / 16)
    keep = true
  } else if (spinVelocity) {
    spinVelocity = 0
  }
  if (playerState.playing && !vinyl.dragging && !reduceMotion) {
    vinyl.angle = (vinyl.angle + (SPIN_SPEED * dt) / 1000) % 360
    keep = true
  }
  if (keep) {
    spinRaf = requestAnimationFrame(spinFrame)
  } else {
    spinRaf = null
    lastFrameTs = 0
  }
}
const wakeSpin = () => {
  if (spinRaf == null) {
    lastFrameTs = 0
    spinRaf = requestAnimationFrame(spinFrame)
  }
}
watch(() => playerState.playing, (playing) => {
  if (playing) wakeSpin()
})

const vinylActionLabel = computed(() => {
  if (!playerState.song) return '播放一首随机歌曲'
  return playerState.playing ? '暂停播放' : '继续播放'
})
const vinylTiltStyle = computed(() => {
  if (reduceMotion || vinyl.dragging || (!tilt.x && !tilt.y)) return {}
  return {
    transform: `rotateX(${(-tilt.y * 10).toFixed(2)}deg) rotateY(${(tilt.x * 16).toFixed(2)}deg) translateY(-4px)`
  }
})

const primaryAction = () => {
  if (playerState.song) togglePlay()
  else playRandom()
}
const onStageKey = (event) => {
  if (!event.repeat) primaryAction()
}
const onStageEnter = () => {
  cueHover.value = true
}
const onStageLeave = () => {
  cueHover.value = false
  if (!vinyl.dragging) {
    tilt.x = 0
    tilt.y = 0
  }
}
const onStageMove = (event) => {
  if (vinyl.dragging) {
    onDragMove(event)
    return
  }
  if (arm.dragging) return
  if (event.pointerType === 'touch') return
  const rect = event.currentTarget.getBoundingClientRect()
  tilt.x = Math.max(-1, Math.min(1, ((event.clientX - rect.left) / rect.width - 0.5) * 2))
  tilt.y = Math.max(-1, Math.min(1, ((event.clientY - rect.top) / rect.height - 0.5) * 2))
}
const pointAngle = (event) => {
  const rect = (discRef.value || event.currentTarget).getBoundingClientRect()
  return Math.atan2(event.clientY - (rect.top + rect.height / 2), event.clientX - (rect.left + rect.width / 2)) * 180 / Math.PI
}
const onStageDown = (event) => {
  if (arm.dragging) return
  if (event.pointerType === 'mouse' && event.button !== 0) return
  vinyl.dragging = true
  cueHover.value = true
  spinVelocity = 0
  dragTravel = 0
  dragPointerId = event.pointerId
  lastPointerAngle = pointAngle(event)
  lastMoveTs = performance.now()
  try {
    event.currentTarget.setPointerCapture(event.pointerId)
  } catch {
    // 个别触屏环境不支持指针捕获，退化为普通事件流
  }
  wakeSpin()
}
const onDragMove = (event) => {
  if (!vinyl.dragging || event.pointerId !== dragPointerId) return
  const angle = pointAngle(event)
  const delta = ((angle - lastPointerAngle + 540) % 360) - 180
  vinyl.angle = (vinyl.angle + delta + 360) % 360
  dragTravel += Math.abs(delta)
  const now = performance.now()
  const dt = Math.max(now - lastMoveTs, 8)
  spinVelocity = Math.max(-1.1, Math.min(1.1, delta / dt))
  lastPointerAngle = angle
  lastMoveTs = now
}
const onStageUp = () => {
  if (!vinyl.dragging) return
  vinyl.dragging = false
  dragPointerId = null
  if (dragTravel < 4) {
    spinVelocity = 0
    primaryAction()
    return
  }
  if (spinVelocity) wakeSpin()
}
const onStageCancel = () => {
  vinyl.dragging = false
  dragPointerId = null
  spinVelocity = 0
}

/* ---------- 唱针：拖动落针/抬针控制播放 ---------- */
const armPivotRef = ref(null)
const arm = reactive({ dragging: false, contact: false, angle: 0 })
const ARM_DOWN = 2
const ARM_UP = -30
const ARM_MIN = -42
const ARM_MAX = 6
const ARM_CONTACT_IN = -4
const ARM_CONTACT_OUT = -10
let armPointerId = null
let armGrabOffset = 0
let armTravel = 0

const armAngle = computed(() => {
  if (arm.dragging) return arm.angle
  return arm.contact ? ARM_DOWN : ARM_UP
})
const tonearmStyle = computed(() => ({ '--arm-angle': `${armAngle.value.toFixed(2)}deg` }))

const pointerArmAngle = (event) => {
  const rect = armPivotRef.value?.getBoundingClientRect()
  if (!rect) return 0
  return Math.atan2(event.clientY - (rect.top + rect.height / 2), event.clientX - (rect.left + rect.width / 2)) * 180 / Math.PI
}
const applyArmContact = (contact) => {
  if (contact) {
    if (playerState.playing) return
    if (playerState.song) togglePlay()
    else playRandom()
  } else if (playerState.playing) {
    togglePlay()
  }
}
const setArmContact = (contact) => {
  if (arm.contact === contact) return
  arm.contact = contact
  applyArmContact(contact)
}
const onArmDown = (event) => {
  if (event.pointerType === 'mouse' && event.button !== 0) return
  const base = pointerArmAngle(event) - 90
  const startAngle = armAngle.value
  arm.dragging = true
  arm.contact = playerState.playing
  arm.angle = startAngle
  armGrabOffset = startAngle - base
  armTravel = 0
  armPointerId = event.pointerId
  try {
    event.currentTarget.setPointerCapture(event.pointerId)
  } catch {
    // 个别触屏环境不支持指针捕获，退化为普通事件流
  }
}
const onArmMove = (event) => {
  if (!arm.dragging || event.pointerId !== armPointerId) return
  let target = pointerArmAngle(event) - 90 + armGrabOffset
  target = arm.angle + (((target - arm.angle + 540) % 360) - 180)
  target = Math.max(ARM_MIN, Math.min(ARM_MAX, target))
  armTravel += Math.abs(target - arm.angle)
  arm.angle = target
  setArmContact(arm.contact ? target > ARM_CONTACT_OUT : target > ARM_CONTACT_IN)
}
const onArmUp = () => {
  if (!arm.dragging) return
  arm.dragging = false
  armPointerId = null
  if (armTravel < 2.5) setArmContact(!arm.contact)
  arm.angle = arm.contact ? ARM_DOWN : ARM_UP
}
const onArmCancel = () => {
  if (!arm.dragging) return
  arm.dragging = false
  armPointerId = null
  arm.angle = arm.contact ? ARM_DOWN : ARM_UP
}
watch(() => playerState.playing, (playing) => {
  if (!arm.dragging) arm.contact = playing
})
const vinylNote = computed(() => {
  const s = playerState.song
  if (!s) return '轻点唱片或拨动唱针，随机放一首'
  return playerState.playing ? `正在播放 · ${s.name}` : `已暂停 · ${s.name}`
})
const fmtDuration = (ms) => {
  const total = Math.round((ms || 0) / 1000)
  const m = Math.floor(total / 60)
  const s = total % 60
  return `${m}:${String(s).padStart(2, '0')}`
}

onMounted(async () => {
  arm.contact = playerState.playing
  if (playerState.playing) wakeSpin()
  window.addEventListener('pointerup', onStageUp)
  window.addEventListener('pointercancel', onStageCancel)
  window.addEventListener('pointerup', onArmUp)
  window.addEventListener('pointercancel', onArmCancel)
  try {
    const data = await musicLikedSongsApi()
    songs.value = Array.isArray(data) ? data : []
  } catch (e) {
    songs.value = []
  } finally {
    loading.value = false
    animateStats()
    await nextTick()
  }
})
onBeforeUnmount(() => {
  window.removeEventListener('pointerup', onStageUp)
  window.removeEventListener('pointercancel', onStageCancel)
  window.removeEventListener('pointerup', onArmUp)
  window.removeEventListener('pointercancel', onArmCancel)
  if (spinRaf != null) cancelAnimationFrame(spinRaf)
})
</script>

<style scoped>
/* ---------- 声音封面带 ---------- */
.sound-bar {
  position: relative;
  overflow: hidden;
  margin-top: -65px;
  padding-top: 65px;
  color: var(--xq-cover-ink-soft);
  background:
    radial-gradient(1100px 520px at 86% -14%, var(--xq-cover-glow-green), transparent 62%),
    radial-gradient(880px 420px at -8% 112%, var(--xq-cover-glow-amber), transparent 60%),
    var(--xq-cover-bg);
  border-bottom: 1px solid var(--xq-cover-line);
}

.bar-ridge {
  position: absolute;
  right: -36px;
  bottom: -14px;
  width: 520px;
  color: var(--xq-cover-ridge);
  pointer-events: none;
}

.bar-ridge path {
  stroke-dasharray: 100;
  stroke-dashoffset: 100;
  animation: ridge-draw 1.8s 0.2s cubic-bezier(0.4, 0, 0.2, 1) forwards;
}

@keyframes ridge-draw {
  to {
    stroke-dashoffset: 0;
  }
}

.bar-inner {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: minmax(0, 1fr) 330px;
  gap: 24px;
  align-items: center;
  padding-top: 46px;
  padding-bottom: 48px;
}

.bar-kicker-row {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 16px;
  animation: copy-rise 0.6s 0.05s cubic-bezier(0.22, 0.61, 0.36, 1) backwards;
}

.bar-kicker {
  font-family: var(--xq-mono);
  font-size: 11.5px;
  letter-spacing: 0.24em;
  color: var(--xq-cover-accent);
}

.bar-sync {
  font-family: var(--xq-mono);
  font-size: 10.5px;
  letter-spacing: 0.14em;
  color: var(--xq-cover-ink-faint);
  font-variant-numeric: tabular-nums;
}

.bar-title {
  margin-top: 10px;
  font-family: var(--xq-art);
  font-size: 54px;
  font-weight: 700;
  letter-spacing: 0.1em;
  line-height: 1.16;
  color: var(--xq-cover-ink);
  animation: copy-rise 0.7s 0.14s cubic-bezier(0.22, 0.61, 0.36, 1) backwards;
}

.bar-stroke {
  display: block;
  width: 196px;
  margin: 6px 0 0 4px;
  color: var(--xq-cover-accent);
}

.bar-stroke path {
  stroke-dasharray: 100;
  stroke-dashoffset: 100;
  animation: stroke-draw 1.1s 0.7s cubic-bezier(0.4, 0, 0.2, 1) forwards;
}

@keyframes stroke-draw {
  to {
    stroke-dashoffset: 0;
  }
}

.bar-sub {
  max-width: 520px;
  margin-top: 16px;
  font-size: 14.5px;
  line-height: 1.95;
  color: var(--xq-cover-ink-muted);
  animation: copy-rise 0.7s 0.24s cubic-bezier(0.22, 0.61, 0.36, 1) backwards;
}

.bar-stats {
  display: flex;
  flex-wrap: wrap;
  gap: 10px 36px;
  margin-top: 26px;
  animation: copy-rise 0.7s 0.34s cubic-bezier(0.22, 0.61, 0.36, 1) backwards;
}

.stat {
  display: flex;
  align-items: baseline;
  gap: 7px;
}

.stat-num {
  font-family: var(--xq-serif);
  font-size: 30px;
  font-weight: 700;
  line-height: 1;
  color: var(--xq-cover-ink);
  font-variant-numeric: tabular-nums;
}

.stat-num-text {
  font-size: 22px;
}

.stat-label {
  font-size: 11px;
  letter-spacing: 0.12em;
  color: var(--xq-cover-ink-faint);
}

.bar-actions {
  display: flex;
  align-items: center;
  gap: 22px;
  margin-top: 28px;
  animation: copy-rise 0.7s 0.44s cubic-bezier(0.22, 0.61, 0.36, 1) backwards;
}

.bar-play {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  border: 1px solid var(--xq-cover-accent);
  border-radius: 999px;
  background: transparent;
  color: var(--xq-cover-accent);
  font-size: 13px;
  letter-spacing: 0.14em;
  cursor: pointer;
  transition: background 0.22s, color 0.22s, transform 0.22s;
}

.bar-play :deep(svg) {
  width: 15px;
  height: 15px;
}

.bar-play:hover {
  background: var(--xq-cover-accent);
  color: var(--xq-cover-today-ink);
  transform: translateY(-1px);
}

.bar-jump {
  border: none;
  background: none;
  padding: 4px 0;
  font-size: 12.5px;
  letter-spacing: 0.12em;
  color: var(--xq-cover-ink-muted);
  cursor: pointer;
  border-bottom: 1px dashed var(--xq-cover-line-strong);
  transition: color 0.2s, border-color 0.2s;
}

.bar-jump:hover {
  color: var(--xq-cover-accent);
  border-color: var(--xq-cover-accent);
}

@keyframes copy-rise {
  from {
    opacity: 0;
    transform: translateY(14px);
  }

  to {
    opacity: 1;
    transform: none;
  }
}

/* ---------- 黑胶唱机 ---------- */
.vinyl-stage {
  position: relative;
  display: block;
  width: 300px;
  height: 340px;
  margin: 0 auto;
  border: none;
  background: none;
  padding: 0;
  cursor: pointer;
  touch-action: pan-y;
  user-select: none;
  -webkit-tap-highlight-color: transparent;
}

.vinyl-stage.is-dragging {
  cursor: grabbing;
}

.vinyl-halo {
  position: absolute;
  left: 50%;
  top: 50%;
  width: 320px;
  height: 320px;
  margin: -160px 0 0 -160px;
  border-radius: 50%;
  background: radial-gradient(circle, var(--xq-cover-glow-amber) 0%, transparent 62%);
  opacity: 0.9;
}

.vinyl-stage.is-playing .vinyl-halo {
  opacity: 1;
  animation: halo-breathe 3.8s ease-in-out infinite;
}

@keyframes halo-breathe {
  0%,
  100% {
    transform: scale(1);
    opacity: 0.72;
  }

  50% {
    transform: scale(1.08);
    opacity: 1;
  }
}

.vinyl-tilt {
  position: absolute;
  left: 50%;
  top: 50%;
  width: 272px;
  height: 272px;
  margin: -136px 0 0 -136px;
  perspective: 900px;
  transition: transform 0.24s ease-out;
  will-change: transform;
}

.vinyl-stage:hover .vinyl-tilt {
  transform: translateY(-5px) scale(1.012);
}

/* 按下打碟时盘面微沉，形成按压反馈 */
.vinyl-stage.is-dragging .vinyl-tilt {
  transform: scale(0.986);
}

.vinyl {
  position: absolute;
  inset: 0;
  border-radius: 50%;
  background:
    radial-gradient(circle at 32% 26%, rgba(255, 253, 247, 0.1), transparent 34%),
    repeating-radial-gradient(circle at 50% 50%, #0d0b09 0 1.6px, #17130f 1.6px 3.4px);
  box-shadow:
    0 34px 60px -28px rgba(0, 0, 0, 0.7),
    inset 0 0 0 1px rgba(245, 241, 230, 0.1);
  cursor: grab;
  transition: box-shadow 0.3s ease;
}

.vinyl-stage:hover .vinyl {
  box-shadow:
    0 42px 74px -30px rgba(0, 0, 0, 0.75),
    inset 0 0 0 1px rgba(245, 241, 230, 0.14),
    0 0 0 1px rgba(200, 139, 74, 0.22);
}

.vinyl-stage.is-dragging .vinyl {
  cursor: grabbing;
}

.vinyl-grooves {
  position: absolute;
  inset: 12px;
  border-radius: 50%;
  border: 1px solid rgba(245, 241, 230, 0.06);
}

.vinyl-label {
  position: absolute;
  left: 50%;
  top: 50%;
  width: 112px;
  height: 112px;
  margin: -56px 0 0 -56px;
  border-radius: 50%;
  object-fit: cover;
  box-shadow: 0 0 0 4px rgba(11, 20, 16, 0.55), 0 0 0 5px rgba(245, 241, 230, 0.16);
}

.vinyl-label-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  background: radial-gradient(circle, #24352a, #14211a);
  color: var(--xq-cover-accent);
  font-size: 34px;
}

.vinyl-hole {
  position: absolute;
  left: 50%;
  top: 50%;
  width: 10px;
  height: 10px;
  margin: -5px 0 0 -5px;
  border-radius: 50%;
  background: #0b1410;
  box-shadow: inset 0 0 0 2px rgba(245, 241, 230, 0.25);
}

.vinyl-sheen {
  position: absolute;
  inset: 0;
  border-radius: 50%;
  background: conic-gradient(from 210deg, transparent 0deg, rgba(255, 253, 247, 0.08) 24deg, transparent 52deg,
      transparent 190deg, rgba(255, 253, 247, 0.05) 216deg, transparent 244deg);
  pointer-events: none;
}

/* 悬停播放提示：不随盘面旋转 */
.vinyl-cue {
  position: absolute;
  left: 50%;
  top: 50%;
  width: 52px;
  height: 52px;
  margin: -26px 0 0 -26px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #f5f1e6;
  background: rgba(11, 20, 16, 0.5);
  border: 1px solid rgba(245, 241, 230, 0.35);
  backdrop-filter: blur(5px);
  opacity: 0;
  transform: scale(0.78);
  transition: opacity 0.22s ease, transform 0.22s ease;
  pointer-events: none;
  z-index: 4;
}

.vinyl-cue.show {
  opacity: 1;
  transform: scale(1);
}

.vinyl-cue :deep(svg) {
  width: 20px;
  height: 20px;
}

/* 触屏没有悬停，常驻一枚轻量播放提示 */
@media (hover: none) {
  .vinyl-cue {
    opacity: 0.85;
    transform: scale(1);
  }

  .vinyl-stage.is-dragging .vinyl-cue {
    opacity: 0;
  }
}

/* 唱臂：一体式金属臂，绕支点旋转 */
.tonearm {
  position: absolute;
  right: 6px;
  top: 18px;
  width: 120px;
  height: 220px;
  pointer-events: none;
}

.arm-pivot,
.arm-bar,
.arm-head {
  pointer-events: auto;
  touch-action: none;
  cursor: grab;
}

.arm-pivot {
  position: absolute;
  right: 13px;
  top: -1px;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background:
    radial-gradient(circle at 50% 42%, #1c261e 0 38%, #0a100b 72%),
    conic-gradient(from 210deg, #3d483c, #0c120d 28%, #5c6653 46%, #0d130e 68%, #3d483c);
  border: 1px solid rgba(245, 241, 230, 0.22);
  box-shadow: 0 12px 24px -12px rgba(0, 0, 0, 0.8), inset 0 1px 1px rgba(255, 255, 255, 0.12);
}

/* 静止时唱臂落在托架上 */
.arm-rest {
  position: absolute;
  left: 149px;
  top: 129px;
  width: 20px;
  height: 40px;
  border-bottom: 2px solid #6d6757;
  border-radius: 0 0 2px 2px;
  pointer-events: none;
  filter: drop-shadow(0 4px 5px rgba(0, 0, 0, 0.45));
}

.arm-rest::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  width: 20px;
  height: 13px;
  border: 2px solid #8d8674;
  border-top: none;
  border-radius: 0 0 10px 10px;
  background: linear-gradient(180deg, transparent, rgba(10, 16, 11, 0.45));
  box-shadow: inset 0 -2px 3px -1px rgba(255, 253, 247, 0.24);
}

.arm-rest::after {
  content: '';
  position: absolute;
  left: 50%;
  top: 12px;
  width: 3px;
  height: 25px;
  margin-left: -1.5px;
  background: linear-gradient(180deg, #b3aa94, #4d5146 68%, #262d24);
}

.arm-swing {
  position: absolute;
  left: 89px;
  top: 17px;
  width: 0;
  height: 0;
  transform: rotate(var(--arm-angle, -30deg));
  transform-origin: 0 0;
  transition: transform 0.55s cubic-bezier(0.34, 1.3, 0.5, 1);
  pointer-events: none;
}

.arm-figure {
  position: absolute;
  left: -40px;
  top: -54px;
  width: 96px;
  height: 252px;
  overflow: visible;
  pointer-events: none;
  filter: drop-shadow(0 7px 7px rgba(0, 0, 0, 0.32));
  transition: filter 0.3s ease;
}

/* 透明热区，覆盖臂管与唱头，保留原有拖拽手感 */
.arm-bar {
  position: absolute;
  left: -8px;
  top: 4px;
  width: 16px;
  height: 146px;
  border-radius: 8px;
  background: transparent;
}

.arm-head {
  position: absolute;
  left: -12px;
  top: 141px;
  width: 28px;
  height: 48px;
  border-radius: 10px;
  background: transparent;
}

/* 拖动时跟手，不再补间 */
.tonearm.dragging .arm-swing {
  transition: none;
}

.tonearm.dragging .arm-pivot,
.tonearm.dragging .arm-bar,
.tonearm.dragging .arm-head {
  cursor: grabbing;
}

.tonearm:hover .arm-figure,
.tonearm.engaged .arm-figure {
  filter: drop-shadow(0 7px 7px rgba(0, 0, 0, 0.32)) drop-shadow(0 0 7px rgba(229, 184, 119, 0.45));
}

.vinyl-note {
  position: absolute;
  left: 50%;
  bottom: 2px;
  transform: translateX(-50%);
  max-width: 300px;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  font-size: 11.5px;
  letter-spacing: 0.14em;
  color: var(--xq-cover-ink-muted);
  transition: color 0.25s;
}

.vinyl-stage:hover .vinyl-note {
  color: var(--xq-cover-accent);
}

/* ---------- 主体 ---------- */
.sound-body {
  display: flex;
  flex-direction: column;
  gap: 46px;
  padding-top: 44px;
  padding-bottom: 30px;
}

.panel {
  position: relative;
  isolation: isolate;
  background:
    linear-gradient(180deg, color-mix(in srgb, var(--xq-paper) 28%, transparent), transparent 170px),
    var(--xq-sheet);
  border: 1px solid var(--xq-line);
  border-radius: 3px;
  padding: 26px 30px 26px;
  box-shadow: 0 30px 70px -60px rgba(14, 22, 17, 0.5);
}

/* 四角裁切标，像一张待印的样张 */
.panel::before {
  content: '';
  position: absolute;
  inset: 9px;
  z-index: 2;
  pointer-events: none;
  opacity: 0.45;
  background:
    linear-gradient(var(--xq-line-strong), var(--xq-line-strong)) left top / 12px 1px no-repeat,
    linear-gradient(var(--xq-line-strong), var(--xq-line-strong)) left top / 1px 12px no-repeat,
    linear-gradient(var(--xq-line-strong), var(--xq-line-strong)) right top / 12px 1px no-repeat,
    linear-gradient(var(--xq-line-strong), var(--xq-line-strong)) right top / 1px 12px no-repeat,
    linear-gradient(var(--xq-line-strong), var(--xq-line-strong)) left bottom / 12px 1px no-repeat,
    linear-gradient(var(--xq-line-strong), var(--xq-line-strong)) left bottom / 1px 12px no-repeat,
    linear-gradient(var(--xq-line-strong), var(--xq-line-strong)) right bottom / 12px 1px no-repeat,
    linear-gradient(var(--xq-line-strong), var(--xq-line-strong)) right bottom / 1px 12px no-repeat;
}

/* 听单主栏 + 右侧粘性栏 */
.music-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 336px;
  gap: 24px;
  align-items: start;
}

.music-side {
  display: flex;
  flex-direction: column;
  gap: 24px;
  position: sticky;
  top: 84px;
}

.sec-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 14px 30px;
  flex-wrap: wrap;
  margin-bottom: 22px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--xq-line);
}

.sec-kicker {
  display: flex;
  align-items: center;
  gap: 10px;
  font-family: var(--xq-mono);
  font-size: 10.5px;
  letter-spacing: 0.24em;
  color: var(--xq-amber);
}

.sec-kicker::before {
  content: '';
  width: 26px;
  height: 1px;
  background: currentColor;
  opacity: 0.75;
}

.sec-title {
  margin-top: 8px;
  font-family: var(--xq-serif);
  font-size: 27px;
  font-weight: 700;
  letter-spacing: 0.05em;
  color: var(--xq-ink);
}

.sec-note {
  max-width: 380px;
  font-size: 12.5px;
  line-height: 1.8;
  color: var(--xq-ink-muted);
}

/* ---------- 听单工具条：搜索 + 歌手快筛 ---------- */
.list-bar {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-wrap: wrap;
  margin: 2px 0 18px;
}

.track-search {
  display: flex;
  align-items: center;
  gap: 9px;
  flex: 0 1 300px;
  min-width: 210px;
  padding: 9px 12px;
  border: 1px solid var(--xq-line);
  border-radius: 999px;
  background: color-mix(in srgb, var(--xq-paper) 42%, transparent);
  color: var(--xq-ink-muted);
  transition: border-color 0.2s, box-shadow 0.2s;
}

.track-search:focus-within {
  border-color: var(--xq-amber);
  box-shadow: 0 0 0 3px rgba(169, 72, 10, 0.08);
}

.track-search .el-icon {
  flex: none;
  font-size: 14px;
}

.track-search input {
  flex: 1;
  min-width: 0;
  border: none;
  outline: none;
  background: none;
  font-family: inherit;
  font-size: 12.5px;
  letter-spacing: 0.03em;
  color: var(--xq-ink);
}

.track-search input::placeholder {
  color: var(--xq-ink-faint);
}

.search-clear {
  flex: none;
  width: 18px;
  height: 18px;
  border: none;
  border-radius: 50%;
  background: color-mix(in srgb, var(--xq-ink) 8%, transparent);
  color: var(--xq-ink-muted);
  font-size: 12px;
  line-height: 1;
  cursor: pointer;
}

.search-clear:hover {
  background: var(--xq-amber);
  color: #fffdf7;
}

.artist-quick {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1 1 320px;
  flex-wrap: wrap;
}

.quick-chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border: 1px solid var(--xq-line);
  border-radius: 999px;
  background: none;
  font-size: 11.5px;
  letter-spacing: 0.04em;
  color: var(--xq-ink-muted);
  cursor: pointer;
  transition: border-color 0.2s, color 0.2s, background 0.2s;
}

.quick-chip i {
  font-style: normal;
  font-family: var(--xq-mono);
  font-size: 9px;
  color: var(--xq-ink-faint);
}

.quick-chip:hover {
  border-color: var(--xq-amber);
  color: var(--xq-amber);
}

.quick-chip.active {
  border-color: var(--xq-amber);
  background: rgba(169, 72, 10, 0.08);
  color: var(--xq-amber);
}

.quick-chip.active i {
  color: var(--xq-amber);
}

.list-empty {
  padding: 40px 10px;
  text-align: center;
  font-size: 13px;
  letter-spacing: 0.05em;
  color: var(--xq-ink-muted);
}

/* ---------- 侧栏：正在播放 ---------- */
.now-panel {
  padding: 20px 22px 18px;
}

.now-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 16px;
}

.now-live {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-family: var(--xq-mono);
  font-size: 9px;
  letter-spacing: 0.22em;
  color: var(--xq-ink-faint);
}

.now-live i {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: currentColor;
}

.now-live.on {
  color: var(--xq-amber);
}

.now-live.on i {
  animation: now-blink 1.6s ease-in-out infinite;
}

@keyframes now-blink {
  0%, 100% {
    opacity: 1;
  }

  50% {
    opacity: 0.25;
  }
}

.now-body {
  display: flex;
  align-items: center;
  gap: 14px;
}

.now-cover {
  position: relative;
  flex: none;
  width: 64px;
  height: 64px;
  border-radius: 2px;
  overflow: hidden;
  background: var(--xq-paper);
  box-shadow: 0 0 0 2px var(--xq-sheet), 0 0 0 3px var(--xq-line), 0 12px 26px -18px rgba(14, 22, 17, 0.65);
}

.now-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.now-cover-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  color: var(--xq-ink-faint);
}

.now-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.now-name {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  font-family: var(--xq-serif);
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.01em;
  color: var(--xq-ink);
}

.now-artists {
  font-style: normal;
  font-size: 11.5px;
  color: var(--xq-ink-muted);
}

.now-meta {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  font-family: var(--xq-mono);
  font-size: 9.5px;
  letter-spacing: 0.08em;
  color: var(--xq-ink-faint);
}

.now-empty {
  margin: 4px 0;
  font-size: 12px;
  line-height: 1.9;
  color: var(--xq-ink-muted);
}

.now-progress {
  height: 3px;
  margin-top: 16px;
  border-radius: 2px;
  overflow: hidden;
  background: var(--xq-line);
}

.now-progress span {
  display: block;
  height: 100%;
  background: linear-gradient(90deg, var(--xq-primary), var(--xq-amber));
  transition: width 0.3s linear;
}

.now-times {
  display: flex;
  justify-content: space-between;
  margin-top: 6px;
  font-family: var(--xq-mono);
  font-size: 9.5px;
  letter-spacing: 0.06em;
  color: var(--xq-ink-faint);
  font-variant-numeric: tabular-nums;
}

.now-controls {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 14px;
  margin-top: 12px;
}

.now-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  border: 1px solid var(--xq-line);
  border-radius: 50%;
  background: none;
  color: var(--xq-ink-muted);
  cursor: pointer;
  transition: border-color 0.2s, color 0.2s, transform 0.2s;
}

.now-btn:hover:not(:disabled) {
  border-color: var(--xq-amber);
  color: var(--xq-amber);
}

.now-btn:disabled {
  opacity: 0.35;
  cursor: default;
}

.now-btn-main {
  width: 44px;
  height: 44px;
  border-color: var(--xq-primary);
  background: var(--xq-primary);
  color: var(--xq-sheet);
}

.now-btn-main:hover:not(:disabled) {
  transform: scale(1.05);
  border-color: var(--xq-primary);
  color: var(--xq-sheet);
}

/* ---------- 侧栏：常听歌手榜 ---------- */
.chart-panel {
  padding: 22px 22px 18px;
}

.chart-head {
  margin-bottom: 14px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--xq-line);
}

.chart-title {
  margin-top: 7px;
  font-family: var(--xq-serif);
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 0.05em;
  color: var(--xq-ink);
}

.chart-hint {
  margin-top: 5px;
  font-size: 11px;
  letter-spacing: 0.03em;
  color: var(--xq-ink-faint);
}

.chart-list {
  list-style: none;
  margin: 0;
  padding: 0;
}

.chart-row {
  display: grid;
  grid-template-columns: 46px minmax(0, 1fr) auto;
  grid-template-rows: auto auto;
  align-items: baseline;
  column-gap: 10px;
  row-gap: 4px;
  width: calc(100% + 16px);
  padding: 6px 8px 7px;
  margin: 0 -8px;
  border: none;
  border-radius: 2px;
  background: none;
  text-align: left;
  cursor: pointer;
  transition: background 0.18s;
}

.chart-row:hover {
  background: color-mix(in srgb, var(--xq-paper) 55%, transparent);
}

.chart-row.active {
  background: rgba(169, 72, 10, 0.07);
}

.chart-rank {
  font-family: var(--xq-serif);
  font-style: italic;
  font-size: 11px;
  letter-spacing: 0.02em;
  color: var(--xq-ink-faint);
  font-variant-numeric: tabular-nums;
}

.chart-row.active .chart-rank {
  color: var(--xq-amber);
}

.chart-name {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  font-size: 13px;
  letter-spacing: 0.03em;
  color: var(--xq-ink);
}

.chart-row.active .chart-name {
  color: var(--xq-amber);
}

.chart-count {
  font-family: var(--xq-mono);
  font-size: 9.5px;
  letter-spacing: 0.08em;
  color: var(--xq-ink-faint);
  white-space: nowrap;
}

.chart-bar {
  grid-column: 1 / -1;
  height: 2px;
  border-radius: 2px;
  overflow: hidden;
  background: var(--xq-line);
}

.chart-bar i {
  display: block;
  height: 100%;
  background: color-mix(in srgb, var(--xq-primary) 55%, transparent);
  transition: width 0.4s cubic-bezier(0.22, 0.61, 0.36, 1);
}

.chart-row.active .chart-bar i {
  background: var(--xq-amber);
}

.side-meta {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  margin-top: 14px;
  padding-top: 12px;
  border-top: 1px solid var(--xq-line);
  font-size: 10px;
  letter-spacing: 0.04em;
  color: var(--xq-ink-faint);
}

.side-meta b {
  font-family: var(--xq-mono);
  font-weight: 600;
  color: var(--xq-ink-muted);
}

/* ---------- 完整听单 ---------- */
.list-panel {
  scroll-margin-top: 84px;
}

.list-head {
  align-items: center;
}

.list-tools {
  display: flex;
  align-items: center;
  gap: 12px;
}

.filter-chip {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  padding: 5px 12px;
  border: 1px solid var(--xq-amber);
  border-radius: 999px;
  background: rgba(169, 72, 10, 0.08);
  color: var(--xq-amber);
  font-size: 12px;
  letter-spacing: 0.04em;
  cursor: pointer;
  transition: background 0.2s;
}

.filter-chip:hover {
  background: rgba(169, 72, 10, 0.16);
}

.chip-x {
  font-size: 13px;
  line-height: 1;
}

.list-count {
  font-family: var(--xq-mono);
  font-size: 12px;
  letter-spacing: 0.1em;
  color: var(--xq-ink-muted);
}

.list-panel.flash .track-list {
  animation: list-flash 0.8s ease;
}

@keyframes list-flash {
  0% {
    opacity: 0.35;
  }

  30% {
    opacity: 1;
  }

  100% {
    opacity: 1;
  }
}

.track-list {
  list-style: none;
  margin: 0;
  padding: 0;
  border-top: 1px solid var(--xq-line);
}

.track-row {
  position: relative;
  display: grid;
  grid-template-columns: 40px 46px minmax(0, 1fr) 26px 46px;
  align-items: center;
  gap: 14px;
  padding: 13px 10px;
  border-bottom: 1px solid var(--xq-line);
  cursor: pointer;
  outline: none;
  transition: opacity 0.25s ease;
}

.track-list:hover .track-row:not(:hover) {
  opacity: 0.55;
}

.track-row::before {
  content: '';
  position: absolute;
  inset: 5px -12px;
  border-radius: 2px;
  background: linear-gradient(180deg, var(--xq-sheet), color-mix(in srgb, var(--xq-paper) 46%, var(--xq-sheet)));
  box-shadow: 0 18px 38px -30px rgba(14, 22, 17, 0.6), 0 0 0 1px var(--xq-line);
  opacity: 0;
  transition: opacity 0.22s ease;
  pointer-events: none;
}

.track-row:hover::before,
.track-row:focus-visible::before {
  opacity: 1;
  box-shadow: inset 2px 0 0 color-mix(in srgb, var(--xq-amber) 60%, transparent),
    0 18px 38px -30px rgba(14, 22, 17, 0.6), 0 0 0 1px var(--xq-line);
}

.track-row.playing::before {
  opacity: 1;
  box-shadow: inset 2px 0 0 var(--xq-amber), 0 18px 38px -30px rgba(14, 22, 17, 0.6), 0 0 0 1px var(--xq-line);
}

.track-row::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: -1px;
  height: 1.5px;
  background: linear-gradient(90deg, var(--xq-primary), var(--xq-amber));
  transform: scaleX(0);
  transform-origin: left;
  transition: transform 0.35s cubic-bezier(0.22, 0.61, 0.36, 1);
  pointer-events: none;
}

.track-row:hover::after,
.track-row.playing::after {
  transform: scaleX(1);
}

.track-no {
  position: relative;
  font-family: var(--xq-serif);
  font-style: italic;
  font-size: 16px;
  color: var(--xq-ink-faint);
  font-variant-numeric: tabular-nums;
  text-align: center;
  transition: color 0.2s;
}

.track-row.playing .track-no {
  color: var(--xq-amber);
}

/* 迷你封面像一张装裱好的小照片 */
.track-cover {
  position: relative;
  width: 46px;
  height: 46px;
  border-radius: 2px;
  overflow: hidden;
  background: var(--xq-paper);
  box-shadow: 0 0 0 2px var(--xq-sheet), 0 0 0 3px var(--xq-line), 0 10px 22px -16px rgba(14, 22, 17, 0.6);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.track-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  transition: transform 0.4s ease;
}

.track-cover-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  color: var(--xq-ink-faint);
}

.track-row:hover .track-cover {
  transform: translateY(-1px) rotate(-1.2deg);
  box-shadow: 0 0 0 2px var(--xq-sheet), 0 0 0 3px var(--xq-amber), 0 14px 26px -16px rgba(14, 22, 17, 0.65);
}

.track-row:hover .track-cover img {
  transform: scale(1.06);
}

.track-row.playing .track-cover {
  box-shadow: 0 0 0 2px var(--xq-sheet), 0 0 0 3px var(--xq-amber), 0 12px 24px -16px rgba(14, 22, 17, 0.6);
}

.track-main {
  position: relative;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.track-title-line {
  display: flex;
  align-items: baseline;
  gap: 10px;
  min-width: 0;
}

.track-name {
  flex: 0 1 auto;
  min-width: 0;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  font-family: var(--xq-serif);
  font-size: 15.5px;
  font-weight: 600;
  letter-spacing: 0.01em;
  color: var(--xq-ink);
  transition: color 0.2s;
}

.track-row.playing .track-name {
  color: var(--xq-amber);
}

/* 目录式点线，把曲名与时长牵在一起 */
.track-leader {
  flex: 1 1 24px;
  min-width: 14px;
  border-bottom: 1px dotted var(--xq-line-strong);
  opacity: 0.6;
  transform: translateY(-3px);
  transition: border-color 0.25s, opacity 0.25s;
}

.track-row.playing .track-leader {
  border-color: color-mix(in srgb, var(--xq-amber) 65%, transparent);
  opacity: 0.9;
}

.track-sub {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  font-style: normal;
  font-size: 11px;
  letter-spacing: 0.04em;
  color: var(--xq-ink-muted);
}

.track-eq {
  position: relative;
  display: inline-flex;
  align-items: flex-end;
  gap: 2.5px;
  height: 15px;
}

.track-eq.is-hidden {
  visibility: hidden;
}

.track-row.paused .track-eq i {
  animation-play-state: paused;
}

.track-eq i {
  width: 2.5px;
  height: 100%;
  border-radius: 1.5px;
  background: var(--xq-amber);
  transform: scaleY(0.38);
  transform-origin: bottom;
}

.track-row.playing .track-eq i {
  animation: eq-bounce 0.9s ease-in-out infinite alternate;
}

.track-eq i:nth-child(1) {
  animation-delay: -0.15s;
}

.track-eq i:nth-child(2) {
  animation-delay: -0.45s;
}

.track-eq i:nth-child(3) {
  animation-delay: -0.3s;
}

@keyframes eq-bounce {
  from {
    transform: scaleY(0.35);
  }

  to {
    transform: scaleY(1);
  }
}

.track-dur {
  flex: none;
  font-family: var(--xq-mono);
  font-size: 10.5px;
  letter-spacing: 0.04em;
  color: var(--xq-ink-faint);
  font-variant-numeric: tabular-nums;
}

.track-act {
  position: relative;
  font-family: var(--xq-mono);
  font-size: 9.5px;
  letter-spacing: 0.16em;
  text-align: right;
  color: var(--xq-ink-faint);
  opacity: 0;
  transform: translateX(4px);
  transition: opacity 0.2s, transform 0.2s, color 0.2s;
}

.track-row:hover .track-act,
.track-row.playing .track-act {
  opacity: 1;
  transform: none;
}

.track-row:hover .track-act {
  color: var(--xq-amber);
}

.track-list > .track-row {
  animation: row-rise 0.5s calc(var(--d) * 0.028s) cubic-bezier(0.22, 0.61, 0.36, 1) backwards;
}

@keyframes row-rise {
  from {
    opacity: 0;
    transform: translateY(10px);
  }

  to {
    opacity: 1;
    transform: none;
  }
}

/* 展开时，第 12 首之后翻到 B 面 */
.side-mark {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 22px 12px 16px;
}

.side-mark::before,
.side-mark::after {
  content: '';
  flex: 1;
  height: 1px;
  background: var(--xq-line);
}

.side-mark span {
  font-family: var(--xq-mono);
  font-size: 9px;
  letter-spacing: 0.34em;
  color: var(--xq-amber);
  white-space: nowrap;
}

.list-more {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  width: 100%;
  margin-top: 20px;
  padding: 14px 4px 2px;
  border: none;
  background: transparent;
  color: var(--xq-ink-muted);
  font-family: var(--xq-mono);
  font-size: 10px;
  letter-spacing: 0.16em;
  cursor: pointer;
  transition: color 0.2s;
}

.list-more::before,
.list-more::after {
  content: '';
  flex: 1;
  height: 1px;
  background: var(--xq-line);
}

.list-more:hover {
  color: var(--xq-amber);
}

.more-arrow {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 22px;
  height: 22px;
  flex: none;
  border: 1px solid currentColor;
  border-radius: 50%;
  font-size: 11px;
  line-height: 1;
  transition: transform 0.3s ease;
}

.more-arrow.up {
  transform: rotate(180deg);
}

.sound-coda {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  margin-top: 26px;
  font-family: var(--xq-serif);
  font-style: italic;
  font-size: 12.5px;
  letter-spacing: 0.22em;
  color: var(--xq-ink-faint);
}

.sound-coda::before,
.sound-coda::after {
  content: '';
  width: 54px;
  height: 1px;
  background: var(--xq-line);
}

/* ---------- 空态 / 加载 ---------- */
.loading-panel {
  padding: 34px 30px;
}

.empty-panel {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 14px;
  padding: 60px 30px;
  color: var(--xq-ink-muted);
}

.empty-ridge {
  width: 120px;
  height: 34px;
  color: var(--xq-primary);
  opacity: 0.7;
}

.empty-text {
  font-size: 13.5px;
  letter-spacing: 0.06em;
}

/* ---------- 响应式 ---------- */
@media (max-width: 980px) {
  .bar-inner {
    grid-template-columns: minmax(0, 1fr) 260px;
    gap: 10px;
  }

  .music-grid {
    grid-template-columns: minmax(0, 1fr);
    gap: 40px;
  }

  .music-side {
    position: static;
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .vinyl-stage {
    width: 240px;
    height: 300px;
  }

  .vinyl-tilt {
    width: 224px;
    height: 224px;
    margin: -112px 0 0 -112px;
  }

  .vinyl-label {
    width: 92px;
    height: 92px;
    margin: -46px 0 0 -46px;
  }

  .vinyl-halo {
    width: 264px;
    height: 264px;
    margin: -132px 0 0 -132px;
  }

  .tonearm {
    right: -8px;
    top: 8px;
    transform: scale(0.86);
    transform-origin: top right;
  }

}

@media (max-width: 760px) {
  .bar-inner {
    grid-template-columns: 1fr;
    padding-top: 32px;
    padding-bottom: 30px;
  }

  .bar-title {
    font-size: 42px;
  }

  .vinyl-stage {
    width: 190px;
    height: 236px;
    margin-top: 6px;
  }

  .vinyl-tilt {
    width: 176px;
    height: 176px;
    margin: -88px 0 0 -88px;
  }

  .vinyl-label {
    width: 74px;
    height: 74px;
    margin: -37px 0 0 -37px;
  }

  .vinyl-cue {
    width: 44px;
    height: 44px;
    margin: -22px 0 0 -22px;
  }

  .vinyl-cue :deep(svg) {
    width: 17px;
    height: 17px;
  }

  .vinyl-halo {
    width: 208px;
    height: 208px;
    margin: -104px 0 0 -104px;
  }

  .tonearm {
    right: -2px;
    top: 10px;
    transform: scale(0.66);
  }

  .vinyl-note {
    bottom: -2px;
    max-width: 260px;
  }

  .music-side {
    grid-template-columns: minmax(0, 1fr);
  }
}

@media (max-width: 640px) {
  .sound-body {
    gap: 28px;
    padding-top: 28px;
  }


  .panel {
    padding: 20px 16px 18px;
    border-radius: 3px;
  }


  .sec-head {
    margin-bottom: 16px;
    padding-bottom: 12px;
  }

  .bar-stats {
    gap: 8px 22px;
    margin-top: 20px;
  }

  .stat-num {
    font-size: 24px;
  }

  .stat-num-text {
    font-size: 18px;
  }

  .bar-actions {
    gap: 16px;
    margin-top: 22px;
  }

  .bar-play {
    padding: 9px 16px;
    font-size: 12.5px;
  }

  .bar-sync {
    display: none;
  }

  .bar-sub {
    font-size: 13px;
  }

  .sec-title {
    font-size: 21px;
  }

  .track-row {
    grid-template-columns: 22px 36px minmax(0, 1fr) 20px;
    gap: 9px;
    padding: 11px 4px;
  }

  .track-cover {
    width: 36px;
    height: 36px;
  }

  .track-no {
    font-size: 14px;
  }

  .track-name {
    font-size: 13.5px;
  }

  .track-leader {
    min-width: 10px;
  }

  .track-dur {
    font-size: 9.5px;
  }

  .track-sub {
    font-size: 10px;
    letter-spacing: 0.02em;
  }

  .track-act {
    display: none;
  }

  .track-row::before {
    inset: 4px -6px;
  }

  .list-head {
    align-items: flex-start;
  }

  .sound-coda {
    letter-spacing: 0.14em;
  }
}

/* ---------- 减少动效 ---------- */
@media (prefers-reduced-motion: reduce) {
  .bar-ridge path,
  .bar-stroke path,
  .bar-kicker-row,
  .bar-title,
  .bar-sub,
  .bar-stats,
  .bar-actions,
  .vinyl-stage.is-playing .vinyl-halo,
  .track-list > .track-row,
  .track-eq i {
    animation: none !important;
  }

  .bar-ridge path,
  .bar-stroke path,
  .arm-bar,
  .arm-head,
  .arm-swing,
  .arm-figure,
  .vinyl-tilt,
  .vinyl,
  .vinyl-cue,
  .track-row,
  .track-cover,
  .track-cover img,
  .track-leader,
  .more-arrow {
    transition: none;
  }

  .vinyl-stage:hover .vinyl-tilt {
    transform: none;
  }

  .vinyl-stage.is-dragging .vinyl-tilt {
    transform: none;
  }
}
</style>
