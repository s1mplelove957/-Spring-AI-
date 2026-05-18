<template>
  <div class="admin-layout">
    <el-container class="admin-container">
      <el-aside :width="sidebarCollapsed ? '64px' : '220px'" class="admin-aside">
        <AdminSidebar :collapsed="sidebarCollapsed" />
        <div class="sidebar-collapse-btn" @click="sidebarCollapsed = !sidebarCollapsed">
          <el-icon :size="18">
            <Fold v-if="!sidebarCollapsed" />
            <Expand v-else />
          </el-icon>
        </div>
      </el-aside>

      <el-container class="admin-main-area">
        <el-header class="admin-header">
          <div class="header-left">
            <el-breadcrumb separator="/">
              <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
              <el-breadcrumb-item :to="{ path: '/admin' }">管理后台</el-breadcrumb-item>
              <el-breadcrumb-item v-if="route.meta.title">{{ route.meta.title }}</el-breadcrumb-item>
            </el-breadcrumb>
          </div>

          <div class="header-right">
            <div class="admin-user-info">
              <el-icon><User /></el-icon>
              <span>{{ userStore.username }}</span>
            </div>
            <el-button size="small" text class="header-btn" @click="goBackToPortal">
              <el-icon><Monitor /></el-icon>
              前台
            </el-button>
            <el-button size="small" text class="header-btn" @click="handleLogout">
              <el-icon><SwitchButton /></el-icon>
              退出
            </el-button>
          </div>
        </el-header>

        <el-main class="admin-main">
          <div class="admin-content-wrapper">
            <router-view v-slot="{ Component, route }">
              <transition name="fade" mode="out-in">
                <component :is="Component" :key="route.path" />
              </transition>
            </router-view>
          </div>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import AdminSidebar from './AdminSidebar.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const sidebarCollapsed = ref(false)

function handleLogout() {
  userStore.logout()
  router.push('/login')
}

function goBackToPortal() {
  router.push('/')
}
</script>

<style scoped lang="scss">
.admin-layout {
  height: 100vh;
  overflow: hidden;
}

.admin-container {
  height: 100%;
}

.admin-aside {
  position: relative;
  background: rgba(255, 255, 255, 0.88);
  backdrop-filter: blur(20px);
  border-right: 1px solid rgba(255, 255, 255, 0.3);
  transition: width 0.3s ease;
  overflow: visible;
  display: flex;
  flex-direction: column;
}

.sidebar-collapse-btn {
  position: absolute;
  right: -12px;
  top: 50%;
  transform: translateY(-50%);
  width: 24px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  border: 1px solid rgba(16, 185, 129, 0.12);
  border-radius: 0 8px 8px 0;
  cursor: pointer;
  color: #6b7280;
  z-index: 10;
  transition: all 0.25s ease;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.04);

  &:hover {
    color: #10b981;
    border-color: rgba(16, 185, 129, 0.3);
  }
}

.admin-main-area {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.admin-header {
  height: 56px !important;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: rgba(255, 255, 255, 0.72);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.3);
  padding: 0 24px;
  box-shadow: 0 1px 8px rgba(0, 0, 0, 0.03);

  .header-left {
    display: flex;
    align-items: center;
  }

  .header-right {
    display: flex;
    align-items: center;
    gap: 16px;
  }
}

.admin-user-info {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--el-text-color-regular);
  font-size: 14px;
}

.header-btn {
  font-size: 13px;
  color: #6b7280;
  transition: color 0.2s;

  &:hover {
    color: #10b981;
  }
}

.admin-main {
  flex: 1;
  background: transparent;
  padding: 24px;
  overflow-y: auto;
}

.admin-content-wrapper {
  max-width: 1400px;
  margin: 0 auto;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.25s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
