<template>
  <el-sub-menu v-if="node.children && node.children.length" :index="nodeIndex">
    <template #title>
      <el-icon v-if="iconComp"><component :is="iconComp" /></el-icon>
      <span>{{ node.menuName }}</span>
    </template>
    <side-menu-item v-for="child in node.children" :key="child.id" :node="child" />
  </el-sub-menu>
  <el-menu-item v-else :index="nodeIndex">
    <el-icon v-if="iconComp"><component :is="iconComp" /></el-icon>
    <span>{{ node.menuName }}</span>
  </el-menu-item>
</template>

<script setup>
import { computed } from 'vue'
import { ICONS } from '../utils/icons'

// 侧边栏递归菜单项：数据来自 /api/menu/my 的菜单树（sys_menu），支持任意层级
const props = defineProps({
  node: { type: Object, required: true }
})

const nodeIndex = computed(() => props.node.menuPath || `node-${props.node.id}`)
const iconComp = computed(() => (props.node.icon ? ICONS[props.node.icon] : null))
</script>
