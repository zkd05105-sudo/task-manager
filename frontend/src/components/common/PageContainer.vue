<template>
  <div class="page-container">
    <div class="page-header" v-if="title || subtitle || $slots.actions">
      <div class="page-title-group">
        <h2 class="page-title" v-if="title">{{ title }}</h2>
        <p class="page-subtitle" v-if="subtitle">{{ subtitle }}</p>
      </div>
      <div class="page-actions"><slot name="actions" /></div>
    </div>
    <div class="page-body"><slot /></div>
  </div>
</template>

<script setup>
defineProps({
  title: { type: String, default: '' },
  subtitle: { type: String, default: '' }
})
</script>

<style scoped>
.page-container {
  position: relative;
  display: flex;
  align-self: stretch;
  width: 100%;
  max-width: none;
  min-width: 0;
  min-height: calc(100vh - 120px);
  margin: 0;
  flex-direction: column;
  background: rgba(255, 255, 255, 0.94);
  border: 1px solid rgba(226, 232, 240, 0.86);
  border-radius: 16px;
  padding: 24px;
  box-shadow: var(--shadow-card);
  backdrop-filter: blur(12px);
  overflow: visible;
  box-sizing: border-box;
}

.page-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, var(--primary-dark), var(--primary-color), #38bdf8);
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 22px;
  padding-bottom: 18px;
  border-bottom: 1px solid var(--border-soft);
}

.page-title-group {
  min-width: 0;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 22px;
  font-weight: 800;
  color: var(--text-main);
  margin: 0;
  letter-spacing: 0;
}

.page-title::before {
  content: '';
  width: 4px;
  height: 20px;
  border-radius: 999px;
  background: linear-gradient(180deg, var(--primary-color), #38bdf8);
}

.page-subtitle {
  margin: 8px 0 0 14px;
  color: var(--text-secondary);
  font-size: 14px;
  line-height: 1.5;
}

.page-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  flex-wrap: wrap;
  flex-shrink: 0;
}

.page-body {
  display: flex;
  min-width: 0;
  min-height: auto;
  flex: 1 1 auto;
  flex-direction: column;
  padding-bottom: 4px;
}

@media (max-width: 900px) {
  .page-container {
    min-height: calc(100vh - 96px);
    padding: 18px;
  }

  .page-header {
    align-items: flex-start;
    flex-direction: column;
  }

  .page-actions {
    justify-content: flex-start;
    width: 100%;
  }
}
</style>

