<template>
  <view class="page">
    <nav-bar-back title="编辑资料" />
    <view class="card">
      <view class="avatar-row" @click="chooseAvatar">
        <image class="avatar" :src="avatarUrl || defaultAvatar" mode="aspectFill" />
        <view class="avatar-tip">点击更换头像</view>
      </view>
    </view>

    <view class="card">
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

const defaultAvatar = '/static/default-avatar.jpg'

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
    })
    .catch(() => {})
  loadAreas()
})

function onGenderChange(e) {
  form.gender = Number(e.detail.value)
}

function chooseAvatar() {
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    success: (res) => {
      const filePath = res.tempFilePaths[0]
      uni.showLoading({ title: '上传中...' })
      uploadAvatar(filePath)
        .then((url) => {
          avatarUrl.value = url
          uni.showToast({ title: '头像已更新', icon: 'success' })
        })
        .catch(() => {})
        .finally(() => {
          uni.hideLoading()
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
.avatar-row {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
  padding: 16rpx 0;
}

.avatar {
  width: 160rpx;
  height: 160rpx;
  border-radius: 50%;
  background: #f5f6fa;
}

.avatar-tip {
  font-size: 24rpx;
  color: #2563eb;
}

.picker-value {
  height: 80rpx;
  line-height: 80rpx;
  color: #303133;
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
  border: 2rpx solid #e5e7eb;
  border-radius: 14rpx;
  color: #6b7280;
  font-size: 26rpx;
  background: #ffffff;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  box-sizing: border-box;
}

.dorm-picker.filled {
  border-color: #2563eb;
  color: #1f2937;
}

.dorm-tip {
  margin-top: 12rpx;
  font-size: 24rpx;
  color: #1d4ed8;
}

.dorm-tip.warn {
  color: #b45309;
}

.dorm-clear {
  margin-top: 12rpx;
  font-size: 24rpx;
  color: #c0392b;
}
</style>
