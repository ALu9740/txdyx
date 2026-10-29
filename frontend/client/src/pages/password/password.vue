<template>
  <view class="page">
    <nav-bar-back title="修改密码" />
    <view class="card">
      <view class="form-item">
        <view class="form-label">原密码</view>
        <uni-easyinput v-model="form.oldPassword" type="password" placeholder="请输入原密码" :maxlength="32" />
      </view>

      <view class="form-item">
        <view class="form-label">新密码</view>
        <uni-easyinput v-model="form.newPassword" type="password" placeholder="请输入新密码" :maxlength="32" />
      </view>

      <view class="form-item">
        <view class="form-label">确认新密码</view>
        <uni-easyinput v-model="confirmPassword" type="password" placeholder="请再次输入新密码" :maxlength="32" />
      </view>

      <view class="btn-primary" :class="{ disabled: saving }" @click="handleSubmit">
        {{ saving ? '提交中...' : '修改密码' }}
      </view>

      <view class="tip">修改成功后需重新登录，请牢记新密码</view>
    </view>
  </view>
</template>

<script setup>
import { reactive, ref } from 'vue'
import NavBarBack from '../../components/NavBarBack.vue'
import { changePassword } from '../../api/user'

const form = reactive({
  oldPassword: '',
  newPassword: ''
})
const confirmPassword = ref('')
const saving = ref(false)

const PWD_RE = /^(?=.*[a-zA-Z])(?=.*\d).{6,32}$/

function handleSubmit() {
  if (saving.value) return
  if (!form.oldPassword) {
    uni.showToast({ title: '请输入原密码', icon: 'none' })
    return
  }
  if (!PWD_RE.test(form.newPassword)) {
    uni.showToast({ title: '密码为6-32位且须包含字母和数字', icon: 'none' })
    return
  }
  if (form.newPassword !== confirmPassword.value) {
    uni.showToast({ title: '两次密码不一致', icon: 'none' })
    return
  }

  saving.value = true
  changePassword({ ...form, confirmPassword: confirmPassword.value })
    .then(() => {
      uni.showToast({ title: '修改成功', icon: 'success' })
      setTimeout(() => {
        uni.navigateBack()
      }, 600)
    })
    .catch(() => {})
    .finally(() => {
      saving.value = false
    })
}
</script>

<style scoped>
.tip {
  margin-top: 24rpx;
  text-align: center;
  font-size: 22rpx;
  color: #c0c4cc;
}
</style>
