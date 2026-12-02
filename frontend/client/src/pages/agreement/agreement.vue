<template>
  <view class="page agreement-page">
    <view class="doc-card">
      <view class="doc-head">
        <view class="doc-title">{{ doc.title }}</view>
        <view class="doc-meta">{{ doc.version }}</view>
      </view>
      <view v-if="loading" class="doc-loading">协议加载中...</view>
      <rich-text v-else class="doc-body" :nodes="html" />
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getLatestAgreement } from '../../api/agreement'
import { mdToHtml } from '../../utils/md'

const code = ref('')
const doc = ref({})
const loading = ref(true)

const html = computed(() => mdToHtml(doc.value.content))

onLoad((options) => {
  code.value = options.code || 'USER_AGREEMENT'
  loading.value = true
  getLatestAgreement(code.value)
    .then((data) => {
      doc.value = data || {}
      uni.setNavigationBarTitle({ title: data?.title || '协议详情' })
    })
    .catch(() => {
      // 未发布/网络错误统一提示（如 3020"该协议版本未发布"）
      uni.showToast({ title: '暂无已发布的协议', icon: 'none' })
    })
    .finally(() => {
      loading.value = false
    })
})
</script>

<style scoped>
.agreement-page {
  padding: 24rpx 32rpx 48rpx;
}

.doc-card {
  background: var(--card);
  border-radius: 40rpx;
  padding: 40rpx 36rpx;
  box-shadow: 0 4rpx 20rpx rgba(29, 78, 216, 0.05);
}

.doc-head {
  border-bottom: 1rpx solid var(--divider);
  padding-bottom: 24rpx;
  margin-bottom: 32rpx;
}

.doc-title {
  font-size: 40rpx;
  font-weight: 700;
  color: var(--text-1);
  text-align: center;
}

.doc-meta {
  margin-top: 12rpx;
  font-size: 24rpx;
  color: var(--text-2);
  text-align: center;
}

.doc-loading {
  padding: 80rpx 0;
  text-align: center;
  font-size: 26rpx;
  color: var(--text-3);
}

/* 协议排版：rich-text 内部标签用 deep 穿透 */
.doc-body :deep(h1) {
  font-size: 38rpx;
  font-weight: 700;
  color: var(--text-1);
  margin: 40rpx 0 16rpx;
}

.doc-body :deep(h2) {
  font-size: 34rpx;
  font-weight: 600;
  color: var(--text-1);
  margin: 36rpx 0 14rpx;
}

.doc-body :deep(h3),
.doc-body :deep(h4) {
  font-size: 30rpx;
  font-weight: 600;
  color: var(--text-1);
  margin: 30rpx 0 12rpx;
}

.doc-body :deep(p) {
  font-size: 28rpx;
  line-height: 1.75;
  color: var(--text-2);
  margin: 12rpx 0;
}

.doc-body :deep(strong) {
  color: var(--brand-strong);
}

.doc-body :deep(ul),
.doc-body :deep(ol) {
  padding-left: 40rpx;
  margin: 12rpx 0;
}

.doc-body :deep(li) {
  font-size: 28rpx;
  line-height: 1.75;
  color: var(--text-2);
  margin: 6rpx 0;
}

.doc-body :deep(blockquote) {
  margin: 16rpx 0;
  padding: 16rpx 24rpx;
  background: var(--brand-weak);
  border-left: 6rpx solid var(--brand-weak-ink);
  border-radius: 12rpx;
  font-size: 26rpx;
  color: var(--text-2);
}

.doc-body :deep(hr) {
  border: none;
  border-top: 1rpx solid var(--divider);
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
  border: 1rpx solid var(--card-edge);
  padding: 12rpx 16rpx;
  text-align: left;
  color: var(--text-2);
}

.doc-body :deep(th) {
  background: var(--brand-weak);
  color: var(--text-1);
  font-weight: 600;
}
</style>
