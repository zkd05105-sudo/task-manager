<template>
  <el-aside width="220px" class="app-sidebar">
    <div class="logo-area">
      <span class="logo-mark">TM</span>
      <span class="logo-text">TaskManager</span>
    </div>
    <el-menu
      :default-active="activeMenu"
      router
      background-color="transparent"
      text-color="#cbd5e1"
      active-text-color="#fff"
      class="side-menu"
    >
      <el-menu-item index="/dashboard">
        <el-icon><DataAnalysis /></el-icon>
        <span>仪表盘</span>
      </el-menu-item>
      <el-menu-item index="/tasks">
        <el-icon><List /></el-icon>
        <span>任务管理</span>
      </el-menu-item>
      <el-menu-item index="/timetable">
        <el-icon><Calendar /></el-icon>
        <span>我的课表</span>
      </el-menu-item>
      <el-menu-item index="/news">
        <el-icon><Reading /></el-icon>
        <span>实时资讯</span>
      </el-menu-item>
    </el-menu>
  </el-aside>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { Calendar, DataAnalysis, List, Reading } from '@element-plus/icons-vue'

const route = useRoute()
const activeMenu = computed(() => '/' + route.path.split('/')[1])
</script>

<style scoped>
.app-sidebar {
  position: relative;
  flex: 0 0 220px;
  width: 220px !important;
  min-width: 220px;
  max-width: 220px;
  overflow-y: auto;
  background:
    radial-gradient(circle at 18% 14%, rgba(56, 189, 248, 0.22), transparent 30%),
    linear-gradient(180deg, #0f172a 0%, #172554 52%, #1e3a8a 100%);
  box-shadow: 10px 0 30px rgba(15, 23, 42, 0.16);
  z-index: 2;
}

.logo-area {
  height: 64px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 18px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.18);
}

.logo-mark {
  width: 34px;
  height: 34px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  background: linear-gradient(135deg, #2563eb, #38bdf8);
  color: #fff;
  font-size: 12px;
  font-weight: 800;
  box-shadow: 0 10px 22px rgba(37, 99, 235, 0.28);
}

.logo-text {
  color: #f8fafc;
  font-size: 16px;
  font-weight: 800;
}

.side-menu {
  border-right: none;
  padding: 14px 10px;
}

.side-menu :deep(.el-menu-item) {
  position: relative;
  height: 46px;
  margin: 4px 0;
  border-radius: 12px;
  transition: background-color 0.2s ease, color 0.2s ease, transform 0.2s ease;
}

.side-menu :deep(.el-menu-item:hover) {
  color: #fff;
  background: rgba(255, 255, 255, 0.10) !important;
  transform: translateX(2px);
}

.side-menu :deep(.el-menu-item.is-active) {
  color: #fff;
  background: linear-gradient(135deg, rgba(37, 99, 235, 0.95), rgba(14, 165, 233, 0.88)) !important;
  box-shadow: 0 12px 26px rgba(37, 99, 235, 0.26);
}

.side-menu :deep(.el-menu-item.is-active::before) {
  content: '';
  position: absolute;
  left: 0;
  top: 10px;
  bottom: 10px;
  width: 3px;
  border-radius: 999px;
  background: #fff;
}
</style>
