<template>
  <div class="circulation-page">
    <div class="page-header">
      <h2>借还管理</h2>
      <p>图书借出、归还、续借及预约处理</p>
    </div>

    <el-tabs v-model="activeTab" type="border-card" class="glass-card">
      <el-tab-pane label="借书" name="borrow">
        <div class="operation-panel">
          <div class="op-card glass-card">
            <h4 class="op-title"><el-icon><Reading /></el-icon> 借书操作</h4>
            <el-form label-width="120px" @keyup.enter="handleBorrow">
              <el-form-item label="读者证号/ID">
                <el-input v-model="borrowForm.userId" placeholder="请输入读者ID" clearable />
              </el-form-item>
              <el-form-item label="图书条码/ID">
                <el-input v-model="borrowForm.instanceId" placeholder="请输入图书实例ID" clearable />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="borrowing" @click="handleBorrow">
                  <el-icon><Check /></el-icon> 确认借书
                </el-button>
              </el-form-item>
            </el-form>
            <el-alert v-if="borrowResult" :type="borrowResult.type" :title="borrowResult.msg" show-icon :closable="false" class="result-alert" />
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="还书" name="return">
        <div class="operation-panel">
          <div class="op-card glass-card">
            <h4 class="op-title"><el-icon><Refresh /></el-icon> 还书操作</h4>
            <el-form label-width="120px" @keyup.enter="handleReturn">
              <el-form-item label="图书条码/ID">
                <el-input v-model="returnForm.instanceId" placeholder="请输入图书实例ID" clearable />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="returning" @click="handleReturn">
                  <el-icon><Check /></el-icon> 确认还书
                </el-button>
              </el-form-item>
            </el-form>
            <el-alert v-if="returnResult" :type="returnResult.type" :title="returnResult.msg" show-icon :closable="false" class="result-alert" />
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="续借" name="renew">
        <div class="operation-panel">
          <div class="op-card glass-card">
            <h4 class="op-title"><el-icon><Timer /></el-icon> 续借操作</h4>
            <el-form label-width="120px" @keyup.enter="handleRenew">
              <el-form-item label="借阅记录ID">
                <el-input v-model="renewForm.recordId" placeholder="请输入借阅记录ID" clearable />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="renewing" @click="handleRenew">
                  <el-icon><Check /></el-icon> 确认续借
                </el-button>
              </el-form-item>
            </el-form>
            <el-alert v-if="renewResult" :type="renewResult.type" :title="renewResult.msg" show-icon :closable="false" class="result-alert" />
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="预约处理" name="reserve">
        <div class="reserve-section">
          <el-empty v-if="!pendingReservations.length" description="暂无待处理的预约" :image-size="80" />
          <el-table v-else :data="pendingReservations" stripe>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="userId" label="读者ID" width="100" />
            <el-table-column prop="userName" label="读者姓名" width="120" />
            <el-table-column prop="bookTitle" label="图书" min-width="160" show-overflow-tooltip />
            <el-table-column prop="createdAt" label="预约时间" width="170">
              <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="180">
              <template #default="{ row }">
                <el-button size="small" type="success" @click="handleFulfill(row)">确认借出</el-button>
                <el-button size="small" type="danger" @click="handleCancelReserve(row)">取消</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>
    </el-tabs>

    <div class="glass-card records-wrap">
      <h3 class="section-title">最近借阅记录</h3>
      <el-table :data="records" v-loading="recordsLoading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="userId" label="读者ID" width="100" />
        <el-table-column prop="userName" label="读者" width="120" />
        <el-table-column prop="bookTitle" label="图书" min-width="160" show-overflow-tooltip />
        <el-table-column prop="borrowTime" label="借书日期" width="120">
          <template #default="{ row }">{{ formatDate(row.borrowTime || row.borrowDate) }}</template>
        </el-table-column>
        <el-table-column prop="dueTime" label="应还日期" width="120">
          <template #default="{ row }">{{ formatDate(row.dueTime || row.dueDate) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)" size="small">{{ statusMap[row.status] || row.status }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { borrowBook, returnBook, renewBook, getRecords, getPendingReservations, fulfillReservation, cancelReservation } from '@/api/circulation'
import { formatDate } from '@/utils'
import { Reading, Refresh, Timer, Check } from '@element-plus/icons-vue'

const activeTab = ref('borrow')

const borrowForm = reactive({ userId: '', instanceId: '' })
const borrowResult = ref(null)
const borrowing = ref(false)

const returnForm = reactive({ instanceId: '' })
const returnResult = ref(null)
const returning = ref(false)

const renewForm = reactive({ recordId: '' })
const renewResult = ref(null)
const renewing = ref(false)

const pendingReservations = ref([])
const records = ref([])
const recordsLoading = ref(false)

const statusMap = { BORROWED: '借出', RETURNED: '已还', OVERDUE: '逾期', RENEWED: '续借' }
const getStatusTag = (s) => ({ BORROWED: 'warning', RETURNED: 'success', OVERDUE: 'danger', RENEWED: 'info' })[s] || 'info'

async function handleBorrow() {
  if (!borrowForm.userId || !borrowForm.instanceId) {
    ElMessage.warning('请填写完整信息')
    return
  }
  borrowing.value = true; borrowResult.value = null
  try {
    await borrowBook({ userId: borrowForm.userId, instanceId: borrowForm.instanceId })
    borrowResult.value = { type: 'success', msg: '借书成功' }
    borrowForm.userId = ''; borrowForm.instanceId = ''
    loadRecords()
  } catch (e) {
    borrowResult.value = { type: 'error', msg: e.message || '借书失败' }
  } finally { borrowing.value = false }
}

async function handleReturn() {
  if (!returnForm.instanceId) { ElMessage.warning('请输入图书条码'); return }
  returning.value = true; returnResult.value = null
  try {
    const res = await returnBook(returnForm.instanceId)
    const fine = res.data?.fine
    returnResult.value = { type: 'success', msg: fine ? `还书成功，逾期罚款: ¥${fine}` : '还书成功' }
    returnForm.instanceId = ''
    loadRecords()
  } catch (e) {
    returnResult.value = { type: 'error', msg: e.message || '还书失败' }
  } finally { returning.value = false }
}

async function handleRenew() {
  if (!renewForm.recordId) { ElMessage.warning('请输入借阅记录ID'); return }
  renewing.value = true; renewResult.value = null
  try {
    await renewBook(renewForm.recordId)
    renewResult.value = { type: 'success', msg: '续借成功' }
    renewForm.recordId = ''
    loadRecords()
  } catch (e) {
    renewResult.value = { type: 'error', msg: e.message || '续借失败' }
  } finally { renewing.value = false }
}

async function handleFulfill(row) {
  try {
    await fulfillReservation(row.id)
    ElMessage.success('已确认借出')
    loadReservations()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

async function handleCancelReserve(row) {
  await ElMessageBox.confirm('确定取消该预约？', '确认', { type: 'warning' })
  try {
    await cancelReservation(row.id)
    ElMessage.success('已取消')
    loadReservations()
  } catch (e) {
    ElMessage.error(e.message || '取消失败')
  }
}

async function loadReservations() {
  try {
    const res = await getPendingReservations()
    pendingReservations.value = res.data || []
  } catch (e) { 
    pendingReservations.value = [] 
    ElMessage.error(e.message || '加载预约列表失败')
  }
}

async function loadRecords() {
  recordsLoading.value = true
  try {
    const res = await getRecords()
    records.value = (res.data || []).slice(0, 20)
  } catch (e) { records.value = [] } finally { recordsLoading.value = false }
}

onMounted(() => { loadRecords(); loadReservations() })
</script>

<style scoped lang="scss">
.operation-panel {
  min-height: 260px;
}
.op-card {
  padding: 24px; max-width: 520px;
}
.op-title {
  font-size: 16px; font-weight: 600; color: var(--el-text-color-primary);
  margin-bottom: 20px; display: flex; align-items: center; gap: 8px;
}
.result-alert { margin-top: 16px; }
.records-wrap {
  margin-top: 24px; padding: 0; overflow: hidden;
  .section-title { padding: 20px 20px 0; }
  :deep(.el-table) { border: none; }
}
.reserve-section { min-height: 200px; }
</style>
