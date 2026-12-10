import axios from 'axios'

const request = axios.create({ baseURL: '/api/v1', timeout: 15000 })
request.interceptors.request.use(cfg => {
  const token = localStorage.getItem('yz_token')
  if (token) cfg.headers.Authorization = `Bearer ${token}`
  return cfg
})
request.interceptors.response.use(res => {
  const d = res.data
  if (d && d.code !== undefined && d.code !== 0) {
    if (d.code === 20002) { localStorage.removeItem('yz_token'); location.hash = '#/login' }
    throw new Error(d.message || '请求失败')
  }
  return d?.data
}, err => { throw new Error(err.response?.data?.message || '网络异常，请重试') })

export const api = {
  login: data => request.post('/auth/login', data),
  me: () => request.get('/auth/me'),
  get: (url, params) => request.get(url, { params }),
  post: (url, data, config) => request.post(url, data, config)
}
