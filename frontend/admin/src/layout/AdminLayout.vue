<template>
  <el-container class="layout">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="aside">
      <div class="logo" :class="{ collapsed: isCollapse }">
        <img :src="logoUrl" class="logo-img" alt="logo" />
        <span v-show="!isCollapse" class="logo-text">同学带一下</span>
      </div>
      <el-menu
        :default-active="$route.path"
        :default-openeds="[]"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
        class="side-menu"
      >
        <side-menu-item v-for="node in sideTree" :key="node.id" :node="node" />
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="fold-btn" :title="isCollapse ? '展开菜单' : '收起菜单'" @click="toggleCollapse">
            <Expand v-if="isCollapse" />
            <Fold v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ $route.meta.title || '' }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <theme-switch class="header-theme" />
          <el-dropdown @command="handleCommand">
          <span class="user-info">
            <span class="user-avatar">{{ avatarChar }}</span>
            {{ auth.nickname || '未登录' }}
            <el-icon class="arrow"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        </div>
      </el-header>
      <el-main class="main">
        <div class="sheet">
          <router-view />
        </div>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, Expand, Fold } from '@element-plus/icons-vue'
import logoUrl from '../assets/logo.jpg'
import { logout } from '../api/auth'
import { useAuthStore } from '../stores/auth'
import SideMenuItem from '../components/SideMenuItem.vue'
import ThemeSwitch from '../components/ThemeSwitch.vue'

const router = useRouter()
const auth = useAuthStore()

// 侧栏折叠不持久化：每次进入默认展开
const isCollapse = ref(false)

function toggleCollapse() {
  isCollapse.value = !isCollapse.value
}

// 兜底菜单：接口失败/无菜单数据时至少保留数据看板入口
const FALLBACK_TREE = [{ id: -1, menuName: '数据看板', menuPath: '/admin/dashboard', icon: 'Odometer' }]

// 侧边栏完全由"我的菜单"树驱动：名称、图标、层级、顺序全部来自 sys_menu
const sideTree = computed(() => (auth.menuTree.length ? auth.menuTree : FALLBACK_TREE))

// 清掉旧版的状态存储（折叠与子菜单展开均已改为不记忆）
localStorage.removeItem('asideCollapsed')
localStorage.removeItem('asideOpened')

const avatarChar = computed(() => (auth.nickname || 'A').slice(0, 1).toUpperCase())

async function handleCommand(command) {
  if (command === 'logout') {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
    try {
      await logout()
    } finally {
      auth.clearAuth()
      ElMessage.success('已退出登录')
      router.push('/admin/login')
    }
  }
}
</script>

<style scoped>
/* framed-sheet：侧栏与顶栏共用框架底色（L 形，无分隔线），内容是白色内页 */
.layout {
  height: 100vh;
  background: var(--frame);
}

.aside {
  background: transparent;
  display: flex;
  flex-direction: column;
  /* 折叠/展开走 CSS 宽度过渡，替代组件库的 JS 逐帧动画 */
  transition: width 0.25s ease;
  overflow: hidden;
}

.logo {
  height: 56px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 20px;
  flex-shrink: 0;
  white-space: nowrap;
  overflow: hidden;
  transition: padding 0.25s ease;
}

/* 折叠态：64px 侧栏下 30px 图标水平居中（padding 过渡，无跳变） */
.logo.collapsed {
  padding: 0 17px;
}

.logo-img {
  width: 30px;
  height: 30px;
  border-radius: 8px;
}

.logo-text {
  font-size: 15px;
  font-weight: 600;
  color: var(--ink);
}

.side-menu {
  background: transparent;
  border-right: none;
  padding: 12px;
  overflow-y: auto;
  /* 与 .aside 同步的宽度/内边距过渡，切换丝滑 */
  transition: width 0.25s ease, padding 0.25s ease;
  box-sizing: border-box;
}

/* 折叠态：64px 图标列，收起水平留白 */
.side-menu.el-menu--collapse {
  padding: 12px 0;
}

/* 导航后退：行高 40、灰字；激活态为中性灰药丸 + 墨色文字 */
.side-menu :deep(.el-menu-item),
.side-menu :deep(.el-sub-menu__title) {
  height: 40px;
  line-height: 40px;
  border-radius: 8px;
  color: var(--ink-2);
}

.side-menu :deep(.el-menu-item:hover),
.side-menu :deep(.el-sub-menu__title:hover) {
  background: var(--frame-hover);
}

.side-menu :deep(.el-menu-item.is-active),
.side-menu :deep(.el-sub-menu.is-active > .el-sub-menu__title) {
  background: var(--frame-active);
  color: var(--ink);
}

/* 顶栏 48px，坐在框架底色上，与侧栏之间无分隔线 */
.header {
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: transparent;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 顶栏右侧：主题切换器 + 用户菜单 */
.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

/* 折叠开关：安静的中性图标按钮 */
.fold-btn {
  font-size: 18px;
  color: var(--ink-2);
  cursor: pointer;
  padding: 6px;
  border-radius: 8px;
}

.fold-btn:hover {
  color: var(--ink);
  background: var(--frame-hover);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: var(--ink);
  font-size: 14px;
}

.user-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: var(--frame-active);
  color: var(--ink-2);
  font-size: 13px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 内页：贴住侧栏与顶栏，自窗口右侧、底部内缩 8px */
.main {
  padding: 0 8px 8px 0;
}

.sheet {
  background: var(--sheet);
  border: 1px solid var(--sheet-edge);
  border-radius: 0 16px 16px 16px;
  min-height: calc(100vh - 48px);
  padding: 24px;
  box-sizing: border-box;
}
</style>
