<template>
  <div>
    <page-skeleton v-if="loading && !rows.length" />
    <template v-else>
    <el-card shadow="never" class="search-card">
      <el-form inline @submit.prevent>
        <el-form-item label="协议">
          <el-select v-model="code" style="width: 220px" @change="handleSearch">
            <el-option v-for="c in CODE_OPTIONS" :key="c.value" :label="c.label" :value="c.value" />
          </el-select>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计卡：应签 / 已签 / 签署率 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="8">
        <el-card shadow="never" class="stat-card">
          <div class="stat-label">应签人数</div>
          <div class="stat-value">{{ stat.requiredCount ?? '-' }}</div>
          <div class="stat-sub">{{ codeText(code) }}{{ isRider ? '（审核通过骑手）' : '（全部用户）' }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" class="stat-card">
          <div class="stat-label">已签人数</div>
          <div class="stat-value">{{ stat.signedCount ?? '-' }}</div>
          <div class="stat-sub">版本 {{ stat.version || '-' }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" class="stat-card">
          <div class="stat-label">签署率</div>
          <div class="stat-value primary">{{ signRateText }}</div>
          <div class="stat-sub">已签 / 应签</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="rows">
        <el-table-column label="用户">
          <template #default="{ row }">
            <div class="user-cell">
              <span class="user-name">{{ row.nickname || '-' }}</span>
              <span class="user-no">{{ row.studentNo || '-' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="agreementVersion" label="签署版本" />
        <el-table-column label="签署 IP">
          <template #default="{ row }">{{ row.clientIp || '-' }}</template>
        </el-table-column>
        <el-table-column label="签署时间">
          <template #default="{ row }">{{ formatTime(row.signedAt) }}</template>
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
import { computed, onMounted, reactive, ref } from 'vue'
import { agreementRecords, agreementStat } from '../../api/agreement'
import PageSkeleton from '../../components/PageSkeleton.vue'

const CODE_OPTIONS = [
  { value: 'USER_AGREEMENT', label: '用户服务协议' },
  { value: 'PRIVACY_POLICY', label: '隐私政策' },
  { value: 'RIDER_AGREEMENT', label: '骑手服务协议' }
]

const code = ref('USER_AGREEMENT')
const loading = ref(false)
const rows = ref([])
const total = ref(0)
const stat = ref({})
const query = reactive({ pageNum: 1, pageSize: 10 })

const isRider = computed(() => code.value === 'RIDER_AGREEMENT')
const signRateText = computed(() =>
  stat.value.signRate == null ? '-' : (stat.value.signRate * 100).toFixed(1) + '%'
)

onMounted(load)

async function load() {
  loading.value = true
  try {
    const [page, statData] = await Promise.all([
      agreementRecords({ code: code.value, pageNum: query.pageNum, pageSize: query.pageSize }),
      agreementStat(code.value)
    ])
    rows.value = page?.records || []
    total.value = Number(page?.total) || 0
    stat.value = statData || {}
  } finally {
    loading.value = false
  }
}

function codeText(value) {
  return CODE_OPTIONS.find((c) => c.value === value)?.label || value
}

function formatTime(value) {
  return String(value || '').replace('T', ' ').slice(0, 19)
}

function handleSearch() {
  query.pageNum = 1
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
</script>

<style scoped>
.pager {
  margin-top: 16px;
  justify-content: flex-end;
}

.stat-row {
  margin-bottom: 16px;
}

.stat-card {
  text-align: center;
}

.stat-label {
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.stat-value {
  margin-top: 6px;
  font-size: 28px;
  font-weight: 700;
  color: var(--el-text-color-primary);
}

.stat-value.primary {
  color: var(--el-color-primary);
}

.stat-sub {
  margin-top: 4px;
  font-size: 12px;
  color: var(--el-text-color-placeholder);
}

.user-cell {
  display: flex;
  flex-direction: column;
  line-height: 1.4;
}

.user-name {
  font-weight: 500;
}

.user-no {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}
</style>
