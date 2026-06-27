<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>初回利用日管理</span>
          <div>
            <el-button type="success" @click="exportData">長期利用者エクスポート</el-button>
          </div>
        </div>
      </template>
      <el-tabs v-model="activeTab" @tab-change="onTabChange">
        <el-tab-pane label="全社員一覧" name="all">
          <el-row :gutter="16" class="filter-row">
            <el-col :span="4">
              <el-checkbox v-model="filters.warningFlag" @change="loadData">警告対象のみ</el-checkbox>
            </el-col>
            <el-col :span="6">
              <el-input v-model="filters.keyword" placeholder="社員ID/氏名で検索" clearable @keyup.enter="loadData" @clear="loadData" />
            </el-col>
            <el-col :span="4"><el-button type="primary" @click="loadData">検索</el-button></el-col>
          </el-row>
          <el-table :data="tableData" stripe v-loading="loading" style="margin-top:16px">
            <el-table-column type="expand">
              <template #default="{ row }">
                <div style="padding:12px 40px">
                  <p><strong>初回利用日：</strong>{{ row.firstUseDate }}</p>
                  <p><strong>通算利用日数：</strong>{{ row.totalUseDays }} 日</p>
                  <p><strong>現在の寮：</strong>{{ row.currentDormitory || '-' }} / {{ row.currentRoom || '-' }}</p>
                </div>
              </template>
            </el-table-column>
            <el-table-column type="index" label="番号" width="60" align="center" />
            <el-table-column prop="employeeId" label="社員ID" width="100" />
            <el-table-column prop="employeeName" label="氏名" min-width="120">
              <template #default="{ row }">
                {{ row.employeeName }}
                <el-icon v-if="row.warningFlag" style="color:#f56c6c;margin-left:4px" :size="16"><WarningFilled /></el-icon>
              </template>
            </el-table-column>
            <el-table-column prop="employeeTypeLabel" label="区分" width="110" />
            <el-table-column prop="firstUseDate" label="初回利用日" width="120" />
            <el-table-column prop="totalUseDays" label="通算日数" width="100" align="center">
              <template #default="{ row }">
                <span :style="{ color: row.warningFlag ? '#f56c6c' : '#333', fontWeight: row.warningFlag ? 'bold' : 'normal' }">{{ row.totalUseDays }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="currentStatus" label="状態" width="90" />
          </el-table>
          <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size" :total="pagination.total" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next" style="margin-top:16px;justify-content:flex-end" @change="loadData" />
        </el-tab-pane>

        <el-tab-pane label="長期利用者一覧" name="longTerm">
          <el-row :gutter="16" class="filter-row" style="margin-bottom:12px">
            <el-col :span="4">
              <span style="line-height:32px">閾値:</span>
              <el-input-number v-model="ltThreshold" :min="365" :step="365" size="small" style="width:120px;margin-left:4px" @change="loadLongTerm" />
              <span style="line-height:32px;margin-left:4px">日</span>
            </el-col>
          </el-row>
          <el-table :data="longTermUsers" stripe v-loading="ltLoading" size="small">
            <el-table-column type="index" label="番号" width="60" align="center" />
            <el-table-column prop="employeeId" label="社員ID" width="100" />
            <el-table-column prop="employeeName" label="氏名" min-width="120">
              <template #default="{ row }">
                {{ row.employeeName }}
                <el-icon style="color:#f56c6c;margin-left:4px" :size="16"><WarningFilled /></el-icon>
              </template>
            </el-table-column>
            <el-table-column prop="firstUseDate" label="初回利用日" width="120" />
            <el-table-column prop="totalUseDays" label="通算日数" width="100" align="center">
              <template #default="{ row }">
                <span style="color:#f56c6c;font-weight:bold">{{ row.totalUseDays }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="currentDormitory" label="現在の寮" min-width="140" />
            <el-table-column prop="currentRoom" label="部屋" width="100" />
            <el-table-column prop="currentStatus" label="状態" width="90" />
          </el-table>
          <el-pagination v-model:current-page="ltPage.page" v-model:page-size="ltPage.size" :total="ltPage.total" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next" style="margin-top:12px;justify-content:flex-end" @change="loadLongTerm" size="small" />
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getFirstUseList, getLongTermUsers, exportLongTermUsers } from '@/api/firstUse'
import { ElMessage } from 'element-plus'

const activeTab = ref('all')
const loading = ref(false)
const tableData = ref([])
const filters = reactive({ keyword: '', warningFlag: false })
const pagination = reactive({ page: 1, size: 10, total: 0 })

// 長期利用者
const ltLoading = ref(false)
const longTermUsers = ref([])
const ltThreshold = ref(1095)
const ltPage = reactive({ page: 1, size: 10, total: 0 })

const loadData = async () => {
  loading.value = true
  try {
    const res = await getFirstUseList({ page: pagination.page, size: pagination.size, ...filters })
    tableData.value = res.data?.items || []
    pagination.total = res.data?.total || 0
  } finally { loading.value = false }
}

const loadLongTerm = async () => {
  ltLoading.value = true
  try {
    const res = await getLongTermUsers({ minDays: ltThreshold.value, page: ltPage.page, size: ltPage.size })
    longTermUsers.value = res.data?.items || []
    ltPage.total = res.data?.total || 0
  } finally { ltLoading.value = false }
}

const onTabChange = (tab) => {
  if (tab === 'longTerm') loadLongTerm()
  else loadData()
}

const exportData = async () => {
  try {
    const res = await exportLongTermUsers({ minDays: ltThreshold.value })
    const url = window.URL.createObjectURL(new Blob([res.data]))
    const link = document.createElement('a'); link.href = url
    link.download = '長期利用者一覧.xlsx'; link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('エクスポートしました')
  } catch (e) { /* */ }
}

const onExpand = () => {}

onMounted(loadData)
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.filter-row { padding: 0; }
</style>
