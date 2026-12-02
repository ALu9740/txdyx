<template>
  <div class="page-skeleton">
    <!-- 查询卡：按各列表页通用筛选区样子摆块（输入块 x3 + 查询/重置按钮块） -->
    <el-card class="search-card skeleton sk-card">
      <div class="sk-row">
        <div class="sk sk-input" v-for="i in 3" :key="i" :style="{ width: widths[i - 1] }" />
        <div class="sk sk-btn" />
      </div>
    </el-card>

    <!-- 表格卡：表头行 + 数据行 x rows + 操作列块 -->
    <el-card class="table-card skeleton sk-card">
      <div class="sk-tr sk-head">
        <div class="sk sk-cell" v-for="i in 6" :key="i" :style="{ width: cellWidths[i - 1] }" />
      </div>
      <div class="sk-tr" v-for="r in rows" :key="r">
        <div class="sk sk-cell" v-for="i in 6" :key="i" :style="{ width: cellWidths[i - 1] }" />
      </div>
    </el-card>

    <!-- 分页条 -->
    <div class="sk-pagination skeleton">
      <div class="sk sk-page" />
      <div class="sk sk-page" />
      <div class="sk sk-page" />
    </div>
  </div>
</template>

<script setup>
defineProps({
  rows: {
    type: Number,
    default: 5,
  },
})

/* 固定几组宽度比例，模拟真实表格列宽分布（首列窄、中间宽、操作列窄） */
const widths = ['18%', '22%', '14%']
const cellWidths = ['10%', '22%', '18%', '14%', '16%', '8%']
</script>

<style scoped>
.page-skeleton {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.sk-card :deep(.el-card__body) {
  padding: 20px;
}

.sk-row {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.sk-input {
  height: 32px;
  border-radius: 6px;
}

.sk-btn {
  width: 64px;
  height: 32px;
  border-radius: 6px;
  margin-left: auto;
}

.sk-tr {
  display: flex;
  gap: 16px;
  align-items: center;
  padding: 13px 0;
  border-bottom: 1px solid var(--sheet-edge-2);
}

.sk-head {
  padding-top: 0;
}

.sk-cell {
  height: 14px;
  border-radius: 3px;
}

.sk-pagination {
  display: flex;
  gap: 8px;
  align-items: center;
  justify-content: flex-end;
  padding: 12px 8px;
}

.sk-page {
  width: 32px;
  height: 32px;
  border-radius: 6px;
}
</style>
