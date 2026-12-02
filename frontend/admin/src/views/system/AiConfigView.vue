<template>
  <div>
    <page-skeleton v-if="loading && !rows.length" />
    <template v-else>
    <el-card shadow="never" class="search-card">
      <el-form inline @submit.prevent>
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="模型标识 / 展示名称"
            clearable
            style="width: 220px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" plain @click="openCreate">新增模型</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="rows">
        <el-table-column prop="modelName" label="模型标识" width="140">
          <template #default="{ row }">
            <span class="model-name">{{ row.modelName }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="displayName" label="展示名称" min-width="170" show-overflow-tooltip />
        <el-table-column label="API Key" width="130">
          <template #default="{ row }">
            <span v-if="row.apiKeyMask" class="key-text">{{ row.apiKeyMask }}</span>
            <span v-else class="key-empty">未配置</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 0"
              :loading="row.statusLoading"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="默认" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.isDefault === 1" type="primary" effect="plain">默认</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">{{ row.remark || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="primary" @click="handleTest(row)">测试</el-button>
            <el-button v-if="row.isDefault !== 1" link type="primary" @click="handleSetDefault(row)">
              设为默认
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

    <!-- 新增 / 编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="form.id ? '编辑模型' : '新增模型'"
      width="520px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="模型标识" prop="modelName">
          <el-input v-model="form.modelName" placeholder="如 qwen-3.8flash" />
        </el-form-item>
        <el-form-item label="展示名称" prop="displayName">
          <el-input v-model="form.displayName" placeholder="如 通义千问 Flash" />
        </el-form-item>
        <el-form-item label="API Key" prop="apiKey">
          <el-input
            v-model="form.apiKey"
            type="password"
            show-password
            :placeholder="form.id ? '留空表示不修改' : '请输入 API Key'"
          />
        </el-form-item>
        <el-form-item label="兼容端点" prop="baseUrl">
          <el-input v-model="form.baseUrl" placeholder="如：https://dashscope.aliyuncs.com/compatible-mode/v1" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="2" maxlength="256" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
    </template>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import PageSkeleton from '../../components/PageSkeleton.vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  aiConfigPage,
  aiConfigSave,
  aiConfigSetDefault,
  aiConfigTest,
  aiConfigUpdateStatus
} from '../../api/ai'

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: ''
})

const rows = ref([])
const total = ref(0)
const loading = ref(false)

onMounted(() => {
  load()
})

function load() {
  loading.value = true
  aiConfigPage(query)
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

/* ---------- 新增 / 编辑 ---------- */
const dialogVisible = ref(false)
const saving = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  modelName: '',
  displayName: '',
  apiKey: '',
  baseUrl: '',
  remark: ''
})

const rules = {
  modelName: [{ required: true, message: '请输入模型标识', trigger: 'blur' }],
  displayName: [{ required: true, message: '请输入展示名称', trigger: 'blur' }]
}

function openCreate() {
  Object.assign(form, {
    id: null,
    modelName: '',
    displayName: '',
    apiKey: '',
    baseUrl: '',
    remark: ''
  })
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, {
    id: row.id,
    modelName: row.modelName,
    displayName: row.displayName,
    apiKey: '',
    baseUrl: row.baseUrl,
    remark: row.remark || ''
  })
  dialogVisible.value = true
}

function handleSave() {
  formRef.value.validate((valid) => {
    if (!valid) return
    saving.value = true
    const payload = { ...form }
    if (!payload.apiKey) delete payload.apiKey
    if (!payload.baseUrl) delete payload.baseUrl
    aiConfigSave(payload)
      .then(() => {
        ElMessage.success('保存成功')
        dialogVisible.value = false
        load()
      })
      .catch(() => {})
      .finally(() => {
        saving.value = false
      })
  })
}

/* ---------- 测试 / 默认 / 启停 ---------- */
const testingId = ref(null)

function handleTest(row) {
  testingId.value = row.id
  const tip = ElMessage({
    message: '正在调用模型测试连通性，请稍候...',
    type: 'info',
    duration: 0
  })
  aiConfigTest(row.id)
    .then((msg) => {
      ElMessage.success(msg || '连通成功')
    })
    .catch(() => {})
    .finally(() => {
      tip.close()
      testingId.value = null
    })
}

function handleSetDefault(row) {
  aiConfigSetDefault(row.id)
    .then(() => {
      ElMessage.success(`已将「${row.displayName}」设为默认模型`)
      load()
    })
    .catch(() => {})
}

async function handleStatusChange(row) {
  const target = row.status === 0 ? 1 : 0
  const action = target === 0 ? '启用' : '停用'
  try {
    await ElMessageBox.confirm(`确定要${action}「${row.displayName}」吗？`, '提示', { type: 'warning' })
  } catch {
    return
  }
  row.statusLoading = true
  try {
    await aiConfigUpdateStatus(row.id, target)
    row.status = target
    ElMessage.success(`${action}成功`)
  } catch (e) {
    // 失败提示已由 request 层统一弹出
  } finally {
    row.statusLoading = false
  }
}
</script>

<style scoped>
.search-card {
  margin-bottom: 16px;
}

.model-name {
  font-family: 'JetBrains Mono', Consolas, monospace;
  font-size: 13px;
}

.key-text {
  font-family: 'JetBrains Mono', Consolas, monospace;
  font-size: 13px;
  color: var(--ink-2);
}

.key-empty {
  color: var(--warning);
  font-size: 13px;
}

.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
