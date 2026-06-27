# 認証・権限モジュール 詳細設計書

> 対応要件：Stage3_PRD.md | 技術スタック：Vue3 + Spring Boot + MySQL + Redis

---

## 1. モジュール概要

本モジュールは、寮管理システムのユーザー認証、セッション管理、権限制御を担当する。システムは内部 Web システムであり、Session/Token ベースの認証方式を採用し、ログアウト後 15 分で自動失効する。

### 1.1 コア機能

| 機能 | 説明 |
|------|------|
| ユーザーログイン | ユーザー名/パスワード認証 |
| セッション管理 | 15分間無操作で自動失効 |
| 権限制御 | ロールベースのページ/機能アクセス制御 |
| パスワード管理 | パスワード変更、リセット |

### 1.2 ロール定義

| ロール | 権限範囲 | 説明 |
|------|------|------|
| ADMIN | 全機能 | 寮管理者、IT責任者 |
| MANAGER | 寮/部屋/入退寮/空室/備品 | 寮管理者 |
| HR | 社員管理/初回利用日閲覧 | 人事 |
| FINANCE | 寮費管理/エクスポート | 財務 |
| STAFF | 備品管理 | 寮務員 |

---

## 2. API 設計

### 2.1 API一覧

| メソッド | パス | 説明 | 権限 |
|------|------|------|------|
| POST | `/api/auth/login` | ユーザーログイン | なし |
| POST | `/api/auth/logout` | ログアウト | ログインユーザー |
| GET | `/api/auth/current-user` | 現在のユーザー情報取得 | ログインユーザー |
| PUT | `/api/auth/change-password` | パスワード変更 | ログインユーザー |
| POST | `/api/auth/reset-password` | パスワードリセット | ADMIN |

### 2.2 インタフェース詳細設計

#### POST /api/auth/login

**Request:**
```json
{
  "username": "string (必須, 4-50文字)",
  "password": "string (必須, 6-100文字)"
}
```

**Response (200):**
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

**Response (401):**
```json
{ "code": 401, "message": "ユーザー名またはパスワードが間違っています" }
```

**Response (423):**
```json
{ "code": 423, "message": "アカウントがロックされています。15分後に再試行してください" }
```

---

## 3. 認証フロー

```text
┌──────────┐    POST /login    ┌─────────────┐
│  フロント  │ ─────────────────>│  AuthController│
│ エンド    │                   │              │
│ Vue3     │                   │              │
└──────────┘                   └──────┬──────┘
                                      │
                              ┌───────▼───────┐
                              │  AuthService   │
                              │  - authenticate│
                              │  - checkLocked │
                              └───────┬───────┘
                                      │
                    ┌─────────────────┼─────────────────┐
                    │                 │                  │
            ┌───────▼──────┐  ┌──────▼──────┐  ┌───────▼──────┐
            │ UserMapper    │  │ Redis       │  │ LoginAttempt  │
            │ (MySQL検索)   │  │ (Session保存)│  │ (失敗カウンタ) │
            └───────────────┘  └─────────────┘  └──────────────┘
```

### 3.1 ログインフロー

1. フロントエンドが `username` + `password` を送信
2. `AuthService.authenticate()` が MySQL `sys_user` テーブルを検索
3. パスワードを BCrypt で照合
4. Redis の失敗カウンタをチェック、≥5回で15分間ロック
5. 検証成功 → JWT Token を生成（有効期限15分）
6. Token を Redis に保存：`session:{userId}:token`
7. Token + ユーザー情報を返却

### 3.2 セッションタイムアウト機構

- Token 有効期限：**15分**（900秒）
- API リクエスト毎に TTL をリフレッシュ（スライディング期限切れ）
- タイムアウト後、フロントエンドが自動的にログインページへ遷移
- バックエンドインターセプターで Token の有効性を検証

### 3.3 ログイン失敗ロック

| 失敗回数 | 処理 |
|------|------|
| 1-4 回 |「ユーザー名またはパスワードが間違っています」を返却 |
| ≥5 回 | 15分間ロック、「アカウントがロックされています」を返却 |
| ロック期間中の試行 | 残りロック時間を返却 |

---

## 4. データベース設計

### 4.1 sys_user（システムユーザーテーブル）

| フィールド | 型 | 必須 | 説明 |
|------|------|------|------|
| user_id | VARCHAR(32) | ✅ | ユーザーID、PK |
| username | VARCHAR(50) | ✅ | ユーザー名、UNIQUE |
| password_hash | VARCHAR(255) | ✅ | BCrypt パスワードハッシュ |
| display_name | VARCHAR(100) | ✅ | 表示名 |
| role | ENUM('ADMIN','MANAGER','HR','FINANCE','STAFF') | ✅ | ロール |
| status | ENUM('ACTIVE','DISABLED') | ✅ | 状態 |
| last_login_at | DATETIME | | 最終ログイン日時 |
| is_deleted | BOOLEAN | ✅ | 論理削除 |
| created_at | DATETIME | ✅ | 作成日時 |
| updated_at | DATETIME | ✅ | 更新日時 |

### 4.2 Redis Key 設計

| Key パターン | 型 | TTL | 説明 |
|------|------|------|------|
| `session:{userId}:token` | String | 900s | ユーザーセッション Token |
| `login:attempt:{username}` | String | 900s | ログイン失敗カウンタ |
| `login:locked:{username}` | String | 900s | ロックフラグ |

---

## 5. クラス設計

### 5.1 Controller 層

| クラス名 | パス | 説明 |
|------|------|------|
| `AuthController` | `/api/auth` | 認証インタフェースコントローラー |

### 5.2 Service 層

| クラス名 | メソッド | 説明 |
|------|------|------|
| `AuthService` | `authenticate(username, password)` | ユーザー認証 |
| `AuthService` | `logout(userId)` | ログアウト、Session クリア |
| `AuthService` | `getCurrentUser(token)` | 現在のユーザー取得 |
| `AuthService` | `changePassword(userId, oldPwd, newPwd)` | パスワード変更 |
| `AuthService` | `resetPassword(userId, newPwd)` | 管理者パスワードリセット |
| `LoginAttemptService` | `recordFailure(username)` | 失敗記録 |
| `LoginAttemptService` | `isLocked(username)` | ロックチェック |
| `LoginAttemptService` | `clearAttempts(username)` | カウンタクリア |

### 5.3 Repository 層

| クラス名 | 説明 |
|------|------|
| `UserRepository` | sys_user テーブルデータアクセス |

---

## 6. フロントエンド設計

### 6.1 ページコンポーネント

- `LoginPage.vue` — ログインページ
- `authStore` (Pinia) — 認証状態管理
- `AuthGuard` (ルートガード) — 権限チェック

### 6.2 ルートガードロジック

```typescript
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore();
  if (!authStore.isAuthenticated && to.path !== '/login') {
    return next('/login');
  }
  if (to.meta.roles && !to.meta.roles.includes(authStore.user.role)) {
    return next('/403');
  }
  next();
});
```

---

## 7. エラーハンドリング

| エラーコード | 説明 | HTTP ステータス |
|------|------|------|
| AUTH_001 | ユーザー名またはパスワードが間違っています | 401 |
| AUTH_002 | アカウントがロックされています | 423 |
| AUTH_003 | アカウントが無効です | 403 |
| AUTH_004 | Token が無効または期限切れです | 401 |
| AUTH_005 | アクセス権限がありません | 403 |
| AUTH_006 | 旧パスワードが正しくありません | 400 |
| AUTH_007 | 新パスワードと確認が一致しません | 400 |
