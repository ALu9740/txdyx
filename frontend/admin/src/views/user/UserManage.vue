<template>
  <div>
    <page-skeleton v-if="loading && !rows.length" />
    <template v-else>
    <el-card class="search-card">
      <el-form inline>
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="学号 / 昵称 / 邮箱"
            clearable
            style="width: 220px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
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
        <el-table-column prop="nickname" label="昵称" min-width="120" show-overflow-tooltip />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column label="性别" width="80">
          <template #default="{ row }">{{ genderText(row.gender) }}</template>
        </el-table-column>
        <el-table-column prop="roleName" label="角色" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.roleName" type="primary" effect="plain">{{ row.roleName }}</el-tag>
            <el-tag v-else type="info" effect="plain">未分配</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 0"
              :loading="row.statusLoading"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="最后登录" width="170">
          <template #default="{ row }">{{ formatTime(row.lastLoginTime) }}</template>
        </el-table-column>
        <el-table-column label="更新时间" width="170">
          <template #default="{ row }">{{ formatTime(row.updatedAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="130" fixed="right">
          <template #default="{ row }">
            <el-tooltip v-if="isSuperAdmin(row)" content="超级管理员的角色不允许修改" placement="top">
              <span class="op-disabled">分配角色</span>
            </el-tooltip>
            <el-button v-else link type="primary" @click="openRoleDialog(row)">分配角色</el-button>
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

    <el-dialog v-model="roleDialogVisible" title="分配角色" width="420px">
      <el-select
        v-model="roleDialog.roleId"
        placeholder="选择角色（清空表示移除角色）"
        clearable
        style="width: 100%"
      >
        <el-option
          v-for="item in roleOptionList"
          :key="item.id"
          :label="item.roleName"
          :value="item.id"
        />
      </el-select>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="roleDialog.loading" @click="submitRole">保存</el-button>
      </template>
    </el-dialog>
    </template>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageUsers, updateUserStatus, assignUserRole, roleOptions } from '../../api/user'
import PageSkeleton from '../../components/PageSkeleton.vue'

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  status: null
})

const rows = ref([])
const total = ref(0)
const loading = ref(false)

const roleDialogVisible = ref(false)
const roleOptionList = ref([])
const roleDialog = reactive({
  userId: '',
  nickname: '',
  roleId: null,
  loading: false
})

function genderText(gender) {
  return ['未知', '男', '女'][gender] || '未知'
}

// 后端 AdminUserVO 未加 roleCode 前用 roleName 兜底判断
function isSuperAdmin(row) {
  return row.roleCode === 'super_admin' || row.roleName === '超级管理员'
}

function formatTime(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 19)
}

async function fetchPage() {
  loading.value = true
  try {
    const page = await pageUsers(query)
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

async function handleStatusChange(row) {
  const target = row.status === 0 ? 1 : 0
  const action = target === 1 ? '禁用' : '启用'
  try {
    await ElMessageBox.confirm(
      `确定要${action}用户「${row.nickname || row.studentNo}」吗？`,
      '提示',
      { type: 'warning' }
    )
  } catch {
    return
  }
  row.statusLoading = true
  try {
    await updateUserStatus(row.id, target)
    row.status = target
    ElMessage.success(`${action}成功`)
  } catch (e) {
    // 失败提示已由 request 层统一弹出
  } finally {
    row.statusLoading = false
  }
}

async function openRoleDialog(row) {
  if (isSuperAdmin(row)) {
    ElMessage.warning('超级管理员的角色不允许修改')
    return
  }
  roleDialog.userId = row.id
  roleDialog.nickname = row.nickname || row.studentNo
  roleDialog.roleId = row.roleId ?? null
  roleDialog.loading = false
  if (roleOptionList.value.length === 0) {
    roleOptionList.value = await roleOptions()
  }
  roleDialogVisible.value = true
}

async function submitRole() {
  roleDialog.loading = true
  try {
    await assignUserRole(roleDialog.userId, roleDialog.roleId)
    ElMessage.success('角色分配成功')
    roleDialogVisible.value = false
    fetchPage()
  } finally {
    roleDialog.loading = false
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

.op-disabled {
  color: var(--ink-3);
  font-size: 12px;
  cursor: not-allowed;
}
</style>
