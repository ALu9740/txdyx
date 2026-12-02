<template>
  <div>
    <page-skeleton v-if="loading && !rows.length" />
    <template v-else>
    <el-card class="search-card">
      <el-form inline>
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="订单号 / 发单人学号"
            clearable
            style="width: 200px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 130px">
            <el-option
              v-for="s in STATUS_OPTIONS"
              :key="s.value"
              :label="s.label"
              :value="s.value"
            />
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
        <el-table-column prop="orderNo" label="订单号" width="180" show-overflow-tooltip />
        <el-table-column prop="userStudentNo" label="发单人学号" width="110" />
        <el-table-column prop="userNickname" label="发单人昵称" min-width="100" show-overflow-tooltip />
        <el-table-column prop="riderNickname" label="接单骑手" min-width="100">
          <template #default="{ row }">{{ row.riderNickname || '-' }}</template>
        </el-table-column>
        <el-table-column prop="stationName" label="驿站" min-width="120" show-overflow-tooltip />
        <el-table-column prop="deliveryAddress" label="送达地址" min-width="150" show-overflow-tooltip />
        <el-table-column label="赏金" width="100" align="right">
          <template #default="{ row }">¥{{ Number(row.bounty || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" effect="plain">{{ row.statusName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="下单时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="完成/取消时间" width="170">
          <template #default="{ row }">
            {{ row.completeTime ? formatTime(row.completeTime) : row.cancelTime ? formatTime(row.cancelTime) : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button
              v-if="row.status >= 0 && row.status <= 4"
              link
              type="danger"
              @click="openCancelDialog(row)"
            >强制取消</el-button>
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

    <el-dialog v-model="cancelDialogVisible" title="强制取消订单" width="460px">
      <el-alert
        :title="`将强制取消订单「${cancelDialog.orderNo}」`"
        type="warning"
        :closable="false"
        style="margin-bottom: 16px"
      />
      <el-alert
        title="已支付的订单将自动全额退款给发单人"
        type="info"
        :closable="false"
        style="margin-bottom: 16px"
      />
      <el-input
        v-model="cancelDialog.reason"
        type="textarea"
        :rows="3"
        maxlength="256"
        show-word-limit
        placeholder="请填写取消原因（用户可见，必填）"
      />
      <template #footer>
        <el-button @click="cancelDialogVisible = false">取消</el-button>
        <el-button type="danger" :loading="cancelDialog.loading" @click="handleCancelSubmit">
          确认取消
        </el-button>
      </template>
    </el-dialog>

    <!-- 订单详情抽屉 -->
    <el-drawer
      v-model="detailVisible"
      size="560px"
      :title="`订单详情 · ${detailData?.orderNo || ''}`"
    >
      <div v-loading="detailLoading" class="detail-body">
        <template v-if="detailData">
          <div class="detail-top">
            <el-tag effect="plain" :type="statusTagType(detailData.status)">
              {{ detailData.statusName }}
            </el-tag>
            <span class="detail-bounty">赏金 ¥{{ Number(detailData.bounty || 0).toFixed(2) }}</span>
          </div>

          <el-descriptions :column="2" border size="small" class="detail-block">
            <el-descriptions-item label="发单人" :span="2">
              {{ detailData.userNickname || '-' }}（{{ detailData.userStudentNo || '无学号' }}）
            </el-descriptions-item>
            <el-descriptions-item label="接单骑手" :span="2">
              {{ detailData.riderNickname || '暂无骑手接单' }}
            </el-descriptions-item>
            <el-descriptions-item label="取件驿站" :span="2">
              {{ detailData.stationName || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="取件码" :span="1">
              {{ detailData.pickupCode || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="期望送达" :span="1">
              {{ detailData.expectTime ? formatTime(detailData.expectTime) : '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="快递描述" :span="2">
              {{ detailData.expressDesc || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="送达地址" :span="2">
              {{ detailData.deliveryAddress || '-' }}
            </el-descriptions-item>
          </el-descriptions>

          <div class="detail-section">订单进度</div>
          <el-timeline class="detail-block">
            <el-timeline-item
              v-for="t in detailTimeline"
              :key="t.label"
              :type="t.time ? 'primary' : 'info'"
              :hollow="!t.time"
              :timestamp="t.time ? formatTime(t.time) : '未到达'"
            >
              {{ t.label }}
            </el-timeline-item>
          </el-timeline>

          <div v-if="detailData.cancelReason" class="detail-section">取消原因</div>
          <el-alert
            v-if="detailData.cancelReason"
            :title="detailData.cancelReason"
            type="warning"
            :closable="false"
            class="detail-block"
          />

          <div class="detail-section">照片凭证</div>
          <div v-if="detailData.photos && detailData.photos.length" class="photo-list detail-block">
            <div v-for="p in detailData.photos" :key="p.url" class="photo-item">
              <el-image
                :src="p.url"
                :preview-src-list="detailData.photos.map((x) => x.url)"
                fit="cover"
                class="photo-img img-in"
                @load="onImgLoaded"
              />
              <div class="photo-type">{{ p.type === 1 ? '取件照' : '送达照' }}</div>
            </div>
          </div>
          <el-empty v-else description="暂无照片凭证" :image-size="60" />
        </template>
        <el-empty
          v-else-if="!detailLoading"
          description="详情接口待后端补充（见 docs/backend-fix-round4.md）"
        />
      </div>
    </el-drawer>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import PageSkeleton from '../../components/PageSkeleton.vue'
import { ElMessage } from 'element-plus'
import { adminOrderPage, adminCancelOrder, adminOrderDetail } from '../../api/order'

const STATUS_OPTIONS = [
  { label: '待支付', value: 0 },
  { label: '待接单', value: 1 },
  { label: '已接单', value: 2 },
  { label: '配送中', value: 3 },
  { label: '已送达', value: 4 },
  { label: '已完成', value: 5 },
  { label: '已取消', value: 6 }
]

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  status: null
})

const cancelDialogVisible = ref(false)
const cancelDialog = reactive({
  orderNo: '',
  reason: '',
  loading: false
})

onMounted(() => {
  loadList()
})

function loadList() {
  loading.value = true
  adminOrderPage({
    pageNum: query.pageNum,
    pageSize: query.pageSize,
    keyword: query.keyword || undefined,
    status: query.status ?? undefined
  })
    .then((page) => {
      rows.value = (page && page.records) || []
      total.value = Number((page && page.total) || 0)
    })
    .catch(() => {})
    .finally(() => {
      loading.value = false
    })
}

function handleSearch() {
  query.pageNum = 1
  loadList()
}

function handleReset() {
  query.keyword = ''
  query.status = null
  query.pageNum = 1
  loadList()
}

function handlePageChange(page) {
  query.pageNum = page
  loadList()
}

function handleSizeChange(size) {
  query.pageSize = size
  query.pageNum = 1
  loadList()
}

function openCancelDialog(row) {
  cancelDialog.orderNo = row.orderNo
  cancelDialog.reason = ''
  cancelDialog.loading = false
  cancelDialogVisible.value = true
}

function handleCancelSubmit() {
  if (!cancelDialog.reason.trim()) {
    ElMessage.warning('请填写取消原因')
    return
  }
  cancelDialog.loading = true
  adminCancelOrder(cancelDialog.orderNo, cancelDialog.reason.trim())
    .then(() => {
      ElMessage.success('订单已取消')
      cancelDialogVisible.value = false
      loadList()
    })
    .catch(() => {})
    .finally(() => {
      cancelDialog.loading = false
    })
}

/* ---------- 订单详情抽屉 ---------- */
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailData = ref(null)

const detailTimeline = computed(() => {
  const d = detailData.value || {}
  return [
    { label: '订单创建', time: d.createTime },
    { label: '支付赏金', time: d.payTime },
    { label: '骑手接单', time: d.acceptTime },
    { label: '骑手取件', time: d.pickupTime },
    { label: '订单送达', time: d.deliverTime },
    { label: '订单完成', time: d.completeTime },
    { label: '订单取消', time: d.cancelTime }
  ].filter((t) => t.label !== '订单取消' || !!t.time)
})

function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  detailData.value = null
  adminOrderDetail(row.orderNo)
    .then((data) => {
      detailData.value = data || null
    })
    .catch(() => {
      detailData.value = null
    })
    .finally(() => {
      detailLoading.value = false
    })
}

function onImgLoaded(e) {
  const img = e.target
  if (!img) return
  img.classList.add('img-loaded')
  // el-image 2.14 无 imageClass 透传，.img-in 挂在容器上，需同步给容器加 .img-loaded 才能触发恢复
  img.closest('.el-image')?.classList.add('img-loaded')
}

function statusTagType(status) {
  const map = {
    0: 'warning',
    1: 'primary',
    2: '',
    3: '',
    4: 'success',
    5: 'success',
    6: 'info'
  }
  return map[status] ?? 'info'
}

function formatTime(value) {
  return String(value || '').replace('T', ' ').slice(0, 19)
}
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
}

.detail-body {
  min-height: 300px;
}

.detail-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.detail-bounty {
  font-size: 18px;
  font-weight: 700;
  color: var(--brand);
}

.detail-section {
  margin: 20px 0 12px;
  font-size: 14px;
  font-weight: 600;
  color: var(--ink);
}

.detail-block {
  margin-bottom: 8px;
}

.photo-list {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.photo-item {
  width: 120px;
  text-align: center;
}

.photo-img {
  width: 120px;
  height: 120px;
  border-radius: 8px;
  background: var(--sheet-2);
}

.photo-type {
  margin-top: 6px;
  font-size: 12px;
  color: var(--ink-3);
}
</style>
