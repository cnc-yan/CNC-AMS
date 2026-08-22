import { ref } from 'vue'
import { getEmployeeList } from '@/api/employee'
import { getRoomList } from '@/api/room'
import { getDormitoryList } from '@/api/dormitory'

/**
 * マスタデータ（社員・部屋・寮）の選択肢を取得・管理するコンポーザブル
 * index.vue / detail.vue の重複コードを一元化
 */
export function useMasterData() {
  const employeeOptions = ref([])
  const roomOptions = ref([])
  const dormitoryOptions = ref([])
  const loaded = ref(false)

  async function fetchAllOptions() {
    if (loaded.value) return
    const [empRes, roomRes, dorRes] = await Promise.allSettled([
      getEmployeeList({ pageNum: 1, pageSize: 999 }),
      getRoomList({ pageNum: 1, pageSize: 999 }),
      getDormitoryList({ pageNum: 1, pageSize: 999 }),
    ])

    if (empRes.status === 'fulfilled' && empRes.value?.success) {
      employeeOptions.value = (empRes.value.body?.list || []).map(e => ({
        value: e.id,
        label: `${e.empName}（${e.empNo}）`,
      }))
    }
    if (roomRes.status === 'fulfilled' && roomRes.value?.success) {
      roomOptions.value = (roomRes.value.body?.list || []).map(r => ({
        value: r.id,
        label: `${r.roomNumber}号室`,
        dormitoryId: r.dormitoryId,
        status: r.status,
      }))
    }
    if (dorRes.status === 'fulfilled' && dorRes.value?.success) {
      dormitoryOptions.value = (dorRes.value.body?.list || []).map(d => ({
        value: d.id,
        label: d.dormName,
      }))
    }
    loaded.value = true
  }

  return { employeeOptions, roomOptions, dormitoryOptions, fetchAllOptions }
}
