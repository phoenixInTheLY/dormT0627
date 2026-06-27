# 01 認証・権限 API 文档

> 对应详细设计：`01_auth_detailed_design.md`
> 对应前端 API：`src/api/auth.js`
> 对应页面：`src/views/login/LoginPage.vue`

---

## 1. 用户登录

**接口名称：** 用户登录

**功能描述：** 用户通过用户名和密码进行身份认证，成功后返回 JWT Token 和用户基本信息。支持登录失败锁定机制（5次失败锁定15分钟）。

**接口地址：** `/api/auth/login`

**请求方式：** POST

**权限要求：** 无

### 功能说明

```mermaid
sequenceDiagram
    participant Client as 前端 (Vue3)
    participant Controller as AuthController
    participant Service as AuthService
    participant DB as MySQL
    participant Redis as Redis

    Client->>Controller: POST /api/auth/login
    Controller->>Service: authenticate(username, password)
    Service->>Redis: checkLocked(username)
    alt 账户已锁定
        Redis-->>Service: locked=true
        Service-->>Controller: 423 Locked
        Controller-->>Client: 账户已锁定
    else 未锁定
        Service->>DB: SELECT * FROM sys_user WHERE username=?
        DB-->>Service: user record
        Service->>Service: BCrypt.verify(password, hash)
        alt 密码正确
            Service->>Redis: SET session:{userId}:token (TTL=900s)
            Service->>Redis: DEL login:attempt:{username}
            Service->>DB: UPDATE last_login_at
            Service-->>Controller: token + user info
            Controller-->>Client: 200 OK
        else 密码错误
            Service->>Redis: INCR login:attempt:{username}
            alt 失败次数 >= 5
                Service->>Redis: SET login:locked:{username} (TTL=900s)
                Service-->>Controller: 423 Locked
            else
                Service-->>Controller: 401 Unauthorized
            end
        end
    end
```

### 请求参数

```json
{
  "username": "yamada",
  "password": "password123"
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| username | string | 是 | 用户名，4-50文字 | yamada |
| password | string | 是 | 密码，6-100文字 | password123 |

### 响应参数

#### 成功响应 (200)

```json
{
  "code": 0,
  "message": "ログイン成功",
  "data": {
    "token": "eyJhbGciOi...",
    "user": {
      "userId": "U001",
      "username": "yamada",
      "displayName": "山田太郎",
      "role": "MANAGER",
      "expiresIn": 900
    }
  }
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| code | int | 是 | 状态码 | 0 |
| message | string | 是 | 提示信息 | ログイン成功 |
| data | object | 是 | 响应数据 | |
| data.token | string | 是 | JWT Token | eyJhbGciOi... |
| data.user | object | 是 | 用户信息 | |
| data.user.userId | string | 是 | 用户ID | U001 |
| data.user.username | string | 是 | 用户名 | yamada |
| data.user.displayName | string | 是 | 显示名 | 山田太郎 |
| data.user.role | string | 是 | 角色（ADMIN/MANAGER/HR/FINANCE/STAFF） | MANAGER |
| data.user.expiresIn | int | 是 | Token有效期（秒） | 900 |

#### 错误响应 (401)

```json
{ "code": 401, "message": "ユーザー名またはパスワードが間違っています" }
```

#### 错误响应 (423)

```json
{ "code": 423, "message": "アカウントがロックされています。15分後に再試行してください" }
```

### 业务规则

| 规则编号 | 说明 |
|----------|------|
| — | Token 有效期 15 分钟（900秒），每次 API 请求刷新 TTL（滑动过期） |
| — | 登录失败 1-4 次：返回 401 |
| — | 登录失败 ≥5 次：锁定 15 分钟，返回 423 |
| — | 锁定期间尝试登录：返回剩余锁定时间 |

---

## 2. 用户登出

**接口名称：** 用户登出

**功能描述：** 清除当前用户的会话 Token。

**接口地址：** `/api/auth/logout`

**请求方式：** POST

**权限要求：** 登录用户

### 功能说明

```mermaid
sequenceDiagram
    participant Client as 前端
    participant Server as AuthController
    Client->>Server: POST /api/auth/logout
    Server->>Server: Redis DEL session:{userId}:token
    Server-->>Client: 200 OK
```

### 响应参数

#### 成功响应 (200)

```json
{ "code": 0, "message": "ログアウトしました" }
```

---

## 3. 获取当前用户信息

**接口名称：** 获取当前用户信息

**功能描述：** 根据请求头中的 Token 返回当前登录用户的基本信息。

**接口地址：** `/api/auth/current-user`

**请求方式：** GET

**权限要求：** 登录用户

### 响应参数

#### 成功响应 (200)

```json
{
  "code": 0,
  "data": {
    "userId": "U001",
    "username": "yamada",
    "displayName": "山田太郎",
    "role": "MANAGER"
  }
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| data.userId | string | 是 | 用户ID | U001 |
| data.username | string | 是 | 用户名 | yamada |
| data.displayName | string | 是 | 显示名 | 山田太郎 |
| data.role | string | 是 | 角色 | MANAGER |

#### 错误响应 (401)

```json
{ "code": 401, "message": "Token が無効または期限切れです" }
```

---

## 4. 修改密码

**接口名称：** 修改密码

**功能描述：** 当前登录用户修改自己的密码，需要提供旧密码进行验证。

**接口地址：** `/api/auth/change-password`

**请求方式：** PUT

**权限要求：** 登录用户

### 请求参数

```json
{
  "oldPassword": "oldpass123",
  "newPassword": "newpass456",
  "confirmPassword": "newpass456"
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| oldPassword | string | 是 | 旧密码 | oldpass123 |
| newPassword | string | 是 | 新密码（6-100文字） | newpass456 |
| confirmPassword | string | 是 | 确认新密码 | newpass456 |

### 响应参数

#### 成功响应 (200)

```json
{ "code": 0, "message": "パスワードを変更しました" }
```

#### 错误响应 (400)

```json
{ "code": 400, "message": "旧パスワードが正しくありません" }
```

```json
{ "code": 400, "message": "新パスワードと確認が一致しません" }
```

### 业务规则

| 规则编号 | 说明 |
|----------|------|
| AUTH_006 | 旧密码不正确时返回 400 |
| AUTH_007 | 新密码与确认密码不一致时返回 400 |

---

## 5. 重置密码（管理员）

**接口名称：** 重置密码

**功能描述：** 管理员为指定用户重置密码。

**接口地址：** `/api/auth/reset-password`

**请求方式：** POST

**权限要求：** ADMIN

### 请求参数

```json
{
  "userId": "U005",
  "newPassword": "reset123456"
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| userId | string | 是 | 目标用户ID | U005 |
| newPassword | string | 是 | 新密码（6-100文字） | reset123456 |

### 响应参数

#### 成功响应 (200)

```json
{ "code": 0, "message": "パスワードをリセットしました" }
```

---

## 错误码汇总

| 错误码 | HTTP Status | 说明 |
|--------|-------------|------|
| AUTH_001 | 401 | 用户名或密码错误 |
| AUTH_002 | 423 | 账户已锁定 |
| AUTH_003 | 403 | 账户已禁用 |
| AUTH_004 | 401 | Token 无效或已过期 |
| AUTH_005 | 403 | 无访问权限 |
| AUTH_006 | 400 | 旧密码不正确 |
| AUTH_007 | 400 | 新密码与确认不一致 |
