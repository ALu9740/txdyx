<template>
  <div class="coming-soon">
    <el-empty :description="`「${$route.path}」对应的功能正在开发中，敬请期待`">
      <el-button type="primary" plain @click="$router.push('/admin/dashboard')">返回数据看板</el-button>
    </el-empty>
  </div>
</template>

<style scoped>
.coming-soon {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 400px;
}
</style>
