<template>
  <div class="page-container">
    <el-card>
      <template #header><span>操作ログ</span></template>
      <el-row :gutter="16" class="filter-row">
        <el-col :span="3">
          <el-select v-model="filters.operationType" placeholder="操作種別" clearable @change="loadData">
            <el-option label="全て" value="ALL" />
            <el-option label="入退寮" value="OCCUPANCY" /><el-option label="寮費" value="FEE" /><el-option label="備品" value="EQUIPMENT" />
          </el-select>
        </el-col>
        <el-col :span="5">
          <el-date-picker v-model="dateRange" type="daterange" range-separator="〜" start-placeholder="開始日" end-placeholder="終了日" value-format="YYYY-MM-DD" @change="loadData" style="width:100%" />
        </el-col>
        <el-col :span="3">
          <el-input v-model="filters.operator" placeholder="操作者" clearable @keyup.enter="loadData" @clear="loadData" />
        </el-col>
        <el-col :span="3"><el-input v-model="filters.keyword" placeholder="対象検索" clearable @keyup.enter="loadData" @clear="loadData" /></el-col>
        <el-col :span="4"><el-button type="primary" @click="loadData">検索</el-button><el-button @click="exportData">エクスポート</el-button></el-col>
      </el-row>
      <el-table :data="tableData" stripe v-loading="loading" style="margin-top:16px" @row-click="openDetail">
        <el-table-column type="index" label="番号" width="60" align="center" />
        <el-table-column label="種別" width="90">
          <template #default="{ row }">
            <el-tag :type="row.operationType === 'OCCUPANCY' ? 'primary' : row.operationType === 'FEE' ? 'success' : 'warning'" size="small">{{ row.operationTypeLabel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="targetDesc" label="対象" min-width="200" show-overflow-tooltip />
        <el-table-column prop="action" label="操作" width="100" />
        <el-table-column prop="operator" label="操作者" width="100" />
        <el-table-column prop="createdAt" label="日時" width="170" />
      </el-table>
      <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size" :total="pagination.total" :page-sizes="[20,50,100]" layout="total,sizes,prev,pager,next" style="margin-top:16px;justify-content:flex-end" @change="loadData" />
    </el-card>

    <!-- ログ詳細ドロワー -->
    <el-drawer v-model="drawerVisible" title="操作ログ詳細" size="550px">
      <template v-if="logDetail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="ログID">{{ logDetail.logId }}</el-descriptions-item>
          <el-descriptions-item label="操作種別">
            <el-tag :type="logDetail.operationType === 'OCCUPANCY' ? 'primary' : logDetail.operationType === 'FEE' ? 'success' : 'warning'" size="small">{{ logDetail.operationTypeLabel }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="操作">{{ logDetail.action }}</el-descriptions-item>
          <el-descriptions-item label="対象">{{ logDetail.targetDesc }}</el-descriptions-item>
          <el-descriptions-item label="操作者">{{ logDetail.operator }}</el-descriptions-item>
          <el-descriptions-item label="IPアドレス">{{ logDetail.ipAddress || '-' }}</el-descriptions-item>
          <el-descriptions-item label="日時">{{ logDetail.createdAt }}</el-descriptions-item>
        </el-descriptions>
        <div style="margin-top:16px">
          <h4>変更内容（JSON Diff）</h4>
          <div style="display:flex;gap:12px;margin-top:8px">
            <div style="flex:1;background:#f5f5f5;padding:8px;border-radius:4px;font-size:12px;max-height:300px;overflow:auto">
              <div style="color:#909399;margin-bottom:4px">変更前</div>
              <pre style="margin:0;white-space:pre-wrap">{{ logDetail.beforeData ? JSON.stringify(logDetail.beforeData, null, 2) : '(データなし)' }}</pre>
            </div>
            <div style="flex:1;background:#f0f9eb;padding:8px;border-radius:4px;font-size:12px;max-height:300px;overflow:auto">
              <div style="color:#67c23a;margin-bottom:4px">変更後</div>
              <pre style="margin:0;white-space:pre-wrap">{{ logDetail.afterData ? JSON.stringify(logDetail.afterData, null, 2) : '(データなし)' }}</pre>
            </div>
          </div>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAuditLogs, getAuditLog, exportAuditLogs } from '@/api/audit'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const filters = reactive({ operationType: '', operator: '', keyword: '' })
const dateRange = ref([])
const pagination = reactive({ page: 1, size: 20, total: 0 })

const drawerVisible = ref(false)
const logDetail = ref(null)

const loadData = async () => {
  loading.value = true
  try {
    const params = { page: pagination.page, size: pagination.size }
    for (const [k, v] of Object.entries(filters)) {
      if (v && v !== 'ALL') params[k] = v
    }
    if (dateRange.value?.length === 2) { params.startDate = dateRange.value[0]; params.endDate = dateRange.value[1] }
    const res = await getAuditLogs(params)
    tableData.value = res.data?.items || []
    pagination.total = res.data?.total || 0
  } finally { loading.value = false }
}

const exportData = async () => {
  try {
    const params = {}
    for (const [k, v] of Object.entries(filters)) {
      if (v && v !== 'ALL') params[k] = v
    }
    if (dateRange.value?.length === 2) { params.startDate = dateRange.value[0]; params.endDate = dateRange.value[1] }
    const res = await exportAuditLogs(params)
    const url = window.URL.createObjectURL(new Blob([res.data])); const a = document.createElement('a'); a.href = url; a.download = '操作ログ.xlsx'; a.click(); window.URL.revokeObjectURL(url); ElMessage.success('エクスポートしました')
  } catch (e) { /* */ }
}

const openDetail = async (row) => {
  drawerVisible.value = true
  logDetail.value = null
  try {
    const res = await getAuditLog(row.logId)
    logDetail.value = res.data
  } catch (e) { drawerVisible.value = false }
}

onMounted(loadData)
</script>

<style scoped>
.page-container { padding: 0; }
.filter-row { padding: 0; }
</style>
