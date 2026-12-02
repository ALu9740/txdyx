<template>
  <view class="page">
    <nav-bar-back title="发布代取单" />

    <view class="ai-entry" @click="openAssist">
      <view class="ai-entry-left">
        <view class="ai-entry-title">AI 发单助手</view>
        <view class="ai-entry-desc">一句话描述取件信息，自动填表</view>
      </view>
      <view class="ai-entry-action">去描述</view>
    </view>

    <view class="card">
      <view class="section-title">取件信息</view>

      <view class="form-item">
        <view class="form-label">取件驿站</view>
        <picker :range="stationNames" :disabled="!stations.length" @change="onStationChange">
          <view class="picker-value" :class="{ filled: !!stationId }">
            {{ stationName || '请选择驿站' }}
          </view>
        </picker>
        <view v-if="stationsFailed" class="field-tip warn">驿站数据加载失败，请稍后重试</view>
      </view>

      <view class="form-item">
        <view class="form-label">快递取件码</view>
        <input
          class="input"
          v-model="form.pickupCode"
          placeholder="如：菜鸟驿站 3-2-1024"
          placeholder-class="placeholder"
          maxlength="64"
        />
      </view>

      <view class="form-item">
        <view class="form-label">快递描述（选填）</view>
        <input
          class="input"
          v-model="form.expressDesc"
          placeholder="如：中号纸箱，有点重"
          placeholder-class="placeholder"
          maxlength="512"
        />
      </view>
    </view>

    <view class="card">
      <view class="section-title">送达信息</view>

      <view class="form-item">
        <view class="form-label">收货宿舍（依次选择区、楼栋、楼层、房间）</view>
        <view v-if="dormTip" class="dorm-tip">{{ dormTip }}</view>
        <view class="dorm-grid">
          <picker :range="areaNames" :disabled="areasLoading || !areas.length" @change="onAreaChange">
            <view class="dorm-picker" :class="{ filled: !!areaId }">{{ areaName || '宿舍区' }}</view>
          </picker>
          <picker
            :range="buildingNames"
            :disabled="!areaId || !buildings.length"
            @change="onBuildingChange"
          >
            <view class="dorm-picker" :class="{ filled: !!buildingId }">{{ buildingName || '楼栋' }}</view>
          </picker>
          <picker
            :range="floorNames"
            :disabled="!buildingId || !floors.length"
            @change="onFloorChange"
          >
            <view class="dorm-picker" :class="{ filled: !!floorId }">{{ floorName || '楼层' }}</view>
          </picker>
          <picker :range="roomNames" :disabled="!floorId || !rooms.length" @change="onRoomChange">
            <view class="dorm-picker" :class="{ filled: !!roomId }">{{ roomName || '宿舍房间' }}</view>
          </picker>
        </view>
      </view>

      <view class="form-item">
        <view class="form-label">期望送达时间</view>
        <view v-if="assistTimeTip" class="dorm-tip">{{ assistTimeTip }}</view>
        <view class="mode-row">
          <view
            class="mode-chip"
            :class="{ active: deliveryMode === 'now' }"
            @click="deliveryMode = 'now'"
          >立即配送</view>
          <view
            class="mode-chip"
            :class="{ active: deliveryMode === 'reserve' }"
            @click="deliveryMode = 'reserve'"
          >预约配送</view>
        </view>
        <view v-if="deliveryMode === 'now'" class="now-tip">
          骑手预计在 {{ immediateTimeText }} 前送达
        </view>
        <view v-else class="reserve-panel">
          <view class="day-row">
            <view
              v-for="d in dayOptions"
              :key="d.value"
              class="day-chip"
              :class="{ active: reserveDay === d.value, disabled: d.disabled }"
              @click="chooseDay(d)"
            >{{ d.label }}</view>
          </view>
          <picker mode="time" :start="timeStart" end="23:59" @change="onTimeChange">
            <view class="dorm-picker" :class="{ filled: !!reserveTime }">
              {{ reserveTime || '选择送达时间' }}
            </view>
          </picker>
        </view>
      </view>
    </view>

    <view class="card">
      <view class="section-title">赏金</view>
      <view class="quick-row">
        <view
          v-for="q in quickAmounts"
          :key="q"
          class="quick-chip"
          :class="{ active: form.bounty === q }"
          @click="form.bounty = q"
        >{{ Number(q) }} 元</view>
      </view>
      <view class="amount-input-row" :class="{ 'input-error': !!bountyError }">
        <text class="yuan">¥</text>
        <input
          class="amount-input"
          type="digit"
          v-model="form.bounty"
          placeholder="输入赏金金额"
          placeholder-class="amount-placeholder"
        />
      </view>
      <view v-if="bountyError" class="field-tip error">{{ bountyError }}</view>
      <view v-else class="field-tip">赏金从钱包余额扣除，骑手送达确认后结算给骑手</view>
    </view>

    <view
      class="btn-primary submit-btn"
      :class="{ disabled: submitting, invalid: !!bountyError }"
      @click="submit"
    >{{ submitting ? '提交中...' : '发布订单' }}</view>

    <!-- AI 发单助手弹层 -->
    <view v-if="assistVisible" class="assist-mask" @click="closeAssist">
      <view class="assist-sheet" @click.stop>
        <view class="assist-grip"></view>
        <view class="assist-title">AI 发单助手</view>
        <view class="assist-desc">用一句话描述发单需求，AI 帮你填好表单，解析后可再修改</view>
        <textarea
          class="assist-input"
          v-model="assistText"
          :maxlength="200"
          placeholder="例如：帮我从北区菜鸟驿站取 3-2-1024 送到八区1栋3层301，赏金5块，今天下午5点前送到"
          placeholder-class="placeholder"
        />
        <view class="assist-examples">
          <view
            v-for="ex in assistExamples"
            :key="ex"
            class="assist-example"
            @click="assistText = ex"
          >{{ ex }}</view>
        </view>
        <view
          class="btn-primary assist-btn"
          :class="{ disabled: assistParsing || !assistText.trim() }"
          @click="runAssist"
        >{{ assistParsing ? 'AI 解析中...' : '智能解析并填入' }}</view>
      </view>
    </view>

    <!-- 协议签署弹窗：未签署时全屏拦截 -->
    <agreement-modal ref="agreementModal" />
  </view>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import NavBarBack from '../../components/NavBarBack.vue'
import { getStations, createOrder, payOrder } from '../../api/order'
import { orderAssist } from '../../api/ai'
import AgreementModal from '../../components/agreement-modal.vue'
import {
  getUserInfo,
  getDormAreas,
  getDormBuildings,
  getDormFloors,
  getDormRooms
} from '../../api/user'

const quickAmounts = ['2', '3', '5', '8']

const form = reactive({
  pickupCode: '',
  expressDesc: '',
  bounty: ''
})

const submitting = ref(false)

/* ---------- AI 发单助手 ---------- */
const assistVisible = ref(false)
const assistParsing = ref(false)
const assistText = ref('')
const assistTimeTip = ref('')
const assistExamples = [
  '北区菜鸟驿站取 3-2-1024，送八区1栋3层301，5块，下午5点前',
  '帮我从南区菜鸟驿站取件，中号纸箱有点重，送到七区2栋1层102，赏金8元',
  '北门邮政取 8-88，送一区1栋1层101，明天中午之前送到，3 块钱'
]

function openAssist() {
  assistVisible.value = true
}

function closeAssist() {
  if (assistParsing.value) return
  assistVisible.value = false
}

async function runAssist() {
  const text = assistText.value.trim()
  if (!text || assistParsing.value) return
  assistParsing.value = true
  try {
    const vo = await orderAssist(text)
    const filled = await applyAssist(vo || {})
    assistTimeTip.value = vo.timeDesc ? `AI 理解的送达时间：${vo.timeDesc}，请在下方确认选择` : ''
    assistVisible.value = false
    uni.showToast({
      title: filled.length ? `已填入：${filled.join('、')}` : '未识别到有效信息，请手动填写',
      icon: 'none'
    })
  } catch (e) {
    // request 已弹 toast
  } finally {
    assistParsing.value = false
  }
}

// 将解析结果回填表单（宿舍级联需逐级拉取选项）
async function applyAssist(vo) {
  const filled = []
  if (vo.stationId) {
    stationId.value = vo.stationId
    filled.push('驿站')
  }
  if (vo.pickupCode) {
    form.pickupCode = vo.pickupCode
    filled.push('取件码')
  }
  if (vo.expressDesc) {
    form.expressDesc = vo.expressDesc
  }
  if (vo.bounty !== null && vo.bounty !== undefined && vo.bounty !== '') {
    form.bounty = String(vo.bounty)
    filled.push('赏金')
  }
  if (vo.areaId) {
    areaId.value = vo.areaId
    buildings.value = await getDormBuildings(vo.areaId).catch(() => [])
    if (vo.buildingId && buildings.value.length) {
      buildingId.value = vo.buildingId
      floors.value = await getDormFloors(vo.buildingId).catch(() => [])
      if (vo.floorId && floors.value.length) {
        floorId.value = vo.floorId
        rooms.value = await getDormRooms(vo.floorId).catch(() => [])
        if (vo.roomId && rooms.value.length) {
          roomId.value = vo.roomId
          dormTip.value = ''
          filled.push('宿舍')
        }
      }
    }
  }
  return filled
}

/* ---------- 期望送达时间（必填：立即配送 / 预约配送） ---------- */
// 立即配送 = 当前时间往后推 1 小时；预约可选今天/明天/后天，今天从"当前+1小时"起选
const deliveryMode = ref('now')
const reserveDay = ref(0)
const reserveTime = ref('')
const dayOptions = ref([])
const immediateTimeText = ref('')
const immediateCrossDay = ref(false)

const timeStart = computed(() =>
  reserveDay.value === 0 && !immediateCrossDay.value ? immediateTimeText.value : '00:00'
)

const WEEK = ['日', '一', '二', '三', '四', '五', '六']
const DAY_NAMES = ['今天', '明天', '后天']

function pad2(n) {
  return String(n).padStart(2, '0')
}

function formatDateStr(d) {
  return `${d.getFullYear()}-${pad2(d.getMonth() + 1)}-${pad2(d.getDate())}`
}

function buildDayOptions() {
  const now = new Date()
  const deadline = new Date(now.getTime() + 3600 * 1000)
  immediateCrossDay.value = deadline.getDate() !== now.getDate()
  // 跨天时立即配送的截止时刻落在明天，文案需要带"明天"前缀
  immediateTimeText.value = immediateCrossDay.value
    ? `明天 ${pad2(deadline.getHours())}:${pad2(deadline.getMinutes())}`
    : `${pad2(deadline.getHours())}:${pad2(deadline.getMinutes())}`
  const options = []
  for (let i = 0; i <= 2; i++) {
    const d = new Date(now.getTime() + i * 86400000)
    options.push({
      value: i,
      label: `${DAY_NAMES[i]}（周${WEEK[d.getDay()]}）`,
      // 当前+1小时已跨天时，今天不再提供预约
      disabled: i === 0 && immediateCrossDay.value
    })
  }
  dayOptions.value = options
  if (immediateCrossDay.value && reserveDay.value === 0) {
    reserveDay.value = 1
    reserveTime.value = ''
  }
}

function chooseDay(d) {
  if (d.disabled || reserveDay.value === d.value) return
  reserveDay.value = d.value
  // 换日期后时间下限变化，重新选择
  reserveTime.value = ''
}

function onTimeChange(e) {
  reserveTime.value = e.detail.value
}

function buildExpectTime() {
  const now = new Date()
  if (deliveryMode.value === 'now') {
    const d = new Date(now.getTime() + 3600 * 1000)
    return `${formatDateStr(d)}T${pad2(d.getHours())}:${pad2(d.getMinutes())}:00`
  }
  const day = new Date(now.getTime() + reserveDay.value * 86400000)
  return `${formatDateStr(day)}T${reserveTime.value}:00`
}

// 驿站
const stations = ref([])
const stationsFailed = ref(false)
const stationId = ref(null)
const stationNames = computed(() => stations.value.map((s) => s.name))
const stationName = computed(() => stations.value.find((s) => s.id === stationId.value)?.name || '')

// 宿舍级联：区 → 楼栋 → 楼层 → 房间
const areas = ref([])
const buildings = ref([])
const floors = ref([])
const rooms = ref([])
const areasLoading = ref(false)

const areaId = ref(null)
const buildingId = ref(null)
const floorId = ref(null)
const roomId = ref(null)

const areaNames = computed(() => areas.value.map((a) => a.name))
const buildingNames = computed(() => buildings.value.map((b) => b.name))
const floorNames = computed(() => floors.value.map((f) => f.name))
const roomNames = computed(() => rooms.value.map((r) => r.name))

const areaName = computed(() => areas.value.find((a) => a.id === areaId.value)?.name || '')
const buildingName = computed(
  () => buildings.value.find((b) => b.id === buildingId.value)?.name || ''
)
const floorName = computed(() => floors.value.find((f) => f.id === floorId.value)?.name || '')
const roomName = computed(() => rooms.value.find((r) => r.id === roomId.value)?.name || '')

// 赏金实时校验
const bountyError = computed(() => {
  const raw = String(form.bounty).trim()
  if (!raw) return ''
  const n = Number(raw)
  if (isNaN(n)) return '赏金格式不正确'
  if (n <= 0) return '赏金必须大于 0'
  const decimals = raw.split('.')[1]
  if (decimals && decimals.length > 2) return '赏金最多两位小数'
  if (n < 0.01) return '赏金不能低于 0.01 元'
  if (n > 100) return '赏金不能超过 100.00 元'
  return ''
})

// 协议签署弹窗：未签署时全屏拦截
const agreementModal = ref(null)

onShow(() => {
  agreementModal.value?.check()
  loadStations()
  loadAreas()
  buildDayOptions()
  loadMyDorm()
})

async function loadStations() {
  stationsFailed.value = false
  try {
    stations.value = await getStations()
  } catch (e) {
    stationsFailed.value = true
  }
}

async function loadAreas() {
  areasLoading.value = true
  try {
    areas.value = await getDormAreas()
  } catch (e) {
    areas.value = []
  } finally {
    areasLoading.value = false
  }
}

function onStationChange(e) {
  const station = stations.value[Number(e.detail.value)]
  if (!station) return
  stationId.value = station.id
}

function resetCascade() {
  buildingId.value = null
  floorId.value = null
  roomId.value = null
  buildings.value = []
  floors.value = []
  rooms.value = []
}

async function onAreaChange(e) {
  const area = areas.value[Number(e.detail.value)]
  if (!area) return
  areaId.value = area.id
  dormTip.value = ''
  resetCascade()
  try {
    buildings.value = await getDormBuildings(area.id)
  } catch (err) {
    buildings.value = []
  }
}

async function onBuildingChange(e) {
  const building = buildings.value[Number(e.detail.value)]
  if (!building) return
  buildingId.value = building.id
  dormTip.value = ''
  floorId.value = null
  roomId.value = null
  floors.value = []
  rooms.value = []
  try {
    floors.value = await getDormFloors(building.id)
  } catch (err) {
    floors.value = []
  }
}

async function onFloorChange(e) {
  const floor = floors.value[Number(e.detail.value)]
  if (!floor) return
  floorId.value = floor.id
  roomId.value = null
  rooms.value = []
  dormTip.value = ''
  try {
    rooms.value = await getDormRooms(floor.id)
  } catch (err) {
    rooms.value = []
  }
}

/* ---------- 常用宿舍回填（依赖后端 /api/user/me 返回 dormChain 字段） ---------- */
const dormTip = ref('')
const dormFilled = ref(false)

async function loadMyDorm() {
  // 已回填过或用户已手动选择房间时不再覆盖
  if (dormFilled.value || roomId.value) return
  try {
    const info = await getUserInfo()
    const chain = info && info.dormChain
    if (!Array.isArray(chain) || chain.length < 4) return
    const area = chain.find((n) => n.level === 1)
    const building = chain.find((n) => n.level === 2)
    const floor = chain.find((n) => n.level === 3)
    const room = chain.find((n) => n.level === 4)
    if (!area || !building || !floor || !room) return
    areaId.value = area.id
    buildings.value = await getDormBuildings(area.id).catch(() => [])
    buildingId.value = building.id
    floors.value = await getDormFloors(building.id).catch(() => [])
    floorId.value = floor.id
    rooms.value = await getDormRooms(floor.id).catch(() => [])
    roomId.value = room.id
    dormFilled.value = true
    dormTip.value = `已为你填入常用宿舍${info.dormPath ? '：' + info.dormPath : ''}，可点击修改`
  } catch (e) {
    // 接口失败或字段未就绪时静默跳过，不影响下单
  }
}

function onRoomChange(e) {
  const room = rooms.value[Number(e.detail.value)]
  if (!room) return
  roomId.value = room.id
  dormTip.value = ''
}

async function submit() {
  if (submitting.value) return
  if (!stationId.value) {
    uni.showToast({ title: '请选择取件驿站', icon: 'none' })
    return
  }
  if (!form.pickupCode.trim()) {
    uni.showToast({ title: '请填写快递取件码', icon: 'none' })
    return
  }
  if (!roomId.value) {
    uni.showToast({ title: '请选择收货宿舍（到房间）', icon: 'none' })
    return
  }
  if (deliveryMode.value === 'reserve' && !reserveTime.value) {
    uni.showToast({ title: '请选择预约送达时间', icon: 'none' })
    return
  }
  if (!form.bounty.trim()) {
    uni.showToast({ title: '请输入赏金金额', icon: 'none' })
    return
  }
  if (bountyError.value) {
    uni.showToast({ title: bountyError.value, icon: 'none' })
    return
  }
  submitting.value = true
  let orderNo = ''
  try {
    const data = await createOrder({
      stationId: stationId.value,
      pickupCode: form.pickupCode.trim(),
      expressDesc: form.expressDesc.trim() || undefined,
      dormRoomId: roomId.value,
      bounty: Number(form.bounty),
      expectTime: buildExpectTime()
    })
    orderNo = data?.orderNo || ''
  } catch (e) {
    submitting.value = false
    return
  }
  // 下单成功，引导支付（赏金托管到平台，待接单）
  const confirmed = await new Promise((resolve) => {
    uni.showModal({
      title: '订单已创建',
      content: '请完成支付',
      confirmText: '去支付',
      cancelText: '稍后再说',
      success: (res) => resolve(!!res.confirm)
    })
  })
  if (!confirmed) {
    submitting.value = false
    uni.redirectTo({ url: `/pages/order/detail?orderNo=${orderNo}` })
    return
  }
  try {
    await payOrder(orderNo)
    submitting.value = false
    uni.showToast({ title: '支付成功', icon: 'success' })
    setTimeout(() => {
      uni.redirectTo({ url: `/pages/order/detail?orderNo=${orderNo}` })
    }, 600)
  } catch (e) {
    submitting.value = false
    // 余额不足等场景：留在详情页，用户可充值后再支付
    uni.redirectTo({ url: `/pages/order/detail?orderNo=${orderNo}` })
  }
}
</script>

<style scoped>
/* AI 发单助手入口：浅蓝底卡片 */
.ai-entry {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 20rpx 24rpx 0;
  padding: 24rpx 28rpx;
  border-radius: 24rpx;
  background: var(--brand-weak);
}

.ai-entry-title {
  font-size: 30rpx;
  font-weight: 600;
  color: var(--brand-weak-ink);
}

.ai-entry-desc {
  margin-top: 6rpx;
  font-size: 24rpx;
  color: var(--text-2);
}

.ai-entry-action {
  padding: 12rpx 28rpx;
  border-radius: 999rpx;
  background: var(--brand-strong);
  color: #ffffff;
  font-size: 26rpx;
  font-weight: 500;
}

/* AI 弹层：底部圆角面板（浮层允许阴影） */
.assist-mask {
  position: fixed;
  inset: 0;
  background: var(--mask);
  z-index: 999;
  display: flex;
  align-items: flex-end;
}

.assist-sheet {
  width: 100%;
  background: var(--card);
  border-radius: 40rpx 40rpx 0 0;
  padding: 20rpx 32rpx calc(40rpx + env(safe-area-inset-bottom));
  box-shadow: 0 -8rpx 40rpx rgba(17, 24, 39, 0.12);
  box-sizing: border-box;
}

.assist-grip {
  width: 72rpx;
  height: 8rpx;
  border-radius: 4rpx;
  background: var(--card-edge);
  margin: 0 auto 24rpx;
}

.assist-title {
  font-size: 34rpx;
  font-weight: 600;
  color: var(--text-1);
}

.assist-desc {
  margin-top: 8rpx;
  font-size: 24rpx;
  color: var(--text-2);
}

.assist-input {
  width: 100%;
  height: 180rpx;
  margin-top: 24rpx;
  padding: 20rpx 24rpx;
  border: 2rpx solid var(--card-edge);
  border-radius: 20rpx;
  font-size: 28rpx;
  color: var(--text-1);
  background: var(--divider);
  box-sizing: border-box;
}

.assist-examples {
  display: flex;
  flex-direction: column;
  gap: 14rpx;
  margin-top: 20rpx;
}

.assist-example {
  padding: 16rpx 22rpx;
  border-radius: 16rpx;
  background: var(--bg);
  color: var(--text-2);
  font-size: 24rpx;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.assist-btn {
  margin-top: 32rpx;
}

.assist-btn.disabled {
  background: var(--text-4);
  pointer-events: none;
}

.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: var(--text-1);
  margin-bottom: 8rpx;
}

.form-item {
  margin-top: 28rpx;
}

.form-item:first-of-type {
  margin-top: 16rpx;
}

.form-label {
  font-size: 24rpx;
  color: var(--text-2);
  margin-bottom: 12rpx;
}

.input {
  height: 80rpx;
  border: 2rpx solid var(--card-edge);
  border-radius: 14rpx;
  padding: 0 24rpx;
  font-size: 28rpx;
  color: var(--text-1);
  background: var(--card);
  box-sizing: border-box;
}

.placeholder {
  color: var(--text-4);
}

.picker-value {
  height: 80rpx;
  line-height: 80rpx;
  padding: 0 24rpx;
  border: 2rpx solid var(--card-edge);
  border-radius: 14rpx;
  font-size: 28rpx;
  color: var(--text-4);
  background: var(--card);
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  box-sizing: border-box;
}

.picker-value.filled {
  border-color: var(--brand);
  color: var(--text-1);
}

.dorm-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16rpx;
}

.mode-row {
  display: flex;
  gap: 16rpx;
}

.mode-chip {
  flex: 1;
  height: 76rpx;
  border-radius: 14rpx;
  border: 2rpx solid var(--card-edge);
  color: var(--text-2);
  font-size: 28rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--card);
}

.mode-chip.active {
  border-color: var(--brand);
  color: var(--brand);
  background: var(--brand-weak);
  font-weight: 500;
}

.now-tip {
  margin-top: 16rpx;
  padding: 16rpx 20rpx;
  border-radius: 14rpx;
  background: var(--brand-weak);
  color: var(--brand);
  font-size: 24rpx;
}

.reserve-panel {
  margin-top: 16rpx;
}

.day-row {
  display: flex;
  gap: 14rpx;
}

.day-chip {
  flex: 1;
  height: 64rpx;
  border-radius: 12rpx;
  border: 2rpx solid var(--card-edge);
  color: var(--text-2);
  font-size: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--card);
  box-sizing: border-box;
}

.day-chip.active {
  border-color: var(--brand-weak);
  color: var(--brand-weak-ink);
  background: var(--brand-weak);
  font-weight: 500;
}

.day-chip.disabled {
  color: var(--text-4);
  background: var(--bg);
  border-color: var(--divider);
}

.reserve-panel picker {
  margin-top: 16rpx;
  display: block;
}

.dorm-tip {
  font-size: 24rpx;
  color: var(--brand-weak-ink);
  background: var(--brand-weak);
  border-radius: 12rpx;
  padding: 12rpx 18rpx;
  margin-bottom: 12rpx;
}

.dorm-picker {
  height: 76rpx;
  line-height: 76rpx;
  padding: 0 20rpx;
  border: 2rpx solid var(--card-edge);
  border-radius: 14rpx;
  color: var(--text-2);
  font-size: 26rpx;
  background: var(--card);
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  box-sizing: border-box;
}

.dorm-picker.filled {
  border-color: var(--brand);
  color: var(--text-1);
}

.quick-row {
  display: flex;
  gap: 16rpx;
  margin-top: 16rpx;
}

.quick-chip {
  flex: 1;
  height: 64rpx;
  border-radius: 12rpx;
  background: var(--bg);
  color: var(--text-2);
  font-size: 26rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid transparent;
}

.quick-chip.active {
  background: var(--brand-weak);
  color: var(--brand-weak-ink);
  border-color: var(--brand-weak);
  font-weight: 500;
}

.amount-input-row {
  display: flex;
  align-items: center;
  border: 1px solid var(--card-edge);
  border-radius: 12rpx;
  padding: 0 24rpx;
  margin-top: 24rpx;
  height: 88rpx;
}

.yuan {
  font-size: 34rpx;
  font-weight: 600;
  color: var(--text-1);
  margin-right: 16rpx;
}

.amount-input {
  flex: 1;
  height: 100%;
  font-size: 34rpx;
  font-weight: 600;
  color: var(--text-1);
}

.amount-placeholder {
  color: var(--text-4);
  font-weight: 400;
}

.field-tip {
  font-size: 24rpx;
  color: var(--text-2);
  margin-top: 14rpx;
}

.field-tip.error {
  color: var(--bad);
}

.field-tip.warn {
  color: var(--warn);
  margin-top: 12rpx;
}

.input-error {
  border-color: var(--bad);
}

.submit-btn {
  margin: 8rpx 24rpx 48rpx;
}

.submit-btn.invalid {
  background: var(--text-4);
  color: #ffffff;
}

.submit-btn.disabled {
  opacity: 0.6;
  pointer-events: none;
}
</style>
