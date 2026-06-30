<template>
  <PageContainer title="实时资讯" subtitle="获取技术资讯，并支持与任务关联">
    <NewsSearch :refreshing="newsStore.refreshing" @search="handleSearch" @refresh="newsStore.doRefresh" />

    <section class="news-workspace">
      <!-- 统计栏 -->
      <div class="news-stats-bar" v-if="!newsStore.loading && newsStore.total > 0">
        <span class="stats-count">共 <strong>{{ newsStore.total }}</strong> 条资讯</span>
        <span class="stats-hint" v-if="newsStore.refreshing">
          <el-icon class="is-loading"><Loading /></el-icon> 刷新中...
        </span>
      </div>

      <!-- 加载 -->
      <LoadingSkeleton v-if="newsStore.loading" :rows="5" />

      <!-- 空 -->
      <EmptyState v-else-if="!newsStore.newsList.length" description="暂无资讯，点击 &ldquo;刷新资讯&rdquo; 获取最新技术资讯" />

      <!-- 列表 -->
      <div v-else class="news-grid">
        <NewsCard v-for="n in newsStore.newsList" :key="n.id" :news="n" />
      </div>

      <!-- 分页 -->
      <div class="pagination-wrap" v-if="newsStore.total > newsStore.pagination.pageSize">
        <el-pagination
          v-model:current-page="newsStore.pagination.page"
          :page-size="newsStore.pagination.pageSize"
          :total="newsStore.total"
          layout="total, prev, pager, next"
          @current-change="newsStore.fetchNews"
        />
      </div>
    </section>
  </PageContainer>
</template>

<script setup>
import { onMounted } from 'vue'
import { useNewsStore } from '@/stores/news'
import { Loading } from '@element-plus/icons-vue'
import PageContainer from '@/components/common/PageContainer.vue'
import LoadingSkeleton from '@/components/common/LoadingSkeleton.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import NewsSearch from '@/components/news/NewsSearch.vue'
import NewsCard from '@/components/news/NewsCard.vue'

const newsStore = useNewsStore()

onMounted(() => newsStore.fetchNews())

function handleSearch(keyword) {
  newsStore.keyword = keyword
  newsStore.pagination.page = 1
  newsStore.fetchNews()
}
</script>

<style scoped>
.news-workspace {
  display: flex;
  width: 100%;
  min-width: 0;
  flex: 1;
  flex-direction: column;
  gap: 16px;
  padding: 20px;
  border: 1px solid #eef2f7;
  border-radius: 14px;
  background: linear-gradient(135deg, #fff 0%, #f8fbff 100%);
  box-shadow: 0 8px 24px rgba(15,23,42,.04);
}

.news-stats-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 14px;
  border-bottom: 1px solid #eef2f7;
}
.stats-count { font-size: 14px; color: #64748b; }
.stats-count strong { color: #1e293b; font-size: 18px; }
.stats-hint { font-size: 13px; color: #2563eb; display: flex; align-items: center; gap: 6px; }

.news-grid {
  display: grid;
  width: 100%;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.pagination-wrap {
  margin-top: auto;
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
  border-top: 1px solid #eef2f7;
}

@media (max-width: 1500px) { .news-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); } }
@media (max-width: 900px)  { .news-grid { grid-template-columns: 1fr; } .news-workspace { padding: 14px; } }
</style>


