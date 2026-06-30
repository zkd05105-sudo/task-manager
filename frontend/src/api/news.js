import request from './request'

/** 资讯列表 */
export function listNews(params) {
  return request.get('/news', { params })
}

/** 资讯详情 */
export function getNews(id) {
  return request.get(`/news/${id}`)
}

/** 手动刷新资讯 */
export function refreshNews() {
  return request.post('/news/refresh')
}

/** 关联资讯到任务 */
export function linkTaskNews(newsId, taskId) {
  return request.post(`/news/${newsId}/link/${taskId}`)
}

/** 取消关联 */
export function unlinkTaskNews(newsId, taskId) {
  return request.delete(`/news/${newsId}/link/${taskId}`)
}

/** 获取任务关联的资讯 */
export function getNewsByTask(taskId) {
  return request.get(`/news/task/${taskId}`)
}


