import request from './request'

// AI 接口走大模型，耗时比普通接口长，单独放宽到 60s
const AI_TIMEOUT = 60000

// 发单助手：一句话解析发单信息（已对齐驿站 / 宿舍 ID）
export function orderAssist(text) {
  return request({
    url: '/api/ai/order-assist',
    method: 'POST',
    data: { text },
    timeout: AI_TIMEOUT
  })
}

// 智能客服：发送消息，返回助手回复文本
export function sendChatMessage(message) {
  return request({
    url: '/api/ai/chat',
    method: 'POST',
    data: { message },
    timeout: AI_TIMEOUT
  })
}

// 智能客服：历史消息（时间正序）
export function getChatHistory() {
  return request({ url: '/api/ai/chat/history', timeout: AI_TIMEOUT })
}

// 转人工：提交工单（已有未关闭工单则幂等返回）
export function requestManual() {
  return request({ url: '/api/ai/chat/manual', method: 'POST', timeout: AI_TIMEOUT })
}

// 转人工：我的未关闭工单状态（无则返回 null）
export function getManualStatus() {
  return request({ url: '/api/ai/chat/manual', timeout: AI_TIMEOUT })
}
