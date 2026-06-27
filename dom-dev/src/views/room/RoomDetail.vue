<template>
  <div class="page-container" v-loading="loading">
    <el-page-header @back="$router.back()">
      <template #content><span>{{ room?.roomName || '部屋詳細' }}</span></template>
    </el-page-header>
    <el-card style="margin-top:16px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="部屋ID">{{ room?.roomId }}</el-descriptions-item>
        <el-descriptions-item label="状態">
          <el-tag :type="room?.status === 'VACANT' ? 'success' : 'warning'">{{ room?.statusLabel }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="所属寮">{{ room?.dormitoryName }}</el-descriptions-item>
        <el-descriptions-item label="寮種別">
          <el-tag :type="room?.dormitoryType === 'MALE' ? 'primary' : 'danger'" size="small">{{ room?.dormitoryType === 'MALE' ? '男性寮' : '女性寮' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="面積">{{ room?.areaSqm }} ㎡</el-descriptions-item>
        <el-descriptions-item label="定員">{{ room?.capacity }} 名</el-descriptions-item>
      </el-descriptions>
      <div style="margin-top:16px" v-if="room?.currentOccupant?.employeeId">
        <el-button type="warning" @click="openMoveOutDialog">退寮登録</el-button>
        <el-button @click="openEquipmentPanel">備品処理</el-button>
      </div>
      <div style="margin-top:16px" v-else>
        <el-button type="success" @click="$router.push('/occupancy')">入居登録</el-button>
      </div>
    </el-card>

    <el-card style="margin-top:16px">
      <template #header><span>入居履歴</span></template>
      <el-table :data="history" stripe size="small">
        <el-table-column prop="employeeName" label="社員名" width="120" />
        <el-table-column prop="moveInDate" label="入寮日" width="110" />
        <el-table-column prop="moveOutDate" label="退寮日" width="110">
          <template #default="{ row }">{{ row.moveOutDate || '入居中' }}</template>
        </el-table-column>
        <el-table-column prop="moveOutReason" label="退寮理由" min-width="150">
          <template #default="{ row }">{{ row.moveOutReason || '-' }}</template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 備品処理パネル -->
    <el-card style="margin-top:16px">
      <template #header>
        <div class="card-header"><span>備品処理履歴</span><el-button size="small" type="primary" @click="openEquipmentDialog()">処理を追加</el-button></div>
      </template>
      <el-table :data="equipmentProcesses" stripe size="small" v-loading="epLoading">
        <el-table-column prop="equipmentName" label="備品名" min-width="140" />
        <el-table-column label="処理方式" width="100">
          <template #default="{ row }">
            <el-tag :type="row.processType === 'STORE' ? 'primary' : row.processType === 'REUSE' ? 'success' : 'danger'" size="small">{{ row.processTypeLabel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="storageLocation" label="保管場所" width="120">
          <template #default="{ row }">{{ row.storageLocation || '-' }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状態" width="90" />
        <el-table-column prop="processedAt" label="処理日" width="160" />
      </el-table>
    </el-card>

    <!-- 備品処理ダイアログ -->
    <el-dialog v-model="epDialogVisible" title="備品処理" width="450px">
      <el-form ref="epFormRef" :model="epForm" :rules="epRules" label-width="90px">
        <el-form-item label="備品" prop="equipmentId">
          <el-select v-model="epForm.equipmentId" placeholder="備品を選択" style="width:100%">
            <el-option v-for="e in equipmentOptions" :key="e.equipmentId" :label="e.equipmentName" :value="e.equipmentId" />
          </el-select>
        </el-form-item>
        <el-form-item label="処理方式" prop="processType">
          <el-select v-model="epForm.processType" style="width:100%">
            <el-option label="廃棄" value="DISPOSE" /><el-option label="保管" value="STORE" /><el-option label="次回利用" value="REUSE" />
          </el-select>
        </el-form-item>
        <el-form-item label="保管場所" prop="storageLocation" v-if="epForm.processType === 'STORE'">
          <el-input v-model="epForm.storageLocation" placeholder="例: 倉庫A-1" maxlength="255" />
        </el-form-item>
        <el-form-item label="状態" prop="status">
          <el-select v-model="epForm.status" style="width:100%">
            <el-option label="完了" value="COMPLETED" /><el-option label="処理中" value="IN_PROGRESS" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="epDialogVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="epSubmitting" @click="handleEquipmentSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getRoom, getRoomOccupancyHistory } from '@/api/room'
import { moveOut } from '@/api/occupancy'
import { getEquipmentMaster, getEquipmentProcessByOccupancy, createEquipmentProcess } from '@/api/equipment'
import { ElMessage } from 'element-plus'

const route = useRoute()
const loading = ref(false)
const room = ref(null)
const history = ref([])

// 備品処理
const epLoading = ref(false)
const equipmentProcesses = ref([])
const equipmentOptions = ref([])
const epDialogVisible = ref(false)
const epSubmitting = ref(false)
const epFormRef = ref(null)
const epForm = reactive({ equipmentId: '', processType: 'STORE', storageLocation: '', status: 'COMPLETED' })
const epRules = {
  equipmentId: [{ required: true, message: '備品を選択してください', trigger: 'change' }],
  processType: [{ required: true, message: '処理方式を選択してください', trigger: 'change' }],
  storageLocation: [{ required: true, message: '保管場所を入力してください', trigger: 'blur' }],
  status: [{ required: true, message: '状態を選択してください', trigger: 'change' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const [rRes, hRes] = await Promise.all([getRoom(route.params.roomId), getRoomOccupancyHistory(route.params.roomId)])
    room.value = rRes.data
    history.value = hRes.data || []
    // 現在入居中なら備品処理履歴も読み込む
    if (rRes.data?.currentOccupant?.occupancyId) {
      loadEquipmentProcesses(rRes.data.currentOccupant.occupancyId)
    }
  } finally { loading.value = false }
}

const openMoveOutDialog = async () => {
  const { value: formData } = await import('element-plus').then(m => m.ElMessageBox.prompt('退寮日と理由を入力してください', '退寮登録', {
    confirmButtonText: '確定', cancelButtonText: 'キャンセル',
    inputPattern: /^\d{4}-\d{2}-\d{2}.*/, inputErrorMessage: '日付形式(YYYY-MM-DD)で入力してください'
  }))
  if (formData) {
    try {
      const [date, ...reasonParts] = formData.split(' ')
      await moveOut(room.value.currentOccupant.occupancyId, { moveOutDate: date, moveOutReason: reasonParts.join(' ') })
      ElMessage.success('退寮を登録しました'); loadData()
    } catch (e) { /* */ }
  }
}

const openEquipmentPanel = async () => {
  if (!room.value?.currentOccupant?.occupancyId) return
  await loadEquipmentProcesses(room.value.currentOccupant.occupancyId)
  // 備品マスタも読み込む
  try { const res = await getEquipmentMaster(); equipmentOptions.value = res.data || [] } catch (e) { /* */ }
}

const loadEquipmentProcesses = async (occupancyId) => {
  epLoading.value = true
  try {
    const res = await getEquipmentProcessByOccupancy(occupancyId)
    equipmentProcesses.value = res.data || []
  } finally { epLoading.value = false }
}

const openEquipmentDialog = async () => {
  if (!equipmentOptions.value.length) {
    try { const res = await getEquipmentMaster(); equipmentOptions.value = res.data || [] } catch (e) { /* */ }
  }
  epDialogVisible.value = true
}

const handleEquipmentSubmit = async () => {
  const valid = await epFormRef.value.validate().catch(() => false)
  if (!valid) return
  epSubmitting.value = true
  try {
    await createEquipmentProcess({
      occupancyId: room.value.currentOccupant.occupancyId,
      ...epForm
    })
    ElMessage.success('備品処理を登録しました')
    epDialogVisible.value = false
    loadEquipmentProcesses(room.value.currentOccupant.occupancyId)
  } finally { epSubmitting.value = false }
}

onMounted(loadData)
</script>

<style scoped>
.page-container { padding: 0; }
</style>
