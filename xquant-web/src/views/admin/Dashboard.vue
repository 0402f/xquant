<template>
  <div class="dashboard">
    <div class="stat-cards">
      <div v-for="card in statCards" :key="card.label" class="stat-card" :style="{ '--accent': card.color }">
        <div class="stat-label">{{ card.label }}</div>
        <div class="stat-value">{{ card.value }}</div>
      </div>
    </div>

    <div class="chart-row">
      <div class="chart-card">
        <div class="chart-title">近 7 日趋势</div>
        <div ref="lineRef" class="chart"></div>
      </div>
      <div class="chart-card">
        <div class="chart-title">分类文章分布</div>
        <div ref="pieRef" class="chart"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { adminGetDashboardApi } from '../../api'

const stats = ref({})
const lineRef = ref(null)
const pieRef = ref(null)
let lineChart = null
let pieChart = null

const statCards = computed(() => [
  { label: '已发布文章', value: stats.value.articleCount ?? 0, color: '#1967d7' },
  { label: '草稿', value: stats.value.draftCount ?? 0, color: '#7450c1' },
  { label: '已通过评论', value: stats.value.commentCount ?? 0, color: '#008680' },
  { label: '用户数', value: stats.value.userCount ?? 0, color: '#cf5e46' },
  { label: '总浏览量', value: stats.value.totalViews ?? 0, color: '#b23787' }
])

const renderLine = (trend) => {
  lineChart = echarts.init(lineRef.value)
  lineChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['发布文章', '评论'], textStyle: { color: '#354865' } },
    grid: { left: 40, right: 20, top: 50, bottom: 30 },
    xAxis: { type: 'category', data: trend?.dates || [], axisLine: { lineStyle: { color: '#b9c9e1' } }, axisLabel: { color: '#546781' } },
    yAxis: { type: 'value', minInterval: 1, axisLabel: { color: '#546781' }, splitLine: { lineStyle: { color: '#dbe4f1' } } },
    series: [
      {
        name: '发布文章',
        type: 'line',
        smooth: true,
        data: trend?.articles || [],
        areaStyle: { opacity: 0.1 },
        itemStyle: { color: '#1462d6' }
      },
      {
        name: '评论',
        type: 'line',
        smooth: true,
        data: trend?.comments || [],
        areaStyle: { opacity: 0.1 },
        itemStyle: { color: '#8558d9' }
      }
    ]
  })
}

const renderPie = (dist) => {
  pieChart = echarts.init(pieRef.value)
  pieChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} 篇（{d}%）' },
    legend: { bottom: 0, textStyle: { color: '#354865' } },
    series: [
      {
        type: 'pie',
        radius: ['42%', '68%'],
        center: ['50%', '45%'],
        itemStyle: { borderRadius: 4, borderColor: '#fffdf7', borderWidth: 2 },
        label: { show: false },
        data: (dist || []).map((item) => ({ name: item.name, value: Number(item.cnt) })),
        color: ['#1462d6', '#21afbd', '#0f766e', '#8558d9', '#c2410c', '#6c7368']
      }
    ]
  })
}

const handleResize = () => {
  lineChart?.resize()
  pieChart?.resize()
}

onMounted(async () => {
  const data = await adminGetDashboardApi()
  stats.value = data
  renderLine(data.trend)
  renderPie(data.categoryDist)
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  lineChart?.dispose()
  pieChart?.dispose()
})
</script>

<style scoped>
.stat-cards {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 14px;
}

.stat-card {
  min-width: 0;
  overflow-wrap: anywhere;
  border: 1px solid var(--xq-line);
  border-radius: 10px;
  padding: 18px 20px;
}

.stat-label {
  font-size: 13px;
  color: var(--xq-ink-muted);
  margin-bottom: 10px;
}

.stat-label::before {
  content: ""; display: inline-block; width: 9px; height: 9px; border-radius: 50%;
  background: var(--accent); margin-right: 8px;
}

.stat-value {
  color: var(--accent);
  font-size: 28px;
  font-weight: 800;
  font-variant-numeric: tabular-nums;
}

.chart-row {
  display: grid;
  grid-template-columns: minmax(0, 1.6fr) minmax(0, 1fr);
  gap: 14px;
  margin-top: 14px;
}

.chart-card {
  min-width: 0;
  background: var(--xq-sheet);
  border: 1px solid var(--xq-line);
  border-radius: 10px;
  padding: 18px 20px;
}

.chart-title {
  font-size: 14px;
  font-weight: 700;
  margin-bottom: 8px;
}

.chart {
  height: 320px;
}

@media (max-width: 1100px) {
  .stat-cards {
    grid-template-columns: repeat(2, 1fr);
  }

  .chart-row {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
