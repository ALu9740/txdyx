<template>
  <view v-if="visible" class="mask" @click="close">
    <view class="panel" @click.stop>
      <view class="head">
        <text class="title">取消订单</text>
        <text class="close" @click="close">×</text>
      </view>
      <view class="subtitle">
        {{ paid ? '取消后赏金将全额退回你的钱包' : '订单尚未支付，可直接取消' }}
      </view>

      <view class="chip-group">
        <view
          v-for="r in reasons"
          :key="r"
          class="chip"
          :class="{ active: selected === r }"
          @click="selectReason(r)"
        >{{ r }}</view>
      </view>

      <view v-if="selected === '其他原因'" class="custom-wrap">
        <textarea
          class="custom-input"
          v-model="customReason"
          placeholder="填写具体原因（选填，最多 256 字）"
          placeholder-class="placeholder"
          maxlength="256"
        />
      </view>

      <view class="actions">
        <view class="btn" @click="close">再想想</view>
        <view class="btn primary" :class="{ disabled: submitting }" @click="submit">
          {{ submitting ? '提交中...' : '确认取消' }}
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  show: { type: Boolean, default: false },
  // 已支付订单取消会退款，提示文案不同
  paid: { type: Boolean, default: false }
})

const emit = defineEmits(['update:show', 'confirm'])

const REASONS = ['不想要了', '信息填错了', '赏金设置不合理', '等不及了', '其他原因']

const visible = ref(false)
const selected = ref('')
const customReason = ref('')
const submitting = ref(false)

const reasons = REASONS

watch(
  () => props.show,
  (val) => {
    visible.value = val
    if (val) {
      selected.value = ''
      customReason.value = ''
      submitting.value = false
    }
  }
)

function selectReason(r) {
  if (submitting.value) return
  selected.value = selected.value === r ? '' : r
}

function submit() {
  if (submitting.value) return
  if (!selected.value) {
    uni.showToast({ title: '请选择或填写取消原因', icon: 'none' })
    return
  }
  const reason = selected.value === '其他原因'
    ? (customReason.value.trim() || '其他原因')
    : selected.value
  submitting.value = true
  emit('confirm', reason)
}

// 供父组件在接口失败后调起恢复按钮可点
function reset() {
  submitting.value = false
}

defineExpose({ reset })

function close() {
  if (submitting.value) return
  visible.value = false
  emit('update:show', false)
}
</script>

<style scoped>
.mask {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.5);
  z-index: 999;
  display: flex;
  align-items: center;
  justify-content: center;
}

.panel {
  width: 640rpx;
  background: #ffffff;
  border-radius: 24rpx;
  padding: 32rpx;
  box-sizing: border-box;
  box-shadow: 0 16rpx 48rpx rgba(15, 23, 42, 0.2);
}

.head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-size: 32rpx;
  font-weight: 600;
  color: #1f2937;
}

.close {
  font-size: 40rpx;
  line-height: 1;
  color: #6b7280;
  padding: 4rpx 12rpx;
}

.subtitle {
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #6b7280;
  margin-bottom: 24rpx;
}

.chip-group {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.chip {
  padding: 14rpx 26rpx;
  border-radius: 999rpx;
  border: 2rpx solid #e5e7eb;
  color: #4b5563;
  font-size: 26rpx;
  background: #ffffff;
}

.chip.active {
  background: #2563eb;
  color: #ffffff;
  border-color: #2563eb;
}

.custom-wrap {
  margin-top: 20rpx;
}

.custom-input {
  width: 100%;
  height: 140rpx;
  padding: 16rpx 20rpx;
  box-sizing: border-box;
  background: #f5f6fa;
  border-radius: 16rpx;
  font-size: 26rpx;
  color: #1f2937;
}

.placeholder {
  color: #6b7280;
}

.actions {
  display: flex;
  gap: 24rpx;
  margin-top: 28rpx;
}

.btn {
  flex: 1;
  height: 80rpx;
  line-height: 80rpx;
  text-align: center;
  border-radius: 16rpx;
  font-size: 28rpx;
  border: 2rpx solid #e5e7eb;
  color: #4b5563;
  background: #ffffff;
}

/* 取消订单是破坏性动作：用错误红平色 */
.btn.primary {
  background: #c0392b;
  color: #ffffff;
  border-color: #c0392b;
}

.btn.disabled {
  opacity: 0.5;
}
</style>
