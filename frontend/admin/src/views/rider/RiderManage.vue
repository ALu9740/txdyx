<template>
  <div>
    <page-skeleton v-if="loading && !rows.length" />
    <template v-else>
    <el-card class="search-card">
      <el-form inline>
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="姓名 / 学号 / 昵称"
            clearable
            style="width: 200px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="审核状态">
          <el-select v-model="query.auditStatus" clearable placeholder="全部" style="width: 120px">
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已驳回" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="骑手状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 120px">
            <el-option label="正常" :value="0" />
            <el-option label="禁用" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table v-loading="loading" :data="rows">
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="nickname" label="昵称" min-width="100" show-overflow-tooltip />
        <el-table-column prop="realName" label="真实姓名" width="100" />
        <el-table-column label="学生证" width="90">
          <template #default="{ row }">
            <el-image
              v-if="row.idCardPhoto"
              class="idcard-thumb img-in"
              :src="row.idCardPhoto"
              :preview-src-list="[row.idCardPhoto]"
              preview-teleported
              fit="cover"
              @load="onImgLoaded"
            />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="creditScore" label="信用分" width="90" align="center" />
        <el-table-column prop="acceptCount" label="接单数" width="90" align="center" />
        <el-table-column label="审核状态" width="100">
          <template #default="{ row }">
            <el-tag :type="auditTagType(row.auditStatus)" effect="plain">
              {{ auditText(row.auditStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="auditUserName" label="审核人" width="110">
          <template #default="{ row }">{{ row.auditUserName || '-' }}</template>
        </el-table-column>
        <el-table-column label="驳回原因" min-width="120" show-overflow-tooltip>
          <template #default="{ row }">{{ row.auditRemark || '-' }}</template>
        </el-table-column>
        <el-table-column label="申请时间" width="170">
          <template #default="{ row }">{{ formatTime(row.applicationTime) }}</template>
        </el-table-column>
        <el-table-column label="审核时间" width="170">
          <template #default="{ row }">{{ formatTime(row.auditTime) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-switch
              v-if="row.auditStatus === 1"
              :model-value="row.status === 0"
              :loading="row.statusLoading"
              @change="handleStatusChange(row)"
            />
            <span v-else class="op-disabled">-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <template v-if="row.auditStatus === 0">
              <el-button link type="success" @click="handleApprove(row)">通过</el-button>
              <el-button link type="danger" @click="openRejectDialog(row)">驳回</el-button>
            </template>
            <span v-else class="op-disabled">-</span>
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

    <el-dialog v-model="rejectDialogVisible" title="驳回申请" width="460px">
      <el-alert
        :title="`驳回「${rejectDialog.realName || rejectDialog.nickname}」的骑手申请`"
        type="warning"
        :closable="false"
        style="margin-bottom: 16px"
      />
      <el-input
        v-model="rejectDialog.remark"
        type="textarea"
        :rows="3"
        maxlength="256"
        show-word-limit
        placeholder="请填写驳回原因（用户可见）"
      />
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" :loading="rejectDialog.loading" @click="submitReject">确认驳回</el-button>
      </template>
    </el-dialog>
    </template>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageRiders, approveRider, rejectRider, updateRiderStatus } from '../../api/rider'
import PageSkeleton from '../../components/PageSkeleton.vue'

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  auditStatus: null,
  status: null
})

const rows = ref([])
const total = ref(0)
const loading = ref(false)

const rejectDialogVisible = ref(false)
const rejectDialog = reactive({
  id: null,
  realName: '',
  nickname: '',
  remark: '',
  loading: false
})

const AUDIT_TEXT = ['待审核', '已通过', '已驳回']
const AUDIT_TAG = ['warning', 'success', 'danger']

function auditText(status) {
  return AUDIT_TEXT[status] || '未知'
}

function auditTagType(status) {
  return AUDIT_TAG[status] || 'info'
}

function onImgLoaded(e) {
  const img = e.target
  if (!img) return
  img.classList.add('img-loaded')
  // el-image 2.14 无 imageClass 透传，.img-in 挂在容器上，需同步给容器加 .img-loaded 才能触发恢复
  img.closest('.el-image')?.classList.add('img-loaded')
}

function formatTime(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 19)
}

async function fetchPage() {
  loading.value = true
  try {
    const page = await pageRiders(query)
    rows.value = page.records || []
    total.value = Number(page.total || 0)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.pageNum = 1
  fetchPage()
}

function handleReset() {
  query.keyword = ''
  query.auditStatus = null
  query.status = null
  handleSearch()
}

function handlePageChange(page) {
  query.pageNum = page
  fetchPage()
}

function handleSizeChange(size) {
  query.pageSize = size
  query.pageNum = 1
  fetchPage()
}

async function handleApprove(row) {
  try {
    await ElMessageBox.confirm(
      `确定通过「${row.realName || row.nickname}」的骑手申请吗？`,
      '审核通过',
      { type: 'warning' }
    )
  } catch {
    return
  }
  await approveRider(row.id)
  ElMessage.success('已通过')
  fetchPage()
}

function openRejectDialog(row) {
  rejectDialog.id = row.id
  rejectDialog.realName = row.realName
  rejectDialog.nickname = row.nickname
  rejectDialog.remark = ''
  rejectDialog.loading = false
  rejectDialogVisible.value = true
}

async function submitReject() {
  const remark = rejectDialog.remark.trim()
  if (!remark) {
    ElMessage.warning('请填写驳回原因')
    return
  }
  rejectDialog.loading = true
  try {
    await rejectRider(rejectDialog.id, remark)
    ElMessage.success('已驳回')
    rejectDialogVisible.value = false
    fetchPage()
  } finally {
    rejectDialog.loading = false
  }
}

async function handleStatusChange(row) {
  const target = row.status === 0 ? 1 : 0
  const action = target === 1 ? '禁用' : '启用'
  try {
    await ElMessageBox.confirm(
      `确定要${action}骑手「${row.realName || row.nickname}」吗？`,
      '提示',
      { type: 'warning' }
    )
  } catch {
    return
  }
  row.statusLoading = true
  try {
    await updateRiderStatus(row.id, target)
    row.status = target
    ElMessage.success(`${action}成功`)
  } catch (e) {
    // 失败提示已由 request 层统一弹出
  } finally {
    row.statusLoading = false
  }
}

onMounted(fetchPage)
</script>

<style scoped>
.search-card {
  margin-bottom: 16px;
}

.pager {
  margin-top: 16px;
  justify-content: flex-end;
}

.idcard-thumb {
  width: 56px;
  height: 40px;
  border-radius: 4px;
  cursor: zoom-in;
}

.op-disabled {
  color: var(--ink-3);
  font-size: 12px;
}
</style>
