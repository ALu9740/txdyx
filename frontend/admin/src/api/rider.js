import request from './request'

export function pageRiders(params) {
  return request.get('/admin/rider/page', { params })
}

export function approveRider(id) {
  return request.post(`/admin/rider/${id}/approve`)
}

export function rejectRider(id, remark) {
  return request.post(`/admin/rider/${id}/reject`, { remark })
}

export function updateRiderStatus(id, status) {
  return request.put(`/admin/rider/${id}/status`, { status })
}
