<template>
  <view class="page">
    <nav-bar-back title="我的钱包" />

    <!-- 余额首屏骨架：标签/大数字/动作按钮位换灰块 -->
    <view v-if="!balanceLoaded" class="balance-card skeleton">
      <view class="sk sk-balance-label"></view>
      <view class="sk sk-balance-num"></view>
      <view class="balance-actions">
        <view class="sk sk-action"></view>
        <view class="sk sk-action"></view>
      </view>
    </view>
    <view v-else class="balance-card">
      <view class="balance-label">当前余额（元）</view>
      <view class="balance-num">{{ balanceText }}</view>
      <view class="balance-actions">
        <view class="action-btn action-recharge" @click="openModal('recharge')">充值</view>
        <view class="action-btn action-withdraw" @click="openModal('withdraw')">提现</view>
      </view>
    </view>

    <scroll-view scroll-x class="filter-scroll" :show-scrollbar="false">
      <view class="filter-bar">
        <view
          v-for="tab in tabs"
          :key="tab.value"
          class="filter-item"
          :class="{ active: activeType === tab.value }"
          @click="switchTab(tab.value)"
        >{{ tab.label }}</view>
      </view>
    </scroll-view>

    <!-- 流水首屏加载骨架：照抄流水行结构，文字/金额位换灰块 -->
    <view v-if="listLoading && !list.length" class="card list-card rise-list skeleton">
      <view v-for="i in 5" :key="i" class="tx-row">
        <view class="tx-left">
          <view class="sk sk-type"></view>
          <view class="sk sk-time"></view>
          <view class="sk sk-order"></view>
        </view>
        <view class="sk sk-tx-amount"></view>
      </view>
    </view>
    <view v-else class="card list-card rise-list">
      <view v-if="!list.length" class="empty">暂无流水记录</view>
      <view v-for="t in list" :key="t.id" class="tx-row">
        <view class="tx-left">
          <view class="tx-type">{{ typeText(t.type) }}</view>
          <view class="tx-time">{{ formatTime(t.createdAt) }}</view>
          <view v-if="t.orderNo" class="tx-order">订单 {{ t.orderNo }}</view>
        </view>
        <view class="tx-amount" :class="Number(t.amount) >= 0 ? 'in' : 'out'">
          {{ amountText(t.amount) }}
        </view>
      </view>
      <view v-if="listLoading" class="load-tip">加载中...</view>
      <view v-else-if="list.length && finished" class="load-tip">没有更多了</view>
    </view>

    <view v-if="modal.visible" class="mask" @click="closeModal">
      <view class="modal" @click.stop>
        <view class="modal-title">{{ modal.mode === 'recharge' ? '钱包充值' : '钱包提现' }}</view>
        <view class="quick-row">
          <view
            v-for="q in quickAmounts"
            :key="q"
            class="quick-chip"
            :class="{ active: modal.amount === q }"
            @click="modal.amount = q"
          >{{ Number(q) }} 元</view>
        </view>
        <view class="amount-input-row" :class="{ 'input-error': !!amountError }">
          <text class="yuan">¥</text>
          <input
            class="amount-input"
            type="digit"
            v-model="modal.amount"
            placeholder="输入金额"
            placeholder-class="amount-placeholder"
          />
        </view>
        <view v-if="amountError" class="modal-error">{{ amountError }}</view>
        <view v-else class="modal-hint">单笔限额 0.01 ~ 100.00 元（模拟支付，即时到账）</view>
        <view
          class="btn-primary modal-btn"
          :class="{ disabled: modal.loading, invalid: !!amountError }"
          @click="submitModal"
        >{{ modal.loading ? '处理中...' : (modal.mode === 'recharge' ? '确认充值' : '确认提现') }}</view>
      </view>
    </view>

    <!-- 协议签署弹窗：未签署时全屏拦截 -->
    <agreement-modal ref="agreementModal" />
  </view>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { onReachBottom, onShow } from '@dcloudio/uni-app'
import NavBarBack from '../../components/NavBarBack.vue'
import { getMyWallet, getMyTransactions, rechargeWallet, withdrawWallet } from '../../api/wallet'
import AgreementModal from '../../components/agreement-modal.vue'

// 协议签署弹窗：未签署时全屏拦截
const agreementModal = ref(null)

const PAGE_SIZE = 20

const balance = ref(0)
// 余额首屏骨架：首次拉取结束（成功或失败）前数字区显示占位块
const balanceLoaded = ref(false)
const list = ref([])
const pageNum = ref(1)
const finished = ref(false)
const listLoading = ref(false)
const activeType = ref('')

const tabs = [
  { label: '全部', value: '' },
  { label: '充值', value: 'RECHARGE' },
  { label: '支付', value: 'PAY' },
  { label: '释放', value: 'RELEASE' },
  { label: '退款', value: 'REFUND' },
  { label: '提现', value: 'WITHDRAW' }
]

const TYPE_TEXT = {
  RECHARGE: '充值',
  PAY: '支付赏金',
  REFUND: '退款',
  RELEASE: '释放赏金',
  WITHDRAW: '提现'
}

const quickAmounts = ['10', '20', '50', '100']

const modal = reactive({ visible: false, mode: 'recharge', amount: '', loading: false })

const balanceText = computed(() => Number(balance.value || 0).toFixed(2))

// 实时校验：输入超限立刻红字提示，不等点确认才报错
const amountError = computed(() => {
  const raw = String(modal.amount).trim()
  if (!raw) return ''
  const n = Number(raw)
  if (isNaN(n)) return '金额格式不正确'
  if (n <= 0) return '金额必须大于 0'
  const decimals = raw.split('.')[1]
  if (decimals && decimals.length > 2) return '金额最多两位小数'
  if (n < 0.01) return '金额不能低于 0.01 元'
  if (n > 100) return '超出单笔限额 100.00 元'
  return ''
})

onShow(() => {
  agreementModal.value?.check()
  loadBalance()
  reloadList()
})

function loadBalance() {
  getMyWallet().then((data) => {
    balance.value = data ? data.balance : 0
  }).catch(() => {}).finally(() => {
    balanceLoaded.value = true
  })
}

function reloadList() {
  pageNum.value = 1
  finished.value = false
  list.value = []
  loadPage()
}

function loadPage() {
  if (listLoading.value || finished.value) return
  listLoading.value = true
  getMyTransactions({ pageNum: pageNum.value, pageSize: PAGE_SIZE, type: activeType.value })
    .then((page) => {
      const records = (page && page.records) || []
      list.value = [...list.value, ...records]
      if (records.length < PAGE_SIZE || list.value.length >= Number((page && page.total) || 0)) {
        finished.value = true
      } else {
        pageNum.value += 1
      }
    })
    .catch(() => {
      finished.value = true
    })
    .finally(() => {
      listLoading.value = false
    })
}

onReachBottom(() => {
  loadPage()
})

function switchTab(value) {
  if (activeType.value === value) return
  activeType.value = value
  reloadList()
}

function openModal(mode) {
  modal.visible = true
  modal.mode = mode
  modal.amount = ''
  modal.loading = false
}

function closeModal() {
  if (modal.loading) return
  modal.visible = false
}

function submitModal() {
  if (modal.loading) return
  const raw = String(modal.amount).trim()
  if (!raw) {
    uni.showToast({ title: '请输入金额', icon: 'none' })
    return
  }
  if (amountError.value) {
    uni.showToast({ title: amountError.value, icon: 'none' })
    return
  }
  const amount = Number(raw)
  modal.loading = true
  const action = modal.mode === 'recharge' ? rechargeWallet : withdrawWallet
  action({ amount })
    .then((data) => {
      balance.value = data ? data.balance : balance.value
      modal.visible = false
      uni.showToast({
        title: modal.mode === 'recharge' ? '充值成功' : '提现成功',
        icon: 'success'
      })
      reloadList()
    })
    .catch(() => {})
    .finally(() => {
      modal.loading = false
    })
}

function typeText(type) {
  return TYPE_TEXT[type] || type
}

function amountText(amount) {
  const n = Number(amount || 0)
  return (n >= 0 ? '+' : '') + n.toFixed(2)
}

function formatTime(value) {
  return String(value || '').replace('T', ' ').slice(0, 19)
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: var(--bg);
}

/* 余额卡：白底 1px 边的平卡，大数字本身就是脸 */
.balance-card {
  background: var(--card);
  border: 1px solid var(--card-edge);
  border-radius: 32rpx;
  padding: 44rpx 36rpx 40rpx;
  margin: 16rpx 24rpx 32rpx;
  color: var(--text-1);
}

.balance-label {
  font-size: 24rpx;
  color: var(--text-2);
}

.balance-num {
  font-size: 64rpx;
  font-weight: 600;
  margin-top: 12rpx;
  font-variant-numeric: tabular-nums;
  letter-spacing: 1rpx;
}

.balance-actions {
  display: flex;
  gap: 20rpx;
  margin-top: 36rpx;
}

/* 动作瓷砖：品牌蓝的浅色调 + 同色系深墨 */
.action-btn {
  flex: 1;
  height: 80rpx;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  font-weight: 500;
}

.action-recharge {
  background: var(--brand-weak);
  color: var(--brand-weak-ink);
}

.action-withdraw {
  background: var(--divider);
  color: var(--text-2);
}

.filter-scroll {
  width: 100%;
  white-space: nowrap;
}

.filter-bar {
  display: inline-flex;
  gap: 16rpx;
  padding: 0 24rpx 20rpx;
}

.filter-item {
  padding: 12rpx 28rpx;
  border-radius: 999rpx;
  background: var(--card);
  color: var(--text-2);
  font-size: 26rpx;
  border: 1px solid var(--card-edge);
}

.filter-item.active {
  background: var(--brand-weak);
  color: var(--brand-weak-ink);
  border-color: var(--brand-weak);
  font-weight: 500;
}

.list-card {
  margin: 0 24rpx 32rpx;
  padding: 8rpx 28rpx;
}

.tx-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 0;
  border-bottom: 1px solid var(--divider);
}

.tx-row:last-child {
  border-bottom: none;
}

.tx-left {
  flex: 1;
  min-width: 0;
}

.tx-type {
  font-size: 28rpx;
  color: var(--text-1);
  font-weight: 500;
}

.tx-time {
  font-size: 24rpx;
  color: var(--text-2);
  margin-top: 8rpx;
}

.tx-order {
  font-size: 24rpx;
  color: var(--text-2);
  margin-top: 4rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.tx-amount {
  font-size: 32rpx;
  font-weight: 600;
  margin-left: 24rpx;
  flex-shrink: 0;
  font-variant-numeric: tabular-nums;
}

/* 金钱的安静极性：收入绿带 +，普通支出墨色，不红 */
.tx-amount.in {
  color: var(--ok);
}

.tx-amount.out {
  color: var(--text-1);
}

/* 骨架屏：余额卡 + 流水行摆灰块（尺寸类名，.sk/.skeleton 为全局原语） */
.sk-balance-label {
  width: 32%;
  height: 26rpx;
}

.sk-balance-num {
  width: 46%;
  height: 72rpx;
  margin-top: 14rpx;
}

.sk-action {
  flex: 1;
  height: 80rpx;
  border-radius: 20rpx;
}

.sk-type {
  width: 40%;
  height: 30rpx;
}

.sk-time {
  width: 50%;
  height: 24rpx;
  margin-top: 8rpx;
}

.sk-order {
  width: 70%;
  height: 24rpx;
  margin-top: 4rpx;
}

.sk-tx-amount {
  width: 140rpx;
  height: 36rpx;
  margin-left: 24rpx;
  flex-shrink: 0;
}

.empty {
  padding: 80rpx 0;
  text-align: center;
  color: var(--text-2);
  font-size: 26rpx;
}

.load-tip {
  padding: 24rpx 0;
  text-align: center;
  color: var(--text-2);
  font-size: 24rpx;
}

.mask {
  position: fixed;
  inset: 0;
  background: var(--mask);
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
}

.modal {
  width: 600rpx;
  background: var(--card);
  border-radius: 24rpx;
  padding: 40rpx 36rpx;
}

.modal-title {
  font-size: 32rpx;
  font-weight: 600;
  color: var(--text-1);
  text-align: center;
}

.quick-row {
  display: flex;
  gap: 16rpx;
  margin-top: 32rpx;
}

.quick-chip {
  flex: 1;
  height: 64rpx;
  border-radius: 12rpx;
  background: var(--bg);
  color: var(--text-2);
  font-size: 26rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid transparent;
}

.quick-chip.active {
  background: var(--brand-weak);
  color: var(--brand-weak-ink);
  border-color: var(--brand-weak);
  font-weight: 500;
}

.amount-input-row {
  display: flex;
  align-items: center;
  border: 1px solid var(--card-edge);
  border-radius: 12rpx;
  padding: 0 24rpx;
  margin-top: 28rpx;
  height: 88rpx;
}

.yuan {
  font-size: 34rpx;
  font-weight: 600;
  color: var(--text-1);
  margin-right: 16rpx;
}

.amount-input {
  flex: 1;
  height: 100%;
  font-size: 34rpx;
  font-weight: 600;
  color: var(--text-1);
}

.amount-placeholder {
  color: var(--text-2);
  font-weight: 400;
}

.modal-hint {
  font-size: 24rpx;
  color: var(--text-2);
  margin-top: 16rpx;
  text-align: center;
}

.modal-error {
  font-size: 24rpx;
  color: var(--bad);
  margin-top: 16rpx;
  text-align: center;
}

.input-error {
  border-color: var(--bad);
}

.modal-btn.invalid {
  background: var(--text-4);
  color: #ffffff;
}

.modal-btn {
  margin-top: 32rpx;
}

.modal-btn.disabled {
  opacity: 0.6;
  pointer-events: none;
}
</style>
