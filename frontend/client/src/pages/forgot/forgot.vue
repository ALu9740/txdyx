<template>
  <view class="page">
    <theme-fab />
    <view class="card">
      <view class="form-item">
        <view class="form-label">邮箱</view>
        <uni-easyinput v-model="form.email" placeholder="请输入邮箱" :maxlength="128" />
      </view>

      <view class="form-item">
        <view class="form-label">邮箱验证码</view>
        <view class="code-row">
          <uni-easyinput v-model="form.code" placeholder="请输入邮箱验证码" :maxlength="6" />
          <view class="code-btn" :class="{ disabled: counting }" @click="handleSendCode">
            {{ counting ? `${countdown}s 后重发` : '发送验证码' }}
          </view>
        </view>
      </view>

      <view class="form-item">
        <view class="form-label">新密码</view>
        <uni-easyinput v-model="newPassword" type="password" placeholder="请输入新密码" :maxlength="32" />
      </view>

      <view class="form-item">
        <view class="form-label">确认新密码</view>
        <uni-easyinput v-model="confirmPassword" type="password" placeholder="请再次输入新密码" :maxlength="32" />
      </view>

      <view class="btn-primary" :class="{ disabled: loading }" @click="handleReset">
        {{ loading ? '提交中...' : '重置密码' }}
      </view>
    </view>

    <captcha-popup v-model:show="captchaShow" @success="onCaptchaSuccess" />
  </view>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { sendEmailCode, resetPassword } from '../../api/auth'
import CaptchaPopup from '../../components/captcha-popup.vue'
import ThemeFab from '../../components/theme-fab.vue'

const form = reactive({
  email: '',
  code: ''
})
const newPassword = ref('')
const confirmPassword = ref('')
const captchaShow = ref(false)
const loading = ref(false)
const counting = ref(false)
const countdown = ref(60)

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const PWD_RE = /^(?=.*[a-zA-Z])(?=.*\d).{6,32}$/

function handleSendCode() {
  if (counting.value) return
  if (!EMAIL_RE.test(form.email)) {
    uni.showToast({ title: '请输入正确的邮箱', icon: 'none' })
    return
  }
  sendEmailCode({ email: form.email, scene: 'reset' })
    .then(() => {
      uni.showToast({ title: '验证码已发送，请查收邮件', icon: 'none' })
      counting.value = true
      countdown.value = 60
      const timer = setInterval(() => {
        countdown.value--
        if (countdown.value <= 0) {
          clearInterval(timer)
          counting.value = false
        }
      }, 1000)
    })
    .catch(() => {})
}

function handleReset() {
  if (loading.value) return
  if (!EMAIL_RE.test(form.email)) {
    uni.showToast({ title: '请输入正确的邮箱', icon: 'none' })
    return
  }
  if (!form.code) {
    uni.showToast({ title: '请输入邮箱验证码', icon: 'none' })
    return
  }
  if (!PWD_RE.test(newPassword.value)) {
    uni.showToast({ title: '密码为6-32位且须包含字母和数字', icon: 'none' })
    return
  }
  if (newPassword.value !== confirmPassword.value) {
    uni.showToast({ title: '两次密码不一致', icon: 'none' })
    return
  }
  // 表单校验通过后弹出行为验证码，验证通过再提交重置
  captchaShow.value = true
}

async function onCaptchaSuccess(captchaId) {
  loading.value = true
  try {
    await resetPassword({
      email: form.email,
      code: form.code,
      newPassword: newPassword.value,
      confirmPassword: confirmPassword.value,
      captchaId
    })
    uni.showToast({ title: '密码重置成功，请登录', icon: 'success' })
    setTimeout(() => {
      uni.reLaunch({ url: '/pages/login/login' })
    }, 800)
  } catch (e) {
    // 凭证一次性，重置失败后需重新完成验证
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.code-row {
  display: flex;
  gap: 20rpx;
  align-items: center;
}

.code-row uni-easyinput {
  flex: 1;
}

.code-btn {
  flex-shrink: 0;
  padding: 0 28rpx;
  height: 72rpx;
  line-height: 72rpx;
  border-radius: 14rpx;
  background: var(--brand);
  color: #ffffff;
  font-size: 24rpx;
}

.code-btn.disabled {
  opacity: 0.5;
}
</style>
