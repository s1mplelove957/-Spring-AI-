<template>
  <div class="review-page">
    <div class="page-header">
      <h2>内容审核</h2>
      <p>管理用户书评内容审核</p>
    </div>

    <el-tabs v-model="activeTab" type="border-card" class="glass-card" @tab-change="loadReviews">
      <el-tab-pane label="待审核" name="PENDING">
        <el-table :data="reviewList" v-loading="loading" stripe @expand-change="expandRow" :expand-row-keys="expandedRows" row-key="id">
          <el-table-column type="expand">
            <template #default="{ row }">
              <div class="expanded-content">
                <p class="full-review">{{ row.content }}</p>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="bookTitle" label="图书" min-width="160" show-overflow-tooltip />
          <el-table-column prop="userName" label="用户" width="120" />
          <el-table-column prop="rating" label="评分" width="80" align="center">
            <template #default="{ row }">
              <el-rate v-model="row.rating" disabled :max="5" size="small" />
            </template>
          </el-table-column>
          <el-table-column prop="content" label="内容" min-width="240" show-overflow-tooltip>
            <template #default="{ row }">{{ truncate(row.content, 60) }}</template>
          </el-table-column>
          <el-table-column prop="createdAt" label="时间" width="160">
            <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button size="small" type="success" @click="handleApprove(row)">
                <el-icon><Check /></el-icon> 通过
              </el-button>
              <el-button size="small" type="danger" @click="handleReject(row)">
                <el-icon><Close /></el-icon> 驳回
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="已通过" name="APPROVED">
        <el-table :data="reviewList" v-loading="loading" stripe @expand-change="expandRow" :expand-row-keys="expandedRows" row-key="id">
          <el-table-column type="expand">
            <template #default="{ row }">
              <div class="expanded-content">
                <p class="full-review">{{ row.content }}</p>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="bookTitle" label="图书" min-width="160" show-overflow-tooltip />
          <el-table-column prop="userName" label="用户" width="120" />
          <el-table-column prop="rating" label="评分" width="80" align="center">
            <template #default="{ row }">
              <el-rate v-model="row.rating" disabled :max="5" size="small" />
            </template>
          </el-table-column>
          <el-table-column prop="content" label="内容" min-width="240" show-overflow-tooltip>
            <template #default="{ row }">{{ truncate(row.content, 60) }}</template>
          </el-table-column>
          <el-table-column prop="createdAt" label="时间" width="160">
            <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column prop="reviewedAt" label="审核时间" width="160">
            <template #default="{ row }">{{ formatDate(row.reviewedAt) }}</template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="已驳回" name="REJECTED">
        <el-table :data="reviewList" v-loading="loading" stripe @expand-change="expandRow" :expand-row-keys="expandedRows" row-key="id">
          <el-table-column type="expand">
            <template #default="{ row }">
              <div class="expanded-content">
                <p class="full-review">{{ row.content }}</p>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="bookTitle" label="图书" min-width="160" show-overflow-tooltip />
          <el-table-column prop="userName" label="用户" width="120" />
          <el-table-column prop="rating" label="评分" width="80" align="center">
            <template #default="{ row }">
              <el-rate v-model="row.rating" disabled :max="5" size="small" />
            </template>
          </el-table-column>
          <el-table-column prop="content" label="内容" min-width="240" show-overflow-tooltip>
            <template #default="{ row }">{{ truncate(row.content, 60) }}</template>
          </el-table-column>
          <el-table-column prop="createdAt" label="时间" width="160">
            <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getReviews, approveReview, rejectReview } from '@/api/admin'
import { formatDate, truncate } from '@/utils'
import { Check, Close } from '@element-plus/icons-vue'

const activeTab = ref('PENDING')
const reviewList = ref([])
const loading = ref(false)
const expandedRows = ref([])

function expandRow(row, expanded) {
  if (expanded) expandedRows.value = [row.id]
  else expandedRows.value = []
}

async function loadReviews() {
  loading.value = true
  try {
    const res = await getReviews({ status: activeTab.value })
    reviewList.value = res.data?.list || []
  } catch (e) { reviewList.value = [] } finally { loading.value = false }
}

async function handleApprove(row) {
  try {
    await approveReview(row.id)
    ElMessage.success('已通过')
    loadReviews()
  } catch (e) {}
}

async function handleReject(row) {
  await ElMessageBox.confirm('确定驳回该评论？', '确认', { type: 'warning' })
  try {
    await rejectReview(row.id)
    ElMessage.success('已驳回')
    loadReviews()
  } catch (e) {}
}

onMounted(loadReviews)
</script>

<style scoped lang="scss">
.expanded-content {
  padding: 16px 40px;
  .full-review {
    font-size: 14px; line-height: 1.8;
    color: var(--el-text-color-regular);
  }
}
</style>
