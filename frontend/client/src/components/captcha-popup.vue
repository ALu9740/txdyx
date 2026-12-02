<template>
  <view v-if="visible" class="captcha-mask" @click="close">
    <view class="captcha-panel" @click.stop>
      <view class="captcha-head">
        <text class="captcha-title">安全验证</text>
        <text class="captcha-close" @click="close">×</text>
      </view>
      <view class="captcha-subtitle">请按提示依次点击文字</view>

      <view class="captcha-loading" v-if="loading">
        <text>验证码加载中...</text>
      </view>

      <template v-else>
        <image class="tip-img" :src="vo.templateImage" mode="widthFix" />
        <view class="bg-wrap" @click="handleClick">
          <image class="bg-img" :src="vo.backgroundImage" mode="widthFix" />
          <view
            v-for="(dot, i) in dots"
            :key="i"
            class="click-dot"
            :style="{ left: dot.viewX + 'px', top: dot.viewY + 'px' }"
          >
            {{ i + 1 }}
          </view>
        </view>
      </template>

      <view class="captcha-actions">
        <view class="captcha-btn" @click="load">换一张</view>
        <view
          class="captcha-btn primary"
          :class="{ disabled: !dots.length || checking }"
          @click="submit"
        >
          {{ checking ? '校验中...' : '确认' }}
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { getCurrentInstance, ref, watch } from 'vue'
import { generateCaptcha, checkCaptcha } from '../api/auth'

const props = defineProps({
  show: { type: Boolean, default: false }
})

const emit = defineEmits(['update:show', 'success'])

const instance = getCurrentInstance()
const visible = ref(false)
const loading = ref(false)
const checking = ref(false)
const vo = ref({})
const dots = ref([])

watch(
  () => props.show,
  (val) => {
    visible.value = val
    if (val) {
      load()
    }
  }
)

async function load() {
  loading.value = true
  dots.value = []
  try {
    vo.value = await generateCaptcha()
  } finally {
    loading.value = false
  }
}

function handleClick(e) {
  if (loading.value || checking.value) return
  if (dots.value.length >= 5) return
  const query = uni.createSelectorQuery().in(instance?.proxy)
  query
    .select('.bg-img')
    .boundingClientRect((rect) => {
      if (!rect) return
      // uni H5 的 detail.x/y 即视口坐标（等价 clientX/Y），rect 也是视口坐标，直接相减即可；
      // 不能再减 window 滚动量，否则窗口存在滚动时落点会被算出负值，点击被静默判定为出界
      const px = e.detail && typeof e.detail.x === 'number' ? e.detail.x : e.clientX
      const py = e.detail && typeof e.detail.y === 'number' ? e.detail.y : e.clientY
      const cx = px - rect.left
      const cy = py - rect.top
      if (cx < 0 || cy < 0 || cx > rect.width || cy > rect.height) return
      const x = Math.round((cx / rect.width) * vo.value.backgroundImageWidth)
      const y = Math.round((cy / rect.height) * vo.value.backgroundImageHeight)
      dots.value.push({ x, y, t: Date.now(), type: 'CLICK', viewX: cx, viewY: cy })
    })
    .exec()
}

async function submit() {
  if (!dots.value.length || checking.value) {
    if (!dots.value.length) {
      uni.showToast({ title: '请先点击图中文字', icon: 'none' })
    }
    return
  }
  checking.value = true
  try {
    const track = {
      bgImageWidth: vo.value.backgroundImageWidth,
      bgImageHeight: vo.value.backgroundImageHeight,
      // tianai 校验器按 type=CLICK 过滤轨迹点，缺少该字段会导致校验必败
      trackList: dots.value.map((d) => ({ x: d.x, y: d.y, t: d.t, type: d.type }))
    }
    await checkCaptcha(vo.value.id, track)
    uni.showToast({ title: '验证通过', icon: 'success' })
    emit('success', vo.value.id)
    close()
  } catch (e) {
    uni.showToast({ title: '验证失败，请重试', icon: 'none' })
    dots.value = []
    load()
  } finally {
    checking.value = false
  }
}

function close() {
  visible.value = false
  emit('update:show', false)
}
</script>

<style scoped>
.captcha-mask {
  position: fixed;
  inset: 0;
  background: var(--mask);
  z-index: 999;
  display: flex;
  align-items: center;
  justify-content: center;
}

.captcha-panel {
  width: 640rpx;
  background: var(--card);
  border-radius: 24rpx;
  padding: 32rpx;
  box-sizing: border-box;
  box-shadow: 0 16rpx 48rpx rgba(15, 23, 42, 0.2);
}

.captcha-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.captcha-title {
  font-size: 32rpx;
  font-weight: 600;
  color: var(--text-1);
}

.captcha-close {
  font-size: 40rpx;
  line-height: 1;
  color: var(--text-2);
  padding: 4rpx 12rpx;
}

.captcha-subtitle {
  margin-top: 8rpx;
  font-size: 24rpx;
  color: var(--text-2);
  margin-bottom: 24rpx;
}

.captcha-loading {
  height: 400rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-2);
  font-size: 26rpx;
}

.tip-img {
  width: 100%;
  border-radius: 12rpx;
  margin-bottom: 16rpx;
  background: var(--divider);
}

.bg-wrap {
  position: relative;
  width: 100%;
  overflow: hidden;
  border-radius: 12rpx;
  background: var(--divider);
}

.bg-img {
  width: 100%;
  display: block;
}

.click-dot {
  position: absolute;
  width: 44rpx;
  height: 44rpx;
  border-radius: 50%;
  background: var(--brand);
  border: 2rpx solid #ffffff;
  color: #ffffff;
  font-size: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  transform: translate(-50%, -50%);
  pointer-events: none;
}

.captcha-actions {
  display: flex;
  gap: 24rpx;
  margin-top: 28rpx;
}

.captcha-btn {
  flex: 1;
  height: 80rpx;
  line-height: 80rpx;
  text-align: center;
  border-radius: 16rpx;
  font-size: 28rpx;
  border: 2rpx solid var(--card-edge);
  color: var(--text-2);
  background: var(--card);
}

.captcha-btn.primary {
  background: var(--brand);
  color: #ffffff;
  border-color: var(--brand);
}

.captcha-btn.disabled {
  opacity: 0.5;
}
</style>
