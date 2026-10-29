import request from './request'

export function pageStations(params) {
  return request.get('/admin/station/page', { params })
}

export function createStation(data) {
  return request.post('/admin/station', data)
}

export function updateStation(id, data) {
  return request.put(`/admin/station/${id}`, data)
}

export function updateStationStatus(id, status) {
  return request.put(`/admin/station/${id}/status`, null, { params: { status } })
}

export function deleteStation(id) {
  return request.delete(`/admin/station/${id}`)
}

export function getDormTree() {
  return request.get('/admin/dorm/tree')
}

export function createDormArea(data) {
  return request.post('/admin/dorm/areas', data)
}

export function updateDormArea(id, data) {
  return request.put(`/admin/dorm/areas/${id}`, data)
}

export function deleteDormArea(id) {
  return request.delete(`/admin/dorm/areas/${id}`)
}

export function createDormBuilding(data) {
  return request.post('/admin/dorm/buildings', data)
}

export function updateDormBuilding(id, data) {
  return request.put(`/admin/dorm/buildings/${id}`, data)
}

export function deleteDormBuilding(id) {
  return request.delete(`/admin/dorm/buildings/${id}`)
}

export function createDormFloor(data) {
  return request.post('/admin/dorm/floors', data)
}

export function updateDormFloor(id, data) {
  return request.put(`/admin/dorm/floors/${id}`, data)
}

export function deleteDormFloor(id) {
  return request.delete(`/admin/dorm/floors/${id}`)
}

export function createDormRoom(data) {
  return request.post('/admin/dorm/rooms', data)
}

export function updateDormRoom(id, data) {
  return request.put(`/admin/dorm/rooms/${id}`, data)
}

export function deleteDormRoom(id) {
  return request.delete(`/admin/dorm/rooms/${id}`)
}
