<template>
  <el-container class="main-layout">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="sidebar">
      <div class="logo">
        <el-icon :size="24"><OfficeBuilding /></el-icon>
        <span v-show="!isCollapse">寮管理システム</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
        background-color="#001529"
        text-color="#ffffffb3"
        active-text-color="#fff"
      >
        <el-menu-item index="/dashboard">
          <el-icon><Odometer /></el-icon>
          <span>ダッシュボード</span>
        </el-menu-item>
        <el-sub-menu index="master" :class="{ 'has-active-child': isMasterActive }">
          <template #title>
            <el-icon><DataBoard /></el-icon>
            <span>マスタ管理</span>
          </template>
          <el-menu-item index="/dormitories">寮管理</el-menu-item>
          <el-menu-item index="/rooms">部屋管理</el-menu-item>
          <el-menu-item index="/employees">社員管理</el-menu-item>
          <el-menu-item index="/equipment">備品管理</el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/occupancy">
          <el-icon><Switch /></el-icon>
          <span>入退寮管理</span>
        </el-menu-item>
        <el-menu-item index="/vacancies">
          <el-icon><Key /></el-icon>
          <span>空き室管理</span>
        </el-menu-item>
        <el-menu-item index="/first-use">
          <el-icon><Calendar /></el-icon>
          <span>初回利用日管理</span>
        </el-menu-item>
        <el-menu-item index="/fees">
          <el-icon><Money /></el-icon>
          <span>寮費管理</span>
        </el-menu-item>
        <el-menu-item index="/import" v-if="authStore.userRole === 'ADMIN'">
          <el-icon><Upload /></el-icon>
          <span>Excel取込</span>
        </el-menu-item>
        <el-menu-item index="/audit" v-if="authStore.userRole === 'ADMIN'">
          <el-icon><Document /></el-icon>
          <span>操作ログ</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse" :size="22">
            <Fold v-if="!isCollapse" /><Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item v-for="item in breadcrumbs" :key="item.path" :to="item.path">
              {{ item.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <span class="user-name">{{ authStore.userName }}</span>
          <el-dropdown @command="handleCommand">
            <el-avatar :size="32" icon="UserFilled" />
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">プロフィール</el-dropdown-item>
                <el-dropdown-item command="changePwd">パスワード変更</el-dropdown-item>
                <el-dropdown-item divided command="logout">ログアウト</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <keep-alive :include="cachedViews">
              <component :is="Component" />
            </keep-alive>
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>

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
</template>

<script setup>
import { ref, computed, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/store'
import { changePassword } from '@/api/auth'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const isCollapse = ref(false)
const cachedViews = ref(['DormitoryList', 'EmployeeList', 'OccupancyList', 'FeeList', 'VacancyList'])

const activeMenu = computed(() => route.path)

/** マスタ管理サブメニューの子ルートがアクティブか判定 */
const masterChildRoutes = ['/dormitories', '/rooms', '/employees', '/equipment']
const isMasterActive = computed(() => masterChildRoutes.includes(route.path))

const breadcrumbs = computed(() => {
  const matched = route.matched.filter(item => item.meta?.title && !item.meta.hidden)
  return matched.map(item => ({ title: item.meta.title, path: item.path }))
})

const handleCommand = async (command) => {
  if (command === 'logout') {
    await authStore.logout()
    router.push('/login')
  } else if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'changePwd') {
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdForm.confirmPassword = ''
    pwdVisible.value = true
  }
}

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
</script>

<style scoped>
.main-layout { height: 100vh; }
.sidebar { background: #001529; overflow-y: auto; overflow-x: hidden; transition: width 0.3s; }
.logo { height: 60px; display: flex; align-items: center; justify-content: center; gap: 8px; color: #fff; font-size: 16px; font-weight: bold; white-space: nowrap; }
.header { background: #fff; display: flex; align-items: center; justify-content: space-between; padding: 0 20px; box-shadow: 0 1px 4px rgba(0,0,0,0.08); height: 60px; }
.header-left { display: flex; align-items: center; gap: 16px; }
.collapse-btn { cursor: pointer; color: #666; }
.collapse-btn:hover { color: #409eff; }
.header-right { display: flex; align-items: center; gap: 12px; }
.user-name { font-size: 14px; color: #333; }
.main-content { background: #f0f2f5; padding: 20px; overflow-y: auto; }
.fade-enter-active, .fade-leave-active { transition: opacity 0.2s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
:deep(.el-menu) { border-right: none; }

/* ── メニューアイテムの強調表示（FORMS スタイル） ── */
:deep(.el-menu-item) {
  margin: 2px 8px;
  border-radius: 6px;
  transition: all 0.2s;
}
:deep(.el-menu-item:hover) {
  background-color: rgba(255,255,255,0.08) !important;
}
:deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, #1677ff 0%, #0958d9 100%) !important;
  color: #fff !important;
  font-weight: 600;
  box-shadow: 0 2px 6px rgba(22,119,255,0.4);
}
:deep(.el-menu-item.is-active .el-icon) {
  color: #fff !important;
}

/* ── サブメニュー内部の入れ子アイテム ── */
:deep(.el-menu--inline .el-menu-item) {
  margin: 2px 12px;
  padding-left: 36px !important;
  background-color: transparent;
}
:deep(.el-menu--inline .el-menu-item.is-active) {
  background: linear-gradient(135deg, #1677ff 0%, #0958d9 100%) !important;
  color: #fff !important;
  font-weight: 600;
  box-shadow: 0 2px 6px rgba(22,119,255,0.4);
}

/* ── サブメニューのタイトル行（FORMS 相当） ── */
:deep(.el-sub-menu__title) {
  margin: 2px 8px;
  border-radius: 6px;
  transition: all 0.2s;
}
:deep(.el-sub-menu__title:hover) {
  background-color: rgba(255,255,255,0.08) !important;
}
:deep(.el-sub-menu.is-active .el-sub-menu__title),
:deep(.el-sub-menu.has-active-child > .el-sub-menu__title) {
  background: linear-gradient(135deg, #1677ff 0%, #0958d9 100%) !important;
  color: #fff !important;
  font-weight: 600;
  box-shadow: 0 2px 6px rgba(22,119,255,0.4);
}
:deep(.el-sub-menu.is-active .el-sub-menu__title .el-icon),
:deep(.el-sub-menu.has-active-child > .el-sub-menu__title .el-icon) {
  color: #fff !important;
}

:deep(.el-form-item__label) { white-space: nowrap; }
</style>
