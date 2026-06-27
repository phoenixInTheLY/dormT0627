<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>社員一覧</span>
          <div style="display:flex;align-items:center;gap:12px">
            <el-switch v-model="showDeleted" active-text="削除済み" inactive-text="有効" @change="onModeSwitch" />
            <el-button v-if="!showDeleted" type="primary" @click="openDialog()">社員を追加</el-button>
          </div>
        </div>
      </template>
      <el-row :gutter="16" class="filter-row">
        <el-col :span="4">
          <el-input v-model="filters.employeeId" placeholder="社員ID" clearable @keyup.enter="loadData" @clear="loadData" />
        </el-col>
        <el-col :span="5">
          <el-input v-model="filters.keyword" placeholder="氏名" clearable @keyup.enter="loadData" @clear="loadData" />
        </el-col>
        <el-col :span="4">
          <el-select v-model="filters.employeeType" placeholder="社員区分" clearable @change="loadData">
            <el-option label="全て" value="ALL" />
            <el-option label="日本正社員" value="JP_REGULAR" /><el-option label="日本契約社員" value="JP_CONTRACT" /><el-option label="中国出張社員" value="CN_BUSINESS" />
          </el-select>
        </el-col>
        <el-col :span="3">
          <el-select v-model="filters.gender" placeholder="性別" clearable @change="loadData">
            <el-option label="全て" value="ALL" />
            <el-option label="男性" value="MALE" /><el-option label="女性" value="FEMALE" />
          </el-select>
        </el-col>
        <el-col :span="5">
          <el-button type="primary" @click="loadData">検索</el-button>
          <el-button style="background:#f0f2f5!important;border-color:#d9d9d9!important" @click="resetFilters">リセット</el-button>
        </el-col>
      </el-row>
      <el-table :data="tableData" stripe v-loading="loading" style="margin-top:16px">
        <el-table-column type="index" label="番号" width="60" align="center" />
        <el-table-column prop="employeeId" label="社員ID" width="100" />
        <el-table-column prop="employeeName" label="氏名" min-width="120" />
        <el-table-column label="区分" width="120">
          <template #default="{ row }">
            <el-tag :type="row.employeeType === 'CN_BUSINESS' ? 'warning' : 'primary'" size="small">{{ row.employeeTypeLabel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="genderLabel" label="性別" width="70" />
        <el-table-column prop="firstUseDate" label="初回利用日" width="110">
          <template #default="{ row }">{{ row.firstUseDate || '-' }}</template>
        </el-table-column>
        <el-table-column prop="currentStatus" label="状態" width="90" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <template v-if="showDeleted">
              <el-popconfirm title="復元しますか？" @confirm="handleRestore(row.employeeId)">
                <template #reference><el-button link type="success" size="small">復元</el-button></template>
              </el-popconfirm>
            </template>
            <template v-else>
              <el-button link type="primary" size="small" @click="$router.push(`/employees/${row.employeeId}`)">詳細</el-button>
              <el-button link type="primary" size="small" @click="openDialog(row)">編集</el-button>
              <el-popconfirm title="削除しますか？" @confirm="handleDelete(row.employeeId)">
                <template #reference><el-button link type="danger" size="small">削除</el-button></template>
              </el-popconfirm>
            </template>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size" :total="pagination.total" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next" style="margin-top:16px;justify-content:flex-end" @change="loadData" />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '社員を編集' : '社員を追加'" width="450px" @closed="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="社員ID" prop="employeeId">
          <el-input v-model="form.employeeId" :disabled="isEdit" maxlength="50" />
        </el-form-item>
        <el-form-item label="氏名" prop="employeeName">
          <el-input v-model="form.employeeName" maxlength="100" />
        </el-form-item>
        <el-form-item label="区分" prop="employeeType">
          <el-select v-model="form.employeeType" style="width:100%">
            <el-option label="日本正社員" value="JP_REGULAR" /><el-option label="日本契約社員" value="JP_CONTRACT" /><el-option label="中国出張社員" value="CN_BUSINESS" />
          </el-select>
        </el-form-item>
        <el-form-item label="性別" prop="gender">
          <el-radio-group v-model="form.gender"><el-radio value="MALE">男性</el-radio><el-radio value="FEMALE">女性</el-radio></el-radio-group>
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
import { getEmployees, getDeletedEmployees, createEmployee, updateEmployee, deleteEmployee, restoreEmployee } from '@/api/employee'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const showDeleted = ref(false)
const tableData = ref([])
const filters = reactive({ employeeId: '', employeeType: '', gender: '', keyword: '' })
const pagination = reactive({ page: 1, size: 10, total: 0 })

const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)
const form = reactive({ employeeId: '', employeeName: '', employeeType: '', gender: '' })
const rules = {
  employeeId: [{ required: true, message: '社員IDを入力してください', trigger: 'blur' }],
  employeeName: [{ required: true, message: '氏名を入力してください', trigger: 'blur' }],
  employeeType: [{ required: true, message: '区分を選択してください', trigger: 'change' }],
  gender: [{ required: true, message: '性別を選択してください', trigger: 'change' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const api = showDeleted.value ? getDeletedEmployees : getEmployees
    const params = { page: pagination.page, size: pagination.size }
    for (const [k, v] of Object.entries(filters)) {
      if (v && v !== 'ALL') params[k] = v
    }
    const res = await api(params)
    tableData.value = res.data?.items || []
    pagination.total = res.data?.total || 0
  } finally { loading.value = false }
}

const resetFilters = () => {
  Object.assign(filters, { employeeId: '', employeeType: '', gender: '', keyword: '' })
  loadData()
}

const onModeSwitch = () => {
  pagination.page = 1
  loadData()
}

const handleRestore = async (id) => {
  try {
    await restoreEmployee(id)
    ElMessage.success('復元しました')
    loadData()
  } catch (e) { /* handled by interceptor */ }
}

const openDialog = (row) => {
  isEdit.value = !!row
  if (row) Object.assign(form, row)
  dialogVisible.value = true
}

const resetForm = () => { formRef.value?.resetFields(); Object.assign(form, { employeeId: '', employeeName: '', employeeType: '', gender: '' }) }

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (isEdit.value) { await updateEmployee(form.employeeId, form) } else { await createEmployee(form) }
    ElMessage.success(isEdit.value ? '更新しました' : '作成しました')
    dialogVisible.value = false; loadData()
  } finally { submitLoading.value = false }
}

const handleDelete = async (id) => { try { await deleteEmployee(id); ElMessage.success('削除しました'); loadData() } catch (e) { /* */ } }

onMounted(loadData)
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.filter-row { padding: 0; }
</style>
