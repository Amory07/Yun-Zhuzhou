import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({ baseURL: '/api/v1', timeout: 15000 })
request.interceptors.request.use(cfg => {
  const token = localStorage.getItem('yz_token')
  if (token) cfg.headers.Authorization = `Bearer ${token}`
  return cfg
})
request.interceptors.response.use(res => {
  const data = res.data
  if (data && data.code !== undefined && data.code !== 0) {
    ElMessage.error(data.message || '请求失败')
    return Promise.reject(data)
  }
  return data?.data
}, err => {
  ElMessage.error(err.response?.data?.message || '网络异常')
  return Promise.reject(err)
})

export const api = {
  login: data => request.post('/auth/login', data),
  me: () => request.get('/auth/me'),
  get: (url, params) => request.get(url, { params }),
  post: (url, data, config) => request.post(url, data, config),
  put: (url, data) => request.put(url, data),
  del: url => request.delete(url)
}
