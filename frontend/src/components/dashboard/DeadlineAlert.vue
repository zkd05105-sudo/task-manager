<template>
  <el-card shadow="never" class="deadline-card card-hover">
    <template #header>
      <div class="deadline-header">
        <div class="deadline-title-wrap">
          <span class="header-dot"></span>
          <div>
            <span class="card-title">到期日期提醒</span>
            <small>聚焦即将到期和已经逾期的未完成任务</small>
          </div>
        </div>
        <div class="deadline-counts">
          <span class="count-pill upcoming">即将到期 {{ upcoming.length }}</span>
          <span class="count-pill overdue">已逾期 {{ overdue.length }}</span>
        </div>
      </div>
    </template>

    <el-tabs v-model="activeTab" class="deadline-tabs">
      <el-tab-pane label="即将到期" name="upcoming">
        <div v-if="upcoming.length" class="deadline-list">
          <div v-for="t in upcoming" :key="t.id" class="deadline-item upcoming">
            <div class="deadline-main">
              <span class="dl-title">{{ t.title }}</span>
              <div class="deadline-meta">
                <span>状态：{{ statusText(t.status) }}</span>
                <span>优先级：{{ priorityText(t.priority) }}</span>
              </div>
            </div>
            <div class="deadline-state upcoming-state">
              <strong>{{ t.daysRemaining <= 0 ? '今天到期' : `还剩 ${t.daysRemaining} 天` }}</strong>
              <small>{{ formatDeadline(t.deadline) }}</small>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无即将到期任务" :image-size="70" />
      </el-tab-pane>

      <el-tab-pane label="已逾期" name="overdue">
        <div v-if="overdue.length" class="deadline-list">
          <div v-for="t in overdue" :key="t.id" class="deadline-item overdue">
            <div class="deadline-main">
              <span class="dl-title">{{ t.title }}</span>
              <div class="deadline-meta">
                <span>状态：{{ statusText(t.status) }}</span>
                <span>优先级：{{ priorityText(t.priority) }}</span>
              </div>
            </div>
            <div class="deadline-state overdue-state">
              <strong>已逾期 {{ Math.abs(t.daysRemaining) }} 天</strong>
              <small>{{ formatDeadline(t.deadline) }}</small>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无逾期任务" :image-size="70" />
      </el-tab-pane>
    </el-tabs>
  </el-card>
</template>

<script setup>
import { ref, computed } from 'vue'

const props = defineProps({ stats: { type: Object, default: () => ({}) } })
const activeTab = ref('upcoming')

const upcoming = computed(() => props.stats.upcomingDeadlines || [])
const overdue = computed(() => props.stats.overdueTasks || [])

const statusMap = {
  TODO: '待办',
  IN_PROGRESS: '进行中',
  DONE: '已完成'
}

const priorityMap = {
  HIGH: '高',
  MEDIUM: '中',
  LOW: '低'
}

function statusText(status) {
  return statusMap[status] || status || '-'
}

function priorityText(priority) {
  return priorityMap[priority] || priority || '-'
}

function formatDeadline(value) {
  if (!value) return '未设置到期日期'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return date.toLocaleString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}
</script>

<style scoped>
.deadline-card {
  border-radius: var(--radius-card);
  overflow: hidden;
}

.deadline-card :deep(.el-card__header) {
  padding: 18px 20px 0;
  border-bottom: none;
}

.deadline-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.deadline-title-wrap {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-dot {
  width: 11px;
  height: 11px;
  flex-shrink: 0;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--warning-color), var(--danger-color));
  box-shadow: 0 0 0 5px rgba(245, 158, 11, 0.12);
}

.card-title {
  display: block;
  color: var(--text-main);
  font-size: 16px;
  font-weight: 900;
}

.deadline-title-wrap small {
  display: block;
  margin-top: 4px;
  color: var(--text-muted);
  font-size: 12px;
}

.deadline-counts {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.count-pill {
  display: inline-flex;
  align-items: center;
  min-height: 28px;
  padding: 0 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 800;
}

.count-pill.upcoming {
  color: #b45309;
  background: #fffbeb;
  border: 1px solid rgba(245, 158, 11, 0.24);
}

.count-pill.overdue {
  color: #b91c1c;
  background: #fef2f2;
  border: 1px solid rgba(220, 38, 38, 0.22);
}

.deadline-tabs :deep(.el-tabs__header) {
  margin: 6px 0 14px;
}

.deadline-tabs :deep(.el-tabs__item) {
  font-weight: 800;
}

.deadline-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  max-height: 360px;
  overflow-y: auto;
}

.deadline-item {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 16px;
  align-items: center;
  padding: 15px;
  border: 1px solid var(--border-soft);
  border-radius: 14px;
  background: #fff;
}

.deadline-item.upcoming {
  border-color: rgba(245, 158, 11, 0.28);
  background: linear-gradient(135deg, #fff7ed, #ffffff);
}

.deadline-item.overdue {
  border-color: rgba(220, 38, 38, 0.24);
  background: linear-gradient(135deg, #fef2f2, #ffffff);
}

.deadline-main {
  min-width: 0;
}

.dl-title {
  display: block;
  color: var(--text-main);
  font-size: 14px;
  font-weight: 900;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.deadline-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 12px;
  margin-top: 8px;
  color: var(--text-muted);
  font-size: 12px;
}

.deadline-state {
  min-width: 104px;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
}

.deadline-state strong {
  font-size: 14px;
  font-weight: 900;
}

.deadline-state small {
  color: var(--text-muted);
  font-size: 12px;
}

.upcoming-state strong {
  color: #b45309;
}

.overdue-state strong {
  color: #b91c1c;
}

@media (max-width: 1100px) {
  .deadline-list {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 760px) {
  .deadline-header,
  .deadline-item {
    align-items: flex-start;
    grid-template-columns: 1fr;
  }

  .deadline-header {
    flex-direction: column;
  }

  .deadline-state {
    align-items: flex-start;
  }
}
</style>

