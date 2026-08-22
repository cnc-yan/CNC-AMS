<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getManagerList, getActiveManager, setManager, deleteManager } from '@/api/manager'
import { getDormitoryList } from '@/api/dormitory'
import { getEmployeeList } from '@/api/employee'
import { useAuthStore } from '@/store/auth'

const authStore = useAuthStore()

const searchForm = reactive({ dormitoryId: null, status: null })

const tableData = ref([])
const loading = ref(false)

const dialogVisible = ref(false)
const dialogAction = ref('SET')
const dialogTitle = ref('')
const formRef = ref(null)
const submitLoading = ref(false)

const dormitoryOptions = ref([])
const employeeOptions = ref([])

const form = reactive({
  id: null,
  dormitoryId: null,
  employeeId: null,
  startDate: '',
  endDate: '',
  action: 'SET',
  version: 0,
  updateBy: '',
})

const actionOptions = [
  { value: 'SET', label: '新規設定' },
  { value: 'CHANGE', label: '変更' },
  { value: 'RELEASE', label: '解除' },
]

const rules = {
  dormitoryId: [{ required: true, message: '寮を選択してください', trigger: 'change' }],
  employeeId: [{ required: true, message: '社員を選択してください', trigger: 'change' }],
  startDate: [{ required: true, message: '開始日を入力してください', trigger: 'blur' }],
}

async function fetchDormitoryOptions() {
  try {
    const res = await getDormitoryList({ pageSize: 999 })
    if (res && res.success) {
      dormitoryOptions.value = (res.body?.list || []).map(d => ({
        value: d.id,
        label: `${d.dormName} (${d.region})`,
      }))
    }
  } catch (err) { /* ignore */ }
}

async function fetchEmployeeOptions() {
  try {
    const res = await getEmployeeList({ pageSize: 999 })
    if (res && res.success) {
      employeeOptions.value = (res.body?.list || []).map(e => ({
        value: e.id,
        label: `${e.empNo} - ${e.empName}`,
      }))
    }
  } catch (err) { /* ignore */ }
}

async function fetchList() {
  loading.value = true
  try {
    const params = {}
    if (searchForm.dormitoryId) params.dormitoryId = searchForm.dormitoryId
    if (searchForm.status !== null && searchForm.status !== '') params.status = searchForm.status
    const res = await getManagerList(params)
    if (res && res.success) {
      tableData.value = res.body || []
    } else ElMessage.error(res?.message || '検索に失敗しました')
  } catch (err) { ElMessage.error(err?.response?.data?.message || err?.message || 'リクエスト失敗') }
  finally { loading.value = false }
}

function handleSearch() { fetchList() }
function handleReset() { searchForm.dormitoryId = null; searchForm.status = null; fetchList() }

function openDialog(action, row) {
  dialogAction.value = action
  resetForm()
  form.updateBy = authStore.userid || authStore.username || 'system'

  if (action === 'SET') {
    dialogTitle.value = ' 新規設定'
    form.action = 'SET'
  } else if (action === 'CHANGE') {
    dialogTitle.value = '責任者 変更'
    form.action = 'CHANGE'
    if (row) {
      form.id = row.id
      form.dormitoryId = row.dormitoryId
      form.version = row.version || 0
    }
  } else if (action === 'RELEASE') {
    dialogTitle.value = '責任者 解除'
    form.action = 'RELEASE'
    if (row) {
      form.id = row.id
      form.dormitoryId = row.dormitoryId
      form.employeeId = row.employeeId
      form.version = row.version || 0
    }
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const payload = {
        dormitoryId: form.dormitoryId,
        employeeId: form.employeeId || undefined,
        startDate: form.startDate || undefined,
        endDate: form.endDate || undefined,
        action: form.action,
        updateBy: form.updateBy,
      }
      if (form.id) payload.id = form.id
      if (form.version !== undefined) payload.version = form.version

      const res = await setManager(payload)
      if (res && res.success) {
        ElMessage.success('処理しました')
        dialogVisible.value = false
        fetchList()
      } else {
        ElMessage.error(res?.message || '処理に失敗しました')
      }
    } catch (err) { ElMessage.error(err?.response?.data?.message || err?.message || '保存に失敗しました') }
    finally { submitLoading.value = false }
  })
}

function handleRelease(row) {
  ElMessageBox.confirm(
    `寮「${row.dormName}」の責任者「${row.empName}」を解除してもよろしいですか？`,
    '解除確認',
    { type: 'warning', confirmButtonText: '解除', cancelButtonText: 'キャンセル' },
  ).then(async () => {
    try {
      const res = await setManager({
        id: row.id,
        action: 'RELEASE',
        version: row.version,
        updateBy: authStore.userid || authStore.username || 'system',
      })
      if (res && res.success) { ElMessage.success('解除しました'); fetchList() }
      else ElMessage.error(res?.message || '解除に失敗しました')
    } catch (err) { ElMessage.error(err?.response?.data?.message || err?.message || 'リクエスト失敗') }
  }).catch(() => {})
}

function handleDelete(row) {
  ElMessageBox.confirm(
    `寮「${row.dormName}」の責任者「${row.empName}」（歴任）のレコードを削除してもよろしいですか？`,
    '削除確認',
    { type: 'warning', confirmButtonText: '削除', cancelButtonText: 'キャンセル' },
  ).then(async () => {
    try {
      const res = await deleteManager(row.id)
      if (res && res.success) { ElMessage.success('削除しました'); fetchList() }
      else ElMessage.error(res?.message || '削除に失敗しました')
    } catch (err) { ElMessage.error(err?.response?.data?.message || err?.message || 'リクエスト失敗') }
  }).catch(() => {})
}

function resetForm() {
  form.id = null
  form.dormitoryId = null
  form.employeeId = null
  form.startDate = ''
  form.endDate = ''
  form.action = 'SET'
  form.version = 0
  if (formRef.value) formRef.value.resetFields()
}

onMounted(() => {
  fetchList()
  fetchDormitoryOptions()
  fetchEmployeeOptions()
})
</script>

<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="header-bar">
          <span class="header-title">責任者設定</span>
          <div class="header-actions">
            <el-button type="primary" @click="openDialog('SET', null)">新規設定</el-button>
          </div>
        </div>
      </template>

      <div class="search-area">
        <el-form :model="searchForm" inline>
          <el-form-item label="寮">
            <el-select v-model="searchForm.dormitoryId" placeholder="すべて" clearable style="width: 220px" @change="handleSearch">
              <el-option v-for="d in dormitoryOptions" :key="d.value" :value="d.value" :label="d.label" />
            </el-select>
          </el-form-item>
          <el-form-item label="状態">
            <el-select v-model="searchForm.status" placeholder="すべて" clearable style="width: 120px" @change="handleSearch">
              <el-option :value="1" label="有効" />
              <el-option :value="0" label="無効" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">検索</el-button>
            <el-button @click="handleReset">リセット</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="tableData" border v-loading="loading" style="width: 100%">
        <el-table-column label="寮名" min-width="160" prop="dormName" />
        <el-table-column label="責任者氏名" min-width="150" prop="empName" />
        <el-table-column label="状態" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '現任' : '歴任' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="社員番号" width="120" prop="empNo" />
        <el-table-column label="開始日" width="110" prop="startDate" />
        <el-table-column label="終了日" width="110" prop="endDate">
          <template #default="{ row }">{{ row.endDate || '－' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 1" type="primary" link size="small" @click="openDialog('CHANGE', row)">変更</el-button>
            <el-button v-if="row.status === 1" type="danger" link size="small" @click="handleRelease(row)">解除</el-button>
            <el-button v-if="row.status === 0" type="danger" link size="small" @click="handleDelete(row)">削除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px" :close-on-click-modal="false" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" status-icon>
        <el-form-item label="操作種別">
          <el-tag>{{ actionOptions.find(a => a.value === dialogAction)?.label }}</el-tag>
        </el-form-item>
        <el-form-item label="寮" prop="dormitoryId">
          <el-select v-model="form.dormitoryId" placeholder="寮を選択" style="width: 100%"
            :disabled="dialogAction === 'CHANGE' || dialogAction === 'RELEASE'">
            <el-option v-for="d in dormitoryOptions" :key="d.value" :value="d.value" :label="d.label" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="dialogAction !== 'RELEASE'" label="社員" prop="employeeId">
          <el-select v-model="form.employeeId" placeholder="社員を選択" style="width: 100%"
            :disabled="dialogAction === 'RELEASE'"
            filterable>
            <el-option v-for="e in employeeOptions" :key="e.value" :value="e.value" :label="e.label" />
          </el-select>
        </el-form-item>
        <el-form-item label="開始日" prop="startDate">
          <el-date-picker v-model="form.startDate" type="date" placeholder="開始日を選択"
            value-format="YYYY-MM-DD" style="width: 100%"
            :disabled="dialogAction === 'RELEASE'" />
        </el-form-item>
        <el-form-item v-if="dialogAction === 'RELEASE'" label="終了日">
          <el-date-picker v-model="form.endDate" type="date" placeholder="解除日を選択（今日）"
            value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-container { max-width: 1200px; }
.header-bar { display: flex; justify-content: space-between; align-items: center; }
.header-title { font-size: 16px; font-weight: bold; }
.header-actions { display: flex; gap: 8px; }
.search-area { margin-bottom: 16px; }
</style>
