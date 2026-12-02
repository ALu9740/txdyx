import { ref } from 'vue'

/**
 * C端主题管理（H5）：auto / light / dark 三态。
 * - 持久化到 localStorage（txdyx-theme），默认 auto 跟随系统。
 * - auto 模式监听 matchMedia 实时响应系统切换（直切不动画）。
 * - 用户主动切换走 View Transitions API 全屏柔和交叉淡入（不支持则直切）。
 * - 实际生效仅体现在 html 根的 .dark 类；所有颜色、tabbar/导航栏
 *   均由 App.vue 全局令牌双套值 + CSS 覆盖驱动，无需 JS 逐个改样式。
 */

const STORAGE_KEY = 'txdyx-theme'

const mode = ref(readStoredMode())
const systemDark = ref(readSystemDark())

function readStoredMode() {
  try {
    const stored = localStorage.getItem(STORAGE_KEY)
    return stored === 'light' || stored === 'dark' || stored === 'auto' ? stored : 'auto'
  } catch (e) {
    return 'auto'
  }
}

function readSystemDark() {
  return window.matchMedia('(prefers-color-scheme: dark)').matches
}

const media = window.matchMedia('(prefers-color-scheme: dark)')
media.addEventListener('change', (e) => {
  systemDark.value = e.matches
})

function isDark() {
  return mode.value === 'dark' ? true : mode.value === 'light' ? false : systemDark.value
}

/** 切换 html.dark 类；仅用户主动切换时走 View Transitions 全屏过渡 */
function applyDark(dark, animate) {
  const root = document.documentElement
  if (root.classList.contains('dark') === dark) return
  const set = () => root.classList.toggle('dark', dark)
  if (!animate || !document.startViewTransition) {
    set()
    return
  }
  document.startViewTransition(set)
}

/** App.vue onLaunch 调用：初始化类并挂系统监听（auto 模式实时跟随） */
function initTheme() {
  applyDark(isDark(), false)
  media.addEventListener('change', () => applyDark(isDark(), false))
}

function setThemeMode(next) {
  mode.value = next
  try {
    localStorage.setItem(STORAGE_KEY, next)
  } catch (e) {}
  applyDark(isDark(), true)
}

export function useTheme() {
  return {
    mode,
    systemDark,
    setThemeMode,
  }
}

export { initTheme }
