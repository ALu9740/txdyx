import { getAuth, clearAuth } from '../utils/auth'

// H5 下使用相对路径走 vite devServer 代理；App / 小程序端请改为后端完整地址，如 http://192.168.x.x:8079
const BASE_URL = ''

function buildQuery(params) {
  if (!params) return ''
  const pairs = Object.entries(params)
    .filter(([, v]) => v !== undefined && v !== null && v !== '')
    .map(([k, v]) => `${k}=${encodeURIComponent(v)}`)
  return pairs.length ? `?${pairs.join('&')}` : ''
}

let redirecting = false

function redirectLogin() {
  if (redirecting) return
  redirecting = true
  clearAuth()
  uni.showToast({ title: '登录已失效，请重新登录', icon: 'none' })
  setTimeout(() => {
    uni.reLaunch({ url: '/pages/login/login' })
    redirecting = false
  }, 800)
}

export function request(options) {
  const { url, method = 'GET', data, params, timeout = 20000 } = options
  const header = {}
  const auth = getAuth()
  if (auth.tokenName && auth.tokenValue) {
    header[auth.tokenName] = auth.tokenValue
  }

  return new Promise((resolve, reject) => {
    uni.request({
      url: BASE_URL + url + buildQuery(params),
      method,
      data,
      header,
      timeout,
      success: (res) => {
        const body = res.data
        if (res.statusCode === 200 && body && body.code === 200) {
          resolve(body.data)
          return
        }
        const code = body?.code
        if (code === 1002 || res.statusCode === 401) {
          redirectLogin()
        } else {
          const msg = body?.message || body?.msg || '操作失败'
          uni.showToast({ title: msg, icon: 'none' })
        }
        reject(new Error(String(body?.message || body?.msg || code)))
      },
      fail: (err) => {
        uni.showToast({ title: '网络异常，请稍后重试', icon: 'none' })
        reject(err)
      }
    })
  })
}

export function uploadFile(options) {
  const { url, filePath, name = 'file', onUploadProgress } = options
  const header = {}
  const auth = getAuth()
  if (auth.tokenName && auth.tokenValue) {
    header[auth.tokenName] = auth.tokenValue
  }

  // 需要真实进度时走 XHR 直传（uni.uploadFile 不暴露进度回调）；
  // 组件给的 filePath 在 H5 下是 blob:/data: URL，fetch 成 Blob 后入 FormData
  if (typeof onUploadProgress === 'function' && typeof window !== 'undefined') {
    return fetch(filePath)
      .then((r) => r.blob())
      .then(
        (blob) =>
          new Promise((resolve, reject) => {
            const form = new FormData()
            form.append(name, blob, blob.name || 'upload.jpg')
            const xhr = new XMLHttpRequest()
            xhr.open('POST', BASE_URL + url)
            Object.entries(header).forEach(([k, v]) => xhr.setRequestHeader(k, v))
            xhr.upload.onprogress = (e) => {
              if (e.lengthComputable) onUploadProgress(e.loaded / e.total)
            }
            xhr.onload = () => {
              let body
              try {
                body = JSON.parse(xhr.responseText)
              } catch (e) {
                reject(new Error('响应解析失败'))
                return
              }
              if (xhr.status === 200 && body.code === 200) {
                resolve(body.data)
              } else if (body.code === 1002) {
                redirectLogin()
                reject(new Error('未登录'))
              } else {
                uni.showToast({ title: body.message || '上传失败', icon: 'none' })
                reject(new Error(body.message || '上传失败'))
              }
            }
            xhr.onerror = () => {
              uni.showToast({ title: '网络异常，请稍后重试', icon: 'none' })
              reject(new Error('网络异常'))
            }
            xhr.send(form)
          })
      )
  }

  return new Promise((resolve, reject) => {
    uni.uploadFile({
      url: BASE_URL + url,
      filePath,
      name,
      header,
      success: (res) => {
        let body
        try {
          body = JSON.parse(res.data)
        } catch (e) {
          reject(new Error('响应解析失败'))
          return
        }
        if (res.statusCode === 200 && body.code === 200) {
          resolve(body.data)
        } else if (body.code === 1002) {
          redirectLogin()
          reject(new Error('未登录'))
        } else {
          uni.showToast({ title: body.message || '上传失败', icon: 'none' })
          reject(new Error(body.message || '上传失败'))
        }
      },
      fail: (err) => {
        uni.showToast({ title: '网络异常，请稍后重试', icon: 'none' })
        reject(err)
      }
    })
  })
}

export default request
