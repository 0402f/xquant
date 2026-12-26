<template>
  <div class="music-grid">
    <!-- 左：登录 / 账号 -->
    <section class="music-card login-card">
      <template v-if="!account">
        <header class="card-head">
          <h3 class="card-title">扫码登录</h3>
          <p class="card-sub">使用网易云音乐 App 扫码，登录后即可同步「我喜欢的音乐」</p>
        </header>

        <div class="qr-frame" :class="`is-${qr.status}`">
          <img v-if="qr.image" :src="qr.image" class="qr-img" alt="网易云登录二维码" />
          <div v-else class="qr-placeholder">
            <span class="qr-spinner" aria-hidden="true"></span>
          </div>
          <div v-if="qr.status === 'scanned'" class="qr-mask">已扫码<br />请在手机上确认</div>
          <div v-else-if="qr.status === 'expired'" class="qr-mask">二维码已过期<br />正在刷新…</div>
        </div>

        <div class="qr-status">
          <span class="status-dot" :class="`is-${qr.status}`" aria-hidden="true"></span>
          <span class="status-text">{{ qrStatusText }}</span>
          <el-button link type="primary" size="small" @click="startQr">刷新二维码</el-button>
        </div>

        <p class="qr-hint">登录凭证仅保存在本站数据库，仅用于读取喜欢列表，可随时退出。</p>
      </template>

      <template v-else>
        <header class="card-head">
          <h3 class="card-title">网易云账号</h3>
          <p class="card-sub">已登录，喜欢列表来自你本人的网易云账号</p>
        </header>

        <div class="profile-row">
          <el-avatar :size="58" :src="account.avatarUrl" class="profile-avatar">
            {{ account.nickname?.[0] || 'N' }}
          </el-avatar>
          <div class="profile-meta">
            <div class="profile-name">
              {{ account.nickname }}
              <span v-if="isVip" class="vip-badge">VIP</span>
            </div>
            <div class="profile-uid">UID {{ account.userId }}</div>
          </div>
        </div>

        <div class="stat-grid">
          <div class="stat">
            <span class="stat-num">{{ (account.likedTotal || 0).toLocaleString() }}</span>
            <span class="stat-label">缓存歌曲</span>
          </div>
          <div class="stat">
            <span class="stat-num is-time">{{ lastSyncText }}</span>
            <span class="stat-label">上次同步</span>
          </div>
        </div>

        <div class="account-actions">
          <el-button type="primary" :loading="syncing" @click="sync()">同步喜欢列表</el-button>
          <el-button plain type="danger" @click="logout">退出登录</el-button>
        </div>
      </template>
    </section>

    <!-- 右：喜欢列表 -->
    <section class="music-card list-card">
      <header class="list-head">
        <div class="list-title">
          <h3 class="card-title">我喜欢的音乐<span v-if="total > 0" class="title-count">共 {{ total.toLocaleString() }} 首</span></h3>
        </div>
        <div class="list-tools">
          <el-button plain :disabled="!songs.length" @click="playAll">
            <el-icon class="play-all-icon"><VideoPlay /></el-icon>播放全部
          </el-button>
          <el-input v-model="query.keyword" placeholder="搜索歌曲 / 歌手 / 专辑" clearable style="width: 220px"
            @keyup.enter="reload" @clear="reload" />
          <el-button @click="reload">查询</el-button>
        </div>
      </header>

      <div v-if="frontSong" class="front-bar">
        <span class="front-kicker">ON AIR · 前台开播</span>
        <span class="front-song">
          <span class="front-name">{{ frontSong.name }}</span>
          <em>{{ frontSong.artists }}</em>
        </span>
        <el-button link size="small" class="front-clear" @click="toggleFront(frontSong)">撤下</el-button>
      </div>

      <el-table class="stack" :data="songs" v-loading="loading" stripe :row-class-name="rowClassName">
        <el-table-column label="#" width="56">
          <template #default="{ $index }">
            <span class="row-index">{{ (query.page - 1) * query.size + $index + 1 }}</span>
          </template>
        </el-table-column>
        <el-table-column class-name="main-cell" label="歌曲" min-width="250">
          <template #default="{ row }">
            <div class="song-cell">
              <div class="song-cover-wrap" :class="{ 'is-active': isCurrent(row) }">
                <img class="song-cover" :src="row.coverUrl" alt="" loading="lazy" />
                <button class="cover-play" type="button"
                  :title="isCurrent(row) && playerState.playing ? '暂停' : '播放'" @click="playRow(row)">
                  <el-icon>
                    <VideoPause v-if="isCurrent(row) && playerState.playing" />
                    <VideoPlay v-else />
                  </el-icon>
                </button>
              </div>
              <div class="song-meta">
                <div class="song-name" :title="row.name">{{ row.name }}</div>
                <div class="song-artist" :title="row.artists">{{ row.artists }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="album" label="专辑" min-width="160" show-overflow-tooltip />
        <el-table-column label="时长" width="86" align="right">
          <template #default="{ row }">{{ formatDuration(row.duration) }}</template>
        </el-table-column>
        <el-table-column label="权限" width="86" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.fee === 1" type="warning" size="small" effect="plain">VIP</el-tag>
            <span v-else class="free-label">免费</span>
          </template>
        </el-table-column>
        <el-table-column class-name="state" label="前台" width="70" align="center">
          <template #default="{ row }">
            <el-tooltip :content="isFront(row) ? '撤下前台播放' : '设为前台播放'" placement="top" :show-after="240">
              <button type="button" class="front-star" :aria-label="isFront(row) ? '撤下前台播放' : '设为前台播放'" :class="{ 'is-front': isFront(row) }"
                @click="toggleFront(row)">
                <el-icon>
                  <StarFilled v-if="isFront(row)" />
                  <Star v-else />
                </el-icon>
              </button>
            </el-tooltip>
          </template>
        </el-table-column>
        <template #empty>
          <div class="list-empty">
            <p>{{ account ? '还没有同步过喜欢列表' : '登录网易云账号后，即可同步「我喜欢的音乐」' }}</p>
            <el-button v-if="account" type="primary" plain size="small" :loading="syncing" @click="sync()">
              立即同步
            </el-button>
          </div>
        </template>
      </el-table>

      <div class="pager">
        <el-pagination background layout="total, prev, pager, next" :total="total" :page-size="query.size"
          :current-page="query.page" @current-change="changePage" />
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Star, StarFilled, VideoPause, VideoPlay } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import {
  adminMusicAccountApi,
  adminMusicClearFrontSongApi,
  adminMusicFrontSongApi,
  adminMusicLogoutApi,
  adminMusicPollQrApi,
  adminMusicSetFrontSongApi,
  adminMusicSongsApi,
  adminMusicStartQrApi,
  adminMusicSyncApi
} from '../../api'
import { playerState, playSong, togglePlay } from '../../stores/musicPlayer'

const account = ref(null)
const songs = ref([])
const total = ref(0)
const loading = ref(false)
const syncing = ref(false)
const frontSong = ref(null)
const query = reactive({ page: 1, size: 10, keyword: '' })

const qr = reactive({ key: '', image: '', status: 'loading' })
let pollTimer = null
let refreshTimer = null

const qrStatusText = computed(() => ({
  loading: '正在生成登录二维码…',
  waiting: '请使用网易云音乐 App 扫码登录',
  scanned: '已扫码，请在手机上确认',
  expired: '二维码已过期，正在自动刷新…',
  error: '二维码获取失败，请点击刷新重试'
}[qr.status]))

const isVip = computed(() => (account.value?.vipType || 0) > 0)
const lastSyncText = computed(() => (account.value?.syncedAt
  ? dayjs(account.value.syncedAt).format('MM-DD HH:mm')
  : '尚未同步'))

const formatDuration = (ms) => {
  const seconds = Math.round((ms || 0) / 1000)
  return `${Math.floor(seconds / 60)}:${String(seconds % 60).padStart(2, '0')}`
}

const isCurrent = (row) => playerState.song?.songId === row.songId

const rowClassName = ({ row }) => (isCurrent(row) ? 'is-playing-row' : '')

const playRow = (row) => {
  if (isCurrent(row)) {
    togglePlay()
    return
  }
  playSong(row, songs.value)
}

const playAll = () => {
  if (songs.value.length) playSong(songs.value[0], songs.value)
}

const isFront = (row) => frontSong.value?.songId === row.songId

const loadFront = async () => {
  try {
    frontSong.value = await adminMusicFrontSongApi()
  } catch (e) {
    frontSong.value = null
  }
}

const toggleFront = async (row) => {
  if (isFront(row)) {
    await adminMusicClearFrontSongApi()
    frontSong.value = null
    ElMessage.success('已撤下前台开播曲目')
  } else {
    frontSong.value = await adminMusicSetFrontSongApi(row.songId)
    ElMessage.success(`「${row.name}」已设为前台开播曲目`)
  }
}

const stopPolling = () => {
  if (pollTimer) {
    clearTimeout(pollTimer)
    pollTimer = null
  }
}

const stopRefresh = () => {
  if (refreshTimer) {
    clearTimeout(refreshTimer)
    refreshTimer = null
  }
}

const loadSongs = async () => {
  loading.value = true
  try {
    const data = await adminMusicSongsApi({
      page: query.page,
      size: query.size,
      keyword: query.keyword || undefined
    })
    songs.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const reload = () => {
  query.page = 1
  loadSongs()
}

const changePage = (page) => {
  query.page = page
  loadSongs()
}

const loadAccount = async () => {
  try {
    const data = await adminMusicAccountApi()
    account.value = data.loggedIn ? data : null
  } catch (e) {
    account.value = null
  }
}

const sync = async (fromLogin = false) => {
  if (!account.value || syncing.value) return
  syncing.value = true
  try {
    const data = await adminMusicSyncApi()
    ElMessage.success(fromLogin
      ? `登录成功，已同步 ${data.total} 首喜欢的音乐`
      : `同步完成，共 ${data.total} 首`)
    await loadAccount()
    await loadSongs()
    await loadFront()
  } finally {
    syncing.value = false
  }
}

const logout = async () => {
  try {
    await ElMessageBox.confirm('退出后将清除保存在本站的网易云登录凭证，已缓存的喜欢列表仍会保留。',
      '退出网易云登录', { type: 'warning', confirmButtonText: '退出登录', cancelButtonText: '取消' })
  } catch (e) {
    return
  }
  await adminMusicLogoutApi()
  account.value = null
  ElMessage.success('已退出网易云登录')
  startQr()
}

const poll = async () => {
  if (!qr.key) return
  try {
    const data = await adminMusicPollQrApi(qr.key)
    if (data.code === 803) {
      stopPolling()
      account.value = data.account
      await sync(true)
      return
    }
    if (data.code === 802) {
      qr.status = 'scanned'
    } else if (data.code === 800) {
      qr.status = 'expired'
      stopPolling()
      refreshTimer = setTimeout(startQr, 1500)
      return
    } else {
      qr.status = 'waiting'
    }
    pollTimer = setTimeout(poll, 2000)
  } catch (e) {
    stopPolling()
    qr.status = 'error'
  }
}

const startQr = async () => {
  stopPolling()
  stopRefresh()
  qr.key = ''
  qr.image = ''
  qr.status = 'loading'
  try {
    const data = await adminMusicStartQrApi()
    qr.key = data.key
    qr.image = data.qrImage
    qr.status = 'waiting'
    pollTimer = setTimeout(poll, 2000)
  } catch (e) {
    qr.status = 'error'
  }
}

onMounted(async () => {
  await loadAccount()
  if (account.value) {
    loadSongs()
    loadFront()
  } else {
    startQr()
  }
})

onBeforeUnmount(() => {
  stopPolling()
  stopRefresh()
})
</script>

<style scoped>
.music-grid {
  display: grid;
  grid-template-columns: 308px minmax(0, 1fr);
  gap: 18px;
  align-items: start;
}

.music-card {
  background: var(--xq-sheet);
  border: 1px solid var(--xq-line);
  border-radius: 12px;
  padding: 18px 20px;
}

/* ---------- 卡片头部（与设置页同款报头） ---------- */
.card-head {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding-bottom: 14px;
  border-bottom: 1px dashed var(--xq-line);
}

.card-kicker {
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.22em;
  color: var(--xq-amber);
}

.card-title {
  margin: 0;
  font-family: var(--xq-serif);
  font-size: 18px;
  font-weight: 700;
  color: var(--xq-ink);
}

.card-sub {
  margin: 0;
  font-size: 12px;
  line-height: 1.6;
  color: var(--xq-ink-muted);
}

/* ---------- 二维码 ---------- */
.qr-frame {
  position: relative;
  width: 216px;
  margin: 22px auto 14px;
  padding: 10px;
  background: #fffdf7;
  border: 1px solid var(--xq-line-strong);
  border-radius: 10px;
  box-shadow: 0 10px 24px rgba(20, 42, 30, 0.1);
}

.qr-frame::before,
.qr-frame::after {
  content: '';
  position: absolute;
  width: 14px;
  height: 14px;
  border-color: var(--xq-primary);
  border-style: solid;
  opacity: 0.55;
}

.qr-frame::before {
  top: -1px;
  left: -1px;
  border-width: 2px 0 0 2px;
  border-radius: 10px 0 0 0;
}

.qr-frame::after {
  right: -1px;
  bottom: -1px;
  border-width: 0 2px 2px 0;
  border-radius: 0 0 10px 0;
}

.qr-img {
  display: block;
  width: 100%;
  border-radius: 6px;
}

.qr-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  aspect-ratio: 1;
  background: var(--xq-paper);
  border-radius: 6px;
}

.qr-spinner {
  width: 26px;
  height: 26px;
  border: 2px solid var(--xq-line-strong);
  border-top-color: var(--xq-primary);
  border-radius: 50%;
  animation: qr-spin 0.9s linear infinite;
}

@keyframes qr-spin {
  to {
    transform: rotate(360deg);
  }
}

.qr-mask {
  position: absolute;
  inset: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
  border-radius: 6px;
  background: rgba(14, 35, 23, 0.72);
  color: var(--xq-sheet);
  font-size: 13px;
  letter-spacing: 0.08em;
  line-height: 1.7;
  backdrop-filter: blur(2px);
}

.qr-status {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  min-height: 26px;
}

.status-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--xq-line-strong);
}

.status-dot.is-waiting {
  background: var(--xq-primary);
  box-shadow: 0 0 0 0 rgba(20, 83, 45, 0.4);
  animation: dot-pulse 1.8s ease-out infinite;
}

.status-dot.is-scanned {
  background: var(--xq-amber);
  animation: dot-pulse-amber 1.4s ease-out infinite;
}

.status-dot.is-expired,
.status-dot.is-error {
  background: #b4533d;
}

@keyframes dot-pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(20, 83, 45, 0.35);
  }
  70% {
    box-shadow: 0 0 0 7px rgba(20, 83, 45, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(20, 83, 45, 0);
  }
}

@keyframes dot-pulse-amber {
  0% {
    box-shadow: 0 0 0 0 rgba(169, 72, 10, 0.32);
  }
  70% {
    box-shadow: 0 0 0 7px rgba(169, 72, 10, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(169, 72, 10, 0);
  }
}

.status-text {
  font-size: 12.5px;
  color: var(--xq-ink-soft);
}

.qr-hint {
  margin: 16px 0 2px;
  font-size: 11.5px;
  line-height: 1.7;
  color: var(--xq-ink-muted);
  text-align: center;
}

/* ---------- 账号资料 ---------- */
.profile-row {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-top: 18px;
}

.profile-avatar {
  flex: none;
  border: 2px solid var(--xq-sheet);
  box-shadow: 0 0 0 1px var(--xq-line-strong);
  background: var(--xq-primary);
  color: var(--xq-sheet);
  font-family: var(--xq-serif);
}

.profile-name {
  display: flex;
  align-items: center;
  gap: 8px;
  font-family: var(--xq-serif);
  font-size: 17px;
  font-weight: 700;
  color: var(--xq-ink);
  word-break: break-all;
}

.vip-badge {
  flex: none;
  padding: 1px 7px;
  border-radius: 4px;
  background: linear-gradient(120deg, #8f4a08, #b46a1c);
  color: #ffe9c7;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.14em;
}

.profile-uid {
  margin-top: 3px;
  font-size: 11.5px;
  letter-spacing: 0.06em;
  color: var(--xq-ink-muted);
}

.stat-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  margin-top: 18px;
  border: 1px solid var(--xq-line);
  border-radius: 10px;
  background: var(--xq-paper);
  overflow: hidden;
}

.stat {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 14px 16px;
}

.stat + .stat {
  border-left: 1px dashed var(--xq-line-strong);
}

.stat-num {
  font-family: var(--xq-serif);
  font-size: 26px;
  font-weight: 700;
  line-height: 1.1;
  color: var(--xq-primary);
}

.stat-num.is-time {
  font-size: 15px;
  padding-top: 7px;
  color: var(--xq-ink-soft);
}

.stat-label {
  font-size: 11px;
  letter-spacing: 0.14em;
  color: var(--xq-ink-muted);
}

.account-actions {
  display: flex;
  gap: 10px;
  margin-top: 18px;
}

.account-actions .el-button {
  flex: 1;
}

/* ---------- 列表 ---------- */
.list-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 14px;
  flex-wrap: wrap;
  margin-bottom: 14px;
}

.list-title {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.title-count {
  margin-left: 10px;
  font-family: var(--xq-sans);
  font-size: 12px;
  font-weight: 500;
  color: var(--xq-ink-muted);
}

.list-tools {
  display: flex;
  gap: 10px;
}

/* ---------- 前台开播指定 ---------- */
.front-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
  padding: 8px 14px;
  border: 1px solid rgba(176, 118, 44, 0.28);
  border-radius: 10px;
  background: linear-gradient(120deg, rgba(176, 118, 44, 0.09), rgba(20, 83, 45, 0.05));
}

.front-kicker {
  flex: none;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.18em;
  color: var(--xq-amber);
}

.front-song {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: baseline;
  gap: 8px;
  overflow: hidden;
  font-size: 13px;
  font-weight: 600;
  color: var(--xq-ink);
}

.front-name {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.front-song em {
  font-style: normal;
  font-size: 12px;
  font-weight: 400;
  color: var(--xq-ink-muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.front-clear {
  flex: none;
  color: var(--xq-ink-muted);
}

.front-star {
  display: inline-flex;
  padding: 3px;
  border: none;
  background: none;
  cursor: pointer;
  font-size: 16px;
  color: var(--xq-line-strong);
  transition: color 0.18s, transform 0.18s;
}

.front-star:hover {
  color: var(--xq-amber);
  transform: scale(1.12);
}

.front-star.is-front {
  color: var(--xq-amber);
}

.row-index {
  font-family: var(--xq-mono);
  font-size: 12px;
  color: var(--xq-ink-muted);
}

.song-cell {
  display: flex;
  align-items: center;
  gap: 11px;
  min-width: 0;
}

.song-cover-wrap {
  position: relative;
  flex: none;
  width: 38px;
  height: 38px;
}

.cover-play {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  border: none;
  border-radius: 6px;
  background: rgba(10, 23, 16, 0.55);
  color: #fffdf7;
  font-size: 16px;
  cursor: pointer;
  opacity: 0;
  transition: opacity 0.18s ease;
}

.song-cover-wrap:hover .cover-play,
.song-cover-wrap.is-active .cover-play {
  opacity: 1;
}

.play-all-icon {
  margin-right: 5px;
}

.music-grid :deep(.el-table__row.is-playing-row > td.el-table__cell) {
  background: rgba(20, 83, 45, 0.08) !important;
}

.music-grid :deep(.el-table__row.is-playing-row .song-name) {
  color: var(--xq-primary);
}

.song-cover {
  flex: none;
  width: 38px;
  height: 38px;
  border-radius: 6px;
  object-fit: cover;
  border: 1px solid var(--xq-line);
  background: var(--xq-paper);
}

.song-meta {
  min-width: 0;
}

.song-name {
  font-size: 13.5px;
  font-weight: 600;
  color: var(--xq-ink);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.song-artist {
  margin-top: 2px;
  font-size: 12px;
  color: var(--xq-ink-muted);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.free-label {
  font-size: 12px;
  color: var(--xq-ink-muted);
}

.list-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 26px 0;
  color: var(--xq-ink-muted);
  font-size: 13px;
}

.list-empty p {
  margin: 0;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

@media (max-width: 1050px) {
  .music-grid {
    grid-template-columns: 1fr;
  }

  .login-card {
    max-width: none;
  }
}
.login-card { background: linear-gradient(155deg, #fdfdff 35%, #edf3ff); }
.profile-row { padding: 14px; background: #eff4ff; border-radius: 14px; }
.song-cover-wrap { transition: transform .2s; }
.song-cover-wrap:hover { transform: scale(1.08); }
@media (max-width: 620px) {
  .song-cover-wrap .cover-play { opacity: 1; }
  .list-tools, .account-actions { flex-wrap: wrap; }
  .list-tools :deep(.el-input) { max-width: 100%; }
  .music-card .pager { overflow: auto; justify-content: safe center; }
}
</style>
