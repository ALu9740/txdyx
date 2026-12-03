import { computed, ref, watch } from 'vue'

/**
 * 主题管理：auto / light / dark 三态。
 * - 持久化到 localStorage（txdyx-theme），默认 auto。
 * - auto 按时间切换：18:00–次日 6:00 深色，6:00–18:00 浅色（定时校准，跨日自动切换）。
 * - 用户主动切换走 View Transitions API 全屏柔和交叉淡入（不支持则直切）。
 * - 实际生效仅体现在 html 根的 .dark 类，所有颜色走 theme.css 的令牌双套值。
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

const effectiveDark = computed(() =>
  mode.value === 'dark' ? true : mode.value === 'light' ? false : timeDark.value
)

watch(effectiveDark, (dark) => applyDark(dark, mode.value !== 'auto'), { immediate: true })

/** 重新按当前时间判定；auto 模式下时间变化会触发 watch 应用新主题 */
function syncTimeTheme() {
  timeDark.value = isNightTime()
}

setInterval(syncTimeTheme, 30 * 1000)
document.addEventListener('visibilitychange', () => {
  if (!document.hidden) syncTimeTheme()
})
window.addEventListener('focus', syncTimeTheme)
window.addEventListener('pageshow', syncTimeTheme)

function readStoredMode() {
  const stored = localStorage.getItem(STORAGE_KEY)
  return stored === 'light' || stored === 'dark' || stored === 'auto' ? stored : 'auto'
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

function setMode(next) {
  mode.value = next
  localStorage.setItem(STORAGE_KEY, next)
  // 切回自动时立即按当前时间重算，避免停留在旧的深/浅状态
  if (next === 'auto') syncTimeTheme()
}

export function useTheme() {
  return {
    mode,
    effectiveDark,
    setMode,
  }
}
