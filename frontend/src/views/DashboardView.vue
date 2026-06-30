<template>
  <PageContainer title="仪表盘" subtitle="查看任务进展、风险提醒和优先级分布">
    <template #actions>
      <span class="welcome-text">
        <el-icon><UserFilled /></el-icon>
        {{ authStore.currentUser?.realName }}（{{ authStore.isMentor ? '导师' : '实习生' }}）
      </span>
    </template>

    <LoadingSkeleton v-if="loading" :rows="4" />

    <el-result v-else-if="errorMsg" status="error" :title="errorMsg">
      <template #extra><el-button type="primary" @click="loadStats">重新加载</el-button></template>
    </el-result>

    <div v-else class="dashboard-stack">
      <!-- 欢迎区 -->
      <div class="welcome-row">
        <div class="welcome-msg">
          <strong>{{ authStore.currentUser?.realName }}，欢迎回来</strong>
          <span>{{ authStore.isMentor ? '当前视图展示全部任务进展' : '当前视图聚焦分配给你的任务' }}</span>
        </div>
        <span class="role-pill">
          <el-icon><UserFilled /></el-icon>
          {{ authStore.isMentor ? '导师视图 / 可查看全部任务' : '实习生视图 / 仅查看本人任务' }}
        </span>
      </div>

      <!-- 风险概览 3 卡片 -->
      <div class="risk-row">
        <div class="risk-card risk-completion">
          <div class="risk-icon-wrap"><el-icon :size="22"><CircleCheck /></el-icon></div>
          <div class="risk-info">
            <span class="risk-num">{{ animatedCompletion }}</span>
            <span class="risk-unit">%</span>
            <span class="risk-label">完成率</span>
          </div>
        </div>
        <div class="risk-card risk-overdue">
          <div class="risk-icon-wrap"><el-icon :size="22"><WarningFilled /></el-icon></div>
          <div class="risk-info">
            <span class="risk-num">{{ animatedOverdue }}</span>
            <span class="risk-label">逾期任务</span>
          </div>
        </div>
        <div class="risk-card risk-upcoming">
          <div class="risk-icon-wrap"><el-icon :size="22"><Clock /></el-icon></div>
          <div class="risk-info">
            <span class="risk-num">{{ animatedUpcoming }}</span>
            <span class="risk-label">即将到期</span>
          </div>
        </div>
      </div>

      <!-- 任务统计 4 卡片 -->
      <StatsCards :stats="stats" />

      <!-- 图表 -->
      <el-row :gutter="20">
        <el-col :span="12">
          <StatusChart :stats="stats" />
        </el-col>
        <el-col :span="12">
          <PriorityChart :stats="stats" />
        </el-col>
      </el-row>

      <!-- 到期提醒 -->
      <el-row>
        <el-col :span="24">
          <DeadlineAlert :stats="stats" />
        </el-col>
      </el-row>
    </div>
  </PageContainer>
</template>

<script setup>
import { computed, ref, onMounted, watch } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { getDashboardStats } from '@/api/dashboard'
import PageContainer from '@/components/common/PageContainer.vue'
import LoadingSkeleton from '@/components/common/LoadingSkeleton.vue'
import StatsCards from '@/components/dashboard/StatsCards.vue'
import StatusChart from '@/components/dashboard/StatusChart.vue'
import PriorityChart from '@/components/dashboard/PriorityChart.vue'
import DeadlineAlert from '@/components/dashboard/DeadlineAlert.vue'
import { CircleCheck, Clock, UserFilled, WarningFilled } from '@element-plus/icons-vue'

const authStore = useAuthStore()
const stats = ref({})
const loading = ref(true)
const errorMsg = ref('')

// 动画数字
const animatedCompletion = ref(0)
const animatedOverdue = ref(0)
const animatedUpcoming = ref(0)

const completionPercent = computed(() => Math.round((stats.value.completionRate || 0) * 100))
const overdueCount = computed(() => (stats.value.overdueTasks || []).length)
const upcomingCount = computed(() => (stats.value.upcomingDeadlines || []).length)

function animateTo(targets) {
  const duration = 800
  const startTime = Date.now()
  const starts = { completion: animatedCompletion.value, overdue: animatedOverdue.value, upcoming: animatedUpcoming.value }
  function step() {
    const elapsed = Date.now() - startTime
    const progress = Math.min(elapsed / duration, 1)
    const eased = 1 - Math.pow(1 - progress, 3) // easeOutCubic
    animatedCompletion.value = Math.round(starts.completion + (targets.completion - starts.completion) * eased)
    animatedOverdue.value = Math.round(starts.overdue + (targets.overdue - starts.overdue) * eased)
    animatedUpcoming.value = Math.round(starts.upcoming + (targets.upcoming - starts.upcoming) * eased)
    if (progress < 1) requestAnimationFrame(step)
  }
  requestAnimationFrame(step)
}

watch([completionPercent, overdueCount, upcomingCount], ([c, o, u]) => {
  animateTo({ completion: c, overdue: o, upcoming: u })
})

async function loadStats() {
  loading.value = true
  errorMsg.value = ''
  try {
    stats.value = await getDashboardStats()
  } catch {
    errorMsg.value = '加载失败，检查后端是否启动'
  } finally {
    loading.value = false
  }
}

onMounted(loadStats)
</script>

<style scoped>
.dashboard-stack { display: flex; flex-direction: column; gap: 20px; }

/* 欢迎区 */
.welcome-row {
  display: flex; align-items: center; justify-content: space-between; gap: 16px;
  padding: 16px 20px; border-radius: 10px;
  background: linear-gradient(135deg, #eff6ff, #dbeafe);
  border: 1px solid #bfdbfe;
}
.welcome-msg { display: flex; flex-direction: column; gap: 2px; }
.welcome-msg strong { font-size: 16px; color: #1e3a8a; }
.welcome-msg span { font-size: 13px; color: #64748b; }
.role-pill {
  display: inline-flex; align-items: center; gap: 6px; flex-shrink: 0;
  padding: 5px 12px; border-radius: 999px; font-size: 12px; font-weight: 600;
  color: #1e40af; background: #fff; border: 1px solid #bfdbfe;
}

/* 风险概览 */
.risk-row { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }
.risk-card {
  display: flex; align-items: center; gap: 16px;
  padding: 20px 24px; border-radius: 12px; border: 1px solid #e5e7eb;
  background: #fff; transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.risk-card:hover { transform: translateY(-2px); box-shadow: 0 8px 24px rgba(0,0,0,0.08); }
.risk-icon-wrap {
  width: 44px; height: 44px; border-radius: 12px; display: flex;
  align-items: center; justify-content: center; flex-shrink: 0;
}
.risk-completion .risk-icon-wrap { background: #eff6ff; color: #3b82f6; }
.risk-overdue .risk-icon-wrap   { background: #fef2f2; color: #ef4444; }
.risk-upcoming .risk-icon-wrap  { background: #fffbeb; color: #f59e0b; }
.risk-info { display: flex; align-items: baseline; flex-wrap: wrap; gap: 4px 6px; }
.risk-num { font-size: 28px; font-weight: 700; color: #1e293b; }
.risk-completion .risk-num { color: #3b82f6; }
.risk-overdue .risk-num   { color: #ef4444; }
.risk-upcoming .risk-num  { color: #f59e0b; }
.risk-unit { font-size: 16px; font-weight: 600; color: #3b82f6; }
.risk-label { font-size: 13px; color: #94a3b8; width: 100%; }

.welcome-text { display: flex; align-items: center; gap: 6px; font-size: 14px; color: #64748b; }

@media (max-width: 768px) {
  .welcome-row { flex-direction: column; align-items: flex-start; }
  .risk-row { grid-template-columns: 1fr; }
}
</style>


