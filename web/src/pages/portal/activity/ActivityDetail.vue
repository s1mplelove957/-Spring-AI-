<template>
  <div class="page-container activity-detail">
    <div class="back-bar">
      <el-button text @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
        返回活动列表
      </el-button>
    </div>

    <template v-if="loading.detail">
      <div class="glass-card detail-skeleton">
        <el-skeleton animated>
          <template #template>
            <el-skeleton-item variant="image" style="width: 100%; height: 200px; border-radius: 16px" />
            <div style="padding: 24px">
              <el-skeleton-item variant="h3" style="width: 60%; height: 28px; margin-bottom: 12px" />
              <el-skeleton-item variant="text" style="width: 40%; height: 16px; margin-bottom: 8px" />
              <el-skeleton-item variant="text" style="width: 80%; height: 14px" />
              <el-skeleton-item variant="text" style="width: 70%; height: 14px" />
            </div>
          </template>
        </el-skeleton>
      </div>
    </template>

    <template v-else-if="activity">
      <div class="glass-card">
        <div class="detail-cover" :style="{ background: coverGradient }">
          <div class="cover-overlay">
            <div class="cover-type">{{ activity.type || '图书馆活动' }}</div>
            <div class="cover-date">
              <el-icon><Calendar /></el-icon>
              {{ formatDate(activity.startTime, 'YYYY年MM月DD日 HH:mm') }}
            </div>
          </div>
        </div>
        <div class="detail-body">
          <h2 class="detail-title">{{ activity.title }}</h2>

          <div class="detail-meta">
            <div class="meta-card">
              <el-icon><Clock /></el-icon>
              <div class="meta-text">
                <span class="meta-label">活动时间</span>
                <span class="meta-value">{{ formatDate(activity.startTime, 'YYYY-MM-DD HH:mm') }} ~ {{ formatDate(activity.endTime, 'HH:mm') }}</span>
              </div>
            </div>
            <div class="meta-card">
              <el-icon><Location /></el-icon>
              <div class="meta-text">
                <span class="meta-label">活动地点</span>
                <span class="meta-value">{{ activity.location || '待定' }}</span>
              </div>
            </div>
            <div class="meta-card">
              <el-icon><User /></el-icon>
              <div class="meta-text">
                <span class="meta-label">主办方</span>
                <span class="meta-value">{{ activity.organizer || '智慧图书馆' }}</span>
              </div>
            </div>
          </div>

          <el-divider />

          <h3 class="section-title">活动介绍</h3>
          <div class="detail-desc">{{ activity.description || '暂无详细介绍' }}</div>

          <el-divider v-if="activity.status !== 'ENDED'" />

          <div v-if="activity.status !== 'ENDED'" class="signup-section">
            <div class="quota-progress">
              <span class="quota-text">报名进度</span>
              <el-progress
                :percentage="quotaPercent"
                :color="quotaPercent >= 100 ? '#ef4444' : '#10b981'"
                :stroke-width="10"
                :format="quotaFormat"
              />
            </div>

            <div class="signup-action">
              <template v-if="signedUp">
                <el-button
                  type="danger"
                  size="large"
                  plain
                  :loading="actionLoading"
                  @click="handleCancelSignup"
                >
                  取消报名
                </el-button>
                <span class="signed-hint">你已报名该活动</span>
              </template>
              <template v-else>
                <el-button
                  type="primary"
                  size="large"
                  :disabled="quotaPercent >= 100"
                  :loading="actionLoading"
                  @click="handleSignup"
                >
                  {{ quotaPercent >= 100 ? '名额已满' : '立即报名' }}
                </el-button>
                <span v-if="quotaPercent >= 100" class="full-hint">名额已满，下次赶早哦</span>
              </template>
            </div>
          </div>

          <div v-else class="ended-notice">
            <el-alert title="活动已结束" type="info" :closable="false" show-icon />
          </div>
        </div>
      </div>
    </template>

    <div v-else class="glass-card empty-card">
      <el-empty description="活动不存在" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getActivityDetail, signupActivity, cancelSignup } from '@/api/activity'
import { useAuth } from '@/composables/useAuth'
import { formatDate } from '@/utils'
import { ArrowLeft, Calendar, Clock, Location, User } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const { requireAuth } = useAuth()

const activity = ref(null)
const signedUp = ref(false)
const actionLoading = ref(false)
const loading = reactive({ detail: true })

const coverGradient = computed(() => {
  const id = activity.value?.id || 0
  const gradients = [
    'linear-gradient(135deg, #10b981, #34d399)',
    'linear-gradient(135deg, #3b82f6, #60a5fa)',
    'linear-gradient(135deg, #f59e0b, #fbbf24)',
    'linear-gradient(135deg, #8b5cf6, #a78bfa)',
  ]
  return gradients[id % gradients.length]
})

const quotaPercent = computed(() => {
  if (!activity.value?.quota) return 0
  return Math.min(100, Math.round(((activity.value.signedCount ?? activity.value.signupCount ?? 0) / activity.value.quota) * 100))
})

function quotaFormat(percent) {
  return `${activity.value?.signedCount ?? activity.value?.signupCount ?? 0}/${activity.value?.quota || 0} 人`
}

function goBack() {
  router.push('/activities')
}

async function fetchDetail() {
  loading.detail = true
  try {
    const id = route.params.id
    const res = await getActivityDetail(id)
    if (res.code === 200) {
      const d = res.data || {}
      activity.value = {
        ...d,
        type: d.type || d.activityType,
        signedCount: d.signedCount ?? d.signupCount ?? 0,
        status: d.status === 'PUBLISHED' || d.status === 'ONGOING' ? 'ACTIVE' : d.status,
      }
      signedUp.value = !!res.data?.signedUp
    }
  } catch (e) {
    console.error('获取活动详情失败', e)
  } finally {
    loading.detail = false
  }
}

async function handleSignup() {
  if (!requireAuth()) return
  actionLoading.value = true
  try {
    const res = await signupActivity(route.params.id)
    if (res.code === 200) {
      ElMessage.success('报名成功！')
      signedUp.value = true
      await fetchDetail()
    }
  } catch (e) {
    console.error('报名失败', e)
  } finally {
    actionLoading.value = false
  }
}

async function handleCancelSignup() {
  try {
    await ElMessageBox.confirm('确定取消报名吗？', '取消确认', { type: 'warning' })
    actionLoading.value = true
    const res = await cancelSignup(route.params.id)
    if (res.code === 200) {
      ElMessage.success('已取消报名')
      signedUp.value = false
      await fetchDetail()
    }
  } catch (e) {
    if (e !== 'cancel') console.error('取消报名失败', e)
  } finally {
    actionLoading.value = false
  }
}

onMounted(() => {
  fetchDetail()
})
</script>

<style scoped lang="scss">
.activity-detail {
  max-width: 800px;
}

.back-bar {
  margin-bottom: 16px;
}

.detail-skeleton {
  overflow: hidden;
  padding: 0;
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 16px;
}

.detail-cover {
  height: 200px;
  border-radius: 16px 16px 0 0;
  position: relative;
}

.cover-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, transparent 0%, rgba(0, 0, 0, 0.4) 100%);
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  padding: 24px;
  gap: 8px;
}

.cover-type {
  display: inline-block;
  padding: 4px 14px;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
  font-size: 13px;
  font-weight: 500;
  backdrop-filter: blur(4px);
  align-self: flex-start;
}

.cover-date {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #fff;
  font-size: 15px;
  font-weight: 500;
}

.detail-body {
  padding: 24px;
}

.detail-title {
  font-size: 24px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 20px;
}

.detail-meta {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 12px;
  margin-bottom: 8px;
}

.meta-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  background: rgba(16, 185, 129, 0.04);
  border-radius: 12px;

  .el-icon {
    font-size: 20px;
    color: #10b981;
    flex-shrink: 0;
  }
}

.meta-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.meta-label {
  font-size: 12px;
  color: #9ca3af;
}

.meta-value {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
}

.detail-desc {
  font-size: 14px;
  color: #4b5563;
  line-height: 1.8;
  white-space: pre-wrap;
}

.signup-section {
  padding: 16px 0;
}

.quota-progress {
  margin-bottom: 20px;
}

.quota-text {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: #374151;
  margin-bottom: 8px;
}

.signup-action {
  display: flex;
  align-items: center;
  gap: 16px;
}

.signed-hint {
  font-size: 13px;
  color: #10b981;
}

.full-hint {
  font-size: 13px;
  color: #ef4444;
}

.ended-notice {
  padding: 16px 0;
}

.empty-card {
  padding: 60px;
  text-align: center;
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 16px;
}
</style>
