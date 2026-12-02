<template>
  <!-- 协议签署弹窗：全屏遮罩不可点击穿透关闭，须明确选择 -->
  <view v-if="visible" class="agreement-mask">
    <view class="agreement-sheet">
      <view class="sheet-badge"></view>
      <view class="sheet-title">服务协议签署</view>
      <view class="sheet-desc">
        以下协议已发布新版本或尚未签署，阅读并同意后方可继续使用
      </view>

      <view class="agree-list">
        <view v-for="a in pendingList" :key="a.code" class="agree-item" @click="viewAgreement(a)">
          <view class="item-title">
            《{{ a.title }}》<text class="item-version">{{ a.version }}</text>
          </view>
          <view class="item-arrow">›</view>
        </view>
      </view>

      <view class="sheet-actions">
        <view class="action-btn plain" @click="handleRefuse">不同意并退出</view>
        <view class="action-btn" :class="{ disabled: signing }" @click="handleAgree">
          {{ signing ? '签署中...' : '同意并继续' }}
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { getPendingAgreements, signAgreement } from '../api/agreement'
import { clearAuth } from '../utils/auth'

const visible = ref(false)
const signing = ref(false)
const pendingList = ref([])

defineExpose({ check })

/** 调用方在 onShow 里触发：有待签协议才弹窗（接口失败静默，不打扰用户） */
async function check() {
  // 弹窗已打开或签署中不重复弹；其余每次 onShow 都实时检查，
  // 保证 B 端刚发布的新协议能立刻被拦下（不做节流缓存）
  if (visible.value || signing.value) return
  try {
    const list = await getPendingAgreements()
    pendingList.value = list || []
    if (pendingList.value.length > 0) {
      visible.value = true
    }
  } catch (e) {
    // 静默失败：协议检查不应阻塞正常使用
  }
}

function viewAgreement(a) {
  uni.navigateTo({ url: `/pages/agreement/agreement?code=${a.code}` })
}

/** 同意：逐个签署后关闭 */
async function handleAgree() {
  if (signing.value) return
  signing.value = true
  try {
    for (const a of pendingList.value) {
      await signAgreement(a.code, a.version)
    }
    visible.value = false
    uni.showToast({ title: '签署成功', icon: 'success' })
  } catch (e) {
    // 失败提示由 request 层统一弹出，下次 onShow 会再次检查
  } finally {
    signing.value = false
  }
}

/** 不同意：清登录态回登录页 */
function handleRefuse() {
  clearAuth()
  visible.value = false
  uni.reLaunch({ url: '/pages/login/login' })
}
</script>

<style scoped>
.agreement-mask {
  position: fixed;
  inset: 0;
  z-index: 9999;
  background: var(--mask);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48rpx;
}

.agreement-sheet {
  width: 100%;
  max-width: 640rpx;
  background: var(--card);
  border-radius: 40rpx;
  padding: 48rpx 40rpx 40rpx;
  box-shadow: 0 24rpx 60rpx rgba(17, 24, 39, 0.2);
}

.sheet-badge {
  width: 72rpx;
  height: 8rpx;
  border-radius: 999rpx;
  background: var(--brand-weak);
  margin: 0 auto 28rpx;
}

.sheet-title {
  font-size: 36rpx;
  font-weight: 700;
  color: var(--text-1);
  text-align: center;
}

.sheet-desc {
  margin-top: 16rpx;
  font-size: 25rpx;
  line-height: 1.6;
  color: var(--text-2);
  text-align: center;
}

.agree-list {
  margin-top: 36rpx;
  background: var(--brand-weak);
  border-radius: 24rpx;
  padding: 8rpx 24rpx;
}

.agree-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 0;
}

.agree-item + .agree-item {
  border-top: 1rpx solid var(--divider);
}

.item-title {
  font-size: 28rpx;
  font-weight: 600;
  color: var(--brand-strong);
}

.item-version {
  margin-left: 12rpx;
  font-size: 22rpx;
  font-weight: 400;
  color: var(--text-2);
}

.item-arrow {
  font-size: 32rpx;
  color: var(--brand);
}

.sheet-actions {
  margin-top: 40rpx;
  display: flex;
  gap: 24rpx;
}

.action-btn {
  flex: 1;
  height: 84rpx;
  border-radius: 999rpx;
  background: var(--brand);
  color: #ffffff;
  font-size: 28rpx;
  font-weight: 500;
  display: flex;
  align-items: center;
  justify-content: center;
}

.action-btn.plain {
  background: var(--brand-weak);
  color: var(--text-2);
}

.action-btn.disabled {
  opacity: 0.6;
}
</style>
