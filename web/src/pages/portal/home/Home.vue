<template>
  <div class="home-page">
    <section class="hero-section">
      <div class="hero-content glass-card">
        <h1 class="hero-title">探索知识的海洋</h1>
        <p class="hero-subtitle">智慧图书馆 · 百万馆藏 · 触手可及</p>
        <div class="hero-search">
          <el-input
            v-model="searchQuery"
            placeholder="搜索图书、作者或ISBN..."
            size="large"
            class="hero-search-input"
            clearable
            @keyup.enter="doSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
            <template #append>
              <el-button type="primary" class="hero-search-btn" @click="doSearch">搜索</el-button>
            </template>
          </el-input>
        </div>
      </div>
    </section>

    <div class="page-container">
      <section class="section" v-if="hotBooks.length">
        <h3 class="section-title">热门图书</h3>
        <div class="book-grid">
          <div
            v-for="book in hotBooks"
            :key="book.id"
            class="book-card glass-card"
            @click="goDetail(book.id)"
          >
            <div class="book-cover" :style="{ background: coverGradient(book.id) }">
              <span class="cover-text">{{ book.title?.charAt(0) || '书' }}</span>
              <div class="rank-badge" v-if="book.hotRank">🔥 {{ book.hotRank }}</div>
            </div>
            <div class="book-info">
              <div class="book-title" :title="book.title">{{ book.title }}</div>
              <div class="book-author">{{ book.author }}</div>
              <div class="book-meta">
                <el-rate v-model="book.avgRating" disabled :max="5" :colors="rateColors" size="small" />
                <span class="available-tag" v-if="book.availableQty > 0">可借</span>
                <span class="available-tag unavailable" v-else>已借出</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section class="section" v-if="newBooks.length">
        <h3 class="section-title">最新上架</h3>
        <div class="book-grid">
          <div
            v-for="book in newBooks"
            :key="book.id"
            class="book-card glass-card"
            @click="goDetail(book.id)"
          >
            <div class="book-cover" :style="{ background: coverGradient(book.id) }">
              <span class="cover-text">{{ book.title?.charAt(0) || '书' }}</span>
              <div class="new-badge">新书</div>
            </div>
            <div class="book-info">
              <div class="book-title" :title="book.title">{{ book.title }}</div>
              <div class="book-author">{{ book.author }}</div>
              <div class="book-meta">
                <el-rate v-model="book.avgRating" disabled :max="5" :colors="rateColors" size="small" />
                <span class="available-tag" v-if="book.availableQty > 0">可借</span>
                <span class="available-tag unavailable" v-else>已借出</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section class="section" v-if="activities.length">
        <h3 class="section-title">图书馆动态</h3>
        <div class="activity-list">
          <div
            v-for="act in activities"
            :key="act.id"
            class="activity-item glass-card"
          >
            <div class="activity-icon" :style="{ background: actIconBg(act.type) }">
              <el-icon :size="22"><Calendar /></el-icon>
            </div>
            <div class="activity-content">
              <div class="activity-title">{{ act.title }}</div>
              <div class="activity-desc">{{ act.summary || act.description }}</div>
              <div class="activity-time">{{ formatTime(act.startTime || act.createdAt) }}</div>
            </div>
          </div>
        </div>
      </section>

      <section class="section" v-if="!hotBooks.length && !newBooks.length && !activities.length">
        <div class="empty-state glass-card">
          <el-icon :size="48"><Reading /></el-icon>
          <p>加载中...</p>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getHotBooks, getNewBooks } from '@/api/opac'
import { getActivities } from '@/api/activity'
import { Search } from '@element-plus/icons-vue'

const router = useRouter()
const searchQuery = ref('')
const hotBooks = ref([])
const newBooks = ref([])
const activities = ref([])
const rateColors = ['#f59e0b', '#f59e0b', '#f59e0b']

const gradients = [
  'linear-gradient(135deg, #10b981, #34d399)',
  'linear-gradient(135deg, #3b82f6, #60a5fa)',
  'linear-gradient(135deg, #8b5cf6, #a78bfa)',
  'linear-gradient(135deg, #f59e0b, #fbbf24)',
  'linear-gradient(135deg, #ef4444, #f87171)',
  'linear-gradient(135deg, #ec4899, #f472b6)',
  'linear-gradient(135deg, #14b8a6, #2dd4bf)',
  'linear-gradient(135deg, #f97316, #fb923c)',
]

function coverGradient(id) {
  return gradients[(id || 1) % gradients.length]
}

function actIconBg(type) {
  const map = { LECTURE: '#3b82f6', WORKSHOP: '#8b5cf6', EXHIBITION: '#f59e0b', READING: '#10b981' }
  return map[type] || '#10b981'
}

function formatTime(t) {
  if (!t) return ''
  return new Date(t).toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric' })
}

function doSearch() {
  if (searchQuery.value.trim()) {
    router.push({ path: '/search', query: { q: searchQuery.value.trim() } })
  }
}

function goDetail(id) {
  router.push(`/book/${id}`)
}

onMounted(async () => {
  try {
    const [hotRes, newRes, actRes] = await Promise.all([
      getHotBooks(),
      getNewBooks(),
      getActivities({ page: 1, size: 5 }),
    ])
    if (hotRes.code === 200) hotBooks.value = hotRes.data || []
    if (newRes.code === 200) newBooks.value = newRes.data || []
    if (actRes.code === 200) activities.value = actRes.data?.records || actRes.data || []
  } catch (e) {
  }
})
</script>

<style scoped lang="scss">
.home-page {
  padding-bottom: 48px;
}

.hero-section {
  position: relative;
  padding: 60px 24px 48px;
  text-align: center;
}

.hero-content {
  max-width: 700px;
  margin: 0 auto;
  padding: 48px 40px;
}

.hero-title {
  font-size: 36px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 12px;
}

.hero-subtitle {
  font-size: 15px;
  color: #6b7280;
  margin-bottom: 32px;
}

.hero-search {
  max-width: 520px;
  margin: 0 auto;
}

.hero-search-input {
  :deep(.el-input__wrapper) {
    border-radius: 12px 0 0 12px !important;
    box-shadow: none !important;
    border: 1px solid rgba(16, 185, 129, 0.15);
    background: rgba(255, 255, 255, 0.8);
  }
  :deep(.el-input-group__append) {
    border-radius: 0 12px 12px 0;
    background: transparent;
    border: none;
  }
}

.hero-search-btn {
  height: 40px;
  border-radius: 0 10px 10px 0;
  padding: 0 28px;
  font-size: 15px;
}

.section {
  margin-top: 40px;
}

.book-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 20px;
}

.book-card {
  cursor: pointer;
  overflow: hidden;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  &:hover {
    transform: translateY(-4px);
  }
}

.book-cover {
  position: relative;
  height: 160px;
  display: flex;
  align-items: center;
  justify-content: center;
  .cover-text {
    font-size: 40px;
    font-weight: 700;
    color: rgba(255, 255, 255, 0.85);
  }
}

.rank-badge {
  position: absolute;
  top: 8px;
  left: 8px;
  font-size: 12px;
  background: rgba(0, 0, 0, 0.3);
  color: #fff;
  padding: 2px 8px;
  border-radius: 8px;
}

.new-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  font-size: 11px;
  background: #10b981;
  color: #fff;
  padding: 2px 10px;
  border-radius: 8px;
}

.book-info {
  padding: 14px;
}

.book-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 4px;
}

.book-author {
  font-size: 13px;
  color: #6b7280;
  margin-bottom: 8px;
}

.book-meta {
  display: flex;
  align-items: center;
  gap: 8px;
}

.available-tag {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 6px;
  background: rgba(16, 185, 129, 0.1);
  color: #10b981;
  &.unavailable {
    background: rgba(239, 68, 68, 0.1);
    color: #ef4444;
  }
}

.activity-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.activity-item {
  display: flex;
  gap: 16px;
  padding: 16px 20px;
  cursor: pointer;
}

.activity-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.activity-content {
  flex: 1;
  min-width: 0;
}

.activity-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 4px;
}

.activity-desc {
  font-size: 13px;
  color: #6b7280;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.activity-time {
  font-size: 12px;
  color: #9ca3af;
  margin-top: 4px;
}

.empty-state {
  padding: 60px;
  text-align: center;
  color: #9ca3af;
  p {
    margin-top: 12px;
    font-size: 14px;
  }
}
</style>
