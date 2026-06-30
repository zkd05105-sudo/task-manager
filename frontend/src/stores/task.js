import { defineStore } from 'pinia'
import { ref, reactive } from 'vue'
import { listTasks, getTask, createTask, updateTask, updateTaskStatus, deleteTask } from '@/api/task'
import { ElMessage } from 'element-plus'

export const useTaskStore = defineStore('task', () => {
  const tasks = ref([])
  const total = ref(0)
  const loading = ref(false)
  const currentTask = ref(null)

  const filters = reactive({
    status: '',
    assigneeId: null,
    keyword: '',
    priority: '',
    deadlineStart: '',
    deadlineEnd: ''
  })

  const pagination = reactive({ page: 1, pageSize: 10 })
  const viewMode = ref(localStorage.getItem('taskViewMode') || 'table')

  // 获取任务列表
  async function fetchTasks() {
    loading.value = true
    try {
      const params = { page: pagination.page, pageSize: pagination.pageSize }
      if (filters.status) params.status = filters.status
      if (filters.assigneeId) params.assigneeId = filters.assigneeId
      if (filters.keyword) params.keyword = filters.keyword
      if (filters.priority) params.priority = filters.priority
      if (filters.deadlineStart) params.deadlineStart = filters.deadlineStart
      if (filters.deadlineEnd) params.deadlineEnd = filters.deadlineEnd
      const result = await listTasks(params)
      tasks.value = result.records
      total.value = result.total
    } finally {
      loading.value = false
    }
  }

  // 获取单个任务详情
  async function fetchTaskDetail(id) {
    currentTask.value = await getTask(id)
    return currentTask.value
  }

  // 创建任务
  async function doCreateTask(data) {
    await createTask(data)
    ElMessage.success('任务创建成功')
    await fetchTasks()
  }

  // 编辑任务
  async function doUpdateTask(id, data) {
    await updateTask(id, data)
    ElMessage.success('任务更新成功')
    await fetchTasks()
  }

  // 切换状态
  async function doUpdateStatus(id, status) {
    await updateTaskStatus(id, status)
    ElMessage.success('任务状态已更新')
    await fetchTasks()
  }

  // 删除任务
  async function doDeleteTask(id) {
    await deleteTask(id)
    ElMessage.success('任务已删除')
    await fetchTasks()
  }

  // 切换视图模式
  function setViewMode(mode) {
    viewMode.value = mode
    localStorage.setItem('taskViewMode', mode)
  }

  // 重置筛选
  function resetFilters() {
    Object.assign(filters, {
      status: '', assigneeId: null, keyword: '', priority: '',
      deadlineStart: '', deadlineEnd: ''
    })
    pagination.page = 1
    fetchTasks()
  }

  return {
    tasks, total, loading, currentTask,
    filters, pagination, viewMode,
    fetchTasks, fetchTaskDetail,
    doCreateTask, doUpdateTask, doUpdateStatus, doDeleteTask,
    setViewMode, resetFilters
  }
})


