<template>
  <div>
    <page-skeleton v-if="loading && !rows.length" />
    <template v-else>
    <el-card shadow="never" class="search-card">
      <el-form inline @submit.prevent>
        <el-form-item label="协议">
          <el-select v-model="query.code" clearable placeholder="全部协议" style="width: 200px" @change="handleSearch">
            <el-option v-for="c in CODE_OPTIONS" :key="c.value" :label="c.label" :value="c.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" plain @click="openCreate">新建草稿</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="rows">
        <el-table-column label="协议" width="150">
          <template #default="{ row }">{{ codeText(row.code) }}</template>
        </el-table-column>
        <el-table-column prop="version" label="版本" width="90" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success" effect="plain">已发布</el-tag>
            <el-tag v-else-if="row.status === 0" type="warning" effect="plain">草稿</el-tag>
            <el-tag v-else type="info" effect="plain">已下线</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="更新时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openView(row)">查看</el-button>
            <el-button v-if="row.status === 0" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="row.status === 0" link type="primary" @click="handlePublish(row)">发布</el-button>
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

    <!-- 查看（只读渲染） -->
    <el-dialog v-model="viewVisible" :title="viewRow.title" width="720px" top="6vh">
      <div class="doc-body" v-html="viewHtml" />
    </el-dialog>

    <!-- 新建 / 编辑草稿 -->
    <el-dialog
      v-model="editVisible"
      :title="form.id ? '编辑草稿' : '新建草稿'"
      width="760px"
      top="6vh"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="协议" prop="code">
          <el-select v-model="form.code" :disabled="!!form.id" placeholder="选择协议" style="width: 260px">
            <el-option v-for="c in CODE_OPTIONS" :key="c.value" :label="c.label" :value="c.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" maxlength="128" placeholder="如 用户服务协议" />
        </el-form-item>
        <el-form-item label="协议内容" prop="content">
          <div class="editor-wrap">
            <div class="editor-toolbar">
              <el-radio-group v-model="editMode" size="small">
                <el-radio-button label="edit">编辑</el-radio-button>
                <el-radio-button label="preview">预览</el-radio-button>
              </el-radio-group>
              <span class="editor-tip">Markdown 格式，支持标题 / 列表 / 表格 / 加粗</span>
            </div>
            <el-input
              v-show="editMode === 'edit'"
              v-model="form.content"
              type="textarea"
              :rows="16"
              placeholder="粘贴或输入协议 Markdown 正文"
            />
            <div v-show="editMode === 'preview'" class="doc-body editor-preview">
              {{ form.content ? '' : '暂无内容' }}
              <template v-if="form.content">
                <div v-html="editHtml" />
              </template>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存草稿</el-button>
      </template>
    </el-dialog>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import PageSkeleton from '../../components/PageSkeleton.vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { agreementPage, agreementPublish, agreementSave } from '../../api/agreement'
import { mdToHtml } from '../../utils/md'

const CODE_OPTIONS = [
  { value: 'USER_AGREEMENT', label: '用户服务协议' },
  { value: 'PRIVACY_POLICY', label: '隐私政策' },
  { value: 'RIDER_AGREEMENT', label: '骑手服务协议' }
]

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, code: null })

const viewVisible = ref(false)
const viewRow = ref({})
const editVisible = ref(false)
const editMode = ref('edit')
const saving = ref(false)
const formRef = ref(null)
const form = reactive({ id: null, code: '', title: '', content: '' })

const viewHtml = computed(() => mdToHtml(viewRow.value.content))
const editHtml = computed(() => mdToHtml(form.content))

const rules = {
  code: [{ required: true, message: '请选择协议', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入协议内容', trigger: 'blur' }]
}

onMounted(load)

async function load() {
  loading.value = true
  try {
    const data = await agreementPage({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      code: query.code || undefined
    })
    rows.value = data?.records || []
    total.value = Number(data?.total) || 0
  } finally {
    loading.value = false
  }
}

function codeText(code) {
  return CODE_OPTIONS.find((c) => c.value === code)?.label || code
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

function openView(row) {
  viewRow.value = row
  viewVisible.value = true
}

function openCreate() {
  Object.assign(form, { id: null, code: '', title: '', content: '' })
  editMode.value = 'edit'
  editVisible.value = true
}

function openEdit(row) {
  Object.assign(form, { id: row.id, code: row.code, title: row.title, content: row.content })
  editMode.value = 'edit'
  editVisible.value = true
}

async function handleSave() {
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  saving.value = true
  try {
    await agreementSave({ id: form.id || undefined, code: form.code, title: form.title, content: form.content })
    ElMessage.success('草稿已保存')
    editVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function handlePublish(row) {
  try {
    await ElMessageBox.confirm(
      `确认发布《${row.title}》（${row.version}）？发布后用户端将按新版本要求用户签署。`,
      '发布确认',
      { type: 'warning' }
    )
  } catch (e) {
    return
  }
  await agreementPublish(row.id)
  ElMessage.success('已发布')
  load()
}
</script>

<style scoped>
.pager {
  margin-top: 16px;
  justify-content: flex-end;
}

.editor-wrap {
  width: 100%;
}

.editor-toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.editor-tip {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.editor-preview {
  min-height: 320px;
  max-height: 420px;
  overflow: auto;
  padding: 12px 16px;
  border: 1px solid var(--el-border-color);
  border-radius: 4px;
  background: var(--el-fill-color-light);
}

/* 协议排版（查看/预览共用） */
.doc-body {
  max-height: 65vh;
  overflow: auto;
  line-height: 1.75;
  color: var(--el-text-color-primary);
}

.doc-body :deep(h1) {
  font-size: 20px;
  font-weight: 700;
  margin: 24px 0 12px;
}

.doc-body :deep(h2) {
  font-size: 17px;
  font-weight: 600;
  margin: 20px 0 10px;
}

.doc-body :deep(h3),
.doc-body :deep(h4) {
  font-size: 15px;
  font-weight: 600;
  margin: 16px 0 8px;
}

.doc-body :deep(p) {
  margin: 8px 0;
  font-size: 14px;
}

.doc-body :deep(strong) {
  color: var(--el-color-primary);
}

.doc-body :deep(ul),
.doc-body :deep(ol) {
  padding-left: 22px;
  margin: 8px 0;
}

.doc-body :deep(li) {
  margin: 4px 0;
  font-size: 14px;
}

.doc-body :deep(blockquote) {
  margin: 10px 0;
  padding: 8px 14px;
  border-left: 3px solid var(--el-color-primary-light-7);
  background: var(--el-fill-color-light);
  border-radius: 4px;
  font-size: 13px;
}

.doc-body :deep(hr) {
  border: none;
  border-top: 1px solid var(--el-border-color-lighter);
  margin: 18px 0;
}

.doc-body :deep(table) {
  width: 100%;
  border-collapse: collapse;
  margin: 10px 0;
  font-size: 13px;
}

.doc-body :deep(th),
.doc-body :deep(td) {
  border: 1px solid var(--el-border-color-lighter);
  padding: 6px 10px;
  text-align: left;
}

.doc-body :deep(th) {
  background: var(--el-fill-color-light);
  font-weight: 600;
}
</style>
