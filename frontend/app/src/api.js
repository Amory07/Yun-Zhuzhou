import axios from 'axios'

// 静态部署快照：发布环境无 Java 后端，读取随包导出的 JSON 快照
const SNAPSHOT = import.meta.env.VITE_SNAPSHOT_MODE === '1' || (typeof location !== 'undefined' && location.hostname !== 'localhost' && location.hostname !== '127.0.0.1')

let lists = null, detail = null
const snapReady = SNAPSHOT ? Promise.all([
  fetch('./snapshot/lists.json').then(r => r.json()).then(d => { lists = d }),
  fetch('./snapshot/detail.json').then(r => r.json()).then(d => { detail = d })
]).catch(() => {}) : Promise.resolve()

function like(text, kw) { return String(text || '').toLowerCase().includes(String(kw || '').toLowerCase()) }
function paginate(arr, params = {}) {
  const page = Number(params.pageNum || 1), size = Number(params.pageSize || arr.length)
  return { records: arr.slice((page - 1) * size, page * size), total: arr.length, pageNum: page, pageSize: size }
}

async function fromSnapshot(url, params = {}) {
  await snapReady
  const u = String(url)
  if (u === '/spots/home') return lists?.home || { banners: [], themes: [], recommends: [], topics: [] }
  if (u === '/ext/faqs') return lists?.faqs || []
  if (u === '/ext/notices') return lists?.notices || []
  if (u === '/ext/events') return lists?.extEvents || []
  if (u === '/search/hot') return lists?.hot || []
  if (u === '/resources/regions') return lists?.regions || []
  if (u === '/ext/coupons') return lists?.coupons || []
  if (u === '/resources/ich') return lists?.ich || []
  if (u === '/resources/products') return lists?.products || []
  if (u === '/events') return lists?.events || []
  if (u === '/routes') return lists?.routes || []
  if (u.startsWith('/content/strategies')) return paginate(lists?.strategies || [], params)
  if (u === '/spots') {
    let arr = lists?.spots?.records || []
    if (params.keyword) arr = arr.filter(s => like(s.name, params.keyword) || like(s.address, params.keyword) || like(s.intro, params.keyword))
    return paginate(arr, params)
  }
  if (u === '/search') {
    const kw = params.keyword || ''
    return {
      spots: (lists?.spots?.records || []).filter(s => like(s.name, kw) || like(s.address, kw) || like(s.intro, kw)).slice(0, params.pageSize || 5),
      strategies: (lists?.strategies || []).filter(s => like(s.title, kw)).slice(0, 5),
      ichProjects: (lists?.ich || []).filter(i => like(i.projectName, kw)).slice(0, 5)
    }
  }
  let m = u.match(/^\/spots\/(\d+)$/)
  if (m) return detail?.spots?.[m[1]] || null
  m = u.match(/^\/events\/(\d+)$/)
  if (m) return detail?.events?.[m[1]] || null
  m = u.match(/^\/routes\/(\d+)$/)
  if (m) return detail?.routes?.[m[1]] || null
  m = u.match(/^\/resources\/ich\/(\d+)$/)
  if (m) return detail?.ich?.[m[1]] || null
  m = u.match(/^\/ext\/convenience\?spotId=(\d+)$/)
  if (m) return detail?.extras?.[`conv:${m[1]}`] || []
  m = u.match(/^\/ext\/questions\?spotId=(\d+)$/)
  if (m) return detail?.extras?.[`quest:${m[1]}`] || []
  m = u.match(/^\/spots\/(\d+)\/recommend$/)
  if (m) return detail?.extras?.[`reco:${m[1]}`] || []
  if (/^\/spots\/\d+\/slots/.test(u)) return []
  return null
}

// 静态模式写操作：纯前端演示，不写库
function mockPost(url, data = {}, config = {}) {
  const u = String(url)
  if (u.includes('/auth/login')) return { accessToken: 'snapshot', tokenType: 'Bearer', realName: '游客' }
  if (u.includes('/auth/register')) return { accessToken: 'snapshot', tokenType: 'Bearer' }
  if (u.includes('/auth/me')) return { id: 0, username: 'tourist', realName: '游客' }
  if (u.includes('/orders') && u.includes('/pay')) return { ...(data || {}), status: 1 }
  if (u.includes('/orders')) return { id: Date.now(), orderNo: 'SNAP' + Date.now(), status: 0, payAmount: (config.params?.quantity || 1) * 9.9, qrCode: 'SNAP' + String(Date.now()).slice(-8), ...(config.params || {}) }
  return { ok: true }
}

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

export const api = SNAPSHOT ? {
  login: data => Promise.resolve(mockPost('/auth/login', data)),
  me: () => Promise.resolve(mockPost('/auth/me')),
  get: (url, params) => fromSnapshot(url, params),
  post: (url, data, config) => Promise.resolve(mockPost(url, data, config))
} : {
  login: data => request.post('/auth/login', data),
  me: () => request.get('/auth/me'),
  get: (url, params) => request.get(url, { params }),
  post: (url, data, config) => request.post(url, data, config)
}
