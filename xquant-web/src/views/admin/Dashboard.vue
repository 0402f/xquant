<template>
  <div class="dashboard">
    <div class="stat-cards">
      <div v-for="card in statCards" :key="card.label" class="stat-card">
        <div class="stat-label">{{ card.label }}</div>
        <div class="stat-value" :style="{ color: card.color }">{{ card.value }}</div>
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
  { label: '已发布文章', value: stats.value.articleCount ?? 0, color: '#4f46e5' },
  { label: '草稿', value: stats.value.draftCount ?? 0, color: '#f59e0b' },
  { label: '已通过评论', value: stats.value.commentCount ?? 0, color: '#10b981' },
  { label: '用户数', value: stats.value.userCount ?? 0, color: '#0ea5e9' },
  { label: '总浏览量', value: stats.value.totalViews ?? 0, color: '#ef4444' }
])

const renderLine = (trend) => {
  lineChart = echarts.init(lineRef.value)
  lineChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['发布文章', '评论'] },
    grid: { left: 40, right: 20, top: 50, bottom: 30 },
    xAxis: { type: 'category', data: trend?.dates || [] },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      {
        name: '发布文章',
        type: 'line',
        smooth: true,
        data: trend?.articles || [],
        areaStyle: { opacity: 0.12 },
        itemStyle: { color: '#4f46e5' }
      },
      {
        name: '评论',
        type: 'line',
        smooth: true,
        data: trend?.comments || [],
        areaStyle: { opacity: 0.12 },
        itemStyle: { color: '#10b981' }
      }
    ]
  })
}

const renderPie = (dist) => {
  pieChart = echarts.init(pieRef.value)
  pieChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} 篇（{d}%）' },
    legend: { bottom: 0 },
    series: [
      {
        type: 'pie',
        radius: ['42%', '68%'],
        center: ['50%', '45%'],
        itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
        label: { show: false },
        data: (dist || []).map((item) => ({ name: item.name, value: Number(item.cnt) })),
        color: ['#6366f1', '#8b5cf6', '#0ea5e9', '#10b981', '#f59e0b', '#ef4444']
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
  background: #fff;
  border: 1px solid var(--xq-border);
  border-radius: 14px;
  padding: 18px 20px;
}

.stat-label {
  font-size: 13px;
  color: var(--xq-text-secondary);
  margin-bottom: 10px;
}

.stat-value {
  font-size: 28px;
  font-weight: 800;
}

.chart-row {
  display: grid;
  grid-template-columns: 1.6fr 1fr;
  gap: 14px;
  margin-top: 14px;
}

.chart-card {
  background: #fff;
  border: 1px solid var(--xq-border);
  border-radius: 14px;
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
    grid-template-columns: 1fr;
  }
}
</style>
