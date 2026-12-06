<template>
  <Teleport to="body">
    <Transition name="fa-pop">
      <div v-if="open" class="fa-overlay" @click.self="onOverlayClick">
        <div ref="shellEl" class="fa-shell" :class="{ 'is-stamping': phase === 'stamping', 'is-flying': phase === 'flying' }"
          role="dialog" aria-modal="true" aria-label="寄一张明信片，申请友链">
          <span class="fa-airmail" aria-hidden="true"></span>
          <span class="fa-tape" aria-hidden="true"></span>
          <button v-if="phase === 'compose'" type="button" class="fa-close" aria-label="收起信纸" @click="close">
            <svg viewBox="0 0 16 16" aria-hidden="true">
              <path d="M3.5 3.5 L12.5 12.5 M12.5 3.5 L3.5 12.5" fill="none" stroke="currentColor"
                stroke-width="1.4" stroke-linecap="round" />
            </svg>
          </button>

          <!-- 书写 -->
          <div v-if="phase === 'compose' || phase === 'stamping' || phase === 'flying'" class="fa-body" :class="{ 'is-flying': phase === 'flying' }">
            <div class="fa-form" :class="{ 'is-shaking': shaking }">
              <p class="fa-kicker">SEND A POSTCARD · 投递</p>
              <h2 class="fa-title">寄一张明信片</h2>
              <p class="fa-sub">写下你的站点，驿路审核通过后，它会带着邮戳被钉到明信片墙上。</p>

              <div class="fa-fields">
                <label class="fa-field" :class="{ 'is-error': errors.name }">
                  <span class="fa-label">站点名称 <em>*</em></span>
                  <input ref="nameEl" v-model="form.name" class="fa-input" maxlength="50" placeholder="如：山脊手记"
                    autocomplete="off" @input="clearError('name')" />
                  <span v-if="errors.name" class="fa-err">{{ errors.name }}</span>
                </label>

                <label class="fa-field" :class="{ 'is-error': errors.url }">
                  <span class="fa-label">站点地址 <em>*</em></span>
                  <input ref="urlEl" v-model="form.url" class="fa-input" maxlength="500" placeholder="https://your-site.com"
                    autocomplete="off" @input="clearError('url')" />
                  <span v-if="errors.url" class="fa-err">{{ errors.url }}</span>
                </label>

                <div class="fa-row">
                  <div class="fa-field">
                    <span class="fa-label">站点图标 <i>可选，会印在邮票上</i></span>
                    <div class="fa-upload">
                      <span class="fa-upload-preview" :class="{ 'has-img': showLogo }">
                        <img v-if="showLogo" :src="form.logoUrl" alt="" @error="logoFailed = true" />
                        <span v-else>{{ mono }}</span>
                      </span>
                      <button type="button" class="fa-upload-btn" :disabled="uploading" @click="pickLogo">
                        {{ uploading ? '上传中…' : form.logoUrl ? '更换图标' : '上传图标' }}
                      </button>
                      <input ref="fileEl" type="file" accept="image/*" hidden @change="onFile" />
                    </div>
                  </div>

                  <label class="fa-field">
                    <span class="fa-label">联系方式 <i>可选，仅驿主可见</i></span>
                    <input v-model="form.contact" class="fa-input" maxlength="100" placeholder="邮箱 / 微信"
                      autocomplete="off" />
                  </label>
                </div>

                <label class="fa-field fa-field-desc">
                  <span class="fa-label">一句话介绍 <i>会印在明信片上</i></span>
                  <textarea v-model="form.description" class="fa-input fa-textarea" maxlength="200" rows="3"
                    placeholder="一句话描述你的山脊"></textarea>
                  <span class="fa-count">{{ form.description.length }} / 200</span>
                </label>
              </div>

              <div class="fa-footer">
                <p class="fa-note">投递后进入驿路审核<br />通过即上墙，一般 1–2 天</p>
                <div class="fa-actions">
                  <button type="button" class="fa-btn ghost" @click="close">收起信纸</button>
                  <button type="button" class="fa-btn primary" :disabled="sending" @click="submit">
                    <svg class="fa-btn-stamp" viewBox="0 0 16 16" aria-hidden="true">
                      <rect x="3.2" y="3.2" width="9.6" height="9.6" rx="1.2" fill="none"
                        stroke="currentColor" stroke-width="1.2" stroke-dasharray="1.6 1.4" />
                      <rect x="5.6" y="5.6" width="4.8" height="4.8" rx="0.8" fill="none"
                        stroke="currentColor" stroke-width="1" />
                    </svg>
                    贴邮票 · 寄出
                  </button>
                </div>
              </div>
              <p v-if="inlineError" class="fa-form-error">{{ inlineError }}</p>
              <p class="fa-hp" aria-hidden="true">
                <label>Website<input v-model="honeypot" type="text" tabindex="-1" autocomplete="off" /></label>
              </p>
            </div>

            <aside class="fa-preview" aria-hidden="true">
              <div class="fa-pv-stage">
                <div class="fa-preview-frame">
                  <span class="fa-pv-tape"></span>
                  <div class="fa-pv-main">
                    <p class="fa-pv-kicker">AIR MAIL · 驿路</p>
                    <h3 class="fa-pv-name" :class="{ 'is-placeholder': !form.name.trim() }">
                      {{ form.name.trim() || '你的站点' }}
                    </h3>
                    <p class="fa-pv-desc" :class="{ 'is-placeholder': !form.description.trim() }">
                      {{ form.description.trim() || '一句话介绍你的山脊…' }}
                    </p>
                    <div class="fa-pv-foot">
                      <span class="fa-pv-domain">{{ previewDomain || 'your-site.com' }}</span>
                      <span class="fa-pv-go">启程 <i>→</i></span>
                    </div>
                  </div>
                  <div class="fa-pv-side">
                    <span class="fa-pv-stamp" :class="{ 'is-mono': !showLogo }">
                      <img v-if="showLogo" :src="form.logoUrl" alt="" @error="logoFailed = true" />
                      <span v-else>{{ mono }}</span>
                    </span>
                    <svg class="fa-pv-postmark" viewBox="0 0 84 84">
                      <defs>
                        <path id="fa-pv-arc" d="M42 8 a34 34 0 1 1 -0.01 0" fill="none" />
                      </defs>
                      <circle cx="42" cy="42" r="38" fill="none" stroke="currentColor" stroke-width="1.2"
                        stroke-dasharray="3 2.6" />
                      <circle cx="42" cy="42" r="27" fill="none" stroke="currentColor" stroke-width="0.9"
                        opacity="0.7" />
                      <text class="fa-pm-ring">
                        <textPath href="#fa-pv-arc">RIDGE POST · 山脊驿 · 驿路相连 ·</textPath>
                      </text>
                      <text class="fa-pm-date" x="42" y="41" text-anchor="middle">{{ today }}</text>
                      <text class="fa-pm-sub" x="42" y="52" text-anchor="middle">POSTAGE PAID</text>
                    </svg>
                    <span class="fa-pv-to">TO · 山脊旅人</span>
                    <span class="fa-pv-lines"></span>
                  </div>

                  <svg v-if="phase === 'stamping' || phase === 'flying'" class="fa-stamp-mark" viewBox="0 0 120 120">
                    <defs>
                      <path id="fa-mark-arc" d="M60 12 a48 48 0 1 1 -0.01 0" fill="none" />
                    </defs>
                    <circle cx="60" cy="60" r="56" fill="none" stroke="currentColor" stroke-width="2"
                      stroke-dasharray="4 3.4" />
                    <circle cx="60" cy="60" r="41" fill="none" stroke="currentColor" stroke-width="1.4"
                      opacity="0.85" />
                    <text class="fa-mark-ring">
                      <textPath href="#fa-mark-arc">RIDGE POST · 山脊驿 · 收讫 ·</textPath>
                    </text>
                    <text class="fa-mark-date" x="60" y="58" text-anchor="middle">{{ today }}</text>
                    <text class="fa-mark-sub" x="60" y="72" text-anchor="middle">PENDING</text>
                  </svg>
                </div>
              </div>
              <p class="fa-preview-hint">它会被这样钉在墙上</p>
            </aside>
          </div>

          <!-- 已寄出 -->
          <div v-else class="fa-sent">
            <svg class="fa-sent-mark" viewBox="0 0 160 160" aria-hidden="true">
              <defs>
                <path id="fa-sent-arc" d="M80 16 a64 64 0 1 1 -0.01 0" fill="none" />
              </defs>
              <circle cx="80" cy="80" r="75" fill="none" stroke="currentColor" stroke-width="2.2"
                stroke-dasharray="5 4.2" />
              <circle cx="80" cy="80" r="55" fill="none" stroke="currentColor" stroke-width="1.4"
                opacity="0.8" />
              <text class="fa-sent-ring">
                <textPath href="#fa-sent-arc">RIDGE POST · 山脊驿 · 收讫 ·</textPath>
              </text>
              <text class="fa-sent-date" x="80" y="78" text-anchor="middle">{{ sentDate }}</text>
              <text class="fa-sent-sub" x="80" y="96" text-anchor="middle">RECEIVED</text>
            </svg>
            <p class="fa-sent-kicker">SENT · 信已在路上</p>
            <h2 class="fa-sent-title">明信片已寄出</h2>
            <p class="fa-sent-text">
              驿路会尽快审核「{{ sentMeta.name }}」。通过后，它会带着今天的邮戳出现在明信片墙上。
            </p>
            <div class="fa-sent-chips">
              <span class="fa-sent-chip">{{ sentMeta.name }}</span>
              <span class="fa-sent-domain">{{ sentMeta.domain }}</span>
            </div>
            <div class="fa-sent-actions">
              <button type="button" class="fa-btn ghost" @click="resetCompose">再寄一张</button>
              <button type="button" class="fa-btn primary" @click="close">回到驿路</button>
            </div>
            <p class="fa-sent-hint">Ridge · 山高路远，信至如归</p>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { applyFriendLinkApi, applyFriendLogoApi } from '../api'

const STORAGE_KEY = 'xquant_friend_apply'

const props = defineProps({ modelValue: Boolean })
const emit = defineEmits(['update:modelValue', 'submitted'])
const open = computed({
  get: () => props.modelValue,
  set: (v) => emit('update:modelValue', v)
})

const shellEl = ref(null)
const nameEl = ref(null)
const urlEl = ref(null)
const fileEl = ref(null)

const phase = ref('compose')
const sending = ref(false)
const uploading = ref(false)
const shaking = ref(false)
const honeypot = ref('')
const inlineError = ref('')
const logoFailed = ref(false)
const errors = reactive({})

const form = reactive({ name: '', url: '', logoUrl: '', description: '', contact: '' })
const sentMeta = reactive({ name: '', domain: '' })

const today = dayjs().format('YYYY.MM.DD')
const sentDate = ref(today)

const mono = computed(() => (form.name.trim().charAt(0) || '驿').toUpperCase())
const showLogo = computed(() => !!form.logoUrl && !logoFailed.value)
const previewDomain = computed(() => hostOf(form.url))

function hostOf(value) {
  try {
    return new URL(value.trim()).hostname.replace(/^www\./, '')
  } catch {
    return ''
  }
}

const clearError = (key) => {
  delete errors[key]
  if (inlineError.value) inlineError.value = ''
}

const validate = () => {
  delete errors.name
  delete errors.url
  const name = form.name.trim()
  const url = form.url.trim()
  if (!name) {
    errors.name = '请写下一个站点名称'
  }
  if (!url) {
    errors.url = '站点地址不能为空'
  } else if (!/^https?:\/\//i.test(url)) {
    errors.url = '需以 http:// 或 https:// 开头'
  }
  if (Object.keys(errors).length) {
    shaking.value = false
    requestAnimationFrame(() => { shaking.value = true })
    setTimeout(() => { shaking.value = false }, 480)
    nextTick(() => {
      if (errors.name) nameEl.value?.focus()
      else if (errors.url) urlEl.value?.focus()
    })
    return false
  }
  return true
}

const pickLogo = () => fileEl.value?.click()

const onFile = async (event) => {
  const file = event.target.files?.[0]
  event.target.value = ''
  if (!file) return
  if (!file.type.startsWith('image/')) {
    ElMessage.warning('请选择图片文件')
    return
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('图标不能超过 5MB')
    return
  }
  uploading.value = true
  try {
    const record = await applyFriendLogoApi(file)
    form.logoUrl = record.url
    logoFailed.value = false
    ElMessage.success('图标已贴上邮票')
  } catch {
    // 全局拦截器已提示
  } finally {
    uploading.value = false
  }
}

const wait = (ms) => new Promise((resolve) => setTimeout(resolve, ms))
const reducedMotion = () => window.matchMedia?.('(prefers-reduced-motion: reduce)').matches ?? false

const persistSubmitted = (name, url) => {
  sentMeta.name = name
  sentMeta.domain = hostOf(url) || url
  sentDate.value = dayjs().format('YYYY.MM.DD')
  const payload = { at: Date.now(), name }
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(payload))
  } catch {
    // 隐私模式下忽略
  }
  emit('submitted', payload)
}

const playSent = async () => {
  if (reducedMotion()) {
    phase.value = 'sent'
    return
  }
  phase.value = 'stamping'
  await wait(500)
  phase.value = 'flying'
  await wait(960)
  phase.value = 'sent'
}

const submit = async () => {
  if (sending.value || phase.value !== 'compose') return
  if (!validate()) return
  const name = form.name.trim()
  const url = form.url.trim()

  sending.value = true
  inlineError.value = ''

  if (honeypot.value) {
    await playSent()
    persistSubmitted(name, url)
    sending.value = false
    return
  }

  const apiPromise = applyFriendLinkApi({
    name,
    url,
    logoUrl: form.logoUrl,
    description: form.description.trim(),
    contact: form.contact.trim()
  })

  if (reducedMotion()) {
    try {
      await apiPromise
      phase.value = 'sent'
      persistSubmitted(name, url)
    } catch (error) {
      phase.value = 'compose'
      inlineError.value = error?.message || '寄出失败，请稍后再试'
    } finally {
      sending.value = false
    }
    return
  }

  phase.value = 'stamping'
  const [result] = await Promise.allSettled([apiPromise, wait(520)])
  if (result.status === 'rejected') {
    phase.value = 'compose'
    sending.value = false
    inlineError.value = result.reason?.message || '寄出失败，请稍后再试'
    return
  }
  phase.value = 'flying'
  await wait(980)
  phase.value = 'sent'
  persistSubmitted(name, url)
  sending.value = false
}

const resetCompose = () => {
  form.name = ''
  form.url = ''
  form.logoUrl = ''
  form.description = ''
  form.contact = ''
  honeypot.value = ''
  inlineError.value = ''
  logoFailed.value = false
  phase.value = 'compose'
  nextTick(() => {
    setTimeout(() => nameEl.value?.focus(), 60)
  })
}

const close = () => {
  if (phase.value === 'stamping' || phase.value === 'flying') return
  open.value = false
}

const onOverlayClick = () => {
  if (phase.value === 'compose' || phase.value === 'sent') close()
}

const onKeydown = (event) => {
  if (event.key === 'Escape') close()
}

let lockPrevOverflow = null
watch(open, async (visible) => {
  if (visible) {
    phase.value = 'compose'
    sending.value = false
    uploading.value = false
    inlineError.value = ''
    logoFailed.value = false
    delete errors.name
    delete errors.url
    lockPrevOverflow = document.body.style.overflow
    document.body.style.overflow = 'hidden'
    document.addEventListener('keydown', onKeydown)
    await nextTick()
    setTimeout(() => nameEl.value?.focus(), 420)
  } else {
    document.removeEventListener('keydown', onKeydown)
    document.body.style.overflow = lockPrevOverflow ?? ''
    lockPrevOverflow = null
  }
})

onBeforeUnmount(() => {
  document.removeEventListener('keydown', onKeydown)
  if (open.value) document.body.style.overflow = lockPrevOverflow ?? ''
})
</script>

<style scoped>
/* ---------- 遮罩与信纸外壳 ---------- */
.fa-overlay {
  position: fixed;
  inset: 0;
  z-index: 3000;
  display: flex;
  overflow-y: auto;
  padding: 30px 22px;
  background: rgba(12, 19, 15, 0.55);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
}

.fa-pop-enter-active {
  transition: opacity 0.26s ease;
}

.fa-pop-leave-active {
  transition: opacity 0.2s ease;
}

.fa-pop-enter-from,
.fa-pop-leave-to {
  opacity: 0;
}

.fa-shell {
  position: relative;
  margin: auto;
  width: min(960px, 100%);
  border: 1px solid var(--xq-line-strong);
  border-radius: 10px;
  background: linear-gradient(160deg, var(--xq-sheet) 0%, var(--xq-paper) 100%);
  box-shadow: 0 42px 90px rgba(14, 22, 17, 0.32), 0 10px 30px rgba(14, 22, 17, 0.16);
  animation: fa-shell-drop 0.5s cubic-bezier(0.22, 0.9, 0.34, 1) both;
}

:global(html.xq-dark) .fa-shell {
  box-shadow: 0 48px 110px rgba(0, 0, 0, 0.66), 0 12px 34px rgba(0, 0, 0, 0.5);
}

@keyframes fa-shell-drop {
  from {
    opacity: 0;
    transform: translateY(30px) rotate(1.4deg) scale(0.965);
  }

  to {
    opacity: 1;
    transform: translateY(0) rotate(0deg) scale(1);
  }
}

.fa-airmail {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 6px;
  border-radius: 10px 10px 0 0;
  background: repeating-linear-gradient(-45deg,
      rgba(180, 35, 24, 0.55) 0 8px,
      transparent 8px 15px,
      rgba(45, 75, 150, 0.45) 15px 23px,
      transparent 23px 30px);
}

.fa-tape {
  position: absolute;
  top: -12px;
  left: 50%;
  width: 108px;
  height: 24px;
  transform: translateX(-50%) rotate(-2deg);
  background: linear-gradient(180deg, rgba(224, 205, 155, 0.85), rgba(214, 192, 138, 0.62));
  border-left: 1px dashed rgba(120, 100, 60, 0.28);
  border-right: 1px dashed rgba(120, 100, 60, 0.28);
  box-shadow: 0 3px 6px rgba(60, 50, 20, 0.12);
  z-index: 2;
}

:global(html.xq-dark) .fa-tape {
  background: linear-gradient(180deg, rgba(150, 128, 80, 0.45), rgba(112, 94, 56, 0.32));
  border-left-color: rgba(20, 16, 8, 0.4);
  border-right-color: rgba(20, 16, 8, 0.4);
}

.fa-close {
  position: absolute;
  top: 16px;
  right: 16px;
  z-index: 3;
  width: 30px;
  height: 30px;
  border-radius: 50%;
  border: 1px solid var(--xq-line);
  background: var(--xq-sheet);
  color: var(--xq-ink-muted);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: color 0.18s, border-color 0.18s, transform 0.25s;
}

.fa-close:hover {
  color: var(--xq-ink);
  border-color: var(--xq-line-strong);
  transform: rotate(90deg);
}

.fa-close svg {
  width: 12px;
  height: 12px;
}

/* ---------- 书信主体 ---------- */
.fa-body {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 336px;
}

.fa-form {
  padding: 36px 36px 26px;
  transition: opacity 0.28s ease, transform 0.3s ease;
}

.is-stamping .fa-form {
  opacity: 0.42;
  pointer-events: none;
}

.fa-body.is-flying .fa-form {
  opacity: 0;
  transform: translateY(6px);
}

.fa-form.is-shaking {
  animation: fa-shake 0.46s cubic-bezier(0.36, 0.07, 0.19, 0.97);
}

@keyframes fa-shake {

  10%,
  90% {
    transform: translateX(-1px);
  }

  20%,
  80% {
    transform: translateX(2px);
  }

  30%,
  50%,
  70% {
    transform: translateX(-3px);
  }

  40%,
  60% {
    transform: translateX(3px);
  }
}

.fa-kicker {
  margin: 0 0 10px;
  font-family: var(--xq-mono);
  font-size: 10px;
  letter-spacing: 0.3em;
  color: var(--xq-amber);
}

.fa-title {
  margin: 0;
  font-family: var(--xq-serif);
  font-size: 26px;
  font-weight: 700;
  letter-spacing: 0.14em;
  color: var(--xq-ink);
}

.fa-sub {
  margin: 10px 0 22px;
  font-size: 12.5px;
  line-height: 1.8;
  letter-spacing: 0.02em;
  color: var(--xq-ink-muted);
}

.fa-fields {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.fa-field {
  display: flex;
  flex-direction: column;
  gap: 6px;
  position: relative;
}

.fa-field-desc {
  position: relative;
}

.fa-label {
  font-size: 12px;
  letter-spacing: 0.08em;
  color: var(--xq-ink-soft);
}

.fa-label em {
  font-style: normal;
  color: var(--xq-amber);
}

.fa-label i {
  font-style: normal;
  font-size: 10.5px;
  color: var(--xq-ink-muted);
  opacity: 0.75;
  margin-left: 4px;
}

.fa-input {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid var(--xq-line-strong);
  border-radius: 7px;
  background: var(--xq-paper);
  color: var(--xq-ink);
  font: inherit;
  font-size: 13.5px;
  letter-spacing: 0.02em;
  transition: border-color 0.18s, box-shadow 0.18s, background 0.18s;
}

.fa-input::placeholder {
  color: var(--xq-ink-muted);
  opacity: 0.6;
}

.fa-input:focus {
  outline: none;
  border-color: var(--xq-primary);
  box-shadow: 0 0 0 3px rgba(20, 83, 45, 0.13);
}

:global(html.xq-dark) .fa-input:focus {
  box-shadow: 0 0 0 3px rgba(74, 155, 108, 0.22);
}

.fa-field.is-error .fa-input {
  border-color: #b42318;
}

:global(html.xq-dark) .fa-field.is-error .fa-input {
  border-color: #d96a5d;
}

.fa-err {
  font-size: 11.5px;
  letter-spacing: 0.04em;
  color: #b42318;
}

:global(html.xq-dark) .fa-err {
  color: #d96a5d;
}

.fa-textarea {
  resize: none;
  line-height: 1.7;
}

.fa-count {
  position: absolute;
  right: 10px;
  bottom: 8px;
  font-family: var(--xq-mono);
  font-size: 10px;
  color: var(--xq-ink-muted);
  opacity: 0.65;
  pointer-events: none;
}

.fa-row {
  display: grid;
  grid-template-columns: 1.1fr 1fr;
  gap: 14px;
}

.fa-upload {
  display: flex;
  align-items: center;
  gap: 10px;
}

.fa-upload-preview {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  border-radius: 6px;
  border: 1px dashed var(--xq-line-strong);
  background: var(--xq-sheet);
  font-family: var(--xq-serif);
  font-size: 18px;
  color: var(--xq-primary);
  overflow: hidden;
  flex-shrink: 0;
}

.fa-upload-preview.has-img {
  border-style: solid;
}

.fa-upload-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.fa-upload-btn {
  border: 1px dashed var(--xq-line-strong);
  border-radius: 6px;
  background: transparent;
  color: var(--xq-ink-soft);
  font: inherit;
  font-size: 12px;
  letter-spacing: 0.06em;
  padding: 7px 12px;
  cursor: pointer;
  transition: color 0.18s, border-color 0.18s;
}

.fa-upload-btn:hover:not(:disabled) {
  color: var(--xq-primary);
  border-color: var(--xq-primary);
}

.fa-upload-btn:disabled {
  opacity: 0.6;
  cursor: wait;
}

.fa-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-top: 22px;
  padding-top: 18px;
  border-top: 1px dashed var(--xq-line);
}

.fa-note {
  margin: 0;
  font-size: 11px;
  line-height: 1.7;
  letter-spacing: 0.04em;
  color: var(--xq-ink-muted);
}

.fa-actions {
  display: flex;
  gap: 10px;
  flex-shrink: 0;
}

.fa-btn {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  border-radius: 7px;
  padding: 10px 18px;
  font: inherit;
  font-size: 13px;
  letter-spacing: 0.1em;
  cursor: pointer;
  border: 1px solid transparent;
  transition: background 0.18s, border-color 0.18s, color 0.18s, transform 0.12s;
}

.fa-btn:active {
  transform: translateY(1px);
}

.fa-btn.primary {
  background: var(--xq-primary);
  color: #fffdf7;
}

.fa-btn.primary:hover:not(:disabled) {
  background: var(--xq-primary-deep);
}

.fa-btn.primary:disabled {
  opacity: 0.65;
  cursor: wait;
}

.fa-btn.ghost {
  background: transparent;
  border-color: var(--xq-line-strong);
  color: var(--xq-ink-soft);
}

.fa-btn.ghost:hover {
  border-color: var(--xq-primary);
  color: var(--xq-primary);
}

.fa-btn-stamp {
  width: 14px;
  height: 14px;
}

.fa-form-error {
  margin: 12px 0 0;
  font-size: 12px;
  letter-spacing: 0.03em;
  color: #b42318;
}

:global(html.xq-dark) .fa-form-error {
  color: #d96a5d;
}

.fa-hp {
  position: absolute;
  left: -9999px;
  width: 1px;
  height: 1px;
  overflow: hidden;
  opacity: 0;
}

/* ---------- 实时明信片预览 ---------- */
.fa-preview {
  position: relative;
  border-left: 1px dashed var(--xq-line-strong);
  padding: 30px 26px 20px;
  display: flex;
  flex-direction: column;
}

.fa-pv-stage {
  flex: 1;
  display: flex;
  align-items: center;
}

.fa-preview-frame {
  position: relative;
  width: 100%;
  display: grid;
  grid-template-columns: minmax(0, 1fr) 82px;
  min-height: 190px;
  background: var(--xq-cover-card);
  border: 1px solid var(--xq-cover-line-strong);
  border-radius: 5px;
  box-shadow: 0 12px 26px rgba(20, 42, 30, 0.1);
  transform: rotate(-1.2deg);
}

:global(html.xq-dark) .fa-preview-frame {
  box-shadow: 0 14px 32px rgba(0, 0, 0, 0.4);
}

.is-stamping .fa-preview-frame {
  animation: fa-press-shake 0.42s 0.06s both;
}

@keyframes fa-press-shake {

  0%,
  100% {
    transform: rotate(-1.2deg);
  }

  30% {
    transform: rotate(-1.2deg) translate(1.6px, 1px);
  }

  60% {
    transform: rotate(-1.2deg) translate(-1.2px, -1px);
  }
}

.is-flying .fa-preview-frame {
  animation: fa-mail-away 0.96s cubic-bezier(0.42, 0.02, 0.72, 0.34) forwards;
  z-index: 6;
}

@keyframes fa-mail-away {
  0% {
    transform: rotate(-1.2deg) translate(0, 0) scale(1);
    opacity: 1;
  }

  18% {
    transform: rotate(-5deg) translate(0, -16px) scale(1.02);
    opacity: 1;
  }

  100% {
    transform: rotate(17deg) translate(130px, -380px) scale(0.42);
    opacity: 0;
  }
}

.is-flying .fa-preview-hint {
  opacity: 0;
  transition: opacity 0.2s;
}

.fa-pv-tape {
  position: absolute;
  top: -9px;
  left: 50%;
  width: 64px;
  height: 18px;
  transform: translateX(-50%) rotate(-2deg);
  background: linear-gradient(180deg, rgba(224, 205, 155, 0.8), rgba(214, 192, 138, 0.58));
  border-left: 1px dashed rgba(120, 100, 60, 0.25);
  border-right: 1px dashed rgba(120, 100, 60, 0.25);
  z-index: 1;
}

:global(html.xq-dark) .fa-pv-tape {
  background: linear-gradient(180deg, rgba(150, 128, 80, 0.42), rgba(112, 94, 56, 0.3));
  border-left-color: rgba(20, 16, 8, 0.35);
  border-right-color: rgba(20, 16, 8, 0.35);
}

.fa-pv-main {
  display: flex;
  flex-direction: column;
  min-height: 190px;
  padding: 20px 14px 14px 18px;
}

.fa-pv-kicker {
  margin: 0 0 8px;
  font-family: var(--xq-mono);
  font-size: 8.5px;
  letter-spacing: 0.26em;
  color: var(--xq-cover-accent-soft);
}

.fa-pv-name {
  margin: 0;
  font-family: var(--xq-art);
  font-size: 19px;
  font-weight: 500;
  letter-spacing: 0.05em;
  line-height: 1.35;
  color: var(--xq-cover-ink);
  overflow-wrap: anywhere;
}

.fa-pv-name.is-placeholder {
  color: var(--xq-cover-ink-faint);
}

.fa-pv-desc {
  margin: 8px 0 0;
  min-height: 34px;
  font-size: 11.5px;
  line-height: 1.75;
  color: var(--xq-cover-ink-muted);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.fa-pv-desc.is-placeholder {
  color: var(--xq-cover-ink-faint);
}

.fa-pv-foot {
  margin-top: auto;
  padding-top: 12px;
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 8px;
}

.fa-pv-domain {
  font-family: var(--xq-mono);
  font-size: 9.5px;
  color: var(--xq-cover-ink-faint);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.fa-pv-go {
  font-size: 11px;
  letter-spacing: 0.1em;
  color: var(--xq-cover-accent);
  white-space: nowrap;
}

.fa-pv-side {
  position: relative;
  border-left: 1px dashed var(--xq-cover-line-strong);
  padding: 13px 10px 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.fa-pv-stamp {
  width: 44px;
  height: 54px;
  padding: 3px;
  background: #f3eedd;
  border: 1px dashed rgba(32, 42, 36, 0.45);
  box-shadow: 0 1px 3px rgba(60, 50, 20, 0.12);
  transform: rotate(2.4deg);
}

.fa-pv-stamp img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.fa-pv-stamp>span {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background: #fffdf7;
  font-family: var(--xq-serif);
  font-size: 18px;
  color: #14532d;
}

.fa-pv-postmark {
  width: 52px;
  height: 52px;
  margin: -13px -6px 0 auto;
  color: var(--xq-cover-accent-soft);
  transform: rotate(-14deg);
  opacity: 0.8;
}

.fa-pm-ring {
  font-family: var(--xq-mono);
  font-size: 6.2px;
  letter-spacing: 0.06em;
  fill: currentColor;
}

.fa-pm-date {
  font-family: var(--xq-mono);
  font-size: 7.4px;
  letter-spacing: 0.04em;
  fill: currentColor;
}

.fa-pm-sub {
  font-family: var(--xq-mono);
  font-size: 5.2px;
  letter-spacing: 0.12em;
  opacity: 0.75;
  fill: currentColor;
}

.fa-pv-to {
  margin-top: 7px;
  font-family: var(--xq-art);
  font-size: 9.5px;
  letter-spacing: 0.08em;
  color: var(--xq-cover-ink-muted);
  white-space: nowrap;
}

.fa-pv-lines {
  width: 100%;
  height: 11px;
  margin-top: 4px;
  background: repeating-linear-gradient(180deg, transparent 0 4px, var(--xq-cover-line) 4px 5px);
}

/* 盖戳 */
.fa-stamp-mark {
  position: absolute;
  right: -16px;
  bottom: -22px;
  width: 124px;
  height: 124px;
  color: var(--xq-cover-accent);
  filter: drop-shadow(0 2px 3px rgba(169, 72, 10, 0.18));
  animation: fa-stamp-press 0.52s cubic-bezier(0.2, 0.9, 0.3, 1.2) both;
}

:global(html.xq-dark) .fa-stamp-mark {
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.4));
}

@keyframes fa-stamp-press {
  0% {
    opacity: 0;
    transform: rotate(-30deg) scale(2.5);
  }

  55% {
    opacity: 0.95;
    transform: rotate(-13deg) scale(0.94);
  }

  74% {
    transform: rotate(-13deg) scale(1.05);
  }

  100% {
    opacity: 0.95;
    transform: rotate(-13deg) scale(1);
  }
}

.fa-mark-ring {
  font-family: var(--xq-mono);
  font-size: 8.6px;
  letter-spacing: 0.08em;
  fill: currentColor;
}

.fa-mark-date {
  font-family: var(--xq-mono);
  font-size: 10.5px;
  letter-spacing: 0.05em;
  fill: currentColor;
}

.fa-mark-sub {
  font-family: var(--xq-mono);
  font-size: 7px;
  letter-spacing: 0.22em;
  opacity: 0.8;
  fill: currentColor;
}

.fa-preview-hint {
  margin: 14px 0 0;
  text-align: center;
  font-size: 11px;
  letter-spacing: 0.1em;
  color: var(--xq-ink-muted);
  opacity: 0.75;
}

.fa-preview-hint::before {
  content: '';
  display: block;
  width: 46px;
  height: 1px;
  margin: 0 auto 10px;
  background: var(--xq-line);
}

/* ---------- 已寄出 ---------- */
.fa-sent {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding: 64px 40px 48px;
  animation: fa-sent-in 0.55s cubic-bezier(0.22, 0.9, 0.34, 1) both;
}

.fa-sent::before {
  content: 'RIDGE POST OFFICE · 山脊驿邮局';
  position: absolute;
  top: 20px;
  left: 50%;
  transform: translateX(-50%);
  font-family: var(--xq-mono);
  font-size: 9.5px;
  letter-spacing: 0.46em;
  white-space: nowrap;
  color: var(--xq-ink-muted);
  opacity: 0.4;
}

@keyframes fa-sent-in {
  from {
    opacity: 0;
    transform: translateY(14px) scale(0.98);
  }

  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.fa-sent-mark {
  width: 148px;
  height: 148px;
  color: var(--xq-cover-accent);
  opacity: 0.92;
  animation: fa-stamp-press 0.6s 0.08s cubic-bezier(0.2, 0.9, 0.3, 1.2) both;
}

.fa-sent-ring {
  font-family: var(--xq-mono);
  font-size: 11px;
  letter-spacing: 0.1em;
  fill: currentColor;
}

.fa-sent-date {
  font-family: var(--xq-mono);
  font-size: 13.5px;
  letter-spacing: 0.06em;
  fill: currentColor;
}

.fa-sent-sub {
  font-family: var(--xq-mono);
  font-size: 8.5px;
  letter-spacing: 0.28em;
  opacity: 0.8;
  fill: currentColor;
}

.fa-sent-kicker {
  margin: 20px 0 8px;
  font-family: var(--xq-mono);
  font-size: 10px;
  letter-spacing: 0.34em;
  color: var(--xq-amber);
}

.fa-sent-title {
  margin: 0;
  font-family: var(--xq-serif);
  font-size: 27px;
  letter-spacing: 0.16em;
  color: var(--xq-ink);
}

.fa-sent-text {
  margin: 14px 0 0;
  max-width: 430px;
  font-size: 13px;
  line-height: 1.95;
  color: var(--xq-ink-muted);
}

.fa-sent-chips {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 16px;
  flex-wrap: wrap;
  justify-content: center;
}

.fa-sent-chip {
  padding: 5px 14px;
  border: 1px dashed var(--xq-line-strong);
  border-radius: 999px;
  font-family: var(--xq-art);
  font-size: 12.5px;
  letter-spacing: 0.06em;
  color: var(--xq-ink-soft);
}

.fa-sent-domain {
  font-family: var(--xq-mono);
  font-size: 11px;
  letter-spacing: 0.04em;
  color: var(--xq-ink-muted);
}

.fa-sent-actions {
  display: flex;
  gap: 12px;
  margin-top: 26px;
}

.fa-sent-hint {
  margin: 26px 0 0;
  font-size: 11px;
  letter-spacing: 0.14em;
  color: var(--xq-ink-muted);
  opacity: 0.7;
}

/* ---------- 响应式 ---------- */
@media (max-width: 860px) {
  .fa-body {
    grid-template-columns: 1fr;
  }

  .fa-form {
    order: 2;
    padding: 26px 22px 22px;
  }

  .fa-preview {
    order: 1;
    border-left: none;
    border-bottom: 1px dashed var(--xq-line-strong);
    padding: 24px 22px 18px;
  }

  .fa-pv-stage {
    max-width: 420px;
    margin: 0 auto;
    width: 100%;
  }

  .fa-preview-hint {
    margin-top: 10px;
  }

  .fa-row {
    grid-template-columns: 1fr;
  }

  .fa-footer {
    flex-direction: column;
    align-items: stretch;
  }

  .fa-note {
    display: none;
  }

  .fa-actions {
    justify-content: flex-end;
  }

  .fa-sent {
    padding: 54px 24px 40px;
  }
}

@media (max-width: 480px) {
  .fa-overlay {
    padding: 14px 10px;
  }

  .fa-form {
    padding: 22px 16px 18px;
  }

  .fa-title {
    font-size: 22px;
  }

  .fa-actions {
    justify-content: stretch;
  }

  .fa-actions .fa-btn {
    flex: 1;
    justify-content: center;
  }
}

@media (prefers-reduced-motion: reduce) {

  .fa-shell,
  .fa-form.is-shaking {
    animation: none;
  }

  .is-stamping .fa-preview-frame,
  .is-flying .fa-preview-frame,
  .fa-stamp-mark,
  .fa-sent,
  .fa-sent-mark {
    animation: none;
  }

  .fa-close:hover {
    transform: none;
  }
}
</style>
