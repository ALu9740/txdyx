<template>
  <div>
    <page-skeleton v-if="loading && !tree.length" />
    <template v-else>
    <el-card shadow="never">
      <div class="tree-toolbar">
        <span class="tree-title">宿舍目录（区 → 楼栋 → 楼层 → 房间）</span>
        <el-button type="primary" plain size="small" @click="openForm('AREA')">新增宿舍区</el-button>
      </div>
      <el-tree
        v-loading="loading"
        :data="tree"
        node-key="id"
        :expand-on-click-node="false"
      >
        <template #default="{ data }">
          <div class="tree-node">
            <el-tag :type="levelTag(data.level)" effect="plain" size="small" class="level-tag">
              {{ levelText(data.level) }}
            </el-tag>
            <span class="node-name">{{ data.name }}</span>
            <span class="node-actions">
              <el-button
                v-if="data.level !== 'ROOM'"
                link
                type="primary"
                size="small"
                @click="openForm(childLevel(data.level), data)"
              >新增{{ levelText(childLevel(data.level)) }}</el-button>
              <el-button link type="primary" size="small" @click="openForm(data.level, null, data)">编辑</el-button>
              <el-button link type="danger" size="small" @click="handleDelete(data)">删除</el-button>
            </span>
          </div>
        </template>
      </el-tree>
      <el-empty v-if="!loading && !tree.length" description="暂无宿舍数据，先新增一个宿舍区" />
    </el-card>

    <el-dialog v-model="form.visible" :title="formTitle" width="440px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="所属上级">
          <el-input :model-value="parentLabel" disabled />
        </el-form-item>
        <el-form-item v-if="form.level === 'AREA'" label="宿舍区名" prop="name">
          <el-input v-model="form.name" maxlength="64" placeholder="如：北区" />
        </el-form-item>
        <el-form-item v-else-if="form.level === 'BUILDING'" label="楼栋号" prop="name">
          <el-input v-model="form.name" maxlength="64" placeholder="如：3号楼" />
        </el-form-item>
        <el-form-item v-else-if="form.level === 'FLOOR'" label="楼层号" prop="floorNum">
          <el-input-number v-model="form.floorNum" :min="-5" :max="50" />
          <span class="form-tip">可为负数（地下室）</span>
        </el-form-item>
        <el-form-item v-else label="宿舍号" prop="roomNum">
          <el-input v-model="form.roomNum" maxlength="32" placeholder="如：301" />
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
import { computed, onMounted, reactive, ref } from 'vue'
import PageSkeleton from '../../components/PageSkeleton.vue'
import {
  createDormArea,
  createDormBuilding,
  createDormFloor,
  createDormRoom,
  deleteDormArea,
  deleteDormBuilding,
  deleteDormFloor,
  deleteDormRoom,
  getDormTree,
  updateDormArea,
  updateDormBuilding,
  updateDormFloor,
  updateDormRoom
} from '../../api/dict'
import { ElMessage, ElMessageBox } from 'element-plus'

const LEVEL_TEXT = {
  AREA: '宿舍区',
  BUILDING: '楼栋',
  FLOOR: '楼层',
  ROOM: '宿舍'
}

const LEVEL_TAG = {
  AREA: 'primary',
  BUILDING: 'success',
  FLOOR: 'warning',
  ROOM: 'info'
}

const CHILD = {
  AREA: 'BUILDING',
  BUILDING: 'FLOOR',
  FLOOR: 'ROOM'
}

const tree = ref([])
const loading = ref(false)

const form = reactive({
  visible: false,
  saving: false,
  level: 'AREA',
  id: null,
  parentId: null,
  parentName: '',
  name: '',
  floorNum: 1,
  roomNum: ''
})

const formRef = ref(null)

const rules = {
  name: [{ required: true, message: '不能为空', trigger: 'blur' }],
  floorNum: [{ required: true, message: '请输入楼层号', trigger: 'change' }],
  roomNum: [{ required: true, message: '请输入宿舍号', trigger: 'blur' }]
}

const formTitle = computed(() => {
  const action = form.id ? '编辑' : '新增'
  return `${action}${LEVEL_TEXT[form.level]}`
})

const parentLabel = computed(() => {
  if (form.level === 'AREA') return '—'
  return form.parentName || '—'
})

onMounted(() => {
  load()
})

function load() {
  loading.value = true
  getDormTree()
    .then((data) => {
      tree.value = data || []
    })
    .catch(() => {})
    .finally(() => {
      loading.value = false
    })
}

function levelText(level) {
  return LEVEL_TEXT[level] || level
}

function levelTag(level) {
  return LEVEL_TAG[level] || 'info'
}

function childLevel(level) {
  return CHILD[level]
}

function openForm(level, parentNode, editNode) {
  form.visible = true
  form.level = level
  form.id = editNode ? editNode.id : null
  if (parentNode) {
    form.parentId = parentNode.id
    form.parentName = parentNode.name
  } else if (editNode) {
    // 编辑时从树上回找父节点；四级是四张表自增主键，跨表 id 会撞号，必须带 level 匹配
    const parent = findParent(tree.value, editNode.id, level)
    form.parentId = parent ? parent.id : null
    form.parentName = parent ? parent.name : ''
  } else {
    form.parentId = null
    form.parentName = ''
  }
  if (editNode) {
    if (level === 'FLOOR') {
      form.floorNum = parseInt(editNode.name, 10) || 1
    } else if (level === 'ROOM') {
      form.roomNum = editNode.name
    } else {
      form.name = editNode.name
    }
  } else {
    form.name = ''
    form.floorNum = 1
    form.roomNum = ''
  }
}

function findParent(nodes, targetId, targetLevel, parent = null) {
  for (const node of nodes) {
    if (node.id === targetId && node.level === targetLevel) return parent
    const children = node.children || []
    if (children.length) {
      const found = findParent(children, targetId, targetLevel, node)
      if (found) return found
    }
  }
  return null
}

function handleSave() {
  formRef.value.validate((valid) => {
    if (!valid) return
    form.saving = true
    buildAction()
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

function buildAction() {
  const level = form.level
  if (level === 'AREA') {
    const data = { name: form.name.trim() }
    return form.id ? updateDormArea(form.id, data) : createDormArea(data)
  }
  if (level === 'BUILDING') {
    const data = { areaId: form.parentId, name: form.name.trim() }
    return form.id ? updateDormBuilding(form.id, data) : createDormBuilding(data)
  }
  if (level === 'FLOOR') {
    const data = { buildingId: form.parentId, floorNum: form.floorNum }
    return form.id ? updateDormFloor(form.id, data) : createDormFloor(data)
  }
  const data = { floorId: form.parentId, roomNum: form.roomNum.trim() }
  return form.id ? updateDormRoom(form.id, data) : createDormRoom(data)
}

function handleDelete(node) {
  const confirmText = `确定删除${LEVEL_TEXT[node.level]}「${node.name}」吗？`
  ElMessageBox.confirm(confirmText, '删除确认', { type: 'warning' })
    .then(() => buildDeleteAction(node))
    .then(() => {
      ElMessage.success('已删除')
      load()
    })
    .catch(() => {})
}

function buildDeleteAction(node) {
  if (node.level === 'AREA') return deleteDormArea(node.id)
  if (node.level === 'BUILDING') return deleteDormBuilding(node.id)
  if (node.level === 'FLOOR') return deleteDormFloor(node.id)
  return deleteDormRoom(node.id)
}
</script>

<style scoped>
.tree-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.tree-title {
  font-size: 14px;
  color: var(--ink-2);
  font-weight: 500;
}

.tree-node {
  display: flex;
  align-items: center;
  width: 100%;
  padding-right: 8px;
}

.level-tag {
  margin-right: 8px;
  width: 56px;
  justify-content: center;
}

.node-name {
  font-size: 14px;
  color: var(--ink);
}

.node-actions {
  margin-left: auto;
  opacity: 0;
  transition: opacity 0.15s;
}

.tree-node:hover .node-actions {
  opacity: 1;
}

.form-tip {
  margin-left: 8px;
  color: var(--ink-3);
  font-size: 12px;
}
</style>
