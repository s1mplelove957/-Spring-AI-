<template>
  <div class="page-container activities-page">
    <div class="page-header">
      <h2>图书馆活动</h2>
      <p>参与精彩活动，丰富阅读生活</p>
    </div>

    <div class="glass-card filter-bar">
      <el-tabs v-model="activeFilter" @tab-change="fetchActivities">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="进行中" name="ACTIVE" />
        <el-tab-pane label="已结束" name="ENDED" />
      </el-tabs>
    </div>

    <template v-if="loading.activities">
      <div class="activity-grid">
        <div v-for="i in 6" :key="i" class="glass-card activity-card-skeleton">
          <el-skeleton animated>
            <template #template>
              <div class="skeleton-cover" />
              <div style="padding: 16px">
                <el-skeleton-item variant="text" style="width: 80%; height: 18px; margin-bottom: 8px" />
                <el-skeleton-item variant="text" style="width: 60%; height: 14px" />
                <el-skeleton-item variant="text" style="width: 40%; height: 14px; margin-top: 4px" />
              </div>
            </template>
          </el-skeleton>
        </div>
      </div>
    </template>

    <template v-else-if="activities.length === 0">
      <div class="glass-card empty-wrap">
        <el-empty description="暂无活动" />
      </div>
    </template>

    <div v-else class="activity-grid">
      <div
        v-for="item in activities"
        :key="item.id"
        class="glass-card activity-card"
        @click="router.push(`/activities/${item.id}`)"
      >
        <div class="activity-cover" :style="{ background: coverGradient(item.id) }">
          <div class="activity-type-tag">{{ item.type || '活动' }}</div>
          <div class="activity-date-badge">
            <div class="badge-month">{{ formatDate(item.startTime, 'MM月') }}</div>
            <div class="badge-day">{{ formatDate(item.startTime, 'DD') }}</div>
          </div>
        </div>
        <div class="activity-body">
          <h3 class="activity-title">{{ item.title }}</h3>
          <div class="activity-meta">
            <span v-if="item.location" class="meta-item">
              <el-icon><Location /></el-icon>{{ item.location }}
            </span>
            <span class="meta-item">
              <el-icon><Clock /></el-icon>{{ formatDate(item.startTime, 'HH:mm') }}
            </span>
          </div>
          <div class="activity-footer">
            <div class="quota-info">
              <span class="quota-count" :class="{ full: item.signedCount >= item.quota }">
                {{ item.signedCount ?? 0 }}/{{ item.quota ?? '--' }}
              </span>
              <span class="quota-label">已报名</span>
            </div>
            <el-tag
              :type="item.status === 'ACTIVE' ? 'success' : 'info'"
              size="small"
              effect="plain"
            >
              {{ item.status === 'ACTIVE' ? '进行中' : '已结束' }}
            </el-tag>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getActivities } from '@/api/activity'
import { formatDate } from '@/utils'
import { Location, Clock } from '@element-plus/icons-vue'

const router = useRouter()
const activeFilter = ref('all')
const activities = ref([])
const loading = reactive({ activities: false })

const gradientSeeds = [
  'linear-gradient(135deg, #10b981, #34d399)',
  'linear-gradient(135deg, #3b82f6, #60a5fa)',
  'linear-gradient(135deg, #f59e0b, #fbbf24)',
  'linear-gradient(135deg, #ef4444, #f87171)',
  'linear-gradient(135deg, #8b5cf6, #a78bfa)',
  'linear-gradient(135deg, #ec4899, #f472b6)',
  'linear-gradient(135deg, #06b6d4, #22d3ee)',
  'linear-gradient(135deg, #84cc16, #a3e635)',
]

function coverGradient(id) {
  return gradientSeeds[(id || 0) % gradientSeeds.length]
}

async function fetchActivities() {
  loading.activities = true
  try {
    const params = {}
    if (activeFilter.value !== 'all') {
      params.status = activeFilter.value
    }
    const res = await getActivities(params)
    if (res.code === 200) {
      const data = res.data || {}
      activities.value = (data.records || data.list || data || []).map(item => ({
        ...item,
        type: item.type || item.activityType,
        signedCount: item.signedCount ?? item.signupCount ?? 0,
        status: item.status === 'PUBLISHED' || item.status === 'ONGOING' ? 'ACTIVE' : item.status,
      }))
    }
  } catch (e) {
    console.error('获取活动列表失败', e)
  } finally {
    loading.activities = false
  }
}

onMounted(() => {
  fetchActivities()
})
</script>

<style scoped lang="scss">
.activities-page {
  max-width: 1100px;
}

.filter-bar {
  padding: 4px 20px 0;
  margin-bottom: 24px;
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 16px;

  :deep(.el-tabs__header) {
    margin: 0;
  }

  :deep(.el-tabs__item) {
    height: 48px;
    line-height: 48px;
    font-size: 14px;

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

.activity-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.activity-card {
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 16px;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 12px 40px rgba(16, 185, 129, 0.12);
  }
}

.activity-card-skeleton {
  overflow: hidden;
  padding: 0;
}

.skeleton-cover {
  height: 140px;
  background: #f3f4f6;
  border-radius: 16px 16px 0 0;
}

.activity-cover {
  position: relative;
  height: 140px;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 16px;
}

.activity-type-tag {
  padding: 4px 12px;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.25);
  color: #fff;
  font-size: 12px;
  font-weight: 500;
  backdrop-filter: blur(4px);
}

.activity-date-badge {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 6px 14px;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.25);
  color: #fff;
  backdrop-filter: blur(4px);
}

.badge-month {
  font-size: 11px;
  opacity: 0.9;
}

.badge-day {
  font-size: 20px;
  font-weight: 700;
  line-height: 1.2;
}

.activity-body {
  padding: 16px;
}

.activity-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.activity-meta {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 12px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #6b7280;

  .el-icon {
    font-size: 14px;
  }
}

.activity-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid rgba(16, 185, 129, 0.1);
}

.quota-info {
  display: flex;
  align-items: center;
  gap: 6px;
}

.quota-count {
  font-size: 14px;
  font-weight: 600;
  color: #10b981;

  &.full {
    color: #ef4444;
  }
}

.quota-label {
  font-size: 12px;
  color: #9ca3af;
}

.empty-wrap {
  padding: 60px;
  text-align: center;
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 16px;
}
</style>
