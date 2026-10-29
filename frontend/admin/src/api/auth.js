import request from './request'

export function generateCaptcha() {
  return request.get('/captcha/generation')
}

export function checkCaptcha(id, track) {
  return request.post('/captcha/check', track, { params: { id } })
}

export function login(data) {
  return request.post('/auth/login', data)
}

export function logout() {
  return request.post('/auth/logout')
}

export function getMyMenus() {
  return request.get('/menu/my')
}
