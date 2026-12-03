<template>
  <el-dialog
    v-model="dialogVisible"
    title="安全验证"
    width="420px"
    align-center
    :close-on-click-modal="false"
    @open="load"
  >
    <div class="captcha-sub">{{ subTip }}</div>

    <div v-loading="loading" class="captcha-body">
      <!-- 文字点选验证码 -->
      <template v-if="isClick">
        <img
          v-if="vo.templateImage"
          class="tip-img img-in"
          :class="{ 'img-loaded': loaded.tip }"
          :src="vo.templateImage"
          alt="提示图"
          @load="loaded.tip = true"
        />
        <div v-if="vo.backgroundImage" class="bg-wrap" ref="bgWrapRef" @click="handleClick">
          <img
            class="bg-img img-in"
            :class="{ 'img-loaded': loaded.bg }"
            :src="vo.backgroundImage"
            alt="验证码背景"
            @load="loaded.bg = true"
          />
          <span
            v-for="(dot, i) in dots"
            :key="i"
            class="click-dot"
            :style="{ left: dot.vx + 'px', top: dot.vy + 'px' }"
          >
            {{ i + 1 }}
          </span>
        </div>
      </template>

      <!-- 滑块 / 旋转验证码：底层图 + 覆盖图层 + 底部拖动条 -->
      <template v-else>
        <div v-if="vo.backgroundImage" class="bg-wrap drag-wrap" ref="bgWrapRef">
          <img
            class="bg-img img-in"
            :class="{ 'img-loaded': loaded.bg }"
            :src="vo.backgroundImage"
            alt="验证码背景"
            @load="loaded.bg = true"
          />
          <img
            v-if="vo.templateImage"
            class="overlay-img img-in"
            :class="{ 'img-loaded': loaded.ov }"
            :src="vo.templateImage"
            :style="overlayStyle"
            alt="验证码图层"
            @load="loaded.ov = true"
          />
        </div>
        <div class="slider-track" ref="trackRef">
          <div class="slider-rail"></div>
          <div class="slider-fill" :style="{ width: dragPx + 'px' }"></div>
          <span v-if="!dragged" class="slider-placeholder">
            {{ isRotate ? '拖动滑块，转正图片' : '拖动滑块，完成拼图' }}
          </span>
          <div
            class="slider-handle"
            :style="{ transform: `translateX(${dragPx}px)` }"
            @pointerdown.prevent="onDragStart"
          >
            <span class="handle-dots"></span>
          </div>
        </div>
      </template>
    </div>

    <template #footer>
      <el-button @click="load">换一张</el-button>
      <el-button v-if="isClick" type="primary" :loading="checking" :disabled="!dots.length" @click="submit">
        确 认
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { generateCaptcha, checkCaptcha } from '../api/auth'

const HANDLE_W = 44

const props = defineProps({
  modelValue: { type: Boolean, default: false }
})

const emit = defineEmits(['update:modelValue', 'success'])

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const bgWrapRef = ref(null)
const trackRef = ref(null)
const loading = ref(false)
const checking = ref(false)
const vo = ref({})
const dots = ref([])
const loaded = reactive({ tip: false, bg: false, ov: false })

/* 滑块/旋转拖动状态 */
const dragPx = ref(0)
const dragged = ref(false)
const xImg = ref(0)
let dragSession = null

/* 当前验证码类型（B端系统配置可切换：文字点选/滑块/旋转） */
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

async function load() {
  loading.value = true
  dots.value = []
  resetDrag()
  loaded.tip = loaded.bg = loaded.ov = false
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
  const rect = bgWrapRef.value.getBoundingClientRect()
  const cx = e.clientX - rect.left
  const cy = e.clientY - rect.top
  if (cx < 0 || cy < 0 || cx > rect.width || cy > rect.height) return
  const x = Math.round((cx / rect.width) * vo.value.backgroundImageWidth)
  const y = Math.round((cy / rect.height) * vo.value.backgroundImageHeight)
  dots.value.push({ x, y, t: Date.now(), type: 'CLICK', vx: cx, vy: cy })
}

async function submit() {
  if (!dots.value.length || checking.value) {
    ElMessage.warning('请先点击图中文字')
    return
  }
  checking.value = true
  try {
    await checkCaptcha(vo.value.id, {
      bgImageWidth: vo.value.backgroundImageWidth,
      bgImageHeight: vo.value.backgroundImageHeight,
      // tianai 校验器按 type=CLICK 过滤轨迹点，缺少该字段会导致校验必败
      trackList: dots.value.map((d) => ({ x: d.x, y: d.y, t: d.t, type: d.type }))
    })
    ElMessage.success('验证通过')
    emit('success', vo.value.id)
    dialogVisible.value = false
  } catch (e) {
    ElMessage.error('验证失败，请重试')
    dots.value = []
    load()
  } finally {
    checking.value = false
  }
}

/* ===== 滑块 / 旋转 ===== */
function onDragStart(e) {
  if (loading.value || checking.value) return
  const track = trackRef.value
  if (!track) return
  dragSession = {
    startX: e.clientX,
    t0: Date.now(),
    maxDrag: Math.max(track.clientWidth - HANDLE_W, 1)
  }
  window.addEventListener('pointermove', onDragMove)
  window.addEventListener('pointerup', onDragEnd)
}

function onDragMove(e) {
  if (!dragSession) return
  const dx = Math.min(Math.max(e.clientX - dragSession.startX, 0), dragSession.maxDrag)
  dragPx.value = dx
  dragged.value = true
  // 拖动量映射到验证码底图坐标系（0 → 底图宽-10）
  xImg.value = (dx / dragSession.maxDrag) * (vo.value.backgroundImageWidth - 10)
}

function onDragEnd() {
  window.removeEventListener('pointermove', onDragMove)
  window.removeEventListener('pointerup', onDragEnd)
  if (!dragSession) return
  if (dragPx.value < 6) {
    // 视为误触，复位
    resetDrag()
    return
  }
  submitDrag(dragSession)
}

async function submitDrag(session) {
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
    ElMessage.success('验证通过')
    emit('success', vo.value.id)
    dialogVisible.value = false
  } catch (e) {
    ElMessage.error('验证失败，请重试')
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
</script>

<style scoped>
.captcha-sub {
  font-size: 13px;
  color: var(--ink-3);
  margin-bottom: 12px;
}

.captcha-body {
  min-height: 220px;
  user-select: none;
}

.tip-img {
  width: 100%;
  border-radius: 6px;
  margin-bottom: 12px;
  background: var(--sheet-2);
  display: block;
}

.bg-wrap {
  position: relative;
  width: 100%;
  overflow: hidden;
  border-radius: 6px;
  background: var(--sheet-2);
  cursor: crosshair;
}

.drag-wrap {
  cursor: default;
}

.bg-img {
  width: 100%;
  display: block;
  pointer-events: none;
}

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
  width: 22px;
  height: 22px;
  border-radius: 50%;
  background: var(--brand);
  border: 2px solid var(--sheet);
  color: var(--sheet);
  font-size: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  transform: translate(-50%, -50%);
  pointer-events: none;
}

/* ===== 滑块拖动条 ===== */
.slider-track {
  position: relative;
  height: 44px;
  margin-top: 12px;
  border-radius: 8px;
  background: var(--sheet-2);
  overflow: hidden;
}

.slider-rail,
.slider-fill {
  position: absolute;
  top: 0;
  left: 0;
  height: 100%;
}

.slider-fill {
  background: var(--brand-weak);
  transition: width var(--dur-fast) var(--ease-out-quint);
}

.slider-placeholder {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  color: var(--ink-3);
  pointer-events: none;
}

.slider-handle {
  position: absolute;
  top: 0;
  left: 0;
  width: 44px;
  height: 44px;
  border-radius: 8px;
  background: var(--brand);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: grab;
  touch-action: none;
  will-change: transform;
}

.slider-handle:active {
  cursor: grabbing;
}

/* 拖动手柄的三条竖点 */
.handle-dots,
.handle-dots::before,
.handle-dots::after {
  width: 3px;
  height: 14px;
  border-radius: 2px;
  background: var(--sheet);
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
  left: -6px;
}

.handle-dots::after {
  left: 6px;
}
</style>
