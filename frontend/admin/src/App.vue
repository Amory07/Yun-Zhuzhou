<script setup>
import { ref, reactive, computed, onMounted, nextTick, watch } from 'vue'
import { api } from './api'
import * as echarts from 'echarts'
import { ElMessage, ElMessageBox } from 'element-plus'

const token = ref(localStorage.getItem('yz_token') || '')
const me = ref(null)
const loginForm = reactive({ username: 'admin', password: '123456' })
const loading = ref(false)
const active = ref('dashboard')
const rows = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: '' })
const dialog = ref(false)
const form = reactive({})

const panels = {
  spots: { title: '景点管理', api: '/spots', cols: [['id','ID'],['name','景点名称'],['level','A级'],['theme','主题'],['regionId','区县ID'],['score','评分'],['status','状态']] },
  tickets: { title: '票种与价格', api: '/operation/ticket-types', cols: [['id','ID'],['spotId','景点ID'],['name','票种'],['price','售价'],['originalPrice','门市价'],['status','状态']], create: '/operation/ticket-types' },
  slots: { title: '时段与库存', api: '/operation/time-slots', cols: [['id','ID'],['spotId','景点ID'],['slotDate','日期'],['startTime','开始'],['capacity','容量'],['soldCount','已售'],['status','状态']], create: '/operation/time-slots' },
  orders: { title: '订单管理', api: '/orders', cols: [['id','ID'],['orderNo','订单号'],['spotName','景点'],['visitDate','入园日期'],['quantity','张数'],['payAmount','实付'],['status','状态']] },
  verify: { title: '扫码核销', custom: 'verify' },
  refunds: { title: '退款审批', api: '/operation/refunds', custom: 'refunds', cols: [['id','ID'],['refundNo','退款单号'],['orderId','订单ID'],['amount','金额'],['reason','理由'],['status','状态']] },
  audits: { title: '内容审核', custom: 'audits' },
  resources: { title: '资源库', custom: 'resources' },
  sport: { title: '赛事活动', custom: 'sport' },
  merchants: { title: '商户与资质', api: '/operation/merchants', cols: [['id','ID'],['merchantName','主体名称'],['creditCode','信用代码'],['contactName','联系人'],['licenseExpire','资质到期'],['status','状态']], create: '/operation/merchants' },
  coupons: { title: '优惠券', api: '/operation/coupons', cols: [['id','ID'],['couponName','券名'],['couponType','类型'],['thresholdAmount','门槛'],['remainStock','余量'],['status','状态']], create: '/operation/coupons' },
  topics: { title: '专题运营', api: '/operation/topics', cols: [['id','ID'],['topicName','专题名'],['mainFlag','主专题'],['startTime','开始'],['endTime','结束'],['status','状态']], create: '/operation/topics' },
  users: { title: '用户与权限', api: '/operation/users', cols: [['id','ID'],['username','账号'],['realName','姓名'],['userType','类型'],['status','状态'],['pointBalance','积分']] },
  logs: { title: '日志与审计', api: '/operation/logs', cols: [['id','ID'],['operator','操作人'],['apiPath','接口'],['result','结果'],['costMs','耗时ms'],['createTime','时间']] },
  faqs: { title: '客服知识库', api: '/ext/faqs', cols: [['id','ID'],['question','问题'],['answer','答案'],['category','分类'],['hitCount','命中']], create: '/ext/faqs' },
  events: { title: '活动日历', api: '/ext/events', cols: [['id','ID'],['eventName','活动'],['startTime','开始'],['endTime','结束'],['place','地点'],['status','状态']], create: '/ext/events' },
  notices: { title: '景区公告', api: '/ext/notices', cols: [['id','ID'],['title','标题'],['spotId','景点'],['topFlag','置顶'],['status','状态']], create: '/ext/notices' },
  complaints: { title: '投诉建议', api: '/ext/complaints', cols: [['id','ID'],['complaintType','类型'],['content','内容'],['status','状态'],['reply','回复']] },
  dashboard: { title: '数据看板', custom: 'dashboard' }
}
const groups = [
  { name: '运营概览', items: [['dashboard','数据看板']] },
  { name: '交易管理', items: [['orders','订单管理'],['verify','扫码核销'],['refunds','退款审批'],['tickets','票种与价格'],['slots','时段与库存']] },
  { name: '内容与资源', items: [['audits','内容审核'],['spots','景点管理'],['resources','资源库'],['sport','赛事活动'],['topics','专题运营']] },
  { name: '运营配置', items: [['merchants','商户与资质'],['coupons','优惠券'],['users','用户与权限'],['logs','日志与审计']] },
  { name: '补充模块', items: [['faqs','客服知识库'],['events','活动日历'],['notices','景区公告'],['complaints','投诉建议']] }
]
const current = computed(() => panels[active.value])
const statusText = { 0:'待支付/待审',1:'待使用/通过',2:'已核销/驳回',3:'已完成',4:'已取消',5:'退款中',6:'已退款' }

async function doLogin() {
  loading.value = true
  try {
    const r = await api.login(loginForm)
    localStorage.setItem('yz_token', r.accessToken)
    token.value = r.accessToken
    me.value = r
    await load()
  } finally { loading.value = false }
}
async function loadMe() {
  if (!token.value) return
  try { me.value = await api.me() } catch { logout() }
}
function logout() { localStorage.removeItem('yz_token'); token.value = ''; me.value = null }
async function load() {
  const p = current.value
  if (!p || !p.api || p.custom) return
  loading.value = true
  try {
    const data = await api.get(p.api, query)
    rows.value = Array.isArray(data) ? data : (data.records || [])
    total.value = data.total || rows.value.length
  } finally { loading.value = false }
}
function switchPanel(key) { active.value = key; rows.value = []; query.pageNum = 1; load(); if (key === 'resources') loadResources(); if (key === 'sport') loadSportData(); if (key === 'dashboard') nextTick(renderCharts) }

// 看板
const overview = ref({}), trend = ref([]), hot = ref([]), funnel = ref([])
const trendChart = ref(), hotChart = ref(), funnelChart = ref()
let charts = []
async function loadDashboard() {
  const [o, t, h, f] = await Promise.all([
    api.get('/analytics/overview'), api.get('/analytics/trend', { days: 30 }),
    api.get('/analytics/hot', { limit: 20 }), api.get('/analytics/funnel')
  ])
  overview.value = o; trend.value = t; hot.value = h; funnel.value = f
  nextTick(renderCharts)
}
function renderCharts() {
  charts.forEach(c => c.dispose()); charts = []
  if (!trendChart.value || !trend.value.length) return
  const axisStyle = { axisLabel:{ color:'#68707c', fontSize:11 }, axisLine:{ lineStyle:{ color:'rgba(31,35,41,.16)' } }, splitLine:{ lineStyle:{ color:'rgba(31,35,41,.07)' } } }
  const tooltip = { backgroundColor:'rgba(255,255,255,.82)', borderColor:'rgba(255,255,255,.7)', textStyle:{ color:'#1f2329', fontSize:12 }, extraCssText:'backdrop-filter:blur(14px);border-radius:12px;box-shadow:0 10px 30px rgba(31,35,41,.12)' }
  const c1 = echarts.init(trendChart.value)
  c1.setOption({ tooltip:{ ...tooltip, trigger:'axis' }, xAxis:{ type:'category', data:trend.value.map(x=>x.date), ...axisStyle }, yAxis:{ type:'value', ...axisStyle }, series:[{ type:'line', smooth:true, data:trend.value.map(x=>x.count), lineStyle:{ color:'#b8352c', width:2 }, itemStyle:{ color:'#b8352c' }, areaStyle:{ color:'rgba(184,53,44,.14)' } }] })
  const c2 = echarts.init(hotChart.value)
  c2.setOption({ tooltip:{ ...tooltip, trigger:'axis' }, xAxis:{ type:'category', data:hot.value.slice(0,10).map(x=>x.name), ...axisStyle, axisLabel:{ color:'#68707c', fontSize:10, interval:0, rotate:22 } }, yAxis:{ type:'value', ...axisStyle }, series:[{ type:'bar', data:hot.value.slice(0,10).map(x=>Number(x.hotScore)), itemStyle:{ color:'#3b6ea8', borderRadius:[6,6,0,0] }, barMaxWidth:22 }] })
  const c3 = echarts.init(funnelChart.value)
  c3.setOption({ tooltip:{ ...tooltip, trigger:'item' }, series:[{ type:'funnel', data:funnel.value.map(x=>({ name:x.stage, value:x.count })), label:{ color:'#68707c', fontSize:11 }, itemStyle:{ borderColor:'rgba(255,255,255,.6)', borderWidth:2 } }] })
  charts = [c1, c2, c3]
}
watch(() => active.value, v => { if (v === 'dashboard') loadDashboard() })

// 审核
const audits = ref({ strategies: [], merchants: [] })
async function loadAudits() { audits.value = await api.get('/operation/audits') }
async function auditStrategy(id, pass) {
  await api.post('/operation/audits/strategies', { id, pass: pass ? 1 : 0, reason: pass ? '内容符合规范' : '内容描述不够清晰，请补充具体游览信息后重新提交' })
  ElMessage.success('审核完成'); loadAudits()
}

// 核销
const verifyForm = reactive({ qrCode: '', verifyType: 1, deviceNo: '' })
const verifyResult = ref(null)
async function doVerify() {
  verifyResult.value = await api.post('/verify/scan', verifyForm, { headers: { 'Idempotency-Key': crypto.randomUUID() } })
  ElMessage.success('核销成功')
}

// 退款审批
async function auditRefund(row, pass) {
  await api.post(`/operation/refunds/${row.id}/audit?pass=${pass}&reason=${encodeURIComponent(pass ? '符合退款规则' : '距离入园时间不足24小时，不符合退款条件')}`)
  ElMessage.success('已处理'); load()
}

// 资源库
const resourceType = ref('spot')
async function loadResources() { rows.value = (await api.get(`/operation/resources/${resourceType.value}`)).records || [] }

// 厂BA / 湘超 赛事活动
const sportList = ref([]), sportOrders = ref([]), sportLoading = ref(false)
async function loadSportData() {
  sportLoading.value = true
  try {
    const [list, orders] = await Promise.all([api.get('/events'), api.get('/events/admin/orders')])
    sportList.value = list || []
    sportOrders.value = orders || []
  } finally { sportLoading.value = false }
}
const resourceCols = computed(() => {
  if (!rows.value.length) return []
  const keys = Object.keys(rows.value[0])
  return [['id','ID'],['name','名称'],['spotName','景点名'],['relicName','文物名称'],['productName','商品名称'],
          ['routeName','线路名'],['projectName','非遗项目'],['level','等级'],['status','状态']].filter(([k]) => keys.includes(k))
})

// 通用表单
const formFields = computed(() => {
  const map = {
    tickets: [['spotId','景点ID','number'],['name','票种','text'],['price','售价','number'],['originalPrice','门市价','number']],
    slots: [['spotId','景点ID','number'],['slotDate','日期 YYYY-MM-DD','text'],['startTime','开始 08:00:00','text'],['endTime','结束 10:00:00','text'],['capacity','容量','number']],
    merchants: [['merchantName','主体名称','text'],['creditCode','统一社会信用代码','text'],['contactName','联系人','text'],['contactPhone','联系电话','text']],
    coupons: [['couponName','券名','text'],['couponType','类型 1满减/2折扣','number'],['thresholdAmount','门槛','number'],['discountAmount','满减额','number'],['totalStock','库存','number'],['startTime','开始 ISO','text'],['endTime','结束 ISO','text']],
    topics: [['topicName','专题名','text'],['mainFlag','主专题 0/1','number'],['startTime','开始 ISO','text'],['endTime','结束 ISO','text'],['intro','介绍','textarea']],
    faqs: [['question','问题','text'],['answer','答案','textarea'],['category','分类','text'],['keywords','关键词','text']],
    events: [['eventName','活动名','text'],['spotId','景点ID','number'],['startTime','开始 ISO','text'],['endTime','结束 ISO','text'],['place','地点','text']],
    notices: [['title','标题','text'],['spotId','景点ID','number'],['content','内容','textarea'],['topFlag','置顶 0/1','number']]
  }
  return map[active.value] || []
})
function openCreate() { Object.keys(form).forEach(k => delete form[k]); formFields.value.forEach(([k,,t]) => form[k] = t === 'number' ? 0 : ''); dialog.value = true }
async function submitForm() {
  const payload = { ...form }
  formFields.value.forEach(([k,,t]) => { if (t === 'number') payload[k] = Number(payload[k]) })
  await api.post(current.value.create, payload)
  ElMessage.success('保存成功'); dialog.value = false; load()
}
async function removeRow(row) {
  await ElMessageBox.confirm('确认删除该记录？', '提示', { type: 'warning' })
  const map = { spots:'spots', resources:'resources' }
  await api.del(`/operation/${map[active.value] || active.value}/${row.id}`)
  ElMessage.success('已删除'); load()
}
onMounted(async () => { await loadMe(); if (token.value) { await load(); loadDashboard() } })
</script>

<template>
  <div v-if="!token" class="login-box">
    <h2 style="margin-top:0;color:#b8352c">云-株洲 · 运营后台</h2>
    <p style="color:#7a8696;font-size:13px">默认账号 admin / 123456，运营 operator，商户 merchant</p>
    <el-input v-model="loginForm.username" placeholder="账号" style="margin-bottom:12px" />
    <el-input v-model="loginForm.password" type="password" placeholder="密码" show-password style="margin-bottom:16px" @keyup.enter="doLogin" />
    <el-button type="primary" style="width:100%;background:#b8352c;border-color:#b8352c" :loading="loading" @click="doLogin">登 录</el-button>
  </div>

  <div v-else class="admin-layout">
    <aside class="sidebar">
      <h2>云-株洲 · 文旅运营</h2>
      <div class="menu">
        <template v-for="g in groups" :key="g.name">
          <div class="item" style="font-size:11px;opacity:.55;cursor:default;padding-top:16px">{{ g.name }}</div>
          <div v-for="[key,label] in g.items" :key="key" class="item" :class="{active:active===key}" @click="switchPanel(key)">{{ label }}</div>
        </template>
      </div>
    </aside>
    <div class="main">
      <header class="header">
        <strong>{{ current?.title }}</strong>
        <div><span style="color:#7a8696;font-size:13px;margin-right:14px">{{ me?.realName || me?.username }}</span><el-button size="small" @click="logout">退出</el-button></div>
      </header>
      <div class="content">
        <!-- 看板 -->
        <template v-if="active==='dashboard'">
          <div class="stat-grid">
            <div class="stat"><div class="num">{{ overview.todayOrders ?? '—' }}</div><div class="label">今日预约量</div></div>
            <div class="stat"><div class="num">{{ overview.todayVerified ?? '—' }}</div><div class="label">今日核销量</div></div>
            <div class="stat"><div class="num">{{ overview.inPark ?? '—' }}</div><div class="label">当前在园估算</div></div>
            <div class="stat"><div class="num">¥{{ overview.todayRevenue ?? '—' }}</div><div class="label">今日营收</div></div>
            <div class="stat"><div class="num">{{ overview.conversionRate ?? '—' }}%</div><div class="label">曝光下单转化率</div></div>
          </div>
          <div class="card" style="margin-top:16px"><div class="chart" ref="trendChart"></div></div>
          <div style="display:grid;grid-template-columns:1fr 1fr;gap:16px">
            <div class="card"><div class="chart" ref="hotChart"></div></div>
            <div class="card"><div class="chart" ref="funnelChart"></div></div>
          </div>
        </template>

        <!-- 核销 -->
        <template v-else-if="active==='verify'">
          <div class="card" style="max-width:520px">
            <el-form label-width="90px">
              <el-form-item label="核销码"><el-input v-model="verifyForm.qrCode" placeholder="16 位核销码" /></el-form-item>
              <el-form-item label="方式"><el-radio-group v-model="verifyForm.verifyType"><el-radio :label="1">扫码</el-radio><el-radio :label="2">手工</el-radio></el-radio-group></el-form-item>
              <el-form-item label="设备号"><el-input v-model="verifyForm.deviceNo" placeholder="可选" /></el-form-item>
              <el-button type="primary" style="background:#b8352c;border-color:#b8352c" @click="doVerify">确认核销</el-button>
            </el-form>
            <el-alert v-if="verifyResult" type="success" :closable="false" style="margin-top:14px" :title="`核销成功：${verifyResult.orderNo}，获得 ${verifyResult.points} 积分`" />
          </div>
        </template>

        <!-- 审核 -->
        <template v-else-if="active==='audits'">
          <div class="card">
            <h3>待审攻略</h3>
            <el-empty v-if="!audits.strategies?.length" description="暂无待审内容" />
            <el-table v-else :data="audits.strategies" size="small">
              <el-table-column prop="id" label="ID" width="70" />
              <el-table-column prop="title" label="标题" />
              <el-table-column prop="authorId" label="作者ID" width="90" />
              <el-table-column label="操作" width="180">
                <template #default="{row}"><el-button size="small" type="success" @click="auditStrategy(row.id,true)">通过</el-button><el-button size="small" type="danger" @click="auditStrategy(row.id,false)">驳回</el-button></template>
              </el-table-column>
            </el-table>
          </div>
          <div class="card">
            <h3>商户资质</h3>
            <el-table :data="audits.merchants" size="small"><el-table-column prop="id" label="ID" width="70"/><el-table-column prop="merchantName" label="主体"/><el-table-column prop="status" label="状态" width="90"/></el-table>
          </div>
        </template>

        <!-- 资源库 -->
        <template v-else-if="active==='resources'">
          <div class="card">
            <el-radio-group v-model="resourceType" @change="loadResources">
              <el-radio-button value="spot">景点</el-radio-button><el-radio-button value="route">线路</el-radio-button>
              <el-radio-button value="ich">非遗</el-radio-button><el-radio-button value="relic">文物</el-radio-button><el-radio-button value="product">文创</el-radio-button>
            </el-radio-group>
            <el-table :data="rows.slice(0,50)" size="small" style="margin-top:12px">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column v-for="[k,l] in resourceCols" :key="k" :prop="k" :label="l" min-width="130" />
            </el-table>
          </div>
        </template>

        <!-- 赛事活动 -->
        <template v-else-if="active==='sport'">
          <div class="card" v-loading="sportLoading">
            <h3>厂BA / 湘超 · 活动与票种</h3>
            <el-table :data="sportList.filter(e => e.id >= 4)" size="small" stripe>
              <el-table-column prop="id" label="ID" width="70" />
              <el-table-column label="封面" width="120">
                <template #default="{row}"><img :src="row.coverUrl" style="width:96px;height:56px;object-fit:cover;border-radius:8px" /></template>
              </el-table-column>
              <el-table-column prop="eventName" label="活动名称" min-width="210" />
              <el-table-column prop="place" label="场馆" width="150" />
              <el-table-column prop="summary" label="简介" min-width="240" show-overflow-tooltip />
              <el-table-column label="票种与余票" min-width="260">
                <template #default="{row}">
                  <span v-for="tk in row.tickets || []" :key="tk.id" style="margin-right:10px">{{ tk.ticketName }} ¥{{ tk.price }}（余 {{ (tk.capacity||0)-(tk.soldCount||0) }}）</span>
                  <span v-if="!row.tickets?.length">—</span>
                </template>
              </el-table-column>
            </el-table>
          </div>
          <div class="card">
            <h3>活动订单</h3>
            <el-table :data="sportOrders" size="small" stripe>
              <el-table-column prop="id" label="ID" width="70" />
              <el-table-column prop="orderNo" label="订单号" width="190" />
              <el-table-column prop="eventName" label="活动" min-width="190" />
              <el-table-column prop="ticketName" label="票种" width="170" />
              <el-table-column prop="quantity" label="票数" width="75" />
              <el-table-column prop="payAmount" label="实付" width="100" />
              <el-table-column prop="qrCode" label="核销码" width="175" />
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{row}">{{ statusText[row.status] ?? row.status }}</template>
              </el-table-column>
            </el-table>
            <el-empty v-if="!sportOrders.length" description="暂无活动订单" />
          </div>
        </template>

        <!-- 退款审批 -->
        <template v-else-if="active==='refunds'">
          <div class="card"><el-table :data="rows" size="small"><el-table-column v-for="[k,l] in current.cols" :key="k" :prop="k" :label="l"/><el-table-column label="操作" width="180"><template #default="{row}"><el-button v-if="row.status===0" size="small" type="success" @click="auditRefund(row,true)">通过</el-button><el-button v-if="row.status===0" size="small" type="danger" @click="auditRefund(row,false)">驳回</el-button></template></el-table-column></el-table></div>
        </template>

        <!-- 通用表格 -->
        <template v-else>
          <div class="card">
            <div style="display:flex;gap:10px;margin-bottom:14px;flex-wrap:wrap">
              <el-input v-model="query.keyword" placeholder="关键词" style="width:220px" @keyup.enter="load" />
              <el-select v-model="query.status" placeholder="状态" style="width:140px" clearable><el-option label="待支付/待审" :value="0"/><el-option label="待使用/通过" :value="1"/><el-option label="已核销" :value="2"/><el-option label="已取消" :value="4"/></el-select>
              <el-button type="primary" style="background:#b8352c;border-color:#b8352c" @click="load">查询</el-button>
              <el-button v-if="current.create" type="success" @click="openCreate">新增</el-button>
            </div>
            <el-table :data="rows" size="small" v-loading="loading" stripe>
              <el-table-column v-for="[k,l] in current.cols || []" :key="k" :prop="k" :label="l" min-width="110">
                <template #default="{row}">{{ k==='status' ? (statusText[row[k]] ?? row[k]) : row[k] }}</template>
              </el-table-column>
            </el-table>
            <el-empty v-if="!rows.length && !loading" description="暂无数据，请调整筛选条件" />
            <el-pagination style="margin-top:14px;justify-content:flex-end" layout="total,prev,pager,next" :total="total" v-model:current-page="query.pageNum" :page-size="query.pageSize" @current-change="load" />
          </div>
        </template>
      </div>
    </div>
  </div>

  <el-dialog v-model="dialog" :title="`新增${current?.title}`" width="520px">
    <el-form label-width="110px">
      <el-form-item v-for="[k,l,t] in formFields" :key="k" :label="l">
        <el-input v-if="t==='textarea'" v-model="form[k]" type="textarea" />
        <el-input v-else v-model="form[k]" :type="t" />
      </el-form-item>
    </el-form>
    <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="submitForm">确定</el-button></template>
  </el-dialog>
</template>
