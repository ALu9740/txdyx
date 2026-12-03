<template>
  <view v-if="visible" class="captcha-mask" @click="close">
    <view class="captcha-panel" @click.stop>
      <view class="captcha-head">
        <text class="captcha-title">安全验证</text>
        <text class="captcha-close" @click="close">×</text>
      </view>
      <view class="captcha-subtitle">{{ subTip }}</view>

      <view class="captcha-loading" v-if="loading">
        <text>验证码加载中...</text>
      </view>

      <template v-else>
        <!-- 文字点选验证码 -->
        <template v-if="isClick">
          <image
            class="tip-img img-in"
            :class="{ 'img-loaded': loaded.tip }"
            :src="vo.templateImage"
            mode="widthFix"
            @load="loaded.tip = true"
          />
          <view class="bg-wrap" @click="handleClick">
            <image
              class="bg-img img-in"
              :class="{ 'img-loaded': loaded.bg }"
              :src="vo.backgroundImage"
              mode="widthFix"
              @load="loaded.bg = true"
            />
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

        <!-- 滑块 / 旋转验证码：底图 + 覆盖图层 + 底部拖动条 -->
        <template v-else>
          <view class="bg-wrap drag-wrap">
            <image
              class="bg-img img-in"
              :class="{ 'img-loaded': loaded.bg }"
              :src="vo.backgroundImage"
              mode="widthFix"
              @load="loaded.bg = true"
            />
            <image
              v-if="vo.templateImage"
              class="overlay-img img-in"
              :class="{ 'img-loaded': loaded.ov }"
              :src="vo.templateImage"
              mode="widthFix"
              :style="overlayStyle"
              @load="loaded.ov = true"
            />
          </view>
          <view
            class="slider-track"
            @touchstart="onDragStart"
            @touchmove.stop.prevent="onDragMove"
            @touchend="onDragEnd"
          >
            <view class="slider-fill" :style="{ width: dragPx + 'px' }"></view>
            <text v-if="!dragged" class="slider-placeholder">
              {{ isRotate ? '拖动滑块，转正图片' : '拖动滑块，完成拼图' }}
            </text>
            <view class="slider-handle" :style="{ transform: `translateX(${dragPx}px)` }">
              <view class="handle-dots"></view>
            </view>
          </view>
        </template>
      </template>

      <view class="captcha-actions">
        <view class="captcha-btn" @click="load">换一张</view>
        <view
          v-if="isClick"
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
import { computed, getCurrentInstance, reactive, ref, watch } from 'vue'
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
const loaded = reactive({ tip: false, bg: false, ov: false })

/* 滑块/旋转拖动状态（px 像素空间） */
const dragPx = ref(0)
const dragged = ref(false)
const xImg = ref(0)
let dragSession = null

/* 当前验证码类型（由B端系统配置决定：文字点选/滑块/旋转） */
const isClick = computed(() => !vo.value.type || vo.value.type === 'WORD_IMAGE_CLICK')
const isRotate = computed(() => vo.value.type === 'ROTATE')

const subTip = computed(() => {
  if (isClick.value) return '请按提示依次点击文字'
  if (isRotate.value) return '拖动滑块，把图片转回正向'
  return '拖动滑块，把缺块拖到缺口位置拼合'
})

/* 覆盖图层随拖动联动：
 * 模板图（滑块小块/旋转盘）按 templateImageWidth/backgroundImageWidth 等比例渲染，
 * 不拉伸到全宽，避免缺块过大或过小；滑块用 translateX 相对自身宽度，旋转绕自身中心转 */
const overlayStyle = computed(() => {
  const bgW = vo.value.backgroundImageWidth
  if (!bgW) return {}
  const tpW = vo.value.templateImageWidth || bgW
  const widthPct = (tpW / bgW) * 100
  // 旋转验证码：模板图是「旋转盘宽 × 底图高」的窄条，盘位于条内正中；
  // 而底图缺口在底图正中，所以必须把窄条水平居中，否则盘会贴在左侧对不上缺口
  if (isRotate.value) {
    const ratio = xImg.value / bgW
    return {
      width: widthPct + '%',
      left: `calc(50% - ${widthPct / 2}%)`,
      transform: `rotate(${(ratio * 360).toFixed(2)}deg)`
    }
  }
  // 滑块：模板图窄条的拼图块贴条左边缘，left 保持 0，横向位移相对自身宽度
  return {
    width: widthPct + '%',
    transform: `translateX(${((xImg.value / tpW) * 100).toFixed(3)}%)`
  }
})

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
  resetDrag()
  loaded.tip = false
  loaded.bg = false
  loaded.ov = false
  try {
    vo.value = await generateCaptcha()
  } finally {
    loading.value = false
  }
}

function resetDrag() {
  dragPx.value = 0
  dragged.value = false
  xImg.value = 0
  dragSession = null
}

/* ===== 文字点选 ===== */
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

/* ===== 滑块 / 旋转 ===== */
function onDragStart(e) {
  if (loading.value || checking.value) return
  const touch = e.touches && e.touches[0]
  if (!touch) return
  dragSession = {
    startX: touch.clientX,
    t0: Date.now(),
    trackW: 0
  }
  // 量取拖动条宽度（rpx 自适应），换算最大可拖距离
  uni
    .createSelectorQuery()
    .in(instance?.proxy)
    .select('.slider-track')
    .boundingClientRect((rect) => {
      if (rect && dragSession) {
        dragSession.trackW = rect.width
      }
    })
    .exec()
}

function onDragMove(e) {
  if (!dragSession || !vo.value.backgroundImageWidth) return
  const touch = e.touches && e.touches[0]
  if (!touch) return
  // 滑道与手柄同比例（88rpx 手柄 / 576rpx 滑道）
  const trackW = dragSession.trackW || 320
  const maxDrag = Math.max(trackW * (1 - 88 / 576), 1)
  const dx = Math.min(Math.max(touch.clientX - dragSession.startX, 0), maxDrag)
  dragPx.value = dx
  dragged.value = true
  // 拖动量映射到验证码底图坐标系（0 → 底图宽-10）
  xImg.value = (dx / maxDrag) * (vo.value.backgroundImageWidth - 10)
}

function onDragEnd() {
  if (!dragSession) return
  if (dragPx.value < 6) {
    // 视为误触，复位
    resetDrag()
    return
  }
  submitDrag(dragSession)
}

async function submitDrag(session) {
  if (checking.value) return
  checking.value = true
  const stopTime = Date.now()
  try {
    await checkCaptcha(vo.value.id, {
      bgImageWidth: vo.value.backgroundImageWidth,
      bgImageHeight: vo.value.backgroundImageHeight,
      templateImageWidth: vo.value.templateImageWidth,
      templateImageHeight: vo.value.templateImageHeight,
      startTime: session.t0,
      stopTime,
      // 均匀采样轨迹（首点 down、尾点 up，y 带轻微抖动拟人）
      trackList: buildTrackList(xImg.value, session.t0, stopTime)
    })
    uni.showToast({ title: '验证通过', icon: 'success' })
    emit('success', vo.value.id)
    close()
  } catch (e) {
    uni.showToast({ title: '验证失败，请重试', icon: 'none' })
    load()
  } finally {
    checking.value = false
  }
}

function buildTrackList(finalX, t0, t1) {
  const n = 14
  const yJitter = [0, 1, 2, 1, 0, 2, 1, 0, 1, 2, 0, 1, 0, 0]
  const list = []
  for (let i = 0; i < n; i++) {
    const x = Math.round((finalX * i) / (n - 1))
    const t = Math.round(t0 + ((t1 - t0) * i) / (n - 1))
    list.push({
      x,
      y: yJitter[i % yJitter.length],
      t,
      type: i === 0 ? 'down' : i === n - 1 ? 'up' : 'move'
    })
  }
  return list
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

/* 滑块/旋转的覆盖图层：与底图同尺寸的透明画布（含缺块/旋转盘） */
.overlay-img {
  position: absolute;
  left: 0;
  top: 0;
  max-width: 100%;
  pointer-events: none;
  will-change: transform;
  transform-origin: center;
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

/* ===== 滑块拖动条 ===== */
.slider-track {
  position: relative;
  height: 88rpx;
  margin-top: 20rpx;
  border-radius: 16rpx;
  background: var(--divider);
  overflow: hidden;
}

.slider-fill {
  position: absolute;
  left: 0;
  top: 0;
  height: 100%;
  background: var(--brand-weak);
}

.slider-placeholder {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  color: var(--text-3);
  pointer-events: none;
}

.slider-handle {
  position: absolute;
  left: 0;
  top: 0;
  width: 88rpx;
  height: 88rpx;
  border-radius: 16rpx;
  background: var(--brand);
  display: flex;
  align-items: center;
  justify-content: center;
  will-change: transform;
}

/* 拖动手柄的三条竖点 */
.handle-dots,
.handle-dots::before,
.handle-dots::after {
  width: 6rpx;
  height: 28rpx;
  border-radius: 4rpx;
  background: #ffffff;
}

.handle-dots {
  position: relative;
}

.handle-dots::before,
.handle-dots::after {
  content: '';
  position: absolute;
}

.handle-dots::before {
  left: -12rpx;
}

.handle-dots::after {
  left: 12rpx;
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
