<template>
  <div class="theme-switch" role="radiogroup" aria-label="界面主题" :title="hint">
    <button
      v-for="opt in options"
      :key="opt.value"
      type="button"
      role="radio"
      :aria-checked="mode === opt.value"
      class="theme-switch-item"
      :class="{ active: mode === opt.value }"
      @click="setMode(opt.value)"
    >
      <el-icon :size="13">
        <component :is="opt.icon" />
      </el-icon>
      <span class="ts-label">{{ opt.label }}</span>
    </button>
    <span class="ts-thumb" aria-hidden="true" :style="thumbStyle" />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { Monitor, Sunny, Moon } from '@element-plus/icons-vue'
import { useTheme } from '../composables/useTheme'

const { mode, effectiveDark, setMode } = useTheme()

const options = [
  { value: 'auto', label: '自动', icon: Monitor },
  { value: 'light', label: '浅色', icon: Sunny },
  { value: 'dark', label: '深色', icon: Moon },
]

const systemLabel = computed(() => (effectiveDark.value ? '深色' : '浅色'))

const hint = computed(() =>
  mode.value === 'auto'
    ? `自动 · 当前跟随系统（${systemLabel.value}）`
    : mode.value === 'light' ? '浅色主题' : '深色主题'
)

/* 滑块位移动画：按激活项索引平移 */
const thumbStyle = computed(() => {
  const index = options.findIndex((o) => o.value === mode.value)
  return { transform: `translateX(${index * 100}%)` }
})
</script>

<style scoped>
/* 三段选择器：胶囊轨道 + 浮动滑块（与 EP 无关，纯令牌驱动，暗色自动跟随） */
.theme-switch {
  position: relative;
  display: flex;
  align-items: center;
  padding: 2px;
  background: var(--frame-active);
  border-radius: 999px;
  user-select: none;
}

.theme-switch-item {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  border: none;
  background: transparent;
  border-radius: 999px;
  color: var(--frame-ink);
  font-size: 12px;
  line-height: 1;
  cursor: pointer;
  transition: color var(--dur-fast) var(--ease-out-quint);
}

.theme-switch-item:hover {
  color: var(--ink);
}

.theme-switch-item.active {
  color: var(--ink);
}

/* 浮动滑块：卡纸色药丸，选中切换时平滑滑移 */
.ts-thumb {
  position: absolute;
  top: 2px;
  left: 2px;
  width: calc((100% - 4px) / 3);
  height: calc(100% - 4px);
  background: var(--sheet);
  border: 1px solid var(--sheet-edge);
  border-radius: 999px;
  transition: transform var(--dur-base) var(--ease-out-quint);
}

.ts-label {
  white-space: nowrap;
}
</style>
