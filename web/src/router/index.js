import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/pages/auth/Login.vue'),
    meta: { title: '登录' },
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/pages/auth/Register.vue'),
    meta: { title: '注册' },
  },
  {
    path: '/',
    component: () => import('@/components/layout/PortalLayout.vue'),
    children: [
      { path: '', name: 'Home', component: () => import('@/pages/portal/home/Home.vue'), meta: { title: '首页' } },
      { path: 'search', name: 'Search', component: () => import('@/pages/portal/search/Search.vue'), meta: { title: '图书检索' } },
      { path: 'book/:id', name: 'BookDetail', component: () => import('@/pages/portal/book/BookDetail.vue'), meta: { title: '图书详情' } },
      { path: 'reader', name: 'ReaderCenter', component: () => import('@/pages/portal/reader/ReaderCenter.vue'), meta: { title: '个人中心', requiresAuth: true } },
      { path: 'space', name: 'SpaceBooking', component: () => import('@/pages/portal/space/SpaceBooking.vue'), meta: { title: '空间预约' } },
      { path: 'activities', name: 'Activities', component: () => import('@/pages/portal/activity/Activities.vue'), meta: { title: '活动列表' } },
      { path: 'activities/:id', name: 'ActivityDetail', component: () => import('@/pages/portal/activity/ActivityDetail.vue'), meta: { title: '活动详情' } },
      { path: 'community', name: 'Community', component: () => import('@/pages/portal/community/Community.vue'), meta: { title: '阅读社区' } },
      { path: 'ai', name: 'AIChat', component: () => import('@/pages/portal/ai/AIChat.vue'), meta: { title: 'AI智能助手' } },
    ],
  },
  {
    path: '/admin',
    component: () => import('@/components/layout/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', name: 'AdminDashboard', component: () => import('@/pages/admin/dashboard/Dashboard.vue'), meta: { title: '运营仪表盘' } },
      { path: 'catalog', name: 'AdminCatalog', component: () => import('@/pages/admin/catalog/Catalog.vue'), meta: { title: '采编管理' } },
      { path: 'circulation', name: 'AdminCirculation', component: () => import('@/pages/admin/circulation/Circulation.vue'), meta: { title: '借还管理' } },
      { path: 'readers', name: 'AdminReaders', component: () => import('@/pages/admin/reader/ReaderManage.vue'), meta: { title: '读者管理' } },
      { path: 'space', name: 'AdminSpace', component: () => import('@/pages/admin/space/SpaceManage.vue'), meta: { title: '空间管理' } },
      { path: 'activities', name: 'AdminActivities', component: () => import('@/pages/admin/activity/ActivityManage.vue'), meta: { title: '活动管理' } },
      { path: 'reviews', name: 'AdminReviews', component: () => import('@/pages/admin/review/ReviewManage.vue'), meta: { title: '内容审核' } },
      { path: 'settings', name: 'AdminSettings', component: () => import('@/pages/admin/settings/Settings.vue'), meta: { title: '系统设置' } },
      { path: 'knowledge', name: 'AdminKnowledge', component: () => import('@/pages/admin/knowledge/KnowledgeManage.vue'), meta: { title: '知识库管理' } },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 智慧图书馆` : '智慧图书馆'
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth && !token) {
    next('/login')
    return
  }
  if (to.meta.requiresAdmin) {
    const role = localStorage.getItem('userRole')?.toUpperCase() || ''
    if (!['ADMIN', 'CATALOGER', 'CIRCULATION'].includes(role)) {
      next('/')
      return
    }
  }
  next()
})

export default router
