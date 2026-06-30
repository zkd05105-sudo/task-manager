<template>
  <PageContainer title="任务管理" subtitle="查看、筛选、分配和跟踪团队任务">
    <template #actions>
      <el-button class="create-button" type="primary" @click="openCreateDialog">
        <el-icon><Plus /></el-icon>新建任务
      </el-button>
      <el-button class="export-button" @click="handleExportCsv">
        <el-icon><Download /></el-icon>导出当前页 CSV
      </el-button>
    </template>

    <!-- 筛选栏 -->
    <TaskFilterBar @filter-change="handleFilter" />

    <section class="task-workspace">
      <!-- 加载态 -->
      <LoadingSkeleton v-if="taskStore.loading" :rows="6" />

      <!-- 表格视图 -->
      <template v-else-if="taskStore.viewMode === 'table'">
        <TaskTable
          v-if="taskStore.tasks.length"
          :tasks="taskStore.tasks"
          :loading="taskStore.loading"
          @status-change="handleStatus"
          @edit="openEditDialog"
          @delete="handleDelete"
          @view="openDetail"
        />
        <EmptyState v-else description="暂无任务，点击右上角创建第一个任务" />
      </template>

      <!-- 卡片视图 -->
      <template v-else>
        <div class="task-card-grid" v-if="taskStore.tasks.length">
          <TaskCard
            v-for="t in taskStore.tasks"
            :key="t.id"
            :task="t"
            @status-change="(taskId, newStatus) => handleStatus(taskId, newStatus)"
            @edit="openEditDialog(t)"
            @delete="handleDelete(t.id)"
            @view="openDetail(t.id)"
          />
        </div>
        <EmptyState v-else description="暂无任务" />
      </template>

      <!-- 分页 -->
      <div class="pagination-wrap" v-if="taskStore.total > taskStore.pagination.pageSize">
        <el-pagination
          v-model:current-page="taskStore.pagination.page"
          :page-size="taskStore.pagination.pageSize"
          :total="taskStore.total"
          layout="total, prev, pager, next"
          @current-change="taskStore.fetchTasks"
        />
      </div>
    </section>

    <!-- 创建/编辑弹窗 -->
    <TaskFormDialog v-model="dialogVisible" :task="editingTask" @success="taskStore.fetchTasks" />

    <!-- 详情抽屉 -->
    <TaskDetailDrawer v-model="drawerVisible" :task-id="detailTaskId" />
  </PageContainer>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useTaskStore } from '@/stores/task'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Download, Plus } from '@element-plus/icons-vue'
import { exportTasksToCsv } from '@/utils/exportCsv'
import PageContainer from '@/components/common/PageContainer.vue'
import LoadingSkeleton from '@/components/common/LoadingSkeleton.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import TaskFilterBar from '@/components/task/TaskFilterBar.vue'
import TaskCard from '@/components/task/TaskCard.vue'
import TaskTable from '@/components/task/TaskTable.vue'
import TaskFormDialog from '@/components/task/TaskFormDialog.vue'
import TaskDetailDrawer from '@/components/task/TaskDetailDrawer.vue'

const taskStore = useTaskStore()
const dialogVisible = ref(false)
const editingTask = ref(null)
const drawerVisible = ref(false)
const detailTaskId = ref(null)

onMounted(() => taskStore.fetchTasks())

function handleFilter() { taskStore.pagination.page = 1; taskStore.fetchTasks() }

function openCreateDialog() { editingTask.value = null; dialogVisible.value = true }
function openEditDialog(task) { editingTask.value = task; dialogVisible.value = true }
function openDetail(taskId) { detailTaskId.value = taskId; drawerVisible.value = true }

function handleExportCsv() {
  if (!taskStore.tasks.length) {
    ElMessage.warning('暂无可导出的任务')
    return
  }
  exportTasksToCsv(taskStore.tasks)
}

async function handleStatus(taskId, status) {
  await taskStore.doUpdateStatus(taskId, status)
}

async function handleDelete(taskId) {
  try {
    await ElMessageBox.confirm('确定要删除该任务吗？', '确认删除', { type: 'warning' })
    await taskStore.doDeleteTask(taskId)
  } catch { /* cancelled or error */ }
}
</script>

<style scoped>
.create-button {
  min-width: 108px;
  font-weight: 800;
}

.export-button {
  min-width: 148px;
  color: var(--primary-color);
  border-color: rgba(37, 99, 235, 0.22);
  background: var(--primary-light);
}

.task-workspace {
  display: flex;
  width: 100%;
  min-width: 0;
  min-height: calc(100vh - 292px);
  flex: 1;
  flex-direction: column;
  padding: 18px;
  border: 1px solid var(--border-soft);
  border-radius: 14px;
  background: linear-gradient(135deg, #ffffff 0%, #f8fbff 100%);
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.04);
}

.task-card-grid {
  display: grid;
  width: 100%;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 18px;
}

.pagination-wrap {
  margin-top: auto;
  display: flex;
  justify-content: flex-end;
  padding-top: 18px;
  border-top: 1px solid var(--border-soft);
}

@media (max-width: 900px) {
  .task-workspace {
    min-height: 420px;
    padding: 14px;
  }

  .create-button,
  .export-button {
    min-width: 0;
  }
}
</style>

