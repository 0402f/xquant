import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'
import { openAuthDialog } from '../stores/authDialog'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('xquant_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    const r = response.data
    if (r.code === 200) {
      return r.data
    }
    if (r.code === 401) {
      localStorage.removeItem('xquant_token')
      localStorage.removeItem('xquant_user')
      ElMessage.error(r.message || '登录已失效')
      openAuthDialog('login', router.currentRoute.value.fullPath)
      return Promise.reject(new Error(r.message))
    }
    ElMessage.error(r.message || '请求失败')
    return Promise.reject(new Error(r.message))
  },
  (error) => {
    ElMessage.error({ message: error.response?.data?.message || '网络异常，请稍后重试', grouping: true })
    return Promise.reject(error)
  }
)

export default request
