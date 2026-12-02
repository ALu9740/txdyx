<template>
  <div>
    <page-skeleton v-if="loading && !rows.length" />
    <template v-else>
    <el-card shadow="never" class="search-card">
      <el-form inline @submit.prevent>
        <el-form-item label="用户">
          <el-input
            v-model="query.keyword"
            placeholder="昵称 / 学号"
            clearable
            style="width: 170px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="处理人">
          <el-input
            v-model="query.handler"
            placeholder="昵称 / 学号"
            clearable
            style="width: 170px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 140px">
            <el-option
              v-for="(text, value) in STATUS_TEXT"
              :key="value"
              :label="text"
              :value="Number(value)"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button :icon="Refresh" circle @click="load" />
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="rows">
        <el-table-column prop="id" label="工单号" width="180" />
        <el-table-column label="用户" min-width="150">
          <template #default="{ row }">
            <div class="user-cell">
              <span>{{ row.nickname || '-' }}</span>
              <span class="sub">{{ row.studentNo || '-' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="诉求" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.lastRemark">{{ row.lastRemark }}</span>
            <span v-else class="sub">（用户未留言）</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="STATUS_TAG[row.status] || 'info'" effect="plain">
              {{ STATUS_TEXT[row.status] || row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="提交时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="处理人" width="110">
          <template #default="{ row }">
            <div v-if="row.handlerName" class="user-cell">
              <span>{{ row.handlerName }}</span>
              <span class="sub">{{ row.handlerStudentNo || '-' }}</span>
            </div>
            <span v-else class="sub">-</span>
          </template>
        </el-table-column>
        <el-table-column label="最近处理" width="170">
          <template #default="{ row }">{{ row.handledAt ? formatTime(row.handledAt) : '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">处理</el-button>
            <el-button v-if="row.status !== 2" link type="danger" @click="handleClose(row)">关闭</el-button>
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

    <!-- 工单处理：对话 + 回复 -->
    <el-dialog
      v-model="detailVisible"
      :title="`工单 #${current?.id} · ${current?.nickname || ''}（${current?.studentNo || '-'}）`"
      width="720px"
      destroy-on-close
      @closed="onDetailClosed"
    >
      <div ref="convBox" class="conv-box">
        <div
          v-for="(m, i) in conv"
          :key="i"
          class="conv-item"
          :class="{ mine: m.role === 'assistant' }"
        >
          <div class="conv-bubble">
            <div class="conv-meta">
              <el-tag
                v-if="m.role === 'assistant' && m.sender === 'ADMIN'"
                type="primary"
                size="small"
                effect="dark"
              >人工</el-tag>
              <span v-else-if="m.role === 'assistant'" class="sub">AI</span>
              <span class="sub">{{ formatTime(m.createdAt) }}</span>
            </div>
            <div class="conv-content">{{ m.content }}</div>
          </div>
        </div>
        <div v-if="!conv.length" class="conv-empty">该用户暂无对话记录</div>
      </div>
      <div class="reply-bar">
        <el-input
          v-model="replyDraft"
          type="textarea"
          :rows="2"
          maxlength="500"
          show-word-limit
          placeholder="以人工客服身份回复用户（会实时出现在 C 端聊天页）"
          @keyup.enter.exact.prevent="handleReply"
        />
        <div class="reply-actions">
          <el-button
            v-if="current && current.status !== 2"
            type="danger"
            plain
            :loading="closing"
            @click="handleClose(current)"
          >关闭工单</el-button>
          <el-button
            type="primary"
            :loading="replying"
            :disabled="!replyDraft.trim()"
            @click="handleReply"
          >发送回复</el-button>
        </div>
      </div>
    </el-dialog>
    </template>
  </div>
</template>

<script setup>
import { nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import PageSkeleton from '../../components/PageSkeleton.vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { aiManualClose, aiManualMessages, aiManualPage, aiManualReply } from '../../api/ai'

const STATUS_TEXT = {
  0: '待介入',
  1: '处理中',
  2: '已关闭'
}

const STATUS_TAG = {
  0: 'danger',
  1: 'warning',
  2: 'info'
}

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  handler: '',
  status: null
})

const rows = ref([])
const total = ref(0)
const loading = ref(false)

onMounted(() => {
  load()
})

function load() {
  loading.value = true
  aiManualPage(query)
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
  query.handler = ''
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

/* ---------- 工单详情 ---------- */
const detailVisible = ref(false)
const current = ref(null)
const conv = ref([])
const convBox = ref(null)
const replyDraft = ref('')
const replying = ref(false)
const closing = ref(false)

function openDetail(row) {
  current.value = row
  replyDraft.value = ''
  conv.value = []
  detailVisible.value = true
  aiManualMessages(row.id)
    .then((list) => {
      conv.value = list || []
      scrollConv()
    })
    .catch(() => {})
  startConvPolling()
}

/* ---------- 对话框打开期间轮询：新消息自动出现，无需重新点"处理" ---------- */
const CONV_POLL_INTERVAL = 8000
let convTimer = null

function startConvPolling() {
  stopConvPolling()
  convTimer = setInterval(pollConv, CONV_POLL_INTERVAL)
}

function stopConvPolling() {
  if (convTimer) {
    clearInterval(convTimer)
    convTimer = null
  }
}

function onDetailClosed() {
  stopConvPolling()
  current.value = null
}

async function pollConv() {
  const ticket = current.value
  if (!ticket || !detailVisible.value) {
    stopConvPolling()
    return
  }
  try {
    const list = (await aiManualMessages(ticket.id)) || []
    // 有新消息（含对方管理员回复 / 用户追问）才替换并滚底，避免频繁重渲染
    if (list.length !== conv.value.length) {
      conv.value = list
      scrollConv()
    }
  } catch (e) {
    // 单次失败忽略，下一轮重试
  }
}

onBeforeUnmount(() => {
  stopConvPolling()
})

function scrollConv() {
  nextTick(() => {
    if (convBox.value) {
      convBox.value.scrollTop = convBox.value.scrollHeight
    }
  })
}

function handleReply() {
  const content = replyDraft.value.trim()
  if (!content || replying.value || !current.value) return
  replying.value = true
  aiManualReply(current.value.id, content)
    .then(() => {
      conv.value.push({
        role: 'assistant',
        sender: 'ADMIN',
        content,
        createdAt: new Date().toISOString().replace('T', ' ').slice(0, 19)
      })
      replyDraft.value = ''
      // 本地同步状态：待介入 → 处理中
      if (current.value.status === 0) {
        current.value.status = 1
      }
      const row = rows.value.find((r) => r.id === current.value.id)
      if (row && row.status === 0) {
        row.status = 1
      }
      scrollConv()
    })
    .catch(() => {})
    .finally(() => {
      replying.value = false
    })
}

function handleClose(row) {
  if (!row) return
  ElMessageBox.confirm(
    `确定关闭工单 #${row.id} 吗？关闭后用户需重新提交才能再次转人工。`,
    '提示',
    { type: 'warning' }
  )
    .then(() => {
      closing.value = true
      return aiManualClose(row.id)
    })
    .then(() => {
      ElMessage.success('工单已关闭')
      const target = rows.value.find((r) => r.id === row.id)
      if (target) target.status = 2
      if (current.value && current.value.id === row.id) {
        current.value.status = 2
        detailVisible.value = false
      }
      load()
    })
    .catch(() => {})
    .finally(() => {
      closing.value = false
    })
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

.sub {
  font-size: 12px;
  color: var(--ink-3);
}

/* 对话区 */
.conv-box {
  height: 380px;
  overflow-y: auto;
  padding: 12px;
  background: var(--frame);
  border-radius: 8px;
}

.conv-item {
  display: flex;
  margin-bottom: 12px;
}

.conv-item.mine {
  justify-content: flex-end;
}

.conv-bubble {
  max-width: 75%;
  background: var(--sheet);
  border-radius: 10px;
  padding: 10px 14px;
}

.conv-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.conv-content {
  font-size: 14px;
  line-height: 1.7;
  color: var(--ink);
  white-space: pre-wrap;
  word-break: break-all;
}

.conv-empty {
  text-align: center;
  color: var(--ink-3);
  padding: 40px 0;
  font-size: 13px;
}

.reply-bar {
  margin-top: 16px;
}

.reply-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 10px;
}

.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
