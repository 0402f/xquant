import fs from 'node:fs'
import path from 'node:path'
import sharp from 'sharp'

const srcDir = path.resolve(process.argv[2] || 'D:/iphone-import/processed')
const outDir = path.resolve(process.argv[3] || 'D:/iphone-import/processed-clean')

const manifest = JSON.parse(fs.readFileSync(path.join(srcDir, 'manifest.json'), 'utf8'))
console.log(`输入 ${manifest.length} 张，输出目录 ${outDir}`)
fs.mkdirSync(outDir, { recursive: true })

const outManifest = []
const failed = []
const used = new Set()

for (const entry of manifest) {
  const inPath = path.join(srcDir, entry.file)
  if (!fs.existsSync(inPath)) {
    failed.push({ file: entry.file, reason: 'missing' })
    continue
  }
  let outRel = entry.file.replace(/\.(png|webp|jpe?g)$/i, '.jpg')
  if (used.has(outRel.toLowerCase())) {
    outRel = outRel.replace(/\.jpg$/i, '-c.jpg')
  }
  used.add(outRel.toLowerCase())
  const outPath = path.join(outDir, outRel)
  fs.mkdirSync(path.dirname(outPath), { recursive: true })
  try {
    await sharp(inPath)
      .rotate()
      .jpeg({ quality: 90, chromaSubsampling: '4:2:0' })
      .toFile(outPath)
    const meta = await sharp(outPath).metadata()
    if (!meta.width || !meta.height) throw new Error('bad output')
    outManifest.push({ file: outRel, shotDate: entry.shotDate, gps: entry.gps || null, source: entry.source || null })
  } catch (e) {
    failed.push({ file: entry.file, reason: String(e.message).slice(0, 80) })
    fs.rmSync(outPath, { force: true })
  }
  if ((outManifest.length + failed.length) % 50 === 0) {
    console.log(`progress ${outManifest.length + failed.length}/${manifest.length}`)
  }
}

outManifest.sort((a, b) => (a.shotDate || '').localeCompare(b.shotDate || ''))
fs.writeFileSync(path.join(outDir, 'manifest.json'), JSON.stringify(outManifest, null, 2))
if (failed.length) fs.writeFileSync(path.join(outDir, 'failed.json'), JSON.stringify(failed, null, 2))

console.log(JSON.stringify({ ok: outManifest.length, failed: failed.length }))
if (failed.length) console.log('failed sample:', failed.slice(0, 8).map((f) => `${f.file}(${f.reason})`).join(' '))
