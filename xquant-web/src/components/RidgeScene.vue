<template>
  <svg class="landscape" viewBox="0 0 1440 800" preserveAspectRatio="none" aria-hidden="true">
    <defs>
      <linearGradient id="haze" x2="0" y2="1">
        <stop stop-color="var(--xq-paper)" stop-opacity="0" />
        <stop offset="1" stop-color="var(--xq-paper)" stop-opacity=".68" />
      </linearGradient>
    </defs>
    <path d="M984 289q10 -3 15 6q4 -11 15 -12 M1032 266q6 -2 10 4q3 -7 10 -8 M1017 315q6 -2 10 4q3 -7 10 -8"
      stroke="currentColor" fill="none" stroke-width="2" stroke-linecap="round" />
    <g v-for="(path, i) in ridges" :key="i">
      <path :d="path" fill="currentColor" :opacity="[.17,.28,.45,.7,1][i]" />
      <path v-if="i < 4" :d="path" fill="url(#haze)" />
    </g>
  </svg>
</template>

<script setup>
// Interpolate the skyline, adding smaller rock contours at each subdivision.
function skyline(points, layer) {
  let seed = layer + 17
  function segment(x, y, end, height) {
    if (end - x < 2) return 'L' + end + ' ' + Math.round(height)
    seed = seed * 16807 % 2147483647
    const mid = (x + end) / 2
    const rise = (seed / 2147483647 - .5) * (end - x) ** .77
    const level = (y + height) / 2 + rise
    return segment(x, y, mid, level) + segment(mid, level, end, height)
  }
  return 'M0 ' + points[0] + points.slice(1).map((h, i) =>
    segment(i * 120, points[i], (i + 1) * 120, h)
  ).join('') + 'V800H0Z'
}

const ridges = [
  [336,394,346,443,500,548,570,524,473,390,431,302,368],
  [399,449,424,511,560,593,602,560,530,476,495,414,395],
  [453,492,523,561,594,630,653,630,611,553,512,491,433],
  [566,582,610,653,668,694,710,674,660,602,580,558,511],
  [603,625,668,694,721,742,755,740,713,695,648,608,568]
].map(skyline)
</script>

<style scoped>
.landscape {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  color: #214b47;
  pointer-events: none;
}
html.xq-dark .landscape { color: #729f99; }
@media (max-width: 700px) {
  .landscape { top: 22%; height: 78%; }
}
</style>
