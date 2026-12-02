<template>
  <view class="page">
    <!-- 首屏骨架：骑手状态未就绪前，按申请表单卡结构摆灰块 -->
    <view v-if="!loaded" class="card skeleton">
      <view class="sk sk-title"></view>
      <view class="sk sk-desc"></view>
      <view class="form-item">
        <view class="sk sk-label"></view>
        <view class="sk sk-input"></view>
      </view>
      <view class="form-item">
        <view class="sk sk-label"></view>
        <view class="sk sk-photo"></view>
      </view>
      <view class="sk sk-btn"></view>
    </view>

    <!-- 申请表单：首次申请 / 被驳回重新提交 -->
    <view v-else-if="view === 'form'" class="card">
      <view class="section-title">{{ isReapply ? '重新提交申请' : '成为校园骑手' }}</view>
      <view class="section-desc">提交真实姓名与学生证照片，管理员审核通过后即可接单</view>

      <view class="form-item">
        <view class="form-label">真实姓名</view>
        <input
          class="input"
          v-model="form.realName"
          placeholder="请输入真实姓名"
          placeholder-class="placeholder"
          maxlength="64"
        />
      </view>

      <view class="form-item">
        <view class="form-label">学生证正面照（jpg / png，不超过 5MB）</view>
        <view class="photo-box" @click="choosePhoto">
          <image
            v-if="form.previewUrl"
            class="photo img-in"
            :class="{ 'img-loaded': photoLoaded }"
            :src="form.previewUrl"
            mode="aspectFill"
            @load="photoLoaded = true"
          />
          <view v-else class="photo-placeholder">
            <text class="photo-plus">+</text>
            <text class="photo-tip">点击上传学生证</text>
          </view>
        </view>
        <view v-if="uploading" class="uploading-tip">照片上传中...</view>
      </view>

      <view class="agree-row">
        <view class="agree-check" :class="{ checked: agreedRider }" @click="agreedRider = !agreedRider">
          <view v-if="agreedRider" class="check-dot"></view>
        </view>
        <view class="agree-text">
          我已阅读并同意<text class="agree-link" @click="viewRiderAgreement">《骑手服务协议》</text>，了解配送责任与结算规则
        </view>
      </view>

      <view
        class="btn-primary"
        :class="{ disabled: !canSubmit || submitting }"
        @click="submit"
      >
        {{ submitting ? '提交中...' : '提交申请' }}
      </view>
    </view>

    <!-- 待审核 -->
    <view v-else-if="view === 'pending'" class="card status-card">
      <view class="status-icon waiting"></view>
      <view class="status-title">申请审核中</view>
      <view class="status-desc">材料已提交，请耐心等待管理员审核</view>
      <view class="info-row" v-if="riderInfo.realName">
        <text class="info-label">真实姓名</text>
        <text class="info-value">{{ riderInfo.realName }}</text>
      </view>
      <view class="info-row" v-if="riderInfo.applicationTime">
        <text class="info-label">提交时间</text>
        <text class="info-value">{{ formatTime(riderInfo.applicationTime) }}</text>
      </view>
    </view>

    <!-- 审核通过且正常：骑手信息 -->
    <view v-else-if="view === 'rider'" class="card status-card">
      <view class="status-icon success"></view>
      <view class="status-title">你已是校园骑手</view>
      <view class="rider-stats">
        <view class="stat">
          <view class="stat-num">{{ riderInfo.creditScore ?? 100 }}</view>
          <view class="stat-label">信用分</view>
        </view>
        <view class="stat">
          <view class="stat-num">{{ riderInfo.acceptCount ?? 0 }}</view>
          <view class="stat-label">累计接单</view>
        </view>
      </view>
      <view class="info-row">
        <text class="info-label">真实姓名</text>
        <text class="info-value">{{ riderInfo.realName || '-' }}</text>
      </view>
      <view class="info-row" v-if="riderInfo.auditTime">
        <text class="info-label">通过时间</text>
        <text class="info-value">{{ formatTime(riderInfo.auditTime) }}</text>
      </view>
      <view class="rider-entry">
        <view class="entry-btn" @click="goPool">接单大厅</view>
        <view class="entry-btn plain" @click="goRiderOrders">我的接单</view>
      </view>
    </view>

    <!-- 审核通过但被禁用 -->
    <view v-else-if="view === 'disabled'" class="card status-card">
      <view class="status-icon error"></view>
      <view class="status-title">骑手账号已被禁用</view>
      <view class="status-desc">如有疑问请联系管理员</view>
    </view>

    <!-- 被驳回：原因 + 重新提交 -->
    <view v-else-if="view === 'rejected'" class="card status-card">
      <view class="status-icon error"></view>
      <view class="status-title">申请未通过</view>
      <view class="reject-reason">
        <text class="info-label">驳回原因</text>
        <text class="reason-text">{{ riderInfo.auditRemark || '未填写原因' }}</text>
      </view>
      <view class="btn-plain" @click="startReapply">重新提交申请</view>
    </view>

    <!-- 协议签署弹窗：骑手协议更新后进入骑手中心拦截补签 -->
    <agreement-modal ref="agreementModal" />
  </view>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getMyRiderInfo, applyRider, uploadIdCardPhoto } from '../../api/rider'
import { getLatestAgreement, signAgreement } from '../../api/agreement'
import AgreementModal from '../../components/agreement-modal.vue'

// 协议签署弹窗：骑手协议更新后进入骑手中心拦截补签
const agreementModal = ref(null)

const riderInfo = ref(null)
const loading = ref(false)
const uploading = ref(false)
const submitting = ref(false)
const isReapply = ref(false)
const agreedRider = ref(false)
// 首屏骨架：骑手状态首次拉取结束（成功或失败）前显示占位块
const loaded = ref(false)
// 证件照模糊渐显
const photoLoaded = ref(false)

const form = reactive({
  realName: '',
  objectName: '',
  previewUrl: ''
})

// 视图状态：form=申请表单 pending=审核中 rider=已是骑手 disabled=被禁用 rejected=被驳回
const view = computed(() => {
  const info = riderInfo.value
  if (info === null) return 'form'
  if (info.auditStatus === 0) return 'pending'
  if (info.auditStatus === 2) return 'rejected'
  // auditStatus === 1
  return info.status === 1 ? 'disabled' : 'rider'
})

const canSubmit = computed(
  () => !!form.realName.trim() && !!form.objectName && agreedRider.value
)

onShow(() => {
  // 骑手协议更新后进入骑手中心即检查补签（待签才弹窗）
  agreementModal.value?.check()
  if (loading.value) return
  loading.value = true
  getMyRiderInfo()
    .then((data) => {
      riderInfo.value = data || null
    })
    .catch(() => {
      // 错误提示已由 request 层统一弹出
    })
    .finally(() => {
      loading.value = false
      loaded.value = true
    })
})

function choosePhoto() {
  if (uploading.value) return
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    success: (res) => {
      const filePath = res.tempFilePaths[0]
      uploading.value = true
      uni.showLoading({ title: '上传中...' })
      uploadIdCardPhoto(filePath)
        .then((data) => {
          form.objectName = data.objectName
          form.previewUrl = data.previewUrl
        })
        .catch(() => {})
        .finally(() => {
          uploading.value = false
          uni.hideLoading()
        })
    }
  })
}

function goPool() {
  uni.navigateTo({ url: '/pages/order/pool' })
}

function goRiderOrders() {
  uni.navigateTo({ url: '/pages/order/rider-list' })
}

function startReapply() {
  isReapply.value = true
  form.realName = riderInfo.value?.realName || ''
  form.objectName = ''
  form.previewUrl = ''
  // 让视图切换到表单模式（重新提交不改后端状态，直接本地切视图）
  riderInfo.value = null
}

function viewRiderAgreement() {
  uni.navigateTo({ url: '/pages/agreement/agreement?code=RIDER_AGREEMENT' })
}

/** 签署骑手协议：拉当前发布版签署；协议未发布时静默跳过（不阻塞申请） */
async function signRiderAgreement() {
  try {
    const doc = await getLatestAgreement('RIDER_AGREEMENT')
    if (doc?.code && doc?.version) {
      await signAgreement('RIDER_AGREEMENT', doc.version)
    }
  } catch (e) {
    // 协议未发布等场景不阻塞骑手申请
  }
}

async function submit() {
  if (!canSubmit.value || submitting.value) return
  submitting.value = true
  try {
    await signRiderAgreement()
    await applyRider({ realName: form.realName.trim(), idCardPhoto: form.objectName })
    uni.showToast({ title: '申请已提交', icon: 'success' })
    // 重新拉取状态进入"审核中"视图
    getMyRiderInfo().then((data) => {
      riderInfo.value = data || null
      isReapply.value = false
    })
  } catch (e) {
    // 错误提示由 request 层统一弹出
  } finally {
    submitting.value = false
  }
}

function formatTime(value) {
  return String(value || '').replace('T', ' ').slice(0, 19)
}
</script>

<style scoped>
/* 首屏骨架占位块 */
.sk-title {
  width: 44%;
  height: 36rpx;
}

.sk-desc {
  width: 88%;
  height: 24rpx;
  margin: 16rpx 0 40rpx;
}

.sk-label {
  width: 52%;
  height: 26rpx;
  margin-bottom: 16rpx;
}

.sk-input {
  width: 100%;
  height: 88rpx;
  border-radius: 16rpx;
}

.sk-photo {
  width: 320rpx;
  height: 220rpx;
  border-radius: 16rpx;
}

.sk-btn {
  height: 88rpx;
  border-radius: 999rpx;
  margin-top: 36rpx;
}

/* 骑手协议勾选 */
.agree-row {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  margin-top: 36rpx;
}

.agree-check {
  flex-shrink: 0;
  width: 36rpx;
  height: 36rpx;
  margin-top: 2rpx;
  border-radius: 50%;
  border: 2rpx solid var(--brand-weak);
  background: var(--brand-weak);
  display: flex;
  align-items: center;
  justify-content: center;
}

.agree-check.checked {
  background: var(--brand);
  border-color: var(--brand);
}

.check-dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
  background: #ffffff;
}

.agree-text {
  flex: 1;
  font-size: 24rpx;
  line-height: 1.7;
  color: var(--text-2);
}

.agree-link {
  color: var(--brand-strong);
}

.section-title {
  font-size: 36rpx;
  font-weight: 600;
  color: var(--text-1);
}

.section-desc {
  margin-top: 12rpx;
  font-size: 24rpx;
  color: var(--text-2);
  margin-bottom: 40rpx;
}

.input {
  height: 88rpx;
  background: var(--bg);
  border-radius: 16rpx;
  padding: 0 24rpx;
  font-size: 28rpx;
}

.placeholder {
  color: var(--text-4);
}

.photo-box {
  margin-top: 4rpx;
}

.photo {
  width: 320rpx;
  height: 220rpx;
  border-radius: 16rpx;
}

.photo-placeholder {
  width: 320rpx;
  height: 220rpx;
  border-radius: 16rpx;
  border: 2rpx dashed var(--brand-weak);
  background: var(--brand-weak);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
}

.photo-plus {
  font-size: 64rpx;
  color: var(--brand-weak-ink);
  line-height: 1;
}

.photo-tip {
  font-size: 24rpx;
  color: var(--text-2);
}

.uploading-tip {
  margin-top: 12rpx;
  font-size: 24rpx;
  color: var(--brand);
}

.status-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 64rpx 32rpx;
}

/* 状态符号用 CSS 画的环/勾/叉，不用 emoji */
.status-icon {
  position: relative;
  width: 112rpx;
  height: 112rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24rpx;
}

.status-icon.waiting {
  background: var(--warn-weak);
  color: var(--warn);
}

.status-icon.waiting::after {
  content: '';
  width: 32rpx;
  height: 32rpx;
  border: 8rpx solid currentColor;
  border-radius: 50%;
}

.status-icon.success {
  background: var(--ok-weak);
  color: var(--ok);
}

.status-icon.success::after {
  content: '';
  width: 36rpx;
  height: 20rpx;
  border-left: 8rpx solid currentColor;
  border-bottom: 8rpx solid currentColor;
  transform: rotate(-45deg);
  margin-top: -10rpx;
}

.status-icon.error {
  background: var(--bad-weak);
  color: var(--bad);
}

.status-icon.error::before,
.status-icon.error::after {
  content: '';
  position: absolute;
  width: 40rpx;
  height: 8rpx;
  background: currentColor;
  border-radius: 4rpx;
}

.status-icon.error::before {
  transform: rotate(45deg);
}

.status-icon.error::after {
  transform: rotate(-45deg);
}

.status-title {
  font-size: 34rpx;
  font-weight: 600;
  color: var(--text-1);
}

.status-desc {
  margin-top: 12rpx;
  font-size: 26rpx;
  color: var(--text-2);
}

.rider-stats {
  width: 100%;
  display: flex;
  gap: 24rpx;
  margin: 40rpx 0;
}

.stat {
  flex: 1;
  background: var(--brand-weak);
  border-radius: 16rpx;
  padding: 28rpx 0;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-num {
  font-size: 44rpx;
  font-weight: 700;
  color: var(--brand);
}

.stat-label {
  margin-top: 8rpx;
  font-size: 24rpx;
  color: var(--text-2);
}

.info-row {
  width: 100%;
  display: flex;
  justify-content: space-between;
  padding: 20rpx 0;
  border-top: 1rpx solid var(--divider);
  margin-top: 8rpx;
}

.info-label {
  font-size: 26rpx;
  color: var(--text-2);
}

.info-value {
  font-size: 26rpx;
  color: var(--text-1);
}

.reject-reason {
  width: 100%;
  margin: 32rpx 0;
  background: var(--bad-weak);
  border-radius: 16rpx;
  padding: 24rpx;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.reason-text {
  font-size: 28rpx;
  color: var(--bad);
}
.rider-entry {
  display: flex;
  gap: 20rpx;
  margin-top: 32rpx;
}

/* 接单大厅是本屏唯一主动作：品牌蓝平色药丸 */
.entry-btn {
  flex: 1;
  height: 80rpx;
  border-radius: 999rpx;
  background: var(--brand);
  color: #ffffff;
  font-size: 28rpx;
  font-weight: 500;
  display: flex;
  align-items: center;
  justify-content: center;
}

.entry-btn.plain {
  background: var(--brand-weak);
  color: var(--brand-weak-ink);
  border: 1px solid var(--brand-weak);
}
</style>
