import apiClient from '../client'

/**
 * 責任者一覧を取得
 * @param {Object} params - { dormitoryId, status }
 */
export function getManagerList(params) {
  return apiClient.get('/managers/list', { params }).then(res => res.data)
}

/**
 * 現任の責任者情報を取得
 * @param {number} dormitoryId
 */
export function getActiveManager(dormitoryId) {
  return apiClient.get('/managers/active', { params: { dormitoryId } }).then(res => res.data)
}

/**
 * 責任者を設定・変更・解除する
 * @param {Object} data - { id, dormitoryId, employeeId, startDate, endDate, action, version, updateBy }
 */
export function setManager(data) {
  return apiClient.put('/managers', data).then(res => res.data)
}

/**
 * 責任者レコードを削除（歴任レコードのみ）
 * @param {number} id
 */
export function deleteManager(id) {
  return apiClient.delete(`/managers/${id}`).then(res => res.data)
}
