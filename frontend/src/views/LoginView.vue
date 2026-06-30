<template>
  <div class="login-page">
    <!-- 左侧渐变介绍区 -->
    <div class="login-left">
      <div class="left-content">
        <div class="brand-pill">TaskManager · Team Task Platform</div>
        <h1 class="app-title">团队任务管理系统</h1>
        <p class="app-subtitle">面向导师与实习生的任务协作、进度追踪和资讯联动平台</p>
        <div class="features">
          <div class="feature-item">
            <el-icon :size="24"><Check /></el-icon>
            <span>任务分配与状态追踪</span>
          </div>
          <div class="feature-item">
            <el-icon :size="24"><Reading /></el-icon>
            <span>实时技术资讯获取</span>
          </div>
          <div class="feature-item">
            <el-icon :size="24"><DataAnalysis /></el-icon>
            <span>可视化数据仪表盘</span>
          </div>
          <div class="feature-item">
            <el-icon :size="24"><UserFilled /></el-icon>
            <span>导师 & 实习生角色协作</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧登录卡片 -->
    <div class="login-right">
      <div class="login-card">
        <div class="card-kicker">工作台登录</div>
        <h2 class="card-title">欢迎回来</h2>
        <p class="card-desc">请使用系统分配的账号进入任务工作台</p>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          @submit.prevent="handleLogin"
        >
          <el-form-item label="用户名" prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入用户名"
              :prefix-icon="User"
              size="large"
            />
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              size="large"
              show-password
              @keyup.enter="handleLogin"
            />
          </el-form-item>

          <el-button
            type="primary"
            size="large"
            class="login-btn"
            :loading="loading"
            @click="handleLogin"
          >
            {{ loading ? '登录中...' : '登录系统' }}
          </el-button>
        </el-form>

        <p class="login-hint">演示环境请使用 README 中提供的默认账号登录</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { User, Lock, Check, Reading, DataAnalysis, UserFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  if (loading.value) return

  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await authStore.login(form.username, form.password)
    ElMessage.success('登录成功')
    await router.replace('/dashboard')
  } catch (error) {
    const message = error?.message || '用户名或密码错误，请重新输入'
    ElMessage.error(message)
    form.password = ''
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  display: flex;
  min-height: 100vh;
  background: linear-gradient(135deg, #f8fbff 0%, #eef4ff 100%);
}

/* ===== 左侧渐变区 ===== */
.login-left {
  position: relative;
  flex: 1.08;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px;
  overflow: hidden;
  background:
    linear-gradient(rgba(255, 255, 255, 0.07) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.07) 1px, transparent 1px),
    radial-gradient(circle at 18% 22%, rgba(96, 165, 250, 0.50), transparent 26%),
    radial-gradient(circle at 82% 74%, rgba(14, 165, 233, 0.36), transparent 28%),
    linear-gradient(135deg, #0f1f4d 0%, #1d4ed8 52%, #38bdf8 100%);
  background-size: 48px 48px, 48px 48px, auto, auto, auto;
}

.login-left::before,
.login-left::after {
  content: '';
  position: absolute;
  border-radius: 50%;
  border: 1px solid rgba(255, 255, 255, 0.18);
  pointer-events: none;
}

.login-left::before {
  width: 290px;
  height: 290px;
  right: -78px;
  top: 82px;
  background: rgba(255, 255, 255, 0.08);
  box-shadow: inset 0 0 50px rgba(255, 255, 255, 0.08);
}

.login-left::after {
  width: 180px;
  height: 180px;
  left: 8%;
  bottom: 10%;
  background: rgba(56, 189, 248, 0.12);
}

.left-content {
  position: relative;
  z-index: 1;
  max-width: 540px;
  color: #fff;
}

.brand-pill {
  display: inline-flex;
  align-items: center;
  min-height: 36px;
  padding: 0 18px;
  margin-bottom: 24px;
  border: 1px solid rgba(255, 255, 255, 0.32);
  border-radius: 999px;
  color: rgba(255, 255, 255, 0.94);
  background: rgba(255, 255, 255, 0.14);
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.16);
  backdrop-filter: blur(10px);
  font-size: 14px;
  font-weight: 800;
  letter-spacing: 0;
}

.app-title {
  max-width: 520px;
  font-size: 48px;
  font-weight: 900;
  line-height: 1.12;
  margin-bottom: 18px;
  letter-spacing: 0;
  text-shadow: 0 18px 44px rgba(15, 23, 42, 0.24);
}

.app-subtitle {
  max-width: 480px;
  font-size: 18px;
  line-height: 1.85;
  opacity: 0.9;
  margin-bottom: 44px;
}

.features {
  display: grid;
  gap: 16px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 16px;
  min-height: 64px;
  padding: 0 18px;
  border: 1px solid rgba(255, 255, 255, 0.20);
  border-radius: 16px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.16), rgba(255, 255, 255, 0.08));
  box-shadow: 0 14px 34px rgba(15, 23, 42, 0.18);
  backdrop-filter: blur(12px);
  font-size: 15px;
  font-weight: 700;
  transition: transform 0.22s ease, background-color 0.22s ease, border-color 0.22s ease;
}

.feature-item:hover {
  transform: translateY(-3px);
  border-color: rgba(255, 255, 255, 0.32);
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.20), rgba(255, 255, 255, 0.11));
}

.feature-item .el-icon {
  width: 42px;
  height: 42px;
  flex-shrink: 0;
  border: 1px solid rgba(255, 255, 255, 0.18);
  border-radius: 14px;
  color: #bfdbfe;
  background: rgba(255, 255, 255, 0.12);
  box-shadow: 0 10px 22px rgba(15, 23, 42, 0.12);
}

/* ===== 右侧登录卡片 ===== */
.login-right {
  position: relative;
  flex: 0.92;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 64px;
  overflow: hidden;
  background:
    linear-gradient(rgba(37, 99, 235, 0.045) 1px, transparent 1px),
    linear-gradient(90deg, rgba(37, 99, 235, 0.045) 1px, transparent 1px),
    radial-gradient(circle at 78% 18%, rgba(37, 99, 235, 0.16), transparent 24%),
    radial-gradient(circle at 18% 78%, rgba(14, 165, 233, 0.12), transparent 26%),
    linear-gradient(135deg, #fbfdff 0%, #eef5ff 100%);
  background-size: 42px 42px, 42px 42px, auto, auto, auto;
}

.login-right::before,
.login-right::after {
  content: '';
  position: absolute;
  border-radius: 50%;
  pointer-events: none;
}

.login-right::before {
  width: 260px;
  height: 260px;
  right: 10%;
  top: 12%;
  background: rgba(37, 99, 235, 0.10);
  filter: blur(2px);
}

.login-right::after {
  width: 180px;
  height: 180px;
  left: 12%;
  bottom: 12%;
  border: 1px solid rgba(37, 99, 235, 0.12);
  background: rgba(255, 255, 255, 0.42);
}

.login-card {
  position: relative;
  z-index: 1;
  width: min(420px, 100%);
  min-height: 520px;
  padding: 54px 48px 46px;
  border: 1px solid rgba(203, 213, 225, 0.72);
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.82);
  box-shadow: 0 30px 86px rgba(30, 58, 138, 0.20), 0 1px 0 rgba(255, 255, 255, 0.72) inset;
  backdrop-filter: blur(22px);
  overflow: hidden;
}

.login-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 5px;
  background: linear-gradient(90deg, var(--primary-dark), var(--primary-color), #38bdf8);
}

.login-card::after {
  content: '';
  position: absolute;
  width: 150px;
  height: 150px;
  right: -64px;
  top: -60px;
  border-radius: 50%;
  background: rgba(37, 99, 235, 0.08);
  pointer-events: none;
}

.card-kicker {
  display: inline-flex;
  align-items: center;
  min-height: 34px;
  padding: 0 12px;
  margin-bottom: 16px;
  border-radius: 999px;
  color: var(--primary-color);
  background: var(--primary-light);
  font-size: 14px;
  font-weight: 800;
}

.card-title {
  font-size: 32px;
  font-weight: 900;
  color: var(--text-main);
  margin-bottom: 10px;
}

.card-desc {
  font-size: 15px;
  color: var(--text-secondary);
  margin-bottom: 36px;
  line-height: 1.7;
}

.login-card :deep(.el-form-item) {
  margin-bottom: 22px;
}

.login-card :deep(.el-form-item__label) {
  padding-bottom: 8px;
  color: var(--text-secondary);
  font-size: 14px;
  font-weight: 800;
}

.login-card :deep(.el-input__wrapper) {
  min-height: 46px;
  padding: 0 14px;
  border: 1px solid rgba(226, 232, 240, 0.95);
  background: rgba(248, 250, 252, 0.96);
  box-shadow: 0 1px 0 rgba(15, 23, 42, 0.03) inset;
}

.login-card :deep(.el-input__inner) {
  font-size: 15px;
}

.login-card :deep(.el-input__prefix) {
  color: var(--primary-color);
}

.login-btn {
  width: 100%;
  height: 48px;
  margin-top: 8px;
  border: none;
  border-radius: 12px;
  background: linear-gradient(135deg, #1d4ed8, #2563eb 52%, #38bdf8);
  box-shadow: 0 16px 34px rgba(37, 99, 235, 0.28);
  font-size: 16px;
  font-weight: 800;
  transition: transform 0.2s ease, box-shadow 0.2s ease, filter 0.2s ease;
}

.login-btn:hover {
  transform: translateY(-2px);
  filter: saturate(1.06);
  box-shadow: 0 20px 42px rgba(37, 99, 235, 0.34);
}

.login-hint {
  margin-top: 28px;
  text-align: center;
  font-size: 13px;
  color: var(--text-muted);
  line-height: 1.6;
}

@media (max-width: 980px) {
  .login-page {
    flex-direction: column;
  }

  .login-left,
  .login-right {
    flex: none;
    padding: 34px 24px;
  }

  .app-title {
    font-size: 34px;
  }

  .login-card {
    min-height: auto;
    padding: 42px 30px 36px;
  }
}
</style>

