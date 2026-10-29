import request, { uploadFile } from './request'

export function getStations() {
  return request({ url: '/api/station/list' })
}

export function createOrder(data) {
  return request({ url: '/api/order', method: 'POST', data })
}

export function payOrder(orderNo) {
  return request({ url: `/api/order/${orderNo}/pay`, method: 'POST' })
}

export function cancelOrder(orderNo, reason) {
  return request({ url: `/api/order/${orderNo}/cancel`, method: 'PUT', data: { reason } })
}

export function getOrderPool(params) {
  return request({ url: '/api/order/pool', params })
}

export function acceptOrder(orderNo) {
  return request({ url: `/api/order/${orderNo}/accept`, method: 'PUT' })
}

export function abandonOrder(orderNo) {
  return request({ url: `/api/order/${orderNo}/abandon`, method: 'PUT' })
}

export function pickupOrder(orderNo, url) {
  return request({ url: `/api/order/${orderNo}/pickup`, method: 'PUT', data: { url } })
}

export function deliverOrder(orderNo, url) {
  return request({ url: `/api/order/${orderNo}/deliver`, method: 'PUT', data: { url } })
}

export function confirmOrder(orderNo) {
  return request({ url: `/api/order/${orderNo}/confirm`, method: 'PUT' })
}

export function getMyOrders(params) {
  return request({ url: '/api/order/my', params })
}

export function getRiderOrders(params) {
  return request({ url: '/api/order/rider', params })
}

export function getOrderDetail(orderNo) {
  return request({ url: `/api/order/${orderNo}` })
}

export function uploadOrderPhoto(filePath) {
  return uploadFile({ url: '/api/order/photo/upload', filePath, name: 'file' })
}
