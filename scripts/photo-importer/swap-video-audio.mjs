import fs from 'node:fs'
import path from 'node:path'
import OSS from 'ali-oss'

const BASE = process.env.XQ_BASE || 'http://localhost:5173'
const OUT = path.resolve(process.argv[2] || 'D:/media-web/videos-audio')
const progressFile = path.resolve(process.argv[3] || 'D:/media-web/swap-progress.json')

const api = async (url, options = {}) => {
  const res = await fetch(BASE + url, options)
  const body = await res.json().catch(() => null)
  if (!body || body.code !== 200) throw new Error((body && body.message) || `HTTP ${res.status}`)
  return body.data
}

const password = process.env.XQ_PASS
if (!password) {
  console.error('请用 XQ_PASS 环境变量提供后台密码')
  process.exit(1)
}
const login = await api('/api/auth/login', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ username: process.env.XQ_USER || 'admin', password })
})
const auth = { Authorization: `Bearer ${login.token}` }

const records = await api('/api/admin/gallery/photos', { headers: auth })
const withVideo = records.filter((r) => r.videoUrl)
console.log('records with video:', withVideo.length)

const progress = fs.existsSync(progressFile) ? JSON.parse(fs.readFileSync(progressFile, 'utf8')) : {}
const saveProgress = () => fs.writeFileSync(progressFile, JSON.stringify(progress, null, 2))

const oldUrls = new Set()
const queue = [...withVideo]
let cursor = 0
let updated = 0
let skipped = 0
const failed = []

const worker = async () => {
  while (cursor < queue.length) {
    const rec = queue[cursor++]
    const local = path.join(OUT, `${rec.title}.mp4`)
    if (!fs.existsSync(local)) { skipped += 1; continue }
    if (progress[rec.title] && rec.videoUrl === progress[rec.title]) { skipped += 1; continue }
    try {
      const form = new FormData()
      form.append('file', new Blob([fs.readFileSync(local)], { type: 'video/mp4' }), `${rec.title}.mp4`)
      form.append('module', 'gallery')
      const record = await api('/api/files/upload', { method: 'POST', headers: auth, body: form })
      await api(`/api/admin/gallery/photos/${rec.id}`, {
        method: 'PUT',
        headers: { ...auth, 'Content-Type': 'application/json' },
        body: JSON.stringify({
          title: rec.title,
          description: rec.description || '',
          location: rec.location || '',
          shotDate: rec.shotDate || null,
          imageUrl: rec.imageUrl,
          videoUrl: record.url,
          status: rec.status
        })
      })
      if (rec.videoUrl) oldUrls.add(rec.videoUrl)
      progress[rec.title] = record.url
      saveProgress()
      updated += 1
    } catch (e) {
      failed.push({ title: rec.title, reason: String(e.message).slice(0, 80) })
    }
    if ((updated + failed.length) % 25 === 0) console.log(`progress updated=${updated} failed=${failed.length} skipped=${skipped}`)
  }
}

await Promise.all(Array.from({ length: 3 }, () => worker()))
console.log(JSON.stringify({ total: withVideo.length, updated, skipped, failed: failed.length }))

// 清理旧视频对象
if (oldUrls.size) {
  const { ALIYUN_OSS_AK, ALIYUN_OSS_SK, ALIYUN_OSS_BUCKET, ALIYUN_OSS_ENDPOINT } = process.env
  if (!ALIYUN_OSS_AK || !ALIYUN_OSS_SK) {
    console.warn('未提供 OSS 凭据，跳过旧对象清理；旧视频 URL 数量:', oldUrls.size)
  } else {
    const client = new OSS({
      accessKeyId: ALIYUN_OSS_AK,
      accessKeySecret: ALIYUN_OSS_SK,
      bucket: ALIYUN_OSS_BUCKET || 'xquantx',
      endpoint: ALIYUN_OSS_ENDPOINT || 'oss-cn-hangzhou.aliyuncs.com'
    })
    const keys = [...oldUrls].map((u) => decodeURIComponent(new URL(u).pathname.slice(1)))
    let deleted = 0
    for (let i = 0; i < keys.length; i += 1000) {
      const batch = keys.slice(i, i + 1000)
      await client.deleteMulti(batch, { quiet: true })
      deleted += batch.length
    }
    console.log('旧视频对象已删除:', deleted)
  }
} else {
  console.log('无可清理的旧视频对象')
}
