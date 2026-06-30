<template>
  <el-drawer v-model="visible" class="task-detail-drawer" title="任务详情" size="500px">
    <template v-if="loading">
      <LoadingSkeleton :rows="6" />
    </template>
    <template v-else-if="task">
      <div class="detail-summary">
        <h3>{{ task.title }}</h3>
        <div class="detail-tags">
          <TaskStatusBadge :status="task.status" />
          <TaskPriorityTag :priority="task.priority" />
          <DeadlineTag :deadline="task.deadline" :status="task.status" />
        </div>
      </div>

      <el-descriptions :column="1" border class="detail-descriptions">
        <el-descriptions-item label="负责人">{{ task.assigneeName }}</el-descriptions-item>
        <el-descriptions-item label="创建人">{{ task.creatorName }}</el-descriptions-item>
        <el-descriptions-item label="到期日期">
          <DeadlineTag :deadline="task.deadline" :status="task.status" />
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDate(task.createdAt) }}</el-descriptions-item>
        <el-descriptions-item label="描述">{{ task.description || '无' }}</el-descriptions-item>
      </el-descriptions>

      <!-- 关联资讯 -->
      <el-divider />
      <h4 class="section-title">关联资讯</h4>
      <div v-if="linkedNews.length" class="linked-news-list">
        <div v-for="n in linkedNews" :key="n.id" class="linked-news-item">
          <span class="news-title">{{ n.title }}</span>
          <el-tag size="small" type="info">{{ n.source }}</el-tag>
          <el-link :href="n.url" target="_blank" type="primary" :underline="false">查看原文</el-link>
        </div>
      </div>
      <el-empty v-else description="暂无关联资讯" :image-size="60" />
    </template>
  </el-drawer>
</template>

<script setup>
import { ref, watch, computed } from 'vue'
import { useTaskStore } from '@/stores/task'
import { useNewsStore } from '@/stores/news'
import TaskStatusBadge from './TaskStatusBadge.vue'
import TaskPriorityTag from './TaskPriorityTag.vue'
import DeadlineTag from './DeadlineTag.vue'
import LoadingSkeleton from '@/components/common/LoadingSkeleton.vue'

const props = defineProps({
  modelValue: Boolean,
  taskId: { type: Number, default: null }
})
const emit = defineEmits(['update:modelValue'])

const taskStore = useTaskStore()
const newsStore = useNewsStore()
const loading = ref(false)
const task = ref(null)
const linkedNews = ref([])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

watch(() => props.taskId, async (id) => {
  if (!id) return
  loading.value = true
  try {
    const t = await taskStore.fetchTaskDetail(id)
    task.value = t
    linkedNews.value = t.linkedNews || []
  } catch { /* 403 handled */ }
  finally { loading.value = false }
}, { immediate: true })

function formatDate(d) {
  if (!d) return '-'
  return new Date(d).toLocaleString('zh-CN')
}
</script>

<style scoped>
:deep(.task-detail-drawer .el-drawer__header) {
  margin-bottom: 0;
  padding: 20px 24px;
  border-bottom: 1px solid var(--border-soft);
  color: var(--text-main);
  font-weight: 800;
}

.detail-summary {
  margin-bottom: 16px;
  padding: 18px;
  border: 1px solid rgba(191, 219, 254, 0.72);
  border-radius: var(--radius-card);
  background: linear-gradient(135deg, #eff6ff, #ffffff);
}

.detail-summary h3 {
  margin: 0 0 12px;
  color: var(--text-main);
  font-size: 18px;
  line-height: 1.5;
}

.detail-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.detail-descriptions :deep(.el-descriptions__label) {
  width: 96px;
  color: var(--text-secondary);
  font-weight: 700;
  background: #f8fafc;
}

.section-title {
  margin-bottom: 12px;
  color: var(--text-main);
  font-size: 15px;
  font-weight: 800;
}

.linked-news-list {
  display: grid;
  gap: 10px;
}

.linked-news-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 11px 12px;
  border: 1px solid var(--border-soft);
  border-radius: 10px;
  background: #fff;
}

.news-title {
  flex: 1;
  min-width: 0;
  color: var(--text-main);
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>

