<template>
  <div class="login-page">
    <div class="login-card glass-card">
      <div class="login-header">
        <div class="logo">智慧图书馆</div>
        <p>欢迎回来</p>
      </div>
      <el-form :model="form" :rules="rules" ref="formRef" @submit.prevent="handleLogin">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" :prefix-icon="User" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" :prefix-icon="Lock" size="large" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" class="login-btn" :loading="loading" @click="handleLogin">登 录</el-button>
        </el-form-item>
      </el-form>
      <div class="login-footer">
        还没有账号？<router-link to="/register">立即注册</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const store = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => {})
  if (!valid) return
  loading.value = true
  try {
    await store.login(form)
    ElMessage.success('登录成功')
    if (store.role === 'ADMIN' || store.role === 'CATALOGER' || store.role === 'CIRCULATION') {
      router.push('/admin/dashboard')
    } else {
      router.push('/')
    }
  } catch (e) {
      ElMessage.error(e.message || '登录失败')
    } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f0f5f0 0%, #e8f5e9 50%, #d1fae5 100%);
}
.login-card {
  width: 420px;
  padding: 40px;
}
.login-header {
  text-align: center;
  margin-bottom: 32px;
  .logo {
    font-size: 28px;
    font-weight: 700;
    color: var(--el-color-primary);
    margin-bottom: 8px;
  }
  p {
    color: var(--el-text-color-secondary);
    font-size: 14px;
  }
}
.login-btn {
  width: 100%;
}
.login-footer {
  text-align: center;
  font-size: 13px;
  color: var(--el-text-color-secondary);
  a {
    color: var(--el-color-primary);
  }
}
</style>
