<template>
  <div>
    <page-skeleton v-if="loading && !rows.length" />
    <template v-else>
    <el-card shadow="never" class="search-card">
      <el-form inline @submit.prevent>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="query.timeRange"
            type="datetimerange"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width: 340px"
          />
        </el-form-item>
        <el-form-item label="操作人">
          <el-input
            v-model="query.operUsername"
            placeholder="学号"
            clearable
            style="width: 140px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="模块">
          <el-input
            v-model="query.module"
            placeholder="如 角色管理"
            clearable
            style="width: 140px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="query.type" clearable placeholder="全部" style="width: 120px">
            <el-option v-for="(label, value) in TYPE_TEXT" :key="value" :label="label" :value="value" />
          </el-select>
        </el-form-item>
        <el-form-item label="结果">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 100px">
            <el-option label="成功" :value="1" />
            <el-option label="失败" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="IP">
          <el-input
            v-model="query.ip"
            placeholder="操作IP"
            clearable
            style="width: 140px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button :loading="exporting" @click="handleExport">导出</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="rows">
        <el-table-column label="操作人" width="170">
          <template #default="{ row }">
            <div class="oper-user">
              <span>{{ row.nickname || '-' }}</span>
              <span class="oper-sub">{{ row.operUsername || '-' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="module" label="模块" width="110" show-overflow-tooltip />
        <el-table-column label="类型" width="110">
          <template #default="{ row }">
            <el-tag effect="plain" type="info">{{ typeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="140" show-overflow-tooltip />
        <el-table-column label="请求" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="req-method">{{ row.requestMethod }}</span> {{ row.requestUrl }}
          </template>
        </el-table-column>
        <el-table-column prop="ip" label="IP" width="130" show-overflow-tooltip />
        <el-table-column label="耗时" width="90" align="right">
          <template #default="{ row }">
            <span :class="row.costTime > 1000 ? 'cost-slow' : ''">{{ row.costTime }}ms</span>
          </template>
        </el-table-column>
        <el-table-column label="结果" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" effect="plain">
              {{ row.status === 1 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
          </template>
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

    <el-dialog v-model="detailVisible" title="日志详情" width="720px">
      <template v-if="detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="操作人">{{ detail.nickname || '-' }}（{{ detail.operUsername || '-' }}）</el-descriptions-item>
          <el-descriptions-item label="时间">{{ formatTime(detail.createdAt) }}</el-descriptions-item>
          <el-descriptions-item label="模块">{{ detail.module || '-' }}</el-descriptions-item>
          <el-descriptions-item label="类型">{{ typeText(detail.type) }}</el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">{{ detail.description || '-' }}</el-descriptions-item>
          <el-descriptions-item label="请求方式">{{ detail.requestMethod }}</el-descriptions-item>
          <el-descriptions-item label="IP">{{ detail.ip || '-' }}</el-descriptions-item>
          <el-descriptions-item label="请求URL" :span="2">{{ detail.requestUrl }}</el-descriptions-item>
          <el-descriptions-item label="耗时" :span="2">{{ detail.costTime }}ms</el-descriptions-item>
        </el-descriptions>
        <div class="detail-block">
          <div class="detail-title">请求参数（已脱敏）</div>
          <pre class="detail-pre">{{ prettyJson(detail.requestParams) || '（无）' }}</pre>
        </div>
        <div v-if="detail.errorMsg" class="detail-block">
          <div class="detail-title">异常信息</div>
          <pre class="detail-pre detail-error">{{ detail.errorMsg }}</pre>
        </div>
      </template>
    </el-dialog>
    </template>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { pageOperLogs, exportOperLogs } from '../../api/syslog'
import PageSkeleton from '../../components/PageSkeleton.vue'
import { ElMessage } from 'element-plus'

// 类型是类目不是风险态：一律中性灰标签，语义色只留给"结果"列
const TYPE_TEXT = {
  0: '其他',
  1: '新增',
  2: '修改',
  3: '删除',
  4: '审核',
  5: '状态流转',
  6: '权限分配',
  7: '导出'
}

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  timeRange: null,
  operUsername: '',
  module: '',
  type: null,
  status: null,
  ip: ''
})

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const exporting = ref(false)

const detailVisible = ref(false)
const detail = ref(null)

onMounted(() => {
  load()
})

function buildParams() {
  const params = {
    pageNum: query.pageNum,
    pageSize: query.pageSize,
    operUsername: query.operUsername || undefined,
    module: query.module || undefined,
    type: query.type ?? undefined,
    status: query.status ?? undefined,
    ip: query.ip || undefined
  }
  if (Array.isArray(query.timeRange) && query.timeRange.length === 2) {
    params.beginTime = query.timeRange[0] || undefined
    params.endTime = query.timeRange[1] || undefined
  }
  return params
}

function load() {
  loading.value = true
  pageOperLogs(buildParams())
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
  query.timeRange = null
  query.operUsername = ''
  query.module = ''
  query.type = null
  query.status = null
  query.ip = ''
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

async function handleExport() {
  exporting.value = true
  try {
    const params = buildParams()
    delete params.pageNum
    delete params.pageSize
    const blob = await exportOperLogs(params)
    // 后端业务异常（如超上限）会以 JSON 返回，需要读出来提示而不是当文件下载
    if (blob.type === 'application/json') {
      const body = JSON.parse(await blob.text())
      ElMessage.error(body.message || body.msg || '导出失败')
      return
    }
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `操作日志-${new Date().toISOString().slice(0, 19).replace(/[T:]/g, '-')}.xlsx`
    link.click()
    URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch {
    ElMessage.error('导出失败，请稍后重试')
  } finally {
    exporting.value = false
  }
}

function openDetail(row) {
  detail.value = row
  detailVisible.value = true
}

function typeText(type) {
  return TYPE_TEXT[type] ?? (type ?? '-')
}

function prettyJson(text) {
  if (!text) {
    return ''
  }
  try {
    return JSON.stringify(JSON.parse(text), null, 2)
  } catch {
    return text
  }
}

function formatTime(value) {
  return String(value || '').replace('T', ' ').slice(0, 19)
}
</script>

<style scoped>
.search-card {
  margin-bottom: 16px;
}

/* 操作人双行：昵称在上，学号在下（与工单页展示风格一致） */
.oper-user {
  display: flex;
  flex-direction: column;
  line-height: 1.4;
}

.oper-sub {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.req-method {
  font-weight: 600;
  margin-right: 4px;
}

/* 耗时超 1 秒给琥珀警示，正常墨色 */
.cost-slow {
  color: var(--warning);
  font-weight: 600;
}

.pager {
  margin-top: 16px;
  justify-content: flex-end;
}

.detail-block {
  margin-top: 16px;
}

.detail-title {
  font-weight: 600;
  margin-bottom: 8px;
}

.detail-pre {
  margin: 0;
  padding: 12px;
  background: var(--el-fill-color-light);
  border-radius: 6px;
  font-family: Consolas, Monaco, monospace;
  font-size: 12px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 260px;
  overflow: auto;
}

.detail-error {
  color: var(--danger);
}
</style>
