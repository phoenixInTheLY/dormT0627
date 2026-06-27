<template>
  <div class="page-container">
    <el-page-header @back="$router.push('/dormitories')">
      <template #content><span>{{ dormitory?.dormitoryName || '寮詳細' }}</span></template>
    </el-page-header>
    <el-card style="margin-top:16px" v-loading="loading">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="寮ID">{{ dormitory?.dormitoryId }}</el-descriptions-item>
        <el-descriptions-item label="寮種別">
          <el-tag :type="dormitory?.dormitoryType === 'MALE' ? 'primary' : 'danger'">{{ dormitory?.dormitoryTypeLabel }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="住所" :span="2">{{ dormitory?.address }}</el-descriptions-item>
        <el-descriptions-item label="間取り">{{ dormitory?.layout }}</el-descriptions-item>
        <el-descriptions-item label="備考">{{ dormitory?.remarks || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card style="margin-top:16px">
      <template #header>
        <div class="card-header"><span>部屋一覧</span><el-button type="primary" size="small" @click="openRoomDialog()">部屋を追加</el-button></div>
      </template>
      <el-table :data="rooms" stripe size="small">
        <el-table-column type="index" label="番号" width="60" align="center" />
        <el-table-column prop="roomId" label="部屋ID" width="100" />
        <el-table-column prop="roomName" label="部屋名称" min-width="130" />
        <el-table-column prop="areaSqm" label="面積(㎡)" width="100" align="center" />
        <el-table-column prop="capacity" label="定員" width="80" align="center" />
        <el-table-column label="状態" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'VACANT' ? 'success' : 'warning'" size="small">{{ row.statusLabel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="currentOccupant?.employeeName" label="入居者" min-width="100">
          <template #default="{ row }">{{ row.currentOccupant?.employeeName || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="$router.push(`/rooms/${row.roomId}`)">詳細</el-button>
            <el-button link type="primary" size="small" @click="openRoomDialog(row)">編集</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="roomDialogVisible" :title="isRoomEdit ? '部屋を編集' : '部屋を追加'" width="450px" @closed="resetRoomForm">
      <el-form ref="roomFormRef" :model="roomForm" :rules="roomRules" label-width="100px">
        <el-form-item label="部屋名称" prop="roomName">
          <el-input v-model="roomForm.roomName" maxlength="50" placeholder="例: 洋室" />
        </el-form-item>
        <el-form-item label="面積(㎡)" prop="areaSqm">
          <el-input-number v-model="roomForm.areaSqm" :min="0.1" :precision="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="定員" prop="capacity">
          <el-input-number v-model="roomForm.capacity" :min="1" :max="4" style="width:100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roomDialogVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="roomSubmitting" @click="handleRoomSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getDormitory } from '@/api/dormitory'
import { getRoomsByDormitory, createRoom, updateRoom } from '@/api/room'
import { ElMessage } from 'element-plus'

const route = useRoute()
const loading = ref(false)
const dormitory = ref(null)
const rooms = ref([])

const roomDialogVisible = ref(false)
const isRoomEdit = ref(false)
const roomSubmitting = ref(false)
const roomFormRef = ref(null)
const roomForm = reactive({ roomName: '', areaSqm: 12.0, capacity: 1 })
const roomRules = {
  roomName: [{ required: true, message: '部屋名称を入力してください', trigger: 'blur' }],
  areaSqm: [{ required: true, message: '面積を入力してください', trigger: 'blur' }],
  capacity: [{ required: true, message: '定員を入力してください', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const [dRes, rRes] = await Promise.all([getDormitory(route.params.id), getRoomsByDormitory(route.params.id)])
    dormitory.value = dRes.data
    rooms.value = rRes.data?.rooms || []
  } finally { loading.value = false }
}

const openRoomDialog = (row) => {
  isRoomEdit.value = !!row
  if (row) Object.assign(roomForm, row)
  roomDialogVisible.value = true
}

const resetRoomForm = () => {
  roomFormRef.value?.resetFields()
  Object.assign(roomForm, { roomName: '', areaSqm: 12.0, capacity: 1 })
}

const handleRoomSubmit = async () => {
  const valid = await roomFormRef.value.validate().catch(() => false)
  if (!valid) return
  roomSubmitting.value = true
  try {
    if (isRoomEdit.value) {
      await updateRoom(roomForm.roomId, roomForm)
    } else {
      await createRoom({ ...roomForm, dormitoryId: route.params.id })
    }
    ElMessage.success(isRoomEdit.value ? '更新しました' : '作成しました')
    roomDialogVisible.value = false
    loadData()
  } finally { roomSubmitting.value = false }
}

onMounted(loadData)
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
