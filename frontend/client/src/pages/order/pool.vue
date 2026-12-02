<template>
  <view class="page">
    <nav-bar-back title="接单大厅" />

    <!-- 首屏加载骨架：照抄接单池行结构，文字/接单按钮位换灰块 -->
    <view v-if="listLoading && !list.length" class="card list-card rise-list skeleton">
      <view v-for="i in 5" :key="i" class="pool-row">
        <view class="pool-main">
          <view class="row-top">
            <view class="sk sk-station"></view>
            <view class="sk sk-amount"></view>
          </view>
          <view class="sk sk-addr"></view>
          <view class="sk sk-desc"></view>
          <view class="meta-row">
            <view class="sk sk-meta"></view>
            <view class="sk sk-meta"></view>
          </view>
        </view>
        <view class="sk sk-grab"></view>
      </view>
    </view>
    <view v-else class="card list-card rise-list">
      <view v-if="!list.length" class="empty">暂无可接订单，刷新看看吧</view>
      <view v-for="o in list" :key="o.id" class="pool-row">
        <view class="pool-main">
          <view class="row-top">
            <view class="station">{{ o.stationName || '-' }}</view>
            <view class="amount">¥{{ Number(o.bounty || 0).toFixed(2) }}</view>
          </view>
          <view class="addr">{{ o.deliveryAddress || '-' }}</view>
          <view v-if="o.expressDesc" class="desc">{{ o.expressDesc }}</view>
          <view class="meta-row">
            <text class="meta">发布 {{ formatTime(o.createTime) }}</text>
            <text v-if="o.expectTime" class="meta">期望 {{ formatTime(o.expectTime) }} 前</text>
          </view>
        </view>
        <view
          class="grab-btn"
          :class="{ disabled: grabbing }"
          @click="grab(o)"
        >{{ grabbing === o.orderNo ? '接单中...' : '接单' }}</view>
      </view>
      <view v-if="listLoading" class="load-tip">加载中...</view>
      <view v-else-if="list.length && finished" class="load-tip">没有更多了</view>
    </view>

    <!-- 协议签署弹窗：未签署时全屏拦截 -->
    <agreement-modal ref="agreementModal" />
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onPullDownRefresh, onReachBottom, onShow } from '@dcloudio/uni-app'
import NavBarBack from '../../components/NavBarBack.vue'
import { getOrderPool, acceptOrder } from '../../api/order'
import { requireLogin } from '../../utils/auth'
import AgreementModal from '../../components/agreement-modal.vue'

// 协议签署弹窗：未签署时全屏拦截
const agreementModal = ref(null)

const PAGE_SIZE = 20

const list = ref([])
const pageNum = ref(1)
const finished = ref(false)
const listLoading = ref(false)
const grabbing = ref('')

onShow(() => {
  if (!requireLogin()) return
  agreementModal.value?.check()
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
  getOrderPool({ pageNum: pageNum.value, pageSize: PAGE_SIZE })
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

onPullDownRefresh(() => {
  reloadList()
  uni.stopPullDownRefresh()
})

async function grab(o) {
  if (grabbing.value) return
  grabbing.value = o.orderNo
  try {
    await acceptOrder(o.orderNo)
    uni.showToast({ title: '接单成功', icon: 'success' })
    reloadList()
    setTimeout(() => {
      uni.navigateTo({ url: `/pages/order/detail?orderNo=${o.orderNo}` })
    }, 500)
  } catch (e) {
  } finally {
    grabbing.value = ''
  }
}

function formatTime(value) {
  return String(value || '').replace('T', ' ').slice(0, 16)
}
</script>

<style scoped>
.list-card {
  margin: 0 24rpx 32rpx;
  padding: 8rpx 28rpx;
}

.pool-row {
  display: flex;
  align-items: center;
  gap: 24rpx;
  padding: 26rpx 0;
  border-bottom: 1px solid var(--divider);
}

.pool-row:last-child {
  border-bottom: none;
}

.pool-main {
  flex: 1;
  min-width: 0;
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
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.amount {
  font-size: 32rpx;
  font-weight: 700;
  color: var(--ok);
  margin-left: 20rpx;
  flex-shrink: 0;
  font-variant-numeric: tabular-nums;
}

.addr {
  margin-top: 10rpx;
  font-size: 26rpx;
  color: var(--text-2);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.desc {
  margin-top: 8rpx;
  font-size: 24rpx;
  color: var(--text-2);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.meta-row {
  display: flex;
  gap: 24rpx;
  margin-top: 10rpx;
}

.meta {
  font-size: 24rpx;
  color: var(--text-2);
}

/* 接单是本屏唯一主动作：品牌蓝平色药丸 */
.grab-btn {
  flex-shrink: 0;
  width: 140rpx;
  height: 72rpx;
  border-radius: 999rpx;
  background: var(--brand);
  color: #ffffff;
  font-size: 28rpx;
  font-weight: 500;
  display: flex;
  align-items: center;
  justify-content: center;
}

.grab-btn.disabled {
  opacity: 0.6;
  pointer-events: none;
}

.empty {
  padding: 80rpx 0;
  text-align: center;
  color: var(--text-2);
  font-size: 26rpx;
}

/* 骨架屏：按接单池行结构摆灰块（尺寸类名，.sk/.skeleton 为全局原语） */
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
  width: 90%;
  height: 28rpx;
  margin-top: 10rpx;
}

.sk-desc {
  width: 60%;
  height: 24rpx;
  margin-top: 8rpx;
}

.sk-meta {
  width: 30%;
  height: 24rpx;
}

.sk-grab {
  width: 140rpx;
  height: 72rpx;
  border-radius: 999rpx;
  flex-shrink: 0;
}

.load-tip {
  padding: 24rpx 0;
  text-align: center;
  color: var(--text-2);
  font-size: 24rpx;
}
</style>
