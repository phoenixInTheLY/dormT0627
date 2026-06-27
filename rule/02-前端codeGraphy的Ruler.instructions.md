# 前端业务代码生成检查规则

## 核心原则

严格要求：在生成任何前端业务代码之前，AI 必须主动使用 `read_file` 工具查看 `func.md` 文档，全面确认是否已有相关的页面、组件、接口或功能逻辑。

---

## 强制检查流程

### 第一步：必须主动查看 func_front.md（没有就直接生成）

- **强制要求**：使用 `read_file` 工具查看完整的 `func_front.md` 文档
- **检查范围**：Views（页面视图）、Components（公共组件）、Api（接口模块）、Store（状态管理）、Utils（工具函数）等其他文件
- **检查目的**：确认是否已有相关页面、复用组件或已定义的接口

### 第二步：逐层分析现有功能

1. **页面层检查**：查看 Views 部分，确认是否已有相同或相似的页面
2. **组件层检查**：查看 Components 部分，确认是否已有通用表格、表单、弹窗
3. **接口层检查**：查看 Api 部分，确认是否已有对应业务接口
4. **状态管理层检查**：查看 Store 部分，确认是否已有相关 Pinia Store
5. **工具类检查**：查看 Utils 部分，确认是否已有工具函数或常量定义
6. 等其他检查

### 第三步：代码复用决策

- **优先级 1**：如果发现已有完全匹配的功能，直接复用现有代码
- **优先级 2**：如果发现已有类似功能，在现有类中扩展方法
- **优先级 3**：如果发现相关但不完全匹配的功能，评估是否可以重构复用
- **最后选择**：只有在确认没有任何相关功能时，才创建新的文件

---

## 典型业务场景调用链路示例

所有新增、修改、删除、查询功能，必须明确写出以下格式的调用链路。

### 页面初始化数据取得

```
views/order/list.vue  onMounted()
    ↓
api/order/index.js  getOrderList()
    ↓
store/modules/order.js  fetchOrderList()
    ↓
后端 OrderController.getOrderList()
```

### 新增一条数据（前端 → 后端）

```
views/system/user.vue  handleAdd()
    ↓
components/UserForm.vue  submit()
    ↓
api/system/user.js  createUser()
    ↓
后端 UserController.createUser()
```

### 修改数据

```
views/goods/sku.vue  handleEdit()
    ↓
components/GoodsSkuForm.vue  submitUpdate()
    ↓
api/goods/sku.js  updateSku()
    ↓
后端 GoodsSkuController.updateSku()
```

### 删除数据

```
views/order/list.vue  handleDelete()
    ↓
api/order/index.js  deleteOrder()
    ↓
store/modules/order.js  removeOrder()
    ↓
后端 OrderController.deleteOrder()
```

### 状态变更

```
views/system/role.vue  toggleStatus()
    ↓
api/system/role.js  changeStatus()
    ↓
store/modules/role.js  updateStatus()
    ↓
后端 RoleController.changeStatus()
```

### 数据联动

```
views/order/create.vue  onShopChange()
    ↓
api/shop/staff.js  getStaffByShop()
    ↓
components/StaffSelect.vue  updateOptions()
    ↓
后端 ShopController.getStaff()
```

### 图表 / 大屏初始化

```
views/dashboard/index.vue  onMounted()
    ↓
api/dashboard/index.js  getData()
    ↓
utils/echarts.js  renderChart()
    ↓
后端 DashboardController.getData()
```

---

## 违规检查机制

### 发现重复开发的处理

1. **立即停止**：一旦发现已有相关功能，立即停止新开发
2. **重新分析**：分析现有功能是否满足需求
3. **选择策略**：确定是复用、扩展还是重构
4. **重新实施**：基于选定策略重新实施

### 检查不充分的后果

- **代码冗余**：页面、组件、接口重复
- **维护困难**：相同逻辑分散在多处
- **体验不一致**：表单校验、交互行为不统一
- **效率下降**：浪费开发与联调时间

---

## 命名规范参考

参考 `func_front.md` 中现有前端代码的命名模式：

| 类型 | 命名规范 | 示例 |
|------|----------|------|
| 页面视图 | `views/{业务域}/{功能}.vue` | `views/order/list.vue` |
| 组件名称 | `{业务域}{组件名}.vue` | `components/UserForm.vue` |
| 接口文件 | `api/{业务域}/index.js` | `api/order/index.js` |
| Store 模块 | `store/modules/{业务域}.js` | `store/modules/order.js` |
| 工具函数 | `utils/{功能}.js` | `utils/echarts.js` |

---

## 文档同步要求

- **每次新增页面**：必须同步更新 `func_front.md` 的 Views 结构
- **每次新增组件**：必须同步说明 Props / Events
- **每次新增接口**：必须同步参数与返回值
- **每次新增链路**：必须写入 A → B → C → 后端 调用链

---

## 执行检查清单

在开始任何前端代码开发或修改前，请确认：

- [ ] 已使用 `read_file` 工具查看完整的 `func_front.md` 文档
- [ ] 已逐层检查 Views / Components / Api / Store / Utils
- [ ] 已确认没有重复或高度相似的功能
- [ ] 已明确本次功能的调用链路（A → B → C → 后端）
- [ ] 已准备在完成后同步更新 `func_front.md` 文档

---

> **重要提醒：**
> 违反此检查流程将导致前端代码臃肿、维护困难、联调混乱，且严重违背 Vue3 后台系统的工程化规范，必须严格遵守！
