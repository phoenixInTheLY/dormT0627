<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header"><span>備品マスタ管理</span><el-button type="primary" @click="openDialog()">備品を追加</el-button></div>
      </template>

      <!-- 検索エリア -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="備品名称">
          <el-input v-model="searchForm.equipmentName" placeholder="名称で検索" clearable @clear="handleSearch" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="種別">
          <el-input v-model="searchForm.equipmentType" placeholder="種別で検索" clearable @clear="handleSearch" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">検索</el-button>
          <el-button style="background:#f0f2f5!important;border-color:#d9d9d9!important" @click="handleReset">リセット</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="filteredTableData" stripe v-loading="loading">
        <el-table-column type="index" label="番号" width="60" align="center" />
        <el-table-column prop="equipmentId" label="備品ID" width="100" />
        <el-table-column prop="equipmentName" label="備品名称" min-width="180" />
        <el-table-column prop="equipmentType" label="種別" width="120" />
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openDialog(row)">編集</el-button>
            <el-popconfirm title="削除しますか？" @confirm="handleDelete(row.equipmentId)">
              <template #reference><el-button link type="danger" size="small">削除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && filteredTableData.length === 0" description="該当する備品がありません" />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '備品を編集' : '備品を追加'" width="450px" @closed="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="備品名称" prop="equipmentName">
          <el-input v-model="form.equipmentName" maxlength="100" placeholder="例: シングルベッド" />
        </el-form-item>
        <el-form-item label="種別" prop="equipmentType">
          <el-input v-model="form.equipmentType" maxlength="50" placeholder="例: 家具" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getEquipmentMaster, createEquipment, updateEquipment, deleteEquipment } from '@/api/equipment'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const form = reactive({ equipmentName: '', equipmentType: '' })
const searchForm = reactive({ equipmentName: '', equipmentType: '' })
const rules = {
  equipmentName: [{ required: true, message: '備品名称を入力してください', trigger: 'blur' }],
  equipmentType: [{ required: true, message: '種別を入力してください', trigger: 'blur' }]
}

// 検索フィルター
const filteredTableData = computed(() => {
  let data = tableData.value
  if (searchForm.equipmentName) {
    const kw = searchForm.equipmentName.toLowerCase()
    data = data.filter(d => d.equipmentName && d.equipmentName.toLowerCase().includes(kw))
  }
  if (searchForm.equipmentType) {
    const kw = searchForm.equipmentType.toLowerCase()
    data = data.filter(d => d.equipmentType && d.equipmentType.toLowerCase().includes(kw))
  }
  return data
})

const loadData = async () => {
  loading.value = true
  try { const res = await getEquipmentMaster(); tableData.value = res.data || [] } finally { loading.value = false }
}

const handleSearch = () => { /* computed による自動反応のため、特に処理不要 */ }
const handleReset = () => { searchForm.equipmentName = ''; searchForm.equipmentType = '' }

const openDialog = (row) => {
  isEdit.value = !!row
  if (row) Object.assign(form, row)
  dialogVisible.value = true
}

const resetForm = () => { formRef.value?.resetFields(); Object.assign(form, { equipmentName: '', equipmentType: '' }) }

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (isEdit.value) { await updateEquipment(form.equipmentId, form) } else { await createEquipment(form) }
    ElMessage.success(isEdit.value ? '更新しました' : '作成しました')
    dialogVisible.value = false; loadData()
  } finally { submitting.value = false }
}

const handleDelete = async (id) => { try { await deleteEquipment(id); ElMessage.success('削除しました'); loadData() } catch (e) { /* */ } }

onMounted(loadData)
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 16px; }
.search-form .el-form-item { margin-bottom: 0; }
</style>
