import request from './request'

/* ---------- 协议管理（仅超级管理员） ---------- */

// 协议版本分页（code 可选：USER_AGREEMENT/PRIVACY_POLICY/RIDER_AGREEMENT）
export function agreementPage(params) {
  return request.get('/admin/sys/agreement/page', { params })
}

// 保存草稿（id 空=新建，自动生成下一版本号）
export function agreementSave(data) {
  return request.post('/admin/sys/agreement/save', data)
}

// 发布新版本（同协议旧发布版自动下线）
export function agreementPublish(id) {
  return request.put(`/admin/sys/agreement/${id}/publish`)
}

/* ---------- 签署记录（三角色） ---------- */

// 签署名单分页（version 不传=当前发布版）
export function agreementRecords(params) {
  return request.get('/admin/agreement/records', { params })
}

// 签署统计卡：应签 / 已签 / 签署率
export function agreementStat(code, version) {
  return request.get('/admin/agreement/stat', { params: { code, version } })
}
