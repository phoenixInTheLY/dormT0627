# API文档规范 Ruler

> 适用范围：寮管理システム全模块 API 文档生成与维护

---

## 文档同步要求

**当生成或修改 API 接口时，以下内容变更必须同步更新 API 文档：**

- 入参结构变更
- 返回参数变更
- URL 地址变更
- 请求方式变更

---

## API 响应统一格式

本系统所有 API 均采用统一响应格式：

```json
{
  "code": 0,
  "message": "操作成功",
  "data": {}
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| code | int | 业务状态码，0 表示成功，非 0 表示异常 |
| message | string | 提示信息 |
| data | object/array/null | 响应数据体 |

通用错误码：

| code | HTTP Status | 说明 |
|------|-------------|------|
| 0 | 200 | 成功 |
| 400 | 400 | 参数校验失败 |
| 401 | 401 | 未登录 / Token 无效 |
| 403 | 403 | 无权限 |
| 404 | 404 | 资源不存在 |
| 409 | 409 | 业务规则冲突 |
| 423 | 423 | 账户锁定 |
| 500 | 500 | 服务器内部错误 |

---

## 文档格式标准

### 基本模板

```markdown
## 接口名称

**接口名称：** 简短描述接口功能

**功能描述：** 详细描述接口的业务用途

**接口地址：** /api/endpoint

**请求方式：** GET/POST/PUT/DELETE

**权限要求：** ADMIN/MANAGER/HR/FINANCE/STAFF

### 功能说明

详细描述接口的业务逻辑：

```mermaid
sequenceDiagram
    participant Client as 前端
    participant Server as 后端
    Client->>Server: 请求
    Server-->>Client: 响应
```

### 请求参数

#### Query Parameters（GET 请求时）

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| page | int | 否 | 页码（默认1） | 2 |

#### Request Body（POST/PUT 请求时）

```json
{
  "field": "value"
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| field | string | 是 | 字段说明 | value |

### 响应参数

#### 成功响应 (200/201)

```json
{
  "code": 0,
  "message": "success",
  "data": {}
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| code | int | 是 | 状态码 | 0 |
| message | string | 是 | 提示信息 | success |
| data | object | 是 | 响应数据 |  |
| data.xxx | type | 是/否 | 字段说明 | example |

#### 错误响应

```json
{
  "code": 400,
  "message": "错误说明"
}
```

### 业务规则

| 规则编号 | 说明 |
|----------|------|
| BR-XX | 规则描述 |
```

---

## 分页响应统一格式

```json
{
  "code": 0,
  "data": {
    "total": 100,
    "items": []
  }
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| data.total | int | 总记录数 |
| data.items | array | 数据列表 |

---

## 文档文件命名规范

```
docAPI/{序号}_{模块名}_API.md

例：
docAPI/01_auth_API.md
docAPI/02_dormitory_API.md
```

---

## 执行检查清单

- [ ] 接口 URL 与前端 API 调用文件一致
- [ ] 请求参数与详细设计文档一致
- [ ] 响应参数与详细设计文档一致
- [ ] 错误码与详细设计文档一致
- [ ] 业务规则引用正确
- [ ] Mermaid 流程图正确渲染
