import { computed, ref, watch } from 'vue'

/**
 * 主题管理：auto / light / dark 三态。
 * - 持久化到 localStorage（txdyx-theme），默认 auto 跟随系统。
 * - auto 模式监听 matchMedia 实时响应系统切换（直切不动画）。
 * - 用户主动切换走 View Transitions API 全屏柔和交叉淡入（不支持则直切）。
 * - 实际生效仅体现在 html 根的 .dark 类，所有颜色走 theme.css 的令牌双套值。
 */

const STORAGE_KEY = 'txdyx-theme'

const mode = ref(readStoredMode())
const systemDark = ref(readSystemDark())

const media = window.matchMedia('(prefers-color-scheme: dark)')
media.addEventListener('change', (e) => {
  systemDark.value = e.matches
})

const effectiveDark = computed(() =>
  mode.value === 'dark' ? true : mode.value === 'light' ? false : systemDark.value
)

watch(effectiveDark, (dark) => applyDark(dark, mode.value !== 'auto'), { immediate: true })

function readStoredMode() {
  const stored = localStorage.getItem(STORAGE_KEY)
  return stored === 'light' || stored === 'dark' || stored === 'auto' ? stored : 'auto'
}

function readSystemDark() {
  return window.matchMedia('(prefers-color-scheme: dark)').matches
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
}

export function useTheme() {
  return {
    mode,
    effectiveDark,
    setMode,
  }
}
