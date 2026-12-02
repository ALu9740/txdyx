<template>
  <view class="page">
    <!-- 公告滚动播报条：点击进入公告页 -->
    <view class="notice-bar" @click="goNotice">
      <view class="notice-scroll">
        <text class="notice-text">{{ noticeTitle || '系统公告' }}</text>
      </view>
      <text class="notice-arrow">›</text>
    </view>

    <!-- 我的订单：最近几条摘要 + 查看全部 -->
    <view class="card order-card">
      <view class="order-head" @click="goOrders">
        <text class="order-title">我的订单</text>
        <text class="order-more">查看全部 ›</text>
      </view>
      <view v-if="orders.length" class="order-list">
        <view v-for="o in orders" :key="o.orderNo" class="order-item" @click="goDetail(o.orderNo)">
          <view class="row-top">
            <text class="row-station">{{ o.stationName || '-' }}</text>
            <text class="row-amount">¥{{ Number(o.bounty || 0).toFixed(2) }}</text>
          </view>
          <view class="row-mid">
            <text class="row-addr">{{ o.deliveryAddress || '-' }}</text>
            <text class="row-status">{{ o.statusName || statusText(o.status) }}</text>
          </view>
          <view class="row-bottom">
            <text class="row-meta">{{ formatTime(o.createTime) }}</text>
            <text v-if="o.peerNickname" class="row-meta">骑手：{{ o.peerNickname }}</text>
          </view>
        </view>
      </view>
      <view v-else class="order-empty">
        <text class="empty-tip">还没有订单，点右下角 ＋ 发一单试试吧</text>
      </view>
    </view>

    <!-- 发布代取单：悬浮 + 号，位于底部导航栏上方 -->
    <view class="fab" @click="goCreate">
      <text class="fab-plus">＋</text>
    </view>

    <!-- 协议签署弹窗：存量用户补签 / 协议更新重签 -->
    <agreement-modal ref="agreementModal" />
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getMyOrders } from '../../api/order'
import { getLatestNotice } from '../../api/notice'
import { requireLogin } from '../../utils/auth'
import AgreementModal from '../../components/agreement-modal.vue'

const orders = ref([])
const agreementModal = ref(null)
// 首页播报条：最新一条已发布公告标题，无公告/接口失败回退"系统公告"
const noticeTitle = ref('')

const STATUS_TEXT = ['待支付', '待接单', '已接单', '配送中', '已送达', '已完成', '已取消']

function statusText(status) {
  return STATUS_TEXT[status] || '未知'
}

function formatTime(value) {
  return String(value || '').replace('T', ' ').slice(0, 16)
}

onShow(() => {
  if (!requireLogin()) return
  agreementModal.value?.check()
  loadOrders()
  loadNotice()
})

function loadNotice() {
  getLatestNotice()
    .then((data) => {
      noticeTitle.value = data?.title || ''
    })
    .catch(() => {
      noticeTitle.value = ''
    })
}

function loadOrders() {
  getMyOrders({ pageNum: 1, pageSize: 5 })
    .then((page) => {
      orders.value = (page && page.records) || []
    })
    .catch(() => {
      orders.value = []
    })
}

function goNotice() {
  uni.navigateTo({ url: '/pages/notice/notice' })
}

function goCreate() {
  uni.navigateTo({ url: '/pages/order/create' })
}

function goOrders() {
  uni.navigateTo({ url: '/pages/order/my' })
}

function goDetail(orderNo) {
  uni.navigateTo({ url: `/pages/order/detail?orderNo=${orderNo}` })
}
</script>

<style scoped>
/* 公告滚动播报条 */
.notice-bar {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 20rpx 28rpx;
  border-radius: 40rpx;
  background: linear-gradient(135deg, #e8f0fe 0%, #f5f8ff 100%);
  border: 1rpx solid #dbe7ff;
  margin-bottom: 24rpx;
  overflow: hidden;
}

.notice-scroll {
  flex: 1;
  height: 42rpx;
  overflow: hidden;
  position: relative;
}

/* 滚动播报：文字从容器右边缘外进入，完整滚出左边缘，循环播放 */
.notice-text {
  position: absolute;
  top: 0;
  left: 100%;
  height: 42rpx;
  line-height: 42rpx;
  white-space: nowrap;
  font-size: 27rpx;
  color: #1d4ed8;
  animation: notice-marquee 6s linear infinite;
}

@keyframes notice-marquee {
  from {
    left: 100%;
  }
  to {
    left: -100%;
  }
}

.notice-arrow {
  font-size: 32rpx;
  color: #909399;
  flex-shrink: 0;
}

.order-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8rpx;
}

.order-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #303133;
}

.order-more {
  font-size: 24rpx;
  color: #1d4ed8;
}

.order-item {
  padding: 22rpx 0;
  border-bottom: 1rpx solid #f0f1f5;
}

.order-item:last-child {
  border-bottom: none;
}

/* 订单条目：与"我的订单"列表同款三层结构（无操作按钮） */
.row-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.row-station {
  font-size: 28rpx;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.row-amount {
  font-size: 28rpx;
  font-weight: 600;
  color: #f59e0b;
  flex-shrink: 0;
  margin-left: 16rpx;
}

.row-mid {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10rpx;
  gap: 16rpx;
}

.row-addr {
  flex: 1;
  font-size: 25rpx;
  color: #606266;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.row-status {
  flex-shrink: 0;
  font-size: 22rpx;
  color: #1d4ed8;
  background: #e8f0fe;
  border-radius: 20rpx;
  padding: 4rpx 18rpx;
}

.row-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10rpx;
}

.row-meta {
  font-size: 22rpx;
  color: #909399;
}

.order-empty {
  padding: 30rpx 0;
  text-align: center;
}

.empty-tip {
  font-size: 26rpx;
  color: #909399;
}

/* 悬浮发布按钮：右下角、底部导航栏上方 */
.fab {
  position: fixed;
  right: 40rpx;
  bottom: 130rpx;
  width: 112rpx;
  height: 112rpx;
  border-radius: 50%;
  background: #1d4ed8;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10rpx 30rpx rgba(29, 78, 216, 0.35);
  z-index: 50;
}

.fab-plus {
  font-size: 56rpx;
  color: #ffffff;
  font-weight: 300;
  margin-top: -6rpx;
}
</style>
