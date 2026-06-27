import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    const user = JSON.parse(localStorage.getItem('user') || 'null')
    if (user?.userId) {
      config.headers['X-User-Id'] = user.userId
    }
    return config
  },
  error => Promise.reject(error)
)

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 0) {
      ElMessage.error(res.message || 'リクエストエラー')
      if (res.code === 401) {
        localStorage.removeItem('token')
        router.push('/login')
      }
      return Promise.reject(new Error(res.message))
    }
    return res
  },
  error => {
    const status = error.response?.status
    if (status === 401) {
      localStorage.removeItem('token')
      router.push('/login')
    } else if (status === 403) {
      ElMessage.error('アクセス権限がありません')
    } else if (status === 500) {
      ElMessage.error('サーバーエラー')
    } else {
      ElMessage.error(error.message || 'ネットワークエラー')
    }
    return Promise.reject(error)
  }
)

export default request
