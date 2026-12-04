<template>
  <div class="gallery-page">
    <!-- 走廊漫步 -->
    <div v-if="mode === 'walk'" ref="scrollRef" class="walk-space">
      <div class="walk-stage">
        <div class="walk-fog" aria-hidden="true"></div>
        <header class="walk-head xq-container">
          <p class="walk-kicker">RIDGE · PRINT GALLERY</p>
          <h1 class="walk-title">画廊漫步</h1>
          <p class="walk-sub">向前滚动 · 画框从两侧经过 · 点击画作查看详情</p>
        </header>

        <div class="walk-world">
          <button
            v-for="f in frames"
            :key="f.art.id"
            v-show="f.visible"
            type="button"
            class="art-frame"
            :style="frameStyle(f)"
            @click="openArt(f.art)"
          >
            <span class="frame-wood">
              <span class="frame-mat">
                <img :src="f.art.img" :alt="f.art.title" draggable="false" />
              </span>
            </span>
            <span class="frame-tag">{{ f.art.title }}</span>
          </button>
        </div>

        <div class="walk-progress" aria-hidden="true">
          <i :style="{ transform: `scaleX(${progress})` }"></i>
        </div>
        <p class="walk-scroll-hint" :style="{ opacity: progress > 0.04 ? 0 : 1 }">继续下滑 ↓</p>
      </div>
    </div>

    <!-- 列表模式 -->
    <div v-else class="list-view">
      <header class="list-head xq-container">
        <p class="walk-kicker">RIDGE · PRINT GALLERY</p>
        <h1 class="list-title">全部作品</h1>
        <p class="walk-sub">{{ artworks.length }} 幅 · 点击查看纸张、尺寸与画框</p>
      </header>
      <div class="list-grid xq-container">
        <button v-for="art in artworks" :key="art.id" type="button" class="list-card" @click="openArt(art)">
          <span class="list-frame">
            <img :src="art.img" :alt="art.title" loading="lazy" />
          </span>
          <span class="list-meta">
            <span class="list-name">{{ art.title }}</span>
            <span class="list-price">¥{{ art.price }} 起</span>
          </span>
        </button>
      </div>
    </div>

    <!-- 悬浮操作 -->
    <div class="gallery-tools">
      <div class="mode-switch">
        <button type="button" :class="{ active: mode === 'walk' }" @click="switchMode('walk')">漫步</button>
        <button type="button" :class="{ active: mode === 'list' }" @click="switchMode('list')">列表</button>
      </div>
      <button type="button" class="bag-btn" :aria-label="`购物袋，${cart.length} 件`" @click="bagOpen = true">
        <svg viewBox="0 0 24 24" width="17" height="17" fill="none" stroke="currentColor" stroke-width="1.7"
          stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
          <path d="M6 8h12l-1 12H7L6 8Z" />
          <path d="M9 8V6a3 3 0 0 1 6 0v2" />
        </svg>
        <em v-if="cart.length">{{ cart.length }}</em>
      </button>
    </div>
  </div>

  <!-- 作品详情 -->
  <Teleport to="body">
    <Transition name="art-fade">
      <div v-if="current" class="art-overlay" @click.self="closeArt">
        <div class="art-panel">
          <button type="button" class="art-close" aria-label="关闭" @click="closeArt">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.8"
              stroke-linecap="round" aria-hidden="true">
              <path d="M6 6l12 12M18 6L6 18" />
            </svg>
          </button>

          <div class="art-preview">
            <div
              class="pv-frame"
              :class="[`is-${FRAMES[sel.frame].id}`, `is-size-${SIZES[sel.size].id}`]"
            >
              <span class="pv-mat">
                <img :src="current.img" :alt="current.title" />
              </span>
            </div>
          </div>

          <div class="art-config">
            <p class="art-kicker">RIDGE ORIGINAL · 限量版画</p>
            <h2 class="art-name">{{ current.title }}</h2>
            <p class="art-desc">{{ current.desc }}</p>

            <div class="opt-group">
              <p class="opt-label">纸张</p>
              <div class="opt-row">
                <button v-for="(p, i) in PAPERS" :key="p.id" type="button" class="opt-chip"
                  :class="{ active: sel.paper === i }" @click="sel.paper = i">
                  <span>{{ p.name }}</span>
                  <em>{{ p.desc }}</em>
                </button>
              </div>
            </div>

            <div class="opt-group">
              <p class="opt-label">尺寸</p>
              <div class="opt-row">
                <button v-for="(s, i) in SIZES" :key="s.id" type="button" class="opt-chip"
                  :class="{ active: sel.size === i }" @click="sel.size = i">
                  <span>{{ s.name }}</span>
                  <em>+¥{{ s.delta }}</em>
                </button>
              </div>
            </div>

            <div class="opt-group">
              <p class="opt-label">画框</p>
              <div class="opt-row">
                <button v-for="(f, i) in FRAMES" :key="f.id" type="button" class="opt-chip"
                  :class="{ active: sel.frame === i }" @click="sel.frame = i">
                  <span>{{ f.name }}</span>
                  <em>+¥{{ f.delta }}</em>
                </button>
              </div>
            </div>

            <div class="art-buy">
              <p class="art-price"><small>¥</small>{{ price }}</p>
              <button type="button" class="buy-btn" @click="addToBag">加入购物袋</button>
            </div>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>

  <!-- 购物袋 -->
  <Teleport to="body">
    <Transition name="art-fade">
      <div v-if="bagOpen" class="art-overlay" @click.self="bagOpen = false">
        <aside class="bag-drawer">
          <header class="bag-head">
            <h3>购物袋 <span v-if="cart.length">（{{ cart.length }}）</span></h3>
            <button type="button" class="art-close is-inline" aria-label="关闭" @click="bagOpen = false">
              <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.8"
                stroke-linecap="round" aria-hidden="true">
                <path d="M6 6l12 12M18 6L6 18" />
              </svg>
            </button>
          </header>

          <div v-if="!cart.length" class="bag-empty">
            <p>购物袋还是空的</p>
            <span>去画廊里挑一幅喜欢的作品吧</span>
          </div>
          <ul v-else class="bag-list">
            <li v-for="item in cart" :key="item.key" class="bag-item">
              <img :src="item.img" :alt="item.title" />
              <div class="bag-info">
                <p class="bag-name">{{ item.title }}</p>
                <p class="bag-opts">{{ item.opts }}</p>
                <p class="bag-price">¥{{ item.price }}</p>
              </div>
              <button type="button" class="bag-remove" @click="removeItem(item.key)">移除</button>
            </li>
          </ul>

          <footer class="bag-foot">
            <div class="bag-total"><span>合计</span><strong>¥{{ totalPrice }}</strong></div>
            <button type="button" class="buy-btn" :disabled="!cart.length" @click="checkout">去结算</button>
            <p class="bag-note">演示版本 · 暂未接入支付</p>
          </footer>
        </aside>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'

const PAPERS = [
  { id: 'fine', name: '艺术微喷', desc: '230g 无酸纸', delta: 0 },
  { id: 'matte', name: '哑光收藏纸', desc: '310g 棉浆纸', delta: 60 },
  { id: 'velvet', name: '绒面艺术纸', desc: '260g 天鹅绒', delta: 120 }
]
const SIZES = [
  { id: 's', name: '30 × 40 cm', delta: 0 },
  { id: 'm', name: '50 × 70 cm', delta: 160 },
  { id: 'l', name: '70 × 100 cm', delta: 360 }
]
const FRAMES = [
  { id: 'none', name: '无框', delta: 0 },
  { id: 'oak', name: '原木框', delta: 120 },
  { id: 'black', name: '黑木框', delta: 120 },
  { id: 'metal', name: '细金框', delta: 180 }
]

const PALETTES = [
  { sky1: '#0e2018', sky2: '#27412f', sun: '#e8c48c', m1: '#3d5a47', m2: '#22382c', m3: '#0c1712' },
  { sky1: '#101c2c', sky2: '#2c4a63', sun: '#e6d5a8', m1: '#44627a', m2: '#263f52', m3: '#0b1520' },
  { sky1: '#241a12', sky2: '#5a3b22', sun: '#f0c987', m1: '#6b4a2e', m2: '#43301f', m3: '#16100a' },
  { sky1: '#1a1420', sky2: '#453055', sun: '#e9c9a0', m1: '#59406b', m2: '#38294a', m3: '#120d18' },
  { sky1: '#0f1d1f', sky2: '#1f4a4e', sun: '#dfc089', m1: '#2f6367', m2: '#1c4145', m3: '#081416' },
  { sky1: '#20140f', sky2: '#54251c', sun: '#f2b87e', m1: '#6e352a', m2: '#472019', m3: '#150c09' },
  { sky1: '#14201b', sky2: '#33524a', sun: '#e8d3a4', m1: '#4a6e63', m2: '#2c453e', m3: '#0d1814' },
  { sky1: '#181818', sky2: '#3c3c3c', sun: '#d9c9a8', m1: '#555555', m2: '#363636', m3: '#101010' },
  { sky1: '#101724', sky2: '#223147', sun: '#e6c089', m1: '#334a66', m2: '#1f3145', m3: '#0a1119' }
]

function artSvg(seed, pal) {
  const w = 600
  const h = 780
  let s = seed * 97 + 13
  const rnd = () => {
    s = (s * 9301 + 49297) % 233280
    return s / 233280
  }
  const ridge = (y0, amp, n) => {
    let d = `M0 ${h} L0 ${y0}`
    for (let i = 1; i <= n; i++) {
      const x = Math.round((w / n) * i)
      const y = Math.round(y0 - amp * (0.25 + rnd() * 0.75) * (i % 2 ? 1 : 0.45))
      d += ` L${x} ${y}`
    }
    return `${d} L${w} ${h} Z`
  }
  return `<svg xmlns="http://www.w3.org/2000/svg" width="${w}" height="${h}" viewBox="0 0 ${w} ${h}">` +
    `<defs><linearGradient id="g" x1="0" y1="0" x2="0" y2="1">` +
    `<stop offset="0" stop-color="${pal.sky1}"/><stop offset="1" stop-color="${pal.sky2}"/>` +
    `</linearGradient><radialGradient id="v" cx="0.5" cy="0.42" r="0.9">` +
    `<stop offset="0.55" stop-color="rgba(0,0,0,0)"/><stop offset="1" stop-color="rgba(0,0,0,0.38)"/>` +
    `</radialGradient></defs>` +
    `<rect width="${w}" height="${h}" fill="url(#g)"/>` +
    `<circle cx="${Math.round(90 + rnd() * 380)}" cy="${Math.round(110 + rnd() * 130)}" r="${Math.round(48 + rnd() * 36)}" fill="${pal.sun}" opacity="0.82"/>` +
    `<path d="${ridge(h * 0.52, 150, 7)}" fill="${pal.m1}" opacity="0.85"/>` +
    `<path d="${ridge(h * 0.66, 120, 9)}" fill="${pal.m2}" opacity="0.92"/>` +
    `<path d="${ridge(h * 0.8, 80, 11)}" fill="${pal.m3}"/>` +
    `<rect width="${w}" height="${h}" fill="url(#v)"/></svg>`
}

const TITLES = [
  ['山脊晨曦', '清晨第一束光翻过垭口，群峰像被唤醒的脊背。'],
  ['雾中松林', '雾把松针磨成细密的笔触，只在风经过时露出墨色。'],
  ['苔原阶地', '苔藓顺着等高线生长，山把时间叠成了台阶。'],
  ['暮色垭口', '最后一抹琥珀色停在垭口的刀刃上。'],
  ['溪谷回声', '水声在谷底折返，悬成一条看不见的线。'],
  ['雪线之上', '雪线是一条沉默的分界，上方只有风的声音。'],
  ['风的形状', '看不见风，只能看见它练习过的山形。'],
  ['岩层纪事', '每一层岩石，都是大地写给自己的编年史。'],
  ['归途灯火', '山脚亮起第一盏灯时，山脊就成了归途的标尺。']
]

const artworks = TITLES.map(([title, desc], i) => ({
  id: `ridge-${i + 1}`,
  title,
  desc,
  img: `data:image/svg+xml,${encodeURIComponent(artSvg(i + 3, PALETTES[i]))}`,
  price: 199 + (i % 5) * 30 + (i > 5 ? 40 : 0),
  w: 250 + (i % 3) * 30,
  h: Math.round((250 + (i % 3) * 30) * (i % 3 === 2 ? 1 : 1.3))
}))

const mode = ref('walk')
const progress = ref(0)
const scrollRef = ref(null)
const frames = computed(() => {
  const p = progress.value
  return artworks.map((art, i) => {
    const side = i % 2 === 0 ? -1 : 1
    const z = -3200 - i * 1400 + p * 17400
    const x = side * (880 + (i % 3) * 230)
    const y = ((i % 3) - 1) * 150 + 20
    const rotY = side * -17
    const visible = z > -4600 && z < 720
    let opacity = 1
    if (z < -3800) opacity = Math.max(0, (z + 4600) / 800)
    else if (z > 350) opacity = Math.max(0, 1 - (z - 350) / 370)
    return { art, z, x, y, rotY, visible, opacity }
  })
})
const frameStyle = (f) => ({
  width: `${f.art.w}px`,
  height: `${f.art.h}px`,
  transform: `translate(-50%, -50%) translate3d(${f.x}px, ${f.y}px, ${f.z}px) rotateY(${f.rotY}deg)`,
  opacity: f.opacity,
  pointerEvents: f.opacity > 0.5 ? 'auto' : 'none'
})

let rafPending = false
const onScroll = () => {
  if (rafPending) return
  rafPending = true
  requestAnimationFrame(() => {
    rafPending = false
    const wrap = scrollRef.value
    if (!wrap) return
    const stageH = window.innerHeight - 64
    const total = wrap.offsetHeight - stageH
    if (total <= 0) return
    const top = wrap.getBoundingClientRect().top
    progress.value = Math.min(1, Math.max(0, -top / total))
  })
}

const current = ref(null)
const sel = reactive({ paper: 0, size: 1, frame: 1 })
const price = computed(() => {
  if (!current.value) return 0
  return current.value.price + PAPERS[sel.paper].delta + SIZES[sel.size].delta + FRAMES[sel.frame].delta
})
const openArt = (art) => {
  current.value = art
  sel.paper = 0
  sel.size = 1
  sel.frame = 1
}
const closeArt = () => {
  current.value = null
}

const cart = ref([])
const bagOpen = ref(false)
let cartSeq = 0
const addToBag = () => {
  const art = current.value
  if (!art) return
  cart.value.push({
    key: `cart-${++cartSeq}`,
    title: art.title,
    img: art.img,
    opts: `${PAPERS[sel.paper].name} · ${SIZES[sel.size].name} · ${FRAMES[sel.frame].name}`,
    price: price.value
  })
  ElMessage.success('已加入购物袋')
  current.value = null
  bagOpen.value = true
}
const removeItem = (key) => {
  cart.value = cart.value.filter((item) => item.key !== key)
}
const totalPrice = computed(() => cart.value.reduce((sum, item) => sum + item.price, 0))
const checkout = () => {
  if (!cart.value.length) return
  ElMessage('演示版本：结算功能尚未接入')
}

const switchMode = (next) => {
  if (mode.value === next) return
  mode.value = next
  progress.value = 0
  window.scrollTo({ top: 0 })
}

const onKeydown = (e) => {
  if (e.key !== 'Escape') return
  if (current.value) current.value = null
  else if (bagOpen.value) bagOpen.value = false
}

onMounted(() => {
  const narrow = window.matchMedia?.('(max-width: 768px)').matches
  const reduceMotion = window.matchMedia?.('(prefers-reduced-motion: reduce)').matches
  if (narrow || reduceMotion) mode.value = 'list'
  window.addEventListener('scroll', onScroll, { passive: true })
  window.addEventListener('resize', onScroll, { passive: true })
  window.addEventListener('keydown', onKeydown)
  onScroll()
})

onBeforeUnmount(() => {
  window.removeEventListener('scroll', onScroll)
  window.removeEventListener('resize', onScroll)
  window.removeEventListener('keydown', onKeydown)
})
</script>

<style scoped>
.gallery-page {
  background: #0b1410;
  min-height: calc(100vh - 64px);
}

/* ---------- 走廊 ---------- */
.walk-space {
  height: 520vh;
}

.walk-stage {
  position: sticky;
  top: 64px;
  height: calc(100vh - 64px);
  overflow: hidden;
  background:
    radial-gradient(1200px 500px at 50% -10%, rgba(28, 62, 44, 0.55), transparent 65%),
    linear-gradient(180deg, #0a130e 0%, #0b1410 55%, #070d09 100%);
}

.walk-fog {
  position: absolute;
  inset: auto 0 0;
  height: 34%;
  background: linear-gradient(180deg, transparent, rgba(6, 11, 8, 0.9));
  pointer-events: none;
}

.walk-head {
  position: absolute;
  top: 34px;
  left: 50%;
  transform: translateX(-50%);
  width: 100%;
  z-index: 5;
  text-align: center;
  color: rgba(245, 241, 230, 0.82);
  pointer-events: none;
}

.walk-kicker {
  margin: 0;
  font-size: 11.5px;
  letter-spacing: 0.34em;
  color: var(--xq-amber);
}

.walk-title {
  margin: 14px 0 10px;
  font-family: var(--xq-serif);
  font-size: clamp(30px, 4.4vw, 46px);
  letter-spacing: 0.14em;
  color: #fffdf7;
}

.walk-sub {
  margin: 0;
  font-size: 12.5px;
  letter-spacing: 0.18em;
  color: rgba(245, 241, 230, 0.45);
}

.walk-world {
  position: absolute;
  inset: 0;
  perspective: 1150px;
  perspective-origin: 50% 46%;
}

.art-frame {
  position: absolute;
  left: 50%;
  top: 46%;
  padding: 0;
  border: none;
  background: none;
  cursor: pointer;
  transform-style: preserve-3d;
  will-change: transform, opacity;
}

.frame-wood {
  display: flex;
  width: 100%;
  height: 100%;
  padding: 14px;
  background: linear-gradient(145deg, #7d5b36, #4c3720 55%, #6a4c2c);
  box-shadow:
    inset 0 0 0 2px rgba(255, 235, 200, 0.14),
    0 30px 60px rgba(0, 0, 0, 0.55);
  transition: box-shadow 0.25s;
}

.frame-mat {
  display: flex;
  flex: 1;
  padding: 12px;
  background: #efeadf;
  box-shadow: inset 0 0 0 1px rgba(0, 0, 0, 0.18);
}

.frame-mat img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.art-frame:hover .frame-wood {
  box-shadow:
    inset 0 0 0 2px rgba(255, 235, 200, 0.3),
    0 30px 70px rgba(217, 160, 91, 0.28);
}

.frame-tag {
  position: absolute;
  left: 50%;
  top: calc(100% + 16px);
  transform: translateX(-50%);
  padding: 3px 10px;
  font-size: 11px;
  letter-spacing: 0.22em;
  color: rgba(245, 241, 230, 0.62);
  border: 1px solid rgba(245, 241, 230, 0.16);
  background: rgba(11, 20, 16, 0.55);
  white-space: nowrap;
  opacity: 0;
  transition: opacity 0.2s;
}

.art-frame:hover .frame-tag {
  opacity: 1;
}

.walk-progress {
  position: absolute;
  left: 10%;
  right: 10%;
  bottom: 30px;
  height: 1px;
  background: rgba(245, 241, 230, 0.12);
  z-index: 5;
}

.walk-progress i {
  display: block;
  height: 100%;
  background: var(--xq-amber);
  transform-origin: left center;
  transition: transform 0.1s linear;
}

.walk-scroll-hint {
  position: absolute;
  left: 50%;
  bottom: 46px;
  transform: translateX(-50%);
  margin: 0;
  font-size: 11.5px;
  letter-spacing: 0.3em;
  color: rgba(245, 241, 230, 0.4);
  transition: opacity 0.4s;
  z-index: 5;
  pointer-events: none;
}

/* ---------- 列表 ---------- */
.list-view {
  padding: 56px 0 72px;
  background:
    radial-gradient(900px 420px at 50% -10%, rgba(28, 62, 44, 0.45), transparent 65%),
    #0b1410;
  min-height: calc(100vh - 64px);
}

.list-head {
  color: rgba(245, 241, 230, 0.82);
}

.list-title {
  margin: 14px 0 10px;
  font-family: var(--xq-serif);
  font-size: clamp(30px, 4vw, 44px);
  letter-spacing: 0.12em;
  color: #fffdf7;
}

.list-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 34px 30px;
  margin-top: 44px;
}

.list-card {
  display: block;
  padding: 0;
  border: none;
  background: none;
  cursor: pointer;
  text-align: left;
}

.list-frame {
  display: block;
  padding: 10px;
  background: linear-gradient(145deg, #7d5b36, #4c3720 55%, #6a4c2c);
  box-shadow: 0 18px 40px rgba(0, 0, 0, 0.45);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.list-frame img {
  display: block;
  width: 100%;
  aspect-ratio: 10 / 13;
  object-fit: cover;
}

.list-card:hover .list-frame {
  transform: translateY(-6px);
  box-shadow: 0 26px 50px rgba(217, 160, 91, 0.22);
}

.list-meta {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  margin-top: 14px;
}

.list-name {
  font-family: var(--xq-serif);
  font-size: 17px;
  letter-spacing: 0.08em;
  color: #f2efe4;
}

.list-price {
  font-size: 12.5px;
  color: rgba(230, 192, 137, 0.85);
  white-space: nowrap;
}

/* ---------- 悬浮操作 ---------- */
.gallery-tools {
  position: fixed;
  right: max(20px, calc((100vw - 1440px) / 2 + 20px));
  top: 84px;
  z-index: 30;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10px;
}

.mode-switch {
  display: flex;
  padding: 3px;
  border-radius: 999px;
  border: 1px solid rgba(245, 241, 230, 0.18);
  background: rgba(11, 20, 16, 0.72);
  backdrop-filter: blur(8px);
}

.mode-switch button {
  padding: 7px 16px;
  border: none;
  border-radius: 999px;
  background: none;
  font-size: 12.5px;
  letter-spacing: 0.14em;
  color: rgba(245, 241, 230, 0.55);
  cursor: pointer;
  transition: background 0.2s, color 0.2s;
}

.mode-switch button.active {
  background: var(--xq-amber);
  color: #14231a;
  font-weight: 600;
}

.bag-btn {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 42px;
  height: 42px;
  border-radius: 50%;
  border: 1px solid rgba(245, 241, 230, 0.22);
  background: rgba(11, 20, 16, 0.72);
  backdrop-filter: blur(8px);
  color: rgba(245, 241, 230, 0.85);
  cursor: pointer;
  transition: border-color 0.2s, color 0.2s;
}

.bag-btn:hover {
  color: var(--xq-amber);
  border-color: var(--xq-amber);
}

.bag-btn em {
  position: absolute;
  top: -4px;
  right: -4px;
  min-width: 17px;
  height: 17px;
  padding: 0 4px;
  border-radius: 999px;
  background: var(--xq-amber);
  color: #14231a;
  font-size: 10.5px;
  font-style: normal;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* ---------- 详情弹层 ---------- */
.art-overlay {
  position: fixed;
  inset: 0;
  z-index: 95;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 28px;
  background: rgba(5, 10, 7, 0.72);
  backdrop-filter: blur(6px);
}

.art-panel {
  position: relative;
  display: grid;
  grid-template-columns: minmax(0, 1.05fr) minmax(0, 1fr);
  width: min(1060px, 100%);
  max-height: calc(100vh - 56px);
  border: 1px solid rgba(217, 160, 91, 0.28);
  background: linear-gradient(165deg, #0f2518 0%, #0a1710 100%);
  box-shadow: 0 40px 100px rgba(0, 0, 0, 0.6);
  overflow: hidden;
}

.art-close {
  position: absolute;
  top: 14px;
  right: 14px;
  z-index: 3;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border: 1px solid rgba(245, 241, 230, 0.22);
  border-radius: 50%;
  background: rgba(11, 20, 16, 0.5);
  color: rgba(245, 241, 230, 0.75);
  cursor: pointer;
  transition: color 0.2s, border-color 0.2s;
}

.art-close:hover {
  color: #fffdf7;
  border-color: rgba(245, 241, 230, 0.5);
}

.art-close.is-inline {
  position: static;
}

.art-preview {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 46px 40px;
  background:
    radial-gradient(500px 380px at 50% 40%, rgba(34, 74, 52, 0.4), transparent 70%),
    #0a130e;
}

.pv-frame {
  width: 66%;
  max-width: 360px;
  transition: width 0.3s ease;
  box-shadow: 0 26px 60px rgba(0, 0, 0, 0.55);
}

.pv-frame.is-size-s {
  width: 48%;
}

.pv-frame.is-size-m {
  width: 64%;
}

.pv-frame.is-size-l {
  width: 80%;
}

.pv-mat {
  display: block;
  padding: 10%;
  background: #efeadf;
}

.pv-mat img {
  display: block;
  width: 100%;
  aspect-ratio: 10 / 13;
  object-fit: cover;
}

.pv-frame.is-none {
  border: none;
  background: none;
  box-shadow: 0 18px 44px rgba(0, 0, 0, 0.5);
}

.pv-frame.is-none .pv-mat {
  padding: 6px;
}

.pv-frame.is-oak {
  border: 12px solid #a97847;
  background: #a97847;
  outline: 1px solid rgba(0, 0, 0, 0.35);
  outline-offset: -14px;
}

.pv-frame.is-black {
  border: 12px solid #23211f;
  background: #23211f;
  outline: 1px solid rgba(255, 255, 255, 0.1);
  outline-offset: -14px;
}

.pv-frame.is-metal {
  border: 5px solid #c7ad78;
  background: #c7ad78;
}

.art-config {
  display: flex;
  flex-direction: column;
  gap: 20px;
  padding: 42px 40px 36px;
  overflow-y: auto;
}

.art-kicker {
  margin: 0;
  font-size: 10.5px;
  font-weight: 700;
  letter-spacing: 0.3em;
  color: var(--xq-amber);
}

.art-name {
  margin: -8px 0 0;
  font-family: var(--xq-serif);
  font-size: 28px;
  letter-spacing: 0.1em;
  color: #fffdf7;
}

.art-desc {
  margin: -8px 0 0;
  font-size: 13px;
  line-height: 1.8;
  color: rgba(245, 241, 230, 0.55);
}

.opt-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.opt-label {
  margin: 0;
  font-size: 12px;
  letter-spacing: 0.2em;
  color: rgba(245, 241, 230, 0.5);
}

.opt-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.opt-chip {
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: 8px 14px;
  border: 1px solid rgba(245, 241, 230, 0.18);
  border-radius: 6px;
  background: rgba(255, 253, 247, 0.03);
  color: rgba(245, 241, 230, 0.78);
  text-align: left;
  cursor: pointer;
  transition: border-color 0.18s, background 0.18s, color 0.18s;
}

.opt-chip span {
  font-size: 13px;
}

.opt-chip em {
  font-style: normal;
  font-size: 11px;
  color: rgba(245, 241, 230, 0.38);
}

.opt-chip:hover {
  border-color: rgba(217, 160, 91, 0.5);
}

.opt-chip.active {
  border-color: var(--xq-amber);
  background: rgba(217, 160, 91, 0.12);
  color: #f0c489;
}

.opt-chip.active em {
  color: rgba(240, 196, 137, 0.7);
}

.art-buy {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  margin-top: 6px;
  padding-top: 20px;
  border-top: 1px dashed rgba(245, 241, 230, 0.14);
}

.art-price {
  margin: 0;
  font-family: var(--xq-serif);
  font-size: 34px;
  font-weight: 700;
  color: #f0c489;
}

.art-price small {
  font-size: 17px;
  margin-right: 3px;
}

.buy-btn {
  padding: 12px 30px;
  border: none;
  border-radius: 4px;
  background: linear-gradient(135deg, #e0b072, #c28a3e);
  color: #14231a;
  font-size: 14px;
  font-weight: 600;
  letter-spacing: 0.16em;
  cursor: pointer;
  transition: filter 0.2s, opacity 0.2s;
}

.buy-btn:hover {
  filter: brightness(1.08);
}

.buy-btn:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

/* ---------- 购物袋 ---------- */
.bag-drawer {
  display: flex;
  flex-direction: column;
  width: 430px;
  max-width: 92vw;
  height: 100%;
  margin-left: auto;
  background: linear-gradient(165deg, #0f2518 0%, #0a1710 100%);
  border-left: 1px solid rgba(217, 160, 91, 0.25);
  box-shadow: -18px 0 50px rgba(0, 0, 0, 0.45);
}

.art-overlay:has(.bag-drawer) {
  justify-content: flex-end;
  align-items: stretch;
  padding: 0;
}

.bag-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 22px 24px 16px;
  border-bottom: 1px dashed rgba(245, 241, 230, 0.14);
}

.bag-head h3 {
  margin: 0;
  font-family: var(--xq-serif);
  font-size: 19px;
  letter-spacing: 0.1em;
  color: #fffdf7;
}

.bag-empty {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: rgba(245, 241, 230, 0.5);
}

.bag-empty p {
  margin: 0;
  font-size: 15px;
}

.bag-empty span {
  font-size: 12.5px;
  color: rgba(245, 241, 230, 0.32);
}

.bag-list {
  flex: 1;
  margin: 0;
  padding: 10px 24px;
  list-style: none;
  overflow-y: auto;
}

.bag-item {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding: 16px 0;
  border-bottom: 1px solid rgba(245, 241, 230, 0.08);
}

.bag-item img {
  width: 62px;
  height: 80px;
  object-fit: cover;
  border: 1px solid rgba(245, 241, 230, 0.14);
}

.bag-info {
  flex: 1;
  min-width: 0;
}

.bag-name {
  margin: 0;
  font-size: 14px;
  color: #f2efe4;
}

.bag-opts {
  margin: 5px 0 0;
  font-size: 11.5px;
  color: rgba(245, 241, 230, 0.42);
}

.bag-price {
  margin: 7px 0 0;
  font-size: 14px;
  color: #f0c489;
}

.bag-remove {
  border: none;
  background: none;
  font-size: 12px;
  color: rgba(245, 241, 230, 0.4);
  cursor: pointer;
}

.bag-remove:hover {
  color: #e6c089;
}

.bag-foot {
  padding: 18px 24px 24px;
  border-top: 1px dashed rgba(245, 241, 230, 0.14);
}

.bag-total {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 14px;
  color: rgba(245, 241, 230, 0.6);
  font-size: 13px;
}

.bag-total strong {
  font-family: var(--xq-serif);
  font-size: 26px;
  color: #f0c489;
}

.bag-foot .buy-btn {
  width: 100%;
}

.bag-note {
  margin: 10px 0 0;
  text-align: center;
  font-size: 11px;
  letter-spacing: 0.1em;
  color: rgba(245, 241, 230, 0.3);
}

/* ---------- 过渡 ---------- */
.art-fade-enter-active,
.art-fade-leave-active {
  transition: opacity 0.25s ease;
}

.art-fade-enter-active .art-panel,
.art-fade-leave-active .art-panel,
.art-fade-enter-active .bag-drawer,
.art-fade-leave-active .bag-drawer {
  transition: transform 0.3s ease;
}

.art-fade-enter-from,
.art-fade-leave-to {
  opacity: 0;
}

.art-fade-enter-from .art-panel,
.art-fade-leave-to .art-panel {
  transform: translateY(16px) scale(0.98);
}

.art-fade-enter-from .bag-drawer,
.art-fade-leave-to .bag-drawer {
  transform: translateX(100%);
}

/* ---------- 响应式 ---------- */
@media (max-width: 980px) {
  .art-panel {
    grid-template-columns: 1fr;
    overflow-y: auto;
  }

  .art-preview {
    padding: 40px 32px 24px;
  }

  .art-config {
    padding: 28px 32px 32px;
    overflow: visible;
  }

  .list-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 26px 20px;
  }
}

@media (max-width: 640px) {
  .art-overlay {
    padding: 14px;
  }

  .list-grid {
    grid-template-columns: 1fr;
  }

  .gallery-tools {
    top: 76px;
  }
}
</style>
