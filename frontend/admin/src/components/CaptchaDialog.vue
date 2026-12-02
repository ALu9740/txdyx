<template>
  <el-dialog
    v-model="dialogVisible"
    title="安全验证"
    width="420px"
    align-center
    :close-on-click-modal="false"
    @open="load"
  >
    <div class="captcha-sub">请按提示依次点击文字</div>

    <div v-loading="loading" class="captcha-body">
      <img v-if="vo.templateImage" class="tip-img" :src="vo.templateImage" alt="提示图" />
      <div v-if="vo.backgroundImage" class="bg-wrap" ref="bgWrapRef" @click="handleClick">
        <img class="bg-img" :src="vo.backgroundImage" alt="验证码背景" />
        <span
          v-for="(dot, i) in dots"
          :key="i"
          class="click-dot"
          :style="{ left: dot.vx + 'px', top: dot.vy + 'px' }"
        >
          {{ i + 1 }}
        </span>
      </div>
    </div>

    <template #footer>
      <el-button @click="load">换一张</el-button>
      <el-button type="primary" :loading="checking" :disabled="!dots.length" @click="submit">
        确 认
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { generateCaptcha, checkCaptcha } from '../api/auth'

const props = defineProps({
  modelValue: { type: Boolean, default: false }
})

const emit = defineEmits(['update:modelValue', 'success'])

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const bgWrapRef = ref(null)
const loading = ref(false)
const checking = ref(false)
const vo = ref({})
const dots = ref([])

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

.bg-img {
  width: 100%;
  display: block;
  pointer-events: none;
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
</style>
