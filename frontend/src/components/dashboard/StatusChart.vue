<template>
  <el-card shadow="never" class="chart-card card-hover">
    <template #header>
      <div class="chart-header">
        <span class="card-title">任务状态分布</span>
        <small>按待办、进行中、已完成统计</small>
      </div>
    </template>

    <div v-if="hasData" class="status-chart-layout">
      <div ref="chartRef" class="chart-box"></div>
      <div class="status-summary-list">
        <div v-for="item in statusItems" :key="item.name" class="status-summary-item">
          <span class="status-dot" :style="{ backgroundColor: item.color }"></span>
          <div class="status-text">
            <strong>{{ item.name }}</strong>
            <small>{{ item.hint }}</small>
          </div>
          <div class="status-value">
            <strong>{{ item.value }}</strong>
            <span>{{ item.percent }}%</span>
          </div>
        </div>
      </div>
    </div>

    <el-empty v-else description="暂无数据" :image-size="80" />
  </el-card>
</template>

<script setup>
import { ref, computed, nextTick, onMounted, onUnmounted, watch } from 'vue'
import * as echarts from 'echarts/core'
import { PieChart } from 'echarts/charts'
import { TooltipComponent, LegendComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

echarts.use([PieChart, TooltipComponent, LegendComponent, CanvasRenderer])

const props = defineProps({ stats: { type: Object, default: () => ({}) } })
const chartRef = ref(null)
let chartInstance = null

const total = computed(() => (props.stats.todoCount || 0) + (props.stats.inProgressCount || 0) + (props.stats.doneCount || 0))
const hasData = computed(() => total.value > 0)

const statusItems = computed(() => {
  const safeTotal = total.value || 1
  return [
    { name: '待办', value: props.stats.todoCount || 0, color: '#94a3b8', hint: '等待开始处理' },
    { name: '进行中', value: props.stats.inProgressCount || 0, color: '#2563eb', hint: '正在推进中' },
    { name: '已完成', value: props.stats.doneCount || 0, color: '#16a34a', hint: '已归档完成' }
  ].map(item => ({ ...item, percent: Math.round((item.value / safeTotal) * 100) }))
})

function handleResize() {
  chartInstance?.resize()
}

async function initChart() {
  await nextTick()
  if (!chartRef.value) return
  if (!hasData.value) {
    chartInstance?.dispose()
    chartInstance = null
    return
  }
  if (chartInstance) chartInstance.dispose()
  chartInstance = echarts.init(chartRef.value)
  chartInstance.setOption({
    tooltip: { trigger: 'item' },
    legend: { show: false },
    series: [{
      type: 'pie',
      radius: ['52%', '76%'],
      center: ['50%', '48%'],
      animationDuration: 700,
      data: [
        { value: props.stats.todoCount || 0, name: '待办', itemStyle: { color: '#94a3b8' } },
        { value: props.stats.inProgressCount || 0, name: '进行中', itemStyle: { color: '#2563eb' } },
        { value: props.stats.doneCount || 0, name: '已完成', itemStyle: { color: '#16a34a' } }
      ],
      label: { color: '#475569' },
      emphasis: { itemStyle: { shadowBlur: 14, shadowOffsetX: 0, shadowColor: 'rgba(15,23,42,0.22)' } }
    }]
  })
}

watch(() => props.stats, initChart, { deep: true })
onMounted(() => {
  setTimeout(initChart, 200)
  window.addEventListener('resize', handleResize)
})
onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance?.dispose()
})
</script>

<style scoped>
.chart-card {
  height: 100%;
  border-radius: var(--radius-card);
  overflow: hidden;
}

.chart-card :deep(.el-card__header) {
  padding: 18px 20px 10px;
  border-bottom: none;
}

.chart-card :deep(.el-card__body) {
  padding-top: 8px;
}

.chart-header {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.card-title {
  font-size: 16px;
  font-weight: 800;
  color: var(--text-main);
}

.chart-header small {
  color: var(--text-muted);
  font-size: 12px;
}

.status-chart-layout {
  display: grid;
  grid-template-columns: minmax(220px, 0.9fr) minmax(220px, 1fr);
  gap: 18px;
  align-items: center;
}

.chart-box {
  width: 100%;
  height: 260px;
}

.status-summary-list {
  display: grid;
  gap: 10px;
}

.status-summary-item {
  display: grid;
  grid-template-columns: auto minmax(0, 1fr) auto;
  gap: 10px;
  align-items: center;
  padding: 12px;
  border: 1px solid var(--border-soft);
  border-radius: 12px;
  background: #f8fafc;
}

.status-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.status-text {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 3px;
}

.status-text strong,
.status-value strong {
  color: var(--text-main);
  font-size: 14px;
}

.status-text small,
.status-value span {
  color: var(--text-muted);
  font-size: 12px;
}

.status-value {
  display: flex;
  align-items: baseline;
  gap: 6px;
}

@media (max-width: 900px) {
  .status-chart-layout {
    grid-template-columns: 1fr;
  }
}
</style>

