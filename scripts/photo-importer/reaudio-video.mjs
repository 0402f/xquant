import fs from 'node:fs'
import path from 'node:path'
import { execFile } from 'node:child_process'
import { promisify } from 'node:util'
import ffmpegInstaller from '@ffmpeg-installer/ffmpeg'

const run = promisify(execFile)
const SRC = path.resolve(process.argv[2] || 'D:/media on HDD/iphone')
const MEDIA = path.resolve(process.argv[3] || 'D:/media-web')
const OUT = path.join(MEDIA, 'videos-audio')
const force = process.argv.includes('--force')

const manifest = JSON.parse(fs.readFileSync(path.join(MEDIA, 'manifest.json'), 'utf8'))
const pairs = manifest.filter((e) => e.video)
console.log('paired live videos:', pairs.length)
fs.mkdirSync(OUT, { recursive: true })

let ok = 0
let skip = 0
const failed = []
const missing = []

for (let i = 0; i < pairs.length; i++) {
  const entry = pairs[i]
  const base = path.basename(entry.video, '.mp4')
  let src = path.join(SRC, `${base}.MOV`)
  if (!fs.existsSync(src)) src = path.join(SRC, `${base}.mov`)
  if (!fs.existsSync(src)) { missing.push(base); continue }
  const outPath = path.join(OUT, `${base}.mp4`)
  if (!force && fs.existsSync(outPath) && fs.statSync(outPath).size > 1000) { skip += 1; continue }
  try {
    await run(ffmpegInstaller.path, [
      '-y', '-i', src,
      '-vf', "scale='min(1280,iw)':-2",
      '-c:v', 'libx264', '-preset', 'veryfast', '-crf', '24',
      '-c:a', 'aac', '-b:a', '96k',
      '-movflags', '+faststart',
      outPath
    ], { timeout: 120000 })
    if (!fs.existsSync(outPath) || fs.statSync(outPath).size < 1000) throw new Error('empty output')
    ok += 1
  } catch (e) {
    failed.push({ base, reason: String(e.message).slice(0, 80) })
  }
  if ((i + 1) % 25 === 0) console.log(`progress ${i + 1}/${pairs.length} ok=${ok} skip=${skip}`)
}

console.log(JSON.stringify({ total: pairs.length, ok, skip, missing: missing.length, failed: failed.length }))
if (failed.length) console.log('failed sample:', failed.slice(0, 6).map((f) => f.base).join(' '))
if (missing.length) console.log('missing sample:', missing.slice(0, 6).join(' '))
