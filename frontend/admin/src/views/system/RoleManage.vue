<template>
  <div>
    <page-skeleton v-if="loading && !rows.length" />
    <template v-else>
    <el-card class="search-card">
      <el-form inline>
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="角色名称 / 编码"
            clearable
            style="width: 200px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 120px">
            <el-option label="启用" :value="0" />
            <el-option label="禁用" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="primary" plain @click="openForm()">新建角色</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table v-loading="loading" :data="rows">
        <el-table-column prop="roleCode" label="角色编码" width="140" />
        <el-table-column prop="roleName" label="角色名称" width="140" />
        <el-table-column prop="description" label="描述" min-width="180" show-overflow-tooltip />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'danger'">
              {{ row.status === 0 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="更新时间" width="170">
          <template #default="{ row }">{{ formatTime(row.updatedAt || row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openForm(row)">编辑</el-button>
            <el-button link type="primary" @click="openMenuDialog(row)">分配菜单</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="formVisible" :title="form.id ? '编辑角色' : '新建角色'" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="角色编码" required>
          <el-input v-model="form.roleCode" placeholder="如 operator" maxlength="64" />
        </el-form-item>
        <el-form-item label="角色名称" required>
          <el-input v-model="form.roleName" placeholder="如 运营人员" maxlength="64" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="角色职责说明"
            maxlength="255"
          />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">启用</el-radio>
            <el-radio :value="1">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="formLoading" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="menuDialogVisible" :title="`分配菜单 - ${menuDialog.roleName}`" width="420px">
      <el-tree
        ref="menuTreeRef"
        :data="menuTree"
        node-key="id"
        show-checkbox
        check-strictly
        :props="{ label: 'menuName', children: 'children' }"
        default-expand-all
      />
      <template #footer>
        <el-button @click="menuDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="menuDialog.loading" @click="submitMenus">保存</el-button>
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
  pageRoles,
  createRole,
  updateRole,
  deleteRole,
  getRoleMenuIds,
  assignRoleMenus,
  getMenuTree
} from '../../api/sys'

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  status: null
})

const rows = ref([])
const total = ref(0)
const loading = ref(false)

const formVisible = ref(false)
const formLoading = ref(false)
const form = reactive({
  id: null,
  roleCode: '',
  roleName: '',
  description: '',
  sortOrder: 0,
  status: 0
})

const menuDialogVisible = ref(false)
const menuTreeRef = ref(null)
const menuTree = ref([])
const menuDialog = reactive({
  roleId: '',
  roleName: '',
  loading: false
})

function formatTime(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 19)
}

async function fetchPage() {
  loading.value = true
  try {
    const page = await pageRoles(query)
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

function openForm(row) {
  if (row) {
    Object.assign(form, {
      id: row.id,
      roleCode: row.roleCode,
      roleName: row.roleName,
      description: row.description,
      sortOrder: row.sortOrder,
      status: row.status
    })
  } else {
    Object.assign(form, {
      id: null,
      roleCode: '',
      roleName: '',
      description: '',
      sortOrder: 0,
      status: 0
    })
  }
  formVisible.value = true
}

async function submitForm() {
  if (!form.roleCode || !form.roleName) {
    ElMessage.warning('请填写角色编码和名称')
    return
  }
  formLoading.value = true
  try {
    if (form.id) {
      await updateRole(form)
    } else {
      await createRole(form)
    }
    ElMessage.success('保存成功')
    formVisible.value = false
    fetchPage()
  } finally {
    formLoading.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确定要删除角色「${row.roleName}」吗？删除后不可恢复。`,
      '警告',
      { type: 'warning' }
    )
  } catch {
    return
  }
  await deleteRole(row.id)
  ElMessage.success('删除成功')
  fetchPage()
}

async function openMenuDialog(row) {
  menuDialog.roleId = row.id
  menuDialog.roleName = row.roleName
  menuDialog.loading = false
  if (menuTree.value.length === 0) {
    menuTree.value = await getMenuTree()
  }
  const checkedIds = await getRoleMenuIds(row.id)
  menuDialogVisible.value = true
  setTimeout(() => {
    menuTreeRef.value?.setCheckedKeys(checkedIds || [])
  })
}

async function submitMenus() {
  menuDialog.loading = true
  try {
    const checkedKeys = menuTreeRef.value?.getCheckedKeys() || []
    await assignRoleMenus({
      roleId: menuDialog.roleId,
      menuIds: checkedKeys
    })
    ElMessage.success('菜单分配成功')
    menuDialogVisible.value = false
  } finally {
    menuDialog.loading = false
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
</style>
