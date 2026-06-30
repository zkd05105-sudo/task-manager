<template>
  <div class="empty-state">
    <el-empty :description="description" :image-size="120">
      <slot />
    </el-empty>
  </div>
</template>

<script setup>
defineProps({
  description: { type: String, default: '暂无数据' }
})
</script>

<style scoped>
.empty-state {
  padding: 34px 16px;
  border: 1px dashed #cbd5e1;
  border-radius: var(--radius-card);
  background: linear-gradient(135deg, rgba(239, 246, 255, 0.72), rgba(255, 255, 255, 0.9));
}

.empty-state :deep(.el-empty__description p) {
  color: var(--text-secondary);
  font-size: 14px;
}
</style>

