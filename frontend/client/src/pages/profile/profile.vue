<template>
  <view class="page">
    <!-- 主题选择：一行三卡片（自动按时间 18:00–6:00 深色 / 浅色 / 深色） -->
    <view class="theme-row">
      <view
        v-for="opt in themeOptions"
        :key="opt.value"
        class="theme-opt"
        :class="{ on: themeMode === opt.value }"
        @click="pickTheme(opt.value)"
      >
        <view class="theme-dot" :class="opt.value" />
        <text class="theme-opt-label">{{ opt.label }}</text>
      </view>
    </view>

    <!-- 用户信息未就绪：头像/昵称/信息行/入口行换灰块（主题三卡片保持真实可交互） -->
    <view v-if="!infoLoaded">
      <view class="card user-card skeleton">
        <view class="sk sk-avatar"></view>
        <view class="user-meta">
          <view class="sk sk-nick"></view>
          <view class="sk sk-uno"></view>
          <view class="sk sk-ustatus"></view>
        </view>
      </view>
      <view class="card skeleton">
        <view v-for="i in 4" :key="i" class="cell">
          <view class="sk sk-cell-label"></view>
          <view class="sk sk-cell-value"></view>
        </view>
      </view>
      <view class="card skeleton">
        <view v-for="i in 5" :key="i" class="cell">
          <view class="sk sk-cell-label"></view>
          <view class="sk sk-cell-value"></view>
        </view>
      </view>
    </view>

    <template v-else>
    <view class="card user-card">
      <image
        class="avatar img-in"
        :class="{ 'img-loaded': avatarLoaded }"
        :src="info.avatarUrl || defaultAvatar"
        mode="aspectFill"
        @load="avatarLoaded = true"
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

    <!-- 头像违规反馈：封禁后头像已重置为默认，提示重新上传 -->
    <view v-if="info.avatarStatus === 1" class="avatar-ban-tip" @click="goEdit">
      <view class="ban-badge">!</view>
      <view class="ban-body">
        <view class="ban-title">头像违规，已重置为默认头像</view>
        <view class="ban-desc">
          {{ info.avatarBanReason ? '原因：' + info.avatarBanReason + '。' : '' }}请重新上传合规头像
        </view>
      </view>
      <text class="ban-arrow">去上传 ›</text>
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
      <view class="cell arrow" @click="goChat">
        <text class="cell-label">智能客服</text>
        <text class="cell-arrow">›</text>
      </view>
      <view class="cell arrow" @click="goWallet">
        <text class="cell-label">我的钱包</text>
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
    </template>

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
import { useTheme } from '../../utils/theme'

const { mode: themeMode, setThemeMode } = useTheme()

// 头像模糊渐显
const avatarLoaded = ref(false)

const themeOptions = [
  { value: 'auto', label: '自动' },
  { value: 'light', label: '浅色' },
  { value: 'dark', label: '深色' }
]

function pickTheme(value) {
  setThemeMode(value)
}

const agreementModal = ref(null)

const info = ref({})
const defaultAvatar = '/static/default-avatar.jpg'
// 首屏骨架：用户信息首次拉取结束（成功或失败）前显示占位块
const infoLoaded = ref(false)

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
    .finally(() => {
      infoLoaded.value = true
    })
})

function goEdit() {
  uni.navigateTo({ url: '/pages/profile-edit/profile-edit' })
}

function goChat() {
  uni.navigateTo({ url: '/pages/service-chat/service-chat' })
}

function goWallet() {
  uni.navigateTo({ url: '/pages/wallet/wallet' })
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
/* 首屏骨架占位块 */
.sk-avatar {
  width: 128rpx;
  height: 128rpx;
  border-radius: 50%;
  flex-shrink: 0;
}

.sk-nick {
  width: 40%;
  height: 34rpx;
}

.sk-uno {
  width: 46%;
  height: 24rpx;
  margin-top: 14rpx;
}

.sk-ustatus {
  width: 24%;
  height: 22rpx;
  margin-top: 14rpx;
}

.sk-cell-label {
  width: 150rpx;
  height: 28rpx;
}

.sk-cell-value {
  width: 34%;
  height: 26rpx;
}

/* 主题选择：一行三卡片，选中态品牌蓝描边 + 弱底 */
.theme-row {
  display: flex;
  gap: 20rpx;
  margin-bottom: 24rpx;
}

.theme-opt {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  padding: 28rpx 0;
  background: var(--card);
  border: 2rpx solid var(--card-edge);
  border-radius: 24rpx;
  transition: border-color var(--dur-fast) var(--ease-out-quint),
    background-color var(--dur-fast) var(--ease-out-quint),
    transform var(--dur-fast) var(--ease-spring);
}

.theme-opt:active {
  transform: scale(0.97);
}

.theme-opt.on {
  border-color: var(--brand);
  background: var(--brand-weak);
}

/* 指示圆点：自动 = 半明半暗（按时间 18:00–6:00 深色），浅色 = 日，深色 = 夜 */
.theme-dot {
  width: 36rpx;
  height: 36rpx;
  border-radius: 50%;
  border: 1px solid var(--card-edge);
}

.theme-dot.auto {
  background: linear-gradient(90deg, #ffffff 50%, #000000 50%);
}

.theme-dot.light {
  background: #ffffff;
}

.theme-dot.dark {
  background: #000000;
}

.theme-opt.on .theme-dot {
  border-color: var(--brand);
}

.theme-opt-label {
  font-size: 24rpx;
  color: var(--text-2);
}

.theme-opt.on .theme-opt-label {
  color: var(--brand-weak-ink);
  font-weight: 600;
}

.user-card {
  display: flex;
  align-items: center;
  gap: 24rpx;
}

/* 头像违规提示条：弱警示底 + 警示墨 */
.avatar-ban-tip {
  display: flex;
  align-items: center;
  gap: 20rpx;
  background: var(--warn-weak);
  border: 1rpx solid var(--warn);
  border-radius: 24rpx;
  padding: 24rpx;
  margin-bottom: 24rpx;
  transition: transform var(--dur-fast) var(--ease-spring);
}

.avatar-ban-tip:active {
  transform: scale(0.98);
}

.ban-badge {
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  background: var(--warn);
  color: #ffffff;
  font-size: 26rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.ban-body {
  flex: 1;
  min-width: 0;
}

.ban-title {
  font-size: 26rpx;
  font-weight: 600;
  color: var(--warn);
}

.ban-desc {
  margin-top: 6rpx;
  font-size: 22rpx;
  color: var(--text-2);
  line-height: 1.5;
}

.ban-arrow {
  font-size: 22rpx;
  color: var(--warn);
  flex-shrink: 0;
}

.avatar {
  width: 128rpx;
  height: 128rpx;
  border-radius: 50%;
  background: var(--bg);
}

.nickname {
  font-size: 34rpx;
  font-weight: 600;
  color: var(--text-1);
}

.student-no {
  margin-top: 8rpx;
  font-size: 24rpx;
  color: var(--text-3);
}

.status {
  margin-top: 8rpx;
  font-size: 22rpx;
}

.status .ok {
  color: var(--ok);
}

.status .bad {
  color: var(--bad);
}

.cell {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 0;
  border-bottom: 1rpx solid var(--divider);
}

.cell:last-child {
  border-bottom: none;
}

.cell-label {
  color: var(--text-1);
  font-size: 28rpx;
}

.cell-label.danger {
  color: var(--bad);
}

.cell-value {
  color: var(--text-3);
  font-size: 26rpx;
}

.cell-arrow {
  color: var(--text-4);
  font-size: 32rpx;
}
</style>
