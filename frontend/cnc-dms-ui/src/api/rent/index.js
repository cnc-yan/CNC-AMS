import apiClient from '../client'

/**
 * 寮費を計算する
 * @param {Object} data - { billingMonth, dormitoryId, residentRecordId, updateBy }
 */
export function calculateRent(data) {
  return apiClient.post('/rents/calculate', data).then(res => res.data)
}

/**
 * 寮費一覧を取得
 * @param {string} billingMonth - 対象年月 (yyyy-MM)
 */
export function getRentList(billingMonth) {
  return apiClient.get('/rents/list', { params: { billingMonth } }).then(res => res.data)
}

/**
 * 請求データを削除
 * @param {number} id - 請求ID
 */
export function deleteRent(id) {
  return apiClient.delete(`/rents/${id}`).then(res => res.data)
}
