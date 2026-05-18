<template>
  <div class="page-container community-page">
    <div class="page-header">
      <h2>阅读社区</h2>
      <p>分享书评、创建书单、每日打卡，与书友一起成长</p>
    </div>

    <div class="glass-card tab-card">
      <el-tabs v-model="activeTab" class="community-tabs">
        <el-tab-pane label="书评热榜" name="reviews">
          <template v-if="loading.reviews">
            <el-skeleton :rows="5" animated />
          </template>
          <template v-else-if="hotReviews.length === 0">
            <el-empty description="暂无书评" />
          </template>
          <div v-else class="review-list">
            <div
              v-for="review in hotReviews"
              :key="review.id"
              class="review-card"
              :class="{ expanded: expandedReview === review.id }"
            >
              <div class="review-header" @click="toggleExpand(review.id)">
                <div class="review-book">
                  <div class="review-cover-placeholder">
                    <el-icon :size="28"><Reading /></el-icon>
                  </div>
                  <div class="review-book-info">
                    <span class="review-book-title">{{ review.bookTitle || review.bookName }}</span>
                    <span class="review-book-author" v-if="review.author">{{ review.author }}</span>
                  </div>
                </div>
                <div class="review-user">
                  <el-avatar :size="28" :src="review.userAvatar" />
                  <span class="review-username">{{ review.username || review.userName }}</span>
                </div>
              </div>
              <div class="review-rating">
                <el-rate v-model="review.rating" disabled show-score text-color="#f59e0b" score-template="{value}" />
              </div>
              <div class="review-content" :class="{ collapsed: expandedReview !== review.id }">
                {{ review.content }}
              </div>
              <div v-if="review.content?.length > 150" class="review-expand-trigger" @click="toggleExpand(review.id)">
                {{ expandedReview === review.id ? '收起' : '展开全文' }}
              </div>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="我的书单" name="booklists">
          <div class="booklists-header">
            <el-button type="primary" @click="dialogVisible = true">
              <el-icon><Plus /></el-icon>创建书单
            </el-button>
          </div>
          <template v-if="loading.booklists">
            <el-skeleton :rows="4" animated />
          </template>
          <template v-else-if="myBooklists.length === 0">
            <el-empty description="暂无书单，创建一个吧" />
          </template>
          <div v-else class="booklist-grid">
            <div
              v-for="bl in myBooklists"
              :key="bl.id"
              class="booklist-card glass-card"
              @click="handleOpenBooklist(bl)"
            >
              <div class="booklist-cover-stack">
                <div class="stack-item" v-for="i in Math.min(bl.books?.length || 0, 3)" :key="i" :style="{ transform: `rotate(${(i - 1) * 3 - 3}deg)` }" />
                <div class="stack-empty" v-if="!bl.books?.length">
                  <el-icon :size="32"><Reading /></el-icon>
                </div>
              </div>
              <div class="booklist-info">
                <h4>{{ bl.name }}</h4>
                <p>{{ bl.description || '暂无描述' }}</p>
                <span class="booklist-count">{{ bl.books?.length || 0 }} 本书</span>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="每日打卡" name="checkin">
          <div class="checkin-section">
            <div class="checkin-main">
              <div class="checkin-ring" :class="{ checked: checkedInToday }" @click="handleCheckin">
                <div class="checkin-ring-inner">
                  <el-icon v-if="checkedInToday" :size="36" class="checkin-icon"><Check /></el-icon>
                  <template v-else>
                    <span class="checkin-emoji">📚</span>
                    <span class="checkin-label">打卡</span>
                  </template>
                </div>
              </div>
              <div class="checkin-stats">
                <div class="checkin-stat-item">
                  <span class="checkin-stat-value">{{ checkinStatus.streak || 0 }}</span>
                  <span class="checkin-stat-label">连续打卡</span>
                </div>
                <div class="checkin-stat-divider" />
                <div class="checkin-stat-item">
                  <span class="checkin-stat-value">{{ checkinStatus.total || 0 }}</span>
                  <span class="checkin-stat-label">累计打卡</span>
                </div>
              </div>
            </div>
            <div class="checkin-calendar">
              <h4 class="section-title">打卡日历</h4>
              <div class="calendar-placeholder">
                <div
                  v-for="day in calendarDays"
                  :key="day.date"
                  class="calendar-day"
                  :class="{ active: day.checked, today: day.isToday, future: day.isFuture }"
                  :title="day.date"
                >
                  {{ day.dayOfMonth }}
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog v-model="dialogVisible" title="创建书单" width="480px" :close-on-click-modal="false">
      <el-form ref="booklistFormRef" :model="booklistForm" :rules="booklistRules" label-width="80px">
        <el-form-item label="书单名称" prop="name">
          <el-input v-model="booklistForm.name" placeholder="给书单起个名字" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="booklistForm.description" type="textarea" placeholder="简单描述一下这个书单" :rows="3" maxlength="200" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="creating" @click="handleCreateBooklist">创建</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="booklistDetailVisible" :title="currentBooklist?.name || '书单详情'" width="600px">
      <template v-if="currentBooklist">
        <p class="booklist-dialog-desc">{{ currentBooklist.description || '暂无描述' }}</p>
        <el-divider />
        <div v-if="currentBooklist.books?.length" class="booklist-dialog-books">
          <div v-for="book in currentBooklist.books" :key="book.id" class="booklist-dialog-item">
            <div class="dialog-book-cover">
              <el-icon :size="24"><Reading /></el-icon>
            </div>
            <div class="dialog-book-info">
              <span class="dialog-book-title">{{ book.title || book.name }}</span>
              <span class="dialog-book-author">{{ book.author || '未知作者' }}</span>
            </div>
            <el-tag size="small" effect="plain">{{ book.isbn ? `ISBN: ${book.isbn}` : '--' }}</el-tag>
          </div>
        </div>
        <el-empty v-else description="书单暂无图书" />
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getHot, getMyBooklists, createBooklist, checkin as checkinApi, getCheckinStatus } from '@/api/community'
import { useAuth } from '@/composables/useAuth'
import { useUserStore } from '@/stores/user'
import { formatDate } from '@/utils'
import { Plus, Reading, Check } from '@element-plus/icons-vue'

const { requireAuth } = useAuth()
const userStore = useUserStore()

const activeTab = ref('reviews')
const expandedReview = ref(null)
const hotReviews = ref([])
const myBooklists = ref([])
const checkedInToday = ref(false)
const checkinStatus = reactive({ streak: 0, total: 0, records: [] })
const dialogVisible = ref(false)
const booklistDetailVisible = ref(false)
const currentBooklist = ref(null)
const creating = ref(false)
const booklistFormRef = ref(null)
const booklistForm = reactive({ name: '', description: '' })
const booklistRules = { name: [{ required: true, message: '请输入书单名称', trigger: 'blur' }] }

const loading = reactive({ reviews: false, booklists: false })

const today = new Date()
const calendarDays = computed(() => {
  const year = today.getFullYear()
  const month = today.getMonth()
  const daysInMonth = new Date(year, month + 1, 0).getDate()
  const firstDay = new Date(year, month, 1).getDay()
  const days = []
  for (let i = 0; i < firstDay; i++) {
    days.push({ date: '', dayOfMonth: '', checked: false, isToday: false, isFuture: true })
  }
  for (let d = 1; d <= daysInMonth; d++) {
    const dateStr = `${year}-${String(month + 1).padStart(2, '0')}-${String(d).padStart(2, '0')}`
    const dateObj = new Date(year, month, d)
    const isToday = dateObj.toDateString() === today.toDateString()
    const isFuture = dateObj > today
    const checked = checkinStatus.records?.includes(dateStr) || false
    days.push({ date: dateStr, dayOfMonth: d, checked, isToday, isFuture })
  }
  return days
})

function toggleExpand(id) {
  expandedReview.value = expandedReview.value === id ? null : id
}

async function fetchHot() {
  loading.reviews = true
  try {
    const res = await getHot()
    if (res.code === 200) {
      hotReviews.value = res.data || []
    }
  } catch (e) {
    console.error('获取书评热榜失败', e)
  } finally {
    loading.reviews = false
  }
}

async function fetchBooklists() {
  if (!userStore.isLoggedIn) {
    myBooklists.value = []
    return
  }
  loading.booklists = true
  try {
    const res = await getMyBooklists()
    if (res.code === 200) {
      myBooklists.value = res.data || []
    }
  } catch (e) {
    console.error('获取书单失败', e)
  } finally {
    loading.booklists = false
  }
}

async function fetchCheckinStatus() {
  if (!userStore.isLoggedIn) {
    checkedInToday.value = false
    checkinStatus.streak = 0
    checkinStatus.total = 0
    checkinStatus.records = []
    return
  }
  try {
    const res = await getCheckinStatus()
    if (res.code === 200) {
      const d = res.data || {}
      checkinStatus.streak = d.streak || 0
      checkinStatus.total = d.total || 0
      checkinStatus.records = d.records || []
      checkedInToday.value = d.checkedInToday ?? false
    }
  } catch (e) {
    console.error('获取打卡状态失败', e)
  }
}

async function handleCheckin() {
  if (checkedInToday.value) {
    ElMessage.info('今天已打卡')
    return
  }
  if (!requireAuth()) return
  try {
    const res = await checkinApi()
    if (res.code === 200) {
      checkedInToday.value = true
      ElMessage.success('打卡成功！')
      await fetchCheckinStatus()
    }
  } catch (e) {
    console.error('打卡失败', e)
  }
}

async function handleCreateBooklist() {
  if (!requireAuth()) return
  const valid = await booklistFormRef.value?.validate().catch(() => false)
  if (!valid) return
  creating.value = true
  try {
    const res = await createBooklist({ ...booklistForm })
    if (res.code === 200) {
      ElMessage.success('书单创建成功')
      dialogVisible.value = false
      booklistForm.name = ''
      booklistForm.description = ''
      await fetchBooklists()
    }
  } catch (e) {
    console.error('创建书单失败', e)
  } finally {
    creating.value = false
  }
}

function handleOpenBooklist(bl) {
  currentBooklist.value = bl
  booklistDetailVisible.value = true
}

onMounted(() => {
  fetchHot()
  fetchBooklists()
  fetchCheckinStatus()
})
</script>

<style scoped lang="scss">
.community-page {
  max-width: 960px;
}

.tab-card {
  padding: 4px 24px 24px;
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 16px;
}

.community-tabs {
  :deep(.el-tabs__header) {
    margin-bottom: 20px;
  }

  :deep(.el-tabs__item) {
    font-size: 14px;
    padding: 0 18px;
    height: 48px;
    line-height: 48px;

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

.review-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.review-card {
  padding: 16px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.5);
  border: 1px solid rgba(16, 185, 129, 0.08);
  transition: all 0.2s;

  &:hover {
    background: rgba(255, 255, 255, 0.7);
  }
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: pointer;
  margin-bottom: 8px;
}

.review-book {
  display: flex;
  align-items: center;
  gap: 10px;
}

.review-cover-placeholder {
  width: 40px;
  height: 56px;
  border-radius: 6px;
  background: rgba(16, 185, 129, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #10b981;
  flex-shrink: 0;
}

.review-book-info {
  display: flex;
  flex-direction: column;
}

.review-book-title {
  font-size: 14px;
  font-weight: 600;
  color: #1f2937;
}

.review-book-author {
  font-size: 12px;
  color: #9ca3af;
}

.review-user {
  display: flex;
  align-items: center;
  gap: 6px;
}

.review-username {
  font-size: 13px;
  color: #6b7280;
}

.review-rating {
  margin-bottom: 6px;
}

.review-content {
  font-size: 14px;
  color: #4b5563;
  line-height: 1.7;

  &.collapsed {
    display: -webkit-box;
    -webkit-line-clamp: 3;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
}

.review-expand-trigger {
  margin-top: 6px;
  font-size: 13px;
  color: #10b981;
  cursor: pointer;
  user-select: none;

  &:hover {
    color: #059669;
  }
}

.booklists-header {
  margin-bottom: 16px;
}

.booklist-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 16px;
}

.booklist-card {
  padding: 16px;
  cursor: pointer;
  transition: all 0.25s;
  background: rgba(255, 255, 255, 0.5);
  border: 1px solid rgba(16, 185, 129, 0.08);
  border-radius: 12px;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 24px rgba(16, 185, 129, 0.1);
  }
}

.booklist-cover-stack {
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12px;
  position: relative;
}

.stack-item {
  position: absolute;
  width: 48px;
  height: 64px;
  border-radius: 4px;
  background: linear-gradient(135deg, #10b981, #34d399);
  opacity: 0.3;
}

.stack-empty {
  color: #10b981;
  opacity: 0.4;
}

.booklist-info {
  h4 {
    font-size: 15px;
    font-weight: 600;
    color: #1f2937;
    margin-bottom: 4px;
  }

  p {
    font-size: 13px;
    color: #6b7280;
    margin-bottom: 8px;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
}

.booklist-count {
  font-size: 12px;
  color: #10b981;
  font-weight: 500;
}

.checkin-section {
  padding: 20px 0;
}

.checkin-main {
  display: flex;
  align-items: center;
  gap: 40px;
  margin-bottom: 32px;
  justify-content: center;
}

.checkin-ring {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: conic-gradient(#10b981 0deg, #e5e7eb 0deg);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;

  &::before {
    content: '';
    position: absolute;
    inset: 5px;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.9);
  }

  &:hover:not(.checked) {
    transform: scale(1.05);
    box-shadow: 0 0 30px rgba(16, 185, 129, 0.2);
  }

  &.checked {
    background: conic-gradient(#10b981 360deg, #10b981 360deg);

    .checkin-ring-inner {
      color: #10b981;
    }
  }
}

.checkin-ring-inner {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.checkin-emoji {
  font-size: 28px;
  line-height: 1;
}

.checkin-label {
  font-size: 12px;
  color: #6b7280;
  margin-top: 2px;
}

.checkin-icon {
  color: #10b981;
}

.checkin-stats {
  display: flex;
  align-items: center;
  gap: 24px;
}

.checkin-stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.checkin-stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #10b981;
}

.checkin-stat-label {
  font-size: 13px;
  color: #6b7280;
  margin-top: 4px;
}

.checkin-stat-divider {
  width: 1px;
  height: 40px;
  background: rgba(16, 185, 129, 0.15);
}

.checkin-calendar {
  max-width: 500px;
  margin: 0 auto;
}

.calendar-placeholder {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 4px;
}

.calendar-day {
  aspect-ratio: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  border-radius: 6px;
  color: #6b7280;
  background: rgba(255, 255, 255, 0.5);

  &.active {
    background: #10b981;
    color: #fff;
    font-weight: 600;
  }

  &.today {
    border: 2px solid #10b981;
  }

  &.future {
    color: #d1d5db;
    background: transparent;
  }
}

.booklist-dialog-desc {
  font-size: 14px;
  color: #6b7280;
  margin-bottom: 8px;
}

.booklist-dialog-books {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.booklist-dialog-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  border-radius: 10px;
  background: rgba(16, 185, 129, 0.04);
}

.dialog-book-cover {
  width: 36px;
  height: 48px;
  border-radius: 4px;
  background: rgba(16, 185, 129, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #10b981;
  flex-shrink: 0;
}

.dialog-book-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.dialog-book-title {
  font-size: 14px;
  font-weight: 500;
  color: #1f2937;
}

.dialog-book-author {
  font-size: 12px;
  color: #9ca3af;
}
</style>
