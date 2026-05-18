<template>
  <div class="portal-layout">
    <header class="portal-header">
      <div class="header-inner">
        <div class="header-left">
          <router-link to="/" class="logo">
            <span class="logo-icon">
              <el-icon :size="28"><Reading /></el-icon>
            </span>
            <span class="logo-text">智慧图书馆</span>
          </router-link>
        </div>

        <div class="header-center">
          <el-menu
            :default-active="currentRoute"
            mode="horizontal"
            :ellipsis="false"
            class="portal-nav"
            @select="handleNavSelect"
          >
            <el-menu-item index="/">
              <el-icon><HomeFilled /></el-icon>
              <span>首页</span>
            </el-menu-item>
            <el-menu-item index="/search">
              <el-icon><Search /></el-icon>
              <span>检索</span>
            </el-menu-item>
            <el-menu-item index="/space">
              <el-icon><OfficeBuilding /></el-icon>
              <span>空间</span>
            </el-menu-item>
            <el-menu-item index="/activities">
              <el-icon><Calendar /></el-icon>
              <span>活动</span>
            </el-menu-item>
            <el-menu-item index="/community">
              <el-icon><ChatDotRound /></el-icon>
              <span>社区</span>
            </el-menu-item>
            <el-menu-item index="/ai">
              <el-icon><MagicStick /></el-icon>
              <span>AI助手</span>
            </el-menu-item>
          </el-menu>
        </div>

        <div class="header-right">
          <div class="header-search">
            <el-input
              v-model="searchQuery"
              placeholder="搜索图书..."
              :prefix-icon="Search"
              clearable
              size="default"
              class="nav-search-input"
              @keyup.enter="doSearch"
            />
          </div>

          <template v-if="userStore.isLoggedIn">
            <el-dropdown trigger="click" @command="handleUserCommand">
              <span class="user-avatar-trigger">
                <el-avatar :size="34" :src="userStore.userInfo?.avatar">
                  {{ userStore.username.charAt(0).toUpperCase() }}
                </el-avatar>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="reader">
                    <el-icon><User /></el-icon>个人中心
                  </el-dropdown-item>
                  <el-dropdown-item v-if="userStore.isAdmin" command="admin">
                    <el-icon><Setting /></el-icon>管理后台
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>

          <template v-else>
            <el-button text class="nav-btn" @click="router.push('/login')">登录</el-button>
            <el-button type="primary" class="nav-btn" @click="router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </header>

    <main class="portal-main">
      <router-view v-slot="{ Component, route }">
        <transition name="fade-slide" mode="out-in">
          <component :is="Component" :key="route.path" />
        </transition>
      </router-view>
    </main>

    <footer class="portal-footer">
      <div class="footer-inner">
        <div class="footer-links">
          <a href="#">关于我们</a>
          <a href="#">帮助中心</a>
          <a href="#">服务协议</a>
          <a href="#">隐私政策</a>
        </div>
        <div class="footer-copyright">
          &copy; {{ new Date().getFullYear() }} 智慧图书馆 All Rights Reserved.
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { Search } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const searchQuery = ref('')

const currentRoute = computed(() => {
  const path = route.path
  if (path === '/') return '/'
  const top = '/' + path.split('/')[1]
  const navItems = ['/', '/search', '/space', '/activities', '/community', '/ai']
  return navItems.includes(top) ? top : ''
})

function handleNavSelect(index) {
  router.push(index)
}

function doSearch() {
  if (searchQuery.value.trim()) {
    router.push({ path: '/search', query: { q: searchQuery.value.trim() } })
  }
}

function handleUserCommand(command) {
  if (command === 'reader') {
    router.push('/reader')
  } else if (command === 'admin') {
    router.push('/admin')
  } else if (command === 'logout') {
    userStore.logout()
    router.push('/')
  }
}
</script>

<style scoped lang="scss">
.portal-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.portal-header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(255, 255, 255, 0.72);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.3);
  box-shadow: 0 1px 12px rgba(0, 0, 0, 0.04);
}

.header-inner {
  max-width: 1400px;
  margin: 0 auto;
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 24px;
  gap: 24px;
}

.header-left {
  flex-shrink: 0;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  text-decoration: none;

  .logo-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 40px;
    height: 40px;
    border-radius: 12px;
    background: linear-gradient(135deg, #10b981, #34d399);
    color: #fff;
  }

  .logo-text {
    font-size: 20px;
    font-weight: 700;
    color: #1f2937;
    letter-spacing: 1px;
  }
}

.header-center {
  flex: 1;
  display: flex;
  justify-content: center;
}

.portal-nav {
  background: transparent !important;
  border-bottom: none !important;

  .el-menu-item {
    height: 64px;
    line-height: 64px;
    background: transparent !important;
    color: #4b5563;
    font-size: 14px;
    padding: 0 14px;
    border-bottom: 2px solid transparent;
    transition: all 0.25s ease;

    &:hover {
      color: #10b981;
      background: transparent !important;
    }

    &.is-active {
      color: #10b981;
      border-bottom-color: #10b981;
      font-weight: 600;
    }

    .el-icon {
      margin-right: 4px;
      font-size: 16px;
    }
  }
}

.header-right {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-search {
  display: flex;
  align-items: center;
}

.nav-search-input {
  width: 200px;
  transition: width 0.3s ease;

  &:focus-within {
    width: 260px;
  }

  :deep(.el-input__wrapper) {
    background: rgba(16, 185, 129, 0.06);
    border-radius: 20px !important;
    box-shadow: none !important;
    border: 1px solid rgba(16, 185, 129, 0.12);

    &:hover {
      border-color: rgba(16, 185, 129, 0.3);
    }

    &.is-focus {
      border-color: #10b981;
      box-shadow: 0 0 0 2px rgba(16, 185, 129, 0.1) !important;
    }
  }
}

.nav-btn {
  font-size: 14px;
  padding: 6px 16px;
  border-radius: 8px;
}

.user-avatar-trigger {
  cursor: pointer;
  display: flex;
  align-items: center;
  padding: 2px;
  border-radius: 50%;
  border: 2px solid transparent;
  transition: border-color 0.25s ease;

  &:hover {
    border-color: #10b981;
  }
}

.portal-main {
  flex: 1;
}

.portal-footer {
  margin-top: 48px;
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(12px);
  border-top: 1px solid rgba(255, 255, 255, 0.3);
}

.footer-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 32px 24px;
  text-align: center;
}

.footer-links {
  display: flex;
  justify-content: center;
  gap: 24px;
  margin-bottom: 12px;

  a {
    color: #6b7280;
    font-size: 13px;
    transition: color 0.25s;

    &:hover {
      color: #10b981;
    }
  }
}

.footer-copyright {
  color: #9ca3af;
  font-size: 12px;
}

.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.3s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(12px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-12px);
}
</style>
