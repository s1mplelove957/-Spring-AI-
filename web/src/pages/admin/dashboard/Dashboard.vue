<template>
  <div class="dashboard-page">
    <div class="page-header">
      <h2>运营仪表盘</h2>
      <p>图书馆运营数据概览</p>
    </div>

    <el-row :gutter="20" class="stat-row">
      <el-col :span="6" v-for="stat in stats" :key="stat.label">
        <div class="glass-card stat-card">
          <div class="stat-icon" :style="{ background: stat.bg }">
            <el-icon :size="24"><component :is="stat.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ stat.value }}</span>
            <span class="stat-label">{{ stat.label }}</span>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="14">
        <div class="glass-card chart-card">
          <h3 class="section-title">借阅趋势</h3>
          <div ref="trendChart" style="height: 350px"></div>
        </div>
      </el-col>
      <el-col :span="10">
        <div class="glass-card chart-card">
          <h3 class="section-title">图书分类分布</h3>
          <div ref="categoryChart" style="height: 350px"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <div class="glass-card list-card">
          <h3 class="section-title">最近动态</h3>
          <div class="activity-feed" v-if="activities.length">
            <div class="feed-item" v-for="act in activities" :key="act.id">
              <span class="feed-dot" :style="{ background: act.type === 'BORROW' ? '#10b981' : '#f59e0b' }"></span>
              <span class="feed-text">{{ act.message }}</span>
              <span class="feed-time">{{ formatDate(act.createdAt) }}</span>
            </div>
          </div>
          <el-empty v-else description="暂无动态" :image-size="80" />
        </div>
      </el-col>
      <el-col :span="12">
        <div class="glass-card list-card">
          <h3 class="section-title">热门图书 Top 10</h3>
          <div class="top-books" v-if="topBooks.length">
            <div class="top-book-item" v-for="(book, i) in topBooks" :key="book.id">
              <span class="rank-num" :class="{ gold: i < 3 }">{{ i + 1 }}</span>
              <span class="book-name">{{ book.title }}</span>
              <span class="borrow-count">{{ book.borrowCount }}次</span>
            </div>
          </div>
          <el-empty v-else description="暂无数据" :image-size="80" />
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { getDashboardStats } from '@/api/admin'
import { formatDate } from '@/utils'
import * as echarts from 'echarts'
import { Collection, User, Document, Warning } from '@element-plus/icons-vue'

const stats = ref([])
const activities = ref([])
const topBooks = ref([])
const trendChart = ref(null)
const categoryChart = ref(null)

onMounted(async () => {
  try {
    const res = await getDashboardStats()
    const data = res.data || {}
    stats.value = [
      { label: '图书总量', value: data.totalBooks ?? 0, icon: Collection, bg: 'linear-gradient(135deg, #10b981, #34d399)' },
      { label: '用户总量', value: data.totalUsers ?? 0, icon: User, bg: 'linear-gradient(135deg, #3b82f6, #60a5fa)' },
      { label: '今日借还', value: data.todayBorrows ?? 0, icon: Document, bg: 'linear-gradient(135deg, #f59e0b, #fbbf24)' },
      { label: '逾期未还', value: data.overdueCount ?? 0, icon: Warning, bg: 'linear-gradient(135deg, #ef4444, #f87171)' },
    ]
    activities.value = data.recentActivities || []
    topBooks.value = data.topBooks || []
    nextTick(() => {
      initTrendChart(data.borrowTrend)
      initCategoryChart(data.categoryDistribution)
    })
  } catch (e) {}
})

function initTrendChart(trendData) {
  if (!trendChart.value) return
  const tChart = echarts.init(trendChart.value)
  const days = trendData?.map(d => d.date) || ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun']
  const values = trendData?.map(d => d.count) || [12, 18, 15, 22, 20, 28, 25]
  tChart.setOption({
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: days, axisLine: { show: false }, axisLabel: { color: '#6b7280' } },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#f0f0f0' } }, axisLabel: { color: '#6b7280' } },
    series: [{
      data: values, type: 'line', smooth: true,
      lineStyle: { color: '#10b981', width: 3 },
      areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(16,185,129,0.3)' }, { offset: 1, color: 'rgba(16,185,129,0)' }]) },
      itemStyle: { color: '#10b981' },
    }],
    tooltip: { trigger: 'axis' },
  })
  window.addEventListener('resize', () => tChart.resize())
}

function initCategoryChart(categoryData) {
  if (!categoryChart.value) return
  const cChart = echarts.init(categoryChart.value)
  const data = categoryData || [
    { value: 235, name: '文学' }, { value: 174, name: '科技' },
    { value: 128, name: '历史' }, { value: 96, name: '哲学' },
    { value: 82, name: '艺术' }, { value: 55, name: '其他' },
  ]
  cChart.setOption({
    tooltip: { trigger: 'item' },
    series: [{
      type: 'pie', radius: ['40%', '70%'],
      data,
      emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.2)' } },
      label: { formatter: '{b}: {c}' },
      color: ['#10b981', '#34d399', '#6ee7b7', '#3b82f6', '#f59e0b', '#6b7280'],
    }],
  })
  window.addEventListener('resize', () => cChart.resize())
}
</script>

<style scoped lang="scss">
.stat-row { margin-bottom: 24px; }
.stat-card {
  display: flex; align-items: center; padding: 24px; gap: 16px;
}
.stat-icon {
  width: 56px; height: 56px; border-radius: 14px;
  display: flex; align-items: center; justify-content: center; color: white;
}
.stat-info {
  display: flex; flex-direction: column;
  .stat-value { font-size: 28px; font-weight: 700; color: var(--el-text-color-primary); }
  .stat-label { font-size: 13px; color: var(--el-text-color-secondary); margin-top: 4px; }
}
.chart-row { margin-bottom: 24px; }
.chart-card { padding: 20px; }
.list-card { padding: 20px; min-height: 320px; }

.activity-feed {
  display: flex; flex-direction: column; gap: 14px;
}
.feed-item {
  display: flex; align-items: center; gap: 10px;
  .feed-dot { width: 8px; height: 8px; border-radius: 50%; flex-shrink: 0; }
  .feed-text { flex: 1; font-size: 13px; color: var(--el-text-color-regular); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
  .feed-time { font-size: 12px; color: var(--el-text-color-secondary); flex-shrink: 0; }
}

.top-books {
  display: flex; flex-direction: column; gap: 12px;
}
.top-book-item {
  display: flex; align-items: center; gap: 12px;
  .rank-num {
    width: 24px; height: 24px; border-radius: 6px;
    display: flex; align-items: center; justify-content: center;
    font-size: 12px; font-weight: 700;
    background: #f3f4f6; color: #6b7280;
    &.gold { background: linear-gradient(135deg, #f59e0b, #fbbf24); color: white; }
  }
  .book-name { flex: 1; font-size: 14px; color: var(--el-text-color-primary); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
  .borrow-count { font-size: 12px; color: var(--el-text-color-secondary); }
}
</style>
