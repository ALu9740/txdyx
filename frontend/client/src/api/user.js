import request, { uploadFile } from './request'

export function getUserInfo() {
  return request({ url: '/api/user/me' })
}

export function updateProfile(data) {
  return request({ url: '/api/user/me', method: 'PUT', data })
}

export function uploadAvatar(filePath, onUploadProgress) {
  return uploadFile({ url: '/api/user/me/avatar', filePath, name: 'file', onUploadProgress })
}

export function changePassword(data) {
  return request({ url: '/api/user/me/password', method: 'PUT', data })
}

export function getDormAreas() {
  return request({ url: '/api/dorm/areas' })
}

export function getDormBuildings(areaId) {
  return request({ url: '/api/dorm/buildings', params: { areaId } })
}

export function getDormFloors(buildingId) {
  return request({ url: '/api/dorm/floors', params: { buildingId } })
}

export function getDormRooms(floorId) {
  return request({ url: '/api/dorm/rooms', params: { floorId } })
}
