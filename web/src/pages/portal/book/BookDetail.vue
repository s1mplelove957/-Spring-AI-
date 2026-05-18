<template>
  <div class="book-detail-page page-container">
    <div class="book-hero glass-card" v-if="book">
      <div class="book-hero-inner">
        <div class="book-cover-large" :style="{ background: coverGradient(book.id) }">
          <span>{{ book.title?.charAt(0) || '书' }}</span>
        </div>
        <div class="book-hero-info">
          <h1 class="book-title">{{ book.title }}</h1>
          <div class="book-subtitle" v-if="book.subtitle">{{ book.subtitle }}</div>
          <div class="book-meta-list">
            <div class="meta-item"><span class="meta-label">作者</span><span class="meta-value">{{ book.author }}</span></div>
            <div class="meta-item"><span class="meta-label">出版社</span><span class="meta-value">{{ book.publisher || '未知' }}</span></div>
            <div class="meta-item"><span class="meta-label">ISBN</span><span class="meta-value">{{ book.isbn || '未知' }}</span></div>
            <div class="meta-item"><span class="meta-label">分类</span><span class="meta-value">{{ book.clcCategory || '未分类' }}</span></div>
            <div class="meta-item"><span class="meta-label">出版日期</span><span class="meta-value">{{ book.pubDate || '未知' }}</span></div>
          </div>
          <div class="book-rating-summary">
            <el-rate v-model="displayRating" disabled :max="5" :colors="rateColors" />
            <span class="rating-text">{{ book.avgRating?.toFixed(1) || '暂无评分' }}</span>
            <span class="rating-count">({{ reviewCount }}人评价)</span>
          </div>
          <div class="book-availability">
            <div class="avail-item">
              <span class="avail-num">{{ book.availableQty || 0 }}</span>
              <span class="avail-label">可借</span>
            </div>
            <div class="avail-divider" />
            <div class="avail-item">
              <span class="avail-num">{{ book.totalQty || 0 }}</span>
              <span class="avail-label">总馆藏</span>
            </div>
          </div>
          <div class="book-actions">
            <el-button
              type="primary"
              size="large"
              :disabled="!book.availableQty || book.availableQty <= 0"
              :loading="borrowing"
              @click="handleBorrow"
            >
              <el-icon><Reading /></el-icon>
              借书
            </el-button>
            <el-button
              size="large"
              :disabled="book.availableQty > 0"
              :loading="reserving"
              @click="handleReserve"
            >
              <el-icon><Timer /></el-icon>
              预约
            </el-button>
            <el-button
              size="large"
              :loading="booklistLoading"
              @click="handleAddBooklist"
            >
              <el-icon><Collection /></el-icon>
              加入书单
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <div class="book-tabs glass-card" v-if="book">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="图书详情" name="detail">
          <div class="detail-content">
            <h4 class="detail-section-title">内容简介</h4>
            <p class="detail-text" v-if="book.description">{{ book.description }}</p>
            <p class="detail-text empty-text" v-else>暂无简介</p>
            <h4 class="detail-section-title" v-if="book.contents">目录</h4>
            <p class="detail-text" v-if="book.contents">{{ book.contents }}</p>
          </div>
        </el-tab-pane>

        <el-tab-pane :label="`书评 (${reviewCount})`" name="reviews">
          <div class="reviews-section">
            <div class="review-input-area" v-if="userStore.isLoggedIn">
              <div class="review-input-header">
                <span>我的评分</span>
                <el-rate v-model="myRating" :max="5" :colors="rateColors" />
              </div>
              <el-input
                v-model="myReviewContent"
                type="textarea"
                :rows="3"
                placeholder="写下你的书评..."
                maxlength="500"
                show-word-limit
              />
              <div class="review-submit-row">
                <el-button type="primary" :loading="submittingReview" @click="submitReview">发布书评</el-button>
              </div>
              <el-divider />
            </div>

            <div v-if="reviewsLoading" class="reviews-loading">
              <el-icon class="is-loading" :size="24"><Loading /></el-icon>
              <span>加载中...</span>
            </div>

            <div v-else-if="!reviews.length" class="reviews-empty">
              <el-icon :size="40"><ChatDotRound /></el-icon>
              <p>暂无书评，来写第一条吧</p>
            </div>

            <div v-else class="reviews-list">
              <div v-for="rv in reviews" :key="rv.id" class="review-item">
                <el-avatar :size="36" :src="rv.avatar">{{ rv.username?.charAt(0) }}</el-avatar>
                <div class="review-body">
                  <div class="review-user">
                    <span class="review-username">{{ rv.username || '匿名用户' }}</span>
                    <el-rate v-model="rv.rating" disabled :max="5" :colors="rateColors" size="small" />
                  </div>
                  <div class="review-content">{{ rv.content }}</div>
                  <div class="review-time">{{ formatTime(rv.createdAt) }}</div>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="AI导读" name="ai">
          <div class="ai-section">
            <div v-if="aiLoading" class="ai-loading">
              <el-icon class="is-loading" :size="28"><MagicStick /></el-icon>
              <p>AI 正在分析本书内容...</p>
            </div>
            <div v-else-if="aiSummary" class="ai-content">
              <div class="ai-summary-text">{{ aiSummary }}</div>
            </div>
            <div v-else class="ai-empty">
              <el-icon :size="48"><MagicStick /></el-icon>
              <p>点击按钮生成 AI 导读</p>
              <el-button type="primary" @click="fetchAiSummary">生成导读</el-button>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <div v-if="!book && !error" class="loading-state glass-card">
      <el-icon class="is-loading" :size="36"><Loading /></el-icon>
      <p>加载中...</p>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getBookDetail } from '@/api/opac'
import { getBookReviews, addReview, createBooklist } from '@/api/community'
import { borrowBook, reserveBook } from '@/api/circulation'
import { getSummary } from '@/api/ai'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading, MagicStick, ChatDotRound } from '@element-plus/icons-vue'

const route = useRoute()
const userStore = useUserStore()

const book = ref(null)
const error = ref(false)
const activeTab = ref('detail')
const rateColors = ['#f59e0b', '#f59e0b', '#f59e0b']

const borrowing = ref(false)
const reserving = ref(false)
const booklistLoading = ref(false)

const reviews = ref([])
const reviewsLoading = ref(false)
const reviewCount = computed(() => reviews.value.length)

const myRating = ref(5)
const myReviewContent = ref('')
const submittingReview = ref(false)

const aiSummary = ref('')
const aiLoading = ref(false)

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

const displayRating = computed(() => book.value?.avgRating || 0)

function formatTime(t) {
  if (!t) return ''
  return new Date(t).toLocaleString('zh-CN', {
    year: 'numeric', month: 'short', day: 'numeric',
    hour: '2-digit', minute: '2-digit',
  })
}

async function handleBorrow() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  borrowing.value = true
  try {
    await borrowBook({ bookId: book.value.id })
    ElMessage.success('借书成功')
    await fetchBook()
  } catch (e) {
  } finally {
    borrowing.value = false
  }
}

async function handleReserve() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  reserving.value = true
  try {
    await reserveBook({ bookId: book.value.id })
    ElMessage.success('预约成功')
  } catch (e) {
  } finally {
    reserving.value = false
  }
}

async function handleAddBooklist() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    const { value } = await ElMessageBox.prompt('请输入书单名称', '加入书单', {
      inputPlaceholder: '书单名称',
      inputPattern: /\S+/,
      inputErrorMessage: '书单名称不能为空',
    })
    booklistLoading.value = true
    await createBooklist({ name: value, bookIds: [book.value.id] })
    ElMessage.success('已加入书单')
  } catch (e) {
    if (e !== 'cancel') {
    }
  } finally {
    booklistLoading.value = false
  }
}

async function submitReview() {
  if (!myReviewContent.value.trim()) {
    ElMessage.warning('请输入书评内容')
    return
  }
  submittingReview.value = true
  try {
    await addReview({
      bookId: book.value.id,
      content: myReviewContent.value.trim(),
      rating: myRating.value,
    })
    ElMessage.success('书评发布成功')
    myReviewContent.value = ''
    myRating.value = 5
    await fetchReviews()
  } catch (e) {
  } finally {
    submittingReview.value = false
  }
}

async function fetchBook() {
  try {
    const res = await getBookDetail(route.params.id)
    if (res.code === 200) {
      const detail = res.data || {}
      const base = detail.book || detail
      book.value = {
        ...base,
        availableQty: detail.availableCount ?? base.availableQty ?? 0,
        totalQty: detail.totalInstances ?? base.totalQty ?? 0,
        avgRating: detail.avgRating ?? base.rating ?? 0,
      }
      if (Array.isArray(detail.reviews)) {
        reviews.value = detail.reviews
      }
    } else {
      error.value = true
    }
  } catch (e) {
    error.value = true
  }
}

async function fetchReviews() {
  reviewsLoading.value = true
  try {
    const res = await getBookReviews(route.params.id)
    if (res.code === 200) {
      reviews.value = res.data || []
    }
  } catch (e) {
  } finally {
    reviewsLoading.value = false
  }
}

async function fetchAiSummary() {
  aiLoading.value = true
  try {
    const res = await getSummary(route.params.id)
    if (res.code === 200) {
      aiSummary.value = res.data?.summary || res.data || '暂无 AI 导读'
    }
  } catch (e) {
    ElMessage.error('AI 分析失败，请稍后重试')
  } finally {
    aiLoading.value = false
  }
}

onMounted(async () => {
  await fetchBook()
  fetchReviews()
})
</script>

<style scoped lang="scss">
.book-hero {
  padding: 32px;
  margin-bottom: 24px;
}

.book-hero-inner {
  display: flex;
  gap: 32px;
}

.book-cover-large {
  width: 180px;
  height: 250px;
  border-radius: 12px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 56px;
  font-weight: 700;
  color: rgba(255, 255, 255, 0.85);
}

.book-hero-info {
  flex: 1;
  min-width: 0;
}

.book-title {
  font-size: 24px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 4px;
}

.book-subtitle {
  font-size: 14px;
  color: #6b7280;
  margin-bottom: 16px;
}

.book-meta-list {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px 24px;
  margin-bottom: 16px;
}

.meta-item {
  display: flex;
  gap: 8px;
  font-size: 13px;
}

.meta-label {
  color: #9ca3af;
  white-space: nowrap;
}

.meta-value {
  color: #374151;
}

.book-rating-summary {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
}

.rating-text {
  font-size: 18px;
  font-weight: 700;
  color: #f59e0b;
}

.rating-count {
  font-size: 13px;
  color: #9ca3af;
}

.book-availability {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
  padding: 12px 16px;
  background: rgba(16, 185, 129, 0.06);
  border-radius: 10px;
  width: fit-content;
}

.avail-item {
  text-align: center;
}

.avail-num {
  display: block;
  font-size: 22px;
  font-weight: 700;
  color: #10b981;
}

.avail-label {
  font-size: 12px;
  color: #6b7280;
}

.avail-divider {
  width: 1px;
  height: 32px;
  background: rgba(16, 185, 129, 0.15);
}

.book-actions {
  display: flex;
  gap: 12px;
}

.book-tabs {
  padding: 0 24px 24px;
}

.detail-content {
  padding: 16px 0;
}

.detail-section-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 8px;
  margin-top: 20px;
  &:first-child {
    margin-top: 0;
  }
}

.detail-text {
  font-size: 14px;
  line-height: 1.8;
  color: #4b5563;
  white-space: pre-wrap;
}

.empty-text {
  color: #9ca3af;
}

.reviews-section {
  padding: 16px 0;
}

.review-input-area {
  margin-bottom: 8px;
}

.review-input-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 12px;
  font-size: 14px;
  color: #374151;
}

.review-submit-row {
  display: flex;
  justify-content: flex-end;
  margin-top: 12px;
}

.reviews-loading,
.reviews-empty,
.ai-loading,
.ai-empty,
.loading-state {
  padding: 48px;
  text-align: center;
  color: #9ca3af;
  p {
    margin-top: 12px;
    font-size: 14px;
  }
}

.reviews-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.review-item {
  display: flex;
  gap: 12px;
}

.review-body {
  flex: 1;
  min-width: 0;
}

.review-user {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.review-username {
  font-size: 14px;
  font-weight: 600;
  color: #1f2937;
}

.review-content {
  font-size: 14px;
  color: #4b5563;
  line-height: 1.6;
  margin-bottom: 4px;
}

.review-time {
  font-size: 12px;
  color: #9ca3af;
}

.ai-section {
  padding: 16px 0;
}

.ai-content {
  padding: 16px;
  background: rgba(16, 185, 129, 0.04);
  border-radius: 12px;
  border: 1px solid rgba(16, 185, 129, 0.1);
}

.ai-summary-text {
  font-size: 14px;
  line-height: 1.8;
  color: #4b5563;
  white-space: pre-wrap;
}

.ai-loading p {
  margin-top: 16px;
}
</style>
