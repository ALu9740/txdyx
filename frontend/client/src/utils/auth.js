const KEYS = {
  tokenName: 'txdyx_token_name',
  tokenValue: 'txdyx_token_value',
  userId: 'txdyx_user_id',
  nickname: 'txdyx_nickname'
}

export function getAuth() {
  return {
    tokenName: uni.getStorageSync(KEYS.tokenName) || '',
    tokenValue: uni.getStorageSync(KEYS.tokenValue) || '',
    userId: uni.getStorageSync(KEYS.userId) || '',
    nickname: uni.getStorageSync(KEYS.nickname) || ''
  }
}

export function setAuth(vo) {
  uni.setStorageSync(KEYS.tokenName, vo.tokenName || '')
  uni.setStorageSync(KEYS.tokenValue, vo.tokenValue || '')
  uni.setStorageSync(KEYS.userId, String(vo.userId ?? ''))
  uni.setStorageSync(KEYS.nickname, vo.nickname || '')
}

export function clearAuth() {
  Object.values(KEYS).forEach((k) => uni.removeStorageSync(k))
}

export function isLoggedIn() {
  return !!getAuth().tokenValue
}

export function requireLogin() {
  if (!isLoggedIn()) {
    uni.reLaunch({ url: '/pages/login/login' })
    return false
  }
  return true
}
