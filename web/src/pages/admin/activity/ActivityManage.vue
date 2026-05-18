<template>
  <div class="activity-page">
    <div class="page-header">
      <h2>活动管理</h2>
      <p>图书馆活动的创建与管理</p>
    </div>

    <div class="glass-card search-bar">
      <el-form :inline="true" :model="searchForm" @keyup.enter="handleSearch">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="活动名称" clearable style="width: 220px" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="searchForm.type" placeholder="全部类型" clearable style="width: 150px">
            <el-option v-for="t in activityTypes" :key="t.value" :label="t.label" :value="t.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon> 搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button type="primary" @click="openAddDialog"><el-icon><Plus /></el-icon> 创建活动</el-button>
    </div>

    <div class="glass-card table-wrap">
      <el-table :data="activityList" v-loading="loading" stripe>
        <el-table-column prop="title" label="活动名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ typeLabel(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="160">
          <template #default="{ row }">{{ formatDate(row.startTime, 'YYYY-MM-DD HH:mm') }}</template>
        </el-table-column>
        <el-table-column prop="location" label="地点" width="150" show-overflow-tooltip />
        <el-table-column prop="quota" label="名额" width="80" align="center" />
        <el-table-column prop="signupCount" label="已报名" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="activityStatusTag(row.status)" size="small">{{ activityStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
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
          @current-change="loadActivities"
        />
      </div>
    </div>

    <el-dialog v-model="showDialog" :title="isEdit ? '编辑活动' : '创建活动'" width="600px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="活动名称" prop="title">
          <el-input v-model="form.title" placeholder="输入活动名称" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="活动类型" prop="type">
              <el-select v-model="form.type" placeholder="选择类型" style="width: 100%">
                <el-option v-for="t in activityTypes" :key="t.value" :label="t.label" :value="t.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="活动地点" prop="location">
              <el-input v-model="form.location" placeholder="活动地点" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择开始时间" style="width: 100%" value-format="YYYY-MM-DD HH:mm:ss" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间">
              <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择结束时间" style="width: 100%" value-format="YYYY-MM-DD HH:mm:ss" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="名额限制" prop="quota">
              <el-input-number v-model="form.quota" :min="0" :max="9999" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="活动简介" prop="summary">
          <el-input v-model="form.summary" type="textarea" :rows="3" placeholder="活动简介" />
        </el-form-item>
        <el-form-item label="活动详情">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="详细描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getActivities } from '@/api/activity'
import request from '@/utils/request'
import { formatDate } from '@/utils'
import { Search, Plus } from '@element-plus/icons-vue'

const activityTypes = [
  { value: 'LECTURE', label: '讲座' }, { value: 'WORKSHOP', label: '工作坊' },
  { value: 'EXHIBITION', label: '展览' }, { value: 'READING', label: '读书会' },
  { value: 'OTHER', label: '其他' },
]

const activityList = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(15)
const total = ref(0)
const searchForm = reactive({ keyword: '', type: '' })

const showDialog = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const formRef = ref(null)
const form = reactive({
  id: null, title: '', type: '', location: '',
  startTime: '', endTime: '', quota: 50, summary: '', description: '',
})

const rules = {
  title: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择活动类型', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
}

function typeLabel(val) {
  return activityTypes.find(t => t.value === val)?.label || val
}

function activityStatusTag(status) {
  const map = { DRAFT: 'info', PUBLISHED: 'success', ONGOING: 'warning', ENDED: 'info', CANCELLED: 'danger' }
  return map[status] || 'info'
}

function activityStatusLabel(status) {
  const map = { DRAFT: '草稿', PUBLISHED: '已发布', ONGOING: '进行中', ENDED: '已结束', CANCELLED: '已取消' }
  return map[status] || status
}

function resetForm() {
  form.id = null; form.title = ''; form.type = ''; form.location = ''
  form.startTime = ''; form.endTime = ''; form.quota = 50
  form.summary = ''; form.description = ''
}

function openAddDialog() { isEdit.value = false; resetForm(); showDialog.value = true }

function openEditDialog(row) {
  isEdit.value = true
  Object.assign(form, {
    id: row.id, title: row.title, type: row.type || row.activityType, location: row.location,
    startTime: row.startTime, endTime: row.endTime, quota: row.quota,
    summary: row.summary || '', description: row.description || '',
  })
  showDialog.value = true
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    await request[form.id ? 'put' : 'post']('/activities/admin', { ...form })
    ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
    showDialog.value = false
    loadActivities()
  } catch (e) {} finally { saving.value = false }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除活动「${row.title}」？`, '确认删除', { type: 'warning' })
  await request.delete(`/activities/admin/${row.id}`)
  ElMessage.success('删除成功')
  loadActivities()
}

function handleSearch() { page.value = 1; loadActivities() }

function resetSearch() { searchForm.keyword = ''; searchForm.type = ''; page.value = 1; loadActivities() }

async function loadActivities() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.type) params.type = searchForm.type
    const res = await request.get('/activities/admin', { params })
    const data = res.data || {}
    activityList.value = (data.records || data.list || []).map(item => ({
      ...item,
      type: item.type || item.activityType,
    }))
    total.value = data.total || 0
  } catch (e) {} finally { loading.value = false }
}

onMounted(loadActivities)
</script>

<style scoped lang="scss">
.search-bar {
  display: flex; justify-content: space-between; align-items: flex-start;
  padding: 20px; margin-bottom: 20px; flex-wrap: wrap;
  :deep(.el-form) { flex: 1; }
}
.table-wrap { padding: 0; overflow: hidden; }
.pagination-wrap { display: flex; justify-content: flex-end; padding: 16px 20px; }
</style>
