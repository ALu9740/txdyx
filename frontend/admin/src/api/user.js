import request from './request'

export function pageUsers(params) {
  return request.get('/admin/user/page', { params })
}

export function updateUserStatus(id, status) {
  return request.put(`/admin/user/${id}/status`, { status })
}

export function assignUserRole(id, roleId) {
  return request.put(`/admin/user/${id}/role`, { roleId })
}

export function roleOptions() {
  return request.get('/admin/user/role-options')
}
