<template>
  <div class="news-search-bar">
    <div class="search-title">
      <h3>资讯检索</h3>
      <p>搜索关键词或刷新获取最新技术资讯</p>
    </div>
    <div class="search-controls">
      <el-input v-model="keyword" placeholder="搜索资讯标题或摘要..." clearable class="news-search-input" @clear="handleSearch" @keyup.enter="handleSearch">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button class="refresh-button" :loading="refreshing" @click="$emit('refresh')">
        <el-icon><Refresh /></el-icon> 刷新资讯
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'

defineProps({ refreshing: Boolean })
const emit = defineEmits(['search', 'refresh'])
const keyword = ref('')

function handleSearch() {
  emit('search', keyword.value)
}
</script>

<style scoped>
.news-search-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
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

.search-title {
  flex-shrink: 0;
}

.search-title h3 {
  margin: 0 0 4px;
  color: var(--text-main);
  font-size: 15px;
  font-weight: 900;
}

.search-title p {
  margin: 0;
  color: var(--text-muted);
  font-size: 12px;
}

.search-controls {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 12px;
  flex: 1;
  min-width: 0;
}

.news-search-input {
  width: min(460px, 100%);
}

.refresh-button {
  color: var(--primary-color);
  border-color: rgba(37, 99, 235, 0.22);
  background: var(--primary-light);
}

@media (max-width: 980px) {
  .news-search-bar {
    align-items: stretch;
    flex-direction: column;
  }

  .search-controls {
    justify-content: flex-start;
  }
}

@media (max-width: 760px) {
  .search-controls {
    align-items: stretch;
    flex-direction: column;
  }

  .news-search-input,
  .search-controls :deep(.el-button) {
    width: 100%;
  }
}
</style>

