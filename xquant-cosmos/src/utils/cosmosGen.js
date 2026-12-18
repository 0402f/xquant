export const STRIDE = 16

function gauss() {
  let u = 0
  let v = 0
  while (u === 0) u = Math.random()
  while (v === 0) v = Math.random()
  return Math.sqrt(-2 * Math.log(u)) * Math.cos(2 * Math.PI * v)
}

function randomDirection() {
  const z = 2 * Math.random() - 1
  const a = Math.random() * Math.PI * 2
  const r = Math.sqrt(1 - z * z)
  return [r * Math.cos(a), z, r * Math.sin(a)]
}

function hash3i(x, y, z) {
  let h = Math.imul(x, 0x165667b1) ^ Math.imul(y, 0x27d4eb2f) ^ Math.imul(z, 0x55dee2e9)
  h = Math.imul(h ^ (h >>> 13), 0x4bf19f61)
  return ((h ^ (h >>> 16)) >>> 0) / 0xffffffff
}

function noise3(x, y, z) {
  const xi = Math.floor(x)
  const yi = Math.floor(y)
  const zi = Math.floor(z)
  const xf = x - xi
  const yf = y - yi
  const zf = z - zi
  const u = xf * xf * (3 - 2 * xf)
  const v = yf * yf * (3 - 2 * yf)
  const w = zf * zf * (3 - 2 * zf)
  const mix = (a, b, t) => a + (b - a) * t
  return mix(
    mix(
      mix(hash3i(xi, yi, zi), hash3i(xi + 1, yi, zi), u),
      mix(hash3i(xi, yi + 1, zi), hash3i(xi + 1, yi + 1, zi), u),
      v
    ),
    mix(
      mix(hash3i(xi, yi, zi + 1), hash3i(xi + 1, yi, zi + 1), u),
      mix(hash3i(xi, yi + 1, zi + 1), hash3i(xi + 1, yi + 1, zi + 1), u),
      v
    ),
    w
  )
}

function fbm(x, y, z) {
  let sum = 0
  let amp = 0.5
  let freq = 1
  for (let o = 0; o < 5; o++) {
    sum += amp * noise3(x * freq + 11.3, y * freq + 4.7, z * freq + 8.1)
    freq *= 2.03
    amp *= 0.5
  }
  return sum
}

const pack = (kind, b) => kind + Math.min(0.999, Math.max(0.001, b))

function buildGalaxyAttrs(count) {
  const out = new Float32Array(count * 4)
  for (let i = 0; i < count; i++) {
    const p = i * 4
    const m = Math.random()
    let n
    let h
    let z
    let kind
    let b
    if (m < 0.065) {
      n = 0.17 * Math.abs(gauss())
      h = Math.random() * Math.PI * 2
      z = 0.075 * gauss() * Math.max(0.15, 1 - n / 0.45)
      kind = 0
      b = 0.55 + 0.45 * Math.random()
    } else if (m < 0.65) {
      const spur = Math.random() < 0.28
      const base = (Math.random() < 0.5 ? 0 : Math.PI) + (spur ? 0.5 * Math.PI : 0)
      const rr = Math.pow(Math.random(), 0.75)
      n = 0.14 + rr * (spur ? 2.1 : 2.65)
      const arm = Math.floor(5 * Math.random()) - 2
      const dust = !spur && arm === 0 && Math.random() < 0.45
      const fa = arm * (0.055 + 0.14 * rr) + 0.08 * Math.sin(3 * n + arm)
      h = base + 2.15 * Math.log1p(2.8 * n) + fa + gauss() * (dust ? 0.018 : 0.055)
      n *= 1 + 0.018 * gauss()
      z = 0.09 * rr * Math.sin(2 * h + n) + gauss() * (0.015 + 0.035 * rr)
      kind = dust ? 3 : 1
      b = dust ? 0.8 + 0.2 * Math.random() : (spur ? 0.2 : 0.38) + 0.4 * Math.random()
    } else if (m < 0.85) {
      n = Math.min(1.95, -(0.5 * Math.log(1 - 0.98 * Math.random())))
      h = Math.random() * Math.PI * 2
      z = 0.03 * gauss()
      kind = 2
      b = 0.2 + 0.28 * Math.random()
    } else {
      n = 0.55 + 2.6 * Math.random()
      h = Math.random() * Math.PI * 2
      z = gauss() * (0.18 + 0.13 * n)
      kind = 2
      b = 0.14 + 0.28 * Math.random()
    }
    out[p] = 1.55 * n
    out[p + 1] = h
    out[p + 2] = 1.55 * z
    out[p + 3] = pack(kind, b)
  }
  return out
}

function buildRidgeAttrs(count) {
  const out = new Float32Array(count * 4)
  for (let i = 0; i < count; i++) {
    const p = i * 4
    out[p] = (Math.random() * 2 - 1) * 3.3
    out[p + 1] = Math.random()
    out[p + 2] = gauss() * 0.035 + (Math.random() < 0.05 ? Math.random() * 0.35 : 0)
    out[p + 3] = 0.35 + Math.random() * 0.65
  }
  return out
}

function buildPlanetAttrs(count) {
  const out = new Float32Array(count * 4)
  const samples = new Float32Array(3000)
  for (let i = 0; i < 3000; i++) {
    const [x, y, z] = randomDirection()
    samples[i] = fbm(x * 1.7, y * 1.7, z * 1.7)
  }
  samples.sort()
  const thr = samples[Math.floor(0.6 * samples.length)]
  const ringCount = Math.round(0.34 * count)
  const atmoCount = Math.round(0.09 * count)
  const surfaceCount = count - 12 - ringCount - atmoCount
  let f = 0
  const put = (x, y, z, w) => {
    out[f++] = x
    out[f++] = y
    out[f++] = z
    out[f++] = w
  }
  let accepted = 0
  while (accepted < surfaceCount) {
    const [x, y, z] = randomDirection()
    const nv = fbm(x * 1.7, y * 1.7, z * 1.7)
    const polar = Math.abs(y) > 0.9
    const land = nv > thr || polar
    if (!land && Math.random() > 0.3) continue
    accepted++
    if (land) {
      const city = !polar && Math.random() < 0.07
      const b = polar ? 0.85 : 0.5 + 0.5 * Math.min(1, (nv - thr) * 7)
      put(x * 1.006, y * 1.006, z * 1.006, pack(city ? 2 : 1, city ? 0.6 + 0.4 * Math.random() : b))
    } else {
      put(x, y, z, pack(0, 0.35 + 0.4 * Math.random()))
    }
  }
  for (let j = 0; j < atmoCount; j++) {
    const [x, y, z] = randomDirection()
    const r = 1.012 + 0.09 * Math.pow(Math.random(), 2)
    put(x * r, y * r, z * r, pack(3, 0.4 + 0.6 * Math.random()))
  }
  for (let j = 0; j < ringCount; j++) {
    const t = Math.random()
    const r = t < 0.16 ? 1.23 + 0.21 * Math.random()
      : t < 0.75 ? 1.5 + 0.43 * Math.random()
        : t < 0.94 ? 2.04 + 0.2 * Math.random()
          : 2.37 + 0.38 * Math.random()
    const b = 0.32 + 0.68 * Math.pow(0.5 + 0.5 * Math.cos(68 * r + Math.sin(19 * r)), 2)
    put(r, Math.random() * Math.PI * 2, gauss() * (t < 0.94 ? 0.009 : 0.052), pack(4, b))
  }
  for (let j = 0; j < 12; j++) {
    put(2.35 + 0.4 * Math.random(), (Math.random() - 0.5) * 1.4, Math.random() * Math.PI * 2, pack(5, 0.95))
  }
  return out
}

function sortIndices(buf, n, key) {
  const idx = new Uint32Array(n)
  for (let i = 0; i < n; i++) idx[i] = i
  idx.sort((a, b) => buf[a * 4 + key] - buf[b * 4 + key])
  return idx
}

function shuffleIndices(n) {
  const idx = new Uint32Array(n)
  for (let i = 0; i < n; i++) idx[i] = i
  for (let i = n - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1))
    const t = idx[i]
    idx[i] = idx[j]
    idx[j] = t
  }
  return idx
}

export function generateParticles(count) {
  const starCount = Math.round(0.08 * count)
  const bound = count - starCount
  const galaxy = buildGalaxyAttrs(bound)
  const ridge = buildRidgeAttrs(bound)
  const planet = buildPlanetAttrs(bound)
  const galOrder = sortIndices(galaxy, bound, 0)
  const ridgeOrder = sortIndices(ridge, bound, 0)
  const planetOrder = shuffleIndices(bound)
  const slot = shuffleIndices(count)
  const data = new Float32Array(count * STRIDE)
  for (let a = 0; a < count; a++) {
    const o = a * STRIDE
    const t = slot[a]
    if (t < bound) {
      const g = galOrder[t] * 4
      const r = ridgeOrder[t] * 4
      const pl = planetOrder[t] * 4
      data[o] = galaxy[g]
      data[o + 1] = galaxy[g + 1]
      data[o + 2] = galaxy[g + 2]
      data[o + 3] = galaxy[g + 3]
      data[o + 4] = ridge[r]
      data[o + 5] = ridge[r + 1]
      data[o + 6] = ridge[r + 2]
      data[o + 7] = ridge[r + 3]
      data[o + 8] = planet[pl]
      data[o + 9] = planet[pl + 1]
      data[o + 10] = planet[pl + 2]
      data[o + 11] = planet[pl + 3]
      data[o + 12] = Math.random()
      data[o + 13] = Math.random()
      data[o + 14] = (0.0055 + 0.006 * Math.random()) * (Math.random() < 0.012 ? 5 : 1)
      data[o + 15] = 0
    } else {
      const z = 2.5 + 12 * Math.random()
      const s = z + 3.4
      data[o] = (2 * Math.random() - 1) * s * 1.25
      data[o + 1] = (2 * Math.random() - 1) * s * 0.75
      data[o + 2] = z
      data[o + 3] = 0.15 + 0.85 * Math.pow(Math.random(), 5)
      data[o + 12] = Math.random()
      data[o + 13] = Math.random()
      data[o + 14] = 0.012 + 0.03 * Math.pow(Math.random(), 3)
      data[o + 15] = 1
    }
  }
  return data
}
