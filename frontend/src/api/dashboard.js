import request from './request'

/** 仪表盘统计数据 */
export function getDashboardStats() {
  return request.get('/dashboard/stats')
}


