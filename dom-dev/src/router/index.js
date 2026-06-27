import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/LoginPage.vue'),
    meta: { title: 'ログイン', noAuth: true }
  },
  {
    path: '/',
    component: () => import('@/layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/DashboardPage.vue'),
        meta: { title: 'ダッシュボード', icon: 'Odometer' }
      },
      {
        path: 'dormitories',
        name: 'DormitoryList',
        component: () => import('@/views/dormitory/DormitoryList.vue'),
        meta: { title: '寮管理', icon: 'OfficeBuilding' }
      },
      {
        path: 'dormitories/:id',
        name: 'DormitoryDetail',
        component: () => import('@/views/dormitory/DormitoryDetail.vue'),
        meta: { title: '寮詳細', hidden: true }
      },
      {
        path: 'rooms',
        name: 'RoomList',
        component: () => import('@/views/room/RoomList.vue'),
        meta: { title: '部屋管理', icon: 'Grid' }
      },
      {
        path: 'rooms/:roomId',
        name: 'RoomDetail',
        component: () => import('@/views/room/RoomDetail.vue'),
        meta: { title: '部屋詳細', hidden: true }
      },
      {
        path: 'employees',
        name: 'EmployeeList',
        component: () => import('@/views/employee/EmployeeList.vue'),
        meta: { title: '社員管理', icon: 'User' }
      },
      {
        path: 'employees/:id',
        name: 'EmployeeDetail',
        component: () => import('@/views/employee/EmployeeDetail.vue'),
        meta: { title: '社員詳細', hidden: true }
      },
      {
        path: 'occupancy',
        name: 'OccupancyList',
        component: () => import('@/views/occupancy/OccupancyList.vue'),
        meta: { title: '入退寮管理', icon: 'Switch' }
      },
      {
        path: 'first-use',
        name: 'FirstUseList',
        component: () => import('@/views/firstUse/FirstUseList.vue'),
        meta: { title: '初回利用日管理', icon: 'Calendar' }
      },
      {
        path: 'vacancies',
        name: 'VacancyList',
        component: () => import('@/views/vacancy/VacancyList.vue'),
        meta: { title: '空き室管理', icon: 'Key' }
      },
      {
        path: 'fees',
        name: 'FeeList',
        component: () => import('@/views/fee/FeeList.vue'),
        meta: { title: '寮費管理', icon: 'Money' }
      },
      {
        path: 'equipment',
        name: 'EquipmentList',
        component: () => import('@/views/equipment/EquipmentList.vue'),
        meta: { title: '備品管理', icon: 'Box' }
      },
      {
        path: 'import',
        name: 'ImportPage',
        component: () => import('@/views/importExcel/ImportPage.vue'),
        meta: { title: 'Excel取込', icon: 'Upload', roles: ['ADMIN'] }
      },
      {
        path: 'audit',
        name: 'AuditLog',
        component: () => import('@/views/audit/AuditLog.vue'),
        meta: { title: '操作ログ', icon: 'Document', roles: ['ADMIN'] }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/ProfilePage.vue'),
        meta: { title: 'プロフィール', hidden: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 寮管理システム` : '寮管理システム'
  const token = localStorage.getItem('token')
  if (!to.meta.noAuth && !token) {
    return next('/login')
  }
  if (to.path === '/login' && token) {
    return next('/dashboard')
  }
  next()
})

export default router
