import request from './request'

/** 用户列表（任务表单选择负责人） */
export function listUsers() {
  return request.get('/users')
}


