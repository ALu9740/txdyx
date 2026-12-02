<template>
  <div>
    <page-skeleton v-if="loading && !rows.length" />
    <template v-else>
    <el-card shadow="never" class="search-card">
      <el-form inline @submit.prevent>
        <el-form-item label="风险类型">
          <el-select v-model="query.riskType" clearable placeholder="全部" style="width: 150px">
            <el-option
              v-for="(text, value) in TYPE_TEXT"
              :key="value"
              :label="text"
              :value="value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 120px">
            <el-option label="待处理" :value="0" />
            <el-option label="已忽略" :value="1" />
            <el-option label="已处置" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" plain :loading="scanning" @click="handleScan">
            立即扫描
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="rows">
        <el-table-column label="风险类型" width="110">
          <template #default="{ row }">
            <el-tag :type="typeTagType(row.riskType)" effect="plain">
              {{ typeText(row.riskType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="主体用户" min-width="150">
          <template #default="{ row }">
            <div class="user-cell">
              <span>{{ row.nickname || '-' }}</span>
              <span class="sub">{{ row.studentNo || '-' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="关联用户" min-width="150">
          <template #default="{ row }">
            <div v-if="row.relatedUserId" class="user-cell">
              <span>{{ row.relatedNickname || '-' }}</span>
              <span class="sub">{{ row.relatedStudentNo || '-' }}</span>
            </div>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="detail" label="风险描述" min-width="260" show-overflow-tooltip />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" effect="plain">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="触发时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="处理人" width="110">
          <template #default="{ row }">
            <div v-if="row.handlerName" class="user-cell">
              <span>{{ row.handlerName }}</span>
              <span class="sub">{{ row.handlerStudentNo || '-' }}</span>
            </div>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="处理备注" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.handleRemark">{{ row.handleRemark }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :loading="readingId === row.id" @click="handleAiRead(row)">
              AI 解读
            </el-button>
            <el-button v-if="row.status === 0" link type="primary" @click="openHandle(row)">
              处理
            </el-button>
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

    <!-- 处理对话框 -->
    <el-dialog v-model="handleVisible" title="处理风险告警" width="480px" destroy-on-close>
      <div class="handle-detail">{{ current?.detail }}</div>
      <el-form label-width="80px" style="margin-top: 16px">
        <el-form-item label="处理动作">
          <el-radio-group v-model="handleForm.status">
            <el-radio :value="2">已处置</el-radio>
            <el-radio :value="1">已忽略</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="处理备注">
          <el-input
            v-model="handleForm.handleRemark"
            type="textarea"
            :rows="3"
            maxlength="256"
            show-word-limit
            placeholder="如：已联系双方核实 / 已禁用相关账号"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleVisible = false">取消</el-button>
        <el-button type="primary" :loading="handling" @click="confirmHandle">确定</el-button>
      </template>
    </el-dialog>

    <!-- AI 解读结果 -->
    <el-dialog v-model="readVisible" title="AI 风险解读" width="520px">
      <div class="read-level">
        <span class="read-label">风险等级</span>
        <el-tag :type="levelTagType(readResult.level)" effect="dark">
          {{ readResult.level || '中' }}
        </el-tag>
      </div>
      <div class="read-detail">{{ current?.detail }}</div>
      <div class="read-advice">{{ readResult.advice }}</div>
    </el-dialog>
    </template>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { aiRiskHandle, aiRiskPage, aiRiskRead, aiRiskScan } from '../../api/ai'
import PageSkeleton from '../../components/PageSkeleton.vue'

const TYPE_TEXT = {
  BATCH_REGISTER: '批量注册',
  HIGH_CANCEL: '高频取消',
  FAKE_ORDER: '互接刷单',
  WALLET_LOOP: '资金闭环'
}

const STATUS_TEXT = {
  0: '待处理',
  1: '已忽略',
  2: '已处置'
}

const STATUS_TAG = {
  0: 'danger',
  1: 'info',
  2: 'success'
}

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  riskType: '',
  status: null
})

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const scanning = ref(false)

onMounted(() => {
  load()
})

function load() {
  loading.value = true
  aiRiskPage(query)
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
  query.riskType = ''
  query.status = null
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

/* ---------- 扫描 ---------- */
function handleScan() {
  scanning.value = true
  aiRiskScan()
    .then((msg) => {
      ElMessage.success(msg || '扫描完成')
      query.pageNum = 1
      load()
    })
    .catch(() => {})
    .finally(() => {
      scanning.value = false
    })
}

/* ---------- 处理 ---------- */
const handleVisible = ref(false)
const handling = ref(false)
const current = ref(null)
const handleForm = reactive({
  status: 2,
  handleRemark: ''
})

function openHandle(row) {
  current.value = row
  handleForm.status = 2
  handleForm.handleRemark = ''
  handleVisible.value = true
}

function confirmHandle() {
  handling.value = true
  aiRiskHandle(current.value.id, handleForm.status, handleForm.handleRemark)
    .then(() => {
      ElMessage.success('处理成功')
      handleVisible.value = false
      load()
    })
    .catch(() => {})
    .finally(() => {
      handling.value = false
    })
}

/* ---------- AI 解读 ---------- */
const readVisible = ref(false)
const readingId = ref(null)
const readResult = reactive({
  level: '',
  advice: ''
})

function handleAiRead(row) {
  current.value = row
  readingId.value = row.id
  readResult.level = ''
  readResult.advice = ''
  aiRiskRead(row.id)
    .then((res) => {
      readResult.level = res?.level || '中'
      readResult.advice = res?.advice || '暂无建议'
      readVisible.value = true
    })
    .catch(() => {})
    .finally(() => {
      readingId.value = null
    })
}

/* ---------- 文案 ---------- */
function typeText(type) {
  return TYPE_TEXT[type] || type || '-'
}

// 类型是类目：一律中性灰，语义色只留给"状态"
function typeTagType() {
  return 'info'
}

function statusText(status) {
  return STATUS_TEXT[status] || '-'
}

function statusTagType(status) {
  return STATUS_TAG[status] || 'info'
}

function levelTagType(level) {
  if (level === '高') return 'danger'
  if (level === '低') return 'success'
  return 'warning'
}

function formatTime(value) {
  return String(value || '').replace('T', ' ').slice(0, 19)
}
</script>

<style scoped>
.search-card {
  margin-bottom: 16px;
}

.user-cell {
  display: flex;
  flex-direction: column;
  line-height: 1.5;
}

.user-cell .sub {
  font-size: 12px;
  color: var(--ink-3);
}

.handle-detail,
.read-detail {
  padding: 12px 16px;
  border-radius: 8px;
  background: var(--sheet-2);
  color: var(--ink-2);
  font-size: 13px;
  line-height: 1.6;
}

.read-level {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.read-label {
  font-size: 14px;
  color: var(--ink);
  font-weight: 600;
}

.read-advice {
  margin-top: 12px;
  padding: 14px 16px;
  border: 1px solid var(--sheet-edge);
  border-radius: 8px;
  font-size: 14px;
  line-height: 1.8;
  color: var(--ink);
}

.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
