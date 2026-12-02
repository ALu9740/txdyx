<template>
  <view class="page">
    <nav-bar-back title="我的订单" />

    <scroll-view scroll-x class="filter-scroll" :show-scrollbar="false">
      <view class="filter-bar">
        <view
          v-for="tab in tabs"
          :key="tab.value"
          class="filter-item"
          :class="{ active: activeStatus === tab.value }"
          @click="switchTab(tab.value)"
        >{{ tab.label }}</view>
      </view>
    </scroll-view>

    <view class="card list-card">
      <view v-if="!list.length && !listLoading" class="empty">
        你还没有相关订单
      </view>
      <view v-for="o in list" :key="o.id" class="order-row" @click="goDetail(o)">
        <view class="row-top">
          <view class="station">{{ o.stationName || '-' }}</view>
          <view class="amount">¥{{ Number(o.bounty || 0).toFixed(2) }}</view>
        </view>
        <view class="row-mid">
          <view class="addr">{{ o.deliveryAddress || '-' }}</view>
          <view class="status-tag" :class="`s-${o.status}`">{{ o.statusName }}</view>
        </view>
        <view class="row-bottom">
          <text class="meta">{{ formatTime(o.createTime) }}</text>
          <text v-if="o.peerNickname" class="meta">骑手：{{ o.peerNickname }}</text>
        </view>
        <view v-if="o.status === 0 || o.status === 1 || o.status === 4" class="row-actions" @click.stop>
          <view v-if="o.status === 0" class="mini-btn primary" @click.stop="payRow(o)">去支付</view>
          <view v-if="o.status === 4" class="mini-btn primary" @click.stop="confirmRow(o)">确认完成</view>
          <view v-if="o.status !== 4" class="mini-btn plain" @click.stop="cancelRow(o)">取消订单</view>
        </view>
      </view>
      <view v-if="listLoading" class="load-tip">加载中...</view>
      <view v-else-if="list.length && finished" class="load-tip">没有更多了</view>
    </view>

    <cancel-reason-popup
      ref="popupRef"
      :show="cancelShow"
      :paid="cancelPaid"
      @update:show="(v) => (cancelShow = v)"
      @confirm="onCancelConfirm"
    />

    <!-- 发布代取单：悬浮 + 号，右下角 -->
    <view class="fab" @click="goCreate">
      <text class="fab-plus">＋</text>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onReachBottom, onShow } from '@dcloudio/uni-app'
import NavBarBack from '../../components/NavBarBack.vue'
import CancelReasonPopup from '../../components/cancel-reason-popup.vue'
import { getMyOrders, payOrder, cancelOrder, confirmOrder } from '../../api/order'
import { requireLogin } from '../../utils/auth'

const PAGE_SIZE = 20

const list = ref([])
const pageNum = ref(1)
const finished = ref(false)
const listLoading = ref(false)
const activeStatus = ref('')

const tabs = [
  { label: '全部', value: '' },
  { label: '待支付', value: 0 },
  { label: '待接单', value: 1 },
  { label: '已接单', value: 2 },
  { label: '配送中', value: 3 },
  { label: '已送达', value: 4 },
  { label: '已完成', value: 5 },
  { label: '已取消', value: 6 }
]

onShow(() => {
  if (!requireLogin()) return
  reloadList()
})

function reloadList() {
  pageNum.value = 1
  finished.value = false
  list.value = []
  loadPage()
}

function loadPage() {
  if (listLoading.value || finished.value) return
  listLoading.value = true
  getMyOrders({ pageNum: pageNum.value, pageSize: PAGE_SIZE, status: activeStatus.value })
    .then((page) => {
      const records = (page && page.records) || []
      list.value = [...list.value, ...records]
      if (records.length < PAGE_SIZE || list.value.length >= Number((page && page.total) || 0)) {
        finished.value = true
      } else {
        pageNum.value += 1
      }
    })
    .catch(() => {
      finished.value = true
    })
    .finally(() => {
      listLoading.value = false
    })
}

onReachBottom(() => {
  loadPage()
})

function switchTab(value) {
  if (activeStatus.value === value) return
  activeStatus.value = value
  reloadList()
}

function goCreate() {
  uni.navigateTo({ url: '/pages/order/create' })
}

function goDetail(o) {
  uni.navigateTo({ url: `/pages/order/detail?orderNo=${o.orderNo}` })
}

const cancelShow = ref(false)
const cancelPaid = ref(false)
const cancelTarget = ref(null)
const actingNo = ref('')
const popupRef = ref(null)

function payRow(o) {
  if (actingNo.value) return
  actingNo.value = o.orderNo
  payOrder(o.orderNo)
    .then(() => {
      uni.showToast({ title: '支付成功', icon: 'success' })
      reloadList()
    })
    .catch((e) => {
      // 余额不足时引导去钱包充值
      if (String(e && e.message).includes('余额')) {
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
      }
    })
    .finally(() => {
      actingNo.value = ''
    })
}

function cancelRow(o) {
  if (actingNo.value) return
  cancelTarget.value = o
  cancelPaid.value = o.status === 1
  cancelShow.value = true
}

function onCancelConfirm(reason) {
  const target = cancelTarget.value
  if (!target) return
  actingNo.value = target.orderNo
  cancelOrder(target.orderNo, reason)
    .then(() => {
      cancelShow.value = false
      uni.showToast({ title: '已取消', icon: 'success' })
      reloadList()
    })
    .catch(() => {
      // 请求层已 toast 错误，恢复弹窗按钮可点，方便重试
      if (popupRef.value) popupRef.value.reset()
    })
    .finally(() => {
      actingNo.value = ''
    })
}

function confirmRow(o) {
  if (actingNo.value) return
  uni.showModal({
    title: '确认完成',
    content: '确认代取无误后再确认完成',
    success: (res) => {
      if (!res.confirm) return
      actingNo.value = o.orderNo
      confirmOrder(o.orderNo)
        .then(() => {
          uni.showToast({ title: '订单已完成', icon: 'success' })
          reloadList()
        })
        .catch(() => {})
        .finally(() => {
          actingNo.value = ''
        })
    }
  })
}

function formatTime(value) {
  return String(value || '').replace('T', ' ').slice(0, 16)
}
</script>

<style scoped>
/* 发布代取单：悬浮 + 号（与首页 FAB 同款） */
.fab {
  position: fixed;
  right: 40rpx;
  bottom: 60rpx;
  width: 112rpx;
  height: 112rpx;
  border-radius: 50%;
  background: #2563eb;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10rpx 30rpx rgba(37, 99, 235, 0.35);
  z-index: 50;
}

.fab-plus {
  font-size: 56rpx;
  color: #ffffff;
  font-weight: 300;
  margin-top: -6rpx;
}

.filter-scroll {
  width: 100%;
  white-space: nowrap;
}

.filter-bar {
  display: inline-flex;
  gap: 16rpx;
  padding: 0 24rpx 20rpx;
}

.filter-item {
  padding: 12rpx 28rpx;
  border-radius: 999rpx;
  background: #ffffff;
  color: #6b7280;
  font-size: 26rpx;
  border: 1px solid #ececf0;
}

/* 激活筛选用浅色调，饱和填充只留给主动作 */
.filter-item.active {
  background: #e8f0fe;
  color: #1d4ed8;
  border: 1px solid #c7dbfb;
  font-weight: 500;
}

.list-card {
  margin: 0 24rpx 32rpx;
  padding: 8rpx 28rpx;
}

.order-row {
  padding: 26rpx 0;
  border-bottom: 1px solid #f0f1f5;
}

.order-row:last-child {
  border-bottom: none;
}

.row-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.station {
  font-size: 30rpx;
  font-weight: 600;
  color: #1f2937;
}

.amount {
  font-size: 32rpx;
  font-weight: 700;
  color: #2563eb;
  margin-left: 20rpx;
  flex-shrink: 0;
  font-variant-numeric: tabular-nums;
}

.row-mid {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12rpx;
}

.addr {
  font-size: 26rpx;
  color: #6b7280;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.status-tag {
  font-size: 22rpx;
  padding: 4rpx 16rpx;
  border-radius: 999rpx;
  margin-left: 16rpx;
  flex-shrink: 0;
}

.status-tag.s-0 {
  background: #fef3c7;
  color: #b45309;
}

.status-tag.s-1 {
  background: #dbeafe;
  color: #1d4ed8;
}

.status-tag.s-2 {
  background: #e0e7ff;
  color: #4338ca;
}

.status-tag.s-3 {
  background: #cffafe;
  color: #0e7490;
}

.status-tag.s-4 {
  background: #d1fae5;
  color: #047857;
}

.status-tag.s-5 {
  background: #dcfce7;
  color: #15803d;
}

.status-tag.s-6 {
  background: #f3f4f6;
  color: #6b7280;
}

.row-bottom {
  display: flex;
  gap: 24rpx;
  margin-top: 12rpx;
}

.row-actions {
  display: flex;
  justify-content: flex-end;
  gap: 16rpx;
  margin-top: 18rpx;
}

.mini-btn {
  min-width: 140rpx;
  height: 56rpx;
  padding: 0 26rpx;
  border-radius: 999rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  box-sizing: border-box;
}

.mini-btn.primary {
  background: #2563eb;
  color: #ffffff;
}

.mini-btn.plain {
  background: #ffffff;
  color: #6b7280;
  border: 1px solid #d1d5db;
}

.meta {
  font-size: 24rpx;
  color: #6b7280;
}

.empty {
  padding: 80rpx 0;
  text-align: center;
  color: #6b7280;
  font-size: 26rpx;
}

.load-tip {
  padding: 24rpx 0;
  text-align: center;
  color: #6b7280;
  font-size: 24rpx;
}
</style>
