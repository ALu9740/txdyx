import request from './request'

// 注意：request 封装的 baseURL 已是 /api，这里的路径不要再带 /api 前缀，
// 否则拼成 /api/api/... 会导致 404
export function adminOrderPage(params) {
  return request.get('/admin/order/page', { params })
}

export function adminOrderStats() {
  return request.get('/admin/order/stats')
}

// 数据看板图表数据（折线/扇形/柱形），后端补充 /admin/order/stats/dashboard 后生效
export function adminDashboardStats() {
  return request.get('/admin/order/stats/dashboard', { skipErrorToast: true })
}

export function adminCancelOrder(orderNo, reason) {
  return request.put(`/admin/order/${orderNo}/cancel`, { reason })
}

// 管理端订单详情，后端补充 /admin/order/{orderNo}/detail 后生效
export function adminOrderDetail(orderNo) {
  return request.get(`/admin/order/${orderNo}/detail`, { skipErrorToast: true })
}
