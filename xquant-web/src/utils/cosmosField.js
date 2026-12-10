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
uniform vec3  uRipple[8];
uniform vec2  uOffG;
uniform vec2  uOffR;
uniform vec2  uOffP;
uniform float uGain;

varying vec3 vColor;
varying float vAlpha;

const float PI = 3.14159265;
const float FOCAL = 1.6;

mat3 rotX(float a) { float c = cos(a), s = sin(a); return mat3(1., 0., 0., 0., c, s, 0., -s, c); }
mat3 rotY(float a) { float c = cos(a), s = sin(a); return mat3(c, 0., -s, 0., 1., 0., s, 0., c); }
mat3 rotZ(float a) { float c = cos(a), s = sin(a); return mat3(c, s, 0., -s, c, 0., 0., 0., 1.); }

vec3 coreCol() { return vec3(1.0, 0.70, 0.36); }
vec3 armCol()  { return vec3(0.50, 0.86, 0.60); }
vec3 coolCol() { return vec3(0.52, 0.76, 1.0); }

void galaxyForm(out vec3 p, out vec3 col, out float br) {
  float kind = floor(aG.w);
  float bright = fract(aG.w);
  float r = aG.x;
  float a = aG.y - uTime * (0.07 + 0.05 / (r + 0.35));
  p = vec3(r * cos(a), aG.z, r * sin(a));
  p = rotZ(0.44) * rotX(0.52) * p * 1.35;
  vec3 arm = mix(armCol(), coolCol(), 0.5 + 0.5 * sin(2.3 * a + r * 1.4));
  col = mix(coreCol(), arm, smoothstep(0.15, 1.5, r));
  br = bright;
  if (kind > 2.5) {
    col = vec3(0.95, 0.55, 0.30);
    br *= 0.5;
  } else if (kind > 1.5) {
    col = mix(col, vec3(0.40, 0.60, 0.50), 0.45);
    br *= 0.75;
  }
}

float ridgeProfile(float x) {
  float h = pow(abs(sin(x * 0.95 + 0.7)), 0.62) * 0.85;
  h += pow(abs(sin(x * 2.1 + 2.6)), 0.9) * 0.32;
  h += 0.12 * sin(x * 4.3 + 1.2);
  return h;
}

float hash3(vec3 p) {
  p = fract(p * 0.3183099 + vec3(0.1, 0.2, 0.3));
  p *= 17.0;
  return fract(p.x * p.y * p.z * (p.x + p.y + p.z));
}

float noise3(vec3 x) {
  vec3 i = floor(x);
  vec3 f = fract(x);
  f = f * f * (3.0 - 2.0 * f);
  return mix(
    mix(mix(hash3(i), hash3(i + vec3(1., 0., 0.)), f.x),
        mix(hash3(i + vec3(0., 1., 0.)), hash3(i + vec3(1., 1., 0.)), f.x), f.y),
    mix(mix(hash3(i + vec3(0., 0., 1.)), hash3(i + vec3(1., 0., 1.)), f.x),
        mix(hash3(i + vec3(0., 1., 1.)), hash3(i + vec3(1., 1., 1.)), f.x), f.y),
    f.z);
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
  float seed = fract(aP.w);
  mat3 axis = rotZ(0.5) * rotX(0.5);
  vec3 L = normalize(vec3(-0.8, 0.38, -0.48));
  vis = 1.0;
  if (kind < 0.5) {
    float rad = length(aP.xyz);
    vec3 n = axis * (rotY(uTime * 0.18) * (aP.xyz / rad));
    p = n * rad;
    float facing = -n.z;
    float lit = dot(n, L);
    float day = smoothstep(-0.12, 0.4, lit);
    vis = smoothstep(-0.02, 0.2, facing);
    float continent = noise3(n * 3.4 + vec3(seed * 7.0));
    continent += 0.5 * noise3(n * 7.1 - vec3(seed * 3.0));
    float land = smoothstep(0.72, 0.98, continent);
    vec3 seaCol = vec3(0.18, 0.45, 0.92);
    vec3 landCol = vec3(0.88, 0.94, 0.98);
    col = mix(seaCol, landCol, land);
    br = seed * (0.10 + 0.95 * day);
    br *= (0.55 + 0.45 * land);
    if (lit < -0.05 && seed > 0.93) {
      col = vec3(1.0, 0.68, 0.34);
      br = 0.55 + 0.45 * seed;
    }
  } else if (kind < 1.5) {
    float r = aP.x;
    float a = aP.y - uTime * 0.22 * pow(r, -1.5);
    p = axis * vec3(r * cos(a), aP.z, r * sin(a));
    float s = dot(p, L);
    float shadow = step(s, 0.0) * (1.0 - smoothstep(0.94, 1.06, length(p - s * L)));
    float bands = 0.6 + 0.4 * sin(r * 43.0 + seed * 12.0);
    vec3 inner = vec3(0.94, 0.85, 0.70);
    vec3 outer = vec3(0.42, 0.78, 1.0);
    col = mix(inner, outer, smoothstep(1.45, 2.3, r)) * bands;
    float occ = occludedByPlanet(p);
    br = (0.3 + 0.5 * seed) * bands * (1.0 - 0.85 * shadow) * (1.0 - occ);
  } else if (kind < 2.5) {
    p = axis * normalize(aP.xyz) * 1.018;
    float rim = 1.0 - abs(p.z);
    col = vec3(0.5, 0.86, 1.0);
    br = (0.3 + 0.5 * seed) * pow(rim, 3.2) * 2.0;
    vis = smoothstep(-0.35, 0.05, p.z);
  } else {
    float r = aP.x;
    float a = aP.y + uTime * 0.35 * pow(r, -1.4);
    p = vec3(r * cos(a), aP.z, r * sin(a));
    float occ = occludedByPlanet(p);
    col = vec3(0.98, 0.88, 0.62);
    br = 0.8 * seed * (1.0 - occ);
  }
  p *= 1.38;
}

void main() {
  vec3 pos;
  vec3 col;
  float br;
  vec2 off = vec2(0.0);
  float star = aS.w;

  if (star > 0.5) {
    pos = aG.xyz;
    col = mix(vec3(0.72, 0.80, 1.0), vec3(1.0, 0.90, 0.78), aS.y);
    br = aS.z * (0.5 + 0.5 * sin(uTime * 1.5 + aS.x * 57.0));
    br *= smoothstep(0.3, 2.5, uIntro);
  } else {
    vec3 pG; vec3 cG; float bG;
    galaxyForm(pG, cG, bG);
    vec3 pR; vec3 cR; float bR;
    ridgeForm(pR, cR, bR);
    vec3 pP; vec3 cP; float bP; float vP;
    planetForm(pP, cP, bP, vP);

    float d1 = clamp(aG.x / 3.2, 0.0, 1.0) * 0.30 + aS.x * 0.16;
    float k1 = smoothstep(0.0, 1.0, clamp((uProg - d1) / 0.52, 0.0, 1.0));
    float d2 = aS.y * 0.26;
    float k2 = smoothstep(0.0, 1.0, clamp((uProg - 1.0 - d2) / 0.60, 0.0, 1.0));

    pos = mix(mix(pG, pR, k1), pP, k2);
    col = mix(mix(cG, cR, k1), cP, k2);
    br = mix(mix(bG, bR, k1), bP * vP, k2);

    float g1 = smoothstep(0.0, 1.0, clamp(uProg, 0.0, 1.0));
    float g2 = smoothstep(0.0, 1.0, clamp(uProg - 1.0, 0.0, 1.0));
    off = mix(mix(uOffG, uOffR, g1), uOffP, g2);

    float t1 = sin(PI * k1);
    float t2 = sin(PI * k2);
    float tw = t1 + t2;
    if (tw > 0.001) {
      float rl = length(pos.xz);
      float spin = t1 * (1.3 + 1.9 / (rl + 0.4) + aS.y * 0.5) - t2 * (0.8 + 1.2 / (rl + 0.4));
      pos = rotY(spin) * rotX(tw * 0.4) * pos;
      vec3 dir = normalize(pos + vec3(0.0001, 0.0002, 0.0));
      pos += dir * (t1 * (0.5 + aS.x * 1.1) + t2 * (0.15 + aS.x * 0.5));
      float nz = sin(aS.x * 91.0 + uTime) * sin(aS.y * 77.0 + uTime * 0.9);
      pos += dir * nz * tw * 0.08;
      br *= 1.0 + tw * 0.6;
    }

    if (uIntro < 6.0) {
      float rT = length(pos.xy);
      float aT = atan(pos.y, pos.x);
      float delay = aS.y * 0.8 + clamp(aG.x / 3.2, 0.0, 1.0) * 0.7;
      float t = clamp((uIntro - 0.15 - delay) / 2.4, 0.0, 1.0);
      float e = 1.0 - pow(1.0 - t, 3.0);
      float r0 = rT + 2.6 + aS.x * 3.0;
      float rr = mix(r0, rT, e);
      float aa = aT - (2.0 + aS.x * 1.4) * (1.0 - e);
      pos.xy = vec2(cos(aa), sin(aa)) * rr;
      pos.z += (aS.y - 0.5) * 1.1 * (1.0 - e);
      br *= smoothstep(0.0, 0.28, t) * (0.3 + 0.7 * e) * (1.0 + 0.4 * sin(PI * e));
      col = mix(vec3(0.6, 0.8, 1.0), col, e * e);
    }
  }

  pos *= uScale;
  float par = star > 0.5 ? 0.3 : 1.0;
  pos = rotY(uTilt.x * 0.22 * par) * rotX(uTilt.y * 0.14 * par) * pos;

  float z = pos.z + uCam;
  if (z < 0.07) {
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
  float mf = exp(-dd / 0.02) * uMouse.z * (1.0 - star);
  sp += dm * inversesqrt(dd + 0.0001) * mf * 0.05;
  br *= 1.0 + mf * 1.3;

  vec2 push = vec2(0.0);
  float glow = 0.0;
  for (int i = 0; i < 8; i++) {
    vec3 rp = uRipple[i];
    if (rp.z < 1.6) {
      vec2 dr = sp - rp.xy;
      float lr = length(dr);
      float q = (lr - rp.z * 1.2) / 0.08;
      float rf = exp(-q * q) * (1.0 - rp.z / 1.6) * (1.0 - star);
      push += dr / (lr + 0.0001) * rf * 0.055;
      glow += rf;
    }
  }
  sp += push;
  br *= 1.0 + min(glow, 1.4) * 1.8;
  ndc = vec2(sp.x / uAspect, sp.y);

  float size = aS.x * uViewH * 0.5 * FOCAL / z;
  float a = br;
  if (size < 1.5) {
    a *= size * size / 2.25;
    size = 1.5;
  } else if (size > 3.0) {
    a *= pow(3.0 / size, 1.5);
  }
  size = min(size, 90.0);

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
uniform float uAspect;
uniform vec3 uTint;
uniform vec2 uCenter;
void main() {
  vec2 p = vec2((vUv.x - uCenter.x) * uAspect, vUv.y - uCenter.y);
  float d = length(p);
  vec3 base = vec3(0.010, 0.018, 0.013);
  vec3 glow = uTint * 0.30 * exp(-d * d * 1.2);
  vec3 c = base + glow;
  c *= 1.0 - smoothstep(0.55, 1.45, d) * 0.4;
  gl_FragColor = vec4(c, 1.0);
}
`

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

function generateParticles(count) {
  const data = new Float32Array(count * STRIDE)
  for (let i = 0; i < count; i++) {
    const o = i * STRIDE
    if (Math.random() < 0.1) {
      const [x, y, z] = randomDirection()
      const r = 7 + Math.random() * 8
      data[o] = x * r
      data[o + 1] = y * r
      data[o + 2] = z * r
      data[o + 3] = 0
      data[o + 12] = 0.006 + Math.random() * 0.012
      data[o + 13] = Math.random()
      data[o + 14] = 0.55 + Math.random() * 0.45
      data[o + 15] = 1
      continue
    }

    const roll = Math.random()
    let gr
    let ga
    let gz
    let kind
    if (roll < 0.1) {
      gr = Math.min(0.85, Math.abs(gauss()) * 0.22)
      ga = Math.random() * Math.PI * 2
      gz = gauss() * 0.05 * (0.3 + gr)
      kind = 0
    } else if (roll < 0.68) {
      gr = 0.3 + Math.pow(Math.random(), 0.85) * 2.9
      const arm = Math.floor(Math.random() * 4)
      ga = arm * (Math.PI / 2) + 2.5 * Math.log1p(1.4 * gr) + gauss() * (0.1 + 0.05 * gr)
      gz = gauss() * (0.03 + 0.045 * (gr / 3))
      kind = 1
    } else if (roll < 0.88) {
      gr = Math.min(3.2, -Math.log(1 - Math.random() * 0.965) * 0.85)
      ga = Math.random() * Math.PI * 2
      gz = gauss() * (0.05 + 0.09 * (gr / 3.2))
      kind = 2
    } else {
      gr = 0.4 + Math.pow(Math.random(), 0.7) * 2.6
      ga = Math.random() * Math.PI * 2
      gz = gauss() * 0.12
      kind = 3
    }
    data[o] = gr
    data[o + 1] = ga
    data[o + 2] = gz
    data[o + 3] = kind + 0.3 + Math.random() * 0.7

    data[o + 4] = (Math.random() * 2 - 1) * 3.3
    data[o + 5] = Math.random()
    data[o + 6] = gauss() * 0.035 + (Math.random() < 0.05 ? Math.random() * 0.35 : 0)
    data[o + 7] = 0.35 + Math.random() * 0.65

    const pr = Math.random()
    if (pr < 0.7) {
      const [x, y, z] = randomDirection()
      const r = 0.995 + Math.random() * 0.005
      data[o + 8] = x * r
      data[o + 9] = y * r
      data[o + 10] = z * r
      data[o + 11] = Math.random() * 0.999
    } else if (pr < 0.85) {
      const band = Math.random()
      let rr
      if (band < 0.16) rr = 1.23 + Math.random() * 0.2
      else if (band < 0.72) rr = 1.5 + Math.random() * 0.45
      else if (band < 0.9) rr = 2.02 + Math.random() * 0.13
      else rr = 2.35 + Math.random() * 0.38
      const gap = rr > 1.98 && rr < 2.1 && Math.random() < 0.55
      data[o + 8] = rr
      data[o + 9] = Math.random() * Math.PI * 2
      data[o + 10] = gauss() * (band < 0.16 ? 0.004 : 0.012)
      data[o + 11] = (gap ? 0 : 1) + Math.random() * 0.999
    } else if (pr < 0.94) {
      const [x, y, z] = randomDirection()
      const r = 1.025 + Math.random() * 0.025
      data[o + 8] = x * r
      data[o + 9] = y * r
      data[o + 10] = z * r
      data[o + 11] = 2 + Math.random() * 0.999
    } else {
      data[o + 8] = 2.75 + Math.random() * 0.65
      data[o + 9] = Math.random() * Math.PI * 2
      data[o + 10] = (Math.random() - 0.5) * 0.1
      data[o + 11] = 3 + Math.random() * 0.999
    }

    data[o + 12] = 0.0055 + 0.006 * Math.random() + (Math.random() < 0.01 ? 0.02 : 0)
    data[o + 13] = Math.random()
    data[o + 14] = Math.random()
    data[o + 15] = 0
  }
  return data
}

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
  let total = coarse ? (cores >= 6 ? 110000 : 70000) : cores >= 8 ? 240000 : 150000
  if (reduced) total = Math.round(total * 0.5)
  let drawLimit = total
  let drawCount = 0

  const program = link(gl, VERT, FRAG)
  const bgProgram = link(gl, BG_VERT, BG_FRAG)

  const particleBuffer = gl.createBuffer()
  const raw = generateParticles(total)
  gl.bindBuffer(gl.ARRAY_BUFFER, particleBuffer)
  gl.bufferData(gl.ARRAY_BUFFER, raw, gl.STATIC_DRAW)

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
  for (const name of ['uAspect', 'uTint', 'uCenter']) {
    bgUniforms[name] = gl.getUniformLocation(bgProgram, name)
  }

  let width = 1
  let height = 1
  let aspect = 1
  let scale = 1
  let anchors = [0, 1, 2]

  const mouse = { x: 0, y: 0, s: 0, tx: 0, ty: 0, ts: 0 }
  const tilt = { x: 0, y: 0 }
  const ripples = new Float32Array(24)
  for (let i = 0; i < 8; i++) ripples[i * 3 + 2] = 9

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

  let touch = null
  const onPointerMove = (e) => {
    if (e.pointerType !== 'mouse') return
    const x = (e.clientX / width) * 2 - 1
    const y = -(e.clientY / height * 2 - 1)
    mouse.tx = x * aspect
    mouse.ty = y
    mouse.ts = 1
    tilt.x += (x * 0.6 - tilt.x) * 0.2
    tilt.y += (y * 0.6 - tilt.y) * 0.2
  }
  const onPointerLeave = () => {
    mouse.ts = 0
    tilt.x = 0
    tilt.y = 0
  }
  const spawnRipple = (clientX, clientY) => {
    let slot = -1
    for (let i = 0; i < 8; i++) {
      if (ripples[i * 3 + 2] >= 1.6) {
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
    if (e.pointerType === 'mouse') spawnRipple(e.clientX, e.clientY)
  }
  const onTouchStart = (e) => {
    const t = e.touches[0]
    if (!t || e.touches.length > 1) return
    touch = { x0: t.clientX, y0: t.clientY, tx: tilt.x, ty: tilt.y }
    spawnRipple(t.clientX, t.clientY)
  }
  const onTouchMove = (e) => {
    const t = e.touches[0]
    if (!touch || !t) return
    tilt.x = Math.max(-1.2, Math.min(1.2, touch.tx + (t.clientX - touch.x0) / width * 2.2))
    tilt.y = Math.max(-0.5, Math.min(0.5, touch.ty - (t.clientY - touch.y0) / height * 1.0))
  }
  const onTouchEnd = () => {
    touch = null
    tilt.x = 0
    tilt.y = 0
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
  let prog = 0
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
    emaMs = emaMs * 0.95 + (now - (frame.prev || now)) * 0.05
    frame.prev = now
    time += dt * (reduced ? 0.35 : 1)
    const elapsed = (now - start) / 1000

    const sy = window.scrollY
    const [a0, a1, a2] = anchors
    let target
    if (sy <= a1) target = (sy - a0) / Math.max(1, a1 - a0)
    else target = 1 + Math.min(1, (sy - a1) / Math.max(1, a2 - a1))
    prog += (target - prog) * Math.min(1, dt * 3.2)

    mouse.s += (mouse.ts - mouse.s) * Math.min(1, dt * 3)
    mouse.x += (mouse.tx - mouse.x) * Math.min(1, dt * 2.4)
    mouse.y += (mouse.ty - mouse.y) * Math.min(1, dt * 2.4)
    if (!touch) {
      tilt.x += (0 - tilt.x) * Math.min(1, dt * 1.6)
      tilt.y += (0 - tilt.y) * Math.min(1, dt * 1.6)
    }
    for (let i = 0; i < 8; i++) ripples[i * 3 + 2] += dt

    if (elapsed < 5.2) {
      const ratio = Math.min(1, 0.25 + elapsed * 0.17)
      drawCount = Math.floor(total * ratio)
    } else {
      drawCount = Math.min(drawLimit, total)
    }
    frames++
    if (frames >= 90 && elapsed > 3) {
      frames = 0
      if (emaMs > 27 && drawLimit > total * 0.35) drawLimit = Math.floor(drawLimit * 0.82)
    }

    const g1 = smoothstep01(prog)
    const g2 = smoothstep01(prog - 1)
    const offG = aspect < 0.9 ? [0.1, 0.3] : [0.34, 0.16]
    const offR = [0, aspect < 0.9 ? -0.02 : 0.08]
    const offP = aspect < 0.9 ? [0.12, 0.1] : [0.48, -0.06]
    const offX = (offG[0] * (1 - g1) + offR[0] * g1) * (1 - g2) + offP[0] * g2
    const offY = (offG[1] * (1 - g1) + offR[1] * g1) * (1 - g2) + offP[1] * g2
    const tintG = [0.55, 0.32, 0.12]
    const tintR = [0.12, 0.30, 0.18]
    const tintP = [0.14, 0.32, 0.44]
    const tint = [0, 1, 2].map((i) => (tintG[i] * (1 - g1) + tintR[i] * g1) * (1 - g2) + tintP[i] * g2)

    gl.disable(gl.DEPTH_TEST)
    gl.disable(gl.BLEND)
    gl.useProgram(bgProgram)
    gl.bindBuffer(gl.ARRAY_BUFFER, quadBuffer)
    for (const a of attrs) if (a >= 0) gl.disableVertexAttribArray(a)
    gl.enableVertexAttribArray(bgAttr)
    gl.vertexAttribPointer(bgAttr, 2, gl.FLOAT, false, 0, 0)
    gl.uniform1f(bgUniforms.uAspect, aspect)
    gl.uniform3f(bgUniforms.uTint, tint[0], tint[1], tint[2])
    gl.uniform2f(bgUniforms.uCenter, offX + 0.5, offY + 0.5)
    gl.drawArrays(gl.TRIANGLE_STRIP, 0, 4)

    gl.enable(gl.BLEND)
    gl.blendFunc(gl.ONE, gl.ONE)
    gl.disableVertexAttribArray(bgAttr)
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
    gl.uniform1f(uniforms.uCam, 3.6)
    gl.uniform1f(uniforms.uScale, scale)
    gl.uniform2f(uniforms.uTilt, tilt.x, tilt.y)
    gl.uniform3f(uniforms.uMouse, mouse.x, mouse.y, mouse.s)
    gl.uniform3fv(uniforms.uRipple, ripples)
    gl.uniform2f(uniforms.uOffG, offG[0], offG[1])
    gl.uniform2f(uniforms.uOffR, offR[0], offR[1])
    gl.uniform2f(uniforms.uOffP, offP[0], offP[1])
    gl.uniform1f(uniforms.uGain, 0.78 * Math.sqrt(200000 / total) * (coarse ? 1.15 : 1))
    gl.drawArrays(gl.POINTS, 0, Math.max(0, Math.min(drawCount, total)))

    if (!ready && elapsed > 1.2) {
      ready = true
      if (onReady) onReady()
    }
  }
  raf = requestAnimationFrame(frame)

  return {
    destroy() {
      running = false
      cancelAnimationFrame(raf)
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
