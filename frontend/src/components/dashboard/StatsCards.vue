<template>
  <div class="stats-grid">
    <CountUpCard
      v-for="card in cards"
      :key="card.label"
      :label="card.label"
      :value="card.value"
      :icon="card.icon"
      :color="card.color"
      :suffix="card.suffix"
      :description="card.description"
    />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import CountUpCard from '@/components/common/CountUpCard.vue'
import { List, Clock, Loading, CircleCheck } from '@element-plus/icons-vue'

const props = defineProps({
  stats: { type: Object, default: () => ({}) }
})

const cards = computed(() => [
  { label: '总任务', value: props.stats.totalTasks || 0, icon: List, color: '#2563eb', description: '当前视图范围内任务' },
  { label: '待办', value: props.stats.todoCount || 0, icon: Clock, color: '#f59e0b', description: '等待开始处理' },
  { label: '进行中', value: props.stats.inProgressCount || 0, icon: Loading, color: '#0ea5e9', description: '正在推进中' },
  { label: '已完成', value: props.stats.doneCount || 0, icon: CircleCheck, color: '#16a34a', suffix: props.stats.completionRate ? ` ${Math.round(props.stats.completionRate * 100)}%` : '', description: '已归档完成' }
])
</script>

<style scoped>
.stats-grid {
  display: grid;
  width: 100%;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}

.stats-grid :deep(.count-up-card) {
  min-width: 0;
}

@media (max-width: 1180px) {
  .stats-grid {
    max-width: none;
    grid-template-columns: repeat(2, minmax(220px, 1fr));
  }
}

@media (max-width: 640px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>

