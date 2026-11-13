<template>
  <view class="page">
    <nav-bar-back title="智能客服" />

    <view v-if="ticket" class="ticket-bar">
      {{ ticket.status === 0 ? '已转人工 · 客服正在赶来...' : '人工客服处理中 · 新消息会自动出现' }}
    </view>

    <scroll-view
      class="chat-body"
      scroll-y
      :scroll-into-view="scrollAnchor"
      scroll-with-animation
    >
      <view class="chat-list">
        <view v-if="!messages.length" class="chat-welcome">
          <view class="welcome-title">你好，我是智能客服小A</view>
          <view class="welcome-desc">发单、赏金、骑手、钱包等问题都可以问我</view>
          <view class="quick-list">
            <view
              v-for="q in quickQuestions"
              :key="q"
              class="quick-item"
              @click="send(q)"
            >{{ q }}</view>
          </view>
        </view>

        <view
          v-for="(m, i) in messages"
          :key="i"
          :id="'msg-' + i"
          class="msg-row"
          :class="{ mine: m.role === 'user' }"
        >
          <view class="bubble-wrap" :class="{ mine: m.role === 'user' }">
            <view v-if="m.role === 'assistant' && m.sender === 'ADMIN'" class="manual-badge">人工客服</view>
            <view class="bubble" :class="m.role === 'user' ? 'bubble-user' : 'bubble-ai'">
              <text class="bubble-text">{{ m.content }}</text>
            </view>
          </view>
        </view>

        <view v-if="pending" class="msg-row">
          <view class="bubble bubble-ai">
            <view class="typing">
              <view class="dot"></view>
              <view class="dot"></view>
              <view class="dot"></view>
            </view>
          </view>
        </view>
        <view id="msg-bottom" class="anchor"></view>
      </view>
    </scroll-view>

    <view class="input-bar">
      <view
        class="manual-btn"
        :class="{ off: !!ticket, busy: manualPending }"
        @click="handleRequestManual"
      >{{ ticket ? '已转人工' : '转人工' }}</view>
      <input
        class="chat-input"
        v-model="draft"
        :maxlength="500"
        placeholder="输入你的问题"
        placeholder-class="placeholder"
        confirm-type="send"
        @confirm="send(draft)"
      />
      <view
        class="send-btn"
        :class="{ disabled: pending || !draft.trim() }"
        @click="send(draft)"
      >发送</view>
    </view>
  </view>
</template>

<script setup>
import { nextTick, ref } from 'vue'
import { onHide, onShow, onUnload } from '@dcloudio/uni-app'
import NavBarBack from '../../components/NavBarBack.vue'
import { getChatHistory, getManualStatus, requestManual, sendChatMessage } from '../../api/ai'
import { getAuth } from '../../utils/auth'

const messages = ref([])
const draft = ref('')
const pending = ref(false)
const scrollAnchor = ref('')

/* ---------- 转人工 ---------- */
const ticket = ref(null)
const manualPending = ref(false)
let pollTimer = null

const quickQuestions = [
  '怎么发布代取单？',
  '赏金是怎么结算的？',
  '怎么成为骑手？',
  '订单可以取消吗？'
]

onShow(() => {
  if (!getAuth().tokenValue) {
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }
  loadHistory()
  refreshTicket()
})

onHide(() => {
  stopPolling()
})

onUnload(() => {
  stopPolling()
})

async function refreshTicket() {
  try {
    ticket.value = (await getManualStatus()) || null
    if (ticket.value) {
      startPolling()
    }
  } catch (e) {
    // 状态拉取失败不阻塞聊天
  }
}

async function handleRequestManual() {
  if (ticket.value || manualPending.value) {
    uni.showToast({ title: '已有进行中的工单，请等待客服回复', icon: 'none' })
    return
  }
  manualPending.value = true
  try {
    ticket.value = (await requestManual()) || null
    uni.showToast({ title: '已提交人工客服，请稍候', icon: 'none' })
    startPolling()
  } catch (e) {
    // request 已弹 toast
  } finally {
    manualPending.value = false
  }
}

/* ---------- 工单进行中轮询：拉历史消息 + 工单状态 ---------- */
const POLL_INTERVAL = 12000

function startPolling() {
  stopPolling()
  pollTimer = setInterval(pollOnce, POLL_INTERVAL)
}

function stopPolling() {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
}

async function pollOnce() {
  try {
    const [t, list] = await Promise.all([getManualStatus(), getChatHistory()])
    if (Array.isArray(list)) {
      messages.value = list
    }
    ticket.value = t || null
    if (!t || t.status === 2) {
      stopPolling()
      if (t && t.status === 2) {
        uni.showToast({ title: '本次人工服务已结束', icon: 'none' })
      }
    } else {
      scrollToBottom()
    }
  } catch (e) {
    // 单次轮询失败忽略，下一轮重试
  }
}

async function loadHistory() {
  try {
    const list = await getChatHistory()
    messages.value = Array.isArray(list) ? list : []
    scrollToBottom(false)
  } catch (e) {
    // 历史加载失败不阻塞新对话
  }
}

async function send(text) {
  const content = String(text || '').trim()
  if (!content || pending.value) return
  draft.value = ''
  messages.value.push({ role: 'user', content })
  scrollToBottom()
  pending.value = true
  try {
    const reply = await sendChatMessage(content)
    // 转人工期间后端返回 null：消息已送达人工客服，静默等待回复（轮询会自动刷出）
    if (reply) {
      messages.value.push({ role: 'assistant', sender: 'AI', content: reply })
    }
  } catch (e) {
    messages.value.push({
      role: 'assistant',
      sender: 'AI',
      content: 'AI 服务暂时不可用，请稍后再试，或点左下角「转人工」联系人工客服。'
    })
  } finally {
    pending.value = false
    scrollToBottom()
  }
}

function scrollToBottom(smooth = true) {
  nextTick(() => {
    scrollAnchor.value = ''
    nextTick(() => {
      scrollAnchor.value = smooth ? 'msg-bottom' : 'msg-bottom'
    })
  })
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #f5f6fa;
  display: flex;
  flex-direction: column;
}

.chat-body {
  flex: 1;
  height: calc(100vh - 220rpx);
  box-sizing: border-box;
}

/* 转人工状态条 */
.ticket-bar {
  margin: 16rpx 24rpx 0;
  padding: 16rpx 26rpx;
  border-radius: 18rpx;
  background: #e8f0fe;
  color: #1d4ed8;
  font-size: 24rpx;
}

.chat-list {
  padding: 24rpx 24rpx 40rpx;
}

/* 空状态欢迎 */
.chat-welcome {
  margin-top: 60rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.welcome-title {
  font-size: 34rpx;
  font-weight: 600;
  color: #1f2937;
}

.welcome-desc {
  margin-top: 12rpx;
  font-size: 26rpx;
  color: #6b7280;
}

.quick-list {
  width: 100%;
  margin-top: 48rpx;
  display: flex;
  flex-direction: column;
  gap: 18rpx;
}

.quick-item {
  background: #ffffff;
  border: 2rpx solid #e5e7eb;
  border-radius: 24rpx;
  padding: 26rpx 30rpx;
  font-size: 28rpx;
  color: #1d4ed8;
}

/* 消息气泡 */
.msg-row {
  display: flex;
  margin-bottom: 24rpx;
}

.msg-row.mine {
  justify-content: flex-end;
}

/* 气泡 + 人工徽标包裹层 */
.bubble-wrap {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  max-width: 78%;
}

.bubble-wrap.mine {
  align-items: flex-end;
}

.manual-badge {
  margin: 0 8rpx 8rpx 0;
  padding: 4rpx 16rpx;
  border-radius: 999rpx;
  background: #1d4ed8;
  color: #ffffff;
  font-size: 20rpx;
}

.bubble {
  max-width: 78%;
  border-radius: 28rpx;
  padding: 22rpx 28rpx;
}

.bubble-ai {
  background: #ffffff;
  border-top-left-radius: 8rpx;
}

.bubble-user {
  background: #e8f0fe;
  border-top-right-radius: 8rpx;
}

.bubble-text {
  font-size: 28rpx;
  line-height: 1.6;
  color: #1f2937;
  white-space: pre-wrap;
  word-break: break-all;
}

/* 输入中动画 */
.typing {
  display: flex;
  gap: 10rpx;
  padding: 6rpx 4rpx;
}

.dot {
  width: 12rpx;
  height: 12rpx;
  border-radius: 50%;
  background: #b6bcc8;
  animation: typing-blink 1.2s infinite ease-in-out;
}

.dot:nth-child(2) {
  animation-delay: 0.2s;
}

.dot:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing-blink {
  0%,
  80%,
  100% {
    opacity: 0.3;
  }
  40% {
    opacity: 1;
  }
}

.anchor {
  height: 2rpx;
}

/* 底部输入栏 */
.input-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  gap: 18rpx;
  padding: 18rpx 24rpx calc(18rpx + env(safe-area-inset-bottom));
  background: #ffffff;
  border-top: 1rpx solid #f0f1f5;
}

.chat-input {
  flex: 1;
  height: 80rpx;
  padding: 0 28rpx;
  border-radius: 999rpx;
  background: #f5f6fa;
  font-size: 28rpx;
  color: #1f2937;
}

/* 转人工按钮 */
.manual-btn {
  flex-shrink: 0;
  height: 80rpx;
  line-height: 80rpx;
  padding: 0 26rpx;
  border-radius: 999rpx;
  border: 2rpx solid #c7d7f8;
  color: #1d4ed8;
  font-size: 24rpx;
  font-weight: 500;
}

.manual-btn.off {
  border-color: #e5e7eb;
  color: #9ca3af;
}

.manual-btn.busy {
  opacity: 0.6;
}

.placeholder {
  color: #c0c4cc;
}

.send-btn {
  height: 80rpx;
  line-height: 80rpx;
  padding: 0 36rpx;
  border-radius: 999rpx;
  background: #1d4ed8;
  color: #ffffff;
  font-size: 28rpx;
  font-weight: 500;
}

.send-btn.disabled {
  background: #b6bcc8;
  pointer-events: none;
}
</style>
