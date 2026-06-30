<template>
  <el-card class="task-card card-hover" shadow="never" @click="handleView">
    <div class="task-card-header">
      <h3 class="task-card-title">{{ task.title }}</h3>
      <el-dropdown trigger="click" @command="handleCommand">
        <el-button text circle @click.stop>
          <el-icon><MoreFilled /></el-icon>
        </el-button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="edit">
              <el-icon><Edit /></el-icon> 编辑
            </el-dropdown-item>
            <el-dropdown-item v-if="!authStore.isIntern" command="delete">
              <el-icon><Delete /></el-icon> 删除
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>

    <div class="task-card-description" v-if="task.description">
      {{ task.description }}
    </div>
    <div class="task-card-description muted" v-else>
      暂无任务描述
    </div>

    <div class="task-card-tags">
      <TaskStatusBadge :status="task.status" />
      <TaskPriorityTag :priority="task.priority" />
      <DeadlineTag :deadline="task.deadline" :status="task.status" />
    </div>

    <div class="task-card-footer">
      <span class="task-card-assignee" v-if="task.assigneeName">
        <el-icon><User /></el-icon>
        {{ task.assigneeName }}
      </span>
      <span class="task-card-assignee" v-else>
        <el-icon><User /></el-icon>
        未分配
      </span>
      <el-button
        :type="statusButtonType"
        size="small"
        @click.stop="handleStatusChange"
      >
        {{ statusButtonText }}
      </el-button>
    </div>
  </el-card>
</template>

<script setup>
import { computed } from 'vue'
import { MoreFilled, Edit, Delete, User } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import TaskStatusBadge from '@/components/task/TaskStatusBadge.vue'
import TaskPriorityTag from '@/components/task/TaskPriorityTag.vue'
import DeadlineTag from '@/components/task/DeadlineTag.vue'

const props = defineProps({
  task: { type: Object, required: true }
})

const emit = defineEmits(['statusChange', 'edit', 'delete', 'view'])

const authStore = useAuthStore()

const statusConfig = {
  TODO: { buttonText: '开始处理', buttonType: 'primary', nextStatus: 'IN_PROGRESS' },
  IN_PROGRESS: { buttonText: '标记完成', buttonType: 'success', nextStatus: 'DONE' },
  DONE: { buttonText: '重新打开', buttonType: 'default', nextStatus: 'TODO' }
}

const statusButtonText = computed(() => {
  return statusConfig[props.task.status]?.buttonText || '更新状态'
})

const statusButtonType = computed(() => {
  return statusConfig[props.task.status]?.buttonType || 'default'
})

function handleStatusChange() {
  const config = statusConfig[props.task.status]
  if (config) {
    emit('statusChange', props.task.id, config.nextStatus)
  }
}

function handleCommand(command) {
  if (command === 'edit') {
    emit('edit', props.task.id)
  } else if (command === 'delete') {
    emit('delete', props.task.id)
  }
}

function handleView() {
  emit('view', props.task.id)
}
</script>

<style scoped>
.task-card {
  position: relative;
  width: 100%;
  height: 100%;
  min-height: 224px;
  cursor: pointer;
  overflow: hidden;
  border: 1px solid var(--border-soft);
}

.task-card::before {
  content: '';
  position: absolute;
  inset: 0 0 auto;
  height: 3px;
  background: linear-gradient(90deg, var(--primary-color), #38bdf8);
}

.task-card :deep(.el-card__body) {
  padding: 18px 20px;
  display: flex;
  min-height: 224px;
  flex-direction: column;
  gap: 13px;
}

.task-card-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
}

.task-card-title {
  font-size: 16px;
  font-weight: 800;
  color: var(--text-main);
  margin: 0;
  flex: 1;
  line-height: 1.45;
  transition: color 0.18s ease;
}

.task-card:hover .task-card-title {
  color: var(--primary-color);
}

.task-card-description {
  min-height: 42px;
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.65;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.task-card-description.muted {
  color: var(--text-muted);
}

.task-card-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
}

.task-card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: auto;
  padding-top: 12px;
  border-top: 1px solid var(--border-soft);
}

.task-card-assignee {
  display: flex;
  align-items: center;
  gap: 5px;
  min-width: 0;
  font-size: 13px;
  color: var(--text-secondary);
}
</style>

