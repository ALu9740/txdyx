<template>
  <view class="page">
    <!-- 公告分类：全部 / 系统 / 版本 / 活动 / 其他（其他=0） -->
    <scroll-view scroll-x class="filter-scroll" :show-scrollbar="false">
      <view class="filter-bar">
        <view
          v-for="t in tabs"
          :key="t.label"
          class="filter-item"
          :class="{ active: activeType === t.value }"
          @click="switchType(t.value)"
        >{{ t.label }}</view>
      </view>
    </scroll-view>

    <!-- 公告列表（仅已发布；置顶优先，其次发布时间倒序） -->
    <view v-if="notices.length" class="notice-wrap">
      <view v-for="n in notices" :key="n.id" class="card notice-card" @click="goDetail(n)">
        <view class="notice-head">
          <view class="notice-title-row">
            <text v-if="n.top" class="notice-top">置顶</text>
            <text class="notice-type" :class="'t' + n.type">{{ typeText(n.type) }}</text>
            <text class="notice-title">{{ n.title }}</text>
          </view>
        </view>
        <view class="notice-foot">
          <text class="notice-time">{{ formatTime(n.publishTime) }}</text>
          <text class="notice-arrow">查看详情</text>
        </view>
      </view>
      <view v-if="finished" class="list-end">— 已经到底啦 —</view>
    </view>
    <view v-else-if="!loading" class="empty-box">
      <text class="empty-tip">暂无公告</text>
    </view>
    <view v-else class="empty-box">
      <text class="empty-tip">加载中...</text>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onReachBottom, onShow } from '@dcloudio/uni-app'
import { getNoticePage } from '../../api/notice'

// '' = 全部；1系统公告 2版本更新 3活动 0其他
const tabs = [
  { label: '全部', value: '' },
  { label: '系统', value: 1 },
  { label: '版本', value: 2 },
  { label: '活动', value: 3 },
  { label: '其他', value: 0 }
]

const PAGE_SIZE = 10

const notices = ref([])
const activeType = ref('')
const pageNum = ref(1)
const finished = ref(false)
const loading = ref(false)

onShow(loadFirst)

// 每次进页刷新第一页（B 端新发布公告回来可见）
function loadFirst() {
  pageNum.value = 1
  finished.value = false
  notices.value = []
  loadMore()
}

async function loadMore() {
  if (loading.value || finished.value) {
    return
  }
  loading.value = true
  try {
    const list = (await getNoticePage(pageNum.value, PAGE_SIZE, activeType.value)) || []
    // 后端返回正序追加；不足一页即到底
    notices.value = notices.value.concat(list)
    finished.value = list.length < PAGE_SIZE
    if (!finished.value) {
      pageNum.value += 1
    }
  } catch (e) {
    // 免登录接口，失败静默展示空态
  } finally {
    loading.value = false
  }
}

onReachBottom(() => {
  if (!finished.value) {
    loadMore()
  }
})

function switchType(value) {
  activeType.value = value
  loadFirst()
}

function typeText(type) {
  return tabs.find((t) => t.value === type)?.label || '其他'
}

function formatTime(value) {
  return String(value || '').replace('T', ' ').slice(0, 16)
}

function goDetail(n) {
  uni.navigateTo({ url: `/pages/notice/detail?id=${n.id}` })
}
</script>

<style scoped>
.filter-scroll {
  white-space: nowrap;
  margin-bottom: 24rpx;
}

.filter-bar {
  display: inline-flex;
  gap: 16rpx;
  padding: 8rpx 0;
}

.filter-item {
  padding: 12rpx 32rpx;
  border-radius: 40rpx;
  font-size: 26rpx;
  color: #606266;
  background: #ffffff;
  border: 1rpx solid #ececf0;
}

.filter-item.active {
  color: #ffffff;
  background: #1d4ed8;
  border-color: #1d4ed8;
}

.notice-card {
  border-radius: 40rpx;
  margin-bottom: 24rpx;
}

.notice-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14rpx;
}

.notice-title-row {
  display: flex;
  align-items: center;
  gap: 14rpx;
  overflow: hidden;
}

.notice-top {
  flex-shrink: 0;
  padding: 4rpx 16rpx;
  border-radius: 20rpx;
  font-size: 20rpx;
  color: #ffffff;
  background: #f59e0b;
}

.notice-type {
  flex-shrink: 0;
  padding: 4rpx 16rpx;
  border-radius: 20rpx;
  font-size: 20rpx;
  color: #1d4ed8;
  background: #e8f0fe;
}

.notice-type.t2 {
  color: #67c23a;
  background: #f0f9eb;
}

.notice-type.t3 {
  color: #f59e0b;
  background: #fdf6ec;
}

.notice-type.t0 {
  color: #909399;
  background: #f4f4f5;
}

.notice-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notice-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.notice-time {
  font-size: 22rpx;
  color: #909399;
}

.notice-arrow {
  font-size: 22rpx;
  color: #1d4ed8;
}

.list-end {
  padding: 24rpx 0 40rpx;
  text-align: center;
  font-size: 24rpx;
  color: #c0c4cc;
}

.empty-box {
  padding: 200rpx 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.empty-tip {
  font-size: 28rpx;
  color: #909399;
}
</style>
