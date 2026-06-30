<template>
  <el-dialog
    v-model="visible"
    class="task-form-dialog"
    width="780px"
    :close-on-click-modal="false"
    @closed="resetForm"
  >
    <template #header>
      <div class="dialog-title-area">
        <span class="title-accent"></span>
        <div>
          <h3>{{ dialogTitle }}</h3>
          <p>{{ dialogSubtitle }}</p>
        </div>
      </div>
    </template>

    <div class="dialog-scroll-body">
      <el-alert
        v-if="isIntern"
        class="permission-tip"
        title="实习生账号仅可维护本人任务状态，部分字段由导师分配。"
        type="info"
        show-icon
        :closable="false"
      />

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="task-form">
        <section class="form-section">
          <div class="section-heading">
            <span class="section-index">01</span>
            <div>
              <h4>任务基本信息</h4>
              <p>描述任务目标、验收标准和注意事项</p>
            </div>
          </div>

          <el-form-item label="任务标题" prop="title">
            <el-input
              v-model="form.title"
              :disabled="isEdit && isIntern"
              maxlength="200"
              show-word-limit
              placeholder="请输入任务标题，例如：完成登录接口联调"
            />
          </el-form-item>

          <el-form-item label="任务描述" prop="description">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="4"
              placeholder="请输入任务说明、验收标准或注意事项"
            />
          </el-form-item>
        </section>

        <section class="form-section config-section">
          <div class="section-heading">
            <span class="section-index">02</span>
            <div>
              <h4>任务配置</h4>
              <p>设置优先级、负责人和到期时间</p>
            </div>
          </div>

          <el-row :gutter="18">
            <el-col :xs="24" :sm="12">
              <el-form-item label="优先级" prop="priority">
                <el-select v-model="form.priority" placeholder="请选择优先级" class="full-control">
                  <el-option v-for="item in priorityOptions" :key="item.value" :label="item.label" :value="item.value">
                    <div class="priority-option">
                      <span class="priority-dot" :class="item.value.toLowerCase()"></span>
                      <span>{{ item.label }}</span>
                      <small>{{ item.hint }}</small>
                    </div>
                  </el-option>
                </el-select>
              </el-form-item>
            </el-col>

            <el-col :xs="24" :sm="12">
              <el-form-item label="负责人" prop="assigneeId" v-if="!isIntern">
                <el-select v-model="form.assigneeId" placeholder="请选择任务负责人" filterable class="full-control assignee-select">
                  <el-option v-for="u in userOptions" :key="u.id" :label="u.realName" :value="u.id">
                    <div class="user-option">
                      <div class="user-main">
                        <span class="user-name">{{ u.realName }}</span>
                        <small>@{{ u.username }}</small>
                      </div>
                      <span class="user-role" :class="u.role.toLowerCase()">{{ roleText(u.role) }}</span>
                    </div>
                  </el-option>
                </el-select>
              </el-form-item>

              <el-form-item label="负责人" v-else>
                <div class="readonly-user">
                  <div class="readonly-avatar">{{ currentUserName.slice(0, 1) }}</div>
                  <div>
                    <strong>{{ currentUserName }}</strong>
                    <p>实习生账号创建任务时负责人默认为本人</p>
                  </div>
                </div>
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="到期日期" prop="deadline">
            <el-date-picker
              v-model="form.deadline"
              type="datetime"
              placeholder="请选择到期日期（可选）"
              value-format="YYYY-MM-DDTHH:mm:ss"
              class="full-control"
            />
          </el-form-item>
        </section>
      </el-form>

      <section class="form-section association-section">
        <div class="section-heading association-heading">
          <span class="section-index">03</span>
          <div>
            <h4>关联资讯（可选）</h4>
            <p>可为任务关联技术资讯，方便后续查看参考资料</p>
          </div>
        </div>
        <NewsAssociation
          :task-id="taskId"
          :visible="visible"
          @linked="emit('success')"
        />
      </section>
    </div>

    <template #footer>
      <div class="dialog-footer-bar">
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          {{ submitButtonText }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch, computed, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { useTaskStore } from '@/stores/task'
import NewsAssociation from '@/components/news/NewsAssociation.vue'

const props = defineProps({
  modelValue: Boolean,
  task: { type: Object, default: null }
})
const emit = defineEmits(['update:modelValue', 'success'])

const authStore = useAuthStore()
const taskStore = useTaskStore()
const formRef = ref(null)
const submitting = ref(false)

const isIntern = computed(() => authStore.isIntern)
const isEdit = computed(() => !!props.task)
const taskId = computed(() => props.task?.id || null)
const dialogTitle = computed(() => isEdit.value ? '编辑任务' : '新建任务')
const dialogSubtitle = computed(() => isEdit.value ? '更新任务内容、优先级和到期时间' : '填写任务信息，并分配给对应负责人')
const submitButtonText = computed(() => isEdit.value ? '保存修改' : '创建任务')
const currentUserName = computed(() => authStore.currentUser?.realName || authStore.currentUser?.username || '当前用户')

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const priorityOptions = [
  { label: '高', value: 'HIGH', hint: '紧急处理' },
  { label: '中', value: 'MEDIUM', hint: '正常推进' },
  { label: '低', value: 'LOW', hint: '排期处理' }
]

import { listUsers } from '@/api/user'

// 用户列表从后端 API 动态加载
const userOptions = ref([])

async function loadUsers() {
  try { userOptions.value = await listUsers() } catch { userOptions.value = [] }
}
onMounted(loadUsers)

const form = reactive({
  title: '',
  description: '',
  priority: 'MEDIUM',
  assigneeId: null,
  deadline: ''
})

const rules = {
  title: [{ required: true, message: '任务标题不能为空', trigger: 'blur' }],
  priority: [{ required: true, message: '请选择优先级', trigger: 'change' }],
  assigneeId: [{ required: true, message: '请选择任务负责人', trigger: 'change' }]
}

// 编辑时填充表单，新建时重置
watch(() => props.task, (val) => {
  if (val) {
    Object.assign(form, {
      title: val.title || '',
      description: val.description || '',
      priority: val.priority || 'MEDIUM',
      assigneeId: val.assigneeId || null,
      deadline: val.deadline || ''
    })
  }
}, { immediate: true })

function roleText(role) {
  return role === 'MENTOR' ? '导师' : '实习生'
}

function resetForm() {
  formRef.value?.resetFields()
  Object.assign(form, {
    title: '', description: '', priority: 'MEDIUM', assigneeId: null, deadline: ''
  })
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (isEdit.value) {
      await taskStore.doUpdateTask(props.task.id, { ...form })
    } else {
      await taskStore.doCreateTask({ ...form })
    }
    emit('success')
    visible.value = false
  } catch { /* 拦截器已处理 */ }
  finally { submitting.value = false }
}
</script>

<style scoped>
:deep(.task-form-dialog) {
  max-width: calc(100vw - 32px);
  border-radius: 18px;
  overflow: hidden;
  box-shadow: 0 28px 86px rgba(15, 23, 42, 0.20);
}

:deep(.task-form-dialog .el-dialog__header) {
  padding: 0;
  margin-right: 0;
}

:deep(.task-form-dialog .el-dialog__body) {
  max-height: calc(100vh - 230px);
  padding: 0;
  overflow-y: auto;
  background: #f8fafc;
}

:deep(.task-form-dialog .el-dialog__footer) {
  padding: 0;
}

.dialog-title-area {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 22px 26px 20px;
  border-bottom: 1px solid var(--border-soft);
  background: linear-gradient(135deg, #ffffff 0%, #eff6ff 100%);
}

.title-accent {
  width: 5px;
  height: 42px;
  border-radius: 999px;
  background: linear-gradient(180deg, var(--primary-color), #38bdf8);
  box-shadow: 0 0 0 6px rgba(37, 99, 235, 0.08);
}

.dialog-title-area h3 {
  margin: 0 0 5px;
  color: var(--text-main);
  font-size: 22px;
  font-weight: 900;
}

.dialog-title-area p {
  margin: 0;
  color: var(--text-secondary);
  font-size: 14px;
}

.dialog-scroll-body {
  padding: 20px 24px 24px;
}

.permission-tip {
  margin-bottom: 16px;
  border-radius: var(--radius-control);
}

.form-section {
  padding: 18px;
  border: 1px solid var(--border-soft);
  border-radius: 14px;
  background: #fff;
  box-shadow: 0 8px 22px rgba(15, 23, 42, 0.04);
}

.form-section + .form-section {
  margin-top: 16px;
}

.config-section {
  background: linear-gradient(135deg, #ffffff 0%, #f8fbff 100%);
}

.association-section {
  border-color: rgba(191, 219, 254, 0.82);
  background: linear-gradient(135deg, #eff6ff 0%, #f8fafc 100%);
}

.section-heading {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 18px;
}

.section-index {
  width: 36px;
  height: 28px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  border-radius: 999px;
  color: var(--primary-color);
  background: var(--primary-light);
  font-size: 12px;
  font-weight: 900;
}

.section-heading h4 {
  margin: 0 0 4px;
  color: var(--text-main);
  font-size: 16px;
  font-weight: 900;
}

.section-heading p {
  margin: 0;
  color: var(--text-muted);
  font-size: 13px;
  line-height: 1.5;
}

.task-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

.task-form :deep(.el-form-item:last-child) {
  margin-bottom: 0;
}

.task-form :deep(.el-form-item__label) {
  padding-bottom: 8px;
  color: var(--text-secondary);
  font-size: 14px;
  font-weight: 800;
}

.task-form :deep(.el-input__wrapper),
.task-form :deep(.el-select__wrapper) {
  min-height: 44px;
}

.full-control,
.full-control :deep(.el-input),
.full-control :deep(.el-date-editor) {
  width: 100%;
}

.priority-option,
.user-option {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
}

.priority-option small {
  margin-left: auto;
  color: var(--text-muted);
  font-size: 12px;
}

.priority-dot {
  width: 9px;
  height: 9px;
  border-radius: 50%;
}

.priority-dot.high { background: var(--danger-color); }
.priority-dot.medium { background: var(--warning-color); }
.priority-dot.low { background: var(--success-color); }

.user-option {
  justify-content: space-between;
}

.user-main {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.user-name {
  color: var(--text-main);
  font-weight: 800;
}

.user-main small {
  color: var(--text-muted);
  font-size: 12px;
}

.user-role {
  padding: 2px 8px;
  border-radius: 999px;
  color: #fff;
  font-size: 12px;
  font-weight: 800;
}

.user-role.mentor {
  background: linear-gradient(135deg, #2563eb, #38bdf8);
}

.user-role.intern {
  background: linear-gradient(135deg, #16a34a, #22c55e);
}

.readonly-user {
  display: flex;
  align-items: center;
  gap: 12px;
  min-height: 54px;
  padding: 10px 12px;
  border: 1px solid rgba(37, 99, 235, 0.18);
  border-radius: var(--radius-control);
  background: var(--primary-light);
}

.readonly-avatar {
  width: 34px;
  height: 34px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  color: #fff;
  background: linear-gradient(135deg, var(--primary-color), #38bdf8);
  font-weight: 900;
}

.readonly-user strong {
  color: var(--text-main);
  font-size: 14px;
}

.readonly-user p {
  margin: 2px 0 0;
  color: var(--text-secondary);
  font-size: 12px;
}

.dialog-footer-bar {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding: 16px 24px;
  border-top: 1px solid var(--border-soft);
  background: #f8fafc;
}

.dialog-footer-bar :deep(.el-button) {
  min-width: 96px;
}

@media (max-width: 760px) {
  .dialog-scroll-body {
    padding: 16px;
  }

  .dialog-title-area {
    padding: 20px;
  }
}
</style>

