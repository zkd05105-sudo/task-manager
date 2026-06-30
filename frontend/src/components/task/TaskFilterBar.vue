<template>
  <div class="task-filter-bar">
    <div class="filter-header">
      <div>
        <h3>任务筛选</h3>
        <p>按关键词、状态、优先级和到期日期快速定位任务</p>
      </div>
      <div class="view-toggle">
        <el-button-group>
          <el-button
            :type="taskStore.viewMode === 'table' ? 'primary' : 'default'"
            size="default"
            @click="taskStore.setViewMode('table')"
          >
            <el-icon><List /></el-icon> 表格
          </el-button>
          <el-button
            :type="taskStore.viewMode === 'card' ? 'primary' : 'default'"
            size="default"
            @click="taskStore.setViewMode('card')"
          >
            <el-icon><Grid /></el-icon> 卡片
          </el-button>
        </el-button-group>
      </div>
    </div>

    <div class="filter-grid">
      <el-input
        v-model="taskStore.filters.keyword"
        placeholder="搜索任务标题..."
        clearable
        class="filter-input"
        @keyup.enter="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>

      <el-select
        v-model="taskStore.filters.status"
        placeholder="状态筛选"
        clearable
        class="filter-select"
      >
        <el-option label="待办" value="TODO" />
        <el-option label="进行中" value="IN_PROGRESS" />
        <el-option label="已完成" value="DONE" />
      </el-select>

      <el-select
        v-model="taskStore.filters.priority"
        placeholder="优先级筛选"
        clearable
        class="filter-select"
      >
        <el-option label="高" value="HIGH" />
        <el-option label="中" value="MEDIUM" />
        <el-option label="低" value="LOW" />
      </el-select>

      <el-date-picker
        v-model="deadlineRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        value-format="YYYY-MM-DD"
        class="filter-date"
      />

      <div class="filter-actions">
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon> 搜索
        </el-button>

        <el-button @click="handleReset">
          <el-icon><Refresh /></el-icon> 重置
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Search, Refresh, List, Grid } from '@element-plus/icons-vue'
import { useTaskStore } from '@/stores/task'

const emit = defineEmits(['filter-change'])

const taskStore = useTaskStore()
const deadlineRange = ref(null)

function syncDeadlineRange() {
  if (deadlineRange.value && deadlineRange.value.length === 2) {
    taskStore.filters.deadlineStart = deadlineRange.value[0]
    taskStore.filters.deadlineEnd = deadlineRange.value[1]
  } else {
    taskStore.filters.deadlineStart = ''
    taskStore.filters.deadlineEnd = ''
  }
}

function handleSearch() {
  syncDeadlineRange()
  emit('filter-change', {
    keyword: taskStore.filters.keyword,
    status: taskStore.filters.status,
    priority: taskStore.filters.priority,
    deadlineStart: taskStore.filters.deadlineStart,
    deadlineEnd: taskStore.filters.deadlineEnd
  })
}

function handleReset() {
  taskStore.resetFilters()
  deadlineRange.value = null
  emit('filter-change', {
    keyword: '',
    status: '',
    priority: '',
    deadlineStart: '',
    deadlineEnd: ''
  })
}
</script>

<style scoped>
.task-filter-bar {
  width: 100%;
  margin-bottom: 18px;
  padding: 18px;
  border: 1px solid rgba(191, 219, 254, 0.68);
  border-radius: 14px;
  background:
    radial-gradient(circle at 96% 0%, rgba(37, 99, 235, 0.08), transparent 24%),
    linear-gradient(135deg, rgba(248, 250, 252, 0.98), rgba(255, 255, 255, 0.98));
  box-shadow: 0 8px 22px rgba(15, 23, 42, 0.04);
}

.filter-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 14px;
}

.filter-header h3 {
  margin: 0 0 4px;
  color: var(--text-main);
  font-size: 15px;
  font-weight: 900;
}

.filter-header p {
  margin: 0;
  color: var(--text-muted);
  font-size: 12px;
}

.filter-grid {
  display: grid;
  grid-template-columns: minmax(240px, 1.35fr) minmax(140px, 0.6fr) minmax(140px, 0.6fr) minmax(270px, 1fr) auto;
  gap: 12px;
  align-items: center;
}

.filter-input,
.filter-select,
.filter-date {
  width: 100%;
}

.filter-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  white-space: nowrap;
}

.view-toggle :deep(.el-button) {
  min-width: 78px;
}

@media (max-width: 1280px) {
  .filter-grid {
    grid-template-columns: minmax(240px, 1fr) repeat(2, minmax(140px, 0.6fr));
  }

  .filter-date {
    grid-column: span 2;
  }

  .filter-actions {
    justify-content: flex-start;
  }
}

@media (max-width: 760px) {
  .filter-header {
    align-items: flex-start;
    flex-direction: column;
  }

  .filter-grid {
    grid-template-columns: 1fr;
  }

  .filter-date {
    grid-column: auto;
  }

  .filter-actions,
  .filter-actions :deep(.el-button),
  .view-toggle,
  .view-toggle :deep(.el-button-group) {
    width: 100%;
  }
}
</style>

