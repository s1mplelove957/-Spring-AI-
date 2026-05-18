<template>
  <div class="search-page page-container">
    <div class="search-bar glass-card">
      <div class="search-input-row">
        <el-input
          v-model="keyword"
          placeholder="输入书名、作者或ISBN..."
          size="large"
          clearable
          class="search-input"
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select
          v-model="categoryId"
          placeholder="分类筛选"
          size="large"
          clearable
          class="search-category"
        >
          <el-option label="全部分类" value="" />
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-button type="primary" size="large" :loading="searching" @click="handleSearch">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
      </div>
    </div>

    <div class="search-body">
      <aside class="filter-sidebar glass-card" v-if="categories.length">
        <h4 class="filter-title">分类导航</h4>
        <el-tree
          :data="categoryTree"
          :props="{ label: 'name', children: 'children' }"
          default-expand-all
          highlight-current
          node-key="id"
          @node-click="onCategoryClick"
        />
      </aside>

      <div class="search-results">
        <div class="results-header" v-if="searched">
          <span class="results-count">
            共找到 <strong>{{ total }}</strong> 条结果
            <template v-if="keyword"> — <em>{{ keyword }}</em></template>
          </span>
          <el-radio-group v-model="sortBy" size="small" @change="handleSearch">
            <el-radio-button value="">默认</el-radio-button>
            <el-radio-button value="rating">评分</el-radio-button>
            <el-radio-button value="pubDate">出版日期</el-radio-button>
          </el-radio-group>
        </div>

        <div v-if="searching" class="loading-state glass-card">
          <el-icon class="is-loading" :size="32"><Loading /></el-icon>
          <p>搜索中...</p>
        </div>

        <div v-else-if="!searched" class="empty-state glass-card">
          <el-icon :size="48"><Search /></el-icon>
          <p>输入关键词开始搜索</p>
        </div>

        <div v-else-if="!books.length" class="empty-state glass-card">
          <el-icon :size="48"><FolderDelete /></el-icon>
          <p>未找到相关图书</p>
        </div>

        <div v-else class="result-list">
          <div
            v-for="book in books"
            :key="book.id"
            class="result-item glass-card"
            @click="goDetail(book.id)"
          >
            <div class="result-cover" :style="{ background: coverGradient(book.id) }">
              <span>{{ book.title?.charAt(0) || '书' }}</span>
            </div>
            <div class="result-info">
              <div class="result-title">{{ book.title }}</div>
              <div class="result-meta">
                <span>{{ book.author }}</span>
                <span class="meta-sep">/</span>
                <span>{{ book.publisher || '未知出版社' }}</span>
              </div>
              <div class="result-meta" v-if="book.isbn">
                <span>ISBN：{{ book.isbn }}</span>
              </div>
              <div class="result-meta" v-if="book.clcCategory">
                <span>分类：{{ book.clcCategory }}</span>
              </div>
              <div class="result-footer">
                <el-rate v-model="book.avgRating" disabled :max="5" :colors="rateColors" size="small" />
                <span :class="['qty-tag', book.availableQty > 0 ? 'avail' : 'unavail']">
                  {{ book.availableQty }}/{{ book.totalQty }} 可借
                </span>
              </div>
            </div>
          </div>

          <div class="pagination-wrap" v-if="total > size">
            <el-pagination
              v-model:current-page="page"
              :page-size="size"
              :total="total"
              layout="prev, pager, next"
              background
              @current-change="onPageChange"
            />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { searchBooks, getCategories } from '@/api/opac'
import { Search, Loading, FolderDelete } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const keyword = ref('')
const categoryId = ref('')
const sortBy = ref('')
const page = ref(1)
const size = ref(12)
const total = ref(0)
const books = ref([])
const categories = ref([])
const searching = ref(false)
const searched = ref(false)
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

const categoryTree = computed(() => {
  const roots = categories.value.filter(c => !c.parentId)
  return roots.map(r => ({
    ...r,
    children: categories.value.filter(c => c.parentId === r.id),
  }))
})

function onCategoryClick(node) {
  categoryId.value = node.id
  handleSearch()
}

function goDetail(id) {
  router.push(`/book/${id}`)
}

function onPageChange(p) {
  page.value = p
  fetchBooks()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

async function handleSearch() {
  page.value = 1
  searched.value = true
  await fetchBooks()
}

async function fetchBooks() {
  searching.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (keyword.value.trim()) params.keyword = keyword.value.trim()
    if (categoryId.value) params.clcCategory = categoryId.value
    if (sortBy.value) params.sort = sortBy.value
    const res = await searchBooks(params)
    if (res.code === 200) {
      books.value = res.data?.records || res.data || []
      total.value = res.data?.total || res.data?.totalElements || 0
    }
  } catch (e) {
  } finally {
    searching.value = false
  }
}

onMounted(async () => {
  try {
    const catRes = await getCategories()
    if (catRes.code === 200) categories.value = catRes.data || []
  } catch (e) {
  }
  if (route.query.q) {
    keyword.value = route.query.q
    await handleSearch()
  }
})
</script>

<style scoped lang="scss">
.search-bar {
  padding: 20px 24px;
  margin-bottom: 24px;
}

.search-input-row {
  display: flex;
  gap: 12px;
}

.search-input {
  flex: 1;
}

.search-category {
  width: 200px;
}

.search-body {
  display: flex;
  gap: 24px;
  align-items: flex-start;
}

.filter-sidebar {
  width: 220px;
  flex-shrink: 0;
  padding: 16px;
}

.filter-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(16, 185, 129, 0.12);
}

.search-results {
  flex: 1;
  min-width: 0;
}

.results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.results-count {
  font-size: 14px;
  color: #6b7280;
  strong { color: #1f2937; }
  em { font-style: normal; color: #10b981; }
}

.result-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.result-item {
  display: flex;
  gap: 20px;
  padding: 18px;
  cursor: pointer;
  transition: transform 0.2s ease;
  &:hover {
    transform: translateX(4px);
  }
}

.result-cover {
  width: 80px;
  height: 110px;
  border-radius: 8px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  font-weight: 700;
  color: rgba(255, 255, 255, 0.85);
}

.result-info {
  flex: 1;
  min-width: 0;
}

.result-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 6px;
}

.result-meta {
  font-size: 13px;
  color: #6b7280;
  margin-bottom: 4px;
}

.meta-sep {
  margin: 0 6px;
  color: #d1d5db;
}

.result-footer {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 8px;
}

.qty-tag {
  font-size: 12px;
  padding: 2px 10px;
  border-radius: 6px;
  &.avail {
    background: rgba(16, 185, 129, 0.1);
    color: #10b981;
  }
  &.unavail {
    background: rgba(239, 68, 68, 0.1);
    color: #ef4444;
  }
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: 32px 0 16px;
}

.loading-state,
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
