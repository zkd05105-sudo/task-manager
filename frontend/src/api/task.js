import request from './request'

/** 任务列表（分页+筛选） */
export function listTasks(params) {
  return request.get('/tasks', { params })
}

/** 任务详情 */
export function getTask(id) {
  return request.get(`/tasks/${id}`)
}

/** 创建任务 */
export function createTask(data) {
  return request.post('/tasks', data)
}

/** 编辑任务 */
export function updateTask(id, data) {
  return request.put(`/tasks/${id}`, data)
}

/** 切换任务状态 */
export function updateTaskStatus(id, status) {
  return request.patch(`/tasks/${id}/status`, { status })
}

/** 删除任务 */
export function deleteTask(id) {
  return request.delete(`/tasks/${id}`)
}


