<template>
  <div>
    <page-skeleton v-if="loading && !rows.length" />
    <template v-else>
    <el-card shadow="never" class="search-card">
      <el-form inline @submit.prevent>
        <el-form-item label="标题">
          <el-input v-model="query.keyword" clearable placeholder="标题" style="width: 200px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="query.type" clearable placeholder="全部类型" style="width: 150px">
            <el-option v-for="t in TYPE_OPTIONS" :key="t.value" :label="t.label" :value="t.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部状态" style="width: 150px">
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
            <el-option label="已下线" :value="2" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" plain @click="openCreate">新建公告</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="rows">
        <el-table-column label="类型" width="110">
          <template #default="{ row }">
            <span class="type-tag" :class="'t' + row.type">{{ typeText(row.type) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success" effect="plain">已发布</el-tag>
            <el-tag v-else-if="row.status === 0" type="warning" effect="plain">草稿</el-tag>
            <el-tag v-else type="info" effect="plain">已下线</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="置顶" width="80">
          <template #default="{ row }">
            <el-switch :model-value="row.top" :loading="row.topLoading" @change="handleTopChange(row)" />
          </template>
        </el-table-column>
        <el-table-column label="发布时间" width="170">
          <template #default="{ row }">{{ formatTime(row.publishTime) }}</template>
        </el-table-column>
        <el-table-column label="更新时间" width="170">
          <template #default="{ row }">{{ formatTime(row.updatedAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="230" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openView(row)">查看</el-button>
            <el-button v-if="row.status === 0" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="row.status !== 1" link type="primary" @click="handlePublish(row)">
              {{ row.status === 0 ? '发布' : '重新发布' }}
            </el-button>
            <el-button v-if="row.status === 1" link type="warning" @click="handleOffline(row)">下线</el-button>
            <el-button v-if="row.status === 0" link type="danger" @click="handleDelete(row)">删除</el-button>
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

    <!-- 查看（只读渲染，正文走 C 端免登录详情接口） -->
    <el-dialog v-model="viewVisible" :title="viewRow.title" width="720px" top="6vh">
      <div class="doc-body" v-html="viewHtml" />
    </el-dialog>

    <!-- 新建 / 编辑草稿 -->
    <el-dialog
      v-model="editVisible"
      :title="form.id ? '编辑公告' : '新建公告'"
      width="760px"
      top="6vh"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="类型" prop="type">
          <el-select v-model="form.type" placeholder="选择类型" style="width: 200px">
            <el-option v-for="t in TYPE_OPTIONS" :key="t.value" :label="t.label" :value="t.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" maxlength="128" placeholder="公告标题，将展示在 C 端首页播报条与公告列表" />
        </el-form-item>
        <el-form-item label="公告内容" prop="content">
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
              placeholder="粘贴或输入公告 Markdown 正文"
            />
            <div v-show="editMode === 'preview'" class="doc-body editor-preview">
              <template v-if="form.content">
                <div v-html="editHtml" />
              </template>
              <span v-else>暂无内容</span>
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
import {
  getNoticeDetail,
  noticeAdminPage,
  noticeDelete,
  noticeOffline,
  noticePublish,
  noticeSave,
  noticeToggleTop,
  noticeUpdate
} from '../../api/notice'
import { mdToHtml } from '../../utils/md'

const TYPE_OPTIONS = [
  { value: 1, label: '系统公告' },
  { value: 2, label: '版本更新' },
  { value: 3, label: '活动' },
  { value: 0, label: '其他' }
]

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', type: null, status: null })

const viewVisible = ref(false)
const viewRow = ref({})
const viewHtml = ref('')
const editVisible = ref(false)
const editMode = ref('edit')
const saving = ref(false)
const formRef = ref(null)
const form = reactive({ id: null, type: null, title: '', content: '' })

const editHtml = computed(() => mdToHtml(form.content))

const rules = {
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }]
}

onMounted(load)

async function load() {
  loading.value = true
  try {
    const data = await noticeAdminPage({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      keyword: query.keyword || undefined,
      type: query.type ?? undefined,
      status: query.status ?? undefined
    })
    rows.value = data?.records || []
    total.value = Number(data?.total) || 0
  } finally {
    loading.value = false
  }
}

function typeText(type) {
  return TYPE_OPTIONS.find((t) => t.value === type)?.label || '未知'
}

function formatTime(value) {
  return String(value || '').replace('T', ' ').slice(0, 19) || '-'
}

function handleSearch() {
  query.pageNum = 1
  load()
}

// 重置：清空筛选并立即回到全量列表
function handleReset() {
  query.keyword = ''
  query.type = null
  query.status = null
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

async function openView(row) {
  viewRow.value = row
  viewVisible.value = true
  viewHtml.value = ''
  const detail = await getNoticeDetail(row.id)
  viewHtml.value = mdToHtml(detail?.content || '')
}

function openCreate() {
  Object.assign(form, { id: null, type: null, title: '', content: '' })
  editMode.value = 'edit'
  editVisible.value = true
}

function openEdit(row) {
  Object.assign(form, { id: row.id, type: row.type, title: row.title, content: row.content })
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
    const payload = { type: form.type, title: form.title, content: form.content }
    if (form.id) {
      await noticeUpdate(form.id, payload)
      ElMessage.success('公告已更新')
    } else {
      await noticeSave(payload)
      ElMessage.success('草稿已保存')
    }
    editVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function handlePublish(row) {
  try {
    await ElMessageBox.confirm(
      `确认发布《${row.title}》？发布后将在 C 端首页播报条与公告列表展示。`,
      '发布确认',
      { type: 'warning' }
    )
  } catch (e) {
    return
  }
  await noticePublish(row.id)
  ElMessage.success('已发布')
  load()
}

async function handleOffline(row) {
  try {
    await ElMessageBox.confirm(
      `确认下线《${row.title}》？下线后 C 端立即不可见，可重新发布。`,
      '下线确认',
      { type: 'warning' }
    )
  } catch (e) {
    return
  }
  await noticeOffline(row.id)
  ElMessage.success('已下线')
  load()
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确认删除草稿《${row.title}》？删除后不可恢复。`,
      '删除确认',
      { type: 'warning' }
    )
  } catch (e) {
    return
  }
  await noticeDelete(row.id)
  ElMessage.success('已删除')
  load()
}

// 置顶开关：与用户管理/AI 配置同款交互（confirm 确认 + 失败回滚）
async function handleTopChange(row) {
  const next = !row.top
  const tip = next ? '置顶后该公告将排在 C 端公告列表最前。' : '取消置顶后按发布时间排序。'
  try {
    await ElMessageBox.confirm(`${tip}确认${next ? '置顶' : '取消置顶'}《${row.title}》？`, '置顶确认', {
      type: 'warning'
    })
  } catch (e) {
    return
  }
  row.topLoading = true
  try {
    await noticeToggleTop(row.id, next)
    row.top = next
    ElMessage.success(next ? '已置顶' : '已取消置顶')
  } finally {
    row.topLoading = false
  }
}
</script>

<style scoped>
.pager {
  margin-top: 16px;
  justify-content: flex-end;
}

.type-tag {
  display: inline-block;
  font-size: 12px;
  line-height: 1;
  padding: 5px 10px;
  border-radius: 4px;
}

/* 类型标签配色：与 C 端公告页一致 */
.type-tag.t1 {
  color: var(--brand);
  background: var(--brand-weak);
}

.type-tag.t2 {
  color: var(--success);
  background: var(--success-weak);
}

.type-tag.t3 {
  color: var(--warning);
  background: var(--warning-weak);
}

.type-tag.t0 {
  color: var(--info);
  background: var(--info-weak);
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

/* 公告排版（查看/预览共用） */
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
