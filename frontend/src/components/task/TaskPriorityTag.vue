<template>
  <el-tag class="task-priority-tag" :type="tagType" effect="light" size="default">{{ priorityLabel }}</el-tag>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  priority: { type: String, default: 'MEDIUM' }
})

const priorityMap = {
  HIGH: { label: '高', type: 'danger' },
  MEDIUM: { label: '中', type: 'warning' },
  LOW: { label: '低', type: 'success' }
}

const priorityLabel = computed(() => priorityMap[props.priority]?.label || props.priority)
const tagType = computed(() => priorityMap[props.priority]?.type || 'info')
</script>

<style scoped>
.task-priority-tag {
  min-width: 42px;
  justify-content: center;
}
</style>

