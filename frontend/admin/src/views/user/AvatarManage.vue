<template>
  <div>
    <!-- 首屏骨架：按真实内容的样子摆灰块（搜索卡 + 头像表格行 + 分页条），整罩扫光 1500ms -->
    <div v-if="loading && !rows.length" class="page-skeleton-wrap">
      <el-card class="search-card skeleton">
        <div class="sk-row">
          <div class="sk sk-input" style="width: 220px" />
          <div class="sk sk-input" style="width: 120px" />
          <div class="sk sk-btn" />
        </div>
      </el-card>
      <el-card class="table-card skeleton">
        <div class="sk-tr" v-for="r in 8" :key="r">
          <div class="sk sk-avatar-round" />
          <div class="sk sk-cell" style="width: 100px" />
          <div class="sk sk-cell" style="width: 140px" />
          <div class="sk sk-cell" style="width: 72px" />
          <div class="sk sk-cell" style="flex: 1" />
          <div class="sk sk-cell" style="width: 150px" />
          <div class="sk sk-cell" style="width: 64px" />
        </div>
      </el-card>
      <div class="sk-pagination skeleton">
        <div class="sk sk-page" />
        <div class="sk sk-page" />
        <div class="sk sk-page" />
      </div>
    </div>

    <template v-else>
      <el-card class="search-card">
        <el-form inline>
          <el-form-item label="关键词">
            <el-input
              v-model="query.keyword"
              placeholder="学号 / 昵称"
              clearable
              style="width: 200px"
              @keyup.enter="handleSearch"
            />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="query.avatarStatus" clearable placeholder="全部" style="width: 120px">
              <el-option label="正常" :value="0" />
              <el-option label="已封禁" :value="1" />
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
          <el-table-column label="头像" width="90">
            <template #default="{ row }">
              <!-- 图片从模糊加透明渐显回正常 700ms；点击可放大查看细节 -->
              <el-image
                v-if="row.avatarUrl"
                class="avatar img-in"
                :class="{ 'img-loaded': isLoaded(row) }"
                :src="row.avatarUrl"
                :preview-src-list="[row.avatarUrl]"
                preview-teleported
                fit="cover"
                @load="setLoaded(row)"
              />
              <span v-else class="avatar-default">{{ defaultAvatarText(row) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="studentNo" label="学号" width="120" />
          <el-table-column prop="nickname" label="昵称" min-width="120" show-overflow-tooltip />
          <el-table-column label="状态" width="96">
            <template #default="{ row }">
              <el-tag v-if="row.avatarStatus === 1" type="danger" effect="plain">已封禁</el-tag>
              <el-tag v-else type="success" effect="plain">正常</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="封禁原因" min-width="180" show-overflow-tooltip>
            <template #default="{ row }">{{ row.reason || '-' }}</template>
          </el-table-column>
          <el-table-column label="封禁时间" width="170">
            <template #default="{ row }">{{ formatTime(row.bannedAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="90" fixed="right">
            <template #default="{ row }">
              <el-button v-if="row.avatarStatus === 1" link type="primary" @click="handleRestore(row)">
                恢复
              </el-button>
              <el-button v-else link type="danger" @click="openBanDialog(row)">封禁</el-button>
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

      <el-dialog v-model="banDialogVisible" title="封禁违规头像" width="440px">
        <div class="ban-dialog-body">
          <div class="ban-user">
            <el-image
              v-if="banDialog.avatarUrl"
              class="avatar img-in"
              :class="{ 'img-loaded': banDialog.loaded }"
              :src="banDialog.avatarUrl"
              :preview-src-list="[banDialog.avatarUrl]"
              preview-teleported
              fit="cover"
              @load="banDialog.loaded = true"
            />
            <div class="ban-meta">
              <div class="ban-nickname">{{ banDialog.nickname }}</div>
              <div class="ban-hint">封禁后该用户头像将重置为默认头像，并提示其重新上传</div>
            </div>
          </div>
          <el-input
            v-model="banDialog.reason"
            type="textarea"
            :rows="3"
            maxlength="255"
            show-word-limit
            placeholder="请输入封禁原因（用户可见，如：头像含违规内容）"
          />
        </div>
        <template #footer>
          <el-button @click="banDialogVisible = false">取消</el-button>
          <el-button type="danger" :loading="banDialog.loading" @click="submitBan">确认封禁</el-button>
        </template>
      </el-dialog>
    </template>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageUserAvatars, banUserAvatar, restoreUserAvatar } from '../../api/user'

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  avatarStatus: null
})

const rows = ref([])
const total = ref(0)
const loading = ref(false)

/** 已完成渐显的行（图片从模糊到清晰 700ms，一次性） */
const loadedFlags = reactive({})

const banDialogVisible = ref(false)
const banDialog = reactive({
  userId: null,
  nickname: '',
  avatarUrl: '',
  reason: '',
  loaded: false,
  loading: false
})

function isLoaded(row) {
  return !!loadedFlags[row.userId]
}

function setLoaded(row) {
  loadedFlags[row.userId] = true
}

function defaultAvatarText(row) {
  return (row.nickname || '用').slice(0, 1)
}

function formatTime(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 19)
}

async function fetchPage() {
  loading.value = true
  try {
    const page = await pageUserAvatars(query)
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
  query.avatarStatus = null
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

function openBanDialog(row) {
  banDialog.userId = row.userId
  banDialog.nickname = row.nickname || row.studentNo
  banDialog.avatarUrl = row.avatarUrl || ''
  banDialog.reason = ''
  banDialog.loaded = !!loadedFlags[row.userId]
  banDialog.loading = false
  banDialogVisible.value = true
}

async function submitBan() {
  if (!banDialog.reason.trim()) {
    ElMessage.warning('请输入封禁原因')
    return
  }
  banDialog.loading = true
  try {
    await banUserAvatar({ userId: banDialog.userId, reason: banDialog.reason.trim() })
    ElMessage.success('已封禁，该用户头像重置为默认头像')
    banDialogVisible.value = false
    fetchPage()
  } finally {
    banDialog.loading = false
  }
}

async function handleRestore(row) {
  try {
    await ElMessageBox.confirm(
      `确定恢复用户「${row.nickname || row.studentNo}」的头像吗？将还原封禁前留存的原图并清除违规标志`,
      '提示',
      { type: 'warning' }
    )
  } catch {
    return
  }
  await restoreUserAvatar(row.userId)
  ElMessage.success('已恢复原头像')
  fetchPage()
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

/* 头像：圆形，封禁行留存的违规原图同样展示供核对 */
.avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  display: block;
  border: 1px solid var(--sheet-edge);
  overflow: hidden;
  cursor: zoom-in;
}

.avatar :deep(.el-image__inner) {
  border-radius: 50%;
}

.avatar-default {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--sheet-2);
  color: var(--ink-3);
  font-size: 14px;
}

.ban-dialog-body {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.ban-user {
  display: flex;
  gap: 12px;
  align-items: center;
}

.ban-meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.ban-nickname {
  font-weight: 600;
  color: var(--ink);
}

.ban-hint {
  font-size: 12px;
  color: var(--ink-3);
  line-height: 1.5;
}

/* ===== 骨架屏（按本页真实内容摆块） ===== */
.page-skeleton-wrap {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.sk-row {
  display: flex;
  align-items: center;
  gap: 12px;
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
  padding: 11px 0;
  border-bottom: 1px solid var(--sheet-edge-2);
}

.sk-avatar-round {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  flex: none;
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
