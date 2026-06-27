<template>
  <div class="page-container">
    <el-card>
      <template #header><span>Excel データ取込</span></template>
      <el-tabs v-model="importTab" @tab-change="onTabChange">
        <el-tab-pane label="新規取込" name="new">
          <el-steps :active="activeStep" finish-status="success" align-center style="margin-bottom:24px">
            <el-step title="アップロード" />
            <el-step title="バリデーション" />
            <el-step title="プレビュー" />
            <el-step title="確認・取込" />
          </el-steps>

          <div v-if="activeStep === 0">
            <el-form label-width="100px">
              <el-form-item label="データ種別">
                <el-select v-model="dataType" placeholder="選択してください" style="width:300px">
                  <el-option label="寮マスタ" value="DORMITORY" />
                  <el-option label="部屋情報" value="ROOM" />
                  <el-option label="入居履歴" value="OCCUPANCY" />
                  <el-option label="初回利用日" value="FIRST_USE" />
                  <el-option label="寮費情報" value="FEE" />
                </el-select>
              </el-form-item>
              <el-form-item label="ファイル">
                <el-upload ref="uploadRef" :auto-upload="false" :limit="1" accept=".xlsx" :on-change="onFileChange" drag>
                  <el-icon :size="48"><UploadFilled /></el-icon>
                  <div style="margin-top:8px">.xlsx ファイルをドラッグまたはクリックして選択</div>
                  <template #tip><div style="margin-top:4px">最大10MB</div></template>
                </el-upload>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="uploading" :disabled="!selectedFile || !dataType" @click="handleUpload">アップロードして次へ</el-button>
                <el-button link type="primary" style="margin-left:12px" @click="handleDownloadTemplate">テンプレートをダウンロード</el-button>
              </el-form-item>
            </el-form>
          </div>

          <div v-if="activeStep === 1" v-loading="validating">
            <el-alert v-if="importResult" :title="`${importResult.totalRows}行中 ${importResult.validRows}行が有効、${importResult.errorRows}行エラー`" :type="importResult.errorRows > 0 ? 'warning' : 'success'" :closable="false" show-icon style="margin-bottom:16px" />
            <el-table v-if="importResult?.errors?.length" :data="importResult.errors" stripe size="small" style="margin-bottom:16px">
              <el-table-column prop="row" label="行" width="60" />
              <el-table-column prop="field" label="フィールド" width="140" />
              <el-table-column prop="value" label="値" width="120" />
              <el-table-column prop="message" label="エラー内容" min-width="250" />
            </el-table>
            <div style="text-align:center;margin-top:16px">
              <el-button @click="activeStep = 0">戻る</el-button>
              <el-button type="primary" @click="activeStep = 2">次へ（プレビュー）</el-button>
            </div>
          </div>

          <div v-if="activeStep === 2" v-loading="previewLoading">
            <el-alert title="取込プレビュー（先頭10行）" type="info" :closable="false" show-icon style="margin-bottom:16px" />
            <el-table v-if="previewData?.length" :data="previewData" stripe size="small" max-height="400">
              <el-table-column v-for="col in previewColumns" :key="col" :prop="col" :label="col" min-width="120" show-overflow-tooltip />
            </el-table>
            <div style="text-align:center;margin-top:16px">
              <el-button @click="activeStep = 1">戻る</el-button>
              <el-button type="primary" @click="activeStep = 3">確認画面へ</el-button>
            </div>
          </div>

          <div v-if="activeStep === 3">
            <el-alert title="取込確認" :description="`${importResult?.validRows || 0}件のデータを取り込みます。よろしいですか？`" type="info" :closable="false" show-icon style="margin-bottom:16px" />
            <div style="text-align:center">
              <el-button @click="activeStep = 1">戻る</el-button>
              <el-button type="primary" :loading="confirming" @click="handleConfirm">取込実行</el-button>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="取込履歴" name="history">
          <el-table :data="historyData" stripe v-loading="histLoading" size="small">
            <el-table-column type="index" label="番号" width="60" align="center" />
            <el-table-column prop="importId" label="取込ID" width="130" />
            <el-table-column prop="fileName" label="ファイル名" min-width="180" />
            <el-table-column label="種別" width="100">
              <template #default="{ row }">
                <el-tag size="small">{{ row.dataType }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="totalRows" label="総行数" width="80" align="center" />
            <el-table-column prop="importedRows" label="成功" width="70" align="center" />
            <el-table-column prop="errorRows" label="エラー" width="70" align="center">
              <template #default="{ row }"><span :style="{color: row.errorRows > 0 ? '#f56c6c' : ''}">{{ row.errorRows }}</span></template>
            </el-table-column>
            <el-table-column label="状態" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'COMPLETED' ? 'success' : row.status === 'FAILED' ? 'danger' : 'info'" size="small">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="operator" label="操作者" width="100" />
            <el-table-column prop="createdAt" label="日時" width="170" />
          </el-table>
          <el-pagination v-model:current-page="histPage.page" v-model:page-size="histPage.size" :total="histPage.total" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next" style="margin-top:12px;justify-content:flex-end" @change="loadHistory" size="small" />
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { uploadExcel, validateImport, confirmImport, getImportHistory, getPreview, downloadTemplate } from '@/api/importExcel'
import { ElMessage } from 'element-plus'

const importTab = ref('new')

const activeStep = ref(0)
const dataType = ref('')
const selectedFile = ref(null)
const uploadRef = ref(null)
const uploading = ref(false)
const validating = ref(false)
const confirming = ref(false)
const importId = ref('')
const importResult = ref(null)

const onFileChange = (file) => { selectedFile.value = file.raw }

const handleUpload = async () => {
  uploading.value = true
  try {
    const formData = new FormData()
    formData.append('file', selectedFile.value)
    formData.append('dataType', dataType.value)
    const res = await uploadExcel(formData)
    importId.value = res.data.importId
    ElMessage.success('アップロードしました')
    activeStep.value = 1
    // Auto validate
    validating.value = true
    try { const vRes = await validateImport(importId.value, {}); importResult.value = vRes.data } finally { validating.value = false }
  } finally { uploading.value = false }
}

// プレビュー読み込み（Step 2 表示時）
const loadPreview = async () => {
  if (previewData.value.length > 0) return // 既読
  previewLoading.value = true
  try {
    const res = await getPreview(importId.value, { rows: 10 })
    previewColumns.value = res.data?.columns || []
    previewData.value = res.data?.previewRows?.map(r => r.data) || []
  } finally { previewLoading.value = false }
}

// テンプレートダウンロード
const handleDownloadTemplate = async () => {
  if (!dataType.value) { ElMessage.warning('先にデータ種別を選択してください'); return }
  try {
    const res = await downloadTemplate(dataType.value)
    const url = window.URL.createObjectURL(new Blob([res.data]))
    const a = document.createElement('a'); a.href = url
    a.download = `template_${dataType.value}.xlsx`; a.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('テンプレートをダウンロードしました')
  } catch (e) { /* */ }
}

// Step 2 に入ったらプレビュー読み込み
watch(activeStep, (val) => { if (val === 2) loadPreview() })

const handleConfirm = async () => {
  confirming.value = true
  try {
    await confirmImport(importId.value, { skipErrors: true })
    ElMessage.success('インポートが完了しました')
    activeStep.value = 0; dataType.value = ''; selectedFile.value = null; importResult.value = null
  } finally { confirming.value = false }
}

// 取込履歴
const histLoading = ref(false)
const historyData = ref([])
const histPage = reactive({ page: 1, size: 10, total: 0 })

const loadHistory = async () => {
  histLoading.value = true
  try {
    const res = await getImportHistory({ page: histPage.page, size: histPage.size })
    historyData.value = res.data?.items || []
    histPage.total = res.data?.total || 0
  } finally { histLoading.value = false }
}

const onTabChange = (tab) => {
  if (tab === 'history') loadHistory()
}
</script>

<style scoped>
.page-container { padding: 0; }
</style>
