<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header"><span>入退寮管理</span><el-button type="primary" @click="openMoveInDialog()">入居登録</el-button></div>
      </template>
      <el-row :gutter="16" class="filter-row">
        <el-col :span="4">
          <el-input v-model="filters.occupancyId" placeholder="履歴ID" clearable @keyup.enter="loadData" @clear="loadData" />
        </el-col>
        <el-col :span="4">
          <el-input v-model="filters.keyword" placeholder="社員名/寮/部屋" clearable @keyup.enter="loadData" @clear="loadData" />
        </el-col>
        <el-col :span="3">
          <el-select v-model="filters.status" placeholder="状態" clearable @change="loadData">
            <el-option label="入居中" value="ACTIVE" /><el-option label="退寮済" value="COMPLETED" />
          </el-select>
        </el-col>
        <el-col :span="4"><el-button type="primary" @click="loadData">検索</el-button></el-col>
      </el-row>
      <el-table :data="tableData" stripe v-loading="loading" style="margin-top:16px">
        <el-table-column type="index" label="番号" width="60" align="center" />
        <el-table-column prop="occupancyId" label="履歴ID" width="110" />
        <el-table-column prop="employeeName" label="社員名" min-width="110" />
        <el-table-column prop="dormitoryName" label="寮" min-width="130" />
        <el-table-column prop="roomName" label="部屋" width="100" />
        <el-table-column prop="moveInDate" label="入寮日" width="110" />
        <el-table-column prop="moveOutDate" label="退寮日" width="110">
          <template #default="{ row }">{{ row.moveOutDate || '-' }}</template>
        </el-table-column>
        <el-table-column label="状態" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.moveOutDate ? 'info' : 'success'" size="small">{{ row.moveOutDate ? '退寮済' : '入居中' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button v-if="!row.moveOutDate" link type="warning" size="small" @click="openMoveOutDialog(row)">退寮</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size" :total="pagination.total" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next" style="margin-top:16px;justify-content:flex-end" @change="loadData" />
    </el-card>

    <!-- 入居ダイアログ -->
    <el-dialog v-model="moveInVisible" title="入居登録" width="550px" @closed="resetMoveInForm">
      <el-form ref="moveInFormRef" :model="moveInForm" :rules="moveInRules" label-width="100px">
        <el-form-item label="社員" prop="employeeId">
          <el-select v-model="moveInForm.employeeId" filterable remote :remote-method="searchEmployee" :loading="empSearchLoading" placeholder="社員ID/氏名で検索" style="width:100%" @change="onEmployeeSelect">
            <el-option v-for="e in employeeOptions" :key="e.employeeId" :label="`${e.employeeId} ${e.employeeName}`" :value="e.employeeId" />
          </el-select>
        </el-form-item>
        <el-form-item label="性別">
          <el-tag :type="selectedEmployee?.gender === 'MALE' ? 'primary' : 'danger'">{{ selectedEmployee?.gender === 'MALE' ? '男性' : '女性' }}</el-tag>
          <el-tag v-if="selectedEmployee" style="margin-left:8px">{{ selectedEmployee?.employeeTypeLabel }}</el-tag>
        </el-form-item>
        <el-form-item label="寮" prop="dormitoryId">
          <el-select v-model="moveInForm.dormitoryId" placeholder="寮を選択" style="width:100%" @change="onDormitorySelect">
            <el-option v-for="d in dormitoryOptions" :key="d.dormitoryId" :label="`${d.dormitoryName} (${d.dormitoryTypeLabel})`" :value="d.dormitoryId" :disabled="selectedEmployee && d.dormitoryType !== selectedEmployee.gender" />
          </el-select>
        </el-form-item>
        <el-form-item label="部屋" prop="roomId">
          <el-select v-model="moveInForm.roomId" placeholder="部屋を選択" style="width:100%">
            <el-option v-for="r in roomOptions" :key="r.roomId" :label="`${r.roomName} (${r.areaSqm}㎡ / ${r.statusLabel})`" :value="r.roomId" :disabled="r.status !== 'VACANT'" />
          </el-select>
        </el-form-item>
        <el-form-item label="入寮日" prop="moveInDate">
          <el-date-picker v-model="moveInForm.moveInDate" type="date" placeholder="入寮日を選択" style="width:100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="予想退寮日">
          <el-date-picker v-model="moveInForm.expectedMoveOutDate" type="date" placeholder="任意" style="width:100%" value-format="YYYY-MM-DD" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="moveInVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="moveInSubmitting" @click="handleMoveIn">登録</el-button>
      </template>
    </el-dialog>

    <!-- 退寮ダイアログ -->
    <el-dialog v-model="moveOutVisible" title="退寮登録" width="400px">
      <el-form ref="moveOutFormRef" :model="moveOutForm" :rules="moveOutRules" label-width="100px">
        <el-form-item label="退寮日" prop="moveOutDate">
          <el-date-picker v-model="moveOutForm.moveOutDate" type="date" placeholder="退寮日を選択" style="width:100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="退寮理由">
          <el-input v-model="moveOutForm.moveOutReason" maxlength="255" placeholder="任意" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="moveOutVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="moveOutSubmitting" @click="handleMoveOut">退寮</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getOccupancyList, moveIn, moveOut, checkConflict } from '@/api/occupancy'
import { searchEmployees } from '@/api/employee'
import { getDormitories } from '@/api/dormitory'
import { getRoomsByDormitory } from '@/api/room'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const filters = reactive({ occupancyId: '', keyword: '', status: '' })
const pagination = reactive({ page: 1, size: 10, total: 0 })

// 入居
const moveInVisible = ref(false)
const moveInSubmitting = ref(false)
const moveInFormRef = ref(null)
const moveInForm = reactive({ employeeId: '', dormitoryId: '', roomId: '', moveInDate: '', expectedMoveOutDate: '' })
const moveInRules = {
  employeeId: [{ required: true, message: '社員を選択してください', trigger: 'change' }],
  dormitoryId: [{ required: true, message: '寮を選択してください', trigger: 'change' }],
  roomId: [{ required: true, message: '部屋を選択してください', trigger: 'change' }],
  moveInDate: [{ required: true, message: '入寮日を選択してください', trigger: 'change' }]
}
const employeeOptions = ref([])
const selectedEmployee = ref(null)
const dormitoryOptions = ref([])
const roomOptions = ref([])
const empSearchLoading = ref(false)

// 退寮
const moveOutVisible = ref(false)
const moveOutSubmitting = ref(false)
const moveOutFormRef = ref(null)
const moveOutForm = reactive({ moveOutDate: '', moveOutReason: '' })
const moveOutRules = { moveOutDate: [{ required: true, message: '退寮日を選択してください', trigger: 'change' }] }
const currentMoveOutRow = ref(null)

const loadData = async () => {
  loading.value = true
  try {
    const res = await getOccupancyList({ page: pagination.page, size: pagination.size, ...filters })
    tableData.value = res.data?.items || []
    pagination.total = res.data?.total || 0
  } finally { loading.value = false }
}

const searchEmployee = async (query) => {
  if (!query || query.length < 2) { employeeOptions.value = []; return }
  empSearchLoading.value = true
  try {
    const res = await searchEmployees({ q: query, limit: 10 })
    employeeOptions.value = res.data || []
  } finally { empSearchLoading.value = false }
}

const onEmployeeSelect = (empId) => {
  selectedEmployee.value = employeeOptions.value.find(e => e.employeeId === empId) || null
  moveInForm.dormitoryId = ''; moveInForm.roomId = ''
  roomOptions.value = []
}

const openMoveInDialog = async () => {
  try { const res = await getDormitories({ size: 100 }); dormitoryOptions.value = res.data?.items || [] } catch (e) { /* */ }
  moveInVisible.value = true
}

const onDormitorySelect = async (dormId) => {
  moveInForm.roomId = ''
  try { const res = await getRoomsByDormitory(dormId); roomOptions.value = res.data?.rooms || [] } catch (e) { /* */ }
}

const resetMoveInForm = () => {
  moveInFormRef.value?.resetFields()
  Object.assign(moveInForm, { employeeId: '', dormitoryId: '', roomId: '', moveInDate: '', expectedMoveOutDate: '' })
  selectedEmployee.value = null; roomOptions.value = []
}

const handleMoveIn = async () => {
  const valid = await moveInFormRef.value.validate().catch(() => false)
  if (!valid) return
  moveInSubmitting.value = true
  try {
    // 事前重複チェック (BR-03/BR-04)
    try {
      const conflictRes = await checkConflict({
        roomId: moveInForm.roomId,
        employeeId: moveInForm.employeeId,
        moveInDate: moveInForm.moveInDate,
        expectedMoveOutDate: moveInForm.expectedMoveOutDate || ''
      })
      if (conflictRes.data?.hasConflict) {
        ElMessage.warning('期間重複の可能性があります。確認してください')
      }
    } catch (e) { /* 事前チェック失敗時はバックエンドのバリデーションに任せる */ }
    await moveIn(moveInForm)
    ElMessage.success('入居を登録しました')
    moveInVisible.value = false
    loadData()
  } finally { moveInSubmitting.value = false }
}

const openMoveOutDialog = (row) => { currentMoveOutRow.value = row; moveOutVisible.value = true }

const handleMoveOut = async () => {
  const valid = await moveOutFormRef.value.validate().catch(() => false)
  if (!valid) return
  moveOutSubmitting.value = true
  try { await moveOut(currentMoveOutRow.value.occupancyId, moveOutForm); ElMessage.success('退寮を登録しました'); moveOutVisible.value = false; loadData() }
  finally { moveOutSubmitting.value = false }
}

onMounted(loadData)
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.filter-row { padding: 0; }
</style>
