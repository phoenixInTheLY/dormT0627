# 寮管理システム — フロントエンド CodeGraphy（機能呼出マップ）

> 自動生成日：2026-06-06  
> プロジェクト：`dom-dev/`（Vue3 + Vite + Element Plus + Axios + Pinia + ECharts）  
> 対応バックエンド：Spring Boot（`localhost:8080`）

---

## 一、プロジェクト構造

```
dom-dev/
├── package.json              # 依存：Vue3/Vite/ElementPlus/ECharts/Axios/Pinia
├── vite.config.js            # @/ → src/, proxy /api → localhost:8080
├── index.html                # <div id="app">
└── src/
    ├── main.js               # ElementPlus(ja) + Icons + Router + Pinia
    ├── App.vue               # <router-view /> ルート
    ├── api/                  # 12 個の API モジュール
    │   ├── request.js        # Axios インスタンス（baseURL=/api, timeout=15s）
    │   ├── auth.js           # 認証系（5 関数）
    │   ├── dormitory.js      # 寮管理（7 関数）
    │   ├── room.js           # 部屋管理（6 関数）
    │   ├── employee.js       # 社員管理（6 関数）
    │   ├── occupancy.js      # 入退寮管理（5 関数）
    │   ├── firstUse.js       # 初回利用日（4 関数）
    │   ├── vacancy.js        # 空き室管理（4 関数）
    │   ├── fee.js            # 寮費管理（7 関数）
    │   ├── equipment.js      # 備品管理（10 関数）
    │   ├── importExcel.js    # Excel取込（7 関数）
    │   └── audit.js          # 操作ログ（3 関数）
    ├── router/index.js       # 14 ルート + beforeEach ガード
    ├── store/index.js        # useAuthStore（token/user/login/logout）
    ├── layout/
    │   └── MainLayout.vue    # サイドバー + ヘッダー + パンくず + keep-alive
    └── views/                # 14 ページコンポーネント
        ├── login/LoginPage.vue
        ├── dashboard/DashboardPage.vue
        ├── dormitory/DormitoryList.vue
        ├── dormitory/DormitoryDetail.vue
        ├── room/RoomDetail.vue
        ├── employee/EmployeeList.vue
        ├── employee/EmployeeDetail.vue      # ★ 新規：社員詳細 + 寮費履歴照会
        ├── occupancy/OccupancyList.vue
        ├── firstUse/FirstUseList.vue        # ★ 改修：長期利用者一覧タブ追加
        ├── vacancy/VacancyList.vue
        ├── fee/FeeList.vue                  # ★ 改修：寮費詳細ドロワー追加
        ├── equipment/EquipmentList.vue
        ├── importExcel/ImportPage.vue       # ★ 改修：取込履歴タブ追加
        └── audit/AuditLog.vue
```

---

## 二、グローバル呼出チェーン

### 2.1 アプリ起動

```
index.html
    ↓
src/main.js  createApp() → ElementPlus(ja) → Router → Pinia → mount(#app)
    ↓
src/App.vue  <router-view />
    ↓
src/router/index.js  beforeEach トークンチェック
    ├── token なし → /login
    └── token あり → /dashboard（初回）
```

### 2.2 Axios リクエストライフサイクル

```
任意の API 関数呼出（例：getDormitories({page:1})）
    ↓
src/api/request.js  request.get('/dormitories', {params})
    ├── リクエストインターセプター：Authorization: Bearer {token} 付与
    ├── HTTP リクエスト → /api/dormitories → proxy → localhost:8080/dormitories
    └── レスポンスインターセプター：
        ├── code !== 0 → ElMessage.error() + 401→ログイン画面へ
        ├── 401 → localStorage クリア + router.push('/login')
        ├── 403 → ElMessage.error('アクセス権限がありません')
        └── 500 → ElMessage.error('サーバーエラー')
```

### 2.3 認証フロー

```
views/login/LoginPage.vue  handleLogin()
    ↓
store/index.js  authStore.login(username, password)
    ↓
api/auth.js  login({username, password})
    ↓
src/api/request.js  POST /api/auth/login
    ↓
（成功）localStorage.setItem('token', ...) → router.push('/dashboard')
```

---

## 三、ページ別 呼出チェーン詳細

---

### 3.1 ログイン — LoginPage

**ファイル**: `src/views/login/LoginPage.vue`  
**ルート**: `/login`（認証不要）  
**使用コンポーネント**: `el-form`, `el-input`, `el-button`

```
LoginPage.vue  handleLogin()
    ├── el-form.validate()
    └── authStore.login(form.username, form.password)
            ↓
        api/auth.js  login({username, password})
            ↓
        POST /api/auth/login
            ↓
        （成功）router.push('/dashboard')
```

---

### 3.2 ダッシュボード — DashboardPage

**ファイル**: `src/views/dashboard/DashboardPage.vue`  
**ルート**: `/dashboard`

```
DashboardPage.vue  onMounted()
    ├── loadStats()
    │       ↓
    │   api/vacancy.js  getVacancyStats()
    │       ↓
    │   GET /api/vacancies/stats
    │       ↓
    │   stats[0~3].value ← data.totalRooms/occupiedRooms/vacantRooms/occupancyRate
    │       ↓
    │   initChart(data) → echarts.init() → 円グラフ描画
    │
    └── loadRecent()
            ↓
        api/occupancy.js  getOccupancyList({page:1, size:10})
            ↓
        GET /api/occupancy?page=1&size=10
            ↓
        recentOccupancy ← data.items
```

---

### 3.3 寮一覧 — DormitoryList

**ファイル**: `src/views/dormitory/DormitoryList.vue`  
**ルート**: `/dormitories`

```
DormitoryList.vue  onMounted() / loadData()
    ↓
api/dormitory.js  getDormitories({page, size, type, area, keyword})
    ↓
GET /api/dormitories?page=1&size=10&type=MALE&area=TOKYO&keyword=...
    ↓
tableData / pagination.total ← data.items / data.total

--- 新規作成 ---
DormitoryList.vue  openDialog() → フォーム入力 → handleSubmit()
    ↓
api/dormitory.js  createDormitory({dormitoryName, address, layout, dormitoryType, remarks})
    ↓
POST /api/dormitories
    ↓
loadData() 再呼出

--- 編集 ---
openDialog(row) → フォーム入力 → handleSubmit()
    ↓
api/dormitory.js  updateDormitory(form.dormitoryId, {dormitoryName, address, layout, remarks})
    ↓
PUT /api/dormitories/{id}
    ↓
loadData()

--- 削除 ---
handleDelete(dormitoryId) → el-popconfirm 確認
    ↓
api/dormitory.js  deleteDormitory(id)
    ↓
DELETE /api/dormitories/{id}
    ↓
loadData()
```

---

### 3.4 寮詳細 — DormitoryDetail

**ファイル**: `src/views/dormitory/DormitoryDetail.vue`  
**ルート**: `/dormitories/:id`

```
DormitoryDetail.vue  onMounted() / loadData()
    ├── api/dormitory.js  getDormitory(route.params.id)
    │       ↓
    │   GET /api/dormitories/{id}
    │       ↓
    │   dormitory ← data
    │
    └── api/room.js  getRoomsByDormitory(route.params.id)
            ↓
        GET /api/dormitories/{id}/rooms
            ↓
        rooms ← data.rooms

--- 部屋追加 ---
openRoomDialog() → フォーム入力 → handleRoomSubmit()
    ↓
api/room.js  createRoom({dormitoryId, roomName, areaSqm, capacity})
    ↓
POST /api/rooms
    ↓
loadData()

--- 部屋編集 ---
openRoomDialog(row) → handleRoomSubmit()
    ↓
api/room.js  updateRoom(roomForm.roomId, roomForm)
    ↓
PUT /api/rooms/{roomId}
    ↓
loadData()
```

---

### 3.5 部屋詳細 — RoomDetail ★改修（備品処理パネル追加）

**ファイル**: `src/views/room/RoomDetail.vue`  
**ルート**: `/rooms/:roomId`

```
RoomDetail.vue  onMounted() / loadData()
    ├── api/room.js  getRoom(route.params.roomId)
    │       ↓
    │   GET /api/rooms/{roomId}
    │       ↓
    │   room ← data（基本情報 + currentOccupant + occupancyId）
    │
    ├── api/room.js  getRoomOccupancyHistory(route.params.roomId)
    │       ↓
    │   GET /api/rooms/{roomId}/occupancy-history
    │       ↓
    │   history ← data
    │
    └── (入居中の場合) loadEquipmentProcesses(occupancyId)
            ↓
        api/equipment.js  getEquipmentProcessByOccupancy(occupancyId)
            ↓
        GET /api/equipment-process/occupancy/{occupancyId}
            ↓
        equipmentProcesses ← data

--- 備品処理追加 ---
openEquipmentDialog() → フォーム入力 → handleEquipmentSubmit()
    ├── (初回) api/equipment.js  getEquipmentMaster() → GET /api/equipment-master
    └── api/equipment.js  createEquipmentProcess({occupancyId, equipmentId, processType, storageLocation, status})
            ↓
        POST /api/equipment-process
            ↓
        loadEquipmentProcesses() 再呼出

---

### 3.6 社員一覧 — EmployeeList

**ファイル**: `src/views/employee/EmployeeList.vue`  
**ルート**: `/employees`

```
EmployeeList.vue  onMounted() / loadData()
    ↓
api/employee.js  getEmployees({page, size, employeeType, gender, keyword})
    ↓
GET /api/employees?page=1&size=10&employeeType=JP_REGULAR&gender=MALE&keyword=...
    ↓
tableData / pagination.total ← data.items / data.total

--- 新規/編集 ---
openDialog(row) → handleSubmit()
    ├── 新規：api/employee.js  createEmployee(form) → POST /api/employees
    └── 編集：api/employee.js  updateEmployee(form.employeeId, form) → PUT /api/employees/{id}

--- 削除 ---
handleDelete(id) → deleteEmployee(id) → DELETE /api/employees/{id}

--- 詳細へ遷移 ---
@click="$router.push(`/employees/${row.employeeId}`)" → EmployeeDetail.vue
```

### 3.6b 社員詳細・各種履歴照会 — EmployeeDetail ★新規

**ファイル**: `src/views/employee/EmployeeDetail.vue`  
**ルート**: `/employees/:id`

```
EmployeeDetail.vue  onMounted()
    ├── loadEmployee()
    │       ↓
    │   api/employee.js  getEmployee(route.params.id)
    │       ↓
    │   GET /api/employees/{id}
    │       ↓
    │   employee ← data（基本情報 + 区分 + 性別 + 初回利用日 + 現在状態）
    │
    ├── loadOccupancyHistory()
    │       ↓
    │   api/occupancy.js  getOccupancyList({employeeId: id, size: 50})
    │       ↓
    │   GET /api/occupancy?employeeId=...&size=50
    │       ↓
    │   occupancyHistory ← data.items（入退寮履歴テーブル）
    │
    └── loadFeeHistory()
            ↓
        api/fee.js  getEmployeeFeeHistory(route.params.id, {page, size})
            ↓
        GET /api/fees/employee/{employeeId}?page=1&size=10
            ↓
        feeHistory ← data.items / feePage.total ← data.total

--- 寮費履歴エクスポート ---
exportFeeHistory()
    ↓
api/fee.js  exportFees({employeeId: id})
    ↓
GET /api/fees/export?employeeId=...（blob）
    ↓
CSV ダウンロード
```

---

### 3.7 入退寮管理 — OccupancyList

**ファイル**: `src/views/occupancy/OccupancyList.vue`  
**ルート**: `/occupancy`

```
OccupancyList.vue  onMounted() / loadData()
    ↓
api/occupancy.js  getOccupancyList({page, size, keyword, status})
    ↓
GET /api/occupancy?page=1&size=10&keyword=...&status=ACTIVE
    ↓
tableData ← data.items

--- 入居登録 ---
openMoveInDialog()
    ├── api/dormitory.js  getDormitories({size:100})  → 寮ドロップダウン
    │       ↓
    │   GET /api/dormitories?size=100
    │
    ├── 社員検索（入力 ≥2 文字）
    │   searchEmployee(query)
    │       ↓
    │   api/employee.js  searchEmployees({q:query, limit:10})
    │       ↓
    │   GET /api/employees/search?q=...&limit=10
    │       ↓
    │   employeeOptions ← data
    │
    ├── 社員選択 → onEmployeeSelect()
    │   selectedEmployee ← 該当社員（gender, employeeType 自動表示）
    │
    ├── 寮選択 → onDormitorySelect(dormId)
    │       ↓
    │   api/room.js  getRoomsByDormitory(dormId)
    │       ↓
    │   GET /api/dormitories/{dormId}/rooms
    │       ↓
    │   roomOptions ← data.rooms（VACANT のみ選択可）
    │
    └── handleMoveIn()
            ↓
        api/occupancy.js  moveIn({employeeId, dormitoryId, roomId, moveInDate, expectedMoveOutDate})
            ↓
        POST /api/occupancy/move-in
            ↓
        loadData()

--- 退寮登録 ---
openMoveOutDialog(row) → フォーム → handleMoveOut()
    ↓
api/occupancy.js  moveOut(currentMoveOutRow.occupancyId, {moveOutDate, moveOutReason})
    ↓
POST /api/occupancy/{id}/move-out
    ↓
loadData()
```

---

### 3.8 初回利用日管理 — FirstUseList ★改修（長期利用者タブ追加）

**ファイル**: `src/views/firstUse/FirstUseList.vue`  
**ルート**: `/first-use`

```
FirstUseList.vue  el-tabs（全社員一覧 | 長期利用者一覧）

--- 全社員一覧タブ ---
onTabChange('all') / loadData()
    ↓
api/firstUse.js  getFirstUseList({page, size, keyword, warningFlag})
    ↓
GET /api/first-use?page=1&size=10&warningFlag=true&keyword=...
    ↓
tableData ← data.items

--- 長期利用者一覧タブ ---
onTabChange('longTerm') / loadLongTerm()
    ↓
api/firstUse.js  getLongTermUsers({minDays: ltThreshold, page, size})
    ↓
GET /api/first-use/long-term?minDays=1095&page=1&size=10
    ↓
longTermUsers ← data.items（全員 warningFlag=true、赤色表示）

--- 長期利用者エクスポート ---
exportData()
    ↓
api/firstUse.js  exportLongTermUsers() → GET /api/first-use/export（blob）→ Excel ダウンロード

---

### 3.9 空き室管理 — VacancyList

**ファイル**: `src/views/vacancy/VacancyList.vue`  
**ルート**: `/vacancies`

```
VacancyList.vue  onMounted() / loadData()
    ↓
api/vacancy.js  getVacancies({gender, area})
    ↓
GET /api/vacancies?gender=MALE&area=TOKYO
    ↓
vacancies ← data（dormitories[] → rooms[] → status VACANT/OCCUPIED）

--- 空室クリック ---
onVacantClick(room, dorm)
    ↓
router.push({path:'/occupancy', query:{roomId, dormitoryId}})
    ↓
OccupancyList が query パラメータを受けて事前入力
```

---

### 3.10 寮費管理 — FeeList ★改修（詳細ドロワー追加）

**ファイル**: `src/views/fee/FeeList.vue`  
**ルート**: `/fees`

```
FeeList.vue  onMounted() / loadData()
    ↓
api/fee.js  getFees({page, size, targetYm, employeeId, status})
    ↓
GET /api/fees?page=1&size=10&targetYm=202606&status=DRAFT
    ↓
tableData ← data.items

--- 寮費詳細ドロワー ---
openDetail(feeId)
    ↓
api/fee.js  getFee(id)
    ↓
GET /api/fees/{id}
    ↓
feeDetail ← data → el-drawer に表示（面積/日数/単価/計算式の内訳）

--- 寮費生成 ---
openGenerateDialog() → handleGenerate()
    ↓
api/fee.js  generateFees({targetYearMonth: generateYm})
    ↓
POST /api/fees/generate
    ↓
loadData()

--- 確定 ---
handleConfirm(feeId)
    ↓
api/fee.js  confirmFee(id)
    ↓
PUT /api/fees/{id}/confirm
    ↓
loadData()

--- 確定取消 ---
handleUnconfirm(feeId)
    ↓
api/fee.js  unconfirmFee(id)
    ↓
PUT /api/fees/{id}/unconfirm
    ↓
loadData()

--- エクスポート ---
exportData()
    ↓
api/fee.js  exportFees(filters)
    ↓
GET /api/fees/export?targetYm=...&status=...（blob）
    ↓
CSV ダウンロード
```

---

### 3.11 備品管理 — EquipmentList

**ファイル**: `src/views/equipment/EquipmentList.vue`  
**ルート**: `/equipment`

```
EquipmentList.vue  onMounted() / loadData()
    ↓
api/equipment.js  getEquipmentMaster()
    ↓
GET /api/equipment-master
    ↓
tableData ← data

--- 新規/編集 ---
openDialog(row) → handleSubmit()
    ├── 新規：api/equipment.js  createEquipment(form)
    │       ↓
    │   POST /api/equipment-master
    │
    └── 編集：api/equipment.js  updateEquipment(form.equipmentId, form)
            ↓
        PUT /api/equipment-master/{id}

--- 削除 ---
handleDelete(id) → deleteEquipment(id) → DELETE /api/equipment-master/{id}
```

---

### 3.12 Excel 取込 — ImportPage ★改修（取込履歴タブ追加）

**ファイル**: `src/views/importExcel/ImportPage.vue`  
**ルート**: `/import`（ADMIN のみ）

```
ImportPage.vue  el-tabs（新規取込 | 取込履歴）

--- 新規取込タブ（3ステップウィザード）---
handleUpload()
    ↓
api/importExcel.js  uploadExcel(new FormData(file + dataType))
    ↓
POST /api/import/upload（multipart/form-data）
    ↓
importId ← data.importId
    ↓
自動バリデーション：validateImport(importId, {}) → POST /api/import/validate/{importId}
    ↓
importResult ← data → エラー一覧表示 → handleConfirm()
    ↓
api/importExcel.js  confirmImport(importId, {skipErrors: true})
    ↓
POST /api/import/confirm/{importId}

--- 取込履歴タブ ---
loadHistory()
    ↓
api/importExcel.js  getImportHistory({page, size})
    ↓
GET /api/import/history?page=1&size=10
    ↓
historyData ← data.items（取込ID/ファイル名/種別/成功/エラー/状態/操作者/日時）

---

### 3.13 操作ログ — AuditLog

**ファイル**: `src/views/audit/AuditLog.vue`  
**ルート**: `/audit`（ADMIN のみ）

```
AuditLog.vue  onMounted() / loadData()
    ↓
api/audit.js  getAuditLogs({page, size, operationType, startDate, endDate, operator, keyword})
    ↓
GET /api/audit-logs?page=1&size=20&operationType=OCCUPANCY&startDate=2026-01-01&endDate=2026-06-30
    ↓
tableData ← data.items

--- エクスポート ---
exportData()
    ↓
api/audit.js  exportAuditLogs(filters)
    ↓
GET /api/audit-logs/export?...（blob）
    ↓
CSV ダウンロード
```

---

## 四、Store 呼出関係

### useAuthStore（`src/store/index.js`）

| コンポーネント | 呼出メソッド | 用途 |
|------|------|------|
| `LoginPage.vue` | `authStore.login()` | ログイン処理 |
| `MainLayout.vue` | `authStore.userRole` / `authStore.userName` | メニュー表示制御 / ユーザー名表示 |
| `MainLayout.vue` | `authStore.logout()` | ログアウト |
| `router/index.js` | `localStorage.getItem('token')` | ルートガード |

---

## 五、コンポーネント間データフロー

### 5.1 入居登録 フォーム連動

```
OccupancyList.vue
    │
    ├── 社員選択（EmployeeSearchSelect 相当：el-select + remote）
    │   └── searchEmployees() → employeeOptions
    │       └── onEmployeeSelect() → selectedEmployee.gender が決まる
    │           │
    │           └── 寮ドロップダウン：dormitoryType === gender のみ有効
    │               │
    │               └── 寮選択 → onDormitorySelect()
    │                   └── getRoomsByDormitory() → roomOptions
    │                       └── status === 'VACANT' のみ選択可
    │                           │
    │                           └── handleMoveIn() → POST /api/occupancy/move-in
```

### 5.2 空室 → 入居 画面遷移

```
VacancyList.vue  onVacantClick(room, dorm)
    ↓
router.push({path:'/occupancy', query:{roomId, dormitoryId}})
    ↓
OccupancyList.vue  onMounted() で query パラメータ読取 → 事前入力
```

### 5.3 寮一覧 → 寮詳細 画面遷移

```
DormitoryList.vue  @click="$router.push(`/dormitories/${row.dormitoryId}`)"
    ↓
DormitoryDetail.vue  onMounted() → getDormitory(id) + getRoomsByDormitory(id)
```

### 5.4 寮詳細 → 部屋詳細 画面遷移

```
DormitoryDetail.vue  @click="$router.push(`/rooms/${row.roomId}`)"
    ↓
RoomDetail.vue  onMounted() → getRoom(roomId) + getRoomOccupancyHistory(roomId)
```

---

## 六、API 一覧（全 64 関数）

| # | モジュール | 関数 | メソッド | エンドポイント |
|---|------|------|------|------|
| 1 | auth | login | POST | `/auth/login` |
| 2 | auth | logout | POST | `/auth/logout` |
| 3 | auth | getCurrentUser | GET | `/auth/current-user` |
| 4 | auth | changePassword | PUT | `/auth/change-password` |
| 5 | auth | resetPassword | POST | `/auth/reset-password` |
| 6 | dormitory | getDormitories | GET | `/dormitories` |
| 7 | dormitory | getDormitory | GET | `/dormitories/{id}` |
| 8 | dormitory | createDormitory | POST | `/dormitories` |
| 9 | dormitory | updateDormitory | PUT | `/dormitories/{id}` |
| 10 | dormitory | deleteDormitory | DELETE | `/dormitories/{id}` |
| 11 | dormitory | getDormitoryRooms | GET | `/dormitories/{id}/rooms` |
| 12 | dormitory | getDormitoryVacancySummary | GET | `/dormitories/{id}/vacancy-summary` |
| 13 | room | getRoomsByDormitory | GET | `/dormitories/{dormitoryId}/rooms` |
| 14 | room | getRoom | GET | `/rooms/{roomId}` |
| 15 | room | createRoom | POST | `/rooms` |
| 16 | room | updateRoom | PUT | `/rooms/{roomId}` |
| 17 | room | deleteRoom | DELETE | `/rooms/{roomId}` |
| 18 | room | getRoomOccupancyHistory | GET | `/rooms/{roomId}/occupancy-history` |
| 19 | employee | getEmployees | GET | `/employees` |
| 20 | employee | getEmployee | GET | `/employees/{id}` |
| 21 | employee | createEmployee | POST | `/employees` |
| 22 | employee | updateEmployee | PUT | `/employees/{id}` |
| 23 | employee | deleteEmployee | DELETE | `/employees/{id}` |
| 24 | employee | searchEmployees | GET | `/employees/search` |
| 25 | occupancy | getOccupancyList | GET | `/occupancy` |
| 26 | occupancy | getOccupancy | GET | `/occupancy/{id}` |
| 27 | occupancy | moveIn | POST | `/occupancy/move-in` |
| 28 | occupancy | moveOut | POST | `/occupancy/{id}/move-out` |
| 29 | occupancy | checkConflict | GET | `/occupancy/check-conflict` |
| 30 | firstUse | getFirstUseList | GET | `/first-use` |
| 31 | firstUse | getFirstUseByEmployee | GET | `/first-use/{employeeId}` |
| 32 | firstUse | getLongTermUsers | GET | `/first-use/long-term` |
| 33 | firstUse | exportLongTermUsers | GET | `/first-use/export` (blob) |
| 34 | vacancy | getVacancies | GET | `/vacancies` |
| 35 | vacancy | getVacanciesByDormitory | GET | `/vacancies/dormitory/{dormitoryId}` |
| 36 | vacancy | getVacancyStats | GET | `/vacancies/stats` |
| 37 | vacancy | checkRoomVacancy | GET | `/vacancies/check/{roomId}` |
| 38 | fee | getFees | GET | `/fees` |
| 39 | fee | getFee | GET | `/fees/{id}` |
| 40 | fee | generateFees | POST | `/fees/generate` |
| 41 | fee | confirmFee | PUT | `/fees/{id}/confirm` |
| 42 | fee | unconfirmFee | PUT | `/fees/{id}/unconfirm` |
| 43 | fee | getEmployeeFeeHistory | GET | `/fees/employee/{employeeId}` |
| 44 | fee | exportFees | GET | `/fees/export` (blob) |
| 45 | equipment | getEquipmentMaster | GET | `/equipment-master` |
| 46 | equipment | getEquipment | GET | `/equipment-master/{id}` |
| 47 | equipment | createEquipment | POST | `/equipment-master` |
| 48 | equipment | updateEquipment | PUT | `/equipment-master/{id}` |
| 49 | equipment | deleteEquipment | DELETE | `/equipment-master/{id}` |
| 50 | equipment | getEquipmentProcessList | GET | `/equipment-process` |
| 51 | equipment | getEquipmentProcess | GET | `/equipment-process/{id}` |
| 52 | equipment | createEquipmentProcess | POST | `/equipment-process` |
| 53 | equipment | updateEquipmentProcess | PUT | `/equipment-process/{id}` |
| 54 | equipment | getEquipmentProcessByOccupancy | GET | `/equipment-process/occupancy/{occupancyId}` |
| 55 | importExcel | uploadExcel | POST | `/import/upload` |
| 56 | importExcel | getPreview | GET | `/import/preview/{importId}` |
| 57 | importExcel | validateImport | POST | `/import/validate/{importId}` |
| 58 | importExcel | getImportErrors | GET | `/import/errors/{importId}` |
| 59 | importExcel | confirmImport | POST | `/import/confirm/{importId}` |
| 60 | importExcel | getImportHistory | GET | `/import/history` |
| 61 | importExcel | downloadTemplate | GET | `/import/template/{type}` (blob) |
| 62 | audit | getAuditLogs | GET | `/audit-logs` |
| 63 | audit | getAuditLog | GET | `/audit-logs/{id}` |
| 64 | audit | exportAuditLogs | GET | `/audit-logs/export` (blob) |

---

## 七、未使用の API 関数（前端定義済・未呼出）

| 関数 | モジュール | 理由 |
|------|------|------|
| `changePassword` | auth | MainLayout に未実装 |
| `resetPassword` | auth | 管理画面未実装 |
| `checkConflict` | occupancy | 入居前に事前チェック未実装 |
| `getFirstUseByEmployee` | firstUse | 個別社員詳細未展開 |
| `getVacanciesByDormitory` | vacancy | 寮別空室API独立未使用 |
| `checkRoomVacancy` | vacancy | 部屋単位空室チェック未使用 |
| `getEquipment` | equipment | 備品詳細画面未実装 |
| `getEquipmentProcess` | equipment | 備品処理詳細未実装 |
| `getEquipmentProcessList` | equipment | 備品処理一覧画面未実装 |
| `updateEquipmentProcess` | equipment | 備品処理更新未実装 |
| `getPreview` | importExcel | 取込プレビュー未実装 |
| `getImportErrors` | importExcel | エラー詳細API未使用 |
| `downloadTemplate` | importExcel | テンプレートDL未実装 |

---

## 八、命名規則チェック

| 規則 | 実態 | 判定 |
|------|------|------|
| ページ：`views/{業務域}/{機能}.vue` | `views/dormitory/DormitoryList.vue` 等 | ✅ 適合 |
| コンポーネント：`{業務域}{コンポーネント名}.vue` | 全ページ直書き、共通コンポーネントなし | ⚠️ 一部 Extract 推奨 |
| API：`api/{業務域}.js` | `api/dormitory.js` 等（`index.js` ではなく直下） | ⚠️ 構造差異 |
| Store：`store/index.js` | 単一ファイル（`modules/` なし） | ⚠️ 規模拡大時分割推奨 |
| Utils：`utils/` | 未使用（ディレクトリのみ） | ⚠️ 空ディレクトリ |

---

> **本ドキュメントは `02-前端codeGraphy的Ruler.instructions.md` のルールに従い、全ファイルを解析して自動生成されました。**
> 新規ページ/コンポーネント/API 追加時は必ず本ドキュメントを更新してください。
