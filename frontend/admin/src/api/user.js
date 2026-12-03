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

export function pageUserAvatars(params) {
  return request.get('/admin/user/avatar/page', { params })
}

export function banUserAvatar(data) {
  return request.post('/admin/user/avatar/ban', data)
}

export function restoreUserAvatar(userId) {
  return request.post(`/admin/user/avatar/${userId}/restore`)
}
