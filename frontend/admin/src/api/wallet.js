import request from './request'

export function pageWalletTransactions(params) {
  return request.get('/admin/wallet/transactions', { params })
}
