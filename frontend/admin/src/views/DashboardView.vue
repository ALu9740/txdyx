<template>
  <div class="dashboard">
    <!-- 加载中：自摆骨架（6 指标卡 + 3 图表大块），dash 统计返回前占位 -->
    <div v-if="!dashLoaded" class="dash-skeleton skeleton">
      <div class="sk sk-stat" v-for="i in 6" :key="i" />
      <div class="sk sk-chart" v-for="i in 3" :key="i" />
    </div>
    <template v-else>
    <!-- 标题行：问候 + 日期（h1），右侧时钟 -->
    <div class="page-head">
      <div class="page-head-left">
        <h1 class="greeting">{{ greeting }}，{{ auth.nickname || '管理员' }}</h1>
        <div class="date-line">{{ dateText }} · 同学带一下运营数据总览</div>
      </div>
      <div class="page-head-right">
        <div class="clock-time">{{ clock }}</div>
        <div class="clock-week">星期{{ weekday }}</div>
      </div>
    </div>

    <!-- 核心指标：一个容器按 1px 分隔，色彩即语义 -->
    <el-card class="stat-strip" :body-style="{ padding: '18px 0' }">
      <div class="stat-grid">
        <div class="stat-cell" v-for="card in statCards" :key="card.label">
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-num" :style="{ color: card.color }">{{ card.value }}</div>
        </div>
      </div>
    </el-card>

    <!-- 图表 -->
    <el-row :gutter="16">
      <el-col :span="14">
        <el-card>
          <template #header>近 7 日订单趋势</template>
          <div v-if="dash" ref="trendEl" class="chart chart-lg"></div>
          <el-empty v-else :description="emptyTip" :image-size="80" />
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card>
          <template #header>订单状态分布</template>
          <div v-if="dash" ref="statusEl" class="chart chart-lg"></div>
          <el-empty v-else :description="emptyTip" :image-size="80" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="mt16">
      <el-col :span="12">
        <el-card>
          <template #header>驿站单量 TOP5</template>
          <div v-if="dash" ref="stationEl" class="chart"></div>
          <el-empty v-else :description="emptyTip" :image-size="80" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>骑手完成排行 TOP5</template>
          <div v-if="dash" ref="riderEl" class="chart"></div>
          <el-empty v-else :description="emptyTip" :image-size="80" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 智能问数：自然语言 → 只读 SQL → 结果 + 总结 -->
    <el-card shadow="never" class="mt16">
      <template #header>智能问数</template>
      <div class="ask-bar">
        <el-input
          v-model="question"
          placeholder="用自然语言问运营数据，如：近 7 天哪个驿站的订单量最多？"
          clearable
          :disabled="asking"
          @keyup.enter="ask"
        />
        <el-button type="primary" :loading="asking" @click="ask">问一下</el-button>
      </div>
      <div class="ask-examples">
        <span
          v-for="q in askExamples"
          :key="q"
          class="ask-chip"
          @click="askExample(q)"
        >{{ q }}</span>
      </div>
      <div v-if="answer" class="ask-result">
        <div class="ask-summary">{{ answer.summary }}</div>
        <el-table :data="answer.rows" size="small" max-height="320" class="ask-table">
          <el-table-column
            v-for="col in answer.columns"
            :key="col"
            :prop="col"
            :label="col"
            min-width="120"
            show-overflow-tooltip
          />
        </el-table>
        <div class="ask-sql">SQL：{{ answer.sql }}</div>
      </div>
    </el-card>
    </template>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'
import { useAuthStore } from '../stores/auth'
import { adminOrderStats, adminDashboardStats } from '../api/order'
import { aiDataQuery } from '../api/ai'
import { useTheme } from '../composables/useTheme'

const auth = useAuthStore()
const { effectiveDark } = useTheme()
const stats = ref({})
const dash = ref(null)
const dashLoaded = ref(false)
const emptyTip = '暂无数据'

/* ---------- 智能问数 ---------- */
const question = ref('')
const asking = ref(false)
const answer = ref(null)
const askExamples = [
  '近 7 天哪个驿站的订单量最多？',
  '今天的完成订单和成交额是多少？',
  '本月新注册用户有多少？',
  '待审核的骑手有几人？'
]

function askExample(q) {
  if (asking.value) return
  question.value = q
  ask()
}

async function ask() {
  const q = question.value.trim()
  if (!q || asking.value) return
  asking.value = true
  try {
    answer.value = await aiDataQuery(q)
  } catch (e) {
    // request 已弹错误提示，保留上次结果
  } finally {
    asking.value = false
  }
}

/* ---------- 语义色板：同一信息全站同色（指标卡 / 趋势图 / 状态分布图共用同一来源） ----------
 * 色值从设计令牌实时读取（getComputedStyle），暗色主题下自动提亮一档：
 * 蓝 = 量级统计（新增订单、驿站单量）
 * 深绿 = 正向结果（完成订单、成交额、骑手完成量）
 * 琥珀 = 需要用户行动的待办（待支付）
 * 深蓝 = 等待响应（待接单）
 * 青 = 流程流转中（已接单 / 配送中）
 * 灰 = 终止态或无数据（已取消、空值）
 */
function token(name) {
  return getComputedStyle(document.documentElement).getPropertyValue(name).trim()
}

function palette() {
  return {
    created: token('--brand'),
    completed: token('--success'),
    amount: token('--success'),
    pendingPay: token('--warning'),
    pendingAccept: token('--brand-strong'),
    processing: token('--cyan'),
    neutral: token('--ink-3'),
    axis: token('--sheet-edge-2'),
    label: token('--ink-2')
  }
}

// 订单状态色：与指标卡同状态严格同色，状态分布环图直接引用
function statusColors() {
  const p = palette()
  return {
    0: p.pendingPay,
    1: p.created,
    2: p.processing,
    3: p.processing,
    4: p.completed,
    5: p.completed,
    6: p.neutral
  }
}

/* ---------- 实时时钟 ---------- */
const clock = ref('')
const dateText = ref('')
const weekday = ref('')
const WEEK = ['日', '一', '二', '三', '四', '五', '六']
let clockTimer = null

function pad(n) {
  return String(n).padStart(2, '0')
}

function tickClock() {
  const now = new Date()
  clock.value = `${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`
  dateText.value = `${now.getFullYear()} 年 ${now.getMonth() + 1} 月 ${now.getDate()} 日`
  weekday.value = WEEK[now.getDay()]
}

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '凌晨好'
  if (h < 12) return '上午好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

const statCards = computed(() => {
  // 显式依赖主题：切换暗色时色板随令牌刷新（palette 读 CSS 变量本身无响应性）
  effectiveDark.value
  const p = palette()
  return [
  {
    label: '今日新增订单',
    value: num(stats.value.todayOrders),
    color: colorOf(stats.value.todayOrders, p.created)
  },
  {
    label: '今日完成',
    value: num(stats.value.todayCompleted),
    color: colorOf(stats.value.todayCompleted, p.completed)
  },
  {
    label: '今日成交额',
    value: stats.value.todayAmount == null ? '-' : '¥' + Number(stats.value.todayAmount).toFixed(2),
    color: colorOf(stats.value.todayAmount, p.amount)
  },
  {
    label: '待支付',
    value: num(stats.value.pendingPay),
    color: colorOf(stats.value.pendingPay, p.pendingPay)
  },
  {
    label: '待接单',
    value: num(stats.value.pendingAccept),
    color: colorOf(stats.value.pendingAccept, p.pendingAccept)
  },
  {
    label: '进行中',
    value: num(stats.value.processing),
    color: colorOf(stats.value.processing, p.processing)
  }
  ]
})

function num(v) {
  return v === null || v === undefined ? '-' : Number(v)
}

// 无数据时数字转灰，颜色本身也在传达"有无数据"
function colorOf(v, color) {
  return v === null || v === undefined ? token('--ink-3') : color
}

/* ---------- 图表 ---------- */
const trendEl = ref(null)
const statusEl = ref(null)
const stationEl = ref(null)
const riderEl = ref(null)
const chartInstances = []

// hex → rgba：面积填充用色板色 + 透明度，暗色下随令牌自动适配
function rgba(hex, a) {
  const v = hex.replace('#', '')
  const n = parseInt(v.length === 3 ? v.replace(/(.)/g, '$1$1') : v, 16)
  return `rgba(${(n >> 16) & 255}, ${(n >> 8) & 255}, ${n & 255}, ${a})`
}

function mountChart(el, option) {
  if (!el) return
  const chart = echarts.init(el)
  chart.setOption(option)
  // init 时容器尺寸未稳定会得到 0 尺寸画布，立即校准一次
  chart.resize()
  chartInstances.push(chart)
}

function renderTrend() {
  const p = palette()
  const trend = dash.value?.trend || []
  const dates = trend.map((t) => t.date)
  mountChart(trendEl.value, {
    tooltip: {
      trigger: 'axis',
      formatter(params) {
        const byAxis = { created: 0, completed: 0, amount: 0 }
        trend.forEach((t) => {
          if (t.date === params[0].axisValue) {
            byAxis.created = t.created
            byAxis.completed = t.completed
            byAxis.amount = t.amount
          }
        })
        return [
          `<b>${params[0].axisValue}</b>`,
          `<span style="color:${p.created}">●</span> 新增订单：${byAxis.created} 单`,
          `<span style="color:${p.completed}">●</span> 完成订单：${byAxis.completed} 单`,
          `<span style="color:${p.amount}">●</span> 完成成交额：¥${Number(byAxis.amount || 0).toFixed(2)}`
        ].join('<br/>')
      }
    },
    legend: { data: ['新增订单', '完成订单'], top: 0, textStyle: { color: p.label } },
    grid: { left: 40, right: 24, top: 36, bottom: 28 },
    xAxis: { type: 'category', data: dates, boundaryGap: false, axisLabel: { color: p.label } },
    yAxis: {
      type: 'value',
      minInterval: 1,
      axisLabel: { color: p.label },
      splitLine: { lineStyle: { color: p.axis } }
    },
    series: [
      {
        name: '新增订单',
        type: 'line',
        smooth: false,
        showSymbol: false,
        data: trend.map((t) => t.created),
        itemStyle: { color: p.created },
        lineStyle: { width: 2, color: p.created },
        areaStyle: { color: rgba(p.created, 0.08) }
      },
      {
        name: '完成订单',
        type: 'line',
        smooth: false,
        showSymbol: false,
        data: trend.map((t) => t.completed),
        itemStyle: { color: p.completed },
        lineStyle: { width: 2, color: p.completed },
        areaStyle: { color: rgba(p.completed, 0.08) }
      }
    ]
  })
}

function renderStatus() {
  const colors = statusColors()
  const dist = dash.value?.statusDistribution || []
  const data = dist.map((d) => ({
    name: d.statusName,
    value: d.count,
    itemStyle: { color: colors[d.status] ?? token('--ink-3') }
  }))
  mountChart(statusEl.value, {
    tooltip: { trigger: 'item', formatter: '{b}：{c} 单（{d}%）' },
    // 图例自身携带数值：图例即数据表
    legend: {
      orient: 'vertical',
      right: 8,
      top: 'center',
      itemWidth: 12,
      itemHeight: 12,
      textStyle: { color: token('--ink-2') },
      formatter: (name) => {
        const hit = data.find((d) => d.name === name)
        return `${name} ${hit ? hit.value : 0}`
      }
    },
    series: [
      {
        type: 'pie',
        radius: ['60%', '72%'],
        center: ['36%', '50%'],
        avoidLabelOverlap: true,
        label: { show: false },
        data
      }
    ]
  })
}

function renderBar(el, rows, nameKey, color) {
  const p = palette()
  const names = rows.map((r) => r[nameKey] || '-')
  const values = rows.map((r) => r.count)
  mountChart(el, {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, formatter: '{b}<br/>完成订单：{c} 单' },
    grid: { left: 40, right: 24, top: 30, bottom: 30 },
    xAxis: {
      type: 'category',
      data: names,
      axisLabel: { interval: 0, width: 90, overflow: 'truncate', color: p.label }
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      axisLabel: { color: p.label },
      splitLine: { lineStyle: { color: p.axis } }
    },
    series: [
      {
        type: 'bar',
        barWidth: '42%',
        data: values,
        itemStyle: { borderRadius: 0, color },
        label: { show: true, position: 'top', color: p.label }
      }
    ]
  })
}

function renderCharts() {
  const p = palette()
  renderTrend()
  renderStatus()
  // 驿站柱 = 蓝（量级对比）；骑手柱 = 深绿（完成语义，与趋势图完成线同色）
  renderBar(stationEl.value, dash.value?.stationRank || [], 'stationName', p.created)
  renderBar(riderEl.value, dash.value?.riderRank || [], 'nickname', p.completed)
}

/* 主题切换时：图表重新渲染（色板/轴线/图例文字全部随令牌刷新） */
watch(effectiveDark, () => {
  if (!dash.value) return
  chartInstances.forEach((c) => c.dispose())
  chartInstances.length = 0
  nextTick(() => renderCharts())
})

function resizeAll() {
  chartInstances.forEach((c) => c.resize())
}

onMounted(() => {
  tickClock()
  clockTimer = setInterval(tickClock, 1000)
  window.addEventListener('resize', resizeAll)

  adminOrderStats()
    .then((data) => {
      stats.value = data || {}
    })
    .catch(() => {})

  adminDashboardStats()
    .then((data) => {
      dash.value = data || null
    })
    .catch(() => {
      dash.value = null
    })
    .finally(() => {
      dashLoaded.value = true
      // 图表渲染严格后置于骨架切回真实 DOM 之后（双跳：patch 完成且过渡首帧后，
      // 容器尺寸稳定），修复离开看板再返回时图表容器仍处骨架分支导致 init 落空的竞态
      nextTick(() => nextTick(() => { if (dash.value) renderCharts() }))
    })
})

onBeforeUnmount(() => {
  if (clockTimer) clearInterval(clockTimer)
  window.removeEventListener('resize', resizeAll)
  chartInstances.forEach((c) => c.dispose())
  chartInstances.length = 0
})
</script>

<style scoped>
/* 标题行：平铺在内页上，h1 即页面问题 */
.page-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
}

.greeting {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: var(--ink);
}

.date-line {
  margin-top: 6px;
  font-size: 14px;
  color: var(--ink-3);
}

.page-head-right {
  text-align: right;
}

.clock-time {
  font-size: 28px;
  font-weight: 600;
  font-variant-numeric: tabular-nums;
  letter-spacing: 1px;
  line-height: 1.1;
  color: var(--ink);
}

.clock-week {
  margin-top: 4px;
  font-size: 12px;
  color: var(--ink-3);
}

/* 指标带：一个容器按 1px 分隔成六等份，标签在上、数值在下 */
.stat-strip {
  margin-bottom: 16px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
}

.stat-cell {
  padding: 2px 20px;
  border-left: 1px solid var(--sheet-edge-2);
  min-width: 0;
}

.stat-cell:first-child {
  border-left: none;
}

.stat-label {
  font-size: 12px;
  color: var(--ink-3);
  white-space: nowrap;
}

.stat-num {
  margin-top: 8px;
  font-size: 24px;
  font-weight: 600;
  font-variant-numeric: tabular-nums;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.mt16 {
  margin-top: 16px;
}

/* 加载骨架：指标带 6 列 + 图表整行大块，外层 .skeleton 提供扫光 */
.dash-skeleton {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 16px;
}

.sk-stat {
  height: 80px;
  border-radius: 12px;
}

.sk-chart {
  grid-column: 1 / -1;
  height: 300px;
  border-radius: 12px;
}

/* 智能问数 */
.ask-bar {
  display: flex;
  gap: 12px;
}

.ask-examples {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
}

.ask-chip {
  padding: 4px 12px;
  border: 1px solid var(--sheet-edge);
  border-radius: 999px;
  font-size: 12px;
  color: var(--ink-2);
  cursor: pointer;
  user-select: none;
}

.ask-chip:hover {
  border-color: var(--el-color-primary-light-5);
  color: var(--brand);
}

.ask-result {
  margin-top: 16px;
}

.ask-summary {
  padding: 12px 16px;
  border-radius: 8px;
  background: var(--frame);
  color: var(--ink);
  font-size: 14px;
  line-height: 1.8;
  margin-bottom: 12px;
}

.ask-sql {
  margin-top: 8px;
  font-family: 'JetBrains Mono', Consolas, monospace;
  font-size: 12px;
  color: var(--ink-3);
  word-break: break-all;
}

.chart {
  height: 300px;
  width: 100%;
}

.chart-lg {
  height: 320px;
}

/* 手机：指标带两列一组，避免六列挤压 */
@media (max-width: 768px) {
  .stat-grid {
    grid-template-columns: repeat(2, 1fr);
    row-gap: 16px;
  }

  .stat-cell {
    border-left: none;
    padding: 0 16px;
  }

  .dash-skeleton {
    grid-template-columns: repeat(2, 1fr);
  }

  .clock-time {
    font-size: 20px;
  }
}
</style>
