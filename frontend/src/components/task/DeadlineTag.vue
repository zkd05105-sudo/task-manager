<template>
  <el-tag class="deadline-tag" :type="tagType" effect="light" size="default">{{ label }}</el-tag>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  deadline: { type: String, default: null },
  status: { type: String, default: '' }
})

const label = computed(() => {
  if (props.status === 'DONE') return '已完成'
  if (!props.deadline) return '无到期日期'

  const now = new Date()
  const dl = new Date(props.deadline)
  const diffMs = dl.getTime() - now.getTime()
  const dayMs = 1000 * 60 * 60 * 24

  if (Number.isNaN(dl.getTime())) return '到期日期异常'
  if (diffMs < 0) {
    return `已逾期 ${Math.max(1, Math.ceil(Math.abs(diffMs) / dayMs))} 天`
  }
  const diffDays = Math.ceil(diffMs / dayMs)
  return diffDays <= 0 ? '今天到期' : `还剩 ${diffDays} 天`
})

const tagType = computed(() => {
  if (props.status === 'DONE') return 'info'
  if (!props.deadline) return 'info'

  const now = new Date()
  const dl = new Date(props.deadline)
  const diffMs = dl.getTime() - now.getTime()
  const dayMs = 1000 * 60 * 60 * 24

  if (Number.isNaN(dl.getTime())) return 'info'
  if (diffMs < 0) return 'danger'
  if (Math.ceil(diffMs / dayMs) <= 3) return 'warning'
  return 'success'
})
</script>

<style scoped>
.deadline-tag {
  justify-content: center;
  max-width: 128px;
}
</style>

