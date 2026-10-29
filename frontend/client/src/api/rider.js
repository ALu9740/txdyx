import request, { uploadFile } from './request'

export function getMyRiderInfo() {
  return request({ url: '/api/rider/me' })
}

export function applyRider(data) {
  return request({ url: '/api/rider/apply', method: 'POST', data })
}

export function uploadIdCardPhoto(filePath) {
  return uploadFile({ url: '/api/rider/idcard/upload', filePath, name: 'file' })
}
