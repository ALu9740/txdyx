<template>
  <div class="notfound">
    <div class="code">404</div>
    <p class="desc">页面不存在或已被移除，请检查地址是否输入正确</p>
    <div class="actions">
      <el-button type="primary" @click="goDashboard">返回数据看板</el-button>
      <el-button @click="goBack">返回上一页</el-button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

function goDashboard() {
  router.push('/admin/dashboard')
}

function goBack() {
  router.go(-1)
}
</script>

<style scoped>
/* 排版式 404：大数字本身作脸，不加插图与装饰 */
.notfound {
  min-height: 60vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.code {
  font-size: 88px;
  font-weight: 700;
  line-height: 1;
  color: var(--ink);
  font-variant-numeric: tabular-nums;
  letter-spacing: 0.02em;
}

.desc {
  margin: 16px 0 32px;
  font-size: 14px;
  color: var(--ink-3);
}

.actions {
  display: flex;
  gap: 12px;
}
</style>
