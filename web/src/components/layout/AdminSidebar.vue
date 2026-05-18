<template>
  <el-menu
    :default-active="currentRoute"
    :collapse="collapsed"
    :collapse-transition="false"
    unique-opened
    class="admin-sidebar-menu"
    background-color="rgba(255,255,255,0.88)"
    text-color="#374151"
    active-text-color="#10b981"
    @select="handleSelect"
  >
    <div class="sidebar-logo">
      <div class="sidebar-logo-inner">
        <el-icon :size="collapsed ? 24 : 28">
          <Reading />
        </el-icon>
        <span v-show="!collapsed" class="sidebar-logo-text">智慧图书馆</span>
      </div>
    </div>

    <el-menu-item index="/admin/dashboard">
      <el-icon><Odometer /></el-icon>
      <template #title>仪表盘</template>
    </el-menu-item>

    <el-menu-item index="/admin/catalog">
      <el-icon><Collection /></el-icon>
      <template #title>采编管理</template>
    </el-menu-item>

    <el-menu-item index="/admin/circulation">
      <el-icon><Refresh /></el-icon>
      <template #title>借还管理</template>
    </el-menu-item>

    <el-menu-item index="/admin/readers">
      <el-icon><UserFilled /></el-icon>
      <template #title>读者管理</template>
    </el-menu-item>

    <el-menu-item index="/admin/space">
      <el-icon><OfficeBuilding /></el-icon>
      <template #title>空间管理</template>
    </el-menu-item>

    <el-menu-item index="/admin/activities">
      <el-icon><Calendar /></el-icon>
      <template #title>活动管理</template>
    </el-menu-item>

    <el-menu-item index="/admin/reviews">
      <el-icon><ChatLineSquare /></el-icon>
      <template #title>内容审核</template>
    </el-menu-item>

    <el-menu-item index="/admin/knowledge">
      <el-icon><Notebook /></el-icon>
      <template #title>知识库管理</template>
    </el-menu-item>

    <el-menu-item index="/admin/settings">
      <el-icon><Setting /></el-icon>
      <template #title>系统设置</template>
    </el-menu-item>
  </el-menu>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const props = defineProps({
  collapsed: { type: Boolean, default: false },
})

const router = useRouter()
const route = useRoute()

const currentRoute = computed(() => route.path)

function handleSelect(index) {
  router.push(index)
}
</script>

<style scoped lang="scss">
.admin-sidebar-menu {
  height: 100%;
  border-right: 1px solid rgba(16, 185, 129, 0.08) !important;
  overflow-y: auto;
  overflow-x: hidden;
  transition: width 0.3s ease;
  padding-top: 0;

  &:not(.el-menu--collapse) {
    width: 220px;
  }

  &.el-menu--collapse {
    width: 64px;

    .sidebar-logo {
      padding: 16px 0;
    }
  }

  .sidebar-logo {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 20px 16px 16px;
    border-bottom: 1px solid rgba(16, 185, 129, 0.08);
    margin-bottom: 8px;
  }

  .sidebar-logo-inner {
    display: flex;
    align-items: center;
    gap: 10px;
    color: #10b981;
  }

  .sidebar-logo-text {
    font-size: 18px;
    font-weight: 700;
    color: #1f2937;
    white-space: nowrap;
  }

  .el-menu-item {
    height: 46px;
    line-height: 46px;
    margin: 2px 8px;
    border-radius: 10px;
    transition: all 0.2s ease;

    &:hover {
      background: rgba(16, 185, 129, 0.06) !important;
      color: #10b981 !important;
    }

    &.is-active {
      background: rgba(16, 185, 129, 0.1) !important;
      color: #10b981 !important;
      font-weight: 600;

      &::before {
        content: '';
        position: absolute;
        left: 0;
        top: 50%;
        transform: translateY(-50%);
        width: 3px;
        height: 20px;
        background: #10b981;
        border-radius: 0 3px 3px 0;
      }
    }

    .el-icon {
      font-size: 18px;
      margin-right: 8px;
    }
  }
}
</style>
