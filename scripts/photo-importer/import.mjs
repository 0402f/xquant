import fs from 'node:fs'
import path from 'node:path'
import readline from 'node:readline'
import exifr from 'exifr'
import heicConvert from 'heic-convert'

const args = process.argv.slice(2)
const getArg = (name, fallback) => {
  const idx = args.indexOf(`--${name}`)
  return idx >= 0 && args[idx + 1] ? args[idx + 1] : fallback
}
const hasFlag = (name) => args.includes(`--${name}`)

const dir = path.resolve(getArg('dir', '.'))
const year = String(getArg('year', new Date().getFullYear()))
const base = getArg('base', 'https://ridge.jiewei.cloud').replace(/\/$/, '')
const username = getArg('user', 'admin')
const limit = Number(getArg('limit', '0')) || Infinity
const dryRun = hasFlag('dry-run')
const skipExisting = hasFlag('skip-existing')
const concurrency = Math.max(1, Number(getArg('concurrency', '2')) || 2)
const manifestPath = path.join(dir, '.xquant-imported.json')

const IMAGE_EXT = new Set(['.heic', '.heif', '.jpg', '.jpeg'])

if (!fs.existsSync(dir) || !fs.statSync(dir).isDirectory()) {
  console.error(`照片文件夹不存在：${dir}`)
  process.exit(1)
}

const manifest = fs.existsSync(manifestPath)
  ? JSON.parse(fs.readFileSync(manifestPath, 'utf8'))
  : {}

const saveManifest = () => fs.writeFileSync(manifestPath, JSON.stringify(manifest, null, 2))

function walk(folder, out = []) {
  for (const entry of fs.readdirSync(folder, { withFileTypes: true })) {
    const full = path.join(folder, entry.name)
    if (entry.isDirectory()) walk(full, out)
    else if (entry.isFile() && IMAGE_EXT.has(path.extname(entry.name).toLowerCase())) out.push(full)
  }
  return out
}

function askPassword(question) {
  const rl = readline.createInterface({ input: process.stdin, output: process.stdout, terminal: true })
  process.stdout.write(question)
  const muted = rl.output
  muted._writeToOutput = () => {}
  return new Promise((resolve) => {
    rl.question('', (answer) => {
      rl.close()
      process.stdout.write('\n')
      resolve(answer)
    })
    rl.output._writeToOutput = (str) => {
      if (str.includes('\n')) process.stdout.write('\n')
    }
  })
}

async function api(url, options = {}) {
  const res = await fetch(`${base}${url}`, options)
  const text = await res.text()
  let body
  try {
    body = JSON.parse(text)
  } catch {
    throw new Error(`接口返回异常（${res.status}）：${text.slice(0, 120)}`)
  }
  if (body.code !== 200) throw new Error(body.message || `接口错误（${res.status}）`)
  return body.data
}

async function login() {
  const password = process.env.XQ_PASS || (await askPassword(`后台密码（${username}）：`))
  return api('/api/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, password })
  }).then((data) => data.token)
}

const pad = (n) => String(n).padStart(2, '0')
const dateKey = (d) => `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`

async function main() {
  console.log(`扫描目录：${dir}`)

  const preparedFile = path.join(dir, 'manifest.json')
  const prepared = fs.existsSync(preparedFile)
    ? JSON.parse(fs.readFileSync(preparedFile, 'utf8'))
    : null

  const candidates = []
  let skippedYear = 0
  let skippedDone = 0

  if (prepared) {
    console.log(`使用预处理清单：${preparedFile}（${prepared.length} 张）`)
    for (const entry of prepared) {
      const file = path.join(dir, entry.file)
      if (!fs.existsSync(file)) continue
      if (entry.shotDate && !entry.shotDate.startsWith(`${year}-`)) {
        skippedYear += 1
        continue
      }
      const stat = fs.statSync(file)
      if (manifest[entry.file] && manifest[entry.file].size === stat.size) {
        skippedDone += 1
        continue
      }
      candidates.push({ file, key: entry.file, shotDate: entry.shotDate, video: entry.video || '' })
    }
  } else {
    const files = walk(dir)
    console.log(`发现 ${files.length} 个图片文件（heic/heif/jpg/jpeg）`)
    for (const file of files) {
      const stat = fs.statSync(file)
      const key = path.relative(dir, file)
      if (manifest[key] && manifest[key].size === stat.size) {
        skippedDone += 1
        continue
      }
      let shot = null
      try {
        const exif = await exifr.parse(file, { pick: ['DateTimeOriginal', 'CreateDate', 'Make', 'Model'] })
        shot = exif?.DateTimeOriginal || exif?.CreateDate || null
      } catch {}
      if (!shot) shot = stat.mtime
      if (String(shot.getFullYear()) !== year) {
        skippedYear += 1
        continue
      }
      candidates.push({ file, key, shot })
    }
  }

  console.log(`待导入 ${candidates.length} 张（跳过：已导入 ${skippedDone}，非 ${year} 年 ${skippedYear}）`)
  let existingKeys = null
  if (skipExisting) {
    try {
      const password = process.env.XQ_PASS || (await askPassword(`后台密码（${username}）：`))
      const loginData = await api('/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password })
      })
      const rows = await api('/api/admin/gallery/photos', {
        headers: { Authorization: `Bearer ${loginData.token}` }
      })
      existingKeys = new Set(rows.map((r) => `${r.title}|${r.shotDate || ''}`))
      console.log(`已存在照片 ${rows.length} 张，将跳过同名同日期记录`)
    } catch (e) {
      console.error('读取现有照片失败：' + e.message)
      process.exit(1)
    }
  }
  const shotOf = (item) => item.shotDate || dateKey(item.shot)
  if (existingKeys) {
    const before = candidates.length
    for (let i = candidates.length - 1; i >= 0; i--) {
      const c = candidates[i]
      const title = path.basename(c.file, path.extname(c.file))
      const key = `${title}|${shotOf(c)}`
      if (existingKeys.has(key)) candidates.splice(i, 1)
    }
    if (before !== candidates.length) console.log(`按已存在记录跳过 ${before - candidates.length} 张`)
  }
  if (dryRun || !candidates.length) {
    for (const item of candidates.slice(0, 20)) {
      console.log(`  [dry-run] ${path.basename(item.file)} → ${shotOf(item)}`)
    }
    if (candidates.length > 20) console.log(`  … 共 ${candidates.length} 张`)
    return
  }

  const token = await login()
  const auth = { Authorization: `Bearer ${token}` }
  const todo = candidates.slice(0, limit === Infinity ? candidates.length : limit)
  console.log(`开始导入 ${todo.length} 张 → ${base}`)

  let ok = 0
  let failed = 0
  let cursor = 0

  const worker = async (workerNo) => {
    while (cursor < todo.length) {
      const item = todo[cursor++]
      const name = path.basename(item.file)
      try {
        let buffer = fs.readFileSync(item.file)
        let uploadName = name
        let ext = path.extname(name).toLowerCase()
        if (ext === '.heic' || ext === '.heif') {
          buffer = await heicConvert({ buffer, format: 'JPEG', quality: 0.92 })
          uploadName = name.replace(/\.(heic|heif)$/i, '.jpg')
          ext = '.jpg'
        }
        const mime = ext === '.png' ? 'image/png' : ext === '.webp' ? 'image/webp' : 'image/jpeg'
        const form = new FormData()
        form.append('file', new Blob([buffer], { type: mime }), uploadName)
        form.append('module', 'gallery')
        const record = await api('/api/files/upload', { method: 'POST', headers: auth, body: form })

        let videoUrl = ''
        if (item.video) {
          const videoPath = path.join(dir, item.video)
          if (fs.existsSync(videoPath)) {
            const vform = new FormData()
            vform.append('file', new Blob([fs.readFileSync(videoPath)], { type: 'video/mp4' }), path.basename(videoPath))
            vform.append('module', 'gallery')
            const vrecord = await api('/api/files/upload', { method: 'POST', headers: auth, body: vform })
            videoUrl = vrecord.url
          }
        }

        const created = await api('/api/admin/gallery/photos', {
          method: 'POST',
          headers: { ...auth, 'Content-Type': 'application/json' },
          body: JSON.stringify({
            title: name.replace(/\.[^.]+$/, ''),
            description: '',
            location: '',
            shotDate: item.shotDate || dateKey(item.shot),
            imageUrl: record.url,
            videoUrl,
            status: 1
          })
        })
        manifest[item.key] = { size: fs.statSync(item.file).size, id: created.id, url: record.url, importedAt: new Date().toISOString() }
        saveManifest()
        ok += 1
        console.log(`[${ok + failed}/${todo.length}] ✔ ${name} → ${item.shotDate || dateKey(item.shot)}`)
      } catch (e) {
        failed += 1
        console.warn(`[${ok + failed}/${todo.length}] ✘ ${name}：${e.message}`)
      }
    }
  }

  await Promise.all(Array.from({ length: Math.min(concurrency, todo.length) }, (_, i) => worker(i)))
  console.log(`\n完成：成功 ${ok}，失败 ${failed}。已导入记录保存在 ${manifestPath}`)
  if (failed) process.exitCode = 1
}

main().catch((e) => {
  console.error('导入失败：', e.message)
  process.exit(1)
})
