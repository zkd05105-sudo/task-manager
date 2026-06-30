import { defineStore } from 'pinia'
import { ref, reactive } from 'vue'
import { listNews, refreshNews, linkTaskNews, unlinkTaskNews, getNewsByTask } from '@/api/news'
import { ElMessage } from 'element-plus'

export const useNewsStore = defineStore('news', () => {
  const newsList = ref([])
  const total = ref(0)
  const loading = ref(false)
  const refreshing = ref(false)
  const keyword = ref('')
  const pagination = reactive({ page: 1, pageSize: 10 })

  // 获取资讯列表
  async function fetchNews() {
    loading.value = true
    try {
      const params = { page: pagination.page, pageSize: pagination.pageSize }
      if (keyword.value) params.keyword = keyword.value
      const result = await listNews(params)
      newsList.value = result.records
      total.value = result.total
    } finally {
      loading.value = false
    }
  }

  // 手动刷新资讯
  async function doRefresh() {
    refreshing.value = true
    try {
      const result = await refreshNews()
      ElMessage.success(`刷新成功，获取 ${result.fetchedCount} 条资讯`)
      pagination.page = 1
      await fetchNews()
    } catch {
      // 错误已由拦截器处理
    } finally {
      refreshing.value = false
    }
  }

  // 获取任务关联资讯
  async function fetchTaskNews(taskId) {
    return await getNewsByTask(taskId)
  }

  // 关联资讯到任务
  async function doLink(newsId, taskId) {
    await linkTaskNews(newsId, taskId)
    ElMessage.success('资讯已关联')
  }

  // 取消关联
  async function doUnlink(newsId, taskId) {
    await unlinkTaskNews(newsId, taskId)
    ElMessage.success('关联已取消')
  }

  // 根据关键词搜索（用于 NewsAssociation）
  async function fetchNewsWithKeyword(keyword) {
    const params = { keyword, page: 1, pageSize: 20 }
    return await listNews(params)
  }

  return {
    newsList, total, loading, refreshing, keyword, pagination,
    fetchNews, doRefresh, fetchTaskNews, doLink, doUnlink, fetchNewsWithKeyword
  }
})


