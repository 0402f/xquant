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
        <div class="duo" :class="{ 'duo-solo': topArtists.length < 2 }">
        <!-- 声音的山脊：常听歌手 -->
        <section v-if="topArtists.length >= 2" ref="artistRef" class="panel ridge-panel"
          :class="{ in: seen.artists }">
          <span class="sec-ghost" aria-hidden="true">01</span>
          <header class="sec-head">
            <div class="sec-titles">
              <span class="sec-kicker">FREQUENT VOICES</span>
              <h2 class="sec-title">声音的山脊</h2>
            </div>
            <p class="sec-note">常听次数堆成山脊。悬停看登顶路线，点一座峰，筛出 TA 的全部曲目。</p>
          </header>

          <div class="ridge-chart">
            <span class="ridge-axis" aria-hidden="true">TOP 10 · 常听歌手</span>
            <span class="ridge-mist mist-a" aria-hidden="true"></span>
            <span class="ridge-mist mist-b" aria-hidden="true"></span>
            <svg class="ridge-svg" viewBox="0 0 1000 220" preserveAspectRatio="none" aria-hidden="true">
              <defs>
                <linearGradient id="xqBeamGrad" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="0" stop-color="var(--xq-amber)" stop-opacity="0.3" />
                  <stop offset="0.72" stop-color="var(--xq-amber)" stop-opacity="0.04" />
                  <stop offset="1" stop-color="var(--xq-amber)" stop-opacity="0" />
                </linearGradient>
                <radialGradient id="xqMoonHalo">
                  <stop offset="0" stop-color="var(--xq-ink)" stop-opacity="0.12" />
                  <stop offset="1" stop-color="var(--xq-ink)" stop-opacity="0" />
                </radialGradient>
              </defs>
              <circle v-for="(star, si) in ridgeStars" :key="`star-${si}`" class="ridge-star"
                :cx="star.x" :cy="star.y" :r="star.r"
                :style="{ '--tw': `${star.d}s`, '--td': `${star.delay}s`, '--o': star.o }" />
              <circle class="ridge-moon-halo" cx="884" cy="48" r="30" />
              <circle class="ridge-moon" cx="884" cy="48" r="9" />
              <polygon class="ridge-far far-a"
                points="0,196 0,128 86,102 170,136 258,94 348,130 440,106 532,140 624,100 714,134 806,104 894,138 952,118 1000,130 1000,196" />
              <polygon class="ridge-far far-b"
                points="0,196 0,152 110,130 212,156 322,126 432,154 542,132 652,158 762,128 872,156 958,136 1000,150 1000,196" />
              <polygon class="ridge-wash" :points="ridgeLine" />
              <polyline class="ridge-echo" :points="ridgeEchoA" />
              <polyline class="ridge-echo ridge-echo-far" :points="ridgeEchoB" />
              <line class="ridge-base" x1="12" y1="196" x2="988" y2="196" />
              <polyline class="ridge-line" pathLength="100" :points="ridgeLine" />
              <g v-if="routePeak">
                <polygon :key="`beam-${routePeak.name}`" class="ridge-beam" :points="beamPoints" />
                <polyline :key="`route-${routePeak.name}`" class="ridge-route" pathLength="100" :points="routePoints" />
              </g>
            </svg>
            <button v-for="(p, i) in peakGeom" :key="p.name" type="button" class="peak"
              :class="{ active: artistFilter === p.name }"
              :style="{ left: `${(p.x / 1000) * 100}%`, top: `${(p.y / 220) * 100}%`, '--i': i }"
              :aria-label="`${p.name}，${p.count} 首，点击筛选`"
              @mouseenter="hoverPeak = p.name" @mouseleave="hoverPeak = ''"
              @focus="hoverPeak = p.name" @blur="hoverPeak = ''"
              @click="filterArtist(p.name)">
              <span class="peak-dot"></span>
              <span class="peak-name-row">
                <span class="peak-rank" aria-hidden="true">№ {{ String(i + 1).padStart(2, '0') }}</span>
                <span class="peak-label">{{ p.name }}</span>
              </span>
            </button>
            <transition name="tip">
              <div v-if="tipPeak" class="peak-tip" :style="tipStyle" aria-hidden="true">
                <b>{{ tipPeak.name }}</b>
                <span class="tip-data">№ {{ String(tipRank).padStart(2, '0') }} · {{ tipPeak.count }} 首 · 占听单 {{ tipShare }}%</span>
                <span class="tip-action">{{ artistFilter === tipPeak.name ? '点击取消筛选' : '点击筛出全部曲目' }}</span>
              </div>
            </transition>
          </div>
        </section>

        <!-- 常转的唱片 -->
        <section ref="shelfRef" class="panel shelf-panel" :class="{ in: seen.shelf }">
          <span class="sec-ghost" aria-hidden="true">02</span>
          <header class="sec-head">
            <div class="sec-titles">
              <span class="sec-kicker">CRATE DIGGING</span>
              <h2 class="sec-title">常转的唱片</h2>
            </div>
            <p class="sec-note">收藏曲目最多的 {{ shelfAlbums.length }} 张黑胶，都码在这只木箱里。拖动翻箱，点封面只听这一张。</p>
          </header>
          <div class="crate" :class="{ 'is-dragging': crateDrag.dragging }">
            <div class="crate-frame">
              <button type="button" class="crate-nav prev" :disabled="!crateNav.canPrev"
                aria-label="向前翻箱" @click="scrollCrate(-1)">
                <span aria-hidden="true">←</span>
              </button>
              <div ref="crateTrackRef" class="crate-track"
                @pointerdown="onCrateDown" @pointermove="onCrateMove"
                @pointerup="onCrateUp" @pointercancel="onCrateUp"
                @scroll.passive="onCrateScroll">
                <button v-for="(a, i) in shelfAlbums" :key="a.key" type="button" class="sleeve"
                  :class="{ active: albumFilter === a.key }" :style="{ '--i': i }"
                  :aria-label="`专辑 ${a.album}，${a.count} 首，点击筛选`"
                  @mouseenter="hoverSleeve = a.key" @mouseleave="leaveSleeve(a.key)"
                  @focus="hoverSleeve = a.key" @blur="leaveSleeve(a.key)"
                  @click="onSleeveClick(a)">
                  <span class="sleeve-art">
                    <span class="sleeve-disc" aria-hidden="true"></span>
                    <span class="sleeve-cover">
                      <img v-if="a.cover" :src="a.cover" alt="" loading="lazy" draggable="false" />
                      <span v-else class="sleeve-cover-empty">♪</span>
                      <span v-if="a.count > 1" class="sleeve-count">{{ a.count }} 首</span>
                      <span class="sleeve-sheen" aria-hidden="true"></span>
                    </span>
                  </span>
                  <span class="sleeve-meta">
                    <span class="sleeve-no">NO. {{ String(i + 1).padStart(2, '0') }}</span>
                    <b>{{ a.album }}</b>
                    <i>{{ a.artist }}</i>
                  </span>
                </button>
              </div>
              <button type="button" class="crate-nav next" :disabled="!crateNav.canNext"
                aria-label="向后翻箱" @click="scrollCrate(1)">
                <span aria-hidden="true">→</span>
              </button>
            </div>
            <div class="crate-lip" aria-hidden="true"></div>
            <div class="crate-rail" aria-hidden="true"><span :style="{ left: `${crateNav.progress}%` }"></span></div>
            <div class="crate-plate">
              <span :key="shelfFocus ? shelfFocus.key : 'hint'" class="plate-body">
                <template v-if="shelfFocus">
                  <span class="plate-no">NO. {{ String(shelfFocusIndex + 1).padStart(2, '0') }}</span>
                  <b>{{ shelfFocus.album }}</b>
                  <i>{{ shelfFocus.artist }}</i>
                  <span class="plate-count">{{ shelfFocus.count }} 首</span>
                </template>
                <span v-else class="plate-hint">拖动翻箱 · 悬停读封 · 点封面筛出整张专辑</span>
              </span>
              <span class="plate-meta">CRATE · {{ shelfAlbums.length }} 张</span>
            </div>
          </div>
        </section>
        </div>

        <!-- 完整听单 -->
        <section ref="listRef" class="panel list-panel" :class="{ in: seen.list, flash: listFlash }">
          <span class="sec-ghost" aria-hidden="true">03</span>
          <header class="sec-head list-head">
            <div class="sec-titles">
              <span class="sec-kicker">THE PLAYLIST</span>
              <h2 class="sec-title">完整听单</h2>
            </div>
            <div class="list-tools">
              <button v-if="filterLabel" type="button" class="filter-chip" @click="clearFilter">
                {{ filterLabel }}<span class="chip-x">×</span>
              </button>
              <span class="list-count">{{ filteredSongs.length }} 首</span>
            </div>
          </header>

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

          <button v-if="filteredSongs.length > 12" type="button" class="list-more" @click="toggleExpand">
            {{ expanded ? '收起听单' : `展开全部 ${filteredSongs.length} 首` }}
            <span class="more-arrow" :class="{ up: expanded }">↓</span>
          </button>

          <p class="sound-coda">音乐是山脊上流动的风。</p>
        </section>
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
import { Headset, VideoPause, VideoPlay } from '@element-plus/icons-vue'
import { musicLikedSongsApi } from '../../api'
import { playerState, playSong, togglePlay } from '../../stores/musicPlayer'

const songs = ref([])
const loading = ref(true)
const expanded = ref(false)
const listToken = ref(0)
const listFlash = ref(false)
const artistFilter = ref('')
const albumFilter = ref('')
const hoverPeak = ref('')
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

const topArtists = computed(() => {
  const map = new Map()
  for (const s of songs.value) {
    for (const name of splitArtists(s.artists)) {
      const cur = map.get(name) || { name, count: 0 }
      cur.count++
      map.set(name, cur)
    }
  }
  return [...map.values()].sort((a, b) => b.count - a.count).slice(0, 10)
})

const shelfAlbums = computed(() =>
  albumGroups.value.slice().sort((a, b) => b.count - a.count).slice(0, 12)
)
const hoverSleeve = ref('')
const shelfFocus = computed(() => {
  const key = hoverSleeve.value || albumFilter.value
  return shelfAlbums.value.find((a) => a.key === key) || null
})
const shelfFocusIndex = computed(() =>
  shelfFocus.value ? shelfAlbums.value.findIndex((a) => a.key === shelfFocus.value.key) : -1
)

/* ---------- 山脊几何 ---------- */
const peakGeom = computed(() => {
  const list = topArtists.value
  if (!list.length) return []
  const max = Math.max(...list.map((a) => a.count), 1)
  const W = 1000
  const H = 220
  const pad = 44
  return list.map((a, i) => ({
    ...a,
    x: list.length === 1 ? W / 2 : pad + (i * (W - pad * 2)) / (list.length - 1),
    y: 168 - (a.count / max) * 108
  }))
})
const ridgeLine = computed(() => {
  const pts = peakGeom.value
  if (!pts.length) return ''
  const head = `${Math.max(pts[0].x - 26, 10)},196`
  const tail = `${Math.min(pts[pts.length - 1].x + 26, 990)},196`
  return [head, ...pts.map((p) => `${p.x.toFixed(1)},${p.y.toFixed(1)}`), tail].join(' ')
})
const ridgeEcho = (dy) =>
  ridgeLine.value
    .split(' ')
    .map((pair) => {
      const [x, y] = pair.split(',')
      return `${x},${(Number(y) + dy).toFixed(1)}`
    })
    .join(' ')
const ridgeEchoA = computed(() => ridgeEcho(11))
const ridgeEchoB = computed(() => ridgeEcho(22))
const tipPeak = computed(() => peakGeom.value.find((p) => p.name === hoverPeak.value) || null)
const tipStyle = computed(() => {
  const p = tipPeak.value
  if (!p) return {}
  const pct = (p.x / 1000) * 100
  const tipX = pct < 18 ? '-10%' : pct > 82 ? '-90%' : '-50%'
  return { left: `${pct}%`, top: `${(p.y / 220) * 100}%`, '--tip-x': tipX }
})
const tipRank = computed(() => peakGeom.value.findIndex((p) => p.name === hoverPeak.value) + 1)
const tipShare = computed(() => {
  const p = tipPeak.value
  if (!p || !songs.value.length) return 0
  return Math.round((p.count / songs.value.length) * 100)
})

/* 星野：固定散布，各自以不同节奏明灭 */
const ridgeStars = [
  { x: 42, y: 30, r: 1.2, o: 0.42, d: 4.6, delay: 0.2 },
  { x: 96, y: 62, r: 0.9, o: 0.3, d: 5.8, delay: 1.1 },
  { x: 150, y: 24, r: 1.4, o: 0.5, d: 4.2, delay: 2.0 },
  { x: 214, y: 48, r: 0.8, o: 0.32, d: 6.4, delay: 0.6 },
  { x: 268, y: 18, r: 1.1, o: 0.38, d: 5.2, delay: 1.7 },
  { x: 322, y: 66, r: 0.9, o: 0.28, d: 7.0, delay: 2.6 },
  { x: 380, y: 34, r: 1.3, o: 0.44, d: 4.8, delay: 0.9 },
  { x: 436, y: 14, r: 0.8, o: 0.3, d: 6.0, delay: 1.4 },
  { x: 492, y: 54, r: 1.0, o: 0.34, d: 5.5, delay: 2.2 },
  { x: 548, y: 26, r: 1.5, o: 0.5, d: 4.4, delay: 0.4 },
  { x: 604, y: 70, r: 0.8, o: 0.26, d: 6.8, delay: 1.9 },
  { x: 660, y: 40, r: 1.1, o: 0.4, d: 5.0, delay: 2.8 },
  { x: 714, y: 16, r: 0.9, o: 0.3, d: 6.2, delay: 1.2 },
  { x: 770, y: 58, r: 1.0, o: 0.34, d: 5.6, delay: 2.4 },
  { x: 828, y: 30, r: 1.2, o: 0.42, d: 4.9, delay: 0.7 },
  { x: 940, y: 74, r: 0.9, o: 0.28, d: 6.6, delay: 3.0 },
  { x: 72, y: 88, r: 0.8, o: 0.22, d: 7.2, delay: 2.1 },
  { x: 700, y: 92, r: 0.8, o: 0.24, d: 6.9, delay: 0.5 }
]

/* 登顶路线：悬停或选中的那座峰亮起光束，并沿山体画一条之字小径 */
const routePeak = computed(() =>
  peakGeom.value.find((p) => p.name === (hoverPeak.value || artistFilter.value)) || null
)
const routePoints = computed(() => {
  const p = routePeak.value
  if (!p) return ''
  const baseY = 196
  const steps = 7
  const pts = []
  for (let k = 0; k <= steps; k++) {
    const t = k / steps
    const y = baseY - (baseY - p.y) * t
    const wiggle = k === 0 || k === steps ? 0 : (k % 2 ? 8 : -8) * (1 - t * 0.5)
    pts.push(`${(p.x + wiggle).toFixed(1)},${y.toFixed(1)}`)
  }
  return pts.join(' ')
})
const beamPoints = computed(() => {
  const p = routePeak.value
  if (!p) return ''
  const top = p.y + 6
  return `${(p.x - 42).toFixed(1)},196 ${(p.x + 42).toFixed(1)},196 ${(p.x + 12).toFixed(1)},${top.toFixed(1)} ${(p.x - 12).toFixed(1)},${top.toFixed(1)}`
})

/* ---------- 听单筛选 ---------- */
const filteredSongs = computed(() => {
  let list = songs.value
  if (artistFilter.value) {
    list = list.filter((s) => splitArtists(s.artists).includes(artistFilter.value))
  }
  if (albumFilter.value) {
    list = list.filter((s) => albumKeyOf(s) === albumFilter.value)
  }
  return list
})
const visibleSongs = computed(() => (expanded.value ? filteredSongs.value : filteredSongs.value.slice(0, 12)))
const filterLabel = computed(() => {
  if (artistFilter.value) return `歌手 · ${artistFilter.value}`
  if (albumFilter.value) {
    const album = albumGroups.value.find((a) => a.key === albumFilter.value)
    return `专辑 · ${album ? album.album : '已选'}`
  }
  return ''
})

const listRef = ref(null)
const flashList = () => {
  listFlash.value = true
  setTimeout(() => { listFlash.value = false }, 800)
}
const scrollToList = () => {
  listRef.value?.scrollIntoView({ behavior: reduceMotion ? 'auto' : 'smooth', block: 'start' })
}
const filterArtist = (name) => {
  const clearing = artistFilter.value === name
  artistFilter.value = clearing ? '' : name
  albumFilter.value = ''
  expanded.value = true
  listToken.value++
  if (!clearing) {
    flashList()
    scrollToList()
  }
}
const filterAlbum = (album) => {
  const clearing = albumFilter.value === album.key
  albumFilter.value = clearing ? '' : album.key
  artistFilter.value = ''
  expanded.value = true
  listToken.value++
  if (!clearing) {
    flashList()
    scrollToList()
  }
}
const clearFilter = () => {
  artistFilter.value = ''
  albumFilter.value = ''
  expanded.value = false
  listToken.value++
}
const toggleExpand = () => {
  expanded.value = !expanded.value
  listToken.value++
}

/* ---------- 唱片箱：拖动翻箱 ---------- */
const crateTrackRef = ref(null)
const crateDrag = reactive({ active: false, dragging: false, startX: 0, startLeft: 0, suppressClick: false })
const crateNav = reactive({ canPrev: false, canNext: false, progress: 0 })

const updateCrateNav = () => {
  const el = crateTrackRef.value
  if (!el) return
  const max = el.scrollWidth - el.clientWidth
  crateNav.canPrev = el.scrollLeft > 4
  crateNav.canNext = el.scrollLeft < max - 4
  crateNav.progress = max > 0 ? Math.min(100, Math.max(0, (el.scrollLeft / max) * 100)) : 0
}
const onCrateScroll = () => updateCrateNav()
const scrollCrate = (dir) => {
  const el = crateTrackRef.value
  if (!el) return
  el.scrollBy({ left: dir * Math.round(el.clientWidth * 0.72), behavior: reduceMotion ? 'auto' : 'smooth' })
}
const onCrateDown = (event) => {
  if (event.pointerType !== 'mouse' || event.button !== 0) return
  const el = crateTrackRef.value
  crateDrag.active = true
  crateDrag.dragging = false
  crateDrag.startX = event.clientX
  crateDrag.startLeft = el.scrollLeft
}
const onCrateMove = (event) => {
  if (!crateDrag.active) return
  if (!event.buttons) {
    crateDrag.active = false
    crateDrag.dragging = false
    return
  }
  const dx = event.clientX - crateDrag.startX
  if (!crateDrag.dragging) {
    if (Math.abs(dx) < 8) return
    crateDrag.dragging = true
    crateTrackRef.value?.setPointerCapture?.(event.pointerId)
  }
  crateTrackRef.value.scrollLeft = crateDrag.startLeft - dx
}
const onCrateUp = (event) => {
  if (!crateDrag.active) return
  if (crateDrag.dragging) {
    crateDrag.suppressClick = true
    window.setTimeout(() => { crateDrag.suppressClick = false }, 0)
    try { crateTrackRef.value?.releasePointerCapture?.(event.pointerId) } catch { /* 已释放 */ }
  }
  crateDrag.active = false
  crateDrag.dragging = false
  updateCrateNav()
}
const onSleeveClick = (album) => {
  if (crateDrag.suppressClick) return
  filterAlbum(album)
}
const leaveSleeve = (key) => {
  if (hoverSleeve.value === key) hoverSleeve.value = ''
}
const onPageResize = () => updateCrateNav()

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

/* ---------- 章节入场 ---------- */
const seen = reactive({ artists: false, shelf: false, list: false })
const artistRef = ref(null)
const shelfRef = ref(null)
let observer = null

const bindSection = (el, key) => {
  if (!el || !observer) {
    seen[key] = true
    return
  }
  el.dataset.section = key
  observer.observe(el)
}

onMounted(async () => {
  arm.contact = playerState.playing
  if (playerState.playing) wakeSpin()
  window.addEventListener('pointerup', onStageUp)
  window.addEventListener('pointercancel', onStageCancel)
  window.addEventListener('pointerup', onArmUp)
  window.addEventListener('pointercancel', onArmCancel)
  window.addEventListener('resize', onPageResize)
  observer = new IntersectionObserver((entries) => {
    for (const entry of entries) {
      if (!entry.isIntersecting) continue
      seen[entry.target.dataset.section] = true
      observer.unobserve(entry.target)
    }
  }, { rootMargin: '0px 0px -8% 0px', threshold: 0.08 })

  try {
    const data = await musicLikedSongsApi()
    songs.value = Array.isArray(data) ? data : []
  } catch (e) {
    songs.value = []
  } finally {
    loading.value = false
    animateStats()
    await nextTick()
    bindSection(artistRef.value, 'artists')
    bindSection(shelfRef.value, 'shelf')
    bindSection(listRef.value, 'list')
    updateCrateNav()
  }
})
onBeforeUnmount(() => {
  observer?.disconnect()
  window.removeEventListener('pointerup', onStageUp)
  window.removeEventListener('pointercancel', onStageCancel)
  window.removeEventListener('pointerup', onArmUp)
  window.removeEventListener('pointercancel', onArmCancel)
  window.removeEventListener('resize', onPageResize)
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

/* 山脊与唱片箱并排：左宽右窄，窄屏回落为上下叠放 */
.duo {
  display: grid;
  grid-template-columns: minmax(0, 1.26fr) minmax(0, 1fr);
  gap: 24px;
  align-items: stretch;
}

.duo-solo {
  grid-template-columns: minmax(0, 1fr);
}

.duo .ridge-chart {
  margin-top: 14px;
}

.duo .crate-track {
  gap: 20px;
  padding-top: 30px;
}

.duo .crate-track .sleeve {
  flex-basis: 148px;
}

.duo .plate-body b {
  max-width: 190px;
}

.duo .crate-lip,
.duo .crate-rail {
  margin-left: 44px;
  margin-right: 44px;
}

.duo .shelf-panel {
  display: flex;
  flex-direction: column;
}

.duo .shelf-panel .crate {
  margin-top: auto;
}

.sec-ghost {
  position: absolute;
  top: -14px;
  right: 16px;
  z-index: -1;
  font-family: var(--xq-serif);
  font-style: italic;
  font-size: 148px;
  font-weight: 700;
  line-height: 1;
  letter-spacing: -0.05em;
  color: color-mix(in srgb, var(--xq-ink) 6%, transparent);
  pointer-events: none;
  user-select: none;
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

/* ---------- 声音的山脊 ---------- */
.ridge-chart {
  position: relative;
  height: 260px;
  margin-top: 18px;
}

.ridge-axis {
  position: absolute;
  right: 2px;
  top: -2px;
  z-index: 2;
  font-family: var(--xq-mono);
  font-size: 9px;
  letter-spacing: 0.26em;
  color: var(--xq-ink-faint);
}

.ridge-svg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  overflow: visible;
}

/* 星野、月与谷间雾 */
.ridge-star {
  fill: var(--xq-ink);
  animation: ridge-twinkle var(--tw, 5s) ease-in-out var(--td, 0s) infinite alternate;
}

@keyframes ridge-twinkle {
  from {
    opacity: calc(var(--o, 0.35) * 0.15);
  }

  to {
    opacity: var(--o, 0.35);
  }
}

.ridge-moon,
.ridge-moon-halo {
  opacity: 0;
  transition: opacity 1.4s ease 0.7s;
}

.ridge-moon {
  fill: color-mix(in srgb, var(--xq-ink) 20%, transparent);
  stroke: color-mix(in srgb, var(--xq-ink) 30%, transparent);
  stroke-width: 0.8;
  vector-effect: non-scaling-stroke;
}

.ridge-moon-halo {
  fill: url(#xqMoonHalo);
}

.ridge-panel.in .ridge-moon,
.ridge-panel.in .ridge-moon-halo {
  opacity: 1;
}

.ridge-far {
  opacity: 0;
  transition: opacity 1.5s ease 0.35s;
}

.ridge-far.far-a {
  fill: color-mix(in srgb, var(--xq-ink) 4%, transparent);
}

.ridge-far.far-b {
  fill: color-mix(in srgb, var(--xq-primary) 7%, transparent);
  transition-delay: 0.5s;
}

.ridge-panel.in .ridge-far {
  opacity: 1;
}

.ridge-mist {
  position: absolute;
  z-index: 0;
  bottom: 8px;
  height: 34px;
  pointer-events: none;
  background: radial-gradient(closest-side, color-mix(in srgb, var(--xq-ink) 7%, transparent), transparent 72%);
  filter: blur(8px);
  opacity: 0;
  transition: opacity 1.6s ease 0.6s;
}

.ridge-mist.mist-a {
  left: -6%;
  width: 62%;
  animation: mist-a 26s ease-in-out infinite alternate;
}

.ridge-mist.mist-b {
  right: -5%;
  bottom: 42px;
  width: 48%;
  animation: mist-b 34s ease-in-out infinite alternate;
}

.ridge-panel.in .ridge-mist {
  opacity: 0.6;
}

@keyframes mist-a {
  from {
    transform: translateX(-4%);
  }

  to {
    transform: translateX(9%);
  }
}

@keyframes mist-b {
  from {
    transform: translateX(5%);
  }

  to {
    transform: translateX(-8%);
  }
}

/* 山体的淡彩与等高线回声 */
.ridge-wash {
  fill: color-mix(in srgb, var(--xq-amber) 8%, transparent);
  opacity: 0;
  transition: opacity 1.2s ease 0.25s;
}

.ridge-panel.in .ridge-wash {
  opacity: 1;
}

.ridge-echo {
  fill: none;
  stroke: color-mix(in srgb, var(--xq-primary) 45%, transparent);
  stroke-width: 1;
  stroke-dasharray: 1 6;
  stroke-linecap: round;
  vector-effect: non-scaling-stroke;
  opacity: 0;
  transition: opacity 1s ease 0.5s;
}

.ridge-echo-far {
  stroke: color-mix(in srgb, var(--xq-ink-faint) 60%, transparent);
  transition-delay: 0.7s;
}

.ridge-panel.in .ridge-echo {
  opacity: 0.5;
}

.ridge-panel.in .ridge-echo-far {
  opacity: 0.32;
}

.ridge-base {
  stroke: var(--xq-line);
  stroke-dasharray: 2 5;
  stroke-width: 1;
  vector-effect: non-scaling-stroke;
}

.ridge-line {
  fill: none;
  stroke: var(--xq-amber);
  stroke-width: 1.6;
  stroke-linecap: round;
  stroke-linejoin: round;
  opacity: 0.85;
  vector-effect: non-scaling-stroke;
  stroke-dasharray: 100;
  stroke-dashoffset: 100;
}

.ridge-panel.in .ridge-line {
  animation: ridge-path-draw 1.3s 0.1s cubic-bezier(0.4, 0, 0.2, 1) forwards;
}

@keyframes ridge-path-draw {
  to {
    stroke-dashoffset: 0;
  }
}

/* 悬停光束与登顶小径 */
.ridge-beam {
  fill: url(#xqBeamGrad);
  animation: beam-in 0.45s ease forwards;
}

@keyframes beam-in {
  from {
    opacity: 0;
  }

  to {
    opacity: 1;
  }
}

.ridge-route {
  fill: none;
  stroke: color-mix(in srgb, var(--xq-amber) 80%, transparent);
  stroke-width: 1.2;
  stroke-linecap: round;
  stroke-linejoin: round;
  vector-effect: non-scaling-stroke;
  stroke-dasharray: 100;
  stroke-dashoffset: 100;
  animation: route-draw 0.65s cubic-bezier(0.4, 0, 0.2, 1) 0.05s forwards;
}

@keyframes route-draw {
  to {
    stroke-dashoffset: 0;
  }
}

.peak {
  position: absolute;
  transform: translate(-50%, -50%);
  width: 30px;
  height: 30px;
  padding: 0;
  border: none;
  background: none;
  cursor: pointer;
  color: var(--xq-ink-muted);
  -webkit-tap-highlight-color: transparent;
}

.peak-dot {
  position: absolute;
  left: 50%;
  top: 50%;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--xq-primary);
  box-shadow: 0 0 0 3px var(--xq-sheet), 0 0 0 4px var(--xq-line);
  transform: translate(-50%, -50%);
  transition: transform 0.25s cubic-bezier(0.34, 1.56, 0.64, 1), background 0.25s, box-shadow 0.25s;
}

/* 峰顶小旗：悬停或选中时升起一支琥珀旗 */
.peak-dot::before {
  content: '';
  position: absolute;
  left: 7px;
  top: -6px;
  width: 0;
  height: 0;
  border-left: 7px solid var(--xq-amber);
  border-top: 3.5px solid transparent;
  border-bottom: 3.5px solid transparent;
  opacity: 0;
  transform: translateX(-2px);
  transition: opacity 0.25s ease, transform 0.25s ease;
}

.peak:hover .peak-dot::before,
.peak.active .peak-dot::before,
.peak:focus-visible .peak-dot::before {
  opacity: 0.95;
  transform: none;
}

.peak:hover .peak-dot,
.peak:focus-visible .peak-dot {
  transform: translate(-50%, -50%) scale(1.5);
  background: var(--xq-amber);
  box-shadow: 0 0 0 3px var(--xq-sheet), 0 0 0 4px var(--xq-amber), 0 6px 18px -4px rgba(169, 72, 10, 0.5);
}

.peak.active .peak-dot {
  background: var(--xq-amber);
  box-shadow: 0 0 0 3px var(--xq-sheet), 0 0 0 4px var(--xq-amber);
}

/* 峰名：竖排贴在峰点旁，窄栏里也不互相压字 */
.peak-name-row {
  position: absolute;
  left: 50%;
  top: calc(50% + 5px);
  transform: translateX(-50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  width: 46px;
  pointer-events: none;
}

.peak-rank {
  font-family: var(--xq-mono);
  font-size: 7.5px;
  letter-spacing: 0.06em;
  color: var(--xq-ink-faint);
  opacity: 0.8;
  transition: color 0.2s, opacity 0.2s;
}

.peak:hover .peak-rank,
.peak.active .peak-rank {
  color: var(--xq-amber);
  opacity: 1;
}

.peak-label {
  max-width: 46px;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  font-family: var(--xq-serif);
  font-size: 11px;
  letter-spacing: 0.01em;
  line-height: 1.25;
  transition: color 0.2s;
}

.peak:hover .peak-label,
.peak.active .peak-label {
  color: var(--xq-ink);
  font-weight: 600;
}

.ridge-panel.in .peak {
  animation: peak-pop 0.5s calc(0.18s + var(--i) * 0.06s) cubic-bezier(0.34, 1.56, 0.64, 1) backwards;
}

@keyframes peak-pop {
  from {
    opacity: 0;
    transform: translate(-50%, -50%) scale(0.4);
  }

  to {
    opacity: 1;
    transform: translate(-50%, -50%) scale(1);
  }
}

.peak-tip {
  position: absolute;
  transform: translate(var(--tip-x, -50%), calc(-100% - 22px)) rotate(-0.7deg);
  padding: 10px 13px;
  border: 1px solid var(--xq-line-strong);
  border-radius: 2px;
  background: var(--xq-sheet);
  box-shadow: 0 22px 44px -26px rgba(14, 22, 17, 0.55), 0 1px 0 rgba(255, 255, 255, 0.35) inset;
  display: flex;
  flex-direction: column;
  gap: 3px;
  pointer-events: none;
  white-space: nowrap;
  z-index: 3;
}

.peak-tip b {
  font-family: var(--xq-serif);
  font-size: 13.5px;
  color: var(--xq-ink);
}

.peak-tip span {
  font-size: 10.5px;
  letter-spacing: 0.1em;
  color: var(--xq-ink-muted);
}

.peak-tip .tip-data {
  font-family: var(--xq-mono);
  font-size: 9.5px;
  letter-spacing: 0.12em;
}

.peak-tip::before {
  content: '';
  display: block;
  width: 18px;
  height: 2px;
  margin-bottom: 2px;
  background: var(--xq-amber);
}

.tip-enter-active,
.tip-leave-active {
  transition: opacity 0.18s ease, transform 0.18s ease;
}

.tip-enter-from,
.tip-leave-to {
  opacity: 0;
  transform: translate(var(--tip-x, -50%), calc(-100% - 16px)) rotate(-0.7deg);
}

/* ---------- 唱片箱 ---------- */
.crate {
  position: relative;
  margin-top: 2px;
}

.crate-frame {
  display: flex;
  align-items: center;
  gap: 14px;
}

.crate-nav {
  flex: none;
  display: grid;
  place-items: center;
  width: 34px;
  height: 34px;
  padding: 0;
  border: 1px solid var(--xq-line-strong);
  border-radius: 50%;
  background: var(--xq-sheet);
  color: var(--xq-ink-muted);
  font-size: 14px;
  line-height: 1;
  cursor: pointer;
  box-shadow: 0 8px 18px -14px rgba(14, 22, 17, 0.6);
  transition: color 0.2s, border-color 0.2s, transform 0.2s, opacity 0.2s;
}

.crate-nav:hover:not(:disabled) {
  color: var(--xq-amber);
  border-color: var(--xq-amber);
  transform: translateY(-1px);
}

.crate-nav:disabled {
  opacity: 0.32;
  cursor: default;
}

.crate-track {
  flex: 1 1 auto;
  min-width: 0;
  display: flex;
  align-items: flex-end;
  gap: 26px;
  padding: 32px 10px 8px;
  overflow-x: auto;
  overflow-y: hidden;
  scrollbar-width: none;
  cursor: grab;
  user-select: none;
  -webkit-user-select: none;
}

.crate-track::-webkit-scrollbar {
  display: none;
}

.crate.is-dragging .crate-track {
  cursor: grabbing;
}

/* 箱沿：一道木条包住唱片底部，像真从箱里抽碟 */
.crate-lip {
  position: relative;
  z-index: 3;
  height: 16px;
  margin: -20px 48px 0;
  border-radius: 2px;
  background:
    repeating-linear-gradient(90deg, transparent 0 26px, rgba(14, 22, 17, 0.05) 26px 27px),
    linear-gradient(180deg,
      color-mix(in srgb, var(--xq-amber) 16%, var(--xq-sheet)),
      color-mix(in srgb, var(--xq-amber) 24%, var(--xq-sheet)) 45%,
      color-mix(in srgb, var(--xq-ink) 16%, var(--xq-sheet)));
  box-shadow: 0 1px 0 rgba(255, 253, 247, 0.22) inset, 0 10px 20px -12px rgba(14, 22, 17, 0.55);
  pointer-events: none;
}

.crate-rail {
  position: relative;
  height: 1px;
  margin: 14px 48px 0;
  background: var(--xq-line);
}

.crate-rail span {
  position: absolute;
  top: -2.5px;
  width: 46px;
  height: 6px;
  border-radius: 999px;
  background: var(--xq-amber);
  transform: translateX(-50%);
  transition: left 0.18s ease;
}

.crate-plate {
  display: flex;
  align-items: baseline;
  gap: 14px;
  margin-top: 12px;
  padding: 0 2px;
  min-height: 24px;
}

.plate-body {
  display: inline-flex;
  align-items: baseline;
  gap: 12px;
  min-width: 0;
  animation: plate-in 0.26s ease;
}

@keyframes plate-in {
  from {
    transform: translateY(5px);
  }

  to {
    transform: none;
  }
}

.plate-no {
  flex: none;
  font-family: var(--xq-mono);
  font-size: 9px;
  letter-spacing: 0.26em;
  color: var(--xq-amber);
  white-space: nowrap;
}

.plate-body b {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  max-width: 320px;
  font-family: var(--xq-serif);
  font-size: 15.5px;
  font-weight: 600;
  color: var(--xq-ink);
}

.plate-body i {
  font-style: normal;
  font-size: 10.5px;
  letter-spacing: 0.08em;
  color: var(--xq-ink-muted);
  white-space: nowrap;
}

.plate-count {
  font-family: var(--xq-mono);
  font-size: 9px;
  letter-spacing: 0.16em;
  color: var(--xq-ink-faint);
  white-space: nowrap;
}

.plate-hint {
  font-family: var(--xq-serif);
  font-style: italic;
  font-size: 12px;
  letter-spacing: 0.1em;
  color: var(--xq-ink-muted);
  opacity: 0.85;
}

.plate-meta {
  margin-left: auto;
  font-family: var(--xq-mono);
  font-size: 8.5px;
  letter-spacing: 0.22em;
  color: var(--xq-ink-faint);
  white-space: nowrap;
}

.sleeve {
  --mat: 10px;
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 0;
  padding: 0;
  border: none;
  background: none;
  text-align: left;
  cursor: pointer;
  -webkit-tap-highlight-color: transparent;
}

.crate-track .sleeve {
  flex: 0 0 172px;
}

.crate-track .sleeve-meta {
  display: none;
}

.sleeve-art {
  position: relative;
  display: block;
  aspect-ratio: 1;
  padding: var(--mat);
  background: linear-gradient(150deg,
      color-mix(in srgb, var(--xq-paper) 64%, var(--xq-sheet)),
      var(--xq-sheet) 58%);
  border: 1px solid var(--xq-line);
  box-shadow: 0 22px 40px -34px rgba(14, 22, 17, 0.8);
  transform: rotate(var(--hang, 0deg));
  transition: transform 0.5s cubic-bezier(0.22, 0.61, 0.36, 1), box-shadow 0.35s ease, border-color 0.3s ease;
}

.sleeve:nth-child(3n + 1) .sleeve-art {
  --hang: -0.55deg;
}

.sleeve:nth-child(3n + 2) .sleeve-art {
  --hang: 0.4deg;
}

.sleeve-art::before {
  content: '';
  position: absolute;
  inset: -30px -24px -26px;
  z-index: 0;
  background: radial-gradient(closest-side at 50% 48%, rgba(200, 139, 74, 0.22), transparent 72%);
  opacity: 0;
  transition: opacity 0.45s ease;
  pointer-events: none;
}

.sleeve-disc {
  position: absolute;
  inset: var(--mat);
  border-radius: 50%;
  background:
    radial-gradient(circle at 36% 30%, rgba(255, 253, 247, 0.12), transparent 30%),
    radial-gradient(circle at 50% 50%, #b9812f 0 13%, #1a140f 13.5% 16%, transparent 16.5%),
    repeating-radial-gradient(circle at 50% 50%, #0e0b09 0 1.5px, #1a1511 1.5px 3px);
  box-shadow: 0 12px 26px -16px rgba(0, 0, 0, 0.7);
  transform: translateX(13%) rotate(22deg);
  transition: transform 0.7s cubic-bezier(0.22, 0.61, 0.36, 1);
}

.sleeve-cover {
  position: absolute;
  inset: var(--mat);
  z-index: 1;
  border-radius: 3px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(160deg, #223229, #101a13);
  box-shadow: 0 16px 30px -22px rgba(14, 22, 17, 0.7), 0 0 0 1px var(--xq-line-strong);
  transform: rotate(0deg);
  transition: transform 0.55s cubic-bezier(0.22, 0.61, 0.36, 1), box-shadow 0.3s;
}

.sleeve-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.sleeve-cover-empty {
  color: rgba(245, 241, 230, 0.35);
  font-size: 28px;
}

.sleeve-sheen {
  position: absolute;
  inset: 0;
  background: linear-gradient(115deg, transparent 32%, rgba(255, 253, 247, 0.24) 46%, transparent 60%);
  transform: translateX(-130%);
  transition: transform 0.9s cubic-bezier(0.22, 0.61, 0.36, 1);
  pointer-events: none;
}

.sleeve-count {
  position: absolute;
  top: 7px;
  right: 7px;
  padding: 2px 7px;
  border-radius: 2px;
  background: rgba(11, 20, 16, 0.66);
  border: 1px solid rgba(255, 253, 247, 0.32);
  backdrop-filter: blur(4px);
  font-family: var(--xq-mono);
  font-size: 9px;
  letter-spacing: 0.08em;
  color: #f5f1e6;
  transform: rotate(3deg);
  box-shadow: 0 4px 10px -6px rgba(0, 0, 0, 0.6);
}

.sleeve:hover .sleeve-art,
.sleeve.active .sleeve-art {
  transform: rotate(-1deg) translateY(-14px);
  border-color: color-mix(in srgb, var(--xq-amber) 55%, var(--xq-line));
  box-shadow: 0 40px 60px -40px rgba(14, 22, 17, 0.92);
}

.sleeve:hover .sleeve-art::before,
.sleeve.active .sleeve-art::before {
  opacity: 1;
}

.sleeve:hover .sleeve-disc,
.sleeve.active .sleeve-disc {
  transform: translateX(46%) rotate(172deg);
}

.sleeve:hover .sleeve-cover,
.sleeve.active .sleeve-cover {
  transform: translateX(-8%) rotate(-3.2deg);
  box-shadow: 0 26px 44px -24px rgba(14, 22, 17, 0.72), 0 0 0 1px var(--xq-amber);
}

.sleeve:hover .sleeve-sheen,
.sleeve.active .sleeve-sheen {
  transform: translateX(130%);
}

.sleeve:hover,
.sleeve.active {
  z-index: 4;
}

.sleeve-meta {
  display: flex;
  flex-direction: column;
  gap: 3px;
  padding: 11px 2px 0;
  border-top: 1px solid var(--xq-line);
  transition: border-color 0.3s ease;
}

.sleeve-no {
  font-family: var(--xq-mono);
  font-size: 8.5px;
  letter-spacing: 0.3em;
  color: var(--xq-ink-faint);
  transition: color 0.3s ease;
}

.sleeve-meta b {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  font-family: var(--xq-serif);
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.01em;
  color: var(--xq-ink);
}

.sleeve-meta i {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  font-style: normal;
  font-size: 10px;
  letter-spacing: 0.1em;
  color: var(--xq-ink-muted);
}

.sleeve:hover .sleeve-meta,
.sleeve.active .sleeve-meta {
  border-top-color: color-mix(in srgb, var(--xq-amber) 60%, var(--xq-line));
}

.sleeve:hover .sleeve-no,
.sleeve.active .sleeve-no {
  color: var(--xq-amber);
}

.sleeve.active .sleeve-meta b {
  color: var(--xq-amber);
}

.shelf-panel.in .sleeve {
  animation: sleeve-in 0.55s calc(var(--i) * 0.045s) cubic-bezier(0.22, 0.61, 0.36, 1) backwards;
}

@keyframes sleeve-in {
  from {
    opacity: 0;
    transform: translateY(18px) rotate(-1.4deg);
  }

  to {
    opacity: 1;
    transform: none;
  }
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

  .duo {
    grid-template-columns: minmax(0, 1fr);
    gap: 46px;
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

  .crate-track {
    gap: 22px;
    padding-top: 28px;
  }

  .crate-track .sleeve {
    flex-basis: 150px;
  }

  .plate-body b {
    max-width: 220px;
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

  .ridge-chart {
    height: 210px;
    margin-top: 18px;
  }

  .peak-label,
  .peak-rank {
    display: none;
  }

  .peak {
    width: 36px;
    height: 36px;
  }
}

@media (max-width: 640px) {
  .sound-body {
    gap: 28px;
    padding-top: 28px;
  }

  .duo {
    gap: 28px;
  }

  .panel {
    padding: 20px 16px 18px;
    border-radius: 3px;
  }

  .sec-ghost {
    display: none;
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

  .crate-frame {
    display: block;
  }

  .crate-nav,
  .crate-lip,
  .crate-rail,
  .crate-plate {
    display: none;
  }

  .crate-track {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 24px 16px;
    padding: 8px 2px 0;
    overflow: visible;
    cursor: default;
  }

  .crate-track .sleeve {
    flex: none;
    width: auto;
  }

  .crate-track .sleeve-meta {
    display: flex;
  }

  .sleeve {
    --mat: 8px;
  }

  .sleeve-art {
    margin-right: 8px;
  }

  .sleeve-meta {
    margin-right: 8px;
    padding-top: 9px;
  }

  .sleeve-meta b {
    font-size: 13.5px;
  }

  .sleeve-meta i {
    font-size: 9px;
    letter-spacing: 0.06em;
  }

  .sleeve-no {
    font-size: 8px;
    letter-spacing: 0.24em;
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
  .ridge-panel.in .ridge-line,
  .ridge-panel.in .peak,
  .ridge-star,
  .ridge-mist,
  .ridge-beam,
  .ridge-route,
  .plate-body,
  .shelf-panel.in .sleeve,
  .track-list > .track-row,
  .track-eq i {
    animation: none !important;
  }

  .bar-ridge path,
  .bar-stroke path,
  .ridge-line,
  .ridge-route {
    stroke-dashoffset: 0;
  }

  .arm-bar,
  .arm-head,
  .arm-swing,
  .arm-figure,
  .vinyl-tilt,
  .vinyl,
  .vinyl-cue,
  .ridge-wash,
  .ridge-echo,
  .ridge-moon,
  .ridge-moon-halo,
  .ridge-far,
  .crate-nav,
  .crate-rail span,
  .sleeve-art,
  .sleeve-art::before,
  .sleeve-disc,
  .sleeve-cover,
  .sleeve-sheen,
  .sleeve-meta,
  .sleeve-no,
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
