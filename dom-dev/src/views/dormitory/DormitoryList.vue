<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>寮一覧</span>
          <el-button type="primary" @click="openDialog()">寮を追加</el-button>
        </div>
      </template>
      <el-row :gutter="16" class="filter-row">
        <el-col :span="4">
          <el-input v-model="filters.dormitoryId" placeholder="寮ID" clearable @keyup.enter="loadData" @clear="loadData" />
        </el-col>
        <el-col :span="4">
          <el-select v-model="filters.type" placeholder="寮種別" clearable @change="loadData">
            <el-option label="男性寮" value="MALE" /><el-option label="女性寮" value="FEMALE" />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-input v-model="filters.layout" placeholder="間取り" clearable @keyup.enter="loadData" @clear="loadData" />
        </el-col>
        <el-col :span="4">
          <el-input-number v-model="filters.roomCount" :min="0" :max="99" :placeholder="'部屋数'" controls-position="right" style="width:100%" @change="loadData" />
        </el-col>
        <el-col :span="4">
          <el-input v-model="filters.keyword" placeholder="名称/住所で検索" clearable @keyup.enter="loadData" @clear="loadData" />
        </el-col>
        <el-col :span="4">
          <el-button type="primary" @click="loadData">検索</el-button>
          <el-button style="background:#f0f2f5!important;border-color:#d9d9d9!important" @click="resetFilters">リセット</el-button>
        </el-col>
      </el-row>
      <el-table :data="tableData" stripe v-loading="loading" style="margin-top:16px">
        <el-table-column type="index" label="番号" width="60" align="center" />
        <el-table-column prop="dormitoryId" label="寮ID" width="100" />
        <el-table-column prop="dormitoryName" label="寮名称" min-width="150" />
        <el-table-column prop="dormitoryTypeLabel" label="種別" width="100">
          <template #default="{ row }">
            <el-tag :type="row.dormitoryType === 'MALE' ? 'primary' : 'danger'" size="small">{{ row.dormitoryTypeLabel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="address" label="住所" min-width="180" show-overflow-tooltip />
        <el-table-column prop="layout" label="間取り" width="90" />
        <el-table-column prop="roomCount" label="部屋数" width="80" align="center" />
        <el-table-column prop="vacancyCount" label="空き室数" width="90" align="center">
          <template #default="{ row }"><el-tag :type="row.vacancyCount > 0 ? 'success' : 'info'" size="small">{{ row.vacancyCount }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="$router.push(`/dormitories/${row.dormitoryId}`)">詳細</el-button>
            <el-button link type="primary" size="small" @click="openDialog(row)">編集</el-button>
            <el-popconfirm title="削除しますか？" @confirm="handleDelete(row.dormitoryId)">
              <template #reference><el-button link type="danger" size="small">削除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="pagination.page" v-model:page-size="pagination.size"
        :total="pagination.total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next"
        style="margin-top:16px;justify-content:flex-end" @change="loadData"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '寮を編集' : '寮を追加'" width="550px" @closed="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="寮名称" prop="dormitoryName">
          <el-input v-model="form.dormitoryName" maxlength="100" />
        </el-form-item>
        <el-form-item label="住所" prop="address">
          <el-input v-model="form.address" maxlength="255" />
        </el-form-item>
        <el-form-item label="間取り" prop="layout">
          <el-input v-model="form.layout" maxlength="20" placeholder="例: 3DK" />
        </el-form-item>
        <el-form-item label="寮種別" prop="dormitoryType">
          <el-select v-model="form.dormitoryType" :disabled="isEdit" style="width:100%">
            <el-option label="男性寮" value="MALE" /><el-option label="女性寮" value="FEMALE" />
          </el-select>
          <span v-if="isEdit" style="color:#909399;font-size:12px">※ 種別は変更できません (BR-01)</span>
        </el-form-item>
        <el-form-item label="備考">
          <el-input v-model="form.remarks" type="textarea" maxlength="500" :rows="3" />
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
import { getDormitories, createDormitory, updateDormitory, deleteDormitory } from '@/api/dormitory'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const filters = reactive({ dormitoryId: '', type: '', layout: '', roomCount: null, keyword: '' })
const pagination = reactive({ page: 1, size: 10, total: 0 })

const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)
const form = reactive({ dormitoryName: '', address: '', layout: '', dormitoryType: '', remarks: '' })
const rules = {
  dormitoryName: [{ required: true, message: '寮名称を入力してください', trigger: 'blur' }],
  address: [{ required: true, message: '住所を入力してください', trigger: 'blur' }],
  layout: [{ required: true, message: '間取りを入力してください', trigger: 'blur' }],
  dormitoryType: [{ required: true, message: '寮種別を選択してください', trigger: 'change' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const params = { page: pagination.page, size: pagination.size }
    Object.entries(filters).forEach(([k, v]) => { if (v !== '' && v !== null && v !== undefined) params[k] = v })
    const res = await getDormitories(params)
    tableData.value = res.data?.items || []
    pagination.total = res.data?.total || 0
  } finally { loading.value = false }
}

const resetFilters = () => { Object.assign(filters, { dormitoryId: '', type: '', layout: '', roomCount: null, keyword: '' }); loadData() }

const openDialog = (row) => {
  isEdit.value = !!row
  if (row) Object.assign(form, row)
  dialogVisible.value = true
}

const resetForm = () => {
  formRef.value?.resetFields()
  Object.assign(form, { dormitoryName: '', address: '', layout: '', dormitoryType: '', remarks: '' })
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateDormitory(form.dormitoryId, { dormitoryName: form.dormitoryName, address: form.address, layout: form.layout, remarks: form.remarks })
      ElMessage.success('更新しました')
    } else {
      await createDormitory(form)
      ElMessage.success('作成しました')
    }
    dialogVisible.value = false
    loadData()
  } finally { submitLoading.value = false }
}

const handleDelete = async (id) => {
  try { await deleteDormitory(id); ElMessage.success('削除しました'); loadData() } catch (e) { /* */ }
}

onMounted(loadData)
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.filter-row { padding: 0; }
</style>
