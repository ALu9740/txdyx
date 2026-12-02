<template>
  <div>
    <page-skeleton v-if="loading && !rows.length" />
    <template v-else>
    <el-card shadow="never" class="search-card">
      <el-form inline @submit.prevent>
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="名称 / 地址"
            clearable
            style="width: 200px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 120px">
            <el-option label="正常" :value="0" />
            <el-option label="停用" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="primary" plain @click="openForm()">新增驿站</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="rows">
        <el-table-column prop="name" label="驿站名称" min-width="140" show-overflow-tooltip />
        <el-table-column label="类型" width="90">
          <template #default="{ row }">
            <el-tag :type="row.type === 1 ? 'success' : 'warning'" effect="plain">
              {{ row.type === 1 ? '校内' : '校外' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="详细地址" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">{{ row.address || '-' }}</template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 0"
              @change="(val) => handleStatusChange(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column label="更新时间" width="170">
          <template #default="{ row }">{{ formatTime(row.updatedAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openForm(row)">编辑</el-button>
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

    <el-dialog
      v-model="form.visible"
      :title="form.id ? '编辑驿站' : '新增驿站'"
      width="480px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="驿站名称" prop="name">
          <el-input v-model="form.name" maxlength="64" placeholder="如：北区菜鸟驿站" />
        </el-form-item>
        <el-form-item label="驿站类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio :value="1">校内</el-radio>
            <el-radio :value="2">校外</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="详细地址" prop="address">
          <el-input v-model="form.address" maxlength="256" placeholder="选填" />
        </el-form-item>
        <el-form-item label="排序权重" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
          <span class="sort-tip">小的在前</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="form.visible = false">取消</el-button>
        <el-button type="primary" :loading="form.saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
    </template>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import PageSkeleton from '../../components/PageSkeleton.vue'
import {
  createStation,
  deleteStation,
  pageStations,
  updateStation,
  updateStationStatus
} from '../../api/dict'
import { ElMessage, ElMessageBox } from 'element-plus'

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  status: null
})

const rows = ref([])
const total = ref(0)
const loading = ref(false)

const form = reactive({
  visible: false,
  saving: false,
  id: null,
  name: '',
  type: 1,
  address: '',
  sortOrder: 0
})

const formRef = ref(null)

const rules = {
  name: [{ required: true, message: '请输入驿站名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择驿站类型', trigger: 'change' }]
}

onMounted(() => {
  load()
})

function load() {
  loading.value = true
  pageStations(query)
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

function openForm(row) {
  form.visible = true
  if (row) {
    form.id = row.id
    form.name = row.name
    form.type = row.type
    form.address = row.address || ''
    form.sortOrder = row.sortOrder ?? 0
  } else {
    form.id = null
    form.name = ''
    form.type = 1
    form.address = ''
    form.sortOrder = 0
  }
}

function handleSave() {
  formRef.value.validate((valid) => {
    if (!valid) return
    const data = {
      name: form.name.trim(),
      type: form.type,
      address: form.address.trim() || null,
      sortOrder: form.sortOrder
    }
    form.saving = true
    const action = form.id ? updateStation(form.id, data) : createStation(data)
    action
      .then(() => {
        ElMessage.success(form.id ? '已保存' : '已创建')
        form.visible = false
        load()
      })
      .catch(() => {})
      .finally(() => {
        form.saving = false
      })
  })
}

function handleStatusChange(row, val) {
  const status = val ? 0 : 1
  updateStationStatus(row.id, status)
    .then(() => {
      row.status = status
      ElMessage.success(status === 0 ? '已启用' : '已停用')
    })
    .catch(() => {})
}

function handleDelete(row) {
  ElMessageBox.confirm(`确定删除驿站「${row.name}」吗？`, '删除确认', { type: 'warning' })
    .then(() => deleteStation(row.id))
    .then(() => {
      ElMessage.success('已删除')
      if (rows.value.length === 1 && query.pageNum > 1) {
        query.pageNum -= 1
      }
      load()
    })
    .catch(() => {})
}

function formatTime(value) {
  return String(value || '').replace('T', ' ').slice(0, 19)
}
</script>

<style scoped>
.search-card {
  margin-bottom: 16px;
}

.sort-tip {
  margin-left: 8px;
  color: var(--ink-3);
  font-size: 12px;
}

.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
