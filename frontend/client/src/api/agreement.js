import request from './request'

/**
 * 协议签署相关接口
 */

/** 当前发布协议全文（免登录，code: USER_AGREEMENT/PRIVACY_POLICY/RIDER_AGREEMENT） */
export function getLatestAgreement(code) {
  return request({ url: '/api/agreement/latest', params: { code } })
}

/** 我的待签协议（登录态，空数组=无需弹窗） */
export function getPendingAgreements() {
  return request({ url: '/api/agreement/pending' })
}

/** 签署协议（登录态，幂等） */
export function signAgreement(code, version) {
  return request({ url: '/api/agreement/sign', method: 'POST', data: { code, version } })
}
