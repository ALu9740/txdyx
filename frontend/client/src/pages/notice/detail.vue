<template>
  <view class="page notice-detail-page">
    <view class="doc-card">
      <view class="doc-head">
        <view class="doc-title">{{ doc.title }}</view>
        <view class="doc-meta">
          <text class="notice-type" :class="'t-' + doc.type">{{ typeText(doc.type) }}</text>
          <text class="doc-time">{{ formatTime(doc.publishTime) }}</text>
        </view>
      </view>
      <view v-if="loading" class="doc-loading">公告加载中...</view>
      <rich-text v-else class="doc-body" :nodes="html" />
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getNoticeDetail } from '../../api/notice'
import { mdToHtml } from '../../utils/md'

const TYPE_TEXT = { 1: '系统公告', 2: '版本更新', 3: '活动', 0: '其他' }

const doc = ref({})
const loading = ref(true)

const html = computed(() => mdToHtml(doc.value.content))

function typeText(type) {
  return TYPE_TEXT[type] || '其他'
}

function formatTime(value) {
  return String(value || '').replace('T', ' ').slice(0, 16)
}

onLoad((options) => {
  const id = options.id
  if (!id) {
    uni.showToast({ title: '参数错误', icon: 'none' })
    return
  }
  loading.value = true
  getNoticeDetail(id)
    .then((data) => {
      doc.value = data || {}
    })
    .catch(() => {
      uni.showToast({ title: '公告不存在或已下线', icon: 'none' })
    })
    .finally(() => {
      loading.value = false
    })
})
</script>

<style scoped>
.notice-detail-page {
  padding: 24rpx 32rpx 48rpx;
}

.doc-card {
  background: #ffffff;
  border-radius: 40rpx;
  padding: 40rpx 36rpx;
  box-shadow: 0 4rpx 20rpx rgba(29, 78, 216, 0.05);
}

.doc-head {
  border-bottom: 1rpx solid #f0f1f5;
  padding-bottom: 24rpx;
  margin-bottom: 32rpx;
}

.doc-title {
  font-size: 40rpx;
  font-weight: 700;
  color: #111827;
  text-align: center;
}

.doc-meta {
  margin-top: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
}

.notice-type {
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

.doc-time {
  font-size: 24rpx;
  color: #6b7280;
}

.doc-loading {
  padding: 80rpx 0;
  text-align: center;
  font-size: 26rpx;
  color: #9ca3af;
}

/* 公告排版：rich-text 内部标签用 deep 穿透（与协议详情同款） */
.doc-body :deep(h1) {
  font-size: 38rpx;
  font-weight: 700;
  color: #111827;
  margin: 40rpx 0 16rpx;
}

.doc-body :deep(h2) {
  font-size: 34rpx;
  font-weight: 600;
  color: #111827;
  margin: 36rpx 0 14rpx;
}

.doc-body :deep(h3),
.doc-body :deep(h4) {
  font-size: 30rpx;
  font-weight: 600;
  color: #1f2937;
  margin: 30rpx 0 12rpx;
}

.doc-body :deep(p) {
  font-size: 28rpx;
  line-height: 1.75;
  color: #374151;
  margin: 12rpx 0;
}

.doc-body :deep(strong) {
  color: #1d4ed8;
}

.doc-body :deep(ul),
.doc-body :deep(ol) {
  padding-left: 40rpx;
  margin: 12rpx 0;
}

.doc-body :deep(li) {
  font-size: 28rpx;
  line-height: 1.75;
  color: #374151;
  margin: 6rpx 0;
}

.doc-body :deep(blockquote) {
  margin: 16rpx 0;
  padding: 16rpx 24rpx;
  background: #f8faff;
  border-left: 6rpx solid #c7dbfb;
  border-radius: 12rpx;
  font-size: 26rpx;
  color: #4b5563;
}

.doc-body :deep(hr) {
  border: none;
  border-top: 1rpx solid #eceef2;
  margin: 28rpx 0;
}

.doc-body :deep(table) {
  width: 100%;
  border-collapse: collapse;
  margin: 16rpx 0;
  font-size: 26rpx;
}

.doc-body :deep(th),
.doc-body :deep(td) {
  border: 1rpx solid #e5e7eb;
  padding: 12rpx 16rpx;
  text-align: left;
  color: #374151;
}

.doc-body :deep(th) {
  background: #f8faff;
  color: #1f2937;
  font-weight: 600;
}
</style>
