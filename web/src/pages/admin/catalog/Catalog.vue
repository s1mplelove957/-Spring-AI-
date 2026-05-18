<template>
  <div class="catalog-page">
    <div class="page-header">
      <h2>采编管理</h2>
      <p>图书书目编目与馆藏管理</p>
    </div>

    <div class="glass-card search-bar">
      <el-form :inline="true" :model="searchForm" @keyup.enter="handleSearch">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="书名/作者/ISBN" clearable style="width: 220px" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="searchForm.category" placeholder="全部分类" clearable style="width: 160px">
            <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon> 搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      <div class="search-actions">
        <el-button type="primary" @click="openAddDialog"><el-icon><Plus /></el-icon> 新增图书</el-button>
        <el-button @click="showImportDialog = true"><el-icon><Upload /></el-icon> 批量导入</el-button>
      </div>
    </div>

    <div class="glass-card table-wrap">
      <el-table :data="bookList" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="isbn" label="ISBN" width="150" />
        <el-table-column prop="title" label="书名" min-width="180" show-overflow-tooltip />
        <el-table-column prop="author" label="作者" width="140" show-overflow-tooltip />
        <el-table-column prop="publisher" label="出版社" width="160" show-overflow-tooltip />
        <el-table-column prop="clcCategory" label="分类" width="100" />
        <el-table-column label="馆藏" width="120" align="center">
          <template #default="{ row }">
            <span class="qty-total">{{ row.totalQty }}</span>
            <span class="qty-divider">/</span>
            <span class="qty-avail">{{ row.availableQty }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'info'" size="small">
              {{ row.status === 'ACTIVE' ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="openEditDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="page"
          :page-size="size"
          :total="total"
          layout="total, prev, pager, next, jumper"
          @current-change="loadBooks"
        />
      </div>
    </div>

    <el-dialog v-model="showDialog" :title="isEdit ? '编辑图书' : '新增图书'" width="600px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="ISBN" prop="isbn">
              <el-input v-model="form.isbn" placeholder="13位ISBN" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="书名" prop="title">
              <el-input v-model="form.title" placeholder="书名" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="作者" prop="author">
              <el-input v-model="form.author" placeholder="作者" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出版社" prop="publisher">
              <el-input v-model="form.publisher" placeholder="出版社" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="分类" prop="clcCategory">
              <el-select v-model="form.clcCategory" placeholder="选择分类" style="width: 100%">
                <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="馆藏数量" prop="totalQty">
              <el-input-number v-model="form.totalQty" :min="1" :max="999" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="标签">
          <el-select v-model="form.tags" multiple filterable allow-create default-first-option style="width: 100%" placeholder="输入标签后回车">
            <el-option v-for="t in defaultTags" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="简介" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="图书简介" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showImportDialog" title="批量导入" width="500px">
      <el-upload drag :action="uploadUrl" :headers="uploadHeaders" :on-success="handleImportSuccess" :on-error="handleImportError" accept=".xlsx,.csv">
        <el-icon size="48" color="#10b981"><UploadFilled /></el-icon>
        <div class="el-upload__text">将Excel文件拖拽到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip">支持 .xlsx / .csv 格式，模板请参考<a @click="downloadTemplate">导入模板</a></div>
        </template>
      </el-upload>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getBooks, manageBook, deleteBook } from '@/api/admin'
import request from '@/utils/request'
import { Search, Plus, Upload, UploadFilled } from '@element-plus/icons-vue'

const categories = ['文学', '科技', '历史', '哲学', '艺术', '教育', '经济', '医学', '语言', '其他']
const defaultTags = ['经典', '畅销', '推荐', '必读', '入门', '进阶', '专业', '科普', '小说', '传记', '人文', '社科', '自然科学', '计算机', '编程', '管理', '心理学']

const bookList = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(15)
const total = ref(0)
const searchForm = reactive({ keyword: '', category: '' })

const showDialog = ref(false)
const showImportDialog = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const formRef = ref(null)
const form = reactive({
  id: null, isbn: '', title: '', author: '', publisher: '',
  clcCategory: '', tags: [], description: '', totalQty: 1,
})

const rules = {
  isbn: [{ required: true, message: '请输入ISBN', trigger: 'blur' }],
  title: [{ required: true, message: '请输入书名', trigger: 'blur' }],
  author: [{ required: true, message: '请输入作者', trigger: 'blur' }],
  publisher: [{ required: true, message: '请输入出版社', trigger: 'blur' }],
}

const uploadUrl = '/api/admin/books/import'
const uploadHeaders = { Authorization: `Bearer ${localStorage.getItem('token')}` }

function resetForm() {
  form.id = null; form.isbn = ''; form.title = ''; form.author = ''
  form.publisher = ''; form.clcCategory = ''; form.tags = []
  form.description = ''; form.totalQty = 1
}

function openAddDialog() {
  isEdit.value = false; resetForm(); showDialog.value = true
}

function openEditDialog(row) {
  isEdit.value = true
  Object.assign(form, {
    id: row.id, isbn: row.isbn, title: row.title, author: row.author,
    publisher: row.publisher, clcCategory: row.clcCategory,
    tags: row.tags || [], description: row.description || '', totalQty: row.totalQty,
  })
  showDialog.value = true
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    const bookData = { ...form }
    if (Array.isArray(bookData.tags)) {
      bookData.tags = bookData.tags.join(',')
    }
    await manageBook(bookData)
    ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
    showDialog.value = false
    loadBooks()
  } catch (e) { } finally { saving.value = false }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除图书《${row.title}》？`, '确认删除', { type: 'warning' })
  await deleteBook(row.id)
  ElMessage.success('删除成功')
  loadBooks()
}

async function handleSearch() {
  page.value = 1
  loadBooks()
}

function resetSearch() {
  searchForm.keyword = ''; searchForm.category = ''
  page.value = 1; loadBooks()
}

async function loadBooks() {
  loading.value = true
  try {
    const res = await getBooks({ page: page.value, size: size.value, ...searchForm })
    const data = res.data || {}
    bookList.value = data.records || data.list || []
    total.value = data.total || 0
  } catch (e) { } finally { loading.value = false }
}

function handleImportSuccess() {
  ElMessage.success('导入成功')
  showImportDialog.value = false
  loadBooks()
}

function handleImportError() {
  ElMessage.error('导入失败，请检查文件格式')
}

function downloadTemplate() {
  window.open('/api/admin/books/import-template', '_blank')
}

onMounted(loadBooks)
</script>

<style scoped lang="scss">
.search-bar {
  display: flex; justify-content: space-between; align-items: flex-start;
  padding: 20px; margin-bottom: 20px; flex-wrap: wrap;
  :deep(.el-form) { flex: 1; }
}
.search-actions { display: flex; gap: 10px; }
.table-wrap { padding: 0; overflow: hidden; }
.pagination-wrap {
  display: flex; justify-content: flex-end; padding: 16px 20px;
}
.qty-total { font-weight: 600; color: var(--el-text-color-primary); }
.qty-divider { margin: 0 4px; color: #d1d5db; }
.qty-avail { color: #10b981; font-weight: 600; }
</style>
