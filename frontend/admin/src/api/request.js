import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'
import { useAuthStore } from '../stores/auth'

const service = axios.create({
  baseURL: '/api',
  timeout: 20000
})

service.interceptors.request.use((config) => {
  const auth = useAuthStore()
  if (auth.tokenName && auth.tokenValue) {
    config.headers[auth.tokenName] = auth.tokenValue
  }
  return config
})

let reLoginLock = false

function handleUnauthorized() {
  const auth = useAuthStore()
  auth.clearAuth()
  if (!reLoginLock) {
    reLoginLock = true
    ElMessage.warning('登录已失效，请重新登录')
    router.push('/admin/login').finally(() => {
      reLoginLock = false
    })
  }
}

service.interceptors.response.use(
  (res) => {
    const body = res.data
    if (body && typeof body === 'object' && 'code' in body) {
      if (body.code === 200) {
        return body.data
      }
      if (body.code === 1002) {
        handleUnauthorized()
      } else if (!res.config.skipErrorToast) {
        const msg = body.message || body.msg || '操作失败'
        ElMessage.error(msg)
      }
      return Promise.reject(new Error(String(body.message || body.msg || body.code)))
    }
    return body
  },
  (err) => {
    const status = err.response?.status
    const body = err.response?.data
    if (status === 401) {
      handleUnauthorized()
    } else if (!err.config?.skipErrorToast) {
      const msg = body?.message || body?.msg || err.message || '网络异常'
      ElMessage.error(msg)
    }
    return Promise.reject(err)
  }
)

export default service
