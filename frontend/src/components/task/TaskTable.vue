<template>
  <div class="task-table-shell">
    <el-table
      class="task-table"
      :data="tasks"
      v-loading="loading"
      style="width: 100%"
      stripe
      :header-cell-style="{ background: '#f8fafc', color: '#475569', fontWeight: 700 }"
    >
      <template #empty>
        <EmptyState description="暂无任务数据" />
      </template>

      <el-table-column prop="title" label="任务标题" min-width="220" show-overflow-tooltip>
        <template #default="{ row }">
          <span class="table-title-link" @click="handleView(row.id)">{{ row.title }}</span>
        </template>
      </el-table-column>

      <el-table-column prop="assigneeName" label="负责人" width="130" show-overflow-tooltip>
        <template #default="{ row }">
          <span v-if="row.assigneeName">{{ row.assigneeName }}</span>
          <span v-else class="text-muted">未分配</span>
        </template>
      </el-table-column>

      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <TaskStatusBadge :status="row.status" />
        </template>
      </el-table-column>

      <el-table-column prop="priority" label="优先级" width="90">
        <template #default="{ row }">
          <TaskPriorityTag :priority="row.priority" />
        </template>
      </el-table-column>

      <el-table-column prop="deadline" label="到期日期" width="150">
        <template #default="{ row }">
          <DeadlineTag :deadline="row.deadline" :status="row.status" />
        </template>
      </el-table-column>

      <el-table-column prop="createdAt" label="创建时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.createdAt) }}
        </template>
      </el-table-column>

      <el-table-column label="操作" width="280" fixed="right">
        <template #default="{ row }">
          <div class="table-operations">
            <el-button
              class="state-action"
              :type="statusButtonType(row.status)"
              size="small"
              @click="handleStatusChange(row)"
            >
              {{ statusButtonText(row.status) }}
            </el-button>
            <el-button
              type="primary"
              size="small"
              link
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="!authStore.isIntern"
              type="danger"
              size="small"
              link
              @click="handleDelete(row.id)"
            >
              删除
            </el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { useAuthStore } from '@/stores/auth'
import TaskStatusBadge from '@/components/task/TaskStatusBadge.vue'
import TaskPriorityTag from '@/components/task/TaskPriorityTag.vue'
import DeadlineTag from '@/components/task/DeadlineTag.vue'
import EmptyState from '@/components/common/EmptyState.vue'

defineProps({
  tasks: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false }
})

const emit = defineEmits(['statusChange', 'edit', 'delete', 'view'])

const authStore = useAuthStore()

const statusConfig = {
  TODO: { buttonText: '开始处理', buttonType: 'primary', nextStatus: 'IN_PROGRESS' },
  IN_PROGRESS: { buttonText: '标记完成', buttonType: 'success', nextStatus: 'DONE' },
  DONE: { buttonText: '重新打开', buttonType: 'default', nextStatus: 'TODO' }
}

function statusButtonText(status) {
  return statusConfig[status]?.buttonText || '更新状态'
}

function statusButtonType(status) {
  return statusConfig[status]?.buttonType || 'default'
}

function handleStatusChange(task) {
  const config = statusConfig[task.status]
  if (config) {
    emit('statusChange', task.id, config.nextStatus)
  }
}

function handleEdit(task) {
  emit('edit', task)
}

function handleDelete(id) {
  emit('delete', id)
}

function handleView(id) {
  emit('view', id)
}

function formatDate(dateStr) {
  if (!dateStr) return '-'
  const d = new Date(dateStr)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}
</script>

<style scoped>
.task-table-shell {
  width: 100%;
  min-width: 0;
  min-height: 420px;
  border: 1px solid var(--border-soft);
  border-radius: var(--radius-card);
  background: #fff;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.04);
  overflow: hidden;
}

.task-table {
  min-width: 0;
}

.task-table :deep(.el-table__header-wrapper th) {
  height: 48px;
}

.task-table :deep(.el-table__row) {
  transition: background-color 0.18s ease;
}

.task-table :deep(.el-table__row:hover > td.el-table__cell) {
  background: #f8fbff !important;
}

.task-table :deep(.el-table__cell) {
  padding: 14px 0;
}

.table-title-link {
  color: var(--text-main);
  font-weight: 800;
  cursor: pointer;
  transition: color 0.18s ease;
}

.table-title-link:hover {
  color: var(--primary-color);
}

.table-operations {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  flex-wrap: nowrap;
  white-space: nowrap;
}

.table-operations :deep(.el-button) {
  margin-left: 0;
}

.state-action {
  min-width: 78px;
}

.text-muted {
  color: var(--text-muted);
}
</style>

