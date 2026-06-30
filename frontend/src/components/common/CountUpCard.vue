<template>
  <el-card class="count-up-card card-hover" shadow="never" :style="{ '--card-accent': color }">
    <div class="count-up-body">
      <div class="count-up-content">
        <span class="count-up-label">{{ label }}</span>
        <div class="count-up-value">
          <span class="count-up-number">{{ displayValue }}</span>
          <span v-if="suffix" class="count-up-suffix">{{ suffix }}</span>
        </div>
        <p v-if="description" class="count-up-desc">{{ description }}</p>
      </div>
      <div v-if="icon" class="count-up-icon" :style="{ backgroundColor: color }">
        <component :is="icon" />
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'

const props = defineProps({
  label: { type: String, required: true },
  value: { type: Number, default: 0 },
  icon: { type: [Object, Function], default: null },
  color: { type: String, default: '#3b82f6' },
  suffix: { type: String, default: '' },
  description: { type: String, default: '' }
})

const displayValue = ref(0)

function easeOutCubic(t) {
  return 1 - Math.pow(1 - t, 3)
}

function animate(from, to, duration = 1000) {
  const startTime = performance.now()
  function step(currentTime) {
    const elapsed = currentTime - startTime
    const progress = Math.min(elapsed / duration, 1)
    const easedProgress = easeOutCubic(progress)
    displayValue.value = Math.round(from + (to - from) * easedProgress)
    if (progress < 1) {
      requestAnimationFrame(step)
    }
  }
  requestAnimationFrame(step)
}

watch(
  () => props.value,
  (newVal) => {
    animate(displayValue.value, newVal)
  }
)

onMounted(() => {
  animate(0, props.value)
})
</script>

<style scoped>
.count-up-card {
  position: relative;
  height: 100%;
  overflow: hidden;
}

.count-up-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: var(--card-accent);
}

.count-up-card::after {
  content: '';
  position: absolute;
  width: 110px;
  height: 110px;
  right: -44px;
  top: -48px;
  border-radius: 50%;
  background: rgba(37, 99, 235, 0.08);
  pointer-events: none;
}

.count-up-card :deep(.el-card__body) {
  height: 100%;
  padding: 22px 24px;
  position: relative;
  z-index: 1;
}

.count-up-body {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  min-height: 124px;
}

.count-up-content {
  flex: 1;
  min-width: 0;
}

.count-up-label {
  font-size: 14px;
  color: var(--text-secondary);
  display: block;
  margin-bottom: 10px;
}

.count-up-value {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.count-up-number {
  font-size: 34px;
  font-weight: 800;
  color: var(--text-main);
  line-height: 1;
}

.count-up-suffix {
  font-size: 14px;
  font-weight: 700;
  color: var(--success-color);
}

.count-up-desc {
  margin-top: 14px;
  color: var(--text-muted);
  font-size: 12px;
  line-height: 1.5;
}

.count-up-icon {
  width: 46px;
  height: 46px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 21px;
  flex-shrink: 0;
  margin-left: 16px;
  box-shadow: 0 12px 24px rgba(37, 99, 235, 0.16);
}
</style>

