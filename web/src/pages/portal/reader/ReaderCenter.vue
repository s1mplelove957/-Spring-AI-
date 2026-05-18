<template>
  <div class="page-container reader-center">
    <div class="glass-card profile-header">
      <div class="profile-avatar">
        <el-avatar :size="80" :src="profile.avatar">
          {{ profile.realName?.charAt(0) || '?' }}
        </el-avatar>
        <div class="avatar-badge" :class="levelClass">{{ profile.level || '读者' }}</div>
      </div>
      <div class="profile-info">
        <h3>{{ profile.realName || profile.username || '未设置姓名' }}</h3>
        <p class="profile-meta">{{ profile.username }} · {{ roleLabel }}</p>
        <div class="profile-stats">
          <div class="stat-item">
            <span class="stat-value">{{ profile.creditScore ?? '--' }}</span>
            <span class="stat-label">信用分</span>
          </div>
          <div class="stat-divider" />
          <div class="stat-item">
            <span class="stat-value">{{ profile.points ?? '--' }}</span>
            <span class="stat-label">积分</span>
          </div>
          <div class="stat-divider" />
          <div class="stat-item">
            <span class="stat-value">{{ profile.borrowCount ?? '--' }}</span>
            <span class="stat-label">借阅册数</span>
          </div>
        </div>
      </div>
    </div>

    <div class="glass-card content-card">
      <el-tabs v-model="activeTab" class="reader-tabs">
        <el-tab-pane label="借阅记录" name="borrow">
          <template v-if="loading.borrow">
            <el-skeleton :rows="5" animated />
          </template>
          <template v-else-if="borrowRecords.length === 0">
            <el-empty description="暂无借阅记录" />
          </template>
          <el-table v-else :data="borrowRecords" stripe style="width: 100%">
            <el-table-column prop="bookTitle" label="图书" min-width="160" show-overflow-tooltip />
            <el-table-column prop="borrowDate" label="借阅日期" width="120">
              <template #default="{ row }">{{ formatDate(row.borrowDate) }}</template>
            </el-table-column>
            <el-table-column prop="dueDate" label="应还日期" width="120">
              <template #default="{ row }">{{ formatDate(row.dueDate) }}</template>
            </el-table-column>
            <el-table-column prop="returnDate" label="归还日期" width="120">
              <template #default="{ row }">{{ row.returnDate ? formatDate(row.returnDate) : '--' }}</template>
            </el-table-column>
            <el-table-column label="状态" width="110">
              <template #default="{ row }">
                <el-tag :type="statusTag(row.status)" size="small" effect="plain">
                  {{ statusLabel(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button
                  v-if="row.status === 'BORROWING'"
                  type="primary"
                  size="small"
                  :loading="renewingId === row.id"
                  @click="handleRenew(row)"
                >
                  续借
                </el-button>
                <el-button
                  v-if="row.fineAmount > 0 && row.fineStatus === 'UNPAID'"
                  type="warning"
                  size="small"
                  :loading="payingId === row.id"
                  @click="handlePayFine(row)"
                >
                  缴费 ¥{{ row.fineAmount.toFixed(2) }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="信用积分" name="credit">
          <div v-if="loading.credit" class="loading-wrap">
            <el-skeleton :rows="4" animated />
          </div>
          <template v-else>
            <div class="credit-display">
              <div class="credit-ring">
                <div class="credit-score">{{ creditData.score ?? '--' }}</div>
                <div class="credit-label">信用评分</div>
              </div>
              <div class="credit-details">
                <div class="credit-row">
                  <span class="credit-row-label">信用等级</span>
                  <span class="credit-row-value">{{ creditData.level || '--' }}</span>
                </div>
                <div class="credit-row">
                  <span class="credit-row-label">初始分数</span>
                  <span class="credit-row-value">{{ creditData.baseScore ?? '--' }}</span>
                </div>
                <div class="credit-row">
                  <span class="credit-row-label">累计扣分</span>
                  <span class="credit-row-value" style="color: #ef4444">{{ creditData.deducted ?? '--' }}</span>
                </div>
                <div class="credit-row">
                  <span class="credit-row-label">累计加分</span>
                  <span class="credit-row-value" style="color: #10b981">{{ creditData.added ?? '--' }}</span>
                </div>
              </div>
            </div>
            <el-divider />
            <h4 class="section-title">信用记录</h4>
            <el-timeline v-if="creditData.records?.length">
              <el-timeline-item
                v-for="item in creditData.records"
                :key="item.id"
                :timestamp="formatDate(item.createdAt)"
                :type="item.change > 0 ? 'success' : 'danger'"
              >
                {{ item.reason }} ({{ item.change > 0 ? '+' : '' }}{{ item.change }})
              </el-timeline-item>
            </el-timeline>
            <el-empty v-else description="暂无信用记录" />
          </template>
        </el-tab-pane>

        <el-tab-pane label="消息通知" name="notifications">
          <template v-if="loading.notifications">
            <el-skeleton :rows="5" animated />
          </template>
          <template v-else-if="notifications.length === 0">
            <el-empty description="暂无消息" />
          </template>
          <div v-else class="notification-list">
            <div
              v-for="item in notifications"
              :key="item.id"
              class="notification-item"
              :class="{ unread: !item.isRead }"
              @click="handleMarkAsRead(item)"
            >
              <div class="noti-dot" v-if="!item.isRead" />
              <div class="noti-content">
                <div class="noti-title">{{ item.title }}</div>
                <div class="noti-desc">{{ item.content }}</div>
                <div class="noti-time">{{ formatDate(item.createdAt, 'YYYY-MM-DD HH:mm') }}</div>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="个人信息" name="profile">
          <el-form
            v-if="!loading.profile"
            ref="profileFormRef"
            :model="profileForm"
            :rules="profileRules"
            label-width="100px"
            class="profile-form"
          >
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="profileForm.realName" placeholder="请输入真实姓名" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="头像地址" prop="avatar">
              <el-input v-model="profileForm.avatar" placeholder="请输入头像URL" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="handleUpdateProfile">
                保存修改
              </el-button>
            </el-form-item>
          </el-form>
          <el-skeleton v-else :rows="5" animated />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getProfile, updateProfile, getBorrowHistory, getNotifications, getCredit } from '@/api/reader'
import { renewBook, payFine } from '@/api/circulation'
import { useUserStore } from '@/stores/user'
import { formatDate } from '@/utils'

const userStore = useUserStore()
const activeTab = ref('borrow')
const renewingId = ref(null)
const payingId = ref(null)
const saving = ref(false)
const profileFormRef = ref(null)
const loading = reactive({ borrow: false, credit: false, notifications: false, profile: false })

const profile = reactive({
  avatar: '',
  username: '',
  realName: '',
  level: '',
  creditScore: 0,
  points: 0,
  borrowCount: 0,
  phone: '',
  email: '',
})

const profileForm = reactive({
  realName: '',
  phone: '',
  email: '',
  avatar: '',
})

const profileRules = {
  realName: [{ max: 20, message: '姓名不超过20个字符', trigger: 'blur' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }],
  email: [{ type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }],
}

const borrowRecords = ref([])
const notifications = ref([])
const creditData = reactive({
  score: 0,
  level: '',
  baseScore: 100,
  deducted: 0,
  added: 0,
  records: [],
})

const roleLabel = computed(() => {
  const map = { READER: '普通读者', STUDENT: '学生', TEACHER: '教师', VIP: 'VIP读者' }
  return map[userStore.userInfo?.role] || '读者'
})

const levelClass = computed(() => {
  const s = profile.creditScore || 0
  if (s >= 90) return 'level-excellent'
  if (s >= 70) return 'level-good'
  if (s >= 60) return 'level-fair'
  return 'level-poor'
})

function statusTag(status) {
  const map = { BORROWING: 'warning', RETURNED: 'success', OVERDUE: 'danger', RENEWED: 'info' }
  return map[status] || 'info'
}

function statusLabel(status) {
  const map = { BORROWING: '借阅中', RETURNED: '已归还', OVERDUE: '逾期', RENEWED: '已续借' }
  return map[status] || status
}

async function fetchProfile() {
  loading.profile = true
  try {
    const res = await getProfile()
    if (res.code === 200) {
      Object.assign(profile, res.data || {})
      profileForm.realName = profile.realName || ''
      profileForm.phone = profile.phone || ''
      profileForm.email = profile.email || ''
      profileForm.avatar = profile.avatar || ''
    }
  } catch (e) {
    console.error('获取个人信息失败', e)
  } finally {
    loading.profile = false
  }
}

async function fetchBorrowHistory() {
  loading.borrow = true
  try {
    const res = await getBorrowHistory()
    if (res.code === 200) {
      borrowRecords.value = (res.data || []).map(item => ({
        ...item,
        borrowDate: item.borrowDate || item.borrowTime,
        dueDate: item.dueDate || item.dueTime,
        returnDate: item.returnDate || item.returnTime,
      }))
    }
  } catch (e) {
    console.error('获取借阅记录失败', e)
  } finally {
    loading.borrow = false
  }
}

async function fetchCredit() {
  loading.credit = true
  try {
    const res = await getCredit()
    if (res.code === 200) {
      const d = res.data || {}
      creditData.score = d.score ?? d.creditScore ?? 0
      creditData.level = d.level || '良好'
      creditData.baseScore = d.baseScore ?? 100
      creditData.deducted = d.deducted ?? 0
      creditData.added = d.added ?? 0
      creditData.records = d.records || []
    }
  } catch (e) {
    console.error('获取信用信息失败', e)
  } finally {
    loading.credit = false
  }
}

async function fetchNotifications() {
  loading.notifications = true
  try {
    const res = await getNotifications()
    if (res.code === 200) {
      notifications.value = res.data || []
    }
  } catch (e) {
    console.error('获取消息通知失败', e)
  } finally {
    loading.notifications = false
  }
}

async function handleRenew(row) {
  try {
    await ElMessageBox.confirm(`确定续借《${row.bookTitle}》吗？`, '续借确认', { type: 'info' })
    renewingId.value = row.id
    const res = await renewBook(row.id)
    if (res.code === 200) {
      ElMessage.success('续借成功')
      await fetchBorrowHistory()
    }
  } catch (e) {
    if (e !== 'cancel') console.error('续借失败', e)
  } finally {
    renewingId.value = null
  }
}

async function handlePayFine(row) {
  try {
    await ElMessageBox.confirm(
      `缴纳《${row.bookTitle}》的欠款 ¥${row.fineAmount.toFixed(2)}？`,
      '缴费确认',
      { type: 'warning' }
    )
    payingId.value = row.id
    const res = await payFine(row.id)
    if (res.code === 200) {
      ElMessage.success('缴费成功')
      await fetchBorrowHistory()
    }
  } catch (e) {
    if (e !== 'cancel') console.error('缴费失败', e)
  } finally {
    payingId.value = null
  }
}

async function handleUpdateProfile() {
  const valid = await profileFormRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    const res = await updateProfile({ ...profileForm })
    if (res.code === 200) {
      ElMessage.success('保存成功')
      if (res.data) userStore.setUserInfo(res.data)
      await fetchProfile()
    }
  } catch (e) {
    console.error('更新个人信息失败', e)
  } finally {
    saving.value = false
  }
}

async function handleMarkAsRead(item) {
  if (item.isRead) return
  try {
    const { default: request } = await import('@/utils/request')
    await request.post(`/reader/notifications/${item.id}/read`)
    item.isRead = true
    ElMessage.success('已标记为已读')
  } catch (e) {
    console.error('标记已读失败', e)
  }
}

onMounted(() => {
  fetchProfile()
  fetchBorrowHistory()
  fetchCredit()
  fetchNotifications()
})
</script>

<style scoped lang="scss">
.reader-center {
  max-width: 960px;
}

.profile-header {
  display: flex;
  align-items: center;
  gap: 28px;
  padding: 32px;
  margin-bottom: 24px;
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 16px;
}

.profile-avatar {
  position: relative;
  flex-shrink: 0;
}

.avatar-badge {
  position: absolute;
  bottom: -4px;
  left: 50%;
  transform: translateX(-50%);
  padding: 2px 10px;
  border-radius: 10px;
  font-size: 11px;
  font-weight: 600;
  white-space: nowrap;
  color: #fff;

  &.level-excellent { background: linear-gradient(135deg, #10b981, #34d399); }
  &.level-good { background: linear-gradient(135deg, #3b82f6, #60a5fa); }
  &.level-fair { background: linear-gradient(135deg, #f59e0b, #fbbf24); }
  &.level-poor { background: linear-gradient(135deg, #ef4444, #f87171); }
}

.profile-info {
  flex: 1;
  min-width: 0;

  h3 {
    font-size: 22px;
    font-weight: 600;
    margin-bottom: 4px;
  }
}

.profile-meta {
  font-size: 13px;
  color: #6b7280;
  margin-bottom: 16px;
}

.profile-stats {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: #10b981;
}

.stat-label {
  font-size: 12px;
  color: #9ca3af;
  margin-top: 2px;
}

.stat-divider {
  width: 1px;
  height: 32px;
  background: rgba(16, 185, 129, 0.15);
}

.content-card {
  padding: 24px;
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 16px;
}

.reader-tabs {
  :deep(.el-tabs__header) {
    margin-bottom: 20px;
  }

  :deep(.el-tabs__item) {
    font-size: 14px;
    padding: 0 18px;
    height: 42px;
    line-height: 42px;

    &.is-active {
      color: #10b981;
      font-weight: 600;
    }
  }

  :deep(.el-tabs__active-bar) {
    background-color: #10b981;
    height: 3px;
    border-radius: 2px;
  }
}

.loading-wrap {
  padding: 20px 0;
}

.credit-display {
  display: flex;
  align-items: center;
  gap: 40px;
  padding: 20px 0;
}

.credit-ring {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 140px;
  height: 140px;
  border-radius: 50%;
  background: conic-gradient(#10b981 var(--p, 0%), #e5e7eb var(--p, 0%));
  position: relative;

  &::before {
    content: '';
    position: absolute;
    inset: 6px;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.9);
  }
}

.credit-score {
  position: relative;
  z-index: 1;
  font-size: 36px;
  font-weight: 700;
  color: #10b981;
}

.credit-label {
  position: relative;
  z-index: 1;
  font-size: 12px;
  color: #9ca3af;
}

.credit-details {
  flex: 1;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.credit-row {
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: 10px 14px;
  background: rgba(16, 185, 129, 0.04);
  border-radius: 10px;
}

.credit-row-label {
  font-size: 12px;
  color: #9ca3af;
}

.credit-row-value {
  font-size: 16px;
  font-weight: 600;
  color: #374151;
}

.notification-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px 16px;
  border-radius: 12px;
  cursor: pointer;
  transition: background 0.2s;

  &:hover {
    background: rgba(16, 185, 129, 0.04);
  }

  &.unread {
    background: rgba(16, 185, 129, 0.06);

    .noti-title {
      font-weight: 600;
    }
  }
}

.noti-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #10b981;
  flex-shrink: 0;
  margin-top: 6px;
}

.noti-content {
  flex: 1;
  min-width: 0;
}

.noti-title {
  font-size: 14px;
  color: #1f2937;
  margin-bottom: 4px;
}

.noti-desc {
  font-size: 13px;
  color: #6b7280;
  line-height: 1.5;
}

.noti-time {
  font-size: 12px;
  color: #9ca3af;
  margin-top: 4px;
}

.profile-form {
  max-width: 480px;
}
</style>
