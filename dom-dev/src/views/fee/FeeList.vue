<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>寮費管理</span>
          <div>
            <el-button type="success" @click="exportData">エクスポート</el-button>
            <el-button type="primary" @click="openGenerateDialog">寮費を生成</el-button>
          </div>
        </div>
      </template>
      <el-row :gutter="16" class="filter-row">
        <el-col :span="4">
          <el-input v-model="filters.targetYm" placeholder="対象年月(YYYYMM)" clearable @keyup.enter="loadData" />
        </el-col>
        <el-col :span="4">
          <el-input v-model="filters.employeeId" placeholder="社員ID" clearable @keyup.enter="loadData" />
        </el-col>
        <el-col :span="3">
          <el-select v-model="filters.status" placeholder="状態" clearable @change="loadData">
            <el-option label="全て" value="ALL" />
            <el-option label="草稿" value="DRAFT" /><el-option label="確定" value="CONFIRMED" />
          </el-select>
        </el-col>
        <el-col :span="4"><el-button type="primary" @click="loadData">検索</el-button></el-col>
      </el-row>
      <el-table :data="tableData" stripe v-loading="loading" style="margin-top:16px">
        <el-table-column type="index" label="番号" width="60" align="center" />
        <el-table-column prop="feeId" label="寮費ID" width="110" />
        <el-table-column prop="employeeName" label="社員名" width="110" />
        <el-table-column label="対象年月" width="100">
          <template #default="{ row }">{{ formatYm(row.targetYearMonth) }}</template>
        </el-table-column>
        <el-table-column prop="dormitoryName" label="寮" width="130" />
        <el-table-column prop="roomName" label="部屋" width="90" />
        <el-table-column prop="areaSqm" label="面積(㎡)" width="90" align="center" />
        <el-table-column prop="stayDays" label="日数" width="70" align="center" />
        <el-table-column prop="calculatedAmount" label="算出金額" width="110" align="right">
          <template #default="{ row }">{{ row.calculatedAmount?.toLocaleString() }} 円</template>
        </el-table-column>
        <el-table-column label="状態" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'CONFIRMED' ? 'success' : ''" size="small">{{ row.statusLabel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openDetail(row.feeId)">詳細</el-button>
            <el-button v-if="row.status === 'DRAFT'" link type="primary" size="small" @click="handleConfirm(row.feeId)">確定</el-button>
            <el-button v-else link type="warning" size="small" @click="handleUnconfirm(row.feeId)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size" :total="pagination.total" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next" style="margin-top:16px;justify-content:flex-end" @change="loadData" />
    </el-card>

    <el-dialog v-model="generateVisible" title="寮費を生成" width="400px">
      <el-form label-width="100px">
        <el-form-item label="対象年月">
          <el-input v-model="generateYm" placeholder="YYYYMM (例: 202606)" maxlength="6" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="generateVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="genLoading" @click="handleGenerate">生成</el-button>
      </template>
    </el-dialog>

    <!-- 寮費詳細ドロワー -->
    <el-drawer v-model="drawerVisible" title="寮費詳細" size="480px">
      <template v-if="feeDetail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="寮費ID">{{ feeDetail.feeId }}</el-descriptions-item>
          <el-descriptions-item label="社員">{{ feeDetail.employeeName }}</el-descriptions-item>
          <el-descriptions-item label="対象年月">{{ formatYm(feeDetail.targetYearMonth) }}</el-descriptions-item>
          <el-descriptions-item label="寮">{{ feeDetail.dormitoryName }}</el-descriptions-item>
          <el-descriptions-item label="部屋">{{ feeDetail.roomName }}</el-descriptions-item>
          <el-descriptions-item label="部屋面積">{{ feeDetail.areaSqm }} ㎡</el-descriptions-item>
          <el-descriptions-item label="入居日数">{{ feeDetail.stayDays }} 日</el-descriptions-item>
          <el-descriptions-item label="単価">{{ feeDetail.unitPrice }} 円/㎡/日</el-descriptions-item>
          <el-descriptions-item label="算出金額">
            <strong style="font-size:18px;color:#409eff">{{ feeDetail.calculatedAmount?.toLocaleString() }} 円</strong>
          </el-descriptions-item>
          <el-descriptions-item label="状態">
            <el-tag :type="feeDetail.status === 'CONFIRMED' ? 'success' : ''">{{ feeDetail.statusLabel }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="確定日時">{{ feeDetail.confirmedAt || '-' }}</el-descriptions-item>
        </el-descriptions>
        <div style="margin-top:16px;font-size:12px;color:#909399">
          <p>計算式：{{ feeDetail.areaSqm }} ㎡ × {{ feeDetail.unitPrice }} 円/㎡/日 × {{ feeDetail.stayDays }} 日 = {{ feeDetail.calculatedAmount?.toLocaleString() }} 円</p>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getFees, getFee, generateFees, confirmFee, unconfirmFee, exportFees } from '@/api/fee'

// ...existing code...

const drawerVisible = ref(false)
const feeDetail = ref(null)

const openDetail = async (feeId) => {
  drawerVisible.value = true
  feeDetail.value = null
  try {
    const res = await getFee(feeId)
    feeDetail.value = res.data
  } catch (e) { drawerVisible.value = false }
}
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const filters = reactive({ targetYm: '', employeeId: '', status: '' })
const pagination = reactive({ page: 1, size: 10, total: 0 })

const generateVisible = ref(false)
const generateYm = ref('')
const genLoading = ref(false)

const loadData = async () => {
  loading.value = true
  try {
    const params = { page: pagination.page, size: pagination.size }
    for (const [k, v] of Object.entries(filters)) {
      if (v && v !== 'ALL') params[k] = v
    }
    const res = await getFees(params)
    tableData.value = res.data?.items || []
    pagination.total = res.data?.total || 0
  } finally { loading.value = false }
}

const openGenerateDialog = () => { generateVisible.value = true }
const handleGenerate = async () => {
  if (!/^\d{6}$/.test(generateYm.value)) { ElMessage.warning('YYYYMM形式で入力してください'); return }
  genLoading.value = true
  try { await generateFees({ targetYearMonth: generateYm.value }); ElMessage.success('寮費を生成しました'); generateVisible.value = false; loadData() } finally { genLoading.value = false }
}

const handleConfirm = async (id) => { try { await confirmFee(id); ElMessage.success('確定しました'); loadData() } catch (e) { /* */ } }
const handleUnconfirm = async (id) => { try { await unconfirmFee(id); ElMessage.success('確定取消しました'); loadData() } catch (e) { /* */ } }

const exportData = async () => {
  try { const res = await exportFees(filters); const url = window.URL.createObjectURL(new Blob([res.data])); const a = document.createElement('a'); a.href = url; a.download = '寮費データ.csv'; a.click(); window.URL.revokeObjectURL(url) } catch (e) { /* */ }
}

const formatYm = (ym) => {
  if (!ym || ym.length !== 6) return ym
  return ym.slice(0, 4) + '/' + ym.slice(4)
}

onMounted(loadData)
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.filter-row { padding: 0; }
</style>
