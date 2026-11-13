import request from './request'

// AI 接口走大模型，耗时比普通接口长，单独放宽到 60s
const AI_TIMEOUT = 60000

/* ---------- 风控中心 ---------- */

// 风险告警分页（riskType: BATCH_REGISTER/HIGH_CANCEL/FAKE_ORDER/WALLET_LOOP，status: 0待处理1已忽略2已处置）
export function aiRiskPage(params) {
  return request.get('/admin/ai/risk/page', { params })
}

// 立即扫描风控规则
export function aiRiskScan() {
  return request.post('/admin/ai/risk/scan', null, { timeout: AI_TIMEOUT })
}

// 处理告警（status: 1忽略 2处置）
export function aiRiskHandle(id, status, handleRemark) {
  return request.put(`/admin/ai/risk/${id}/handle`, { status, handleRemark })
}

// AI 解读单条告警，返回 { level, advice }
export function aiRiskRead(id) {
  return request.get(`/admin/ai/risk/${id}/ai-read`, { timeout: AI_TIMEOUT })
}

/* ---------- 自然语言查数 ---------- */

// 问数：返回 { sql, columns, rows, summary }
export function aiDataQuery(question) {
  return request.post('/admin/ai/data-query', { question }, { timeout: AI_TIMEOUT })
}

/* ---------- 人工客服工单 ---------- */

// 工单分页（query 参数：keyword 用户昵称/学号、handler 处理人昵称/学号、status 0待介入 1处理中 2已关闭）
export function aiManualPage(params) {
  return request.get('/admin/ai/manual/page', { params })
}

// 工单用户最近 50 条对话（时间正序）
export function aiManualMessages(id) {
  return request.get(`/admin/ai/manual/${id}/messages`, { timeout: AI_TIMEOUT })
}

// 管理员回复（会以"人工客服"身份出现在 C 端聊天页）
export function aiManualReply(id, content) {
  return request.post(`/admin/ai/manual/${id}/reply`, { content })
}

// 关闭工单
export function aiManualClose(id) {
  return request.put(`/admin/ai/manual/${id}/close`)
}

/* ---------- AI 模型配置（仅超级管理员） ---------- */

// 配置分页
export function aiConfigPage(params) {
  return request.get('/admin/sys/ai/config/page', { params })
}

// 新增 / 编辑（id 为空 = 新增；编辑时 apiKey 留空表示不修改）
export function aiConfigSave(data) {
  return request.post('/admin/sys/ai/config', data)
}

// 启用 / 停用（JSON 请求体）
export function aiConfigUpdateStatus(id, status) {
  return request.put(`/admin/sys/ai/config/${id}/status`, { status })
}

// 设为默认模型
export function aiConfigSetDefault(id) {
  return request.put(`/admin/sys/ai/config/${id}/default`)
}

// 测试连通性
export function aiConfigTest(id) {
  return request.post(`/admin/sys/ai/config/${id}/test`, null, { timeout: AI_TIMEOUT })
}
