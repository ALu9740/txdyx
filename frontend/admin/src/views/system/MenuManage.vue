<template>
  <div>
    <page-skeleton v-if="loading && !tree.length" />
    <template v-else>
    <el-card>
      <div class="toolbar">
        <el-button type="primary" @click="openForm()">新建菜单</el-button>
        <el-button @click="fetchAll">刷新</el-button>
      </div>

      <el-table
        v-loading="loading"
        :data="tree"
        row-key="id"
        :tree-props="{ children: 'children' }"
      >
        <el-table-column prop="menuName" label="名称" min-width="180" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.menuType === 1 ? 'primary' : 'warning'" effect="plain">
              {{ row.menuType === 1 ? '菜单' : '按钮' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="图标" width="100" align="center">
          <template #default="{ row }">
            <el-tooltip v-if="row.icon && ICONS[row.icon]" :content="row.icon" placement="top">
              <el-icon :size="18" class="menu-icon"><component :is="ICONS[row.icon]" /></el-icon>
            </el-tooltip>
            <span v-else class="icon-none">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="menuPath" label="路由路径" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ row.menuPath || '-' }}</template>
        </el-table-column>
        <el-table-column prop="permsCode" label="权限标识" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">{{ row.permsCode || '-' }}</template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column label="可见" width="80">
          <template #default="{ row }">
            <el-tag :type="row.visibility === 1 ? 'success' : 'info'">
              {{ row.visibility === 1 ? '显示' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'danger'">
              {{ row.status === 0 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openForm(null, row)">新增子项</el-button>
            <el-button link type="primary" @click="openForm(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="formVisible" :title="form.id ? '编辑菜单' : '新建菜单'" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="父级菜单">
          <el-tree-select
            v-model="form.parentId"
            :data="parentOptions"
            node-key="id"
            :props="{ label: 'menuName', children: 'children' }"
            check-strictly
            :render-after-expand="false"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="类型" required>
          <el-radio-group v-model="form.menuType">
            <el-radio :value="1">菜单</el-radio>
            <el-radio :value="2">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="名称" required>
          <el-input v-model="form.menuName" placeholder="菜单/按钮名称" maxlength="64" />
        </el-form-item>
        <el-form-item v-if="form.menuType === 1" label="路由路径">
          <el-input v-model="form.menuPath" placeholder="如 /users" maxlength="255" />
        </el-form-item>
        <el-form-item label="权限标识">
          <el-input v-model="form.permsCode" placeholder="如 admin:user:list" maxlength="128" />
        </el-form-item>
        <el-form-item v-if="form.menuType === 1" label="图标">
          <div class="icon-picker-row">
            <el-popover v-model:visible="iconPickerVisible" placement="bottom-start" :width="396" trigger="click">
              <template #reference>
                <div class="icon-trigger">
                  <el-icon v-if="form.icon && ICONS[form.icon]" class="icon-trigger-icon">
                    <component :is="ICONS[form.icon]" />
                  </el-icon>
                  <span :class="{ placeholder: !form.icon }">{{ form.icon || '点击选择图标' }}</span>
                  <el-icon class="icon-trigger-arrow"><ArrowDown /></el-icon>
                </div>
              </template>
              <div class="icon-grid">
                <el-scrollbar height="220px">
                  <div
                    v-for="name in iconNames"
                    :key="name"
                    class="icon-cell"
                    :class="{ active: form.icon === name }"
                    :title="name"
                    @click="selectIcon(name)"
                  >
                    <el-icon :size="18"><component :is="ICONS[name]" /></el-icon>
                  </div>
                </el-scrollbar>
              </div>
            </el-popover>
            <el-button v-if="form.icon" link type="danger" @click="form.icon = ''">清除</el-button>
          </div>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item label="是否可见">
          <el-radio-group v-model="form.visibility">
            <el-radio :value="1">显示</el-radio>
            <el-radio :value="0">隐藏</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">正常</el-radio>
            <el-radio :value="1">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="formLoading" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import PageSkeleton from '../../components/PageSkeleton.vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import { getMenuTree, createMenu, updateMenu, deleteMenu } from '../../api/sys'
import { ICONS, ICON_NAMES } from '../../utils/icons'

const iconNames = ICON_NAMES

const tree = ref([])
const loading = ref(false)

const formVisible = ref(false)
const formLoading = ref(false)
const iconPickerVisible = ref(false)
const form = reactive({
  id: null,
  parentId: 0,
  menuName: '',
  menuPath: '',
  permsCode: '',
  menuType: 1,
  icon: '',
  sortOrder: 0,
  visibility: 1,
  status: 0
})

const parentOptions = computed(() => [
  { id: 0, menuName: '根节点', children: tree.value }
])

async function fetchAll() {
  loading.value = true
  try {
    tree.value = await getMenuTree()
  } finally {
    loading.value = false
  }
}

function selectIcon(name) {
  form.icon = name
  iconPickerVisible.value = false
}

function openForm(row, parent) {
  if (row) {
    Object.assign(form, {
      id: row.id,
      parentId: row.parentId,
      menuName: row.menuName,
      menuPath: row.menuPath || '',
      permsCode: row.permsCode || '',
      menuType: row.menuType,
      icon: row.icon || '',
      sortOrder: row.sortOrder,
      visibility: row.visibility,
      status: row.status
    })
  } else {
    Object.assign(form, {
      id: null,
      parentId: parent ? parent.id : 0,
      menuName: '',
      menuPath: '',
      permsCode: '',
      menuType: 1,
      icon: '',
      sortOrder: 0,
      visibility: 1,
      status: 0
    })
  }
  iconPickerVisible.value = false
  formVisible.value = true
}

async function submitForm() {
  if (!form.menuName) {
    ElMessage.warning('请填写名称')
    return
  }
  formLoading.value = true
  try {
    if (form.id) {
      await updateMenu(form)
    } else {
      await createMenu(form)
    }
    ElMessage.success('保存成功')
    formVisible.value = false
    fetchAll()
  } finally {
    formLoading.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确定要删除「${row.menuName}」吗？若存在子节点将被一并影响。`,
      '警告',
      { type: 'warning' }
    )
  } catch {
    return
  }
  await deleteMenu(row.id)
  ElMessage.success('删除成功')
  fetchAll()
}

onMounted(fetchAll)
</script>

<style scoped>
.toolbar {
  margin-bottom: 16px;
  display: flex;
  gap: 12px;
}

.menu-icon {
  color: var(--brand);
  vertical-align: middle;
  cursor: default;
}

.icon-none {
  color: var(--ink-3);
}

.icon-picker-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.icon-trigger {
  min-width: 180px;
  height: 32px;
  border: 1px solid var(--sheet-edge);
  border-radius: 6px;
  padding: 0 10px;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--ink);
  cursor: pointer;
  box-sizing: border-box;
}

.icon-trigger:hover {
  border-color: var(--brand);
}

.icon-trigger-icon {
  color: var(--brand);
}

.icon-trigger .placeholder {
  color: var(--ink-3);
}

.icon-trigger-arrow {
  margin-left: auto;
  color: var(--ink-3);
}

.icon-grid {
  margin: -12px;
}

.icon-grid .el-scrollbar {
  padding: 8px;
}

.icon-cell {
  width: 42px;
  height: 42px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 6px;
  margin: 4px;
  border: 1px solid var(--sheet-edge);
  color: var(--ink-2);
  cursor: pointer;
  box-sizing: border-box;
  vertical-align: middle;
}

.icon-cell:hover {
  border-color: var(--brand);
  color: var(--brand);
}

.icon-cell.active {
  border-color: var(--brand);
  background: var(--brand-weak);
  color: var(--brand);
}
</style>
