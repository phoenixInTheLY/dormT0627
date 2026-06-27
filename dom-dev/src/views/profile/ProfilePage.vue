<template>
  <div class="page-container">
    <el-card>
      <template #header><span>プロフィール</span></template>
      <el-descriptions :column="2" border style="margin-bottom:20px">
        <el-descriptions-item label="ユーザーID">{{ authStore.user?.userId }}</el-descriptions-item>
        <el-descriptions-item label="ユーザー名">{{ authStore.user?.username }}</el-descriptions-item>
        <el-descriptions-item label="表示名">
          <template v-if="editing">
            <el-input v-model="form.displayName" size="small" style="width:200px" maxlength="100" />
            <el-button type="primary" size="small" style="margin-left:8px" :loading="saving" @click="handleSave">保存</el-button>
            <el-button size="small" @click="editing = false">キャンセル</el-button>
          </template>
          <template v-else>
            {{ authStore.user?.displayName }}
            <el-button link type="primary" size="small" style="margin-left:8px" @click="startEdit">編集</el-button>
          </template>
        </el-descriptions-item>
        <el-descriptions-item label="ロール">{{ roleLabel }}</el-descriptions-item>
      </el-descriptions>

      <el-divider />

      <div style="display:flex;gap:12px">
        <el-button type="primary" @click="openChangePwd">パスワード変更</el-button>
        <el-button type="danger" plain @click="handleLogout">ログアウト</el-button>
        <div style="flex:1" />
        <el-button type="primary" @click="router.back()">戻る</el-button>
      </div>
    </el-card>

    <!-- パスワード変更ダイアログ -->
    <el-dialog v-model="pwdVisible" title="パスワード変更" width="420px">
      <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="120px">
        <el-form-item label="現在のパスワード" prop="oldPassword">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新しいパスワード" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="確認パスワード" prop="confirmPassword">
          <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="pwdLoading" @click="handleChangePwd">変更</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/store'
import { updateProfile } from '@/api/auth'
import { changePassword } from '@/api/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()

const roleLabel = computed(() => {
  const map = { ADMIN: '管理者', MANAGER: 'マネージャー', HR: '人事', FINANCE: '経理', STAFF: '一般' }
  return map[authStore.user?.role] || authStore.user?.role
})

const editing = ref(false)
const saving = ref(false)
const form = reactive({ displayName: '' })

const startEdit = () => {
  form.displayName = authStore.user?.displayName || ''
  editing.value = true
}

const handleSave = async () => {
  if (!form.displayName.trim()) { ElMessage.warning('表示名を入力してください'); return }
  saving.value = true
  try {
    await updateProfile({ displayName: form.displayName.trim() })
    authStore.user.displayName = form.displayName.trim()
    localStorage.setItem('user', JSON.stringify(authStore.user))
    editing.value = false
    ElMessage.success('更新しました')
  } finally { saving.value = false }
}

// パスワード変更
const pwdVisible = ref(false)
const pwdLoading = ref(false)
const pwdFormRef = ref(null)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const pwdRules = {
  oldPassword: [{ required: true, message: '現在のパスワードを入力してください', trigger: 'blur' }],
  newPassword: [{ required: true, min: 6, message: '6文字以上必要です', trigger: 'blur' }],
  confirmPassword: [
    { required: true, message: '確認パスワードを入力してください', trigger: 'blur' },
    { validator: (rule, value, callback) => value === pwdForm.newPassword ? callback() : callback(new Error('パスワードが一致しません')) }
  ]
}

const openChangePwd = () => {
  pwdForm.oldPassword = ''
  pwdForm.newPassword = ''
  pwdForm.confirmPassword = ''
  pwdVisible.value = true
}

const handleChangePwd = async () => {
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) return
  pwdLoading.value = true
  try {
    await changePassword({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword,
      confirmPassword: pwdForm.confirmPassword
    })
    pwdVisible.value = false
    ElMessage.success('パスワードを変更しました')
  } finally { pwdLoading.value = false }
}

const handleLogout = async () => {
  await authStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.page-container { padding: 0; max-width: 700px; }
:deep(.el-descriptions__label) { white-space: nowrap; }
:deep(.el-form-item__label) { white-space: nowrap; }
</style>
