<template>
  <view>
    <view class="nav-back" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="nav-bar">
        <view class="nav-btn" @click="goBack">
          <text class="nav-arrow">‹</text>
        </view>
        <text class="nav-title">{{ title }}</text>
        <view class="nav-btn-right"></view>
      </view>
    </view>
    <view class="nav-holder" :style="{ height: statusBarHeight + 44 + 'px' }"></view>
  </view>
</template>

<script setup>
import { ref } from 'vue'

// 自定义导航栏：uni-h5 自带返回按钮在页面栈=1（刷新后）时直接 reLaunch 到首页、绕过 onBackPress，
// 无法拦截。改用 custom 导航栏后返回行为由这里全权控制。
// H5 端 statusBarHeight 为 0，App 端为真实状态栏高度，两平台自适应。

const props = defineProps({
  title: { type: String, default: '' }
})

const statusBarHeight = ref(uni.getSystemInfoSync().statusBarHeight || 0)

function goBack() {
  if (getCurrentPages().length > 1) {
    uni.navigateBack()
  } else {
    // 刷新后页面栈只有本页：回首页而不是被踢回登录页（首页是 tab 页，须用 switchTab）
    uni.switchTab({ url: '/pages/home/home' })
  }
}
</script>

<style scoped>
.nav-back {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 999;
  background: var(--card);
  border-bottom: 1px solid var(--divider);
}

.nav-bar {
  height: 44px;
  display: flex;
  align-items: center;
  padding: 0 4px;
}

.nav-btn {
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.nav-arrow {
  font-size: 26px;
  font-weight: 600;
  color: var(--text-1);
  line-height: 1;
}

.nav-title {
  flex: 1;
  text-align: center;
  font-size: 16px;
  font-weight: 500;
  color: var(--text-1);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.nav-btn-right {
  width: 44px;
  flex-shrink: 0;
}

.nav-holder {
  width: 100%;
}
</style>
