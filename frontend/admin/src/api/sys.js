import request from './request'

export function pageRoles(params) {
  return request.get('/admin/sys/role/page', { params })
}

export function createRole(data) {
  return request.post('/admin/sys/role/create', data)
}

export function updateRole(data) {
  return request.post('/admin/sys/role/update', data)
}

export function deleteRole(id) {
  return request.delete(`/admin/sys/role/${id}`)
}

export function getRoleMenuIds(id) {
  return request.get(`/admin/sys/role/${id}/menu-ids`)
}

export function assignRoleMenus(data) {
  return request.put('/admin/sys/role/menus', data)
}

export function getMenuTree() {
  return request.get('/admin/sys/menu/menuTree')
}

export function createMenu(data) {
  return request.post('/admin/sys/menu/create', data)
}

export function updateMenu(data) {
  return request.post('/admin/sys/menu/update', data)
}

export function deleteMenu(id) {
  return request.delete(`/admin/sys/menu/${id}`)
}
