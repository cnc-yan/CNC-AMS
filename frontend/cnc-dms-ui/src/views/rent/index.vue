<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { calculateRent, getRentList, deleteRent } from '@/api/rent'
import { useAuthStore } from '@/store/auth'

const authStore = useAuthStore()

const searchForm = reactive({
  billingMonth: '',
})

const tableData = ref([])
const tableLoading = ref(false)
const calculateLoading = ref(false)

const totalAmount = ref(0)
const summaryData = ref({ totalCount: 0, successCount: 0, errorCount: 0 })

const dialogVisible = ref(false)
const calculateResult = ref(null)

function getDefaultMonth() {
  const now = new Date()
  const y = now.getFullYear()
  const m = String(now.getMonth() + 1).padStart(2, '0')
  return `${y}-${m}`
}

async function fetchList() {
  if (!searchForm.billingMonth) {
    ElMessage.warning('対象年月を選択してください')
    return
  }
  tableLoading.value = true
  try {
    const res = await getRentList(searchForm.billingMonth)
    if (res && res.success) {
      const body = res.body || {}
      tableData.value = body.items || []
      totalAmount.value = body.totalAmount || 0
      summaryData.value = {
        totalCount: body.totalCount || 0,
        successCount: body.successCount || 0,
        errorCount: body.errorCount || 0,
      }
    } else ElMessage.error(res?.message || '検索に失敗しました')
  } catch (err) { ElMessage.error(err?.response?.data?.message || err?.message || 'リクエスト失敗') }
  finally { tableLoading.value = false }
}

async function handleCalculate() {
  if (!searchForm.billingMonth) {
    ElMessage.warning('対象年月を選択してください')
    return
  }
  calculateLoading.value = true
  try {
    const res = await calculateRent({
      billingMonth: searchForm.billingMonth,
      updateBy: authStore.userid || authStore.username || 'system',
    })
    if (res && res.success) {
      const body = res.body || {}
      calculateResult.value = body
      dialogVisible.value = true
      ElMessage.success('寮費計算が完了しました')
      fetchList()
    } else {
      ElMessage.error(res?.message || '計算に失敗しました')
    }
  } catch (err) { ElMessage.error(err?.response?.data?.message || err?.message || 'リクエスト失敗') }
  finally { calculateLoading.value = false }
}

function handleMonthChange() {
  if (searchForm.billingMonth) fetchList()
}

function handleDelete(row) {
  ElMessageBox.confirm(
    `${row.empName || 'ID:' + row.billingId} の請求データを削除してもよろしいですか？`,
    '削除確認',
    { type: 'warning', confirmButtonText: '削除', cancelButtonText: 'キャンセル' },
  ).then(async () => {
    try {
      const res = await deleteRent(row.billingId)
      if (res && res.success) { ElMessage.success('削除しました'); fetchList() }
      else ElMessage.error(res?.message || '削除に失敗しました')
    } catch (err) { ElMessage.error(err?.response?.data?.message || err?.message || 'リクエスト失敗') }
  }).catch(() => {})
}

const statusMap = { 0: '未計算', 1: '計算済', 2: '確認済', 3: '確定' }
const statusTypeMap = { 0: 'info', 1: 'success', 2: 'warning', 3: '' }

onMounted(() => {
  searchForm.billingMonth = getDefaultMonth()
  fetchList()
})
</script>

<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="header-bar">
          <span class="header-title">寮費一覧</span>
          <div class="header-actions">
            <el-button type="primary" :loading="calculateLoading" @click="handleCalculate">
              寮費計算
            </el-button>
          </div>
        </div>
      </template>

      <div class="search-area">
        <el-form :model="searchForm" inline>
          <el-form-item label="対象年月">
            <el-date-picker
              v-model="searchForm.billingMonth"
              type="month"
              placeholder="年月を選択"
              value-format="YYYY-MM"
              style="width: 160px"
              @change="handleMonthChange"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="fetchList">検索</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="tableData" border v-loading="tableLoading" style="width: 100%">
        <el-table-column label="氏名" min-width="130" prop="empName" />
        <el-table-column label="社員番号" width="120" prop="empNo" />
        <el-table-column label="寮名" min-width="140" prop="dormName" />
        <el-table-column label="部屋番号" width="100" prop="roomNumber" />
        <el-table-column label="対象日数" width="90" prop="daysCount" align="center" />
        <el-table-column label="日額" width="100" prop="dailyRate" align="right">
          <template #default="{ row }">{{ row.dailyRate ? Number(row.dailyRate).toLocaleString() : '0' }}</template>
        </el-table-column>
        <el-table-column label="金額" min-width="120" prop="amount" align="right">
          <template #default="{ row }">{{ row.amount ? Number(row.amount).toLocaleString() : '0' }}</template>
        </el-table-column>
        <el-table-column label="状態" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTypeMap[row.status] || 'info'" size="small">
              {{ statusMap[row.status] || row.status || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="メッセージ" min-width="160" prop="message" show-overflow-tooltip />
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <el-button type="danger" link size="small" @click="handleDelete(row)">削除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="summary-area">
        <span>合計金額: <strong>{{ totalAmount ? Number(totalAmount).toLocaleString() : '0' }}</strong> 円</span>
        <span class="summary-sep">|</span>
        <span>対象: {{ summaryData.totalCount }} 件</span>
        <span>成功: {{ summaryData.successCount }} 件</span>
        <span v-if="summaryData.errorCount > 0" class="error-text">エラー: {{ summaryData.errorCount }} 件</span>
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" title="寮費計算結果" width="600px">
      <template v-if="calculateResult">
        <el-alert
          :title="`計算完了: 成功 ${calculateResult.successCount} 件 / エラー ${calculateResult.errorCount} 件`"
          :type="calculateResult.errorCount > 0 ? 'warning' : 'success'"
          show-icon style="margin-bottom: 16px" />
        <div class="result-summary">
          <p>対象年月: <strong>{{ calculateResult.billingMonth }}</strong></p>
          <p>合計金額: <strong>{{ calculateResult.totalAmount ? Number(calculateResult.totalAmount).toLocaleString() : '0' }} 円</strong></p>
        </div>
        <el-table :data="calculateResult.items || []" border max-height="400" size="small">
          <el-table-column label="氏名" width="120" prop="empName" />
          <el-table-column label="部屋" width="80" prop="roomNumber" />
          <el-table-column label="日数" width="60" prop="daysCount" align="center" />
          <el-table-column label="金額" width="100" prop="amount" align="right">
            <template #default="{ row }">{{ row.amount ? Number(row.amount).toLocaleString() : '0' }}</template>
          </el-table-column>
          <el-table-column label="状態" width="80" prop="status" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === 'エラー' ? 'danger' : 'success'" size="small">{{ row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="メッセージ" min-width="120" prop="message" show-overflow-tooltip />
        </el-table>
      </template>
      <template #footer>
        <el-button type="primary" @click="dialogVisible = false">閉じる</el-button>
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
.summary-area { margin-top: 16px; padding: 12px 16px; background: #f5f7fa; border-radius: 4px; font-size: 14px; }
.summary-sep { margin: 0 12px; color: #dcdfe6; }
.error-text { color: #f56c6c; }
.result-summary { margin-bottom: 16px; padding: 12px; background: #f5f7fa; border-radius: 4px; }
.result-summary p { margin: 4px 0; }
</style>
