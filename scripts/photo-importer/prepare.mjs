import fs from 'node:fs'
import path from 'node:path'
import exifr from 'exifr'
import heicConvert from 'heic-convert'

const args = process.argv.slice(2)
const getArg = (name, fallback) => {
  const idx = args.indexOf(`--${name}`)
  return idx >= 0 && args[idx + 1] ? args[idx + 1] : fallback
}

const src = path.resolve(getArg('src', 'D:/iphone-import/raw/2026'))
const out = path.resolve(getArg('out', 'D:/iphone-import/processed'))
const IMAGE_EXT = new Set(['.heic', '.heif', '.jpg', '.jpeg', '.png', '.webp'])
const pad = (n) => String(n).padStart(2, '0')

if (!fs.existsSync(src)) {
  console.error(`源目录不存在：${src}`)
  process.exit(1)
}

const walk = (folder, outList = []) => {
  for (const entry of fs.readdirSync(folder, { withFileTypes: true })) {
    const full = path.join(folder, entry.name)
    if (entry.isDirectory()) walk(full, outList)
    else if (entry.isFile() && IMAGE_EXT.has(path.extname(entry.name).toLowerCase())) outList.push(full)
  }
  return outList
}

const sniffKind = (buf) => {
  if (buf.length >= 3 && buf[0] === 0xff && buf[1] === 0xd8) return 'jpg'
  if (buf.length >= 8 && buf[0] === 0x89 && buf[1] === 0x50 && buf[2] === 0x4e && buf[3] === 0x47) return 'png'
  if (buf.length >= 12 && buf.slice(0, 4).toString() === 'RIFF' && buf.slice(8, 12).toString() === 'WEBP') return 'webp'
  if (buf.length >= 12 && buf.slice(4, 12).toString().startsWith('ftyp')) return 'heic'
  return 'unknown'
}

const isComplete = (buf, kind) => {
  if (kind === 'jpg') {
    for (let i = buf.length - 2; i >= 2; i--) {
      if (buf[i] === 0xff && buf[i + 1] === 0xd9) return true
    }
    return false
  }
  if (kind === 'png') return buf.length > 8 && buf.slice(-8).toString('hex') === '49454e44ae426082'
  return true
}

const files = walk(src)
console.log(`发现 ${files.length} 张图片，开始处理…`)
fs.mkdirSync(out, { recursive: true })

const manifest = []
const invalid = []
let converted = 0
let renamed = 0
let exifDate = 0
let fallback = 0
let gpsCount = 0

for (const file of files) {
  const rel = path.relative(src, file)
  const monthFolder = rel.split(path.sep)[0]
  const monthMatch = /^(\d{4})(\d{2})__$/.exec(monthFolder)
  const folderYear = monthMatch ? Number(monthMatch[1]) : null
  const folderMonth = monthMatch ? Number(monthMatch[2]) : null

  let shot = null
  let gps = null
  try {
    const exif = await exifr.parse(file, { pick: ['DateTimeOriginal', 'CreateDate', 'GPSLatitude', 'GPSLongitude'] })
    shot = exif?.DateTimeOriginal || exif?.CreateDate || null
    if (exif?.GPSLatitude != null && exif?.GPSLongitude != null) {
      gps = [exif.GPSLatitude, exif.GPSLongitude]
    }
  } catch {}

  let shotDate
  if (shot) {
    shotDate = `${shot.getFullYear()}-${pad(shot.getMonth() + 1)}-${pad(shot.getDate())}`
    exifDate += 1
  } else {
    shotDate = folderYear && folderMonth ? `${folderYear}-${pad(folderMonth)}-01` : null
    fallback += 1
  }
  if (gps) gpsCount += 1

  const targetMonth = shotDate ? shotDate.slice(0, 7) : (folderYear && folderMonth ? `${folderYear}-${pad(folderMonth)}` : 'unknown')
  const targetDir = path.join(out, targetMonth)
  fs.mkdirSync(targetDir, { recursive: true })

  const buffer = fs.readFileSync(file)
  const kind = sniffKind(buffer)
  if (kind === 'unknown' || !isComplete(buffer, kind)) {
    invalid.push(rel)
    continue
  }
  const base = path.basename(file, path.extname(file))
  let targetName
  if (kind === 'heic') {
    const jpgBuffer = await heicConvert({ buffer, format: 'JPEG', quality: 0.92 })
    targetName = `${base}.jpg`
    fs.writeFileSync(path.join(targetDir, targetName), jpgBuffer)
    converted += 1
  } else {
    targetName = `${base}.${kind}`
    if (targetName.toLowerCase() !== path.basename(file).toLowerCase()) renamed += 1
    let finalName = targetName
    let dup = 2
    while (fs.existsSync(path.join(targetDir, finalName))) {
      finalName = `${base}-${dup++}.${kind}`
    }
    targetName = finalName
    fs.writeFileSync(path.join(targetDir, targetName), buffer)
  }

  manifest.push({
    file: `${targetMonth}/${targetName}`,
    shotDate,
    gps,
    source: rel
  })
}

manifest.sort((a, b) => (a.shotDate || '').localeCompare(b.shotDate || ''))

fs.writeFileSync(path.join(out, 'manifest.json'), JSON.stringify(manifest, null, 2))
console.log(`完成：${manifest.length} 张 → ${out}`)
console.log(`  EXIF 日期：${exifDate} 张，按月份兜底：${fallback} 张`)
console.log(`  HEIC 转 JPG：${converted} 张，扩展名纠正：${renamed} 张，含 GPS：${gpsCount} 张`)
if (invalid.length) {
  console.log(`  无法识别/已损坏（跳过 ${invalid.length} 张）：`)
  invalid.slice(0, 10).forEach((f) => console.log('    ' + f))
  fs.writeFileSync(path.join(out, 'invalid-files.json'), JSON.stringify(invalid, null, 2))
}
console.log('  元数据清单：' + path.join(out, 'manifest.json'))
