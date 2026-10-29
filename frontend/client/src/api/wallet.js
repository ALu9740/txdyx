import request from './request'

export function getMyWallet() {
  return request({ url: '/api/wallet/me' })
}

export function getMyTransactions(params) {
  return request({ url: '/api/wallet/transactions', params })
}

export function rechargeWallet(data) {
  return request({ url: '/api/wallet/recharge', method: 'POST', data })
}

export function withdrawWallet(data) {
  return request({ url: '/api/wallet/withdraw', method: 'POST', data })
}
