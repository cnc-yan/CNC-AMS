<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { exportCsv } from '@/api/export'
import { getDormitoryList } from '@/api/dormitory'

const searchForm = reactive({
  exportType: 'RESIDENT',
  billingMonth: '',
  dormitoryId: null,
})

const dormitoryOptions = ref([])
const exporting = ref(false)
const previewVisible = ref(false)
const previewData = ref([])
const previewHeaders = ref([])
const previewFileName = ref('')

const exportTypeOptions = [
  { value: 'RESIDENT', label: '入退寮履歴', desc: '入退寮履歴データをCSV出力します' },
  { value: 'BILLING', label: '寮費', desc: '指定した年月の寮費データをCSV出力します' },
  { value: 'VACANCY', label: '空室一覧', desc: '現在の空室情報をCSV出力します' },
]

function getDefaultMonth() {
  const now = new Date()
  const y = now.getFullYear()
  const m = String(now.getMonth() + 1).padStart(2, '0')
  return `${y}-${m}`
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

async function handleExport() {
  if (!searchForm.exportType) {
    ElMessage.warning('出力種別を選択してください')
    return
  }
  exporting.value = true
  try {
    const params = { exportType: searchForm.exportType }
    if (searchForm.billingMonth) params.billingMonth = searchForm.billingMonth
    if (searchForm.dormitoryId) params.dormitoryId = searchForm.dormitoryId

    const res = await exportCsv(params)
    if (res && res.success) {
      const body = res.body || {}
      const headers = body.headers || []
      const rows = body.rows || []
      const fileName = body.fileName || 'export.csv'

      // CSV文字列を生成
      const csvContent = [
        headers.join(','),
        ...rows.map(row => row.map(cell => {
          if (cell == null) return ''
          const str = String(cell)
          // カンマやダブルクォートを含む場合はエスケープ
          if (str.includes(',') || str.includes('"') || str.includes('\n')) {
            return `"${str.replace(/"/g, '""')}"`
          }
          return str
        }).join(','))
      ].join('\n')

      // BOM付きUTF-8でダウンロード（Excel互換）
      const bom = '\uFEFF'
      const blob = new Blob([bom + csvContent], { type: 'text/csv;charset=utf-8;' })
      const url = URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = fileName
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      URL.revokeObjectURL(url)

      ElMessage.success(`${body.totalCount} 件のデータをCSV出力しました`)
    } else {
      ElMessage.error(res?.message || 'CSV出力に失敗しました')
    }
  } catch (err) { ElMessage.error(err?.response?.data?.message || err?.message || 'リクエスト失敗') }
  finally { exporting.value = false }
}

async function handlePreview() {
  if (!searchForm.exportType) {
    ElMessage.warning('出力種別を選択してください')
    return
  }
  try {
    const params = { exportType: searchForm.exportType }
    if (searchForm.billingMonth) params.billingMonth = searchForm.billingMonth
    if (searchForm.dormitoryId) params.dormitoryId = searchForm.dormitoryId

    const res = await exportCsv(params)
    if (res && res.success) {
      const body = res.body || {}
      previewHeaders.value = body.headers || []
      previewData.value = (body.rows || []).slice(0, 20) // 先頭20件のみ表示
      previewFileName.value = body.fileName || 'export.csv'
      previewVisible.value = true
    } else {
      ElMessage.error(res?.message || 'プレビュー取得に失敗しました')
    }
  } catch (err) { ElMessage.error(err?.response?.data?.message || err?.message || 'リクエスト失敗') }
}

fetchDormitoryOptions()
</script>

<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="header-bar">
          <span class="header-title">CSV出力</span>
        </div>
      </template>

      <div class="main-content">
        <el-form label-width="120px" class="export-form">
          <el-form-item label="出力種別" required>
            <el-radio-group v-model="searchForm.exportType">
              <el-radio-button v-for="opt in exportTypeOptions" :key="opt.value" :value="opt.value">
                {{ opt.label }}
              </el-radio-button>
            </el-radio-group>
            <p class="form-desc">{{ exportTypeOptions.find(o => o.value === searchForm.exportType)?.desc }}</p>
          </el-form-item>

          <el-form-item v-if="searchForm.exportType === 'BILLING'" label="対象年月">
            <el-date-picker
              v-model="searchForm.billingMonth"
              type="month"
              placeholder="年月を選択"
              value-format="YYYY-MM"
              style="width: 160px"
            />
          </el-form-item>

          <el-form-item v-if="searchForm.exportType !== 'BILLING'" label="寮（絞り込み）">
            <el-select v-model="searchForm.dormitoryId" placeholder="すべての寮" clearable style="width: 280px">
              <el-option v-for="d in dormitoryOptions" :key="d.value" :value="d.value" :label="d.label" />
            </el-select>
          </el-form-item>

          <el-form-item>
            <el-button type="primary" :loading="exporting" @click="handleExport" size="large">
              <el-icon style="margin-right: 4px"><Download /></el-icon>
              CSV出力
            </el-button>
            <el-button @click="handlePreview" size="large">
              プレビュー
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>

    <el-dialog v-model="previewVisible" title="CSVプレビュー" width="900px" top="5vh">
      <template #header>
        <div class="preview-header">
          <span>CSVプレビュー - {{ previewFileName }}</span>
          <span class="preview-note">（最大20件表示）</span>
        </div>
      </template>
      <el-table :data="previewData" border max-height="500" size="small" style="width: 100%">
        <el-table-column
          v-for="(header, idx) in previewHeaders"
          :key="idx"
          :label="header"
          :prop="idx.toString()"
          min-width="120"
          show-overflow-tooltip
        >
          <template #default="{ row }">{{ row[idx] }}</template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button type="primary" :loading="exporting" @click="handleExport">
          <el-icon style="margin-right: 4px"><Download /></el-icon>
          CSV出力
        </el-button>
        <el-button @click="previewVisible = false">閉じる</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-container { max-width: 900px; }
.header-bar { display: flex; justify-content: space-between; align-items: center; }
.header-title { font-size: 16px; font-weight: bold; }
.main-content { padding: 20px 0; }
.export-form { max-width: 600px; }
.form-desc { margin: 6px 0 0; font-size: 13px; color: #909399; }
.preview-header { display: flex; align-items: center; gap: 8px; }
.preview-note { font-size: 12px; color: #909399; }
</style>
