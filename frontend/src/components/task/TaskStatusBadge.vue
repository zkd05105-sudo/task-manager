<template>
  <el-tag class="task-status-badge" :type="tagType" effect="light" size="default">{{ statusLabel }}</el-tag>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  status: { type: String, default: 'TODO' }
})

const statusMap = {
  TODO: { label: '待办', type: 'info' },
  IN_PROGRESS: { label: '进行中', type: 'primary' },
  DONE: { label: '已完成', type: 'success' }
}

const statusLabel = computed(() => statusMap[props.status]?.label || props.status)
const tagType = computed(() => statusMap[props.status]?.type || 'info')
</script>

<style scoped>
.task-status-badge {
  min-width: 58px;
  justify-content: center;
}
</style>

