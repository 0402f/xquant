import { generateParticles } from './cosmosGen'

const STRIDE = 16

const VERT = `
precision highp float;
attribute vec4 aG;
attribute vec4 aR;
attribute vec4 aP;
attribute vec4 aS;

uniform float uTime;
uniform float uProg;
uniform float uIntro;
uniform float uAspect;
uniform float uViewH;
uniform float uCam;
uniform float uScale;
uniform vec2  uTilt;
uniform vec3  uMouse;
uniform vec3  uRipple[16];
uniform vec2  uOffG;
uniform vec2  uOffR;
uniform vec2  uOffP;
uniform float uGain;

varying vec3 vColor;
varying float vAlpha;

const float PI = 3.14159265;
const float FOCAL = 1.6;
const float PLANET = 1.15;

mat3 rotX(float a) { float c = cos(a), s = sin(a); return mat3(1., 0., 0., 0., c, s, 0., -s, c); }
mat3 rotY(float a) { float c = cos(a), s = sin(a); return mat3(c, 0., -s, 0., 1., 0., s, 0., c); }
mat3 rotZ(float a) { float c = cos(a), s = sin(a); return mat3(c, s, 0., -s, c, 0., 0., 0., 1.); }

vec3 coreCol() { return vec3(1.0, 0.62, 0.29); }
vec3 armCol()  { return vec3(0.27, 0.56, 1.0); }
vec3 coolCol() { return vec3(0.56, 0.91, 1.0); }

void galaxyForm(out vec3 p, out vec3 col, out float br) {
  float kind = floor(aG.w);
  float bright = fract(aG.w);
  float r = aG.x;
  float a = aG.y - uTime * (0.085 + 0.06 / (r + 0.35));
  p = vec3(r * cos(a), aG.z, r * sin(a));
  p = rotZ(0.48) * rotX(0.57) * p * 1.32;
  vec3 arm = mix(armCol(), coolCol(), 0.5 + 0.5 * sin(2.0 * a + r));
  col = mix(coreCol(), arm, smoothstep(0.0, 1.3, r));
  br = bright;
  if (kind > 2.5) {
    col = vec3(0.42, 0.9, 1.0);
  } else if (kind > 1.5) {
    col = mix(col, vec3(0.32, 0.42, 0.78), 0.55);
  }
}

float ridgeProfile(float x) {
  float h = pow(abs(sin(x * 0.95 + 0.7)), 0.62) * 0.85;
  h += pow(abs(sin(x * 2.1 + 2.6)), 0.9) * 0.32;
  h += 0.12 * sin(x * 4.3 + 1.2);
  return h;
}

void ridgeForm(out vec3 p, out vec3 col, out float br) {
  float x = aR.x;
  float depth = aR.y;
  float h = ridgeProfile(x) * (0.5 + 0.6 * (1.0 - depth));
  h += 0.05 * sin(x * 2.2 + uTime * 0.35 + depth * 5.0);
  p = vec3(x, -0.95 + h * 1.15 + aR.z, mix(-1.7, 1.1, depth));
  float crest = smoothstep(0.25, 1.0, h);
  vec3 low = vec3(0.14, 0.32, 0.24);
  vec3 high = vec3(0.98, 0.80, 0.50);
  col = mix(low, high, crest * (0.55 + 0.45 * (1.0 - depth)));
  br = aR.w * (0.22 + 1.5 * crest);
}

float occludedByPlanet(vec3 p) {
  return step(0.0, p.z) * (1.0 - smoothstep(0.97, 1.03, length(p.xy)));
}

void planetForm(out vec3 p, out vec3 col, out float br, out float vis) {
  float kind = floor(aP.w);
  float b = fract(aP.w);
  mat3 axis = rotZ(0.52) * rotX(0.52);
  vec3 L = normalize(vec3(-0.8, 0.38, -0.48));
  vis = 1.0;
  if (kind < 3.5) {
    float rad = length(aP.xyz);
    vec3 n = axis * (rotY(uTime * 0.22) * (aP.xyz / rad));
    p = n * rad;
    float facing = -n.z;
    float lit = dot(n, L);
    float day = smoothstep(-0.12, 0.4, lit);
    vis = smoothstep(-0.02, 0.2, facing);
    if (kind < 0.5) {
      col = vec3(0.2, 0.42, 0.95);
      br = b * (0.05 + 0.45 * day);
    } else if (kind < 1.5) {
      col = mix(vec3(0.5, 0.78, 1.0), vec3(0.93, 0.97, 1.0), b);
      br = b * (0.04 + 0.96 * day);
    } else if (kind < 2.5) {
      col = vec3(1.0, 0.68, 0.34);
      br = b * (1.0 - smoothstep(-0.2, 0.1, lit)) + 0.02;
    } else {
      float rim = 1.0 - abs(facing);
      col = vec3(0.45, 0.85, 1.0);
      br = b * pow(rim, 2.4) * (0.2 + 0.8 * smoothstep(-0.35, 0.5, lit));
      vis = smoothstep(-0.4, -0.12, facing);
    }
  } else if (kind < 4.5) {
    float r = aP.x;
    float a = aP.y - uTime * 0.2 * pow(r, -1.5);
    p = axis * vec3(r * cos(a), aP.z, r * sin(a));
    vis = 1.0 - occludedByPlanet(p);
    float s = dot(p, L);
    float shadow = step(s, 0.0) * (1.0 - smoothstep(0.94, 1.06, length(p - s * L)));
    col = mix(vec3(0.93, 0.83, 0.68), vec3(0.36, 0.75, 1.0), smoothstep(1.48, 2.16, r));
    br = b * (1.0 - 0.88 * shadow) * (0.9 + 0.26 * cos(a));
  } else {
    float a = aP.z + uTime * 0.6;
    p = axis * rotX(aP.y) * vec3(aP.x * cos(a), 0.0, aP.x * sin(a));
    vis = 1.0 - occludedByPlanet(p);
    col = vec3(0.45, 0.92, 1.0);
    br = 1.6;
  }
  p *= PLANET;
}

void main() {
  vec3 pos;
  vec3 col;
  float br;
  vec2 off = vec2(0.0);
  float star = aS.w;

  if (star > 0.5) {
    pos = aG.xyz;
    col = mix(vec3(0.7, 0.8, 1.0), vec3(1.0, 0.9, 0.8), aS.x);
    br = aG.w * (0.6 + 0.4 * sin(uTime * 1.7 + aS.x * 60.0));
    br *= smoothstep(0.4, 3.4, uIntro);
  } else {
    vec3 pG; vec3 cG; float bG;
    galaxyForm(pG, cG, bG);
    vec3 pR; vec3 cR; float bR;
    ridgeForm(pR, cR, bR);
    vec3 pP; vec3 cP; float bP; float vP;
    planetForm(pP, cP, bP, vP);

    float d1 = clamp(aG.x / 3.0, 0.0, 1.0) * 0.35 + aS.x * 0.15;
    float k1 = smoothstep(0.0, 1.0, clamp((uProg - d1) / 0.5, 0.0, 1.0));
    float d2 = aS.y * 0.28;
    float k2 = smoothstep(0.0, 1.0, clamp((uProg - 1.0 - d2) / 0.66, 0.0, 1.0));

    pos = mix(mix(pG, pR, k1), pP, k2);
    col = mix(mix(cG, cR, k1), cP, k2);
    br = mix(mix(bG, bR, k1), bP * vP, k2);

    float g1 = smoothstep(0.0, 1.0, clamp(uProg, 0.0, 1.0));
    float g2 = smoothstep(0.0, 1.0, clamp(uProg - 1.0, 0.0, 1.0));
    off = mix(mix(uOffG, uOffR, g1), uOffP, g2);

    float a1 = sin(PI * k1);
    float a2 = sin(PI * k2);
    float tw = a1 + a2;
    if (tw > 0.001) {
      float rl = length(pos.xz);
      float diff = 1.8 + 2.4 / (rl + 0.35) + aS.y * 0.6;
      float spin = (a1 - a2 * 0.9) * diff;
      pos = rotX(tw * 0.55) * rotY(spin) * pos;
      vec3 dir = normalize(pos + vec3(0.0001, 0.0002, 0.0));
      float swell = a1 * (0.55 + aS.x * 1.24) + a2 * (0.18 + aS.x * 0.65);
      pos += dir * swell;
      pos.y += a1 * (aS.y - 0.5) * 0.7;
      vec3 nz = vec3(
        sin(aS.x * 91.0 + uTime * 1.1),
        sin(aS.y * 77.0 + uTime * 0.9),
        sin((aS.x + aS.y) * 53.0 + uTime * 0.8)
      );
      pos += nz * (a1 * 0.26 + a2 * 0.12);
      br *= 1.0 + tw * 1.1;
      vec3 storm = mix(vec3(0.45, 0.78, 1.0), vec3(1.0, 0.72, 0.42), aS.x * a1 + (1.0 - aS.x) * a2 * 0.3);
      col = mix(col, storm, min(1.0, tw) * 0.55);
    }

    if (uIntro < 6.0) {
      float rT = length(pos.xy);
      float aT = atan(pos.y, pos.x);
      float delay = aS.y * 0.85 + clamp(aG.x / 3.0, 0.0, 1.0) * 0.75;
      float t = clamp((uIntro - 0.15 - delay) / 2.6, 0.0, 1.0);
      float e = 1.0 - pow(1.0 - t, 3.0);
      float r0 = rT + 2.6 + aS.x * 3.0;
      float rr = mix(r0, rT, e);
      float aa = aT - (2.2 + aS.x * 1.4) * (1.0 - e);
      pos.xy = vec2(cos(aa), sin(aa)) * rr;
      pos.z += (aS.y - 0.5) * 1.2 * (1.0 - e);
      br *= smoothstep(0.0, 0.3, t) * (0.35 + 0.65 * e) * (1.0 + 0.45 * sin(PI * e));
      col = mix(vec3(0.62, 0.78, 1.0), col, e * e);
    }

    pos *= uScale;
  }

  float par = star > 0.5 ? 0.25 : 1.0;
  pos = rotY(uTilt.x * 0.2 * par) * rotX(uTilt.y * 0.13 * par) * pos;

  float z = pos.z + uCam;
  if (z < 0.06) {
    gl_Position = vec4(2.0, 2.0, 0.0, 1.0);
    gl_PointSize = 0.0;
    vColor = vec3(0.0);
    vAlpha = 0.0;
    return;
  }

  vec2 ndc = pos.xy * FOCAL / z;
  ndc.x /= uAspect;
  ndc += off;

  vec2 sp = vec2(ndc.x * uAspect, ndc.y);
  vec2 dm = sp - uMouse.xy;
  float dd = dot(dm, dm);
  float mf = exp(-dd / 0.022) * uMouse.z * (1.0 - star);
  sp += dm * inversesqrt(dd + 0.00001) * mf * 0.05;
  br *= 1.0 + mf * 1.4;

  vec2 push = vec2(0.0);
  float glow = 0.0;
  for (int i = 0; i < 16; i++) {
    vec3 rp = uRipple[i];
    if (rp.z < 1.8) {
      vec2 dr = sp - rp.xy;
      float lr = length(dr);
      float q = (lr - rp.z * 1.15) / 0.07;
      float rf = exp(-q * q) * (1.0 - rp.z / 1.8) * (1.0 - star);
      push += dr / (lr + 0.0001) * rf * 0.06;
      glow += rf;
    }
  }
  sp += push;
  br *= 1.0 + min(glow, 1.5) * 2.2;
  ndc = vec2(sp.x / uAspect, sp.y);

  float size = aS.z * uViewH * 0.5 * FOCAL / z * (star > 0.5 ? 1.0 : uScale);
  float a = br;
  if (size < 1.5) {
    a *= size * size / 2.25;
    size = 1.5;
  } else if (size > 3.0) {
    a *= pow(3.0 / size, 1.5);
  }
  size = min(size, 96.0);

  gl_Position = vec4(ndc, 0.0, 1.0);
  gl_PointSize = size;
  vColor = col;
  vAlpha = a;
}
`

const FRAG = `
precision mediump float;
varying vec3 vColor;
varying float vAlpha;
uniform float uGain;
void main() {
  vec2 c = gl_PointCoord - 0.5;
  float d2 = dot(c, c) * 4.0;
  if (d2 > 1.0) discard;
  float a = exp(-d2 * 4.5) * (1.0 - d2);
  gl_FragColor = vec4(vColor * (a * vAlpha * uGain), 1.0);
}
`

const BG_VERT = `
attribute vec2 aQ;
varying vec2 vUv;
void main() {
  vUv = aQ;
  gl_Position = vec4(aQ, 0.0, 1.0);
}
`

const BG_FRAG = `
precision mediump float;
varying vec2 vUv;
uniform float uPass;
uniform float uAspect;
uniform vec2 uCenter;
uniform float uFlash;
uniform float uShock;
uniform float uShockA;
uniform float uCore;
uniform float uStreak;
uniform vec3 uTint;
void main() {
  vec2 p = vec2((vUv.x - uCenter.x) * uAspect, vUv.y - uCenter.y);
  float d = length(p);
  if (uPass < 0.5) {
    vec3 base = vec3(0.005, 0.008, 0.018);
    vec3 glow = uTint * exp(-d * d * 1.1);
    gl_FragColor = vec4(base + glow, 1.0);
    return;
  }
  vec3 c = vec3(0.0);
  c += vec3(0.85, 0.93, 1.0) * uFlash * (0.3 + 0.7 * exp(-d * d * 1.4));
  float w = 0.012 + uShock * 0.06;
  float q = (d - uShock) / w;
  float ring = exp(-q * q);
  c += vec3(0.5, 0.86, 1.0) * ring * uShockA;
  c += vec3(1.0, 0.96, 0.9) * uCore * (exp(-d * d * 1400.0) + 0.3 * exp(-d * d * 70.0));
  c += vec3(0.55, 0.82, 1.0) * uStreak * exp(-abs(p.y) * 160.0) * exp(-abs(p.x) * 1.4);
  gl_FragColor = vec4(c, 1.0);
}
`

function smoothstep01(v) {
  const t = Math.min(1, Math.max(0, v))
  return t * t * (3 - 2 * t)
}

function compile(gl, type, src) {
  const s = gl.createShader(type)
  gl.shaderSource(s, src)
  gl.compileShader(s)
  if (!gl.getShaderParameter(s, gl.COMPILE_STATUS)) {
    console.error('[cosmos] shader:', gl.getShaderInfoLog(s))
  }
  return s
}

function link(gl, vs, fs) {
  const p = gl.createProgram()
  gl.attachShader(p, compile(gl, gl.VERTEX_SHADER, vs))
  gl.attachShader(p, compile(gl, gl.FRAGMENT_SHADER, fs))
  gl.linkProgram(p)
  if (!gl.getProgramParameter(p, gl.LINK_STATUS)) {
    console.error('[cosmos] link:', gl.getProgramInfoLog(p))
  }
  return p
}

export function createCosmosField(canvas, { onReady } = {}) {
  const gl = canvas.getContext('webgl', {
    alpha: false,
    antialias: false,
    depth: false,
    stencil: false,
    premultipliedAlpha: false,
    powerPreference: 'high-performance'
  })
  if (!gl) return null

  const reduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches
  const coarse = window.matchMedia('(max-width: 768px), (pointer: coarse)').matches
  const cores = navigator.hardwareConcurrency || 4
  let total = coarse ? (cores >= 6 ? 112000 : 72000) : cores >= 8 ? 320000 : 190000
  if (reduced) total = Math.round(total * 0.5)
  let drawCount = Math.min(total, coarse ? 24000 : 64000)

  const program = link(gl, VERT, FRAG)
  const bgProgram = link(gl, BG_VERT, BG_FRAG)

  const particleBuffer = gl.createBuffer()
  gl.bindBuffer(gl.ARRAY_BUFFER, particleBuffer)
  gl.bufferData(gl.ARRAY_BUFFER, new Float32Array(4), gl.STATIC_DRAW)

  let dataReady = false
  let dataTime = performance.now()
  let worker = null
  const uploadParticles = (data) => {
    gl.bindBuffer(gl.ARRAY_BUFFER, particleBuffer)
    gl.bufferData(gl.ARRAY_BUFFER, data, gl.STATIC_DRAW)
    dataReady = true
    dataTime = performance.now()
  }
  try {
    worker = new Worker(new URL('./cosmosGenWorker.js', import.meta.url), { type: 'module' })
    worker.onmessage = (e) => {
      if (worker) worker.terminate()
      worker = null
      uploadParticles(e.data)
    }
    worker.onerror = () => {
      if (worker) worker.terminate()
      worker = null
      uploadParticles(generateParticles(total))
    }
    worker.postMessage(total)
  } catch {
    uploadParticles(generateParticles(total))
  }

  const quadBuffer = gl.createBuffer()
  gl.bindBuffer(gl.ARRAY_BUFFER, quadBuffer)
  gl.bufferData(gl.ARRAY_BUFFER, new Float32Array([-1, -1, 1, -1, -1, 1, 1, 1]), gl.STATIC_DRAW)

  const attrs = ['aG', 'aR', 'aP', 'aS'].map((n) => gl.getAttribLocation(program, n))
  const bgAttr = gl.getAttribLocation(bgProgram, 'aQ')

  const uniforms = {}
  for (const name of ['uTime', 'uProg', 'uIntro', 'uAspect', 'uViewH', 'uCam', 'uScale', 'uTilt', 'uMouse', 'uRipple', 'uOffG', 'uOffR', 'uOffP', 'uGain']) {
    uniforms[name] = gl.getUniformLocation(program, name)
  }
  const bgUniforms = {}
  for (const name of ['uPass', 'uAspect', 'uTint', 'uCenter', 'uFlash', 'uShock', 'uShockA', 'uCore', 'uStreak']) {
    bgUniforms[name] = gl.getUniformLocation(bgProgram, name)
  }

  let width = 1
  let height = 1
  let aspect = 1
  let scale = 1
  let anchors = [0, 1, 2]

  const mouse = { x: 0, y: 0, s: 0, ts: 0 }
  const tilt = { x: 0, y: 0, tx: 0, ty: 0, vx: 0, vy: 0, spring: false }
  const touch = { active: false, x0: 0, y0: 0, axis: 0 }
  const ripples = new Float32Array(48)
  for (let i = 0; i < 16; i++) ripples[i * 3 + 2] = 9

  const measure = () => {
    const vw = window.innerWidth
    const vh = window.innerHeight
    const dpr = Math.min(window.devicePixelRatio || 1, coarse ? 1.5 : 1.75)
    canvas.width = Math.round(vw * dpr)
    canvas.height = Math.round(vh * dpr)
    canvas.style.width = `${vw}px`
    canvas.style.height = `${vh}px`
    gl.viewport(0, 0, canvas.width, canvas.height)
    width = vw
    height = vh
    aspect = vw / vh
    scale = aspect < 0.9 ? Math.max(0.5, 1.1 * aspect) : 1
    const stages = Array.from(document.querySelectorAll('[data-cosmos-stage]'))
    const sy = window.scrollY
    const nextAnchors = [0, 0, 0]
    if (stages.length >= 3) {
      for (let i = 1; i < 3; i++) {
        const rect = stages[i].getBoundingClientRect()
        nextAnchors[i] = Math.max(1, rect.top + sy + Math.min(rect.height, 1.2 * vh) / 2 - vh / 2)
      }
    }
    anchors = nextAnchors
  }

  const onPointerMove = (e) => {
    if (e.pointerType !== 'mouse') return
    const t = (e.clientX / width) * 2 - 1
    const r = -(e.clientY / height * 2 - 1)
    mouse.x = t * aspect
    mouse.y = r
    mouse.ts = 1
    tilt.tx = t
    tilt.ty = r
  }
  const onPointerLeave = () => {
    mouse.ts = 0
    tilt.tx = 0
    tilt.ty = 0
  }
  const spawnRipple = (clientX, clientY) => {
    let slot = -1
    for (let i = 0; i < 16; i++) {
      if (ripples[i * 3 + 2] >= 1.8) {
        slot = i
        break
      }
    }
    if (slot < 0) return
    ripples[slot * 3] = ((clientX / width) * 2 - 1) * aspect
    ripples[slot * 3 + 1] = -(clientY / height * 2 - 1)
    ripples[slot * 3 + 2] = 0
  }
  const onPointerDown = (e) => {
    if (reduced || e.pointerType !== 'mouse') return
    spawnRipple(e.clientX, e.clientY)
  }
  const onTouchStart = (e) => {
    const t = e.touches[0]
    if (!t || e.touches.length > 1) return
    touch.active = true
    touch.x0 = t.clientX
    touch.y0 = t.clientY
    touch.axis = 0
    tilt.spring = false
  }
  const onTouchMove = (e) => {
    const t = e.touches[0]
    if (!touch.active || !t || reduced) return
    const dx = t.clientX - touch.x0
    const dy = t.clientY - touch.y0
    if (touch.axis === 0 && Math.hypot(dx, dy) > 10) {
      touch.axis = Math.abs(dx) > 1.2 * Math.abs(dy) ? 1 : 2
    }
    if (touch.axis !== 1) return
    tilt.tx = Math.max(-1.4, Math.min(1.4, dx / width * 2.6))
    tilt.ty = Math.max(-0.5, Math.min(0.5, -dy / height * 1.2))
  }
  const onTouchEnd = () => {
    if (!touch.active) return
    touch.active = false
    tilt.tx = 0
    tilt.ty = 0
    tilt.spring = true
  }
  const onContextLost = (e) => {
    e.preventDefault()
    running = false
    cancelAnimationFrame(raf)
  }

  window.addEventListener('resize', measure)
  window.addEventListener('pointermove', onPointerMove, { passive: true })
  window.addEventListener('pointerdown', onPointerDown, { passive: true })
  window.addEventListener('touchstart', onTouchStart, { passive: true })
  window.addEventListener('touchmove', onTouchMove, { passive: true })
  window.addEventListener('touchend', onTouchEnd, { passive: true })
  window.addEventListener('touchcancel', onTouchEnd, { passive: true })
  document.documentElement.addEventListener('mouseleave', onPointerLeave)
  canvas.addEventListener('webglcontextlost', onContextLost)

  measure()

  const start = performance.now()
  let last = start
  let time = 0
  let prog = -1
  let ready = false
  let running = true
  let raf = 0
  let emaMs = 16
  let frames = 0

  const frame = (now) => {
    if (!running) return
    raf = requestAnimationFrame(frame)
    const dt = Math.min(0.05, (now - last) / 1000)
    last = now
    time += dt * (reduced ? 0.35 : 1)
    const elapsed = dataReady ? (now - dataTime) / 1000 : 0

    const sy = window.scrollY
    const [a0, a1, a2] = anchors
    let target
    if (sy <= a1) target = (sy - a0) / Math.max(1, a1 - a0)
    else target = 1 + Math.min(1, (sy - a1) / Math.max(1, a2 - a1))
    prog = prog < 0 ? target : prog + (target - prog) * Math.min(1, dt * (reduced ? 10 : 3.2))

    mouse.s += (mouse.ts - mouse.s) * Math.min(1, dt * 3)
    if (tilt.spring) {
      tilt.vx += ((tilt.tx - tilt.x) * 38 - 4.2 * tilt.vx) * dt
      tilt.vy += ((tilt.ty - tilt.y) * 38 - 4.2 * tilt.vy) * dt
      tilt.x += tilt.vx * dt
      tilt.y += tilt.vy * dt
    } else {
      const rate = touch.active ? 7 : 1.8
      tilt.x += (tilt.tx - tilt.x) * Math.min(1, dt * rate)
      tilt.y += (tilt.ty - tilt.y) * Math.min(1, dt * rate)
    }
    for (let i = 0; i < 16; i++) ripples[i * 3 + 2] += dt

    if (dataReady) {
      if (elapsed < 5) {
        emaMs += (dt * 1000 - emaMs) * 0.1
        if (elapsed > 0.75 && emaMs < 21) {
          drawCount = Math.min(total, drawCount + Math.ceil(total * dt * 0.35))
        }
      } else {
        emaMs += (dt * 1000 - emaMs) * 0.05
        frames++
        if (frames >= 90) {
          frames = 0
          if (emaMs > 26 && drawCount > 40000) drawCount = Math.round(drawCount * 0.78)
        }
      }
    }

    let cam = 3.4
    let core = 0
    if (!reduced && elapsed < 4.6) {
      core = 0.26 * smoothstep01((elapsed - 1.4) / 2.2) * (1 - smoothstep01((elapsed - 3.6) / 1))
      cam = 4.1 + (3.4 - 4.1) * smoothstep01(elapsed / 4.6)
    }

    const c1 = Math.min(1, Math.max(0, prog))
    const c2 = Math.min(1, Math.max(0, prog - 1))
    const offG = aspect < 0.9 ? [0.12, 0.24] : [0.36, 0.18]
    const offR = [0, aspect < 0.9 ? -0.02 : 0.08]
    const offP = aspect < 0.9 ? [0.16, 0.32] : [0.59, 0]
    const offX = (offG[0] * (1 - c1) + offR[0] * c1) * (1 - c2) + offP[0] * c2
    const offY = (offG[1] * (1 - c1) + offR[1] * c1) * (1 - c2) + offP[1] * c2
    const tint = [
      0.018 + 0.03 * c1 * (1 - c2),
      0.03 + 0.008 * c1 * (1 - c2),
      0.07 - 0.045 * c1 * (1 - c2)
    ]

    gl.disable(gl.DEPTH_TEST)
    gl.disable(gl.BLEND)
    gl.useProgram(bgProgram)
    gl.bindBuffer(gl.ARRAY_BUFFER, quadBuffer)
    for (const a of attrs) if (a >= 0) gl.disableVertexAttribArray(a)
    gl.enableVertexAttribArray(bgAttr)
    gl.vertexAttribPointer(bgAttr, 2, gl.FLOAT, false, 0, 0)
    gl.uniform1f(bgUniforms.uPass, 0)
    gl.uniform1f(bgUniforms.uAspect, aspect)
    gl.uniform3f(bgUniforms.uTint, tint[0], tint[1], tint[2])
    gl.uniform2f(bgUniforms.uCenter, offX, offY)
    gl.drawArrays(gl.TRIANGLE_STRIP, 0, 4)

    gl.enable(gl.BLEND)
    gl.blendFunc(gl.ONE, gl.ONE)
    gl.disableVertexAttribArray(bgAttr)
    if (dataReady) {
      gl.useProgram(program)
      gl.bindBuffer(gl.ARRAY_BUFFER, particleBuffer)
      attrs.forEach((a, i) => {
        if (a < 0) return
        gl.enableVertexAttribArray(a)
        gl.vertexAttribPointer(a, 4, gl.FLOAT, false, STRIDE * 4, 16 * i)
      })
      gl.uniform1f(uniforms.uTime, time)
      gl.uniform1f(uniforms.uProg, prog)
      gl.uniform1f(uniforms.uIntro, reduced ? 99 : elapsed)
      gl.uniform1f(uniforms.uAspect, aspect)
      gl.uniform1f(uniforms.uViewH, canvas.height)
      gl.uniform1f(uniforms.uCam, cam)
      gl.uniform1f(uniforms.uScale, scale)
      gl.uniform2f(uniforms.uTilt, tilt.x, tilt.y)
      gl.uniform3f(uniforms.uMouse, mouse.x, mouse.y, mouse.s)
      gl.uniform3fv(uniforms.uRipple, ripples)
      gl.uniform2f(uniforms.uOffG, offG[0], offG[1])
      gl.uniform2f(uniforms.uOffR, offR[0], offR[1])
      gl.uniform2f(uniforms.uOffP, offP[0], offP[1])
      gl.uniform1f(uniforms.uGain, 0.78 * Math.sqrt(220000 / Math.max(1, drawCount)) * (coarse ? 1.15 : 1))
      gl.drawArrays(gl.POINTS, 0, Math.max(0, Math.min(drawCount, total)))
      if (!ready) {
        ready = true
        if (onReady) onReady()
      }
    }

    if (core > 0.002) {
      for (const a of attrs) if (a >= 0) gl.disableVertexAttribArray(a)
      gl.useProgram(bgProgram)
      gl.bindBuffer(gl.ARRAY_BUFFER, quadBuffer)
      gl.enableVertexAttribArray(bgAttr)
      gl.vertexAttribPointer(bgAttr, 2, gl.FLOAT, false, 0, 0)
      gl.uniform1f(bgUniforms.uPass, 1)
      gl.uniform1f(bgUniforms.uFlash, 0)
      gl.uniform1f(bgUniforms.uShock, 0)
      gl.uniform1f(bgUniforms.uShockA, 0)
      gl.uniform1f(bgUniforms.uCore, core)
      gl.uniform1f(bgUniforms.uStreak, 0)
      gl.drawArrays(gl.TRIANGLE_STRIP, 0, 4)
      gl.disableVertexAttribArray(bgAttr)
    }
  }
  raf = requestAnimationFrame(frame)

  return {
    destroy() {
      running = false
      cancelAnimationFrame(raf)
      if (worker) worker.terminate()
      worker = null
      window.removeEventListener('resize', measure)
      window.removeEventListener('pointermove', onPointerMove)
      window.removeEventListener('pointerdown', onPointerDown)
      window.removeEventListener('touchstart', onTouchStart)
      window.removeEventListener('touchmove', onTouchMove)
      window.removeEventListener('touchend', onTouchEnd)
      window.removeEventListener('touchcancel', onTouchEnd)
      document.documentElement.removeEventListener('mouseleave', onPointerLeave)
      canvas.removeEventListener('webglcontextlost', onContextLost)
      gl.deleteBuffer(particleBuffer)
      gl.deleteBuffer(quadBuffer)
      gl.deleteProgram(program)
      gl.deleteProgram(bgProgram)
    }
  }
}
