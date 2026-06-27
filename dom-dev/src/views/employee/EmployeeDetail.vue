<template>
  <div class="page-container" v-loading="loading">
    <el-page-header @back="$router.push('/employees')">
      <template #content><span>{{ employee?.employeeName || '社員詳細' }}</span></template>
    </el-page-header>

    <!-- 基本情報 -->
    <el-card style="margin-top:16px">
      <template #header><span>基本情報</span></template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="社員ID">{{ employee?.employeeId }}</el-descriptions-item>
        <el-descriptions-item label="氏名">{{ employee?.employeeName }}</el-descriptions-item>
        <el-descriptions-item label="区分">
          <el-tag :type="employee?.employeeType === 'CN_BUSINESS' ? 'warning' : 'primary'" size="small">{{ employee?.employeeTypeLabel }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="性別">
          <el-tag :type="employee?.gender === 'MALE' ? 'primary' : 'danger'" size="small">{{ employee?.genderLabel }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="初回利用日">{{ employee?.firstUseDate || '未設定（中国出張社員対象外）' }}</el-descriptions-item>
        <el-descriptions-item label="現在状態">{{ employee?.currentStatus || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 入退寮履歴 -->
    <el-card style="margin-top:16px">
      <template #header><span>入退寮履歴</span></template>
      <el-table :data="occupancyHistory" stripe size="small" v-loading="occLoading">
        <el-table-column type="index" label="番号" width="60" align="center" />
        <el-table-column prop="dormitoryName" label="寮" min-width="140" />
        <el-table-column prop="roomName" label="部屋" width="110" />
        <el-table-column prop="moveInDate" label="入寮日" width="110" />
        <el-table-column prop="moveOutDate" label="退寮日" width="110">
          <template #default="{ row }">
            <span v-if="row.moveOutDate">{{ row.moveOutDate }}</span>
            <el-tag v-else type="success" size="small">入居中</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="moveOutReason" label="退寮理由" min-width="130">
          <template #default="{ row }">{{ row.moveOutReason || '-' }}</template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 寮費履歴 -->
    <el-card style="margin-top:16px">
      <template #header>
        <div class="card-header">
          <span>寮費履歴</span>
          <el-button size="small" @click="exportFeeHistory">エクスポート</el-button>
        </div>
      </template>
      <el-table :data="feeHistory" stripe size="small" v-loading="feeLoading">
        <el-table-column type="index" label="番号" width="60" align="center" />
        <el-table-column label="対象年月" width="110">
          <template #default="{ row }">{{ row.targetYearMonth ? row.targetYearMonth.slice(0,4) + '/' + row.targetYearMonth.slice(4) : '' }}</template>
        </el-table-column>
        <el-table-column prop="dormitoryName" label="寮" min-width="140" />
        <el-table-column prop="roomName" label="部屋" width="100" />
        <el-table-column prop="areaSqm" label="面積(㎡)" width="90" align="center" />
        <el-table-column prop="stayDays" label="日数" width="70" align="center" />
        <el-table-column prop="calculatedAmount" label="算出金額" width="120" align="right">
          <template #default="{ row }">{{ row.calculatedAmount?.toLocaleString() }} 円</template>
        </el-table-column>
        <el-table-column label="状態" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'CONFIRMED' ? 'success' : ''" size="small">{{ row.statusLabel }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="feePage.page" v-model:page-size="feePage.size"
        :total="feePage.total" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next"
        style="margin-top:12px;justify-content:flex-end" @change="loadFeeHistory" size="small"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getEmployee } from '@/api/employee'
import { getOccupancyList } from '@/api/occupancy'
import { getEmployeeFeeHistory, exportFees } from '@/api/fee'
import { ElMessage } from 'element-plus'

const route = useRoute()
const loading = ref(false)
const employee = ref(null)

// 入退寮履歴
const occLoading = ref(false)
const occupancyHistory = ref([])

// 寮費履歴
const feeLoading = ref(false)
const feeHistory = ref([])
const feePage = reactive({ page: 1, size: 10, total: 0 })

const loadEmployee = async () => {
  loading.value = true
  try {
    const res = await getEmployee(route.params.id)
    employee.value = res.data
    document.title = `${res.data.employeeName} - 社員詳細 - 寮管理システム`
  } finally { loading.value = false }
}

const loadOccupancyHistory = async () => {
  occLoading.value = true
  try {
    const res = await getOccupancyList({ employeeId: route.params.id, size: 50 })
    occupancyHistory.value = res.data?.items || []
  } finally { occLoading.value = false }
}

const loadFeeHistory = async () => {
  feeLoading.value = true
  try {
    const res = await getEmployeeFeeHistory(route.params.id, { page: feePage.page, size: feePage.size })
    feeHistory.value = res.data?.items || []
    feePage.total = res.data?.total || 0
  } finally { feeLoading.value = false }
}

const exportFeeHistory = async () => {
  try {
    const res = await exportFees({ employeeId: route.params.id })
    const url = window.URL.createObjectURL(new Blob([res.data]))
    const a = document.createElement('a'); a.href = url
    a.download = `寮費履歴_${employee.value?.employeeName || 'unknown'}.csv`; a.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('エクスポートしました')
  } catch (e) { /* */ }
}

onMounted(() => {
  loadEmployee()
  loadOccupancyHistory()
  loadFeeHistory()
})
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
