import { ref } from 'vue'

/**
 * C端主题管理（H5）：auto / light / dark 三态。
 * - 持久化到 localStorage（txdyx-theme），默认 auto。
 * - auto 按时间切换：18:00–次日 6:00 深色，6:00–18:00 浅色（定时校准，跨日自动切换）。
 * - 用户主动切换走 View Transitions API 全屏柔和交叉淡入（不支持则直切）。
 * - 实际生效仅体现在 html 根的 .dark 类；所有颜色、tabbar/导航栏
 *   均由 App.vue 全局令牌双套值 + CSS 覆盖驱动，无需 JS 逐个改样式。
 */

const STORAGE_KEY = 'txdyx-theme'
const DARK_START_HOUR = 18
const DARK_END_HOUR = 6

/** 18:00（含）至次日 6:00（不含）为深色 */
function isNightTime() {
  const h = new Date().getHours()
  return h >= DARK_START_HOUR || h < DARK_END_HOUR
}

const mode = ref(readStoredMode())
const timeDark = ref(isNightTime())

function readStoredMode() {
  try {
    const stored = localStorage.getItem(STORAGE_KEY)
    return stored === 'light' || stored === 'dark' || stored === 'auto' ? stored : 'auto'
  } catch (e) {
    return 'auto'
  }
}

/** 直接按当前时间判定，避免依赖可能过期的缓存值 */
function isDark() {
  return mode.value === 'dark' ? true : mode.value === 'light' ? false : isNightTime()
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

/** 重新按当前时间判定；auto 模式下立即应用（含跨过 6:00 / 18:00 的场景） */
function syncTimeTheme() {
  const dark = isNightTime()
  timeDark.value = dark
  if (mode.value === 'auto') applyDark(dark, false)
}

setInterval(syncTimeTheme, 30 * 1000)
if (typeof document !== 'undefined') {
  document.addEventListener('visibilitychange', () => {
    if (!document.hidden) syncTimeTheme()
  })
  window.addEventListener('focus', syncTimeTheme)
  window.addEventListener('pageshow', syncTimeTheme)
}

/** App.vue onLaunch 调用：初始化类并立即同步一次时间主题 */
function initTheme() {
  syncTimeTheme()
  applyDark(isDark(), false)
}

function setThemeMode(next) {
  mode.value = next
  try {
    localStorage.setItem(STORAGE_KEY, next)
  } catch (e) {}
  // 切回自动时立即按当前时间重算
  if (next === 'auto') timeDark.value = isNightTime()
  applyDark(isDark(), true)
}

export function useTheme() {
  return {
    mode,
    timeDark,
    setThemeMode,
  }
}

export { initTheme }
