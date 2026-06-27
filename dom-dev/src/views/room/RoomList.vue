<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>部屋一覧</span>
          <el-button type="primary" @click="openCreateDialog">部屋を追加</el-button>
        </div>
      </template>

      <el-row :gutter="16" class="filter-row">
        <el-col :span="4">
          <el-input v-model="filters.roomId" placeholder="部屋ID" clearable @keyup.enter="loadData" @clear="loadData" />
        </el-col>
        <el-col :span="4">
          <el-input v-model="filters.roomName" placeholder="部屋名" clearable @keyup.enter="loadData" @clear="loadData" />
        </el-col>
        <el-col :span="4">
          <el-select v-model="filters.dormitoryId" placeholder="寮を選択" clearable @change="loadData" filterable>
            <el-option v-for="d in dormitories" :key="d.dormitoryId" :label="d.dormitoryName" :value="d.dormitoryId" />
          </el-select>
        </el-col>
        <el-col :span="3">
          <el-select v-model="filters.type" placeholder="寮種別" clearable @change="loadData">
            <el-option label="男性寮" value="MALE" />
            <el-option label="女性寮" value="FEMALE" />
          </el-select>
        </el-col>
        <el-col :span="3">
          <el-select v-model="filters.status" placeholder="状態" clearable @change="loadData">
            <el-option label="空室" value="VACANT" />
            <el-option label="入居中" value="OCCUPIED" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-button type="primary" @click="loadData">検索</el-button>
          <el-button style="background:#f0f2f5!important;border-color:#d9d9d9!important" @click="resetFilters">リセット</el-button>
        </el-col>
      </el-row>

      <el-table :data="tableData" stripe v-loading="loading" style="margin-top:16px">
        <el-table-column type="index" label="番号" width="60" align="center" />
        <el-table-column prop="roomId" label="部屋ID" width="90" />
        <el-table-column prop="roomName" label="部屋名" min-width="120" />
        <el-table-column label="所属寮" width="140">
          <template #default="{ row }">{{ row.dormitoryName }}</template>
        </el-table-column>
        <el-table-column label="寮種別" width="90">
          <template #default="{ row }">
            <el-tag :type="row.dormitoryType === 'MALE' ? 'primary' : 'danger'" size="small">
              {{ row.dormitoryType === 'MALE' ? '男性寮' : '女性寮' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="areaSqm" label="面積(㎡)" width="90" />
        <el-table-column prop="capacity" label="定員" width="60" />
        <el-table-column label="状態" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 'VACANT' ? 'success' : 'warning'" size="small">
              {{ row.statusLabel }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="入居者" min-width="100">
          <template #default="{ row }">
            {{ row.currentOccupant?.employeeName || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="$router.push(`/rooms/${row.roomId}`)">詳細</el-button>
            <el-button link type="primary" size="small" @click="openEditDialog(row)">編集</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 追加/編集ダイアログ -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '部屋を編集' : '部屋を追加'" width="450px" @closed="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="所属寮" prop="dormitoryId">
          <el-select v-model="form.dormitoryId" :disabled="isEdit" style="width:100%" filterable>
            <el-option v-for="d in dormitories" :key="d.dormitoryId" :label="d.dormitoryName" :value="d.dormitoryId" />
          </el-select>
        </el-form-item>
        <el-form-item label="部屋名" prop="roomName">
          <el-input v-model="form.roomName" maxlength="50" />
        </el-form-item>
        <el-form-item label="面積(㎡)" prop="areaSqm">
          <el-input-number v-model="form.areaSqm" :min="0.1" :precision="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="定員" prop="capacity">
          <el-input-number v-model="form.capacity" :min="1" :max="4" style="width:100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getRoomsByDormitory, createRoom, updateRoom } from '@/api/room'
import { getDormitories } from '@/api/dormitory'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const dormitories = ref([])
const filters = reactive({ dormitoryId: '', roomId: '', type: '', status: '', roomName: '' })

const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)
const form = reactive({ dormitoryId: '', roomName: '', areaSqm: 10.0, capacity: 1 })
const editRoomId = ref('')
const rules = {
  dormitoryId: [{ required: true, message: '寮を選択してください', trigger: 'change' }],
  roomName: [{ required: true, message: '部屋名を入力してください', trigger: 'blur' }],
  areaSqm: [{ required: true, message: '面積を入力してください', trigger: 'blur' }],
  capacity: [{ required: true, message: '定員を入力してください', trigger: 'blur' }]
}

const loadDormitories = async () => {
  try {
    const res = await getDormitories({ page: 1, size: 100 })
    dormitories.value = res.data?.items || []
  } catch (e) { /* */ }
}

const loadData = async () => {
  loading.value = true
  try {
    let allRooms = []

    if (filters.dormitoryId) {
      // 特定の寮で絞り込み
      const res = await getRoomsByDormitory(filters.dormitoryId)
      const data = res.data
      allRooms = (data.rooms || []).map(r => ({
        ...r,
        dormitoryId: data.dormitoryId,
        dormitoryName: data.dormitoryName,
        dormitoryType: data.dormitoryType
      }))
    } else {
      // 全寮の部屋を取得
      for (const d of dormitories.value) {
        try {
          const res = await getRoomsByDormitory(d.dormitoryId)
          const data = res.data
          const rooms = (data.rooms || []).map(r => ({
            ...r,
            dormitoryId: data.dormitoryId,
            dormitoryName: data.dormitoryName,
            dormitoryType: data.dormitoryType
          }))
          allRooms.push(...rooms)
        } catch (e) { /* skip */ }
      }
    }

    // クライアントサイドでフィルター
    if (filters.roomId) {
      allRooms = allRooms.filter(r => r.roomId && r.roomId.includes(filters.roomId))
    }
    if (filters.type) {
      allRooms = allRooms.filter(r => r.dormitoryType === filters.type)
    }
    if (filters.status) {
      allRooms = allRooms.filter(r => r.status === filters.status)
    }
    if (filters.roomName) {
      allRooms = allRooms.filter(r => r.roomName && r.roomName.includes(filters.roomName))
    }

    // 所属寮 → 部屋ID の昇順でソート
    allRooms.sort((a, b) => {
      const cmp = (a.dormitoryId || '').localeCompare(b.dormitoryId || '')
      return cmp !== 0 ? cmp : (a.roomId || '').localeCompare(b.roomId || '')
    })

    tableData.value = allRooms
  } finally { loading.value = false }
}

const resetFilters = () => {
  Object.assign(filters, { dormitoryId: '', roomId: '', type: '', status: '', roomName: '' })
  loadData()
}

const openCreateDialog = () => {
  isEdit.value = false
  editRoomId.value = ''
  dialogVisible.value = true
}

const openEditDialog = (row) => {
  isEdit.value = true
  editRoomId.value = row.roomId
  form.dormitoryId = row.dormitoryId || ''
  form.roomName = row.roomName
  form.areaSqm = row.areaSqm
  form.capacity = row.capacity
  dialogVisible.value = true
}

const resetForm = () => {
  formRef.value?.resetFields()
  Object.assign(form, { dormitoryId: '', roomName: '', areaSqm: 10.0, capacity: 1 })
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateRoom(editRoomId.value, { dormitoryId: form.dormitoryId, roomName: form.roomName, areaSqm: form.areaSqm, capacity: form.capacity })
      ElMessage.success('更新しました')
    } else {
      await createRoom(form)
      ElMessage.success('作成しました')
    }
    dialogVisible.value = false
    loadData()
  } finally { submitLoading.value = false }
}

onMounted(async () => {
  await loadDormitories()
  loadData()
})
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.filter-row { padding: 0; }
</style>
