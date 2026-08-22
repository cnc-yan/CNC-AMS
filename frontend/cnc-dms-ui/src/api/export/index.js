import apiClient from '../client'

/**
 * CSVデータをエクスポートする
 * @param {Object} params - { exportType, billingMonth, dormitoryId, region }
 *   exportType: RESIDENT / BILLING / VACANCY
 */
export function exportCsv(params) {
  return apiClient.get('/import/export', { params }).then(res => res.data)
}
