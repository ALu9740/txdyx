<template>
  <view class="page">
    <nav-bar-back title="编辑资料" />

    <!-- 首屏骨架：头像/表单行/保存按钮换灰块 -->
    <view v-if="!loaded" class="card skeleton">
      <view class="avatar-row">
        <view class="sk sk-avatar"></view>
        <view class="sk sk-avatar-tip"></view>
      </view>
    </view>
    <view v-else class="card">
      <view class="avatar-row" @click="chooseAvatar">
        <image class="avatar img-in" :class="{ 'img-loaded': avatarLoaded }" :src="avatarUrl || defaultAvatar" mode="aspectFill" @load="avatarLoaded = true" />
        <!-- 上传平滑进度条：每次拿到真实进度用位移挪过去，600ms 过渡补平；
             正在挪时来了新进度就从此刻接着挪，不做假进度 -->
        <view v-if="uploading" class="upload-progress" @click.stop>
          <view class="upload-track">
            <view class="upload-fill" :style="{ transform: `translateX(${progress * 100 - 100}%)` }" />
          </view>
          <text class="upload-pct">{{ Math.round(progress * 100) }}%</text>
        </view>
        <view class="avatar-tip" v-else>点击更换头像</view>
      </view>
      <!-- 头像违规反馈：重新上传合规头像后提示自动消除 -->
      <view v-if="avatarBanned" class="avatar-ban-notice">
        <view class="ban-badge">!</view>
        <view class="ban-body">
          <view class="ban-title">头像违规，已重置为默认头像</view>
          <view class="ban-desc">
            {{ banReason ? '原因：' + banReason + '。' : '' }}请重新上传合规头像，上传后即可恢复
          </view>
        </view>
      </view>
    </view>

    <view v-if="!loaded" class="card skeleton">
      <view class="form-item">
        <view class="sk sk-label"></view>
        <view class="sk sk-input"></view>
      </view>
      <view class="form-item">
        <view class="sk sk-label"></view>
        <view class="sk sk-input"></view>
      </view>
      <view class="form-item">
        <view class="sk sk-label"></view>
        <view class="dorm-grid">
          <view class="sk sk-picker"></view>
          <view class="sk sk-picker"></view>
          <view class="sk sk-picker"></view>
          <view class="sk sk-picker"></view>
        </view>
      </view>
      <view class="sk sk-btn"></view>
    </view>
    <view v-else class="card">
      <view class="form-item">
        <view class="form-label">昵称</view>
        <uni-easyinput v-model="form.nickname" placeholder="1-64位昵称" :maxlength="64" />
      </view>

      <view class="form-item">
        <view class="form-label">性别</view>
        <picker :range="genderOptions" :value="form.gender" @change="onGenderChange">
          <view class="picker-value">{{ genderOptions[form.gender] }}</view>
        </picker>
      </view>

      <view class="form-item">
        <view class="form-label">宿舍（选填，依次选择区、楼栋、楼层、房间）</view>
        <view class="dorm-tip" v-if="dormPath && dormTouched === 0">当前宿舍：{{ dormPath }}</view>
        <view class="dorm-tip" v-else-if="!dormPath && dormTouched === 0">不设置宿舍也可保存资料</view>
        <view class="dorm-grid">
          <picker
            :range="areaNames"
            :disabled="areasLoading || !areas.length"
            @change="onAreaChange"
          >
            <view class="dorm-picker" :class="{ filled: !!areaId }">
              {{ areaName || '宿舍区' }}
            </view>
          </picker>
          <picker
            :range="buildingNames"
            :disabled="!areaId || !buildings.length"
            @change="onBuildingChange"
          >
            <view class="dorm-picker" :class="{ filled: !!buildingId }">
              {{ buildingName || '楼栋' }}
            </view>
          </picker>
          <picker
            :range="floorNames"
            :disabled="!buildingId || !floors.length"
            @change="onFloorChange"
          >
            <view class="dorm-picker" :class="{ filled: !!floorId }">
              {{ floorName || '楼层' }}
            </view>
          </picker>
          <picker
            :range="roomNames"
            :disabled="!floorId || !rooms.length"
            @change="onRoomChange"
          >
            <view class="dorm-picker" :class="{ filled: !!roomId }">
              {{ roomName || '宿舍房间' }}
            </view>
          </picker>
        </view>
        <view class="dorm-tip warn" v-if="dormFailed">宿舍数据加载失败，可暂不设置</view>
        <view
          class="dorm-clear"
          v-if="dormTouched !== 0 || originalRoomId"
          @click="clearDorm"
        >
          清除宿舍选择
        </view>
      </view>

      <view class="btn-primary" :class="{ disabled: saving }" @click="handleSave">
        {{ saving ? '保存中...' : '保存' }}
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import NavBarBack from '../../components/NavBarBack.vue'
import {
  getUserInfo,
  updateProfile,
  uploadAvatar,
  getDormAreas,
  getDormBuildings,
  getDormFloors,
  getDormRooms
} from '../../api/user'

const form = reactive({
  nickname: '',
  gender: 0
})
const avatarUrl = ref('')
const saving = ref(false)
const genderOptions = ['未知', '男', '女']
// 首屏骨架：用户资料首次拉取结束（成功或失败）前显示占位块
const loaded = ref(false)

const defaultAvatar = '/static/default-avatar.jpg'

// 头像违规反馈：B端封禁后下发，重新上传后自动消除
const avatarBanned = ref(false)
const banReason = ref('')

// 头像上传：真实进度（0~1）驱动平滑进度条；头像图模糊渐显
const uploading = ref(false)
const progress = ref(0)
const avatarLoaded = ref(false)

// 宿舍级联：区 → 楼栋 → 楼层 → 房间
const areas = ref([])
const buildings = ref([])
const floors = ref([])
const rooms = ref([])
const areasLoading = ref(false)
const dormFailed = ref(false)

const areaId = ref(null)
const buildingId = ref(null)
const floorId = ref(null)
const roomId = ref(null)

const dormTouched = ref(0) // 0-未改动 1-已选择 2-已清除
const originalRoomId = ref(null)
const dormPath = ref('')

const areaNames = computed(() => areas.value.map((a) => a.name))
const buildingNames = computed(() => buildings.value.map((b) => b.name))
const floorNames = computed(() => floors.value.map((f) => f.name))
const roomNames = computed(() => rooms.value.map((r) => r.name))

const areaName = computed(() => areas.value.find((a) => a.id === areaId.value)?.name || '')
const buildingName = computed(
  () => buildings.value.find((b) => b.id === buildingId.value)?.name || ''
)
const floorName = computed(() => floors.value.find((f) => f.id === floorId.value)?.name || '')
const roomName = computed(() => rooms.value.find((r) => r.id === roomId.value)?.name || '')

async function loadAreas() {
  areasLoading.value = true
  dormFailed.value = false
  try {
    areas.value = await getDormAreas()
  } catch (e) {
    // 后端宿舍接口未就绪时静默降级，不影响保存其他资料
    dormFailed.value = true
  } finally {
    areasLoading.value = false
  }
}

function resetCascade() {
  buildingId.value = null
  floorId.value = null
  roomId.value = null
  buildings.value = []
  floors.value = []
  rooms.value = []
}

async function onAreaChange(e) {
  const area = areas.value[Number(e.detail.value)]
  if (!area) return
  areaId.value = area.id
  dormTouched.value = 1
  resetCascade()
  try {
    buildings.value = await getDormBuildings(area.id)
  } catch (err) {
    buildings.value = []
  }
}

async function onBuildingChange(e) {
  const building = buildings.value[Number(e.detail.value)]
  if (!building) return
  buildingId.value = building.id
  dormTouched.value = 1
  floorId.value = null
  roomId.value = null
  floors.value = []
  rooms.value = []
  try {
    floors.value = await getDormFloors(building.id)
  } catch (err) {
    floors.value = []
  }
}

async function onFloorChange(e) {
  const floor = floors.value[Number(e.detail.value)]
  if (!floor) return
  floorId.value = floor.id
  dormTouched.value = 1
  roomId.value = null
  rooms.value = []
  try {
    rooms.value = await getDormRooms(floor.id)
  } catch (err) {
    rooms.value = []
  }
}

function onRoomChange(e) {
  const room = rooms.value[Number(e.detail.value)]
  if (!room) return
  roomId.value = room.id
  dormTouched.value = 1
}

function clearDorm() {
  dormTouched.value = 2
  areaId.value = null
  originalRoomId.value = null
  dormPath.value = ''
  resetCascade()
}

onShow(() => {
  getUserInfo()
    .then((data) => {
      if (!data) return
      form.nickname = data.nickname || ''
      form.gender = data.gender ?? 0
      avatarUrl.value = data.avatarUrl || ''
      originalRoomId.value = data.dormRoomId ?? null
      dormPath.value = data.dormPath || ''
      avatarBanned.value = data.avatarStatus === 1
      banReason.value = data.avatarBanReason || ''
    })
    .catch(() => {})
    .finally(() => {
      loaded.value = true
    })
  loadAreas()
})

function onGenderChange(e) {
  form.gender = Number(e.detail.value)
}

function chooseAvatar() {
  if (uploading.value) return
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    success: (res) => {
      const filePath = res.tempFilePaths[0]
      uploading.value = true
      progress.value = 0
      avatarLoaded.value = false
      // 真实进度驱动：每次事件把填充条用位移挪到对应位置，600ms 过渡补平
      uploadAvatar(filePath, (p) => {
        progress.value = p
      })
        .then((url) => {
          avatarUrl.value = url
          // 重新上传成功即视为整改完成，消除违规提示
          avatarBanned.value = false
          banReason.value = ''
          uni.showToast({ title: '头像已更新', icon: 'success' })
        })
        .catch(() => {})
        .finally(() => {
          uploading.value = false
        })
    }
  })
}

function handleSave() {
  if (saving.value) return
  if (form.nickname && form.nickname.trim().length < 1) {
    uni.showToast({ title: '昵称不能为空', icon: 'none' })
    return
  }
  let dormRoomId
  if (dormTouched.value === 2) {
    dormRoomId = null
  } else if (dormTouched.value === 1) {
    if (!roomId.value) {
      uni.showToast({ title: '请选择到具体宿舍房间', icon: 'none' })
      return
    }
    dormRoomId = roomId.value
  } else {
    dormRoomId = originalRoomId.value
  }
  saving.value = true
  updateProfile({
    nickname: form.nickname || undefined,
    gender: form.gender,
    dormRoomId
  })
    .then(() => {
      uni.showToast({ title: '保存成功', icon: 'success' })
      setTimeout(() => {
        uni.navigateBack()
      }, 600)
    })
    .catch(() => {})
    .finally(() => {
      saving.value = false
    })
}
</script>

<style scoped>
/* 首屏骨架占位块 */
.sk-avatar {
  width: 160rpx;
  height: 160rpx;
  border-radius: 50%;
}

.sk-avatar-tip {
  width: 160rpx;
  height: 24rpx;
}

.sk-label {
  width: 46%;
  height: 26rpx;
  margin-bottom: 16rpx;
}

.sk-input {
  width: 100%;
  height: 80rpx;
  border-radius: 14rpx;
}

.sk-picker {
  height: 76rpx;
  border-radius: 14rpx;
}

.sk-btn {
  height: 88rpx;
  border-radius: 999rpx;
  margin-top: 4rpx;
}

.avatar-row {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
  padding: 16rpx 0;
}

/* 头像违规提示：弱警示底 */
.avatar-ban-notice {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  background: var(--warn-weak);
  border: 1rpx solid var(--warn);
  border-radius: 16rpx;
  padding: 20rpx;
  margin-top: 20rpx;
}

.ban-badge {
  width: 36rpx;
  height: 36rpx;
  border-radius: 50%;
  background: var(--warn);
  color: #ffffff;
  font-size: 24rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.ban-body {
  flex: 1;
  min-width: 0;
}

.ban-title {
  font-size: 26rpx;
  font-weight: 600;
  color: var(--warn);
}

.ban-desc {
  margin-top: 6rpx;
  font-size: 22rpx;
  color: var(--text-2);
  line-height: 1.5;
}

.avatar {
  width: 160rpx;
  height: 160rpx;
  border-radius: 50%;
  background: var(--bg);
}

/* 上传进度条：填充条满宽，用位移露头；transition 600ms 补平每次真实进度 */
.upload-progress {
  display: flex;
  align-items: center;
  gap: 16rpx;
  width: 360rpx;
}

.upload-track {
  flex: 1;
  height: 8rpx;
  border-radius: 999rpx;
  background: var(--divider);
  overflow: hidden;
}

.upload-fill {
  width: 100%;
  height: 100%;
  background: var(--brand);
  transform: translateX(-100%);
  transition: transform 600ms var(--ease-out-quint);
}

.upload-pct {
  font-size: 24rpx;
  color: var(--text-2);
  font-variant-numeric: tabular-nums;
  min-width: 64rpx;
  text-align: right;
}

.avatar-tip {
  font-size: 24rpx;
  color: var(--brand);
}

.picker-value {
  height: 80rpx;
  line-height: 80rpx;
  color: var(--text-1);
}

.dorm-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16rpx;
  margin-top: 12rpx;
}

.dorm-picker {
  height: 76rpx;
  line-height: 76rpx;
  padding: 0 20rpx;
  border: 2rpx solid var(--card-edge);
  border-radius: 14rpx;
  color: var(--text-2);
  font-size: 26rpx;
  background: var(--card);
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  box-sizing: border-box;
}

.dorm-picker.filled {
  border-color: var(--brand);
  color: var(--text-1);
}

.dorm-tip {
  margin-top: 12rpx;
  font-size: 24rpx;
  color: var(--brand-strong);
}

.dorm-tip.warn {
  color: var(--warn);
}

.dorm-clear {
  margin-top: 12rpx;
  font-size: 24rpx;
  color: var(--bad);
}
</style>
