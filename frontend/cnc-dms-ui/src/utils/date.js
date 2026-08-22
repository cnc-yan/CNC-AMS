/**
 * 今日の日付を YYYY-MM-DD 形式で返す
 */
export const today = () => new Date().toISOString().split('T')[0]
