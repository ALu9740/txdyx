<template>
  <view class="page login-page">
    <theme-fab />
    <view class="brand">
      <image class="brand-logo" src="/static/logo.jpg" mode="aspectFill" />
      <h1 class="brand-name">同学带一下</h1>
      <view class="brand-slogan">校园代取快递 · 让生活更省心</view>
    </view>

    <view class="card">
      <view class="form-item">
        <view class="form-label">学号</view>
        <uni-easyinput v-model="form.studentNo" placeholder="请输入学号" :maxlength="10" />
      </view>
      <view class="form-item">
        <view class="form-label">密码</view>
        <uni-easyinput
          v-model="form.password"
          type="password"
          placeholder="请输入密码"
          @confirm="handleLogin"
        />
      </view>
      <view class="btn-primary" :class="{ disabled: loading }" @click="handleLogin">
        {{ loading ? '登录中...' : '登 录' }}
      </view>

      <view class="login-links">
        <text class="link" @click="goRegister">没有账号？去注册</text>
        <text class="link" @click="goForgot">忘记密码</text>
      </view>
    </view>

    <captcha-popup v-model:show="captchaShow" @success="onCaptchaSuccess" />
  </view>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { login } from '../../api/auth'
import { setAuth } from '../../utils/auth'
import CaptchaPopup from '../../components/captcha-popup.vue'
import ThemeFab from '../../components/theme-fab.vue'

const form = reactive({
  studentNo: '',
  password: ''
})
const loading = ref(false)
const captchaShow = ref(false)

function handleLogin() {
  if (loading.value) return
  if (!form.studentNo || !form.password) {
    uni.showToast({ title: '请输入学号和密码', icon: 'none' })
    return
  }
  // 点击登录先弹出行为验证码，验证通过后再提交登录
  captchaShow.value = true
}

async function onCaptchaSuccess(captchaId) {
  loading.value = true
  try {
    const vo = await login({ ...form, captchaId })
    setAuth(vo)
    uni.showToast({ title: '登录成功', icon: 'success' })
    setTimeout(() => {
      uni.switchTab({ url: '/pages/home/home' })
    }, 500)
  } catch (e) {
    // 错误提示已由 request 层统一弹出；凭证一次性，失败后需重新验证
  } finally {
    loading.value = false
  }
}

function goRegister() {
  uni.navigateTo({ url: '/pages/register/register' })
}

function goForgot() {
  uni.navigateTo({ url: '/pages/forgot/forgot' })
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 64rpx 48rpx;
  box-sizing: border-box;
  background: var(--bg);
}

.brand {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40rpx 0 64rpx;
}

.brand-logo {
  width: 140rpx;
  height: 140rpx;
  border-radius: 32rpx;
  border: 1px solid var(--card-edge);
}

.brand-name {
  margin: 28rpx 0 0;
  font-size: 40rpx;
  font-weight: 700;
  color: var(--text-1);
  letter-spacing: 2rpx;
}

.brand-slogan {
  margin-top: 12rpx;
  font-size: 26rpx;
  color: var(--text-2);
}

.login-links {
  display: flex;
  justify-content: space-between;
  margin-top: 32rpx;
}
</style>
