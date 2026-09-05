<template>
  <el-header class="app-header">
    <div class="header-left">
      <span class="page-title">{{ route.meta.title }}</span>
    </div>
    <div class="header-right">
      <span class="user-info">
        <el-icon><UserFilled /></el-icon>
        {{ authStore.currentUser?.realName || authStore.currentUser?.username }}
      </span>
      <RoleTag :role="authStore.currentUser?.role" />
      <el-button class="logout-btn" type="primary" plain size="small" @click="handleLogout">
        <el-icon><SwitchButton /></el-icon>
        退出
      </el-button>
    </div>
  </el-header>
</template>

<script setup>
import { useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { SwitchButton, UserFilled } from '@element-plus/icons-vue'
import RoleTag from '@/components/common/RoleTag.vue'

const route = useRoute()
const authStore = useAuthStore()

function handleLogout() {
  authStore.logout()
}
</script>

<style scoped>
.app-header {
  flex: 0 0 64px;
  width: 100%;
  min-width: 0;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  border-bottom: 1px solid rgba(226, 232, 240, 0.86);
  background: rgba(255, 255, 255, 0.88);
  box-shadow: 0 6px 24px rgba(15, 23, 42, 0.05);
  backdrop-filter: blur(12px);
  box-sizing: border-box;
}

.header-left {
  display: flex;
  align-items: center;
  min-width: 0;
}

.page-title {
  position: relative;
  padding-left: 12px;
  font-size: 16px;
  font-weight: 800;
  color: var(--text-main);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.page-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  width: 4px;
  height: 18px;
  transform: translateY(-50%);
  border-radius: 999px;
  background: linear-gradient(180deg, var(--primary-color), #38bdf8);
}

.header-right {
  display: flex;
  align-items: center;
  flex-shrink: 0;
  gap: 12px;
}

.user-info {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  min-height: 32px;
  padding: 0 10px;
  border: 1px solid var(--border-soft);
  border-radius: 999px;
  background: #f8fafc;
  font-size: 14px;
  color: var(--text-secondary);
}

.logout-btn {
  color: #ffffff !important;
  background: var(--primary-color) !important;
  border-color: var(--primary-color) !important;
  box-shadow: none;
}

.logout-btn:hover,
.logout-btn:focus-visible {
  color: #ffffff !important;
  background: var(--primary-dark) !important;
  border-color: var(--primary-dark) !important;
}

@media (max-width: 760px) {
  .app-header {
    padding: 0 14px;
  }

  .user-info {
    display: none;
  }
}
</style>
