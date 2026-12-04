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

const files = walk(src)
console.log(`发现 ${files.length} 张图片，开始处理…`)
fs.mkdirSync(out, { recursive: true })

const manifest = []
let converted = 0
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

  const ext = path.extname(file).toLowerCase()
  const base = path.basename(file, path.extname(file))
  let targetName = path.basename(file)
  if (ext === '.heic' || ext === '.heif') {
    const buffer = await heicConvert({ buffer: fs.readFileSync(file), format: 'JPEG', quality: 0.92 })
    targetName = `${base}.jpg`
    fs.writeFileSync(path.join(targetDir, targetName), buffer)
    converted += 1
  } else {
    fs.copyFileSync(file, path.join(targetDir, targetName))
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
console.log(`  HEIC 转 JPG：${converted} 张，含 GPS：${gpsCount} 张`)
console.log('  元数据清单：' + path.join(out, 'manifest.json'))
