<template>
  <view class="page">
    <view class="card user-card">
      <image
        class="avatar"
        :src="info.avatarUrl || defaultAvatar"
        mode="aspectFill"
        @click="goEdit"
      />
      <view class="user-meta">
        <view class="nickname">{{ info.nickname || '未设置昵称' }}</view>
        <view class="student-no">学号：{{ info.studentNo || '-' }}</view>
        <view class="status">
          <text v-if="info.status === 0" class="ok">正常</text>
          <text v-else class="bad">已禁用</text>
        </view>
      </view>
    </view>

    <view class="card">
      <view class="cell">
        <text class="cell-label">邮箱</text>
        <text class="cell-value">{{ info.email || '-' }}</text>
      </view>
      <view class="cell">
        <text class="cell-label">性别</text>
        <text class="cell-value">{{ genderText }}</text>
      </view>
      <view class="cell">
        <text class="cell-label">宿舍</text>
        <text class="cell-value">{{ info.dormPath || '-' }}</text>
      </view>
      <view class="cell">
        <text class="cell-label">下单数</text>
        <text class="cell-value">{{ info.orderCount ?? 0 }}</text>
      </view>
    </view>

    <view class="card">
      <view class="cell arrow" @click="goOrders">
        <text class="cell-label">我的订单</text>
        <text class="cell-arrow">›</text>
      </view>
      <view class="cell arrow" @click="goChat">
        <text class="cell-label">智能客服</text>
        <text class="cell-arrow">›</text>
      </view>
      <view class="cell arrow" @click="goWallet">
        <text class="cell-label">我的钱包</text>
        <text class="cell-arrow">›</text>
      </view>
      <view class="cell arrow" @click="goRider">
        <text class="cell-label">骑手中心</text>
        <text class="cell-arrow">›</text>
      </view>
      <view class="cell arrow" @click="goEdit">
        <text class="cell-label">编辑资料</text>
        <text class="cell-arrow">›</text>
      </view>
      <view class="cell arrow" @click="goPassword">
        <text class="cell-label">修改密码</text>
        <text class="cell-arrow">›</text>
      </view>
      <view class="cell arrow" @click="handleLogout">
        <text class="cell-label danger">退出登录</text>
        <text class="cell-arrow">›</text>
      </view>
    </view>

    <!-- 协议签署弹窗：存量用户补签 / 协议更新重签 -->
    <agreement-modal ref="agreementModal" />
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getUserInfo } from '../../api/user'
import { logout } from '../../api/auth'
import { getAuth, clearAuth } from '../../utils/auth'
import AgreementModal from '../../components/agreement-modal.vue'

const agreementModal = ref(null)

const info = ref({})
const defaultAvatar = '/static/default-avatar.jpg'

const genderText = computed(() => ['未知', '男', '女'][info.value.gender ?? 0])

onShow(() => {
  if (!getAuth().tokenValue) {
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }
  // 协议补签/更新重签检查（有待签才弹窗，接口静默失败不打扰）
  agreementModal.value?.check()
  getUserInfo()
    .then((data) => {
      info.value = data || {}
    })
    .catch(() => {})
})

function goEdit() {
  uni.navigateTo({ url: '/pages/profile-edit/profile-edit' })
}

function goOrders() {
  uni.navigateTo({ url: '/pages/order/my' })
}

function goChat() {
  uni.navigateTo({ url: '/pages/service-chat/service-chat' })
}

function goWallet() {
  uni.navigateTo({ url: '/pages/wallet/wallet' })
}

function goRider() {
  uni.navigateTo({ url: '/pages/rider/apply' })
}

function goPassword() {
  uni.navigateTo({ url: '/pages/password/password' })
}

async function handleLogout() {
  const confirmed = await new Promise((resolve) => {
    uni.showModal({ title: '提示', content: '确定要退出登录吗？', success: (res) => resolve(res.confirm) })
  })
  if (!confirmed) return
  try {
    await logout()
  } catch (e) {
    // token 失效时也继续本地登出
  }
  clearAuth()
  uni.reLaunch({ url: '/pages/login/login' })
}
</script>

<style scoped>
.user-card {
  display: flex;
  align-items: center;
  gap: 24rpx;
}

.avatar {
  width: 128rpx;
  height: 128rpx;
  border-radius: 50%;
  background: #f5f6fa;
}

.nickname {
  font-size: 34rpx;
  font-weight: 600;
  color: #303133;
}

.student-no {
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #909399;
}

.status {
  margin-top: 8rpx;
  font-size: 22rpx;
}

.status .ok {
  color: #67c23a;
}

.status .bad {
  color: #f56c6c;
}

.cell {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f0f1f5;
}

.cell:last-child {
  border-bottom: none;
}

.cell-label {
  color: #303133;
  font-size: 28rpx;
}

.cell-label.danger {
  color: #f56c6c;
}

.cell-value {
  color: #909399;
  font-size: 26rpx;
}

.cell-arrow {
  color: #c0c4cc;
  font-size: 32rpx;
}
</style>
