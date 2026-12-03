<template>
  <div>
    <!-- 首屏骨架：按真实内容摆块（标签页头 + 表单行 + 保存按钮），整罩扫光 1500ms -->
    <el-card v-if="loading" class="skeleton config-skeleton">
      <div class="sk-tabs">
        <div class="sk sk-tab" style="width: 88px" />
        <div class="sk sk-tab" style="width: 88px" />
      </div>
      <div class="sk-form">
        <div class="sk-form-row" v-for="i in 6" :key="i">
          <div class="sk sk-label" style="width: 96px" />
          <div class="sk sk-field" />
        </div>
      </div>
      <div class="sk sk-btn-save" />
    </el-card>

    <el-card v-else>
      <el-tabs v-model="activeTab">
        <!-- 邮件配置 -->
        <el-tab-pane label="邮件配置" name="mail">
          <el-form :model="mailForm" label-width="110px" class="config-form">
            <el-form-item label="SMTP 服务器">
              <el-input v-model="mailForm.host" placeholder="smtp.163.com" style="max-width: 420px" />
            </el-form-item>
            <el-form-item label="端口">
              <el-input-number v-model="mailForm.port" :min="1" :max="65535" controls-position="right" style="width: 180px" />
            </el-form-item>
            <el-form-item label="SSL 加密">
              <el-switch v-model="mailForm.ssl" />
            </el-form-item>
            <el-form-item label="用户名">
              <el-input v-model="mailForm.username" placeholder="SMTP 登录账号" style="max-width: 420px" />
            </el-form-item>
            <el-form-item label="授权码 / 密码">
              <el-input v-model="mailForm.password" show-password placeholder="留空则不修改" style="max-width: 420px" />
            </el-form-item>
            <el-form-item label="发件人地址">
              <el-input v-model="mailForm.from" placeholder="默认与用户名一致" style="max-width: 420px" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="savingMail" @click="handleSaveMail">保存配置</el-button>
              <el-button :loading="testingMail" @click="handleTestMail">测试邮件</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 验证码配置 -->
        <el-tab-pane label="验证码配置" name="captcha">
          <el-radio-group v-model="captchaType" class="captcha-options">
            <el-radio value="WORD_IMAGE_CLICK" class="captcha-option">文字点选验证码</el-radio>
            <el-radio value="SLIDER" class="captcha-option">滑块验证码</el-radio>
            <el-radio value="ROTATE" class="captcha-option">旋转验证码</el-radio>
          </el-radio-group>
          <div class="captcha-actions">
            <el-button type="primary" :loading="savingCaptcha" @click="handleSaveCaptcha">保存配置</el-button>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSysConfig, saveMailConfig, saveCaptchaType, testMail } from '../../api/sys'

const loading = ref(false)
const activeTab = ref('mail')

const mailForm = reactive({
  host: '',
  port: 465,
  ssl: true,
  username: '',
  password: '',
  from: ''
})

const captchaType = ref('WORD_IMAGE_CLICK')
const savingMail = ref(false)
const savingCaptcha = ref(false)
const testingMail = ref(false)

async function fetchConfig() {
  loading.value = true
  try {
    const config = await getSysConfig()
    if (config?.mail) {
      mailForm.host = config.mail.host || ''
      mailForm.port = config.mail.port || 465
      mailForm.ssl = config.mail.ssl !== false
      mailForm.username = config.mail.username || ''
      mailForm.password = config.mail.password || ''
      mailForm.from = config.mail.from || ''
    }
    captchaType.value = config?.captchaType || 'WORD_IMAGE_CLICK'
  } finally {
    loading.value = false
  }
}

async function handleSaveMail() {
  if (!mailForm.host.trim()) {
    ElMessage.warning('SMTP 服务器不能为空')
    return
  }
  if (!mailForm.username.trim()) {
    ElMessage.warning('用户名不能为空')
    return
  }
  savingMail.value = true
  try {
    await saveMailConfig({
      host: mailForm.host.trim(),
      port: mailForm.port,
      ssl: mailForm.ssl,
      username: mailForm.username.trim(),
      password: mailForm.password,
      from: mailForm.from.trim()
    })
    ElMessage.success('已保存')
  } finally {
    savingMail.value = false
  }
}

async function handleTestMail() {
  if (!mailForm.host.trim()) {
    ElMessage.warning('SMTP 服务器不能为空')
    return
  }
  if (!mailForm.username.trim()) {
    ElMessage.warning('用户名不能为空')
    return
  }
  if (!mailForm.password) {
    ElMessage.warning('请先填写授权码 / 密码')
    return
  }
  const defaultTo = mailForm.from.trim() || mailForm.username.trim()
  let to = ''
  try {
    const { value } = await ElMessageBox.prompt('请输入接收测试邮件的邮箱地址', '测试邮件', {
      confirmButtonText: '发送',
      cancelButtonText: '取消',
      inputValue: defaultTo,
      inputPattern: /^[^\s@]+@[^\s@]+\.[^\s@]+$/,
      inputErrorMessage: '邮箱格式不正确'
    })
    to = (value || '').trim()
  } catch {
    return
  }
  if (!to) return
  testingMail.value = true
  try {
    await testMail({
      host: mailForm.host.trim(),
      port: mailForm.port,
      ssl: mailForm.ssl,
      username: mailForm.username.trim(),
      password: mailForm.password,
      from: mailForm.from.trim(),
      to
    })
    ElMessage.success('测试邮件已发送')
  } finally {
    testingMail.value = false
  }
}

async function handleSaveCaptcha() {
  savingCaptcha.value = true
  try {
    await saveCaptchaType({ type: captchaType.value })
    ElMessage.success('已保存')
  } finally {
    savingCaptcha.value = false
  }
}

onMounted(fetchConfig)
</script>

<style scoped>
.config-form {
  max-width: 640px;
}

/* 验证码类型：卡片式单选 */
.captcha-options {
  display: flex;
  flex-direction: column;
  gap: 12px;
  width: 100%;
  max-width: 560px;
}

.captcha-options :deep(.el-radio) {
  margin-right: 0;
  height: auto;
  padding: 14px 16px;
  border: 1px solid var(--sheet-edge);
  border-radius: 10px;
  font-weight: 500;
  color: var(--ink);
  transition: border-color var(--dur-base) var(--ease-out-quint),
    background-color var(--dur-base) var(--ease-out-quint);
}

.captcha-options :deep(.el-radio.is-checked) {
  border-color: var(--brand);
  background: var(--brand-weak);
  color: var(--brand-weak-ink);
}

.captcha-actions {
  margin-top: 20px;
}

/* ===== 骨架屏（按真实内容摆块） ===== */
.config-skeleton .sk-tabs {
  display: flex;
  gap: 24px;
  padding-bottom: 14px;
  border-bottom: 1px solid var(--sheet-edge-2);
  margin-bottom: 18px;
}

.sk-tab {
  height: 22px;
  border-radius: 4px;
}

.sk-form {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.sk-form-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.sk-label {
  height: 14px;
  border-radius: 3px;
  flex: none;
}

.sk-field {
  height: 32px;
  border-radius: 6px;
  max-width: 420px;
  width: 60%;
}

.sk-btn-save {
  width: 120px;
  height: 32px;
  border-radius: 6px;
  margin-top: 6px;
}
</style>
