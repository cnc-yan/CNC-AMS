import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, getCurrentUser } from '@/api/auth'

export const useAuthStore = defineStore('auth', () => {
  // --- state ---
  const token = ref(localStorage.getItem('token') || '')
  const userid = ref('')    // 当前登录的用户ID（登录标识）
  const username = ref('')  // 用于显示的用户名

  // --- getters ---
  const isAuthenticated = computed(() => !!token.value)

  // --- actions ---
  async function login(useridInput, passwordInput) {
    const res = await loginApi(useridInput, passwordInput)
    console.log('login response:', res)  // ★ デバッグ
    if (res.success && res.body?.token) {
      token.value = res.body.token
      localStorage.setItem('token', res.body.token)
      console.log('token saved:', token.value)
      return true
    }
    return false
  }

  /*
  async function fetchCurrentUser() {
    if (!token.value) return
    try {
      const data = await getCurrentUser()
      // client.js 响应拦截器已转换为 { success, message, body: T }
      if (data.success && data.body) {
        userid.value = data.body.userid || data.body.username || ''
        username.value = data.body.userName || data.body.username || ''
      }
    } catch {
      // token invalid — force logout
      logout()
    }
  }
*/
  async function fetchCurrentUser() {
    if (!token.value) {
      console.warn('fetchCurrentUser: no token')
      return
    }
    try {
      const data = await getCurrentUser()
      console.log('fetchCurrentUser raw data:', data)
      if (data.success && data.body) {
        console.log('fetchCurrentUser body:', data.body)
        userid.value = data.body.userid || data.body.username || ''
        username.value = data.body.userName || data.body.username || ''
        console.log('username set to:', username.value)
      } else {
        // ★ 認証失敗時もログアウト処理を実行
        console.warn('fetchCurrentUser: success false or no body', data)
        logout()
      }
    } catch (error) {
      console.error('fetchCurrentUser error:', error)
      logout()
    }
  }

  function logout() {
    token.value = ''
    userid.value = ''
    username.value = ''
    localStorage.removeItem('token')
  }

  return {
    token,
    userid,
    username,
    isAuthenticated,
    login,
    fetchCurrentUser,
    logout,
  }
})
