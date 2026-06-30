<template>
  <el-card shadow="never" class="chart-card card-hover">
    <template #header>
      <div class="chart-header">
        <span class="card-title">优先级分布</span>
        <small>按高、中、低优先级统计</small>
      </div>
    </template>

    <div v-if="hasData" class="priority-chart-layout">
      <div ref="chartRef" class="chart-box"></div>
      <div class="priority-panel">
        <div class="risk-card" :class="highCount > 0 ? 'has-risk' : 'no-risk'">
          <strong>{{ highCount > 0 ? '存在高优先级任务' : '暂无高优先级风险' }}</strong>
          <span>{{ highCount > 0 ? '请优先关注处理进度' : '当前风险压力较低' }}</span>
        </div>
        <div class="priority-list">
          <div v-for="item in priorityItems" :key="item.name" class="priority-item">
            <span class="priority-dot" :style="{ backgroundColor: item.color }"></span>
            <span>{{ item.name }}</span>
            <strong>{{ item.value }}</strong>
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
import { BarChart } from 'echarts/charts'
import { TooltipComponent, GridComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

echarts.use([BarChart, TooltipComponent, GridComponent, CanvasRenderer])

const props = defineProps({ stats: { type: Object, default: () => ({}) } })
const chartRef = ref(null)
let chartInstance = null

const distribution = computed(() => props.stats.priorityDistribution || {})
const highCount = computed(() => distribution.value.HIGH || 0)
const mediumCount = computed(() => distribution.value.MEDIUM || 0)
const lowCount = computed(() => distribution.value.LOW || 0)
const hasData = computed(() => highCount.value + mediumCount.value + lowCount.value > 0)

const priorityItems = computed(() => [
  { name: '高优先级', value: highCount.value, color: '#dc2626' },
  { name: '中优先级', value: mediumCount.value, color: '#f59e0b' },
  { name: '低优先级', value: lowCount.value, color: '#16a34a' }
])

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
  const p = distribution.value
  chartInstance.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 36, right: 20, top: 28, bottom: 36 },
    xAxis: {
      type: 'category',
      data: ['高', '中', '低'],
      axisTick: { show: false },
      axisLine: { lineStyle: { color: '#cbd5e1' } },
      axisLabel: { color: '#64748b' }
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      splitLine: { lineStyle: { color: '#eef2f7' } },
      axisLabel: { color: '#64748b' }
    },
    series: [{
      type: 'bar',
      animationDuration: 700,
      data: [
        { value: p.HIGH || 0, itemStyle: { color: '#dc2626', borderRadius: [8, 8, 0, 0] } },
        { value: p.MEDIUM || 0, itemStyle: { color: '#f59e0b', borderRadius: [8, 8, 0, 0] } },
        { value: p.LOW || 0, itemStyle: { color: '#16a34a', borderRadius: [8, 8, 0, 0] } }
      ],
      barWidth: '46%'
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

.priority-chart-layout {
  display: grid;
  grid-template-columns: minmax(220px, 1fr) minmax(220px, 0.9fr);
  gap: 18px;
  align-items: center;
}

.chart-box {
  width: 100%;
  height: 260px;
}

.priority-panel {
  display: grid;
  gap: 12px;
}

.risk-card {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 14px;
  border-radius: 12px;
  border: 1px solid var(--border-soft);
}

.risk-card strong {
  color: var(--text-main);
  font-size: 14px;
}

.risk-card span {
  color: var(--text-secondary);
  font-size: 12px;
}

.risk-card.has-risk {
  border-color: rgba(220, 38, 38, 0.24);
  background: linear-gradient(135deg, #fef2f2, #ffffff);
}

.risk-card.no-risk {
  border-color: rgba(22, 163, 74, 0.22);
  background: linear-gradient(135deg, #f0fdf4, #ffffff);
}

.priority-list {
  display: grid;
  gap: 10px;
}

.priority-item {
  display: grid;
  grid-template-columns: auto minmax(0, 1fr) auto;
  align-items: center;
  gap: 10px;
  padding: 11px 12px;
  border: 1px solid var(--border-soft);
  border-radius: 12px;
  background: #f8fafc;
}

.priority-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.priority-item span {
  color: var(--text-secondary);
  font-size: 13px;
  font-weight: 700;
}

.priority-item strong {
  color: var(--text-main);
  font-size: 16px;
  font-weight: 900;
}

@media (max-width: 900px) {
  .priority-chart-layout {
    grid-template-columns: 1fr;
  }
}
</style>

