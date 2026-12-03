import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

// 路由路径与 sys_menu.menu_path 一一对应，侧边栏由菜单树驱动渲染
const routes = [
  {
    path: '/admin/login',
    name: 'login',
    component: () => import('../views/LoginView.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/admin',
    component: () => import('../layout/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    children: [
      {
        path: 'dashboard',
        component: () => import('../views/DashboardView.vue'),
        meta: { title: '数据看板' }
      },
      {
        path: 'user/list',
        component: () => import('../views/user/UserManage.vue'),
        meta: { title: '用户列表', menuPath: '/admin/user/list' }
      },
      {
        path: 'user/avatar',
        component: () => import('../views/user/AvatarManage.vue'),
        meta: { title: '头像管理', menuPath: '/admin/user/avatar' }
      },
      {
        path: 'rider/list',
        component: () => import('../views/rider/RiderManage.vue'),
        meta: { title: '骑手列表', menuPath: '/admin/rider/list' }
      },
      {
        path: 'address/station',
        component: () => import('../views/address/StationManage.vue'),
        meta: { title: '驿站管理', menuPath: '/admin/address/station' }
      },
      {
        path: 'address/dorm',
        component: () => import('../views/address/DormManage.vue'),
        meta: { title: '宿舍管理', menuPath: '/admin/address/dorm' }
      },
      {
        path: 'wallet/transactions',
        component: () => import('../views/wallet/WalletManage.vue'),
        meta: { title: '流水查询', menuPath: '/admin/wallet/transactions' }
      },
      {
        path: 'order/list',
        component: () => import('../views/order/OrderManage.vue'),
        meta: { title: '订单列表', menuPath: '/admin/order/list' }
      },
      {
        path: 'system/role',
        component: () => import('../views/system/RoleManage.vue'),
        meta: { title: '角色管理', menuPath: '/admin/system/role' }
      },
      {
        path: 'system/menu',
        component: () => import('../views/system/MenuManage.vue'),
        meta: { title: '菜单管理', menuPath: '/admin/system/menu' }
      },
      {
        path: 'system/config',
        component: () => import('../views/system/SysConfigView.vue'),
        meta: { title: '系统配置', menuPath: '/admin/system/config' }
      },
      {
        path: 'system/ai',
        component: () => import('../views/system/AiConfigView.vue'),
        meta: { title: 'AI 模型配置', menuPath: '/admin/system/ai' }
      },
      {
        path: 'system/agreement',
        component: () => import('../views/system/AgreementManageView.vue'),
        meta: { title: '协议管理', menuPath: '/admin/system/agreement' }
      },
      {
        path: 'system/agreement-records',
        component: () => import('../views/system/AgreementRecordsView.vue'),
        meta: { title: '签署记录', menuPath: '/admin/system/agreement-records' }
      },
      {
        path: 'system/notice',
        component: () => import('../views/system/NoticeManageView.vue'),
        meta: { title: '公告管理', menuPath: '/admin/system/notice' }
      },
      {
        path: 'system/oper-log',
        component: () => import('../views/system/OperLogView.vue'),
        meta: { title: '操作日志', menuPath: '/admin/system/oper-log' }
      },
      {
        path: 'risk/list',
        component: () => import('../views/risk/RiskView.vue'),
        meta: { title: '风险告警', menuPath: '/admin/risk/list' }
      },
      {
        path: 'service/manual',
        component: () => import('../views/service/ManualServiceView.vue'),
        meta: { title: '客服工单', menuPath: '/admin/service/manual' }
      },
      // 404：地址不存在时的兜底页（在框架内展示，可一键回数据看板）
      {
        path: '404',
        component: () => import('../views/NotFoundView.vue'),
        meta: { title: '页面不存在' }
      },
      // 菜单树里已规划但页面尚未开发的路径（骑手/订单/地址等）落到开发中占位页
      {
        path: ':pathMatch(.*)*',
        component: () => import('../views/ComingSoon.vue'),
        meta: { title: '开发中', placeholder: true }
      }
    ]
  },
  // 旧路径兼容跳转
  { path: '/admin/users', redirect: '/admin/user/list' },
  { path: '/admin/roles', redirect: '/admin/system/role' },
  { path: '/admin/menus', redirect: '/admin/system/menu' },
  { path: '/', redirect: '/admin/dashboard' },
  // 完全未知的顶层地址进 404，而不是悄悄跳回看板
  { path: '/:pathMatch(.*)*', redirect: '/admin/404' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 无需菜单权限即可访问的路径
const PUBLIC_PATHS = ['/admin/login', '/admin/dashboard', '/admin/404']

router.beforeEach(async (to) => {
  document.title = to.meta.title ? `${to.meta.title} · 同学带一下` : '同学带一下'
  const auth = useAuthStore()
  if (to.path !== '/admin/login' && !auth.isLoggedIn) {
    return {
      path: '/admin/login',
      query: to.fullPath !== '/admin' ? { redirect: to.fullPath } : {}
    }
  }
  if (to.path === '/admin/login' && auth.isLoggedIn) {
    return '/admin/dashboard'
  }
  if (auth.isLoggedIn) {
    // 登录后首次导航拉取当前用户可见菜单（接口未就绪时 menuPaths 保持 null，全量放行）
    await auth.loadMenus()
    if (Array.isArray(auth.menuPaths)) {
      // 具名路由用 meta.menuPath，占位路由用实际路径（与菜单树的 menu_path 对齐）
      const required = to.meta.menuPath || to.path
      if (!PUBLIC_PATHS.includes(to.path) && !auth.menuPaths.includes(required)) {
        // 占位路由命中但路径不在菜单树里：说明地址根本不存在，进 404
        if (to.meta.placeholder) {
          return '/admin/404'
        }
        ElMessage.warning('暂无该页面的访问权限')
        return '/admin/dashboard'
      }
    }
  }
})

export default router
