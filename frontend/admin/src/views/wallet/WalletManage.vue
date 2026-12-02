<template>
  <div>
    <page-skeleton v-if="loading && !rows.length" />
    <template v-else>
    <el-card shadow="never" class="search-card">
      <el-form inline @submit.prevent>
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="学号 / 昵称"
            clearable
            style="width: 200px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="query.type" clearable placeholder="全部" style="width: 140px">
            <el-option v-for="(label, value) in TYPE_TEXT" :key="value" :label="label" :value="value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 120px">
            <el-option label="成功" value="SUCCESS" />
            <el-option label="待处理" value="PENDING" />
            <el-option label="失败" value="FAIL" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="rows">
        <el-table-column prop="studentNo" label="学号" width="130" show-overflow-tooltip />
        <el-table-column prop="nickname" label="昵称" min-width="100" show-overflow-tooltip />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="typeTagType(row.type)" effect="plain">{{ typeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="110" align="right">
          <template #default="{ row }">
            <span :class="Number(row.amount) >= 0 ? 'amount-in' : 'amount-out'">{{ amountText(row.amount) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="变动前余额" width="110" align="right">
          <template #default="{ row }">{{ moneyText(row.balanceBefore) }}</template>
        </el-table-column>
        <el-table-column label="变动后余额" width="110" align="right">
          <template #default="{ row }">{{ moneyText(row.balanceAfter) }}</template>
        </el-table-column>
        <el-table-column label="订单号" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">{{ row.orderNo || '-' }}</template>
        </el-table-column>
        <el-table-column label="渠道" width="90">
          <template #default="{ row }">{{ channelText(row.payChannel) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" effect="plain">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="备注" min-width="100" show-overflow-tooltip>
          <template #default="{ row }">{{ row.remark || '-' }}</template>
        </el-table-column>
        <el-table-column label="时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
      </el-table>
      <el-pagination
        class="pager"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        :current-page="query.pageNum"
        :page-size="query.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
      />
    </el-card>
    </template>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { pageWalletTransactions } from '../../api/wallet'
import { ElMessage } from 'element-plus'
import PageSkeleton from '../../components/PageSkeleton.vue'

const TYPE_TEXT = {
  RECHARGE: '充值',
  PAY: '支付赏金',
  REFUND: '退款',
  RELEASE: '释放赏金',
  WITHDRAW: '提现'
}

// 类型是类目不是风险态：一律中性灰标签，语义色只留给"状态"列与金额正负
const TYPE_TAG = {
  RECHARGE: 'info',
  PAY: 'info',
  REFUND: 'info',
  RELEASE: 'info',
  WITHDRAW: 'info'
}

const CHANNEL_TEXT = {
  MOCK: '模拟',
  WECHAT: '微信',
  ALIPAY: '支付宝'
}

const STATUS_TEXT = {
  SUCCESS: '成功',
  PENDING: '待处理',
  FAIL: '失败'
}

const STATUS_TAG = {
  SUCCESS: 'success',
  PENDING: 'warning',
  FAIL: 'danger'
}

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  type: '',
  status: ''
})

const rows = ref([])
const total = ref(0)
const loading = ref(false)

onMounted(() => {
  load()
})

function load() {
  loading.value = true
  pageWalletTransactions(query)
    .then((page) => {
      rows.value = page.records || []
      total.value = Number(page.total || 0)
    })
    .catch(() => {})
    .finally(() => {
      loading.value = false
    })
}

function handleSearch() {
  query.pageNum = 1
  load()
}

function handleReset() {
  query.pageNum = 1
  query.keyword = ''
  query.type = ''
  query.status = ''
  load()
}

function handlePageChange(page) {
  query.pageNum = page
  load()
}

function handleSizeChange(size) {
  query.pageSize = size
  query.pageNum = 1
  load()
}

function typeText(type) {
  return TYPE_TEXT[type] || type || '-'
}

function typeTagType(type) {
  return TYPE_TAG[type] || 'info'
}

function channelText(channel) {
  return CHANNEL_TEXT[channel] || channel || '-'
}

function statusText(status) {
  return STATUS_TEXT[status] || status || '-'
}

function statusTagType(status) {
  return STATUS_TAG[status] || 'info'
}

function amountText(amount) {
  const n = Number(amount || 0)
  return (n >= 0 ? '+' : '') + n.toFixed(2)
}

function moneyText(value) {
  return Number(value || 0).toFixed(2)
}

function formatTime(value) {
  return String(value || '').replace('T', ' ').slice(0, 19)
}
</script>

<style scoped>
.search-card {
  margin-bottom: 16px;
}

/* 金钱的安静极性：收入带 + 号用绿，普通支出一律墨色（红只留给失败状态） */
.amount-in {
  color: var(--success);
  font-weight: 600;
}

.amount-out {
  color: var(--ink);
  font-weight: 600;
}

.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
