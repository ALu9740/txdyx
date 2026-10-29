import { defineStore } from 'pinia'
import { getMyMenus } from '../api/auth'

const KEYS = ['tokenName', 'tokenValue', 'userId', 'nickname', 'roleCode']

// 允许进入管理后台的角色编码
const ADMIN_ROLE_CODES = ['super_admin', 'admin', 'operator']

function flattenMenuPaths(menus, paths) {
  ;(menus || []).forEach((m) => {
    if (m.menuPath) paths.push(m.menuPath)
    if (m.children) flattenMenuPaths(m.children, paths)
  })
  return paths
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    tokenName: localStorage.getItem('tokenName') || '',
    tokenValue: localStorage.getItem('tokenValue') || '',
    userId: localStorage.getItem('userId') || '',
    nickname: localStorage.getItem('nickname') || '',
    roleCode: localStorage.getItem('roleCode') || '',
    // 当前用户可见菜单树（侧边栏渲染数据源）
    menuTree: [],
    // 当前用户可见菜单路径集合；null = 未加载或后端接口未就绪（守卫降级放行）
    menuPaths: null,
    menuPromise: null
  }),
  getters: {
    isLoggedIn: (state) => !!state.tokenValue,
    isAdminRole: (state) => !state.roleCode || ADMIN_ROLE_CODES.includes(state.roleCode)
  },
  actions: {
    setAuth(vo) {
      this.tokenName = vo.tokenName
      this.tokenValue = vo.tokenValue
      this.userId = vo.userId
      this.nickname = vo.nickname
      this.roleCode = vo.roleCode || ''
      this.menuTree = []
      this.menuPaths = null
      this.menuPromise = null
      KEYS.forEach((k) => localStorage.setItem(k, this[k] ?? ''))
    },
    clearAuth() {
      this.tokenName = ''
      this.tokenValue = ''
      this.userId = ''
      this.nickname = ''
      this.roleCode = ''
      this.menuTree = []
      this.menuPaths = null
      this.menuPromise = null
      KEYS.forEach((k) => localStorage.removeItem(k))
    },
    async loadMenus() {
      if (this.menuPaths !== null || !this.isLoggedIn) return
      if (!this.menuPromise) {
        this.menuPromise = getMyMenus()
          .then((menus) => {
            this.menuTree = menus || []
            this.menuPaths = flattenMenuPaths(this.menuTree, [])
          })
          .catch(() => {
            // "我的菜单"接口未上线（404 等）时降级为全量放行，后端补上接口后自动生效
            this.menuTree = []
            this.menuPaths = null
            this.menuPromise = null
          })
      }
      await this.menuPromise
    }
  }
})
