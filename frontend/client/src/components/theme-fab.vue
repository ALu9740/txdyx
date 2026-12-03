<template>
  <view class="theme-fab" :class="{ 'fab-press': pressed }" @click="cycleTheme" @touchstart="pressed = true" @touchend="pressed = false" @mousedown="pressed = true" @mouseup="pressed = false">
    <view class="fab-icon">
      <!-- 自动：半明半暗圆（按时间 18:00–6:00 深色） -->
      <svg v-if="mode === 'auto'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
        <circle cx="12" cy="12" r="8.5" />
        <path d="M12 3.5 A8.5 8.5 0 0 1 12 20.5 Z" fill="currentColor" stroke="none" />
      </svg>
      <!-- 浅色：太阳 -->
      <svg v-else-if="mode === 'light'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round">
        <circle cx="12" cy="12" r="4.5" />
        <path d="M12 2.5v2.2M12 19.3v2.2M2.5 12h2.2M19.3 12h2.2M5.3 5.3l1.6 1.6M17.1 17.1l1.6 1.6M18.7 5.3l-1.6 1.6M6.9 17.1l-1.6 1.6" />
      </svg>
      <!-- 深色：月牙 -->
      <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round">
        <path d="M20.5 13.2A8.5 8.5 0 1 1 10.8 3.5a7 7 0 0 0 9.7 9.7z" />
      </svg>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useTheme } from '../utils/theme'

const { mode, setThemeMode } = useTheme()
const pressed = ref(false)

const title = computed(() =>
  mode.value === 'auto'
    ? '当前：自动（18:00–6:00 深色），点击切换'
    : mode.value === 'light' ? '当前：浅色，点击切换' : '当前：深色，点击切换'
)

/* 点击循环：自动 → 浅色 → 深色 */
function cycleTheme() {
  const order = ['auto', 'light', 'dark']
  setThemeMode(order[(order.indexOf(mode.value) + 1) % order.length])
}
</script>

<style scoped>
/* 悬浮主题按钮：右上角圆形，卡纸底 + 描边，走令牌双套自动适配暗色 */
.theme-fab {
  position: fixed;
  top: calc(env(safe-area-inset-top, 0px) + 120rpx);
  right: 32rpx;
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  border: 1rpx solid var(--card-edge);
  background: var(--card);
  color: var(--text-2);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 20;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.12);
  transition: color var(--dur-fast) var(--ease-out-quint),
    background-color var(--dur-fast) var(--ease-out-quint),
    transform var(--dur-fast) var(--ease-spring);
}

.fab-press {
  transform: scale(0.94);
}

.fab-icon {
  width: 40rpx;
  height: 40rpx;
  display: flex;
}

.fab-icon svg {
  width: 100%;
  height: 100%;
}
</style>
