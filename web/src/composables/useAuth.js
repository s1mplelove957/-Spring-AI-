import { useUserStore } from '@/stores/user'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

export function useAuth() {
  const store = useUserStore()
  const router = useRouter()

  function requireAuth() {
    if (!store.isLoggedIn) {
      ElMessage.warning('请先登录')
      router.push('/login')
      return false
    }
    return true
  }

  function requireRole(roles) {
    if (!requireAuth()) return false
    if (!roles.includes(store.role)) {
      ElMessage.error('无权限访问')
      return false
    }
    return true
  }

  return { requireAuth, requireRole }
}
