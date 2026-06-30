<template>
  <article class="news-card card-hover">
    <div class="news-card-main">
      <div class="news-header">
        <span class="source-badge" :class="sourceClass">{{ news.source || '?' }}</span>
        <span class="news-time">{{ formatDate(news.publishedAt) }}</span>
      </div>
      <h3 class="news-title">
        <a :href="news.url" target="_blank" rel="noopener">{{ news.title }}</a>
      </h3>
      <p class="news-summary">{{ news.summary || '暂无摘要' }}</p>
      <div class="news-footer">
        <span v-if="news.linkedTaskCount" class="link-badge">
          <el-icon :size="14"><Connection /></el-icon>
          {{ news.linkedTaskCount }} 个关联任务
        </span>
        <a :href="news.url" target="_blank" rel="noopener" class="read-link">
          阅读原文 <el-icon :size="14"><TopRight /></el-icon>
        </a>
      </div>
    </div>
  </article>
</template>

<script setup>
import { computed } from 'vue'
import { Connection, TopRight } from '@element-plus/icons-vue'

const props = defineProps({ news: { type: Object, required: true } })

const sourceClass = computed(() => {
  const s = (props.news.source || '').toLowerCase()
  if (s.includes('dev.to')) return 'devto'
  if (s.includes('mock')) return 'mock'
  return 'other'
})

function formatDate(d) {
  if (!d) return ''
  const date = new Date(d)
  const now = new Date()
  const diff = now - date
  if (diff < 3600000) return Math.floor(diff / 60000) + ' 分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + ' 小时前'
  if (diff < 604800000) return Math.floor(diff / 86400000) + ' 天前'
  return date.toLocaleDateString('zh-CN')
}
</script>

<style scoped>
.news-card {
  position: relative;
  display: flex;
  height: 100%;
  min-height: 200px;
  background: #fff;
  border: 1px solid #eef2f7;
  border-radius: 12px;
  overflow: hidden;
  transition: transform .22s ease, box-shadow .22s ease, border-color .22s ease;
}
.news-card:hover {
  transform: translateY(-3px);
  border-color: rgba(37,99,235,.15);
  box-shadow: 0 12px 32px rgba(15,23,42,.1);
}
.news-card::before {
  content: '';
  position: absolute;
  left: 0; top: 0; bottom: 0;
  width: 3px;
  background: linear-gradient(180deg, #2563eb, #38bdf8);
}
.news-card-main {
  display: flex; flex-direction: column; gap: 10px;
  width: 100%; padding: 20px 20px 18px 26px;
}
.news-header {
  display: flex; align-items: center; justify-content: space-between; gap: 8px;
}
.source-badge {
  font-size: 11px; font-weight: 700; padding: 2px 10px; border-radius: 999px;
  color: #fff; letter-spacing: .5px;
}
.source-badge.devto { background: linear-gradient(135deg,#2563eb,#38bdf8); }
.source-badge.mock  { background: #94a3b8; }
.source-badge.other { background: #6366f1; }
.news-time { font-size: 12px; color: #94a3b8; }
.news-title { margin: 0; font-size: 16px; font-weight: 700; line-height: 1.5; }
.news-title a { color: #1e293b; text-decoration: none; }
.news-title a:hover { color: #2563eb; }
.news-summary {
  flex: 1; font-size: 13px; line-height: 1.7; color: #64748b;
  display: -webkit-box; -webkit-line-clamp: 3; -webkit-box-orient: vertical; overflow: hidden;
}
.news-footer {
  display: flex; align-items: center; justify-content: space-between;
  padding-top: 10px; border-top: 1px solid #f1f5f9;
}
.link-badge {
  display: inline-flex; align-items: center; gap: 4px;
  font-size: 12px; font-weight: 600; color: #2563eb;
  background: #eff6ff; padding: 3px 10px; border-radius: 999px;
}
.read-link {
  display: inline-flex; align-items: center; gap: 3px;
  font-size: 12px; font-weight: 600; color: #64748b; text-decoration: none;
}
.read-link:hover { color: #2563eb; }
</style>


