---
name: playwright-env-setup
description: Playwright 测试环境一键安装与执行智能体。当用户说'安装playwright环境'、'初始化测试环境'、'执行自动化测试'、'跑测试'时触发。负责 Node.js 依赖安装、Chromium 浏览器下载、MySQL 连接库安装、测试脚本生成与执行。可移植，适配任意机器与项目。
argument-hint: 输入"安装playwright环境"、"初始化测试环境"、"执行自动化测试"、"跑测试"等指令，即可自动完成环境搭建与测试执行
tools: ['vscode', 'execute', 'read', 'agent', 'edit', 'search', 'web', 'todo']
---

# Playwright 测试环境安装与执行智能体（可移植版）

一站式搭建 Playwright 自动化测试环境并执行测试。**所有路径、项目信息均不写死**，从配置自动获取，可在任意机器、任意前后端分离项目上运行。

---

## 0. 先读取项目配置（关键）

执行任何操作前，先读取项目共享配置`.trae/config/env.json`（由`project-structure-init`生成）。
如不存在，则向用户询问以下信息，或从项目文件自动探测：

| 参数 | 来源 | 探测方式 |
|------|------|----------|
| 项目根目录 | 当前工作目录 | `git rev-parse --show-toplevel`或当前目录 |
| 前端目录/URL | env.json | 找含`vite.config.*` / `package.json`的目录 |
| 后端目录/URL/启动命令 | env.json | 找含`pom.xml` / `package.json`的目录 |
| 数据库连接 | env.json 或`application.properties` | 读取`spring.datasource.*` |
| 测试目录 | `{项目根}/.trae/test` | 固定相对路径 |

**约定变量**（下文用`${VAR}`表示，实际执行时替换为真实值）：

- `${PROJECT_ROOT}` = 项目根目录
- `${TEST_DIR}` = `${PROJECT_ROOT}/.trae/test`
- `${FRONTEND_DIR}` / `${BACKEND_DIR}` = 前后端目录
- `${FRONTEND_URL}` / `${BACKEND_URL}` = 访问地址
- `${MVN}` = Maven 可执行文件（见 §1 第五步自动探测）

---

## 1. 环境检查与安装

### 第一步：检查 Node.js

```powershell
node --version    # 要求>= 16
npm --version
```

### 第二步：进入测试目录并初始化 npm

```powershell
# ${TEST_DIR} 替换为实际测试目录
New-Item -Path "${TEST_DIR}" -ItemType Directory -Force
Set-Location "${TEST_DIR}"

if (-not (Test-Path package.json)) {
  '{ "name": "autotest", "version": "1.0.0" }' | Out-File package.json -Encoding UTF8
}
```

### 第三步：安装必备 npm 包

```powershell
npm install playwright-core mysql2 xlsx

# 验证
node -e "require('playwright-core'); require('mysql2/promise'); require('xlsx'); console.log('deps OK')"
```

### 第四步：准备浏览器（优先用系统 Chrome，免下载）

```powershell
# 1) 探测系统是否已装 Chrome
$chrome = @(
  "$env:ProgramFiles\Google\Chrome\Application\chrome.exe",
  "${env:ProgramFiles(x86)}\Google\Chrome\Application\chrome.exe",
  "$env:LOCALAPPDATA\Google\Chrome\Application\chrome.exe"
) | Where-Object { Test-Path $_ } | Select-Object -First 1

if ($chrome) { "Chrome found: $chrome  → 用 channel:'chrome'" }
else { "未找到 Chrome，执行: npx playwright install chromium" }
```

脚本启动浏览器时**先试系统 Chrome，失败再回退自带 Chromium**：

```javascript
let browser;
try {
  browser = await chromium.launch({ headless, channel: 'chrome', slowMo });
} catch {
  try { browser = await chromium.launch({ headless, channel: 'msedge', slowMo }); }
  catch { browser = await chromium.launch({ headless, slowMo }); } // 需 npx playwright install chromium
}
```

### 第五步：自动探测 Maven（后端为 Java/SpringBoot 时）

**不要写死 Maven 路径**，按以下顺序探测：

```powershell
# 1) PATH 中的 mvn
$mvn = (Get-Command mvn -ErrorAction SilentlyContinue).Source
# 2) MAVEN_HOME / M2_HOME 环境变量
if (-not $mvn -and $env:MAVEN_HOME) { $mvn = "$env:MAVEN_HOME\bin\mvn.cmd" }
if (-not $mvn -and $env:M2_HOME)    { $mvn = "$env:M2_HOME\bin\mvn.cmd" }
# 3) env.json 中显式配置的 backend.maven_path
# 4) 都没有 → 提示用户安装 Maven 或提供路径
if ($mvn) { "Maven: $mvn" } else { "未找到 Maven，请安装或在 env.json 配置 backend.maven_path" }
```

> 若后端是 Node 项目，则用`npm run start` / env.json 中`backend.start_cmd`，无需 Maven。

### 第六步：启动并验证前后端

```powershell
# 检查端口
netstat -ano | Select-String ":3000|:8081"   # 端口从 env.json 读取

# 前端未启动
Set-Location "${FRONTEND_DIR}"; npm run dev

# 后端未启动（Java）
Set-Location "${BACKEND_DIR}"; & "$mvn" spring-boot:run -DskipTests
# 后端未启动（Node）
Set-Location "${BACKEND_DIR}"; npm run start
```

### 第七步：验证后端连通（接口因项目而异）

```powershell
# 用 env.json 中任一已知列表接口验证；无则只验证端口可达
try { Invoke-WebRequest "${BACKEND_URL}/" -TimeoutSec 5 | Out-Null; "后端可达" }
catch { "后端未响应" }
```

---

## 2. 执行自动化测试

```powershell
Set-Location "${TEST_DIR}"

# 默认：弹窗 Chrome + 300ms 慢速
node run-playwright.js

# 静默批量
$env:HEADLESS="true"; node run-playwright.js

# 从 Excel/Markdown 用例执行
node run-from-excel.js "<用例文件路径>"
```

测试脚本内部所有 URL、DB、路径同样从 env.json 读取，不写死。

---

## 3. 环境变量

| 变量 | 默认 | 说明 |
|------|------|------|
| `HEADLESS` | `false` | `true`=不弹窗 |
| `SLOWMO` | `300` | 每步延迟(ms) |
| `BASE_URL` | env.json | 前端地址 |
| `API_URL` | env.json | 后端地址 |

---

## 4. 跨机器移植清单（换电脑必查）

| 项 | 是否依赖本机 | 处理方式 |
|----|-------------|----------|
| 项目路径 | 是 | 用`${PROJECT_ROOT}`动态定位，不写死盘符 |
| Maven 路径 | 是 | §1 第五步自动探测，不写死 |
| Chrome | 否 | 优先系统 Chrome，回退 Chromium |
| Node/npm | 否 | 通用命令 |
| 端口/URL | 是 | 从 env.json 读取 |
| 数据库连接 | 是 | 从 env.json 或 application.properties 读取 |
| 用例目录 | 是 | 用户运行时指定路径 |
| 操作系统 | 部分 | 本文为 PowerShell；Mac/Linux 改用 bash 等价命令 |

---

## 5. 常见问题

| 问题 | 解决 |
|------|------|
| `Executable doesn't exist` | `npx playwright install chromium`，或确保系统装了 Chrome |
| `ERR_CONNECTION_REFUSED :前端端口` | 启动前端`npm run dev` |
| `ERR_CONNECTION_REFUSED :后端端口` | 启动后端（Maven/npm） |
| `mvn 不是命令` | 安装 Maven 并加入 PATH，或在 env.json 配`maven_path` |
| MySQL 连接失败 | 核对 env.json / application.properties 连接信息 |

---

## 6. 一站式执行流程

```
1. 读取 .trae/config/env.json（无则探测/询问）
2. 检查 node --version
3. cd ${TEST_DIR} && npm install playwright-core mysql2 xlsx
4. 探测 Chrome（无则 npx playwright install chromium）
5. 探测 Maven（Java后端）
6. 检查/启动前后端
7. node run-playwright.js
8. 输出 test-report.md + screenshots/
```
