import fs from 'node:fs'
import path from 'node:path'
import crypto from 'node:crypto'
import { execFile } from 'node:child_process'
import { promisify } from 'node:util'
import exifr from 'exifr'
import heicConvert from 'heic-convert'
import sharp from 'sharp'
import ffmpegInstaller from '@ffmpeg-installer/ffmpeg'

const run = promisify(execFile)
const SRC = path.resolve(process.argv[2] || 'D:/media on HDD/iphone')
const OUT = path.resolve(process.argv[3] || 'D:/media-web')
const IMG_EXT = new Set(['.jpg', '.jpeg', '.png', '.webp', '.heic', '.heif'])
const VID_EXT = new Set(['.mov', '.mp4'])
const pad = (n) => String(n).padStart(2, '0')

const log = (msg) => console.log(`[${new Date().toTimeString().slice(0, 8)}] ${msg}`)

if (!fs.existsSync(SRC)) {
  console.error('源目录不存在：' + SRC)
  process.exit(1)
}
fs.mkdirSync(path.join(OUT, 'photos'), { recursive: true })
fs.mkdirSync(path.join(OUT, 'videos'), { recursive: true })

const entries = fs.readdirSync(SRC, { withFileTypes: true }).filter((e) => e.isFile())
const groups = new Map()
for (const entry of entries) {
  const ext = path.extname(entry.name).toLowerCase()
  const base = path.basename(entry.name, path.extname(entry.name))
  if (!groups.has(base)) groups.set(base, {})
  const group = groups.get(base)
  if (IMG_EXT.has(ext)) group.img = path.join(SRC, entry.name)
  else if (VID_EXT.has(ext)) group.vid = path.join(SRC, entry.name)
}
const withImg = [...groups.values()].filter((g) => g.img)
const videoOnly = [...groups.values()].filter((g) => !g.img && g.vid)
log(`源文件 ${entries.length}，图片组 ${withImg.length}，纯视频组 ${videoOnly.length}（跳过）`)

// MD5 去重（图片按内容）
const seenHash = new Map()
let dupCount = 0
for (const g of withImg) {
  const h = crypto.createHash('md5').update(fs.readFileSync(g.img)).digest('hex')
  if (seenHash.has(h)) {
    g.duplicateOf = seenHash.get(h)
    dupCount += 1
  } else {
    seenHash.set(h, g.img)
  }
}
log(`内容重复图片 ${dupCount} 张（将跳过）`)

const manifest = []
const failed = []
const usedNames = new Set()
let convertedHeic = 0
let videosOk = 0
let videosFail = 0
let done = 0

const uniqueOut = (dir, base, ext) => {
  let name = `${base}.${ext}`
  let i = 2
  while (usedNames.has(path.join(dir, name).toLowerCase())) {
    name = `${base}-${i++}.${ext}`
  }
  usedNames.add(path.join(dir, name).toLowerCase())
  return name
}

for (const g of withImg) {
  done += 1
  if (g.duplicateOf) continue
  const base = path.basename(g.img, path.extname(g.img))
  const ext = path.extname(g.img).toLowerCase()

  let exif = null
  try {
    exif = await exifr.parse(g.img, {
      pick: ['DateTimeOriginal', 'CreateDate', 'GPSLatitude', 'GPSLongitude', 'latitude', 'longitude']
    })
  } catch {}
  const shot = exif?.DateTimeOriginal || exif?.CreateDate || fs.statSync(g.img).mtime
  const shotDate = `${shot.getFullYear()}-${pad(shot.getMonth() + 1)}-${pad(shot.getDate())}`
  const month = shotDate.slice(0, 7)
  const gps = exif?.latitude != null && exif?.longitude != null ? [exif.latitude, exif.longitude] : null

  const monthDir = path.join(OUT, 'photos', month)
  fs.mkdirSync(monthDir, { recursive: true })
  const imgName = uniqueOut(monthDir, base, 'jpg')
  const outImg = path.join(monthDir, imgName)

  try {
    let input = g.img
    let jpegBuffer = null
    if (ext === '.heic' || ext === '.heif') {
      jpegBuffer = await heicConvert({ buffer: fs.readFileSync(g.img), format: 'JPEG', quality: 0.92 })
      convertedHeic += 1
    }
    const pipeline = jpegBuffer ? sharp(jpegBuffer) : sharp(input)
    await pipeline
      .rotate()
      .resize({ width: 2048, height: 2048, fit: 'inside', withoutEnlargement: true })
      .jpeg({ quality: 86, chromaSubsampling: '4:2:0' })
      .toFile(outImg)
    const meta = await sharp(outImg).metadata()
    if (!meta.width || !meta.height) throw new Error('empty output')
  } catch (e) {
    failed.push({ file: path.basename(g.img), reason: 'image: ' + String(e.message).slice(0, 80) })
    fs.rmSync(outImg, { force: true })
    continue
  }

  let videoRel = ''
  if (g.vid) {
    const vidName = uniqueOut(path.join(OUT, 'videos'), base, 'mp4')
    const outVid = path.join(OUT, 'videos', vidName)
    try {
      await run(ffmpegInstaller.path, [
        '-y', '-i', g.vid,
        '-vf', "scale='min(1280,iw)':-2",
        '-c:v', 'libx264', '-preset', 'veryfast', '-crf', '24',
        '-c:a', 'aac', '-b:a', '96k',
        '-movflags', '+faststart',
        outVid
      ], { timeout: 120000 })
      if (!fs.existsSync(outVid) || fs.statSync(outVid).size < 1000) throw new Error('empty video')
      videoRel = `videos/${vidName}`
      videosOk += 1
    } catch (e) {
      videosFail += 1
      failed.push({ file: path.basename(g.vid), reason: 'video: ' + String(e.message).slice(0, 80) })
    }
  }

  manifest.push({
    file: `photos/${month}/${imgName}`,
    video: videoRel || undefined,
    shotDate,
    gps
  })
  if (done % 25 === 0) log(`处理进度 ${done}/${withImg.length}（manifest ${manifest.length}）`)
}

manifest.sort((a, b) => (a.shotDate || '').localeCompare(b.shotDate || ''))
fs.writeFileSync(path.join(OUT, 'manifest.json'), JSON.stringify(manifest, null, 2))
if (failed.length) fs.writeFileSync(path.join(OUT, 'failed.json'), JSON.stringify(failed, null, 2))

const byYear = {}
manifest.forEach((m) => {
  const y = m.shotDate ? m.shotDate.slice(0, 4) : 'unknown'
  byYear[y] = (byYear[y] || 0) + 1
})
log(JSON.stringify({
  groups: withImg.length,
  duplicatesSkipped: dupCount,
  photosOk: manifest.length,
  heicConverted: convertedHeic,
  liveVideosOk: videosOk,
  liveVideosFail: videosFail,
  failedTotal: failed.length,
  byYear
}))
if (failed.length) log('failed sample: ' + failed.slice(0, 6).map((f) => f.file).join(' '))
