<template>
  <view class="page">
    <nav-bar-back title="我的接单" />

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

    <!-- 首屏加载骨架：照抄骑手订单行结构，文字/操作按钮位换灰块 -->
    <view v-if="listLoading && !list.length" class="card list-card rise-list skeleton">
      <view v-for="i in 5" :key="i" class="order-row">
        <view class="row-top">
          <view class="sk sk-station"></view>
          <view class="sk sk-amount"></view>
        </view>
        <view class="row-mid">
          <view class="sk sk-addr"></view>
          <view class="sk sk-tag"></view>
        </view>
        <view class="row-bottom">
          <view class="sk sk-meta"></view>
          <view class="sk sk-meta"></view>
        </view>
        <view class="row-actions">
          <view class="sk sk-btn"></view>
          <view class="sk sk-btn"></view>
        </view>
      </view>
    </view>
    <view v-else class="card list-card rise-list">
      <view v-if="!list.length" class="empty">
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
          <text class="meta">发单人：{{ o.peerNickname || '-' }}</text>
        </view>
        <view v-if="o.status === 2 || o.status === 3" class="row-actions" @click.stop>
          <view class="mini-btn primary" @click.stop="uploadRow(o)">
            {{ actingNo === o.orderNo ? '上传中...' : o.status === 2 ? '上传取件照' : '上传送达照' }}
          </view>
          <view v-if="o.status === 2" class="mini-btn plain" @click.stop="abandonRow(o)">放弃接单</view>
        </view>
      </view>
      <view v-if="listLoading" class="load-tip">加载中...</view>
      <view v-else-if="list.length && finished" class="load-tip">没有更多了</view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onReachBottom, onShow } from '@dcloudio/uni-app'
import NavBarBack from '../../components/NavBarBack.vue'
import {
  getRiderOrders,
  abandonOrder,
  pickupOrder,
  deliverOrder,
  uploadOrderPhoto
} from '../../api/order'
import { requireLogin } from '../../utils/auth'

const PAGE_SIZE = 20

const list = ref([])
const pageNum = ref(1)
const finished = ref(false)
const listLoading = ref(false)
const activeStatus = ref('')

const tabs = [
  { label: '全部', value: '' },
  { label: '已接单', value: 2 },
  { label: '配送中', value: 3 },
  { label: '已送达', value: 4 },
  { label: '已完成', value: 5 }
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
  getRiderOrders({ pageNum: pageNum.value, pageSize: PAGE_SIZE, status: activeStatus.value })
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

function goDetail(o) {
  uni.navigateTo({ url: `/pages/order/detail?orderNo=${o.orderNo}` })
}

const actingNo = ref('')

// 骑手列表内直接传照片：选图 -> 传 MinIO -> 提交流转（2取件 / 3送达）
function uploadRow(o) {
  if (actingNo.value) return
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    success: async (res) => {
      const filePath = res.tempFilePaths[0]
      actingNo.value = o.orderNo
      uni.showLoading({ title: '上传中...', mask: true })
      try {
        const uploaded = await uploadOrderPhoto(filePath)
        if (o.status === 2) {
          await pickupOrder(o.orderNo, uploaded?.objectName)
        } else {
          await deliverOrder(o.orderNo, uploaded?.objectName)
        }
        uni.hideLoading()
        uni.showToast({ title: '已提交', icon: 'success' })
        reloadList()
      } catch (e) {
        uni.hideLoading()
      } finally {
        actingNo.value = ''
      }
    }
  })
}

function abandonRow(o) {
  if (actingNo.value) return
  uni.showModal({
    title: '放弃接单',
    content: '放弃接单后，信用分扣2分',
    success: (res) => {
      if (!res.confirm) return
      actingNo.value = o.orderNo
      abandonOrder(o.orderNo)
        .then(() => {
          uni.showToast({ title: '已放弃', icon: 'none' })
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
  background: var(--card);
  color: var(--text-2);
  font-size: 26rpx;
}

.filter-item.active {
  background: var(--brand);
  color: #ffffff;
  font-weight: 500;
}

.list-card {
  margin: 0 24rpx 32rpx;
  padding: 8rpx 28rpx;
}

.order-row {
  padding: 26rpx 0;
  border-bottom: 1px solid var(--divider);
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
  color: var(--text-1);
}

.amount {
  font-size: 32rpx;
  font-weight: 700;
  color: var(--brand);
  margin-left: 20rpx;
  flex-shrink: 0;
}

.row-mid {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12rpx;
}

.addr {
  font-size: 26rpx;
  color: var(--text-2);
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

.status-tag.s-2 {
  background: var(--brand-weak);
  color: var(--brand-weak-ink);
}

.status-tag.s-3 {
  background: var(--brand-weak);
  color: var(--brand-weak-ink);
}

.status-tag.s-4 {
  background: var(--ok-weak);
  color: var(--ok);
}

.status-tag.s-5 {
  background: var(--ok-weak);
  color: var(--ok);
}

.status-tag.s-6 {
  background: var(--divider);
  color: var(--text-2);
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
  background: var(--brand);
  color: #ffffff;
}

.mini-btn.plain {
  background: var(--card);
  color: var(--text-2);
  border: 1px solid var(--card-edge);
}

.meta {
  font-size: 24rpx;
  color: var(--text-2);
}

.empty {
  padding: 80rpx 0;
  text-align: center;
  color: var(--text-2);
  font-size: 26rpx;
}

/* 骨架屏：按真实骑手订单行结构摆灰块（尺寸类名，.sk/.skeleton 为全局原语） */
.sk-station {
  width: 40%;
  height: 32rpx;
}

.sk-amount {
  width: 130rpx;
  height: 34rpx;
  flex-shrink: 0;
  margin-left: 20rpx;
}

.sk-addr {
  flex: 1;
  height: 28rpx;
}

.sk-tag {
  width: 110rpx;
  height: 34rpx;
  flex-shrink: 0;
  margin-left: 16rpx;
}

.sk-meta {
  width: 30%;
  height: 24rpx;
}

.sk-btn {
  width: 180rpx;
  height: 56rpx;
  border-radius: 999rpx;
}

.load-tip {
  padding: 24rpx 0;
  text-align: center;
  color: var(--text-2);
  font-size: 24rpx;
}
</style>
