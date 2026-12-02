<template>
  <view class="page">
    <nav-bar-back title="订单详情" />

    <!-- 首屏骨架：状态卡/订单信息行/进度节点换灰块 -->
    <view v-if="!loaded" class="skeleton">
      <view class="status-card">
        <view class="status-row">
          <view class="sk sk-st-name"></view>
          <view class="sk sk-st-amount"></view>
        </view>
        <view class="sk sk-st-no"></view>
      </view>
      <view class="card">
        <view v-for="i in 5" :key="i" class="info-row">
          <view class="sk sk-label"></view>
          <view class="sk sk-value"></view>
        </view>
      </view>
      <view class="card">
        <view class="sk sk-sec-title"></view>
        <view v-for="i in 4" :key="i" class="tl-item">
          <view class="sk sk-tl-dot"></view>
          <view class="sk sk-tl-label"></view>
        </view>
      </view>
    </view>

    <template v-else>
    <view class="status-card">
      <view class="status-row">
        <view class="status-name" :class="`t-${detail.status}`">{{ detail.statusName || '-' }}</view>
        <view class="status-amount">¥{{ Number(detail.bounty || 0).toFixed(2) }}</view>
      </view>
      <view class="order-no" @click="copyOrderNo">
        订单号 {{ detail.orderNo }}
        <text class="copy">复制</text>
      </view>
    </view>

    <view class="card">
      <view class="info-row">
        <text class="info-label">取件驿站</text>
        <text class="info-value">{{ detail.stationName || '-' }}</text>
      </view>
      <view class="info-row" v-if="detail.pickupCode">
        <text class="info-label">取件码</text>
        <text class="info-value strong">{{ detail.pickupCode }}</text>
      </view>
      <view class="info-row">
        <text class="info-label">送达地址</text>
        <text class="info-value">{{ detail.deliveryAddress || '-' }}</text>
      </view>
      <view class="info-row" v-if="detail.expressDesc">
        <text class="info-label">快递描述</text>
        <text class="info-value">{{ detail.expressDesc }}</text>
      </view>
      <view class="info-row" v-if="detail.expectTime">
        <text class="info-label">期望送达</text>
        <text class="info-value">{{ formatTime(detail.expectTime) }}</text>
      </view>
      <view class="info-row">
        <text class="info-label">发单人</text>
        <text class="info-value">{{ detail.userNickname || '-' }}</text>
      </view>
      <view class="info-row">
        <text class="info-label">接单骑手</text>
        <text class="info-value">{{ detail.riderNickname || '暂无' }}</text>
      </view>
      <view class="info-row" v-if="detail.cancelReason">
        <text class="info-label">取消原因</text>
        <text class="info-value danger">{{ detail.cancelReason }}</text>
      </view>
    </view>

    <view class="card" v-if="timeline.length">
      <view class="section-title">订单进度</view>
      <view class="timeline">
        <view v-for="t in timeline" :key="t.label" class="tl-item">
          <view class="tl-dot" :class="{ done: !!t.time }"></view>
          <view class="tl-body">
            <view class="tl-label" :class="{ done: !!t.time }">{{ t.label }}</view>
            <view class="tl-time">{{ t.time ? formatTime(t.time) : '未到达' }}</view>
          </view>
        </view>
      </view>
    </view>

    <view class="card" v-if="detail.photos && detail.photos.length">
      <view class="section-title">照片凭证</view>
      <view class="photo-group">
        <view v-for="p in detail.photos" :key="p.url" class="photo-item">
          <image
            class="photo img-in"
            :class="{ 'img-loaded': !!photoLoaded[p.url] }"
            :src="p.url"
            mode="aspectFill"
            @load="photoLoaded[p.url] = true"
            @click="previewPhoto(p.url)"
          />
          <view class="photo-type">{{ p.type === 1 ? '取件照' : '送达照' }}</view>
        </view>
      </view>
    </view>

    <view v-if="actions.length" class="action-bar">
      <view
        v-for="a in actions"
        :key="a.key"
        class="action-btn"
        :class="[a.type, { disabled: acting }]"
        @click="a.handler"
      >{{ a.label }}</view>
    </view>
    </template>

    <cancel-reason-popup
      ref="cancelPopupRef"
      :show="cancelShow"
      :paid="detail.status === 1"
      @update:show="(v) => (cancelShow = v)"
      @confirm="onCancelConfirm"
    />
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import NavBarBack from '../../components/NavBarBack.vue'
import CancelReasonPopup from '../../components/cancel-reason-popup.vue'
import {
  getOrderDetail,
  payOrder,
  cancelOrder,
  confirmOrder,
  abandonOrder,
  pickupOrder,
  deliverOrder,
  uploadOrderPhoto
} from '../../api/order'
import { getAuth } from '../../utils/auth'

const orderNo = ref('')
const detail = ref({})
const acting = ref(false)
// 首屏骨架：订单详情首次拉取结束（成功或失败）前显示占位块
const loaded = ref(false)
// 订单照片模糊渐显（按 url 记录已加载）
const photoLoaded = ref({})

const myId = computed(() => String(getAuth().userId || ''))
const isOwner = computed(
  () => !!detail.value.ownerUserId && String(detail.value.ownerUserId) === myId.value
)
const isRider = computed(
  () => !!detail.value.orderRiderId && String(detail.value.orderRiderId) === myId.value
)

const timeline = computed(() => {
  const d = detail.value
  return [
    { label: '订单创建', time: d.createTime },
    { label: '支付赏金', time: d.payTime },
    { label: '骑手接单', time: d.acceptTime },
    { label: '已取件', time: d.pickupTime },
    { label: '已送达', time: d.deliverTime },
    { label: '订单完成', time: d.completeTime },
    { label: '订单取消', time: d.cancelTime }
  ].filter((t) => t.label !== '订单取消' || !!t.time)
})

const actions = computed(() => {
  const s = detail.value.status
  const list = []
  if (isOwner.value && s === 0) {
    list.push({ key: 'pay', label: '去支付', type: 'primary', handler: handlePay })
    list.push({ key: 'cancel', label: '取消订单', type: 'plain', handler: handleCancel })
  } else if (isOwner.value && s === 1) {
    list.push({ key: 'cancel', label: '取消订单', type: 'plain', handler: handleCancel })
  } else if (isOwner.value && s === 4) {
    list.push({ key: 'confirm', label: '确认完成', type: 'primary', handler: handleConfirm })
  } else if (isRider.value && s === 2) {
    list.push({ key: 'pickup', label: '上传取件照', type: 'primary', handler: handlePickup })
    list.push({ key: 'abandon', label: '放弃接单', type: 'plain', handler: handleAbandon })
  } else if (isRider.value && s === 3) {
    list.push({ key: 'deliver', label: '上传送达照', type: 'primary', handler: handleDeliver })
  }
  return list
})

onLoad((options) => {
  orderNo.value = options.orderNo || ''
})

onShow(() => {
  if (orderNo.value) {
    loadDetail()
  }
})

function loadDetail() {
  getOrderDetail(orderNo.value)
    .then((data) => {
      detail.value = data || {}
    })
    .catch(() => {})
    .finally(() => {
      loaded.value = true
    })
}

function copyOrderNo() {
  if (!detail.value.orderNo) return
  uni.setClipboardData({
    data: detail.value.orderNo,
    success: () => {
      uni.showToast({ title: '已复制订单号', icon: 'none' })
    }
  })
}

function previewPhoto(url) {
  uni.previewImage({ urls: [url], current: url })
}

async function handlePay() {
  if (acting.value) return
  acting.value = true
  try {
    await payOrder(orderNo.value)
    uni.showToast({ title: '支付成功', icon: 'success' })
    loadDetail()
  } catch (e) {
    // 余额不足：提示后可去钱包充值
    uni.showModal({
      title: '支付失败',
      content: '钱包余额不足，是否前往钱包充值？',
      confirmText: '去充值',
      success: (res) => {
        if (res.confirm) {
          uni.navigateTo({ url: '/pages/wallet/wallet' })
        }
      }
    })
  } finally {
    acting.value = false
  }
}

function handleCancel() {
  if (acting.value) return
  cancelShow.value = true
}

const cancelShow = ref(false)
const cancelPopupRef = ref(null)

function onCancelConfirm(reason) {
  acting.value = true
  cancelOrder(orderNo.value, reason)
    .then(() => {
      cancelShow.value = false
      uni.showToast({ title: '已取消', icon: 'success' })
      loadDetail()
    })
    .catch(() => {
      // 请求层已 toast 错误，恢复弹窗按钮可点，方便重试
      if (cancelPopupRef.value) cancelPopupRef.value.reset()
    })
    .finally(() => {
      acting.value = false
    })
}

async function handleConfirm() {
  if (acting.value) return
  const confirmed = await new Promise((resolve) => {
    uni.showModal({
      title: '确认完成',
      content: '确认骑手已将快递送达？确认后赏金将结算给骑手',
      success: (res) => resolve(!!res.confirm)
    })
  })
  if (!confirmed) return
  acting.value = true
  try {
    await confirmOrder(orderNo.value)
    uni.showToast({ title: '订单已完成', icon: 'success' })
    loadDetail()
  } catch (e) {
  } finally {
    acting.value = false
  }
}

async function handleAbandon() {
  if (acting.value) return
  const confirmed = await new Promise((resolve) => {
    uni.showModal({
      title: '放弃接单',
      content: '订单将重新进入大厅，且信用分扣 2 分，确定放弃吗？',
      success: (res) => resolve(!!res.confirm)
    })
  })
  if (!confirmed) return
  acting.value = true
  try {
    await abandonOrder(orderNo.value)
    uni.showToast({ title: '已放弃', icon: 'none' })
    loadDetail()
  } catch (e) {
  } finally {
    acting.value = false
  }
}

// 骑手照片上传：选图 -> 传 MinIO -> 提交流转
function handlePickup() {
  chooseAndUpload('取件照', pickupOrder)
}

function handleDeliver() {
  chooseAndUpload('送达照', deliverOrder)
}

function chooseAndUpload(label, flowApi) {
  if (acting.value) return
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    success: async (res) => {
      const filePath = res.tempFilePaths[0]
      acting.value = true
      uni.showLoading({ title: '上传中...' })
      try {
        const uploaded = await uploadOrderPhoto(filePath)
        await flowApi(orderNo.value, uploaded?.objectName)
        uni.hideLoading()
        uni.showToast({ title: `${label}已提交`, icon: 'success' })
        loadDetail()
      } catch (e) {
        uni.hideLoading()
      } finally {
        acting.value = false
      }
    }
  })
}

function formatTime(value) {
  return String(value || '').replace('T', ' ').slice(0, 16)
}
</script>

<style scoped>
/* 首屏骨架占位块 */
.sk-st-name {
  width: 32%;
  height: 36rpx;
}

.sk-st-amount {
  width: 160rpx;
  height: 40rpx;
}

.sk-st-no {
  width: 56%;
  height: 24rpx;
  margin-top: 16rpx;
}

.sk-label {
  width: 130rpx;
  height: 26rpx;
  flex-shrink: 0;
}

.sk-value {
  width: 40%;
  height: 26rpx;
}

.sk-sec-title {
  width: 160rpx;
  height: 30rpx;
  margin-bottom: 20rpx;
}

.sk-tl-dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
  flex-shrink: 0;
  margin-top: 4rpx;
}

.sk-tl-label {
  flex: 1;
  height: 28rpx;
}

/* 状态卡与钱包余额卡同一张白卡：金额本身作脸（左右不留 margin，与下方 .card 对齐） */
.status-card {
  background: var(--card);
  border: 1px solid var(--card-edge);
  border-radius: 32rpx;
  padding: 40rpx 36rpx;
  margin: 0 0 24rpx;
  color: var(--text-1);
}

.status-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.status-name {
  font-size: 36rpx;
  font-weight: 700;
}

.status-amount {
  font-size: 40rpx;
  font-weight: 700;
  color: var(--brand);
  font-variant-numeric: tabular-nums;
}

.order-no {
  margin-top: 16rpx;
  font-size: 24rpx;
  color: var(--text-2);
}

.copy {
  margin-left: 12rpx;
  padding: 2rpx 16rpx;
  background: var(--brand-weak);
  border: 1px solid var(--brand-weak-ink);
  border-radius: 999rpx;
  font-size: 20rpx;
  color: var(--brand-weak-ink);
}

.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: var(--text-1);
  margin-bottom: 20rpx;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 22rpx 0;
  border-bottom: 1px solid var(--divider);
}

.info-row:last-child {
  border-bottom: none;
}

.info-label {
  font-size: 26rpx;
  color: var(--text-2);
  flex-shrink: 0;
  margin-right: 24rpx;
}

.info-value {
  font-size: 26rpx;
  color: var(--text-1);
  text-align: right;
  word-break: break-all;
}

.info-value.strong {
  font-weight: 600;
  color: var(--brand);
}

.info-value.danger {
  color: var(--bad);
}

.timeline {
  padding-left: 8rpx;
}

.tl-item {
  display: flex;
  align-items: flex-start;
  gap: 20rpx;
  padding: 14rpx 0;
}

.tl-dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
  background: var(--card-edge);
  margin-top: 10rpx;
  flex-shrink: 0;
}

.tl-dot.done {
  background: var(--brand);
}

.tl-body {
  flex: 1;
  min-width: 0;
}

.tl-label {
  font-size: 28rpx;
  color: var(--text-2);
}

.tl-label.done {
  color: var(--text-1);
  font-weight: 500;
}

.tl-time {
  font-size: 22rpx;
  color: var(--text-2);
  margin-top: 4rpx;
}

.photo-group {
  display: flex;
  gap: 24rpx;
  flex-wrap: wrap;
}

.photo-item {
  width: 200rpx;
}

.photo {
  width: 200rpx;
  height: 200rpx;
  border-radius: 14rpx;
  background: var(--bg);
}

.photo-type {
  margin-top: 8rpx;
  font-size: 22rpx;
  color: var(--text-2);
  text-align: center;
}

.action-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  gap: 20rpx;
  padding: 20rpx 24rpx calc(20rpx + env(safe-area-inset-bottom));
  background: var(--card);
  box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.06);
  z-index: 100;
}

.action-btn {
  flex: 1;
  height: 84rpx;
  border-radius: 999rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  font-weight: 500;
}

.action-btn.primary {
  background: var(--brand);
  color: #ffffff;
}

.action-btn.plain {
  background: var(--card);
  color: var(--text-2);
  border: 1px solid var(--card-edge);
}

.action-btn.disabled {
  opacity: 0.6;
  pointer-events: none;
}
</style>
