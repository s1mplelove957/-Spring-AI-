<template>
  <div class="settings-page">
    <div class="page-header">
      <h2>系统设置</h2>
      <p>字典管理、系统配置与权限管理</p>
    </div>

    <el-tabs v-model="activeTab" type="border-card" class="glass-card">
      <el-tab-pane label="字典管理" name="dict">
        <div class="toolbar">
          <span class="toolbar-title">数据字典</span>
          <el-button type="primary" size="small" @click="openDictDialog(null)"><el-icon><Plus /></el-icon> 新增</el-button>
        </div>
        <el-table :data="dictList" stripe v-loading="dictLoading">
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="dictKey" label="字典键" width="180" />
          <el-table-column prop="dictValue" label="字典值" width="180" />
          <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
          <el-table-column label="操作" width="150">
            <template #default="{ row }">
              <el-button size="small" type="primary" link @click="openDictDialog(row)">编辑</el-button>
              <el-button size="small" type="danger" link @click="handleDeleteDict(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="配置管理" name="config">
        <div class="toolbar">
          <span class="toolbar-title">系统配置</span>
        </div>
        <el-table :data="configList" stripe v-loading="configLoading">
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="configKey" label="配置键" width="200" />
          <el-table-column prop="configValue" label="配置值" width="200" show-overflow-tooltip />
          <el-table-column prop="description" label="说明" min-width="200" show-overflow-tooltip />
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button size="small" type="primary" link @click="openConfigDialog(row)">编辑</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="权限管理" name="permission">
        <div class="toolbar">
          <span class="toolbar-title">角色权限矩阵</span>
        </div>
        <el-table :data="permissionMatrix" stripe border v-loading="permLoading">
          <el-table-column prop="resource" label="资源" min-width="160" />
          <el-table-column v-for="r in roles" :key="r" :label="roleLabel(r)" align="center" width="100">
            <template #default="{ row }">
              <el-checkbox v-model="row[r]" @change="(val) => handlePermChange(r, row.resource, val)" />
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="showDictDialog" :title="dictEditTarget ? '编辑字典' : '新增字典'" width="500px">
      <el-form ref="dictFormRef" :model="dictForm" :rules="dictRules" label-width="100px">
        <el-form-item label="字典键" prop="dictKey">
          <el-input v-model="dictForm.dictKey" placeholder="输入字典键" :disabled="!!dictEditTarget" />
        </el-form-item>
        <el-form-item label="字典值" prop="dictValue">
          <el-input v-model="dictForm.dictValue" placeholder="输入字典值" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="dictForm.description" type="textarea" :rows="2" placeholder="描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDictDialog = false">取消</el-button>
        <el-button type="primary" :loading="dictSaving" @click="handleDictSave">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showConfigDialog" title="编辑配置" width="500px">
      <el-form ref="configFormRef" :model="configForm" :rules="configRules" label-width="100px">
        <el-form-item label="配置键">
          <el-input v-model="configForm.configKey" disabled />
        </el-form-item>
        <el-form-item label="配置值" prop="configValue">
          <el-input v-model="configForm.configValue" type="textarea" :rows="3" placeholder="配置值" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="configForm.description" disabled />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showConfigDialog = false">取消</el-button>
        <el-button type="primary" :loading="configSaving" @click="handleConfigSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDicts, addDict, getConfigs, updateConfig } from '@/api/admin'
import request from '@/utils/request'
import { Plus } from '@element-plus/icons-vue'

const activeTab = ref('dict')

const roles = ['ADMIN', 'CATALOGER', 'CIRCULATION', 'READER']
function roleLabel(r) {
  const map = { ADMIN: '管理员', CATALOGER: '编目员', CIRCULATION: '流通员', READER: '读者' }
  return map[r] || r
}

const dictList = ref([])
const dictLoading = ref(false)
const showDictDialog = ref(false)
const dictEditTarget = ref(null)
const dictSaving = ref(false)
const dictFormRef = ref(null)
const dictForm = reactive({ dictKey: '', dictValue: '', description: '' })
const dictRules = {
  dictKey: [{ required: true, message: '请输入字典键', trigger: 'blur' }],
  dictValue: [{ required: true, message: '请输入字典值', trigger: 'blur' }],
}

const configList = ref([])
const configLoading = ref(false)
const showConfigDialog = ref(false)
const configSaving = ref(false)
const configFormRef = ref(null)
const configForm = reactive({ id: null, configKey: '', configValue: '', description: '' })
const configRules = { configValue: [{ required: true, message: '请输入配置值', trigger: 'blur' }] }

const permissionMatrix = ref([])
const permLoading = ref(false)

async function loadDicts() {
  dictLoading.value = true
  try {
    const res = await getDicts()
    dictList.value = res.data || []
  } catch (e) { dictList.value = [] } finally { dictLoading.value = false }
}

function openDictDialog(row) {
  dictEditTarget.value = row
  if (row) {
    dictForm.dictKey = row.dictKey; dictForm.dictValue = row.dictValue
    dictForm.description = row.description || ''
  } else {
    dictForm.dictKey = ''; dictForm.dictValue = ''; dictForm.description = ''
  }
  showDictDialog.value = true
}

async function handleDictSave() {
  const valid = await dictFormRef.value.validate().catch(() => false)
  if (!valid) return
  dictSaving.value = true
  try {
    if (dictEditTarget.value) {
      await request.put('/admin/dicts', { ...dictForm, id: dictEditTarget.value.id })
    } else {
      await addDict({ ...dictForm })
    }
    ElMessage.success(dictEditTarget.value ? '更新成功' : '新增成功')
    showDictDialog.value = false
    loadDicts()
  } catch (e) {} finally { dictSaving.value = false }
}

async function handleDeleteDict(row) {
  await ElMessageBox.confirm(`确定删除字典项「${row.dictKey}」？`, '确认删除', { type: 'warning' })
  await request.delete(`/admin/dicts/${row.id}`)
  ElMessage.success('删除成功')
  loadDicts()
}

async function loadConfigs() {
  configLoading.value = true
  try {
    const res = await getConfigs()
    configList.value = res.data || []
  } catch (e) { configList.value = [] } finally { configLoading.value = false }
}

function openConfigDialog(row) {
  Object.assign(configForm, { id: row.id, configKey: row.configKey, configValue: row.configValue, description: row.description || '' })
  showConfigDialog.value = true
}

async function handleConfigSave() {
  const valid = await configFormRef.value.validate().catch(() => false)
  if (!valid) return
  configSaving.value = true
  try {
    await updateConfig({ id: configForm.id, configValue: configForm.configValue })
    ElMessage.success('配置已更新')
    showConfigDialog.value = false
    loadConfigs()
  } catch (e) {} finally { configSaving.value = false }
}

async function loadPermissions() {
  permLoading.value = true
  try {
    const res = await request.get('/admin/permissions')
    const data = res.data || []
    const resources = [...new Set(data.map(p => p.resource))]
    permissionMatrix.value = resources.map(resource => {
      const row = { resource }
      roles.forEach(r => { row[r] = data.some(p => p.resource === resource && p.role === r && p.enabled) })
      return row
    })
  } catch (e) {
    permissionMatrix.value = []
  } finally { permLoading.value = false }
}

async function handlePermChange(role, resource, enabled) {
  try {
    await request.post('/admin/permissions', { role, resource, enabled })
  } catch (e) {}
}

onMounted(() => { loadDicts(); loadConfigs(); loadPermissions() })
</script>

<style scoped lang="scss">
.toolbar {
  display: flex; justify-content: space-between; align-items: center;
  padding: 0 0 16px;
  .toolbar-title { font-size: 15px; font-weight: 600; color: var(--el-text-color-primary); }
}
</style>
