<template>
  <section class="panel">
    <header>
      <h2>发布与互动</h2>
      <span>近 7 天</span>
    </header>
    <div ref="trendBox" class="trend" role="img" :aria-label="summary"></div>
  </section>
  <section class="panel">
    <header>
      <h2>文章分类</h2>
      <router-link to="/admin/categories">管理分类 ↗</router-link>
    </header>
    <div v-if="total" class="distribution">
      <div class="ring">
        <div ref="pieBox" role="img" aria-label="分类占比"></div>
        <div class="ring-label">
          <strong>{{ focused < 0 ? total.toLocaleString() : percent(categories[focused]) }}</strong>
          <span>{{ categories[focused]?.name || '文章数' }}</span>
        </div>
      </div>
      <div class="legend" @mouseleave="highlight(-1)">
        <button v-for="(item, i) in categories" :key="i" :class="{ focus: focused === i }"
          @mouseenter="highlight(i)" @focus="highlight(i)" @blur="highlight(-1)" @click="highlight(i)">
          <i :style="{ background: colors[i % colors.length] }"></i>
          <span :title="item.name">{{ item.name }}</span><b>{{ item.cnt }}</b>{{ percent(item) }}
        </button>
      </div>
    </div>
    <el-empty v-else description="暂无分类数据" :image-size="74" />
  </section>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { init, use, graphic } from 'echarts/core'
import { PieChart, LineChart } from 'echarts/charts'
import { GridComponent, LegendComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

use([PieChart, LineChart, GridComponent, LegendComponent, TooltipComponent, CanvasRenderer])
const props = defineProps({ stats: { type: Object, required: true } })
const colors = ['#4069f6','#22bfa4','#9572f7','#ffae54','#fa7397','#42b9f9']
const categories = computed(() => (props.stats.categoryDist || []).filter(c => c.cnt > 0))
const total = computed(() => categories.value.reduce((sum, c) => sum + Number(c.cnt), 0))
const percent = item => Math.round(item.cnt / total.value * 100) + '%'
const summary = computed(() => props.stats.trend?.dates?.map((d,i) =>
  d + ' 发布 ' + props.stats.trend.articles[i] + ' 篇，评论 ' + props.stats.trend.comments[i] + ' 条').join('。'))
const trendBox = ref(null)
const pieBox = ref(null)
const focused = ref(-1)
const animation = !window.matchMedia('(prefers-reduced-motion: reduce)').matches
let line, pie, observer
function highlight(index) {
  pie?.dispatchAction({ type: 'downplay', seriesIndex: 0 })
  focused.value = index
  if (index >= 0) pie?.dispatchAction({ type: 'highlight', seriesIndex: 0, dataIndex: index })
}
function render() {
  const trend = props.stats.trend || {}
  line.setOption({
    animation, color: colors,
    legend: { right: 0, top: 0, itemWidth: 10, itemHeight: 10, icon: 'circle', textStyle: { color: '#60718d' } },
    tooltip: { trigger: 'axis', confine: true, renderMode: 'richText' },
    grid: { left: 4, top: 45, right: 18, bottom: 0, containLabel: true },
    xAxis: { type: 'category', boundaryGap: false, axisLine: { show: false }, axisTick: { show: false },
      axisLabel: { color: '#8190ac', margin: 14, formatter: d => d.slice(-5).replace('-', '/') }, data: trend.dates },
    yAxis: { type: 'value', minInterval: 1, splitNumber: 4, axisLabel: { color: '#8190ac' },
      splitLine: { lineStyle: { color: '#e7edf7', type: 'dashed' } } },
    series: ['文章','评论'].map((name,i) => ({
      type: 'line', name, data: i ? trend.comments : trend.articles, smooth: .35,
      symbol: 'circle', symbolSize: 7, lineStyle: { width: 3 }, itemStyle: { borderWidth: 2, borderColor: 'white' },
      areaStyle: { color: new graphic.LinearGradient(0,0,0,1,[
        { offset: 0, color: colors[i] + '50' }, { offset: 1, color: colors[i] + '02' }
      ]) }
    }))
  })
  focused.value = -1
  if (pie) {
    observer.unobserve(pie.getDom())
    pie.dispose()
    pie = null
  }
  if (!pieBox.value) return
  pie = init(pieBox.value)
  observer.observe(pieBox.value)
  pie.setOption({
    animation, color: colors,
    series: [{ type: 'pie', radius: ['65%','88%'], label: { show: false },
      itemStyle: { borderWidth: 3, borderColor: '#fff', borderRadius: 6 },
      data: categories.value.map(item => ({ name: item.name, value: item.cnt })) }]
  })
  pie.on('mouseover', event => { focused.value = event.dataIndex })
  pie.on('mouseout', () => { focused.value = -1 })
}
onMounted(() => {
  line = init(trendBox.value)
  observer = new ResizeObserver(() => { line.resize(); pie?.resize() })
  observer.observe(trendBox.value)
  render()
})
watch(() => props.stats, render, { flush: 'post' })
onBeforeUnmount(() => {
  observer?.disconnect()
  line?.dispose()
  pie?.dispose()
})
</script>

<style scoped>
.trend, .distribution { height: clamp(192px, 24vh, 300px); }
.trend { margin-top: -5px; }
.distribution { display: grid; grid-template-columns: 48% 1fr; align-items: center; gap: 8px; }
.ring { position: relative; height: 100%; min-width: 0; }
.ring > div { position: absolute; inset: 0; }
.ring-label { display: grid; align-content: center; text-align: center; pointer-events: none; }
.ring-label strong { font-size: clamp(17px, 1.6vw, 26px); }
.ring-label span { color: var(--muted); margin: 4px auto 0; font-size: 12px; max-width: 52%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis; }
.legend { overflow: auto; max-height: 100%; }
.legend button {
  display: grid;
  grid-template-columns: 8px 1fr auto 35px;
  align-items: center;
  gap: 8px;
  padding: 9px 5px;
  background: transparent;
  color: var(--muted);
  border: none;
  border-radius: 8px;
  cursor: pointer;
  width: 100%;
  text-align: right;
  font-size: 12px;
}
.legend button.focus { background: #f1f5ff; }
.legend i { height: 8px; border-radius: 50%; }
.legend span { text-align: left; color: #384869; overflow: hidden; white-space: nowrap; text-overflow: ellipsis; }
.legend b { color: var(--ink); }
@media (max-width: 1200px) { .distribution { grid-template-columns: 42% 1fr; } }
</style>
