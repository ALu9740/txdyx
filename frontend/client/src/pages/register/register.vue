<template>
  <view class="page">
    <theme-fab />
    <view class="card">
      <view class="form-item">
        <view class="form-label">学号</view>
        <uni-easyinput v-model="form.studentNo" type="number" placeholder="请输入10位学号" :maxlength="10" />
      </view>

      <view class="form-item">
        <view class="form-label">密码</view>
        <uni-easyinput v-model="form.password" type="password" placeholder="请输入密码" :maxlength="32" />
      </view>

      <view class="form-item">
        <view class="form-label">确认密码</view>
        <uni-easyinput v-model="confirmPassword" type="password" placeholder="请再次输入密码" :maxlength="32" />
      </view>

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

      <view class="agree-row">
        <view class="agree-check" :class="{ checked: agreed }" @click="agreed = !agreed">
          <view v-if="agreed" class="check-dot"></view>
        </view>
        <view class="agree-text">
          我已阅读并同意<text class="agree-link" @click="viewAgreement('USER_AGREEMENT')">《用户服务协议》</text>与<text
            class="agree-link"
            @click="viewAgreement('PRIVACY_POLICY')"
            >《隐私政策》</text
          >
        </view>
      </view>

      <view class="btn-primary" :class="{ disabled: loading }" @click="handleRegister">
        {{ loading ? '注册中...' : '注 册' }}
      </view>
    </view>

    <captcha-popup v-model:show="captchaShow" @success="onCaptchaSuccess" />
  </view>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { sendEmailCode, register } from '../../api/auth'
import CaptchaPopup from '../../components/captcha-popup.vue'
import ThemeFab from '../../components/theme-fab.vue'

const form = reactive({
  studentNo: '',
  password: '',
  email: '',
  code: ''
})
const confirmPassword = ref('')
const agreed = ref(false)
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
  sendEmailCode({ email: form.email, scene: 'register' })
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

function handleRegister() {
  if (loading.value) return
  if (!/^\d{10}$/.test(form.studentNo)) {
    uni.showToast({ title: '学号须为10位数字', icon: 'none' })
    return
  }
  if (!PWD_RE.test(form.password)) {
    uni.showToast({ title: '密码为6-32位且须包含字母和数字', icon: 'none' })
    return
  }
  if (form.password !== confirmPassword.value) {
    uni.showToast({ title: '两次密码不一致', icon: 'none' })
    return
  }
  if (!EMAIL_RE.test(form.email)) {
    uni.showToast({ title: '请输入正确的邮箱', icon: 'none' })
    return
  }
  if (!form.code) {
    uni.showToast({ title: '请输入邮箱验证码', icon: 'none' })
    return
  }
  if (!agreed.value) {
    uni.showToast({ title: '请先阅读并同意相关协议', icon: 'none' })
    return
  }
  // 表单校验通过后弹出行为验证码，验证通过再提交注册
  captchaShow.value = true
}

function viewAgreement(code) {
  uni.navigateTo({ url: `/pages/agreement/agreement?code=${code}` })
}

async function onCaptchaSuccess(captchaId) {
  loading.value = true
  try {
    await register({ ...form, confirmPassword: confirmPassword.value, captchaId, agreed: agreed.value })
    uni.showToast({ title: '注册成功，请登录', icon: 'success' })
    setTimeout(() => {
      uni.reLaunch({ url: '/pages/login/login' })
    }, 800)
  } catch (e) {
    // 凭证一次性，注册失败后需重新完成验证
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* 注册协议勾选 */
.agree-row {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  margin-top: 36rpx;
}

.agree-check {
  flex-shrink: 0;
  width: 36rpx;
  height: 36rpx;
  margin-top: 2rpx;
  border-radius: 50%;
  border: 2rpx solid var(--brand-weak-ink);
  background: var(--brand-weak);
  display: flex;
  align-items: center;
  justify-content: center;
}

.agree-check.checked {
  background: var(--brand);
  border-color: var(--brand);
}

.check-dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
  background: #ffffff;
}

.agree-text {
  flex: 1;
  font-size: 24rpx;
  line-height: 1.7;
  color: var(--text-2);
}

.agree-link {
  color: var(--brand-strong);
}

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
