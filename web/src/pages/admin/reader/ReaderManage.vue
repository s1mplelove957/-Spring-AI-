<template>
  <div class="reader-page">
    <div class="page-header">
      <h2>读者管理</h2>
      <p>管理图书馆注册用户信息</p>
    </div>

    <div class="glass-card search-bar">
      <el-form :inline="true" :model="searchForm" @keyup.enter="handleSearch">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="用户名/姓名/手机号" clearable style="width: 260px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon> 搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-row :gutter="20">
      <el-col :span="18">
        <div class="glass-card table-wrap">
          <el-table :data="readerList" v-loading="loading" stripe @row-click="selectReader">
            <el-table-column prop="username" label="用户名" width="130" />
            <el-table-column prop="realName" label="姓名" width="120" />
            <el-table-column prop="phone" label="手机号" width="140" />
            <el-table-column prop="role" label="角色" width="100">
              <template #default="{ row }">
                <el-tag :type="row.role === 'ADMIN' ? 'danger' : row.role === 'CATALOGER' ? 'warning' : 'success'" size="small">
                  {{ roleMap[row.role] || row.role }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="creditScore" label="信用分" width="90" align="center">
              <template #default="{ row }">
                <span class="credit-score" :class="{ low: row.creditScore < 60, mid: row.creditScore >= 60 && row.creditScore < 80 }">
                  {{ row.creditScore ?? 100 }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.status === 'ACTIVE' ? 'success' : row.status === 'BANNED' ? 'danger' : 'info'" size="small">
                  {{ statusMap[row.status] || row.status }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button size="small" type="primary" link @click.stop="openCreditDialog(row)">调整信用</el-button>
                <el-button size="small" type="warning" link @click.stop="toggleStatus(row)">
                  {{ row.status === 'ACTIVE' ? '禁用' : '启用' }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-wrap">
            <el-pagination
              v-model:current-page="page"
              :page-size="size"
              :total="total"
              layout="total, prev, pager, next, jumper"
              @current-change="loadReaders"
            />
          </div>
        </div>
      </el-col>

      <el-col :span="6">
        <div class="glass-card history-card">
          <h4 class="op-title"><el-icon><Document /></el-icon> 借阅历史</h4>
          <div v-if="selectedReader">
            <p class="reader-info">{{ selectedReader.realName || selectedReader.username }}</p>
            <div class="history-list" v-if="borrowHistory.length">
              <div class="history-item" v-for="h in borrowHistory" :key="h.id">
                <span class="h-book">{{ h.bookTitle }}</span>
                <span class="h-date">{{ formatDate(h.borrowDate) }}</span>
                <el-tag :type="h.status === 'RETURNED' ? 'success' : 'warning'" size="small">
                  {{ h.status === 'RETURNED' ? '已还' : '在借' }}
                </el-tag>
              </div>
            </div>
            <el-empty v-else description="暂无借阅记录" :image-size="60" />
          </div>
          <p v-else class="hint-text">点击表格行查看借阅历史</p>
        </div>
      </el-col>
    </el-row>

    <el-dialog v-model="showCreditDialog" title="调整信用分" width="400px">
      <el-form label-width="100px">
        <el-form-item label="当前分数">
          <span class="credit-score" :class="{ low: creditTarget?.creditScore < 60 }">{{ creditTarget?.creditScore ?? 100 }}</span>
        </el-form-item>
        <el-form-item label="调整分数">
          <el-input-number v-model="creditDelta" :min="-50" :max="50" />
        </el-form-item>
        <el-form-item label="调整原因">
          <el-input v-model="creditReason" type="textarea" :rows="2" placeholder="输入调整原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreditDialog = false">取消</el-button>
        <el-button type="primary" :loading="creditSaving" @click="handleCreditSave">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getReaders, updateReaderCredit } from '@/api/admin'
import request from '@/utils/request'
import { formatDate } from '@/utils'
import { Search, Document } from '@element-plus/icons-vue'

const roleMap = { ADMIN: '管理员', CATALOGER: '编目员', CIRCULATION: '流通员', READER: '读者' }
const statusMap = { ACTIVE: '正常', INACTIVE: '未激活', BANNED: '禁用' }

const readerList = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(15)
const total = ref(0)
const searchForm = reactive({ keyword: '' })

const selectedReader = ref(null)
const borrowHistory = ref([])

const showCreditDialog = ref(false)
const creditTarget = ref(null)
const creditDelta = ref(0)
const creditReason = ref('')
const creditSaving = ref(false)

function handleSearch() { page.value = 1; loadReaders() }
function resetSearch() { searchForm.keyword = ''; page.value = 1; loadReaders() }

async function loadReaders() {
  loading.value = true
  try {
    const res = await getReaders({ page: page.value, size: size.value, keyword: searchForm.keyword })
    const data = res.data || {}
    readerList.value = data.records || data.list || []
    total.value = data.total || 0
  } catch (e) {} finally { loading.value = false }
}

async function selectReader(row) {
  selectedReader.value = row
  try {
    const res = await request.get(`/reader/borrow-history?userId=${row.id}`)
    borrowHistory.value = res.data || []
  } catch (e) { borrowHistory.value = [] }
}

function openCreditDialog(row) {
  creditTarget.value = row
  creditDelta.value = 0
  creditReason.value = ''
  showCreditDialog.value = true
}

async function handleCreditSave() {
  if (!creditDelta.value) { ElMessage.warning('请输入调整分数'); return }
  creditSaving.value = true
  try {
    const newScore = (creditTarget.value.creditScore || 100) + creditDelta.value
    await updateReaderCredit(creditTarget.value.id, newScore)
    ElMessage.success('信用分已更新')
    showCreditDialog.value = false
    loadReaders()
  } catch (e) {} finally { creditSaving.value = false }
}

async function toggleStatus(row) {
  const action = row.status === 'ACTIVE' ? '禁用' : '启用'
  await ElMessageBox.confirm(`确定${action}用户「${row.realName || row.username}」？`, '确认', { type: 'warning' })
  await request.put(`/admin/readers/${row.id}/status`, { status: row.status === 'ACTIVE' ? 'BANNED' : 'ACTIVE' })
  ElMessage.success(`${action}成功`)
  loadReaders()
}

onMounted(loadReaders)
</script>

<style scoped lang="scss">
.search-bar { padding: 20px; margin-bottom: 20px; }
.table-wrap { padding: 0; overflow: hidden; }
.pagination-wrap { display: flex; justify-content: flex-end; padding: 16px 20px; }
.credit-score {
  font-weight: 700; font-size: 15px; color: #10b981;
  &.mid { color: #f59e0b; }
  &.low { color: #ef4444; }
}
.history-card {
  padding: 20px; min-height: 400px;
  .op-title { font-size: 16px; font-weight: 600; margin-bottom: 16px; display: flex; align-items: center; gap: 8px; }
}
.reader-info { font-size: 14px; font-weight: 500; color: var(--el-text-color-primary); margin-bottom: 16px; }
.history-list { display: flex; flex-direction: column; gap: 10px; }
.history-item {
  display: flex; align-items: center; gap: 8px; font-size: 13px;
  .h-book { flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
  .h-date { color: var(--el-text-color-secondary); font-size: 12px; flex-shrink: 0; }
}
.hint-text { color: var(--el-text-color-secondary); font-size: 13px; text-align: center; padding: 40px 0; }
</style>
