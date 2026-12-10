<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount, watch, nextTick } from 'vue'
import QRCode from 'qrcode'
import { api } from './api'
import { messages as i18nMessages, themeEn, statusEn, spotNamesEn, routeNamesEn, ticketNamesEn, faqEn, eventEn, noticeEn, strategyTitleEn, ichNamesEn, regionNamesEn, facilityTypeEn, facilityNameEn, commentEn, questionEn, noticeContentEn } from './i18n'

function parseHash() {
  const raw = location.hash.replace(/^#\/?/, '')
  const [p, q] = raw.split('?')
  return { path: p || 'home', params: q ? Object.fromEntries(new URLSearchParams(q)) : {} }
}
const initial = parseHash()
const route = ref(initial.path)
const params = ref(initial.params)
function go(path, p = {}) {
  const query = Object.keys(p).length ? '?' + new URLSearchParams(p).toString() : ''
  location.hash = '#/' + path + query
  window.scrollTo(0, 0)
}
window.addEventListener('hashchange', () => {
  const next = parseHash()
  route.value = next.path
  params.value = next.params
})

const initialLang = new URLSearchParams(location.search).get('lang') || localStorage.getItem('yz_lang') || 'zh'
const lang = ref(initialLang === 'en' ? 'en' : 'zh')
const isEn = computed(() => lang.value === 'en')
function t(key, vars = {}) {
  let s = (i18nMessages[lang.value] || i18nMessages.zh)[key] ?? i18nMessages.zh[key] ?? key
  Object.keys(vars).forEach(k => { s = s.replace(`{${k}}`, vars[k]) })
  return s
}
function toggleLang() {
  lang.value = isEn.value ? 'zh' : 'en'
  localStorage.setItem('yz_lang', lang.value)
  document.documentElement.lang = isEn.value ? 'en' : 'zh-CN'
  document.title = 'Yun-Zhuzhou · Explore Zhuzhou in One Phone'
}

const loading = ref(false), error = ref(''), user = ref(null)
const loginForm = reactive({ username: 'tourist', password: '123456' })
const authMode = ref('login')
const registerForm = reactive({ username: '', password: '', confirmPassword: '', phone: '' })
const home = ref({ banners: [], themes: [], recommends: [], topics: [] })
const faqs = ref([]), events = ref([]), notices = ref([]), messages = ref([])
// 厂BA / 湘超 特色赛事
const sportEvents = ref([]), sportDetail = ref(null), sportTicketId = ref(null), sportQty = ref(1), sportOrder = ref(null)
const sportBooking = reactive({ visitorName: '', visitorIdCard: '', visitorPhone: '' })
const sportCarouselIndex = ref(0)
let sportCarouselTimer = null
function setSportCarousel(i) { const n = sportDetail.value?.images?.length || 0; if (n) sportCarouselIndex.value = (i + n) % n }
function switchSportCarousel() { setSportCarousel(sportCarouselIndex.value + 1) }
const regions = ref([])
const region = ref(''), theme = ref(''), keyword = ref(''), searchResults = ref([])
const keywords = ref([])
const bannerIndex = ref(0)
let bannerTimer = null

// 入场动画：神农塔（六边形双曲线钢结构，海拔 365m，株洲地标）
const entered = ref(false)
function enterSite() {
  entered.value = true
  // 首次进入显示功能导览（用 localStorage 记住）
  if (!localStorage.getItem('yz_onboarded')) showIntro.value = true
  nextTick(onNavResize)
}

// 首次进入功能导览轮播
const introSlides = [
  { key: 'home', icon: 'M3 11 12 4l9 7v9a1 1 0 0 1-1 1h-5v-6H9v6H4a1 1 0 0 1-1-1z' },
  { key: 'search', icon: 'M11 4a7 7 0 1 0 0 14 7 7 0 0 0 0-14zM20 20l-4-4' },
  { key: 'routes', icon: 'M4 18c4-8 8-8 16-8M4 18l4-4m-4 4 4 4M20 10l-4-4m4 4-4 4' },
  { key: 'strategies', icon: 'M5 4h11a2 2 0 0 1 2 2v14H7a2 2 0 0 1-2-2zM8 8h7M8 12h7M8 16h4' },
  { key: 'heritage', icon: 'M12 3 4 8v8l8 5 8-5V8zM4 8l8 5 8-5M12 13v8' },
  { key: 'sport', icon: 'M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18zM12 3v18M3 12h18' },
  { key: 'profile', icon: 'M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8zM4 21c0-4 3.6-6 8-6s8 2 8 6' }
]
const showIntro = ref(false)
const introIndex = ref(0)
const introNoRemind = ref(false)
function introGo(i) { introIndex.value = Math.max(0, Math.min(introSlides.length - 1, i)) }
function finishIntro() {
  showIntro.value = false
  // 仅当用户勾选「不再提醒」时才记住，否则每次进入都弹
  if (introNoRemind.value) localStorage.setItem('yz_onboarded', '1')
  introIndex.value = 0
  introNoRemind.value = false
  nextTick(onNavResize)
}

// 株洲文旅口号（来源：第八届湖南旅游发展大会全球征集网友高赞作品 / 文旅株洲、红网、新湖南 2026-12）
const slogans = [
  { a: '虽远必株', b: '来了就是株洲人', ea: 'Far or near —', eb: 'Zhuzhou is worth the trip' },
  { a: '一株山河', b: '洲览风华', ea: 'A land of wonder,', eb: 'a journey through Zhuzhou' },
  { a: '既来之', b: '则株之', ea: 'Come for a visit,', eb: 'stay for the story' },
  { a: '株事皆宜', b: '洲末有你', ea: 'Every season fits,', eb: 'every weekend awaits' },
  { a: '世界大舞台', b: '是株你就来', ea: 'The world is a stage —', eb: 'Zhuzhou is your moment' },
  { a: '心动株洲', b: '“瓷”刻出发', ea: 'Feel Zhuzhou,', eb: 'set off for porcelain' },
  { a: '炎陵祖地', b: '最美株洲', ea: 'Roots of Yanling,', eb: 'beauty of Zhuzhou' },
  { a: '来株洲', b: '吃株食', ea: 'Taste Zhuzhou,', eb: 'one bite at a time' }
]
const sloganIndex = ref(0)
const slogan = computed(() => slogans[sloganIndex.value])
let sloganTimer = null

const navItems = computed(() => [
  { key: 'home', label: t('navHome') }, { key: 'search', label: t('navDiscover') },
  { key: 'routes', label: t('navRoutes') }, { key: 'strategies', label: t('navGuides') },
  { key: 'resources', label: t('navHeritage') }, { key: 'sport', label: t('navSport') }, { key: 'orders', label: t('navOrders') }
])
// 导航浮动指示条：跟随激活项平滑滑动
const navRef = ref(null)
const navPill = reactive({ x: 0, w: 0, ready: false })
function onNavResize() { updateNavPill() }
function updateNavPill() {
  const el = navRef.value
  if (!el) return
  const active = el.querySelector('.navlink.on')
  if (!active) { navPill.ready = false; return }
  navPill.x = active.offsetLeft
  navPill.w = active.offsetWidth
  navPill.ready = true
}

// 点击导航后，把被点项平滑滚动到导航栏中间（不依赖 .on 更新时机）
function centerNavItem(btn) {
  const el = navRef.value
  if (!el || !btn) return
  const buttons = [...el.querySelectorAll('.navlink')]
  const idx = buttons.indexOf(btn)
  const maxScroll = el.scrollWidth - el.clientWidth
  let left
  if (idx === 0) left = 0                                   // 首项：固定最左端
  else if (idx >= buttons.length - 3) left = maxScroll       // 末三项（含赛事活动/我的订单/个人中心）：滚到末尾，末项贴最右
  else left = btn.offsetLeft - (el.clientWidth - btn.offsetWidth) / 2  // 中间项：居中
  el.scrollTo({ left: Math.max(0, Math.min(left, maxScroll)), behavior: 'smooth' })
}
function onNavClick(path, ev) {
  go(path)
  centerNavItem(ev?.currentTarget)
}

// 语言按钮翻转
const langFlipping = ref(false)
let langFlipTimers = []
function toggleLangFlip() {
  if (langFlipping.value) return
  langFlipping.value = true
  langFlipTimers.forEach(clearTimeout)
  langFlipTimers = [
    setTimeout(() => {
      lang.value = isEn.value ? 'zh' : 'en'
      localStorage.setItem('yz_lang', lang.value)
      document.documentElement.lang = isEn.value ? 'en' : 'zh-CN'
      document.title = 'Yun-Zhuzhou · Explore Zhuzhou in One Phone'
    }, 200),
    setTimeout(() => { langFlipping.value = false; updateNavPill() }, 460)
  ]
}

const themeColor = { 古:'#8e5a3b',绿:'#3f8f5c',红:'#b8352c',蓝:'#3b6ea8',橙:'#d98b28' }
const themeGradient = {
  古:'linear-gradient(135deg,#6f4028,#c99a6b)',
  绿:'linear-gradient(135deg,#24613d,#7fc49a)',
  红:'linear-gradient(135deg,#8f241d,#d97757)',
  蓝:'linear-gradient(135deg,#244a78,#79a8d8)',
  橙:'linear-gradient(135deg,#a86212,#f0b45c)'
}
const themeLabel = { 古:'始祖文化',绿:'生态康养',红:'红色初心',蓝:'工业文明',橙:'主题游乐' }
const statusText = { 0:'待支付',1:'待使用',2:'已核销',3:'已完成',4:'已取消',5:'退款中',6:'已退款' }
const currentUser = computed(() => user.value)

function spotName(s) { return isEn.value ? (spotNamesEn[s.name] || s.name) : s.name }
function spotNameByText(name) { return isEn.value ? (spotNamesEn[name] || name) : name }
function ichName(name) { return isEn.value ? (ichNamesEn[name] || name) : name }
function addressEn(address) {
  if (!isEn.value || !address) return address
  let out = address
  Object.entries(regionNamesEn).forEach(([zh, en]) => { out = out.replace(zh, en) })
  return /[\u4e00-\u9fff]/.test(out) ? 'Zhuzhou, Hunan' : out
}
function facilityType(name) { return isEn.value ? (facilityTypeEn[name] || name) : name }
function facilityName(name) { return isEn.value ? (facilityNameEn[name] || name) : name }
function commentText(c) { return isEn.value ? (commentEn[c.content] || c.content) : c.content }
function questionText(q) { return isEn.value ? (questionEn[q.question]?.q || q.question) : q.question }
function answerText(q) { return isEn.value ? (questionEn[q.question]?.a || q.answer) : q.answer }
function noticeContent(n) { return isEn.value ? (noticeContentEn[n.content] || n.content) : n.content }
function placeText(place) { return isEn.value ? (spotNamesEn[place] || addressEn(place)) : place }
function routeIntro(r) { return isEn.value ? `${routeName(r.routeName)}: a ${r.days}-day route with suggested stops and a budget of ¥${r.budgetMin}–${r.budgetMax}.` : r.intro }
function ticketName(n) { return isEn.value ? (ticketNamesEn[n] || n) : n }
function routeName(n) { return isEn.value ? (routeNamesEn[n] || n) : n }
function themeText(code) { return isEn.value ? (themeEn[code]?.name || code) : (themeLabel[code] || code) }
function themeShort(code) { return isEn.value ? (themeEn[code]?.short || code) : code }
function statusLabel(code) { return isEn.value ? (statusEn[code] || code) : statusText[code] }
function faqQ(f) { return isEn.value ? (faqEn[f.question]?.q || f.question) : f.question }
function faqA(f) { return isEn.value ? (faqEn[f.question]?.a || f.answer) : f.answer }
function eventName(e) { return isEn.value ? (eventEn[e.eventName] || e.eventName) : e.eventName }
function noticeTitle(n) { return isEn.value ? (noticeEn[n.title] || n.title) : n.title }
function strategyTitle(s) { return isEn.value ? (strategyTitleEn[s.title] || s.title) : s.title }
function recommendReason(r) {
  if (!isEn.value) return r.reason
  return r.reason === '协同过滤' ? t('cf') : r.reason === '同主题' ? t('sameTheme') : t('popular')
}
function spotIntro(s) {
  if (!isEn.value) return s.intro
  return `${spotName(s)} is a ${s.level}A-level ${themeEn[s.theme]?.name || ''} destination in Zhuzhou, located at ${addressEn(s.address)}. Opening hours: ${s.openTime || t('officialNotice')}. This English summary is generated from official catalogue fields; the original Chinese introduction is kept in the data for reference.`
}
function levelLabel(s) { return isEn.value ? `${s.level}A` : `${s.level}A 级` }
const banners = computed(() => home.value.banners || [])
const activeBanner = computed(() => banners.value[bannerIndex.value] || null)

function isActive(key) {
  if (key === 'resources') return route.value === 'resources'
  if (key === 'orders') return ['orders', 'pay', 'ticket', 'favorites', 'footprints'].includes(route.value)
  return route.value === key
}
function exploreTheme(code) { theme.value = code; keyword.value = ''; go('search') }
function goSearch() { go('search') }

// 顶栏搜索联想：输入关键字防抖模糊检索，弹出相关内容
const suggestOpen = ref(false)
const suggestLoading = ref(false)
const suggestions = ref({ spots: [], strategies: [], ichProjects: [] })
let suggestTimer = null
async function fetchSuggestions() {
  const kw = keyword.value.trim()
  if (!kw) { suggestions.value = { spots: [], strategies: [], ichProjects: [] }; suggestOpen.value = false; return }
  suggestLoading.value = true
  try {
    const data = await api.get('/search', { keyword: kw, type: 'all', pageSize: 5 })
    suggestions.value = data || {}
    suggestOpen.value = true
  } catch { suggestOpen.value = false }
  finally { suggestLoading.value = false }
}
function onKeywordInput() {
  clearTimeout(suggestTimer)
  suggestTimer = setTimeout(fetchSuggestions, 280)
}
function closeSuggestions() { setTimeout(() => { suggestOpen.value = false }, 180) }
function pickSuggestion(type, item) {
  suggestOpen.value = false
  if (type === 'spot') openDetailWithExtras(item.id)
  else if (type === 'ich') openIch(item.id)
  else go('strategies')
}
function blurUrl(url) {
  if (!url) return ''
  return url.includes('/uploads/spots/') && url.endsWith('.jpg') ? url.replace(/\.jpg$/, '-blur.jpg') : url
}
function softUrl(url) {
  if (!url) return ''
  return url.includes('/uploads/spots/') && url.endsWith('.jpg') ? url.replace(/\.jpg$/, '-soft.jpg') : url
}
function publicAssetUrl(url) {
  if (!url || /^(?:[a-z][a-z\d+.-]*:|\/\/)/i.test(url)) return url
  const base = import.meta.env.BASE_URL || '/'
  return `${base}${url.replace(/^\/+/, '')}`
}
function imgStyle(url, dark = true) {
  if (!url) return { background: themeGradient['古'] }
  const overlay = dark
    ? 'linear-gradient(180deg, rgba(10,8,7,.05) 20%, rgba(10,8,7,.68) 100%)'
    : 'linear-gradient(180deg, rgba(255,255,255,.82), rgba(255,255,255,.38))'
  return { backgroundImage: `${overlay}, url(${publicAssetUrl(url)})`, backgroundSize: 'cover', backgroundPosition: 'center' }
}
function coverStyle(s) { return imgStyle(blurUrl(s.coverUrl), true) }
function bannerStyle(s) { return imgStyle(s.coverUrl, true) }
function cardStyle(s) { return imgStyle(blurUrl(s.coverUrl || s.coverUrl), false) }
function routeData(r) {
  if (!r) return { summary: '', highlights: [], budget: {}, days: [] }
  try {
    const d = JSON.parse(r.intro)
    return { summary: d.summary || '', highlights: d.highlights || [], budget: d.budget || {}, days: d.days || [] }
  } catch (e) {
    return { summary: r.intro || '', highlights: [], budget: {}, days: [] }
  }
}
function routeSummary(r) { return routeData(r).summary }
function routeCoverStyle(r) { return imgStyle(blurUrl(r.coverUrl), true) }
function ichCover(i) {
  const n = i.projectName || ''
  if (n.includes('祭典') || n.includes('炎帝')) return '/uploads/spots/1.jpg'
  if (n.includes('瓷') || n.includes('花炮') || n.includes('小炒') || n.includes('炒粉') || n.includes('焙肉')) return '/uploads/spots/15.jpg'
  if (n.includes('豆腐') || n.includes('米粉') || n.includes('腐乳') || n.includes('香干')) return '/uploads/spots/7.jpg'
  if (n.includes('湘剧') || n.includes('花鼓') || n.includes('皮影')) return '/uploads/spots/5.jpg'
  if (n.includes('火龙') || n.includes('星子灯') || n.includes('三人龙') || n.includes('畲族') || n.includes('庙会')) return '/uploads/spots/8.jpg'
  return '/uploads/spots/3.jpg'
}
function ichCoverStyle(i) { return imgStyle(blurUrl(ichCover(i)), true) }
function ichCoverCardStyle(i) { return imgStyle(blurUrl(ichCover(i)), false) }
function detailHeroStyle() {
  if (!detail.value?.spot) return {}
  return { backgroundImage: `linear-gradient(90deg, rgba(20,15,12,.76), rgba(20,15,12,.28)), url(${publicAssetUrl(softUrl(detail.value.spot.coverUrl))})`, backgroundSize: 'cover', backgroundPosition: 'center' }
}
async function loadRouteDetail(id) {
  const d = await safe(() => api.get(`/routes/${id}`))
  if (!d) return
  if (d.items?.length && !d.items[0].spotName) {
    d.items = await Promise.all(d.items.map(async it => {
      try {
        const sp = await api.get(`/spots/${it.spotId}`)
        return { ...it, spotName: sp?.name, coverUrl: sp?.coverUrl, address: sp?.address, level: sp?.level, theme: sp?.theme }
      } catch (e) { return it }
    }))
  }
  routeDetail.value = d
}
async function loadIchDetail(id) {
  try {
    const d = await api.get(`/resources/ich/${id}`)
    if (d) { ichDetail.value = d; return }
  } catch (e) { /* 兼容旧后端 */ }
  if (!ich.value.length) await fill(ich, '/resources/ich')
  ichDetail.value = ich.value.find(x => String(x.id) === String(id)) || null
}
async function openRoute(id) { await loadRouteDetail(id); go('route', { id }) }
async function openIch(id) { await loadIchDetail(id); go('ich', { id }) }
function changeMessagePage(delta) { messagePage.value = Math.min(messagePages.value, Math.max(1, messagePage.value + delta)) }
function changeOrderPage(delta) { orderPage.value = Math.min(orderPages.value, Math.max(1, orderPage.value + delta)) }
function setBanner(i) { bannerIndex.value = i }

async function safe(fn) { error.value = ''; loading.value = true; try { return await fn() } catch (e) { error.value = e.message; return null } finally { loading.value = false } }

async function loadHome() {
  const [h, f, e, n, k] = await Promise.all([
    api.get('/spots/home'), api.get('/ext/faqs'), api.get('/ext/events'), api.get('/ext/notices'), api.get('/search/hot')
  ])
  home.value = h; faqs.value = f.slice(0, 5); events.value = e; notices.value = n; keywords.value = k
  await loadSportEvents()
  if (banners.value.length) bannerIndex.value = Math.min(bannerIndex.value, banners.value.length - 1)
}
async function doLogin() {
  const r = await safe(() => api.login(loginForm))
  if (r) { localStorage.setItem('yz_token', r.accessToken); await loadMe(); go('mine') }
}
async function doRegister() {
  // 测试模式：用户名、密码、确认密码、手机号均为自由输入，不做任何格式或一致性校验
  const r = await safe(() => api.post('/auth/register', { ...registerForm }))
  if (!r) return
  localStorage.setItem('yz_token', r.accessToken)
  await loadMe()
  registerForm.username = ''; registerForm.password = ''; registerForm.confirmPassword = ''; registerForm.phone = ''
  authMode.value = 'login'
  go('mine')
}
async function loadMe() {
  if (!localStorage.getItem('yz_token')) return
  try { user.value = await api.me(); return user.value } catch { localStorage.removeItem('yz_token') }
}
function logout() { localStorage.removeItem('yz_token'); user.value = null; go('home') }
function requireLogin() { if (!localStorage.getItem('yz_token')) { go('login'); return false } return true }

// 检索
const spotPage = ref(1)
async function searchSpots() {
  const data = await safe(() => api.get('/spots', { keyword: keyword.value, pageNum: spotPage.value, pageSize: 9,
    regionId: region.value || '', theme: theme.value }))
  searchResults.value = data?.records || []
}
async function searchAll() {
  const data = await safe(() => api.get('/search', { keyword: keyword.value, type: 'all' }))
  searchResults.value = data?.spots || []
}

// 详情与预约
const detail = ref(null)
async function loadDetail(id) { const d = await safe(() => api.get(`/spots/${id}`)); if (d) detail.value = d }
const booking = reactive({ visitDate: new Date().toISOString().slice(0, 10), slotId: '', ticketTypeId: '', quantity: 1, visitorName: '', visitorIdCard: '', visitorPhone: '', couponId: '', usePoints: false })
const slots = ref([])
async function loadSlots(id, date = booking.visitDate) {
  const d = await safe(() => api.get(`/spots/${id}/slots`, { date }))
  slots.value = d || []
  if (slots.value.length) {
    booking.slotId = slots.value[0].slotId
    booking.ticketTypeId = slots.value[0].ticketTypes?.[0]?.id
  } else {
    booking.slotId = ''; booking.ticketTypeId = ''
  }
}
async function changeDate() { if (params.value.id) await loadSlots(params.value.id, booking.visitDate) }
const lastOrder = ref(null)
async function submitOrder() {
  if (!requireLogin()) return
  const o = await safe(() => api.post('/orders', booking, { headers: { 'Idempotency-Key': crypto.randomUUID() } }))
  if (o) { lastOrder.value = o; go('pay', { id: o.id }) }
}
async function payOrder(id) {
  const o = await safe(() => api.post(`/orders/${id}/pay`, { channel: 3 }, { headers: { 'Idempotency-Key': crypto.randomUUID() } }))
  if (o) { lastOrder.value = o; go('ticket', { id }) }
}
const qrData = ref('')
async function loadTicket(id) {
  if (!requireLogin()) return
  const o = await safe(() => api.get(`/orders/${id}`))
  if (o) { lastOrder.value = o; qrData.value = await QRCode.toDataURL(o.qrCode, { width: 400, margin: 1 }) }
}

// 列表类
const strategies = ref([]), routes = ref([]), ich = ref([]), products = ref([]), orders = ref([]), favorites = ref([]), checkins = ref([]), invoices = ref([]), points = ref([]), coupons = ref([]), plans = ref([]), complaints = ref([]), convenience = ref([]), questions = ref([]), recommends = ref([]), shareInfo = ref(null)
const routeDetail = ref(null), ichDetail = ref(null)
const messagePage = ref(1), orderPage = ref(1)
const messagesPerPage = 4, ordersPerPage = 5
const pagedMessages = computed(() => messages.value.slice((messagePage.value - 1) * messagesPerPage, messagePage.value * messagesPerPage))
const messagePages = computed(() => Math.max(1, Math.ceil(messages.value.length / messagesPerPage)))
const pagedOrders = computed(() => orders.value.slice((orderPage.value - 1) * ordersPerPage, orderPage.value * ordersPerPage))
const orderPages = computed(() => Math.max(1, Math.ceil(orders.value.length / ordersPerPage)))
const routeInfo = computed(() => routeData(routeDetail.value?.route))
const ichLines = computed(() => (ichDetail.value?.intro || '').split('\n').filter(Boolean))
function budgetTotal(b) { return ['foodBudget','stayBudget','transportBudget','ticketBudget'].reduce((n,k) => n + Number(b?.[k] || 0), 0) }
async function fill(target, url) {
  const d = await safe(() => api.get(url))
  if (d) target.value = Array.isArray(d) ? d : (d.records || [])
}
async function loadOrders() { if (requireLogin()) await fill(orders, '/orders?pageNum=1&pageSize=50') }
async function loadProfileData() {
  if (!requireLogin()) return
  await Promise.all([
    fill(favorites, '/content/favorites'), fill(checkins, '/ext/check-ins'),
    fill(invoices, '/ext/invoices'), fill(plans, '/content/plans'),
    fill(coupons, '/ext/coupons'), fill(messages, '/content/messages'), loadOrders()
  ])
}
async function openDetailWithExtras(id) {
  await loadDetail(id); await loadSlots(id)
  const [c, q, r] = await Promise.all([
    api.get('/ext/convenience', { spotId: id }), api.get('/ext/questions', { spotId: id }),
    api.get(`/spots/${id}/recommend`), fill(coupons, '/ext/coupons')
  ])
  convenience.value = c; questions.value = q; recommends.value = r
  go('detail', { id })
}
async function checkIn(id) { if (requireLogin()) { await safe(() => api.post(`/ext/check-in/${id}`)); alert('打卡成功，足迹已记录') } }
async function share(targetType, targetId) { if (requireLogin()) { await safe(() => api.post(`/ext/share/${targetType}/${targetId}`)); shareInfo.value = true; alert('分享海报已生成') } }
const complaintForm = reactive({ complaintType: '建议', content: '', phone: '' })
async function submitComplaint() { if (requireLogin()) { await safe(() => api.post('/ext/complaints', complaintForm)); alert('已提交，我们会尽快处理'); complaintForm.content = '' } }
const askForm = reactive({ question: '' })
async function submitQuestion() { if (requireLogin()) { await safe(() => api.post('/ext/questions', { spotId: params.value.id, ...askForm })); askForm.question = ''; await fill(questions, `/ext/questions?spotId=${params.value.id}`) } }
const faqAsk = ref(''), faqHit = ref(null)
async function askFaq() { const d = await safe(() => api.get('/ext/faq/ask', { question: faqAsk.value })); faqHit.value = d }

// 厂BA / 湘超赛事
async function loadSportEvents() { sportEvents.value = (await safe(() => api.get('/events'))) || [] }
async function loadSportDetail(id) {
  sportDetail.value = (await safe(() => api.get(`/events/${id}`))) || null
  sportTicketId.value = sportDetail.value?.tickets?.[0]?.id ?? null
  sportOrder.value = null
  sportCarouselIndex.value = 0
  if (sportCarouselTimer) clearInterval(sportCarouselTimer)
  if ((sportDetail.value?.images?.length || 0) > 1) sportCarouselTimer = setInterval(switchSportCarousel, 5000)
}
function openSport(id) { go('sportDetail', { id }) }
async function buySportEvent() {
  if (!requireLogin()) return
  if (!sportDetail.value || !sportTicketId.value) return
  const o = await safe(() => api.post('/events/orders', null,
    { params: { eventId: sportDetail.value.id, ticketId: sportTicketId.value, quantity: sportQty.value,
      visitorName: sportBooking.visitorName, visitorIdCard: sportBooking.visitorIdCard, visitorPhone: sportBooking.visitorPhone } }))
  if (o) { sportOrder.value = o; await loadSportDetail(sportDetail.value.id); sportOrder.value = o }
}
async function paySportEvent() {
  if (!sportOrder.value) return
  const o = await safe(() => api.post(`/events/orders/${sportOrder.value.id}/pay`))
  if (o) sportOrder.value = o
}

const audioOk = ref(true)
function openMap(spot) { if (spot?.longitude && spot?.latitude) window.open(`https://uri.amap.com/marker?position=${spot.longitude},${spot.latitude}&name=${encodeURIComponent(spot.name)}`) }

function handleRoute(r) {
  error.value = ''
  if (r === 'home') loadHome()
  if (r === 'search') searchSpots()
  if (r === 'detail') openDetailWithExtras(params.value.id)
  if (r === 'routes') fill(routes, '/routes')
  if (r === 'strategies') fill(strategies, '/content/strategies?pageNum=1&pageSize=20')
  if (r === 'resources') { fill(ich, '/resources/ich'); fill(products, '/resources/products') }
  if (r === 'route') loadRouteDetail(params.value.id)
  if (r === 'sport') { loadSportEvents(); loadSportDetail(params.value.id || 4) }
  if (r === 'sportDetail') loadSportDetail(params.value.id)
  if (r === 'ich') { loadIchDetail(params.value.id); fill(products, '/resources/products') }
  if (r === 'orders') loadOrders()
  if (r === 'mine') loadProfileData()
}
watch(route, () => { handleRoute(route.value); nextTick(updateNavPill) })
watch(lang, () => nextTick(updateNavPill))
onMounted(async () => {
  // 精确测量一笔路径长度，保证 stroke-dashoffset 完整绘出
  nextTick(() => {
    const path = document.querySelector('.one-stroke')
    if (path?.getTotalLength) path.style.setProperty('--len', Math.ceil(path.getTotalLength()) + 'px')
  })
  document.documentElement.lang = isEn.value ? 'en' : 'zh-CN'
  document.title = 'Yun-Zhuzhou · Explore Zhuzhou in One Phone'
  // 浮条先定位，不依赖后续异步请求（任一 await 抛错都会跳过，导致浮条永远不显示）
  nextTick(onNavResize)
  window.addEventListener('resize', onNavResize)
  await loadMe()
  await Promise.all([fill(regions, '/resources/regions'), fill(coupons, '/ext/coupons')])
  await handleRoute(route.value)
  nextTick(updateNavPill)
  bannerTimer = setInterval(() => {
    if (banners.value.length > 1) bannerIndex.value = (bannerIndex.value + 1) % banners.value.length
  }, 5200)
  sloganTimer = setInterval(() => { sloganIndex.value = (sloganIndex.value + 1) % slogans.length }, 4000)
})
onBeforeUnmount(() => {
  if (bannerTimer) clearInterval(bannerTimer)
  if (sloganTimer) clearInterval(sloganTimer)
  clearTimeout(suggestTimer)
  window.removeEventListener('resize', onNavResize)
  langFlipTimers.forEach(clearTimeout)
})
</script>

<template>
<!-- 入场动画：神农塔 -->
<transition name="gate-fade">
<div v-if="!entered" class="gate">
  <div class="gate-glow"></div>
  <div class="gate-inner">
    <div class="gate-brand">YUN · ZHUZHOU <span>/ 文旅一体化服务平台</span></div>
    <svg class="gate-tower line-art" viewBox="0 0 200 420" role="img" aria-label="神农塔一笔画">
      <defs>
        <linearGradient id="towerGrad" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stop-color="#b8352c"/><stop offset="55%" stop-color="#d4694a"/><stop offset="100%" stop-color="#8e5a3b"/>
        </linearGradient>
        <filter id="towerGlow"><feGaussianBlur stdDeviation="2.5" result="b"/><feMerge><feMergeNode in="b"/><feMergeNode in="SourceGraphic"/></feMerge></filter>
      </defs>
      <!-- 一笔勾勒：地面 → 塔座 → 双曲线塔身 → 六边形上塔楼 → 天线 → 折返 → 钟面 → 螺旋桁架，全程圆滑曲线 -->
      <path class="gt draw one-stroke" fill="none" stroke="url(#towerGrad)" stroke-width="1.7"
            stroke-linecap="round" stroke-linejoin="round"
            d="M 40 380
               C 62 383 82 381 100 380 C 120 379 140 383 160 380
               C 154 373 148 370 144 365 C 139 358 135 350 131 344 C 128 340 125 339 123 338
               C 119 316 116 292 113 267 C 111 249 109 233 108 217 C 107 199 107 181 108 161
               C 109 139 111 119 115 102 C 118 97 120 92 120 86
               C 120 77 114 69 107 63 C 104 59 102 55 101 51
               C 101 38 101 22 101 9
               C 99 22 99 38 99 51
               C 98 55 96 59 93 63 C 86 69 80 77 80 86 C 80 92 82 97 85 102
               C 89 119 91 139 92 161 C 93 181 93 199 92 217 C 91 233 89 249 87 267
               C 84 292 81 316 77 338 C 75 339 72 340 69 344 C 65 350 61 358 56 365
               C 52 370 46 373 40 380
               C 54 369 72 354 86 333 C 95 312 89 288 99 264 C 107 246 91 234 99 219
               C 105 219 111 224 111 218 C 111 212 106 206 100 206 C 94 206 89 212 89 218
               C 89 224 94 230 100 219 C 106 201 90 185 102 161 C 114 141 88 125 102 105
               C 108 95 104 89 100 83"/>
      <circle cx="101" cy="8" r="2.6" fill="#b8352c" stroke="none" class="gt-beacon" filter="url(#towerGlow)"/>
      <circle class="spark s1" cx="100" cy="378" r="1.8" fill="#d4694a"/>
      <circle class="spark s2" cx="100" cy="378" r="1.4" fill="#b8352c"/>
      <circle class="spark s3" cx="100" cy="378" r="1.8" fill="#e39a6b"/>
    </svg>
    <h1 class="gate-title">云-株洲</h1>
    <p class="gate-hint">{{ t('enterHint') }}</p>
    <p class="gate-desc">{{ t('enterDesc') }}</p>
    <button class="gate-btn" @click="enterSite">
      {{ t('enterSite') }} <span class="gate-arrow">→</span>
    </button>
  </div>
</div>
</transition>
<!-- 首次进入功能导览 -->
<transition name="intro-fade">
<div v-if="showIntro" class="intro-mask">
  <div class="intro-card liquid-glass">
    <div class="intro-head">
      <span class="tag">{{ t('introBadge') }}</span>
      <button class="intro-skip" @click="finishIntro">{{ t('introSkip') }}</button>
    </div>
    <div class="intro-visual">
      <svg viewBox="0 0 24 24" :key="introIndex" class="intro-icon" fill="none" stroke="currentColor" stroke-width="1.3" stroke-linecap="round" stroke-linejoin="round">
        <path :d="introSlides[introIndex].icon" />
      </svg>
      <span class="intro-ring"></span>
    </div>
    <div class="intro-copy" :key="'c'+introIndex">
      <h2>{{ t(`intro${introIndex+1}T`) }}</h2>
      <p>{{ t(`intro${introIndex+1}D`) }}</p>
    </div>
    <div class="intro-dots">
      <i v-for="(s, i) in introSlides" :key="s.key" :class="{ on: i === introIndex }" @click="introGo(i)"></i>
    </div>
    <label class="intro-noremind"><input type="checkbox" v-model="introNoRemind" /><span>{{ t('introNoRemind') }}</span></label>
    <div class="intro-actions">
      <button v-if="introIndex > 0" class="intro-prev" @click="introGo(introIndex-1)">←</button>
      <span v-else></span>
      <button class="gate-btn intro-next" @click="introIndex === introSlides.length-1 ? finishIntro() : introGo(introIndex+1)">
        {{ introIndex === introSlides.length-1 ? t('introStart') : t('introNext') }} <span class="gate-arrow">→</span>
      </button>
    </div>
  </div>
</div>
</transition>
<div class="app" :class="{ 'app-enter': entered }">
  <header class="topnav liquid-glass">
    <div class="brand" @click="go('home')">
      <strong>{{ isEn ? 'Yun-Zhuzhou' : '云-株洲' }}</strong>
      <small>{{ t('brandSub') }}</small>
    </div>
    <nav class="navlinks" ref="navRef">
      <span class="nav-pill" :style="{ transform: `translateX(${navPill.x}px)`, width: navPill.w + 'px', opacity: navPill.ready ? 1 : 0 }"></span>
      <button v-for="item in navItems" :key="item.key" class="navlink" :class="{ on: isActive(item.key) }" @click="onNavClick(item.key, $event)">{{ item.label }}</button>
      <button class="navlink" :class="{ on: route === 'mine' }" @click="onNavClick('mine', $event)">{{ t('navProfile') }}</button>
    </nav>
    <div class="nav-actions">
      <div class="nav-search" @blur="closeSuggestions">
        <span style="color:#8a929e">⌕</span>
        <input v-model="keyword" :placeholder="t('searchPlaceholder')" @input="onKeywordInput"
               @focus="keyword.trim() && (suggestOpen = true)" @keyup.enter="goSearch" />
        <div v-if="suggestOpen" class="suggest-panel">
          <div v-if="suggestLoading" class="suggest-state">{{ t('loadingData') }}</div>
          <template v-else>
            <div v-if="suggestions.spots?.length" class="suggest-group">
              <b>{{ t('navDiscover') }} · {{ t('statSpots') }}</b>
              <div v-for="s in suggestions.spots.slice(0,4)" :key="'s'+s.id" class="suggest-item" @mousedown.prevent="pickSuggestion('spot', s)">
                <span>{{ spotName(s) }}</span><small>{{ s.address || '' }}</small>
              </div>
            </div>
            <div v-if="suggestions.strategies?.length" class="suggest-group">
              <b>{{ t('navGuides') }}</b>
              <div v-for="g in suggestions.strategies.slice(0,3)" :key="'g'+g.id" class="suggest-item" @mousedown.prevent="pickSuggestion('guide', g)">
                <span>{{ strategyTitle(g) }}</span><small>{{ t('navGuides') }}</small>
              </div>
            </div>
            <div v-if="suggestions.ichProjects?.length" class="suggest-group">
              <b>{{ t('navHeritage') }}</b>
              <div v-for="i in suggestions.ichProjects.slice(0,3)" :key="'i'+i.id" class="suggest-item" @mousedown.prevent="pickSuggestion('ich', i)">
                <span>{{ ichName(i.projectName) }}</span><small>{{ t('navHeritage') }}</small>
              </div>
            </div>
            <div v-if="!suggestions.spots?.length && !suggestions.strategies?.length && !suggestions.ichProjects?.length" class="suggest-state">{{ t('noResults') }}</div>
            <button class="suggest-all" @mousedown.prevent="goSearch">{{ t('search') }}「{{ keyword }}」→</button>
          </template>
        </div>
      </div>
      <button class="navlink lang-btn" :class="{ flipping: langFlipping }" @click="toggleLangFlip">
        <span class="lang-flip-inner">
          <span class="lang-face lang-front">{{ t('langButton') }}</span>
          <span class="lang-face lang-back">{{ t('langButton') }}</span>
        </span>
      </button>
      <template v-if="user">
        <span class="avatar">{{ (user.realName || (isEn ? 'U' : '游')).slice(0, 1) }}</span>
        <button class="navlink" @click="go('mine')">{{ user.realName || (isEn ? 'Me' : '我的') }}</button>
        <button class="navlink" @click="logout">{{ t('logout') }}</button>
      </template>
      <button v-else class="btn ghost" @click="go('login')">{{ t('login') }}</button>
    </div>
  </header>

  <div v-if="error" class="error">{{ error }} <span style="float:right;cursor:pointer" @click="error=''">✕</span></div>

  <main class="page" :key="route">
    <!-- 首页 -->
    <template v-if="route==='home'">
      <section class="hero liquid-glass">
        <div class="hero-copy">
          <span class="eyebrow">{{ t('heroEyebrow') }}</span>
          <h1 class="slogan-text" :key="sloganIndex">
            <span>{{ isEn ? slogan.ea : slogan.a }}</span><br /><em>{{ isEn ? slogan.eb : slogan.b }}</em>
          </h1>
          <p>{{ t('heroDesc') }}</p>
          <div class="hero-search">
            <input v-model="keyword" :placeholder="t('heroSearchPlaceholder')" @keyup.enter="goSearch" />
            <button class="btn" @click="goSearch">{{ t('search') }}</button>
          </div>
          <div class="hero-stats">
            <div><b>24</b><span>{{ t('statSpots') }}</span></div>
            <div><b>9</b><span>{{ t('statRegions') }}</span></div>
            <div><b>6</b><span>{{ t('statRoutes') }}</span></div>
            <div><b>1217</b><span>{{ t('statIch') }}</span></div>
          </div>
        </div>
        <div class="hero-visual">
          <div class="banner-stack" v-if="banners.length">
            <div v-for="(s, i) in banners" :key="s.id" class="banner-card"
                 :class="{ 'is-active': i === bannerIndex, 'is-next': i === (bannerIndex + 1) % banners.length, 'is-prev': i === (bannerIndex - 1 + banners.length) % banners.length }"
                 @click="openDetailWithExtras(s.id)">
              <div class="banner-bg" :style="bannerStyle(s)"></div>
              <span class="banner-watermark">{{ spotName(s).slice(0, 1) }}</span>
              <div class="banner-shade"></div>
              <div class="banner-meta">
                <span class="tag" style="background:rgba(255,255,255,.2);color:#fff;border-color:rgba(255,255,255,.4)">{{ levelLabel(s) }} · {{ themeText(s.theme) }}</span>
                <strong>{{ spotName(s) }}</strong>
                <span>{{ addressEn(s.address) }} · {{ t('hot') }} {{ s.hotScore }}</span>
              </div>
            </div>
          </div>
          <div v-else class="state" style="width:100%">{{ t('loadingData') }}</div>
          <div class="banner-dots" v-if="banners.length > 1">
            <i v-for="(s, i) in banners" :key="s.id" :class="{ on: i === bannerIndex }" @click="setBanner(i)"></i>
          </div>
        </div>
      </section>

      <section class="section" v-if="sportEvents.filter(e => e.id >= 4).length">
        <div class="section-head"><h2>{{ t('sportTitle') }}</h2><span>{{ t('sportHint') }}</span></div>
        <div class="sport-grid">
          <article v-for="e in sportEvents.filter(x => x.id >= 4)" :key="e.id" class="sport-card liquid-glass" @click="openSport(e.id)">
            <div class="sport-card__bg" :style="imgStyle(e.coverUrl?.replace('.jpg','-blur.jpg'), true)"></div>
            <div class="sport-card__body">
              <span class="tag">{{ t('sportTag') }}</span>
              <strong>{{ e.eventName }}</strong>
              <p>{{ e.summary }}</p>
              <span class="sport-card__foot">{{ e.place }} · {{ t('sportFrom') }} ¥9.9</span>
            </div>
          </article>
        </div>
      </section>

      <section class="section">
        <div class="section-head"><h2>{{ t('themesTitle') }}</h2><span>{{ t('themesHint') }}</span></div>
        <div class="theme-grid">
          <div v-for="t in home.themes" :key="t.code" class="theme-card liquid-glass" @click="exploreTheme(t.code)">
            <div class="theme-orb" :style="{ background: themeColor[t.code] }">{{ t.code }}</div>
            <b>{{ isEn ? themeText(t.code) : t.label }}</b>
            <span>{{ isEn ? themeShort(t.code) : t.code }}</span>
          </div>
        </div>
      </section>

      <div class="home-grid">
        <section class="section" style="margin-bottom:0">
          <div class="section-head"><h2>{{ t('todayPicks') }}</h2><span>{{ t('updatedEvery') }}</span></div>
          <div v-if="!home.recommends?.length" class="state">{{ t('emptyRecommend') }}</div>
          <div class="spot-grid">
            <article v-for="s in home.recommends" :key="s.id" class="spot-card liquid-glass" @click="openDetailWithExtras(s.id)">
              <div class="spot-cover" :style="coverStyle(s)">
                <b>{{ spotName(s) }}</b>
              </div>
              <div class="spot-body">
                <div class="muted">{{ addressEn(s.address) }}</div>
                <div class="spot-meta"><span class="muted">{{ levelLabel(s) }} · {{ themeShort(s.theme) }}</span><span class="price">{{ t('score') }} {{ s.score }}</span></div>
              </div>
            </article>
          </div>
        </section>

        <aside class="side-stack">
          <section class="side-card liquid-glass">
            <div class="section-head" style="margin-bottom:6px"><h2 style="font-size:16px">{{ t('eventsTitle') }}</h2><span>{{ events.length }} {{ t('eventsUnit') }}</span></div>
            <div v-if="!events.length" class="state" style="padding:18px 0">{{ t('noEvents') }}</div>
            <div v-for="e in events" :key="e.id" class="event-item">
              <div class="event-date"><b>{{ e.startTime?.slice(8, 10) || '--' }}</b><span>{{ e.startTime?.slice(5, 7) || '--' }}{{ isEn ? '' : '月' }}</span></div>
              <div><b style="font-size:12.5px">{{ eventName(e) }}</b><div class="muted">{{ placeText(e.place) }}</div></div>
            </div>
          </section>
          <section class="side-card liquid-glass">
            <div class="section-head" style="margin-bottom:6px"><h2 style="font-size:16px">{{ t('noticesTitle') }}</h2><span>{{ t('realtime') }}</span></div>
            <div v-if="!notices.length" class="state" style="padding:18px 0">{{ t('noNotices') }}</div>
            <div v-for="n in notices.slice(0, 3)" :key="n.id" class="faq-item"><b>{{ noticeTitle(n) }}</b><div class="muted">{{ noticeContent(n) }}</div></div>
          </section>
          <section class="side-card liquid-glass">
            <div class="section-head" style="margin-bottom:6px"><h2 style="font-size:16px">{{ t('assistantTitle') }}</h2><span>{{ t('faq') }}</span></div>
            <div v-for="f in faqs.slice(0, 4)" :key="f.id" class="faq-item"><b>{{ faqQ(f) }}</b><div class="muted">{{ faqA(f) }}</div></div>
          </section>
        </aside>
      </div>
    </template>

    <!-- 搜索 -->
    <template v-else-if="route==='search'">
      <div class="page-head">
        <div><h1>{{ t('discoverTitle') }}</h1><p>{{ t('discoverDesc') }}</p></div>
        <span class="muted">{{ t('resultsCount', { n: searchResults.length }) }}</span>
      </div>
      <div class="search-layout">
        <aside class="filter-panel liquid-glass">
          <h3>{{ t('filters') }}</h3>
          <div class="field"><label>{{ t('keyword') }}</label><input v-model="keyword" :placeholder="t('keywordPlaceholder')" @keyup.enter="searchSpots()" /></div>
          <div class="field"><label>{{ t('district') }}</label>
            <select v-model="region" @change="searchSpots()">
              <option value="">{{ t('allDistricts') }}</option>
              <option v-for="r in regions" :key="r.id" :value="r.id">{{ r.name }}</option>
            </select>
          </div>
          <div class="field"><label>{{ t('theme') }}</label>
            <div class="chip-row">
              <button class="navlink" :class="{ on: !theme }" @click="theme='';searchSpots()">{{ t('all') }}</button>
              <button v-for="t in ['古','绿','红','蓝','橙']" :key="t" class="navlink" :class="{ on: theme===t }" @click="theme=t;searchSpots()">{{ isEn ? themeShort(t) : t }}</button>
            </div>
          </div>
          <div class="field"><label>{{ t('trending') }}</label>
            <div class="chip-row"><span v-for="k in keywords" :key="k" class="pill" @click="keyword=k;searchSpots()">{{ k }}</span></div>
          </div>
          <button class="btn" style="width:100%" @click="searchSpots()">{{ t('applyFilters') }}</button>
        </aside>
        <div>
          <div v-if="!searchResults.length" class="state">{{ loading ? t('loading') : t('noResults') }}</div>
          <div class="result-grid">
            <article v-for="s in searchResults" :key="s.id" class="result-card liquid-glass" :style="cardStyle(s)" @click="openDetailWithExtras(s.id)">
              <div class="result-row">
                <div class="thumb" :style="coverStyle(s)">{{ s.name.slice(0, 1) }}</div>
                <div style="min-width:0">
                  <div style="display:flex;align-items:center;gap:8px"><strong>{{ spotName(s) }}</strong><span class="tag">{{ s.level }}{{ isEn ? '-level' : 'A' }}</span></div>
                  <div class="muted">{{ addressEn(s.address) }} · {{ themeText(s.theme) }}</div>
                  <div class="price" style="font-size:15px">{{ t('score') }} {{ s.score }}</div>
                </div>
              </div>
            </article>
          </div>
          <div style="display:flex;gap:10px;justify-content:flex-end;margin-top:18px">
            <button class="btn ghost" :disabled="spotPage<=1" @click="spotPage--;searchSpots()">{{ t('prev') }}</button>
            <button class="btn ghost" @click="spotPage++;searchSpots()">{{ t('next') }}</button>
          </div>
        </div>
      </div>
    </template>

    <!-- 景点详情 -->
    <template v-else-if="route==='detail' && detail">
      <section class="detail-hero image-hero liquid-glass" :style="detailHeroStyle()">
        <div style="display:flex;align-items:flex-start;justify-content:space-between;gap:18px;flex-wrap:wrap">
          <div>
            <div class="muted" style="margin-bottom:8px"><span style="cursor:pointer" @click="go('home')">{{ t('home') }}</span> / {{ spotName(detail.spot) }}</div>
            <h1>{{ spotName(detail.spot) }}</h1>
            <div class="muted">{{ levelLabel(detail.spot) }} · {{ addressEn(detail.spot.address) }} · {{ t('openTime') }} {{ detail.spot.openTime || t('officialNotice') }} · {{ t('phoneLabel') }} {{ detail.spot.phone }}</div>
          </div>
          <div class="detail-actions">
            <button class="btn ghost" @click="openMap(detail.spot)">{{ t('mapNav') }}</button>
            <button class="btn ghost" @click="checkIn(detail.spot.id)">{{ t('checkIn') }}</button>
            <button class="btn ghost" @click="share('spot',detail.spot.id)">{{ t('share') }}</button>
          </div>
        </div>
      </section>

      <div class="detail-grid">
        <div class="detail-main">
          <section class="card liquid-glass">
            <h2>{{ t('about') }}</h2>
            <p class="muted" style="line-height:1.85">{{ spotIntro(detail.spot) }}</p>
            <div v-if="detail.spot.audioUrl" style="margin-top:10px">
              <audio v-if="audioOk" controls :src="publicAssetUrl(detail.spot.audioUrl)" @error="audioOk=false" style="width:100%"></audio>
              <div v-else class="muted">{{ t('audioFallback') }}</div>
            </div>
          </section>

          <section class="card liquid-glass">
            <h2>{{ t('reviews') }}</h2>
            <div v-if="!detail.comments?.length" class="state">{{ t('noReviews') }}</div>
            <div v-for="c in detail.comments" :key="c.id" class="faq-item"><div class="muted">{{ commentText(c) }}</div></div>
          </section>

          <section class="card liquid-glass">
            <h2>{{ t('nearby') }}</h2>
            <div v-for="s in detail.nearby" :key="s.id" class="pill" @click="openDetailWithExtras(s.id)">{{ spotName(s) }}</div>
          </section>

          <section class="card liquid-glass">
            <h2>{{ t('facilities') }}</h2>
            <div v-if="!convenience.length" class="state">{{ t('noFacilities') }}</div>
            <div v-for="c in convenience" :key="c.id" class="pill">{{ facilityType(c.facilityType) }} · {{ facilityName(c.name) }}</div>
          </section>

          <section class="card liquid-glass">
            <h2>{{ t('qa') }}</h2>
            <div v-for="q in questions" :key="q.id" class="faq-item"><b>{{ t('question') }}: {{ questionText(q) }}</b><div class="muted">{{ t('answer') }}: {{ answerText(q) || t('pendingAnswer') }}</div></div>
            <div class="field" style="margin-top:10px"><input v-model="askForm.question" :placeholder="t('askPlaceholder')" /></div>
            <button class="btn ghost" @click="submitQuestion">{{ t('submitQuestion') }}</button>
          </section>
        </div>

        <aside class="detail-side">
          <section class="booking-panel liquid-glass">
            <h2>{{ t('bookingTitle') }}</h2>
            <div class="two-col">
              <div class="field"><label>{{ t('visitDate') }}</label><input type="date" v-model="booking.visitDate" :min="new Date().toISOString().slice(0,10)" :max="new Date(Date.now()+6*864e5).toISOString().slice(0,10)" @change="changeDate" /></div>
              <div class="field"><label>{{ t('timeSlot') }}</label><select v-model="booking.slotId"><option v-for="s in slots" :key="s.slotId" :value="s.slotId">{{ s.startTime }}-{{ s.endTime }}({{ isEn ? s.remain + ' left' : '余 ' + s.remain }})</option></select></div>
            </div>
            <div class="field"><label>{{ t('ticketType') }}</label><select v-model="booking.ticketTypeId"><option v-for="t in slots[0]?.ticketTypes || []" :key="t.id" :value="t.id">{{ ticketName(t.name) }} ¥{{ t.price }}</option></select></div>
            <div class="two-col">
              <div class="field"><label>{{ t('quantity') }}</label><input type="number" v-model.number="booking.quantity" :placeholder="isEn ? 'Any number' : '任意数字（留空按 1 张）'" /></div>
              <div class="field"><label>{{ t('visitor') }}</label><input v-model="booking.visitorName" :placeholder="isEn ? 'Name' : '姓名'" /></div>
            </div>
            <div class="field"><label>{{ t('idCard') }}</label><input v-model="booking.visitorIdCard" :placeholder="t('idPlaceholder')" /></div>
            <div class="field"><label>{{ t('phone') }}</label><input v-model="booking.visitorPhone" :placeholder="t('phonePlaceholder')" /></div>
            <div class="field"><label>{{ t('couponPoints') }}</label>
              <select v-model="booking.couponId" :disabled="booking.usePoints"><option value="">{{ t('noCoupon') }}</option><option v-for="c in coupons" :key="c.id" :value="c.id">{{ c.couponName }}</option></select>
              <label style="margin-top:8px;display:flex;align-items:center;gap:6px"><input type="checkbox" v-model="booking.usePoints" :disabled="!!booking.couponId" style="width:auto" /> {{ t('usePoints') }}</label>
            </div>
            <button class="btn" style="width:100%" @click="submitOrder">{{ t('bookNow') }}</button>
            <div class="muted" style="margin-top:10px">{{ t('bookingHint') }}</div>
          </section>

          <section class="card liquid-glass">
            <h2>{{ t('recommend') }}</h2>
            <div v-for="r in recommends" :key="r.spotId" class="event-item">
              <span class="tag">{{ recommendReason(r) }}</span>
              <div style="flex:1"><b style="font-size:12.5px">{{ spotNameByText(r.name) }}</b></div>
              <span class="muted">{{ r.score }}</span>
            </div>
          </section>
        </aside>
      </div>
    </template>

    <!-- 支付 -->
    <template v-else-if="route==='pay'">
      <section class="center-panel liquid-glass">
        <h1 style="margin:0 0 6px;font-size:26px">{{ t('sandboxPay') }}</h1>
        <p class="muted">{{ t('sandboxDesc') }}</p>
        <div class="card liquid-soft" style="margin:16px 0">
          <div style="display:flex;justify-content:space-between;padding:8px 0"><span class="muted">{{ t('orderNo') }}</span><span>{{ lastOrder?.orderNo || '—' }}</span></div>
          <div style="display:flex;justify-content:space-between;padding:8px 0"><span class="muted">{{ t('amount') }}</span><span class="price">¥{{ lastOrder?.payAmount || '—' }}</span></div>
        </div>
        <button class="btn" style="width:100%" @click="payOrder(params.id)">{{ t('confirmPay') }}</button>
        <button class="btn ghost" style="width:100%;margin-top:10px" @click="go('mine')">{{ t('payLater') }}</button>
      </section>
    </template>

    <!-- 电子票 -->
    <template v-else-if="route==='ticket'">
      <section class="ticket-panel liquid-glass">
        <h1 style="margin:0 0 4px;font-size:26px">{{ t('eTicket') }}</h1>
        <div class="muted">{{ spotNameByText(lastOrder?.spotName) }} · {{ t('visitLabel') }} {{ lastOrder?.visitDate }} · {{ lastOrder?.quantity }} {{ t('ticketsUnit') }}</div>
        <img v-if="qrData" :src="qrData" class="qr" alt="入园二维码" />
        <div v-else class="state">{{ t('generatingQr') }}</div>
        <div class="muted">{{ t('redemptionCode') }}: <strong>{{ lastOrder?.qrCode }}</strong></div>
        <div class="muted" style="margin-top:8px">{{ t('entryNotice') }}: {{ t('entryNoticeText') }}</div>
        <button class="btn ghost" style="margin-top:16px" @click="go('orders')">{{ t('viewOrders') }}</button>
      </section>
    </template>

    <!-- 线路 -->
    <template v-else-if="route==='routes'">
      <div class="page-head"><div><h1>{{ t('routesTitle') }}</h1><p>{{ t('routesDesc') }}</p></div><span class="muted">{{ t('presetRoutes') }}</span></div>
      <div v-if="!routes.length" class="state">{{ t('noRoutes') }}</div>
      <div class="wide-grid">
        <article v-for="r in routes" :key="r.id" class="list-card liquid-glass route-card" :style="routeCoverStyle(r)" @click="openRoute(r.id)">
          <div class="route-card__top"><span class="tag">{{ themeShort(r.theme) }}</span><span class="route-days">{{ r.days }} {{ t('daysUnit') }}</span></div>
          <strong class="route-title">{{ routeName(r.routeName) }}</strong>
          <div class="muted" style="margin-top:6px">{{ routeSummary(r) }}</div>
          <div class="route-card__foot"><span>{{ t('budget') }}</span><b>¥{{ r.budgetMin }}—{{ r.budgetMax }}</b></div>
        </article>
      </div>
    </template>

    <!-- 攻略 -->
    <template v-else-if="route==='strategies'">
      <div class="page-head"><div><h1>{{ t('guidesTitle') }}</h1><p>{{ t('guidesDesc') }}</p></div><span class="muted">{{ t('verifiedContent') }}</span></div>
      <div v-if="!strategies.length" class="state">{{ t('noGuides') }}</div>
      <div class="wide-grid">
        <article v-for="s in strategies" :key="s.id" class="list-card liquid-glass">
          <strong>{{ strategyTitle(s) }}</strong>
          <div class="muted" style="margin-top:8px">{{ s.content?.slice(0,80) }}…</div>
          <div class="muted" style="margin-top:8px">{{ t('viewsLabel') }} {{ s.view_count }} · {{ t('likesLabel') }} {{ s.like_count }}</div>
        </article>
      </div>
    </template>

    <!-- 非遗文创 -->
    <template v-else-if="route==='resources'">
      <div class="page-head"><div><h1>{{ t('heritageTitle') }}</h1><p>{{ t('heritageDesc') }}</p></div><span class="muted">{{ t('resourceLib') }}</span></div>
      <div class="wide-grid">
        <article v-for="i in ich.slice(0,24)" :key="i.id" class="list-card liquid-glass ich-card" :style="ichCoverStyle(i)" @click="openIch(i.id)">
          <div class="ich-card__top"><span class="tag">{{ i.level===1?t('national'):i.level===2?t('provincial'):i.level===3?t('municipal'):t('otherLevel') }}</span><span class="ich-category">{{ i.category }}</span></div>
          <strong class="ich-title">{{ ichName(i.projectName) }}</strong>
          <div class="muted" style="margin-top:6px">{{ i.inheritor }}</div>
          <div class="ich-card__foot">{{ i.workshopName || t('resourceLib') }}</div>
        </article>
      </div>
      <div class="section-head" style="margin-top:24px"><h2>{{ t('creativeTitle') }}</h2><span>{{ isEn ? 'External-link products open in a new tab' : '外链商品可跳转购买' }}</span></div>
      <div class="wide-grid">
        <article v-for="p in products" :key="p.id" class="list-card liquid-glass product-card" :style="cardStyle(p)">
          <strong>{{ p.productName }}</strong>
          <div class="price" style="margin-top:6px">¥{{ p.price }}</div>
          <a v-if="p.externalUrl" :href="p.externalUrl" class="muted">{{ t('externalBuy') }}</a>
          <span v-else class="muted">{{ t('displayOnly') }}</span>
        </article>
      </div>
    </template>

    <!-- 赛事详情：选项卡直达 -->
    <template v-else-if="(route==='sport' || route==='sportDetail') && sportDetail">
      <div class="sport-tabs">
        <button v-for="e in sportEvents.filter(x => x.id >= 4)" :key="e.id"
                class="sport-tab" :class="{ on: sportDetail.id === e.id }" @click="openSport(e.id)">
          {{ e.id === 4 ? (isEn ? 'Chang-BA Basketball' : '厂BA 篮球锦标赛') : (isEn ? 'HNFL Football' : '湘超联赛') }}
        </button>
      </div>
      <article class="sport-detail liquid-glass">
        <div class="sport-detail__cover">
          <div v-for="(img, i) in sportDetail.images" :key="img"
               class="sport-detail__slide" :class="{ on: i === sportCarouselIndex }" :style="imgStyle(img, false)"></div>
          <div class="sport-detail__cover-mask"></div>
          <div class="sport-carousel-dots" v-if="sportDetail.images?.length > 1">
            <i v-for="(img, i) in sportDetail.images" :key="img" :class="{ on: i === sportCarouselIndex }" @click="setSportCarousel(i)"></i>
          </div>
          <div class="sport-carousel-arrows" v-if="sportDetail.images?.length > 1">
            <button @click="setSportCarousel(sportCarouselIndex - 1)">‹</button>
            <button @click="setSportCarousel(sportCarouselIndex + 1)">›</button>
          </div>
          <div class="sport-detail__title">
            <span class="tag">{{ t('sportTag') }}</span>
            <h1>{{ sportDetail.eventName }}</h1>
            <p>{{ sportDetail.place }} · {{ sportDetail.organizer }}</p>
          </div>
        </div>
        <div class="sport-detail__body">
          <section class="sport-block">
            <h2>{{ t('sportIntro') }}</h2>
            <p class="sport-lead">{{ sportDetail.summary }}</p>
            <p class="muted">{{ sportDetail.detail }}</p>
            <div class="chip-row" v-if="sportDetail.highlights?.length">
              <span v-for="h in sportDetail.highlights" :key="h" class="tag">{{ h }}</span>
            </div>
          </section>
          <section class="sport-block">
            <h2>{{ t('sportBooking') }}</h2>
            <div class="sport-form">
              <div class="field"><label>{{ t('visitor') }}</label><input v-model="sportBooking.visitorName" :placeholder="isEn ? 'Name' : '姓名'" /></div>
              <div class="field"><label>{{ t('idCard') }}</label><input v-model="sportBooking.visitorIdCard" :placeholder="t('idPlaceholder')" /></div>
              <div class="field"><label>{{ t('phone') }}</label><input v-model="sportBooking.visitorPhone" :placeholder="t('sportPhonePlaceholder')" /></div>
            </div>
            <h2 style="margin-top:18px">{{ t('sportTickets') }}</h2>
            <div class="sport-tickets">
              <div v-for="tk in sportDetail.tickets" :key="tk.id" class="ticket-opt" :class="{ on: sportTicketId === tk.id }" @click="sportTicketId = tk.id">
                <b>{{ tk.ticketName }}</b>
                <span class="price">¥{{ tk.price }} <s v-if="tk.originalPrice">¥{{ tk.originalPrice }}</s></span>
                <small>{{ t('remain') }} {{ (tk.capacity || 0) - (tk.soldCount || 0) }}</small>
              </div>
            </div>
            <div class="sport-buy">
              <label>{{ t('quantity') }}</label>
              <input type="number" v-model.number="sportQty" />
              <button class="btn" :disabled="!sportTicketId" @click="buySportEvent">{{ t('sportBuy') }}</button>
            </div>
            <div v-if="sportOrder" class="sport-order">
              <b>{{ t('sportOrderNo') }} {{ sportOrder.orderNo }}</b>
              <span>{{ t('amount') }} ¥{{ sportOrder.payAmount }}</span>
              <span v-if="sportOrder.visitorName" class="muted">{{ t('visitor') }} {{ sportOrder.visitorName }}</span>
              <span v-if="sportOrder.visitorPhone" class="muted">{{ t('phone') }} {{ sportOrder.visitorPhone }}</span>
              <span class="muted">{{ t('redemptionCode') }} {{ sportOrder.qrCode }}</span>
              <button v-if="sportOrder.status === 0" class="btn" @click="paySportEvent">{{ t('confirmPay') }}</button>
              <span v-else class="tag">{{ t('sportPaid') }}</span>
            </div>
          </section>
        </div>
      </article>
    </template>

    <!-- 路线详情 -->
    <template v-else-if="route==='route' && routeDetail">
      <section class="detail-hero image-hero liquid-glass" :style="routeCoverStyle(routeDetail.route)">
        <div class="muted" style="margin-bottom:8px"><span style="cursor:pointer" @click="go('routes')">{{ t('routesTitle') }}</span> / {{ routeName(routeDetail.route.routeName) }}</div>
        <h1>{{ routeName(routeDetail.route.routeName) }}</h1>
        <div class="muted">{{ routeDetail.route.days }} {{ t('daysUnit') }} · {{ themeText(routeDetail.route.theme) }} · {{ t('budget') }} ¥{{ routeDetail.route.budgetMin }}—{{ routeDetail.route.budgetMax }}</div>
        <p class="detail-summary">{{ routeInfo.summary }}</p>
        <div class="chip-row"><span v-for="h in routeInfo.highlights" :key="h" class="tag">{{ h }}</span></div>
      </section>
      <div class="budget-grid">
        <div class="budget-card liquid-glass"><span>{{ isEn ? 'Food' : '餐饮' }}</span><b>¥{{ routeInfo.budget?.foodBudget || 0 }}</b></div>
        <div class="budget-card liquid-glass"><span>{{ isEn ? 'Stay' : '住宿' }}</span><b>¥{{ routeInfo.budget?.stayBudget || 0 }}</b></div>
        <div class="budget-card liquid-glass"><span>{{ isEn ? 'Transport' : '交通' }}</span><b>¥{{ routeInfo.budget?.transportBudget || 0 }}</b></div>
        <div class="budget-card liquid-glass"><span>{{ isEn ? 'Tickets' : '门票' }}</span><b>¥{{ routeInfo.budget?.ticketBudget || 0 }}</b></div>
        <div class="budget-card liquid-glass total"><span>{{ isEn ? 'Total / person' : '人均总预算' }}</span><b>¥{{ budgetTotal(routeInfo.budget) }}</b></div>
      </div>
      <div class="route-days">
        <article v-for="d in routeInfo.days" :key="d.day" class="day-card liquid-glass">
          <div class="day-head"><span class="day-badge">D{{ d.day }}</span><h3>{{ d.title }}</h3><span class="day-cost">¥{{ (d.foodBudget||0)+(d.stayBudget||0)+(d.transportBudget||0)+(d.ticketBudget||0) }}</span></div>
          <div class="day-flow">
            <div><b>{{ isEn ? 'Morning' : '上午' }}</b><p>{{ d.morning }}</p></div>
            <div><b>{{ isEn ? 'Afternoon' : '下午' }}</b><p>{{ d.afternoon }}</p></div>
            <div><b>{{ isEn ? 'Evening' : '晚上' }}</b><p>{{ d.evening }}</p></div>
          </div>
          <div class="day-info">
            <span><b>{{ isEn ? 'Meals' : '吃' }}</b>{{ d.meals }}</span>
            <span><b>{{ isEn ? 'Stay' : '住' }}</b>{{ d.hotel }}</span>
            <span><b>{{ isEn ? 'Transport' : '行' }}</b>{{ d.transport }}</span>
          </div>
          <div class="day-budget">
            <span>{{ isEn ? 'Food' : '餐饮' }} ¥{{ d.foodBudget || 0 }}</span>
            <span>{{ isEn ? 'Stay' : '住宿' }} ¥{{ d.stayBudget || 0 }}</span>
            <span>{{ isEn ? 'Transport' : '交通' }} ¥{{ d.transportBudget || 0 }}</span>
            <span>{{ isEn ? 'Tickets' : '门票' }} ¥{{ d.ticketBudget || 0 }}</span>
          </div>
          <div class="chip-row" v-if="routeDetail.items?.length">
            <span v-for="it in routeDetail.items.filter(x => x.dayNo === d.day)" :key="it.id" class="pill" @click="openDetailWithExtras(it.spotId)">{{ spotNameByText(it.spotName) }}</span>
          </div>
        </article>
      </div>
      <button class="btn ghost" style="margin-top:16px" @click="go('routes')">← {{ t('routesTitle') }}</button>
    </template>

    <!-- 非遗详情 -->
    <template v-else-if="route==='ich' && ichDetail">
      <section class="detail-hero image-hero liquid-glass" :style="ichCoverStyle(ichDetail)">
        <div class="muted" style="margin-bottom:8px"><span style="cursor:pointer" @click="go('resources')">{{ t('heritageTitle') }}</span> / {{ ichName(ichDetail.projectName) }}</div>
        <h1>{{ ichName(ichDetail.projectName) }}</h1>
        <div class="muted">{{ ichDetail.level===1?t('national'):ichDetail.level===2?t('provincial'):t('municipal') }} · {{ ichDetail.category }} · {{ ichDetail.inheritor }}</div>
        <p class="detail-summary">{{ ichDetail.workshopName || '' }}</p>
      </section>
      <div class="detail-grid">
        <div class="detail-main">
          <section class="card liquid-glass">
            <h2>{{ t('projectIntro') }}</h2>
            <p v-for="line in ichLines" :key="line" class="muted" style="white-space:pre-line;line-height:1.9">{{ line }}</p>
          </section>
          <section class="card liquid-glass">
            <h2>{{ t('creativeTitle') }}</h2>
            <div class="wide-grid">
              <article v-for="p in products" :key="p.id" class="list-card liquid-glass product-card" :style="cardStyle(p)">
                <strong>{{ p.productName }}</strong>
                <div class="price" style="margin-top:6px">¥{{ p.price }}</div>
                <span class="muted">{{ p.intro }}</span>
              </article>
            </div>
          </section>
        </div>
        <aside class="detail-side">
          <section class="card liquid-glass">
            <h2>{{ t('resourceLib') }}</h2>
            <div class="info-row"><span>{{ isEn ? 'Level' : '级别' }}</span><b>{{ ichDetail.level===1?t('national'):ichDetail.level===2?t('provincial'):t('municipal') }}</b></div>
            <div class="info-row"><span>{{ isEn ? 'Category' : '类别' }}</span><b>{{ ichDetail.category }}</b></div>
            <div class="info-row"><span>{{ isEn ? 'Inheritor' : '传承人' }}</span><b>{{ ichDetail.inheritor }}</b></div>
            <div class="info-row"><span>{{ isEn ? 'Workshop' : '工坊/街区' }}</span><b>{{ ichDetail.workshopName || '—' }}</b></div>
            <button class="btn ghost" style="width:100%;margin-top:12px" @click="go('resources')">← {{ t('heritageTitle') }}</button>
          </section>
        </aside>
      </div>
    </template>

    <!-- 订单 -->
    <template v-else-if="route==='orders'">
      <div class="page-head"><div><h1>{{ t('myOrders') }}</h1><p>{{ t('myOrdersDesc') }}</p></div><span class="muted">{{ orders.length }} {{ t('ordersUnit') }}</span></div>
      <div v-if="!orders.length" class="state">{{ t('noOrders') }}</div>
      <div class="order-grid">
        <article v-for="o in pagedOrders" :key="o.id" class="list-card liquid-glass">
          <div style="display:flex;align-items:center;justify-content:space-between;gap:10px"><strong>{{ spotNameByText(o.spotName) }}</strong><span class="tag">{{ statusLabel(o.status) }}</span></div>
          <div class="muted" style="margin-top:6px">{{ o.orderNo }} · {{ o.visitDate }} · ¥{{ o.payAmount }}</div>
          <div style="display:flex;gap:10px;margin-top:10px">
            <button v-if="o.status===0" class="btn ghost" @click="payOrder(o.id)">{{ t('payNow') }}</button>
            <button v-if="o.status===1" class="btn ghost" @click="loadTicket(o.id);go('ticket',{id:o.id})">{{ t('eTicket') }}</button>
          </div>
        </article>
      </div>
      <div class="pager" v-if="orderPages > 1">
        <button class="btn ghost" :disabled="orderPage<=1" @click="changeOrderPage(-1)">{{ t('prev') }}</button>
        <span>{{ orderPage }} / {{ orderPages }}</span>
        <button class="btn ghost" :disabled="orderPage>=orderPages" @click="changeOrderPage(1)">{{ t('next') }}</button>
      </div>
    </template>

    <!-- 登录 / 注册 -->
    <template v-else-if="route==='login'">
      <section class="center-panel liquid-glass auth-panel">
        <div class="auth-tabs">
          <button :class="['auth-tab', authMode==='login' ? 'on' : '']" @click="authMode='login'">{{ t('login') }}</button>
          <button :class="['auth-tab', authMode==='register' ? 'on' : '']" @click="authMode='register'">{{ t('register') }}</button>
        </div>
        <template v-if="authMode==='login'">
          <h1 style="margin:0 0 4px;font-size:26px">{{ t('signInTitle') }}</h1>
          <p class="muted">{{ t('demoAccounts') }}</p>
          <div class="field"><label>{{ t('account') }}</label><input v-model="loginForm.username" /></div>
          <div class="field"><label>{{ t('password') }}</label><input type="password" v-model="loginForm.password" @keyup.enter="doLogin" /></div>
          <button class="btn" style="width:100%" @click="doLogin">{{ t('login') }}</button>
        </template>
        <template v-else>
          <h1 style="margin:0 0 4px;font-size:26px">{{ t('registerTitle') }}</h1>
          <p class="muted">{{ t('registerHint') }}</p>
          <div class="field"><label>{{ t('username') }}</label><input v-model="registerForm.username" :placeholder="t('usernameHint')" autocomplete="username" /></div>
          <div class="field"><label>{{ t('password') }}</label><input type="password" v-model="registerForm.password" :placeholder="t('passwordHint')" autocomplete="new-password" /></div>
          <div class="field"><label>{{ t('confirmPassword') }}</label><input type="password" v-model="registerForm.confirmPassword" :placeholder="t('confirmPasswordHint')" autocomplete="new-password" /></div>
          <div class="field"><label>{{ t('phoneLabel') }}</label><input v-model="registerForm.phone" :placeholder="t('phonePlaceholder')" autocomplete="tel" @keyup.enter="doRegister" /></div>
          <button class="btn" style="width:100%" :disabled="loading" @click="doRegister">{{ loading ? t('loading') : t('register') }}</button>
          <p class="muted" style="margin-top:10px;font-size:12px;line-height:1.7">{{ t('registerAgreement') }}</p>
        </template>
      </section>
    </template>

    <!-- 个人中心 -->
    <template v-else-if="route==='mine'">
      <div class="page-head"><div><h1>{{ t('profileTitle') }}</h1><p>{{ user?.realName || t('notSignedIn') }} · {{ t('pointsLabel') }} {{ user?.pointBalance || 0 }} · {{ user?.memberLevel || 1 }} {{ t('memberUnit') }}</p></div></div>
      <div v-if="!user" class="center-panel liquid-glass"><button class="btn" style="width:100%" @click="go('login')">{{ t('login') }} / {{ isEn ? 'Register' : '注册' }}</button></div>
      <div v-else class="profile-grid">
        <aside class="profile-side">
          <section class="card liquid-glass">
            <div class="profile-stats">
              <div @click="go('orders')"><b>{{ orders.length }}</b><span>{{ t('myOrders') }}</span></div>
              <div @click="go('favorites')"><b>{{ favorites.length }}</b><span>{{ t('favorites') }}</span></div>
              <div @click="go('footprints')"><b>{{ checkins.length }}</b><span>{{ t('footprints') }}</span></div>
            </div>
            <div class="muted" style="margin-top:12px">{{ t('memberRights', { level: user.memberLevel }) }}</div>
            <button class="btn gray" style="width:100%;margin-top:14px" @click="logout">{{ t('signOut') }}</button>
          </section>
          <section class="card liquid-glass">
            <h2>{{ t('assistantTitle') }}</h2>
            <div class="field"><input v-model="faqAsk" :placeholder="t('faqInput')" /></div>
            <button class="btn ghost" style="width:100%" @click="askFaq">{{ t('ask') }}</button>
            <div v-if="faqHit" class="muted" style="margin-top:8px">{{ isEn ? (faqEn[faqHit.question]?.a || faqHit.answer) : faqHit.answer }}</div>
            <div v-else class="muted" style="margin-top:8px">{{ t('faqNoMatch') }}</div>
          </section>
        </aside>
        <div class="detail-main">
          <section class="card liquid-glass">
            <h2>{{ t('messages') }}</h2>
            <div v-if="!messages.length" class="state">{{ t('noMessages') }}</div>
            <div v-for="m in pagedMessages" :key="m.id" class="faq-item"><b>{{ m.title }}</b><div class="muted">{{ m.content }}</div></div>
            <div class="pager" v-if="messagePages > 1">
              <button class="btn ghost" :disabled="messagePage<=1" @click="changeMessagePage(-1)">{{ t('prev') }}</button>
              <span>{{ messagePage }} / {{ messagePages }}</span>
              <button class="btn ghost" :disabled="messagePage>=messagePages" @click="changeMessagePage(1)">{{ t('next') }}</button>
            </div>
          </section>
          <section class="card liquid-glass">
            <h2>{{ t('feedback') }}</h2>
            <div class="two-col">
              <div class="field"><label>{{ t('type') }}</label><select v-model="complaintForm.complaintType"><option value="建议">{{ t('suggestion') }}</option><option value="投诉">{{ t('complaint') }}</option><option value="求助">{{ t('help') }}</option></select></div>
              <div class="field"><label>{{ t('contactPhone') }}</label><input v-model="complaintForm.phone" :placeholder="t('optional')" /></div>
            </div>
            <div class="field"><label>{{ t('content') }}</label><textarea v-model="complaintForm.content" :placeholder="t('contentPlaceholder')"></textarea></div>
            <button class="btn ghost" @click="submitComplaint">{{ t('submit') }}</button>
          </section>
        </div>
      </div>
    </template>

    <template v-else-if="route==='favorites'">
      <div class="page-head"><div><h1>{{ t('myFavorites') }}</h1><p>{{ t('favoritesDesc') }}</p></div></div>
      <div v-if="!favorites.length" class="state">{{ t('noFavorites') }}</div>
      <div class="wide-grid"><article v-for="f in favorites" :key="f.id" class="list-card liquid-glass">{{ f.targetType }} #{{ f.target_id }}</article></div>
    </template>
    <template v-else-if="route==='footprints'">
      <div class="page-head"><div><h1>{{ t('myFootprints') }}</h1><p>{{ t('footprintsDesc') }}</p></div></div>
      <div v-if="!checkins.length" class="state">{{ t('noFootprints') }}</div>
      <div class="wide-grid"><article v-for="c in checkins" :key="c.id" class="list-card liquid-glass">{{ isEn ? 'Spot' : '景点' }} #{{ c.spotId }} · {{ c.checkinDate }}</article></div>
    </template>
  </main>

  <footer class="site-footer liquid-glass">
    <span>{{ t('footerTitle') }}</span>
    <span>{{ t('footerFlow') }}</span>
  </footer>
</div>
</template>
