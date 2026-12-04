import fs from 'node:fs'
import path from 'node:path'
import jpeg from 'jpeg-js'

const dir = path.resolve(process.argv[2] || 'D:/iphone-import/processed')
const outJson = process.argv[3] || path.join(dir, 'integrity-report.json')

const walk = (folder, outList = []) => {
  for (const entry of fs.readdirSync(folder, { withFileTypes: true })) {
    const full = path.join(folder, entry.name)
    if (entry.isDirectory()) walk(full, outList)
    else if (entry.isFile() && /\.(jpe?g|png|webp)$/i.test(entry.name)) outList.push(full)
  }
  return outList
}

const sniff = (buf) => {
  if (buf.length >= 3 && buf[0] === 0xff && buf[1] === 0xd8) return 'jpg'
  if (buf.length >= 8 && buf[0] === 0x89 && buf[1] === 0x50 && buf[2] === 0x4e && buf[3] === 0x47) return 'png'
  if (buf.length >= 12 && buf.slice(0, 4).toString() === 'RIFF' && buf.slice(8, 12).toString() === 'WEBP') return 'webp'
  if (buf.length >= 12 && buf.slice(4, 12).toString().startsWith('ftyp')) return 'heic'
  return 'unknown'
}

const jpgComplete = (buf) => {
  for (let i = buf.length - 2; i >= 2; i--) {
    if (buf[i] === 0xff && buf[i + 1] === 0xd9) return true
  }
  return false
}

const pngComplete = (buf) => buf.length > 8 && buf.slice(-8).toString('hex') === '49454e44ae426082'

const webpComplete = (buf) => {
  if (buf.length < 12) return false
  const declared = buf.readUInt32LE(4) + 8
  return Math.abs(declared - buf.length) <= 4
}

const files = walk(dir)
const bad = []
const mislabeled = []
const stats = { total: files.length, ok: 0 }

for (const file of files) {
  const buf = fs.readFileSync(file)
  const ext = path.extname(file).slice(1).toLowerCase()
  const extKind = ext === 'jpeg' ? 'jpg' : ext
  const kind = sniff(buf)
  const rel = path.relative(dir, file)

  let valid
  if (kind === 'jpg') valid = jpgComplete(buf)
  else if (kind === 'png') valid = pngComplete(buf)
  else if (kind === 'webp') valid = webpComplete(buf)
  else valid = false

  if (kind !== 'unknown' && kind !== extKind) {
    mislabeled.push({ file: rel, ext: extKind, actual: kind, size: buf.length, valid })
  }
  if (valid) stats.ok += 1
  else bad.push({ file: rel, size: buf.length, kind })
}

// 抽样解码：随机 5 张 JPG 做完整解码，double-check 结构完整
const headOf = (f) => {
  const fd = fs.openSync(f, 'r')
  const b = Buffer.alloc(12)
  fs.readSync(fd, b, 0, 12, 0)
  fs.closeSync(fd)
  return b
}
const jpgs = files.filter((f) => {
  const h = headOf(f)
  return h[0] === 0xff && h[1] === 0xd8 && fs.statSync(f).size < 12 * 1024 * 1024
})
const sample = jpgs.sort(() => Math.random() - 0.5).slice(0, 5)
let sampleOk = 0
for (const f of sample) {
  try {
    const d = jpeg.decode(fs.readFileSync(f), {
      useTArray: true,
      formatAsRGBA: true,
      tolerantDecoding: true,
      maxResolutionInMP: 200,
      maxMemoryUsageInMB: 2048
    })
    if (d.width > 0) sampleOk += 1
  } catch {}
}

stats.bad = bad.length
stats.mislabeled = mislabeled.length
stats.sampleDecode = `${sampleOk}/${sample.length}`
fs.writeFileSync(outJson, JSON.stringify({ stats, bad, mislabeled }, null, 2))
console.log(JSON.stringify(stats))
if (bad.length) {
  console.log('bad sample:', bad.slice(0, 8).map((b) => `${b.file}(${(b.size / 1024).toFixed(0)}KB)`).join(' '))
}
if (mislabeled.length) {
  console.log('mislabeled sample:', mislabeled.slice(0, 6).map((m) => `${m.file}:${m.ext}->${m.actual}`).join(' '))
}
