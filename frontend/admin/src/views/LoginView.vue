<template>
  <div class="login-page">
    <!-- 悬浮主题切换：点击循环 自动/浅色/深色 -->
    <button class="theme-fab" :title="fabTitle" @click="cycleTheme">
      <el-icon :size="18"><component :is="fabIcon" /></el-icon>
    </button>
    <div class="login-brand">
      <div class="brand-header">
        <img :src="logoUrl" class="brand-logo" alt="logo" />
        <span class="brand-name">同学带一下</span>
      </div>
      <p class="brand-title">校园代取快递一体化平台</p>
      <p class="brand-sub">订单发取全流程线上化，助力校园跑腿高效协作</p>
      <ul class="brand-features">
        <li>快递订单统一管理，发单取件一步到位</li>
        <li>骑手接单流程化配置，订单状态清晰可见</li>
        <li>用户骑手管理员多角色，权限控制精细安全</li>
      </ul>
      <div class="brand-footer">© 2026 同学带一下 · 让校园生活更简单</div>
    </div>

    <div class="login-panel">
      <div class="login-box">
        <h1 class="login-title">欢迎回来</h1>
        <p class="login-subtitle">登录管理后台，开始高效管理</p>

        <el-form :model="form" size="large" @keyup.enter="handleLogin">
          <el-form-item>
            <el-input v-model="form.studentNo" placeholder="学号" clearable />
          </el-form-item>
          <el-form-item>
            <el-input
              v-model="form.password"
              type="password"
              placeholder="密码"
              show-password
              clearable
            />
          </el-form-item>
          <el-form-item>
            <el-button
              type="primary"
              class="login-btn"
              :loading="loading"
              @click="handleLogin"
            >
              登 录
            </el-button>
          </el-form-item>
        </el-form>

      </div>
    </div>

    <CaptchaDialog v-model="captchaVisible" @success="onCaptchaSuccess" />
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Monitor, Sunny, Moon } from '@element-plus/icons-vue'
import logoUrl from '../assets/logo.jpg'
import { useTheme } from '../composables/useTheme'

/* 悬浮主题按钮：循环 自动→浅色→深色 */
const { mode, setMode } = useTheme()
const FAB_ICONS = { auto: Monitor, light: Sunny, dark: Moon }
const fabIcon = computed(() => FAB_ICONS[mode.value])
const fabTitle = computed(() =>
  mode.value === 'auto' ? '当前：自动（18:00–6:00 深色），点击切换' : mode.value === 'light' ? '当前：浅色，点击切换' : '当前：深色，点击切换'
)
function cycleTheme() {
  const order = ['auto', 'light', 'dark']
  setMode(order[(order.indexOf(mode.value) + 1) % order.length])
}
import { login } from '../api/auth'
import { useAuthStore } from '../stores/auth'
import CaptchaDialog from '../components/CaptchaDialog.vue'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()

const form = reactive({
  studentNo: '',
  password: ''
})
const loading = ref(false)
const captchaVisible = ref(false)

function handleLogin() {
  if (loading.value) return
  if (!form.studentNo || !form.password) {
    ElMessage.warning('请输入学号和密码')
    return
  }
  // 点击登录先弹出行为验证码，验证通过后再提交登录
  captchaVisible.value = true
}

async function onCaptchaSuccess(captchaId) {
  loading.value = true
  try {
    const vo = await login({ ...form, captchaId })
    // 管理端登录门槛：LoginVO 未返回 roleCode 时（后端未升级）放行，返回后仅管理角色可进入
    if (vo.roleCode && !['super_admin', 'admin', 'operator'].includes(vo.roleCode)) {
      ElMessage.error('该账号无管理后台访问权限')
      return
    }
    auth.setAuth(vo)
    ElMessage.success(`欢迎回来，${vo.nickname || '管理员'}`)
    router.push(route.query.redirect || '/admin/dashboard')
  } catch (e) {
    // 凭证一次性，登录失败后需重新完成验证
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* 悬浮主题按钮：右上角圆形，卡纸底 + 描边，循环切换三态 */
.theme-fab {
  position: fixed;
  top: 32px;
  right: 40px;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  border: 1px solid var(--sheet-edge);
  background: var(--sheet);
  color: var(--ink-2);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  z-index: 10;
  box-shadow: 0 2px 8px rgba(31, 35, 41, 0.08);
  transition: color var(--dur-fast) var(--ease-out-quint),
    transform var(--dur-fast) var(--ease-spring);
}

.theme-fab:hover {
  color: var(--brand);
}

.theme-fab:active {
  transform: scale(0.94);
}

/* framed-sheet 的登录门外延：框架底色 + 白色面板，1px 边分隔 */
.login-page {
  height: 100vh;
  display: flex;
  /* 左右分栏：左浅框架底品牌区，右白底表单区，各占一半 */
  background: var(--frame-deep);
}

.login-brand {
  position: relative;
  flex: 0 0 45%;
  min-width: 0;
  color: var(--ink);
  display: flex;
  flex-direction: column;
  justify-content: flex-start;
  padding: 64px 72px;
  box-sizing: border-box;
  overflow: hidden;
}

/* logo 行固定顶部；标题起以下内容在剩余空间垂直居中 */
.brand-header {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 0;
}

.brand-logo {
  width: 44px;
  height: 44px;
  border-radius: 10px;
}

.brand-name {
  font-size: 20px;
  font-weight: 600;
  letter-spacing: 2px;
  color: var(--ink);
}

.brand-title {
  font-size: 32px;
  font-weight: 700;
  margin: auto 0 16px;
  line-height: 1.35;
  color: var(--ink);
}

.brand-sub {
  font-size: 15px;
  margin: 0 0 40px;
  color: var(--ink-2);
}

.brand-features {
  list-style: none;
  margin: 0;
  margin-bottom: auto;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.brand-features li {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: var(--ink-2);
}

.brand-features li::before {
  content: '';
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: var(--sheet) url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 12 12'%3E%3Cpath d='M2 6.5l2.5 2.5L10 3.5' stroke='%231d4ed8' stroke-width='2' fill='none' stroke-linecap='round' stroke-linejoin='round'/%3E%3C/svg%3E") center no-repeat;
  border: 1px solid var(--brand-weak);
  box-sizing: border-box;
  flex-shrink: 0;
}

.brand-footer {
  position: absolute;
  left: 72px;
  bottom: 32px;
  font-size: 12px;
  color: var(--ink-3);
}

.login-panel {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  box-sizing: border-box;
  background: var(--sheet);
  border-left: 1px solid var(--sheet-edge);
}

/* 右栏即白色表单区：无边框无卡片，表单直接居中 */
.login-box {
  width: 360px;
  padding: 0;
  box-sizing: border-box;
}

.login-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--ink);
  margin: 0 0 8px;
}

.login-subtitle {
  font-size: 14px;
  color: var(--ink-3);
  margin: 0 0 36px;
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: 15px;
  letter-spacing: 6px;
}

.login-tip {
  text-align: center;
  font-size: 12px;
  color: var(--ink-3);
  margin-top: 4px;
}

@media (max-width: 900px) {
  .login-brand {
    display: none;
  }

  .login-title {
    font-size: 20px;
  }

  .login-panel {
    width: 100%;
  }
}
</style>
