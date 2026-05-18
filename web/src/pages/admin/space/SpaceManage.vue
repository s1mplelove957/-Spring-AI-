<template>
  <div class="space-page">
    <div class="page-header">
      <h2>空间管理</h2>
      <p>阅览室座位管理与预约记录</p>
    </div>

    <el-tabs v-model="activeTab" type="border-card" class="glass-card">
      <el-tab-pane label="座位管理" name="seats">
        <div class="toolbar">
          <el-form :inline="true">
            <el-form-item label="阅览室">
              <el-select v-model="roomFilter" placeholder="全部" clearable style="width: 180px" @change="loadSeats">
                <el-option v-for="r in rooms" :key="r.id" :label="r.name" :value="r.id" />
              </el-select>
            </el-form-item>
          </el-form>
          <div class="toolbar-actions">
            <el-button type="primary" @click="openAddRoomDialog"><el-icon><Plus /></el-icon> 新增阅览室</el-button>
            <el-button type="primary" @click="openAddSeatDialog"><el-icon><Plus /></el-icon> 新增座位</el-button>
          </div>
        </div>
        <el-table :data="seatList" v-loading="seatsLoading" stripe>
          <el-table-column prop="roomName" label="阅览室" width="150" />
          <el-table-column prop="seatNo" label="座位编号" width="120" />
          <el-table-column prop="floor" label="楼层" width="80" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 'AVAILABLE' ? 'success' : row.status === 'OCCUPIED' ? 'warning' : 'info'" size="small">
                {{ seatStatusMap[row.status] || row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150">
            <template #default="{ row }">
              <el-button size="small" type="primary" link @click="openEditSeatDialog(row)">编辑</el-button>
              <el-button size="small" type="danger" link @click="handleDeleteSeat(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="预约记录" name="bookings">
        <el-table :data="bookingList" v-loading="bookingsLoading" stripe>
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="userName" label="用户" width="120" />
          <el-table-column prop="roomName" label="阅览室" width="140" />
          <el-table-column prop="seatNo" label="座位号" width="100" />
          <el-table-column prop="date" label="日期" width="120">
            <template #default="{ row }">{{ formatDate(row.date) }}</template>
          </el-table-column>
          <el-table-column prop="timeSlot" label="时段" width="140" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 'CONFIRMED' ? 'success' : row.status === 'CANCELLED' ? 'info' : 'warning'" size="small">
                {{ bookingStatusMap[row.status] || row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button v-if="row.status === 'PENDING' || row.status === 'CONFIRMED'" size="small" type="danger" link @click="handleCancelBooking(row)">取消</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="showRoomDialog" :title="isEditRoom ? '编辑阅览室' : '新增阅览室'" width="500px">
      <el-form ref="roomFormRef" :model="roomForm" :rules="roomRules" label-width="100px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="roomForm.name" placeholder="阅览室名称" />
        </el-form-item>
        <el-form-item label="楼层" prop="floor">
          <el-input-number v-model="roomForm.floor" :min="1" :max="20" style="width: 100%" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="roomForm.description" type="textarea" :rows="2" placeholder="阅览室描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRoomDialog = false">取消</el-button>
        <el-button type="primary" :loading="roomSaving" @click="handleRoomSave">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showSeatDialog" :title="isEditSeat ? '编辑座位' : '新增座位'" width="500px">
      <el-form ref="seatFormRef" :model="seatForm" :rules="seatRules" label-width="100px">
        <el-form-item label="所属阅览室" prop="roomId">
          <el-select v-model="seatForm.roomId" placeholder="选择阅览室" style="width: 100%">
            <el-option v-for="r in rooms" :key="r.id" :label="r.name" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="座位编号" prop="seatNo">
          <el-input v-model="seatForm.seatNo" placeholder="如 A-01" />
        </el-form-item>
        <el-form-item label="楼层" prop="floor">
          <el-input-number v-model="seatForm.floor" :min="1" :max="20" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showSeatDialog = false">取消</el-button>
        <el-button type="primary" :loading="seatSaving" @click="handleSeatSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRooms, getSeats } from '@/api/space'
import request from '@/utils/request'
import { formatDate } from '@/utils'
import { Plus } from '@element-plus/icons-vue'

const seatStatusMap = { AVAILABLE: '空闲', OCCUPIED: '占用', MAINTAINING: '维护' }
const bookingStatusMap = { PENDING: '待确认', CONFIRMED: '已确认', CANCELLED: '已取消', COMPLETED: '已完成' }

const activeTab = ref('seats')

const rooms = ref([])
const roomFilter = ref(null)

const seatList = ref([])
const seatsLoading = ref(false)

const bookingList = ref([])
const bookingsLoading = ref(false)

const showRoomDialog = ref(false)
const showSeatDialog = ref(false)
const isEditRoom = ref(false)
const isEditSeat = ref(false)
const roomSaving = ref(false)
const seatSaving = ref(false)
const roomFormRef = ref(null)
const seatFormRef = ref(null)

const roomForm = reactive({ id: null, name: '', floor: 1, description: '' })
const seatForm = reactive({ id: null, roomId: null, seatNo: '', floor: 1 })

const roomRules = { name: [{ required: true, message: '请输入名称', trigger: 'blur' }] }
const seatRules = {
  roomId: [{ required: true, message: '请选择阅览室', trigger: 'change' }],
  seatNo: [{ required: true, message: '请输入座位编号', trigger: 'blur' }],
}

async function loadRooms() {
  try {
    const res = await request.get('/space/admin/rooms')
    rooms.value = res.data || []
  } catch (e) { rooms.value = [] }
}

async function loadSeats() {
  seatsLoading.value = true
  try {
    const params = {}
    if (roomFilter.value) params.roomId = roomFilter.value
    const res = await request.get('/space/admin/seats', { params })
    seatList.value = res.data || []
  } catch (e) { seatList.value = [] } finally { seatsLoading.value = false }
}

async function loadBookings() {
  bookingsLoading.value = true
  try {
    const res = await request.get('/space/admin/bookings')
    bookingList.value = res.data || []
  } catch (e) { bookingList.value = [] } finally { bookingsLoading.value = false }
}

function openAddRoomDialog() {
  isEditRoom.value = false
  roomForm.id = null; roomForm.name = ''; roomForm.floor = 1; roomForm.description = ''
  showRoomDialog.value = true
}

function openEditSeatDialog(row) {
  isEditSeat.value = true
  Object.assign(seatForm, { id: row.id, roomId: row.roomId, seatNo: row.seatNo, floor: row.floor })
  showSeatDialog.value = true
}

function openAddSeatDialog() {
  isEditSeat.value = false
  seatForm.id = null; seatForm.roomId = null; seatForm.seatNo = ''; seatForm.floor = 1
  showSeatDialog.value = true
}

async function handleRoomSave() {
  const valid = await roomFormRef.value.validate().catch(() => false)
  if (!valid) return
  roomSaving.value = true
  try {
    await request.post('/space/admin/rooms', null, { params: { name: roomForm.name, floor: roomForm.floor, description: roomForm.description } })
    ElMessage.success('新增成功')
    showRoomDialog.value = false
    loadRooms()
  } catch (e) {} finally { roomSaving.value = false }
}

async function handleSeatSave() {
  const valid = await seatFormRef.value.validate().catch(() => false)
  if (!valid) return
  seatSaving.value = true
  try {
    await request[seatForm.id ? 'put' : 'post']('/space/admin/seats', { ...seatForm })
    ElMessage.success(seatForm.id ? '更新成功' : '新增成功')
    showSeatDialog.value = false
    loadSeats()
  } catch (e) {} finally { seatSaving.value = false }
}

async function handleDeleteSeat(row) {
  await ElMessageBox.confirm(`确定删除座位「${row.seatNo}」？`, '确认删除', { type: 'warning' })
  await request.delete(`/space/admin/seats/${row.id}`)
  ElMessage.success('删除成功')
  loadSeats()
}

async function handleCancelBooking(row) {
  await ElMessageBox.confirm('确定取消该预约？', '确认', { type: 'warning' })
  await request.post(`/space/cancel/${row.id}`)
  ElMessage.success('已取消')
  loadBookings()
}

onMounted(() => { loadRooms(); loadSeats(); loadBookings() })
</script>

<style scoped lang="scss">
.toolbar {
  display: flex; justify-content: space-between; align-items: center;
  padding: 0 0 16px; flex-wrap: wrap; gap: 12px;
}
.toolbar-actions { display: flex; gap: 10px; }
</style>
