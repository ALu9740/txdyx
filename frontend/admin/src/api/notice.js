import request from './request'

/* ---------- 公告管理（三角色） ---------- */

// 管理详情：任意状态可查（草稿/已下线也能预览正文；C 端 /notice/{id} 仅已发布）
export function getNoticeDetail(id) {
  return request.get(`/admin/notice/${id}`)
}

// 管理分页：keyword 标题模糊、type/status 可选
export function noticeAdminPage(params) {
  return request.get('/admin/notice/page', { params })
}

// 新建草稿
export function noticeSave(data) {
  return request.post('/admin/notice', data)
}

// 编辑（仅草稿）
export function noticeUpdate(id, data) {
  return request.put(`/admin/notice/${id}`, data)
}

// 发布（已发布幂等；已下线可重新发布）
export function noticePublish(id) {
  return request.put(`/admin/notice/${id}/publish`)
}

// 下线
export function noticeOffline(id) {
  return request.put(`/admin/notice/${id}/offline`)
}

// 置顶开关（top: true/false，query 传参）
export function noticeToggleTop(id, top) {
  return request.put(`/admin/notice/${id}/top`, null, { params: { top } })
}

// 删除（仅草稿）
export function noticeDelete(id) {
  return request.delete(`/admin/notice/${id}`)
}
