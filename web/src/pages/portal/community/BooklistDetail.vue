<template>
  <div class="page-container booklist-detail-page">
    <div class="back-bar">
      <el-button text @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
        返回社区
      </el-button>
    </div>

    <template v-if="loading">
      <div class="glass-card detail-skeleton">
        <el-skeleton animated>
          <template #template>
            <div style="padding: 24px">
              <el-skeleton-item variant="h3" style="width: 50%; height: 24px; margin-bottom: 12px" />
              <el-skeleton-item variant="text" style="width: 70%; height: 14px; margin-bottom: 8px" />
              <el-skeleton-item variant="text" style="width: 30%; height: 14px" />
              <el-divider />
              <el-skeleton-item variant="text" style="width: 100%; height: 48px; margin-bottom: 8px" />
              <el-skeleton-item variant="text" style="width: 100%; height: 48px" />
            </div>
          </template>
        </el-skeleton>
      </div>
    </template>

    <template v-else-if="booklist">
      <div class="glass-card detail-header-card">
        <div class="detail-cover-col">
          <div class="detail-cover-stack">
            <div v-for="i in 3" :key="i" class="stack-book" :style="{ transform: `rotate(${(i - 1) * 4 - 4}deg)` }" />
            <div class="stack-count">{{ booklist.books?.length || 0 }} 本</div>
          </div>
        </div>
        <div class="detail-info-col">
          <h2>{{ booklist.name }}</h2>
          <p class="detail-desc">{{ booklist.description || '暂无描述' }}</p>
          <div class="detail-meta">
            <span class="meta-item">
              <el-icon><User /></el-icon>{{ booklist.username || booklist.userName || '匿名' }}
            </span>
            <span class="meta-item" v-if="booklist.createdAt">
              <el-icon><Clock /></el-icon>{{ formatDate(booklist.createdAt) }}
            </span>
          </div>
        </div>
      </div>

      <div class="glass-card books-section">
        <h3 class="section-title">书单图书</h3>
        <template v-if="booklist.books?.length">
          <div v-for="book in booklist.books" :key="book.id" class="book-item" @click="router.push(`/book/${book.id}`)">
            <div class="book-cover-placeholder">
              <el-icon :size="24"><Reading /></el-icon>
            </div>
            <div class="book-item-info">
              <span class="book-item-title">{{ book.title || book.name }}</span>
              <span class="book-item-author">{{ book.author || '未知作者' }}</span>
              <span class="book-item-desc" v-if="book.description">{{ book.description }}</span>
            </div>
            <el-tag v-if="book.isbn" size="small" effect="plain">ISBN: {{ book.isbn }}</el-tag>
          </div>
        </template>
        <el-empty v-else description="书单暂未添加图书" />
      </div>
    </template>

    <div v-else class="glass-card empty-wrap">
      <el-empty description="书单不存在" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getMyBooklists } from '@/api/community'
import { formatDate } from '@/utils'
import { ArrowLeft, Reading, User, Clock } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const booklist = ref(null)
const loading = ref(true)

function goBack() {
  if (window.history.length > 1) {
    router.back()
  } else {
    router.push('/community')
  }
}

async function fetchDetail() {
  loading.value = true
  try {
    const id = route.params.id
    const res = await getMyBooklists()
    if (res.code === 200) {
      const lists = res.data || []
      booklist.value = lists.find(b => String(b.id) === String(id)) || null
    }
  } catch (e) {
    console.error('获取书单详情失败', e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchDetail()
})
</script>

<style scoped lang="scss">
.booklist-detail-page {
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

.detail-header-card {
  display: flex;
  gap: 28px;
  padding: 28px;
  margin-bottom: 24px;
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 16px;
}

.detail-cover-col {
  flex-shrink: 0;
}

.detail-cover-stack {
  width: 100px;
  height: 130px;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stack-book {
  position: absolute;
  width: 72px;
  height: 96px;
  border-radius: 6px;
  background: linear-gradient(135deg, #10b981, #34d399);
  opacity: 0.2;

  &:nth-child(2) { opacity: 0.35; }
  &:nth-child(3) { opacity: 0.5; }
}

.stack-count {
  position: relative;
  z-index: 1;
  font-size: 14px;
  font-weight: 700;
  color: #10b981;
  background: rgba(255, 255, 255, 0.9);
  padding: 4px 12px;
  border-radius: 8px;
}

.detail-info-col {
  flex: 1;
  min-width: 0;

  h2 {
    font-size: 22px;
    font-weight: 700;
    color: #1f2937;
    margin-bottom: 8px;
  }
}

.detail-desc {
  font-size: 14px;
  color: #6b7280;
  margin-bottom: 12px;
  line-height: 1.6;
}

.detail-meta {
  display: flex;
  gap: 16px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #9ca3af;

  .el-icon {
    font-size: 14px;
  }
}

.books-section {
  padding: 24px;
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 16px;
}

.book-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px;
  border-radius: 12px;
  cursor: pointer;
  transition: background 0.2s;
  border-bottom: 1px solid rgba(16, 185, 129, 0.06);

  &:last-child {
    border-bottom: none;
  }

  &:hover {
    background: rgba(16, 185, 129, 0.04);
  }
}

.book-cover-placeholder {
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

.book-item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.book-item-title {
  font-size: 14px;
  font-weight: 600;
  color: #1f2937;
}

.book-item-author {
  font-size: 12px;
  color: #9ca3af;
}

.book-item-desc {
  font-size: 12px;
  color: #6b7280;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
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
