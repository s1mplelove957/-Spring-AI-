<template>
  <div class="knowledge-page">
    <div class="page-header">
      <h2>AI知识库管理</h2>
      <p>管理AI问答知识库文档</p>
    </div>

    <div class="glass-card search-bar">
      <el-form :inline="true" :model="searchForm" @keyup.enter="handleSearch">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="文档名称" clearable style="width: 220px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon> 搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button type="primary" @click="openUploadDialog"><el-icon><Plus /></el-icon> 上传文档</el-button>
    </div>

    <div class="glass-card table-wrap">
      <el-table :data="docList" v-loading="loading" stripe>
        <el-table-column prop="name" label="文档名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ typeMap[row.type] || row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="chunkCount" label="分块数" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="['ACTIVE', 'COMPLETED'].includes(row.status) ? 'success' : row.status === 'PROCESSING' ? 'warning' : 'info'" size="small">
              {{ statusMap[row.status] || row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="160">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="handlePreview(row)">预览</el-button>
            <el-button size="small" type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="showUploadDialog" title="上传知识文档" width="550px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="文档名称" prop="name">
          <el-input v-model="form.name" placeholder="输入文档名称" maxlength="100" />
        </el-form-item>
        <el-form-item label="文档类型" prop="type">
          <el-select v-model="form.type" placeholder="选择类型" style="width: 100%">
            <el-option label="常见问题" value="FAQ" />
            <el-option label="规章制度" value="RULE" />
            <el-option label="操作指南" value="GUIDE" />
            <el-option label="知识百科" value="ENCYCLOPEDIA" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="文档内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="8" placeholder="输入文档内容，支持Markdown格式" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showUploadDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showPreviewDialog" title="文档预览" width="600px">
      <div class="preview-content" v-if="previewDoc">
        <h3 class="preview-title">{{ previewDoc.name }}</h3>
        <p class="preview-meta">类型：{{ typeMap[previewDoc.type] || previewDoc.type }} | 分块数：{{ previewDoc.chunkCount || 0 }}</p>
        <div class="preview-body">{{ previewDoc.content || '无内容' }}</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getKnowledgeList, manageKnowledge, deleteKnowledge } from '@/api/admin'
import { formatDate } from '@/utils'
import { Search, Plus } from '@element-plus/icons-vue'

const typeMap = { FAQ: '常见问题', RULE: '规章制度', GUIDE: '操作指南', ENCYCLOPEDIA: '知识百科', OTHER: '其他' }
const statusMap = { ACTIVE: '已启用', COMPLETED: '已完成', PROCESSING: '处理中', DISABLED: '已禁用', FAILED: '处理失败' }

const docList = ref([])
const loading = ref(false)
const searchForm = reactive({ keyword: '' })

const showUploadDialog = ref(false)
const showPreviewDialog = ref(false)
const saving = ref(false)
const formRef = ref(null)
const previewDoc = ref(null)
const form = reactive({ name: '', type: '', content: '' })

const rules = {
  name: [{ required: true, message: '请输入文档名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择文档类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入文档内容', trigger: 'blur' }],
}

async function loadDocs() {
  loading.value = true
  try {
    const res = await getKnowledgeList()
    let data = res.data?.records || res.data?.list || []
    data = data.map(d => ({
      ...d,
      name: d.name || d.docName,
      type: d.type || d.docType,
      createdAt: d.createdAt || d.createTime,
    }))
    if (searchForm.keyword) {
      data = data.filter(d => d.name?.includes(searchForm.keyword))
    }
    docList.value = data
  } catch (e) { docList.value = [] } finally { loading.value = false }
}

function openUploadDialog() {
  form.name = ''; form.type = ''; form.content = ''
  showUploadDialog.value = true
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    await manageKnowledge({
      docName: form.name,
      docType: form.type,
      content: form.content,
    })
    ElMessage.success('上传成功')
    showUploadDialog.value = false
    loadDocs()
  } catch (e) {} finally { saving.value = false }
}

function handlePreview(row) {
  previewDoc.value = row
  showPreviewDialog.value = true
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除文档「${row.name}」？`, '确认删除', { type: 'warning' })
  await deleteKnowledge(row.id)
  ElMessage.success('删除成功')
  loadDocs()
}

function handleSearch() { loadDocs() }
function resetSearch() { searchForm.keyword = ''; loadDocs() }

onMounted(loadDocs)
</script>

<style scoped lang="scss">
.search-bar {
  display: flex; justify-content: space-between; align-items: flex-start;
  padding: 20px; margin-bottom: 20px; flex-wrap: wrap;
  :deep(.el-form) { flex: 1; }
}
.table-wrap { padding: 0; overflow: hidden; }

.preview-content {
  .preview-title { font-size: 18px; font-weight: 600; margin-bottom: 8px; }
  .preview-meta { font-size: 13px; color: var(--el-text-color-secondary); margin-bottom: 20px; }
  .preview-body {
    font-size: 14px; line-height: 1.8; color: var(--el-text-color-regular);
    white-space: pre-wrap;
  }
}
</style>
