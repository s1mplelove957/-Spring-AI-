<template>
  <div class="page-container space-booking">
    <div class="page-header">
      <h2>空间预约</h2>
      <p>选择阅览室、日期与座位，预约你的专属学习空间</p>
    </div>

    <div class="glass-card booking-controls">
      <div class="control-row">
        <div class="control-item">
          <label class="control-label">选择阅览室</label>
          <el-select
            v-model="selectedRoomId"
            placeholder="请选择阅览室"
            :loading="loading.rooms"
            @change="handleRoomChange"
            style="width: 220px"
          >
            <el-option
              v-for="r in rooms"
              :key="r.id"
              :label="r.name"
              :value="r.id"
            >
              <span>{{ r.name }}</span>
              <span class="room-option-meta">{{ r.floor }}F · {{ r.capacity }}座</span>
            </el-option>
          </el-select>
        </div>
        <div class="control-item">
          <label class="control-label">选择日期</label>
          <el-date-picker
            v-model="selectedDate"
            type="date"
            placeholder="选择日期"
            :disabled-date="disablePastDates"
            value-format="YYYY-MM-DD"
            style="width: 180px"
            @change="fetchSeats"
          />
        </div>
        <div class="control-item">
          <label class="control-label">选择时段</label>
          <el-select
            v-model="selectedTimeSlot"
            placeholder="选择时段"
            style="width: 200px"
            @change="fetchSeats"
          >
            <el-option
              v-for="slot in timeSlots"
              :key="slot.value"
              :label="slot.label"
              :value="slot.value"
            />
          </el-select>
        </div>
        <div class="control-item control-action">
          <el-button type="primary" size="large" @click="fetchSeats" :loading="loading.seats">
            查询座位
          </el-button>
        </div>
      </div>
    </div>

    <div v-if="selectedRoomId && selectedDate && selectedTimeSlot" class="glass-card seats-section">
      <div class="seats-header">
        <h3 class="section-title">{{ currentRoomName }} · {{ selectedDate }} {{ timeSlotLabel }}</h3>
        <div class="seats-legend">
          <span class="legend-item"><span class="legend-dot available" /> 可选</span>
          <span class="legend-item"><span class="legend-dot selected" /> 已选</span>
          <span class="legend-item"><span class="legend-dot occupied" /> 已占用</span>
          <span class="legend-item"><span class="legend-dot maintenance" /> 维护中</span>
        </div>
      </div>

      <div v-if="loading.seats" class="loading-wrap">
        <el-skeleton :rows="4" animated />
      </div>
      <div v-else-if="seats.length === 0" class="empty-wrap">
        <el-empty description="该时段暂无可用座位" />
      </div>
      <div v-else class="seats-grid">
        <div
          v-for="seat in seats"
          :key="seat.id"
          class="seat-card"
          :class="{
            available: seat.status === 'AVAILABLE',
            selected: selectedSeatId === seat.id,
            occupied: seat.status === 'OCCUPIED',
            maintenance: seat.status === 'MAINTENANCE',
            'no-gap': seat.status !== 'AVAILABLE',
          }"
          @click="handleSelectSeat(seat)"
        >
          <div class="seat-number">{{ seat.label || seat.seatNumber || seat.seatNo || seat.id }}</div>
          <div class="seat-status">{{ seatStatusLabel(seat.status) }}</div>
        </div>
      </div>

      <div v-if="selectedSeatId" class="book-action">
        <el-button
          type="primary"
          size="large"
          :loading="booking"
          @click="handleBook"
        >
          立即预约 ({{ seatLabel }})
        </el-button>
      </div>
    </div>

    <div class="glass-card my-bookings-section">
      <h3 class="section-title">我的预约</h3>
      <template v-if="loading.myBookings">
        <el-skeleton :rows="3" animated />
      </template>
      <template v-else-if="myBookings.length === 0">
        <el-empty description="暂无预约记录" />
      </template>
      <el-table v-else :data="myBookings" stripe>
        <el-table-column prop="roomName" label="阅览室" width="140" />
        <el-table-column prop="seatLabel" label="座位" width="100" />
        <el-table-column prop="bookingDate" label="日期" width="120" />
        <el-table-column prop="timeSlot" label="时段" width="120" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'BOOKED' || row.status === 'ACTIVE' ? 'success' : 'info'" size="small" effect="plain">
              {{ row.status === 'BOOKED' || row.status === 'ACTIVE' ? '有效' : '已取消' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'BOOKED' || row.status === 'ACTIVE'"
              type="danger"
              size="small"
              text
              :loading="cancellingId === row.id"
              @click="handleCancel(row)"
            >
              取消
            </el-button>
            <span v-else class="cancelled-text">已取消</span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRooms, getSeats, bookSeat, cancelBooking, getMyBookings } from '@/api/space'
import { useAuth } from '@/composables/useAuth'
import { formatDate } from '@/utils'

const { requireAuth } = useAuth()

const rooms = ref([])
const selectedRoomId = ref('')
const selectedDate = ref('')
const selectedTimeSlot = ref('')
const seats = ref([])
const selectedSeatId = ref(null)
const myBookings = ref([])
const booking = ref(false)
const cancellingId = ref(null)

const loading = reactive({
  rooms: false,
  seats: false,
  myBookings: false,
})

const timeSlots = [
  { value: 'MORNING', label: '上午 (08:00-12:00)' },
  { value: 'AFTERNOON', label: '下午 (12:00-18:00)' },
  { value: 'EVENING', label: '晚上 (18:00-22:00)' },
  { value: 'FULLDAY', label: '全天 (08:00-22:00)' },
]

const currentRoomName = computed(() => {
  const r = rooms.value.find(r => r.id === selectedRoomId.value)
  return r?.name || ''
})

const timeSlotLabel = computed(() => {
  const s = timeSlots.find(s => s.value === selectedTimeSlot.value)
  return s?.label || ''
})

const seatLabel = computed(() => {
  if (!selectedSeatId.value) return ''
  const s = seats.value.find(s => s.id === selectedSeatId.value)
  return s?.label || s?.seatNumber || s?.seatNo || selectedSeatId.value
})

function seatStatusLabel(status) {
  const map = { AVAILABLE: '可选', OCCUPIED: '已占用', MAINTENANCE: '维护中', BOOKED: '已预约' }
  return map[status] || status
}

function disablePastDates(time) {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return time.getTime() < today.getTime()
}

async function fetchRooms() {
  loading.rooms = true
  try {
    const res = await getRooms()
    if (res.code === 200) {
      rooms.value = (res.data || []).map(room => (
        typeof room === 'string'
          ? { id: room, name: room }
          : { ...room, id: room.id || room.name, name: room.name || room.roomName || room.id }
      ))
      if (rooms.value.length > 0 && !selectedRoomId.value) {
        selectedRoomId.value = rooms.value[0].id
        fetchSeats()
      }
    }
  } catch (e) {
    console.error('获取阅览室失败', e)
  } finally {
    loading.rooms = false
  }
}

async function fetchSeats() {
  if (!selectedRoomId.value || !selectedDate.value || !selectedTimeSlot.value) return
  loading.seats = true
  selectedSeatId.value = null
  try {
    const res = await getSeats({
      roomName: currentRoomName.value,
      date: selectedDate.value,
      timeSlot: selectedTimeSlot.value,
    })
    if (res.code === 200) {
      seats.value = res.data || []
    }
  } catch (e) {
    console.error('获取座位失败', e)
  } finally {
    loading.seats = false
  }
}

async function fetchMyBookings() {
  loading.myBookings = true
  try {
    const res = await getMyBookings()
    if (res.code === 200) {
      myBookings.value = res.data || []
    }
  } catch (e) {
    console.error('获取我的预约失败', e)
  } finally {
    loading.myBookings = false
  }
}

function handleRoomChange() {
  if (selectedDate.value && selectedTimeSlot.value) {
    fetchSeats()
  }
}

function handleSelectSeat(seat) {
  if (seat.status !== 'AVAILABLE') return
  selectedSeatId.value = selectedSeatId.value === seat.id ? null : seat.id
}

async function handleBook() {
  if (!requireAuth()) return
  if (!selectedSeatId.value) {
    ElMessage.warning('请先选择一个座位')
    return
  }
  booking.value = true
  try {
    const res = await bookSeat({
      seatId: selectedSeatId.value,
      bookingDate: selectedDate.value,
      timeSlot: selectedTimeSlot.value,
    })
    if (res.code === 200) {
      ElMessage.success('预约成功')
      selectedSeatId.value = null
      await fetchSeats()
      await fetchMyBookings()
    }
  } catch (e) {
    console.error('预约失败', e)
  } finally {
    booking.value = false
  }
}

async function handleCancel(row) {
  try {
    await ElMessageBox.confirm('确定取消该预约吗？', '取消确认', { type: 'warning' })
    cancellingId.value = row.id
    const res = await cancelBooking(row.id)
    if (res.code === 200) {
      ElMessage.success('已取消预约')
      await fetchMyBookings()
      if (selectedRoomId.value && selectedDate.value && selectedTimeSlot.value) {
        await fetchSeats()
      }
    }
  } catch (e) {
    if (e !== 'cancel') console.error('取消预约失败', e)
  } finally {
    cancellingId.value = null
  }
}

onMounted(() => {
  const today = new Date()
  selectedDate.value = formatDate(today)
  fetchRooms()
  fetchMyBookings()
})
</script>

<style scoped lang="scss">
.space-booking {
  max-width: 1100px;
}

.booking-controls {
  padding: 24px;
  margin-bottom: 24px;
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 16px;
}

.control-row {
  display: flex;
  align-items: flex-end;
  gap: 20px;
  flex-wrap: wrap;
}

.control-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.control-label {
  font-size: 13px;
  font-weight: 500;
  color: #6b7280;
}

.control-action {
  padding-top: 22px;
}

.room-option-meta {
  float: right;
  margin-left: 16px;
  font-size: 12px;
  color: #9ca3af;
}

.seats-section {
  padding: 24px;
  margin-bottom: 24px;
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 16px;
}

.seats-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 12px;
}

.seats-legend {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #6b7280;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.legend-dot {
  width: 12px;
  height: 12px;
  border-radius: 4px;

  &.available { background: #10b981; }
  &.selected { background: #3b82f6; }
  &.occupied { background: #d1d5db; }
  &.maintenance { background: #f59e0b; }
}

.seats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(90px, 1fr));
  gap: 12px;
}

.seat-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 16px 8px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.25s ease;
  border: 2px solid transparent;
  user-select: none;

  &.available {
    background: rgba(16, 185, 129, 0.08);
    border-color: rgba(16, 185, 129, 0.2);
    color: #10b981;

    &:hover {
      background: rgba(16, 185, 129, 0.15);
      border-color: #10b981;
      transform: translateY(-2px);
    }
  }

  &.selected {
    background: #10b981;
    border-color: #10b981;
    color: #fff;
    box-shadow: 0 4px 16px rgba(16, 185, 129, 0.3);
    transform: translateY(-2px);

    .seat-status {
      color: rgba(255, 255, 255, 0.8);
    }
  }

  &.occupied {
    background: #f3f4f6;
    border-color: transparent;
    color: #d1d5db;
    cursor: not-allowed;
  }

  &.maintenance {
    background: rgba(245, 158, 11, 0.08);
    border-color: rgba(245, 158, 11, 0.2);
    color: #f59e0b;
    cursor: not-allowed;
  }

  &.no-gap {
    cursor: not-allowed;
  }
}

.seat-number {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 4px;
}

.seat-status {
  font-size: 11px;
  color: inherit;
  opacity: 0.7;
}

.book-action {
  margin-top: 24px;
  text-align: center;
}

.my-bookings-section {
  padding: 24px;
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 16px;
}

.loading-wrap, .empty-wrap {
  padding: 40px 0;
}

.cancelled-text {
  font-size: 12px;
  color: #9ca3af;
}
</style>
