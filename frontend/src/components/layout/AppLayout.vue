<template>
  <el-container class="app-layout">
    <!-- 侧边栏 -->
    <AppSidebar />
    <el-container class="main-shell">
      <!-- 顶部 Header -->
      <AppHeader />
      <!-- 主体内容 -->
      <el-main class="app-main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import AppSidebar from './AppSidebar.vue'
import AppHeader from './AppHeader.vue'
</script>

<style scoped>
.app-layout {
  display: flex;
  width: 100%;
  min-width: 0;
  min-height: 100vh;
  overflow-x: hidden;
  background: var(--page-bg);
}

.main-shell {
  display: flex;
  flex: 1 1 0;
  min-width: 0;
  width: auto;
  min-height: 100vh;
  flex-direction: column;
}

.app-main {
  position: relative;
  display: flex;
  flex: 1 1 auto;
  align-items: stretch;
  width: 100%;
  min-width: 0;
  min-height: calc(100vh - 64px);
  overflow-x: hidden;
  overflow-y: visible;
  padding: 24px 24px 32px;
  background:
    radial-gradient(circle at 88% 4%, rgba(37, 99, 235, 0.10), transparent 28%),
    linear-gradient(135deg, #f6f9ff 0%, #eef4fb 52%, #f8fafc 100%);
}

.app-main :deep(.page-container) {
  flex: 1 1 auto;
  align-self: stretch;
}

@media (max-width: 900px) {
  .app-main {
    padding: 16px 16px 24px;
  }
}
</style>

