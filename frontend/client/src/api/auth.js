import request from './request'

export function generateCaptcha() {
  return request({ url: '/api/captcha/generation' })
}

export function checkCaptcha(id, track) {
  return request({ url: '/api/captcha/check', method: 'POST', params: { id }, data: track })
}

export function sendEmailCode(data) {
  return request({ url: '/api/auth/send-email-code', method: 'POST', data })
}

export function register(data) {
  return request({ url: '/api/auth/register', method: 'POST', data })
}

export function login(data) {
  return request({ url: '/api/auth/login', method: 'POST', data })
}

export function logout() {
  return request({ url: '/api/auth/logout', method: 'POST' })
}

export function resetPassword(data) {
  return request({ url: '/api/auth/reset-password', method: 'POST', data })
}
