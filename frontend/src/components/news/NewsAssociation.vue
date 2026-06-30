<template>
  <div class="news-association">
    <div class="assoc-toolbar">
      <el-input
        v-model="searchKey"
        placeholder="搜索技术资讯关键词，例如：Spring Security"
        size="default"
        class="assoc-input"
        clearable
        @clear="doSearch"
        @keyup.enter="doSearch"
      >
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-button type="primary" :loading="searchLoading" @click="doSearch">
        <el-icon><Search /></el-icon>
        搜索
      </el-button>
    </div>

    <div class="assoc-status-row">
      <span class="assoc-note">搜索后可勾选资讯作为任务参考资料</span>
      <el-tag v-if="linkedIds.size" size="small" type="primary">已关联 {{ linkedIds.size }} 条</el-tag>
      <el-tag v-else size="small" type="info">暂无关联</el-tag>
    </div>

    <div v-if="!taskId" class="assoc-tip">
      新建任务保存后，可在编辑任务时继续关联资讯。
    </div>

    <div v-if="searchLoading" class="assoc-loading"><LoadingSkeleton :rows="3" /></div>
    <div v-else-if="!searchResults.length" class="assoc-empty">
      <div class="empty-dot"></div>
      <span>{{ searchKey.trim() ? '暂无匹配资讯' : '输入关键词后搜索资讯' }}</span>
    </div>
    <div v-else class="assoc-list">
      <div v-for="n in searchResults" :key="n.id" class="assoc-item" :class="{ linked: isLinked(n.id) }">
        <el-checkbox :model-value="isLinked(n.id)" :disabled="!taskId" @change="(val) => toggleLink(n.id, val)" />
        <div class="assoc-content">
          <span class="assoc-title">{{ n.title }}</span>
          <small>{{ n.summary || '暂无摘要' }}</small>
        </div>
        <el-tag size="small" type="info">{{ n.source || '未知来源' }}</el-tag>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { useNewsStore } from '@/stores/news'
import LoadingSkeleton from '@/components/common/LoadingSkeleton.vue'

const props = defineProps({ taskId: Number, visible: Boolean })
const emit = defineEmits(['linked'])
const newsStore = useNewsStore()
const searchKey = ref('')
const searchResults = ref([])
const searchLoading = ref(false)
const linkedIds = ref(new Set())

// 加载已关联资讯
async function loadLinked() {
  if (!props.taskId) return
  try {
    const list = await newsStore.fetchTaskNews(props.taskId)
    linkedIds.value = new Set(list.map(n => n.id))
  } catch { /* 403 or empty */ }
}

// 搜索资讯
async function doSearch() {
  if (!searchKey.value.trim()) {
    searchResults.value = []
    return
  }
  searchLoading.value = true
  try {
    const result = await newsStore.fetchNewsWithKeyword(searchKey.value.trim())
    searchResults.value = result.records || []
  } catch { searchResults.value = [] }
  finally { searchLoading.value = false }
}

// 是否已关联
function isLinked(newsId) { return linkedIds.value.has(newsId) }

// 切换关联
async function toggleLink(newsId, checked) {
  if (!props.taskId) return
  try {
    if (checked) {
      await newsStore.doLink(newsId, props.taskId)
      linkedIds.value.add(newsId)
    } else {
      await newsStore.doUnlink(newsId, props.taskId)
      linkedIds.value.delete(newsId)
    }
    emit('linked')
  } catch { /* 403 handled by interceptor */ }
}

watch(() => props.visible, (v) => { if (v && props.taskId) loadLinked() })
onMounted(() => { if (props.taskId) loadLinked() })
</script>

<style scoped>
.news-association {
  padding: 14px;
  border: 1px solid rgba(191, 219, 254, 0.86);
  border-radius: var(--radius-card);
  background: rgba(255, 255, 255, 0.72);
}

.assoc-toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
}

.assoc-input {
  flex: 1;
}

.assoc-status-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 10px;
}

.assoc-note {
  color: var(--text-muted);
  font-size: 12px;
}

.assoc-tip {
  margin-top: 12px;
  padding: 10px 12px;
  border: 1px solid rgba(245, 158, 11, 0.24);
  border-radius: 10px;
  color: #92400e;
  background: #fffbeb;
  font-size: 13px;
}

.assoc-loading {
  padding: 12px 0 0;
}

.assoc-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  min-height: 82px;
  margin-top: 12px;
  border: 1px dashed #cbd5e1;
  border-radius: 12px;
  color: var(--text-muted);
  background: #f8fafc;
  font-size: 13px;
}

.empty-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #93c5fd;
  box-shadow: 0 0 0 5px rgba(147, 197, 253, 0.18);
}

.assoc-list {
  display: grid;
  gap: 10px;
  max-height: 260px;
  margin-top: 12px;
  overflow-y: auto;
}

.assoc-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 11px 12px;
  border: 1px solid var(--border-soft);
  border-radius: 12px;
  background: #fff;
  transition: border-color 0.18s ease, box-shadow 0.18s ease, transform 0.18s ease;
}

.assoc-item:hover {
  transform: translateY(-1px);
  border-color: rgba(37, 99, 235, 0.24);
  box-shadow: 0 10px 22px rgba(15, 23, 42, 0.07);
}

.assoc-item.linked {
  border-color: rgba(37, 99, 235, 0.30);
  background: #eff6ff;
}

.assoc-content {
  display: flex;
  flex: 1;
  min-width: 0;
  flex-direction: column;
  gap: 4px;
}

.assoc-title {
  min-width: 0;
  color: var(--text-main);
  font-size: 13px;
  font-weight: 800;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.assoc-content small {
  color: var(--text-muted);
  font-size: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

@media (max-width: 760px) {
  .assoc-toolbar {
    align-items: stretch;
    flex-direction: column;
  }
}
</style>

