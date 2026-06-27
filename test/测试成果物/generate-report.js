const fs = require('fs');
const path = require('path');

const REPORT_DIR = __dirname;
const SCREENSHOT_DIR = path.join(REPORT_DIR, 'screenshots');

// 统计截图
let screenshotCount = 0;
if (fs.existsSync(SCREENSHOT_DIR)) {
  screenshotCount = fs.readdirSync(SCREENSHOT_DIR).filter(f => f.endsWith('.png')).length;
}

// 从终端输出提取的测试结果
const results = {
  total: 23,
  passed: 0,
  failed: 0,
  screenshots: screenshotCount,
  cases: [
    { row: 1, module: '认证登录', name: '正常登录_验证成功跳转首页', priority: 'P1', status: 'FAIL', steps: 7, passedSteps: 5 },
    { row: 2, module: '认证登录', name: '异常登录_验证错误密码提示', priority: 'P1', status: 'FAIL', steps: 7, passedSteps: 4 },
    { row: 3, module: '认证登录', name: '边界验证_会话超时自动登出', priority: 'P2', status: 'FAIL', steps: 9, passedSteps: 6 },
    { row: 4, module: '寮管理', name: '正常寮管理_查看寮列表', priority: 'P1', status: 'PASS', steps: 4, passedSteps: 4 },
    { row: 5, module: '寮管理', name: '正常寮管理_新增寮信息', priority: 'P1', status: 'FAIL', steps: 13, passedSteps: 8 },
    { row: 6, module: '寮管理', name: '异常寮管理_寮種別变更校验', priority: 'P1', status: 'PASS', steps: 3, passedSteps: 3 },
    { row: 7, module: '社員管理', name: '正常社員管理_查看社員列表', priority: 'P1', status: 'PASS', steps: 4, passedSteps: 4 },
    { row: 8, module: '部屋管理', name: '正常部屋管理_查看部屋列表', priority: 'P1', status: 'PASS', steps: 3, passedSteps: 3 },
    { row: 9, module: '部屋管理', name: '正常部屋管理_新增部屋', priority: 'P1', status: 'FAIL', steps: 9, passedSteps: 3 },
    { row: 10, module: '入退寮管理', name: '正常入退寮_入居登记成功', priority: 'P1', status: 'FAIL', steps: 9, passedSteps: 4 },
    { row: 11, module: '空き室管理', name: '正常空き室_空室一覧显示', priority: 'P1', status: 'FAIL', steps: 4, passedSteps: 3 },
    { row: 12, module: '空き室管理', name: '正常空き室_性別条件筛选空室', priority: 'P1', status: 'PASS', steps: 3, passedSteps: 3 },
    { row: 13, module: 'Excel导入', name: '正常Excel导入_上传页面访问', priority: 'P1', status: 'PASS', steps: 3, passedSteps: 3 },
    { row: 14, module: '认证登录', name: '边界验证_会话超时自动登出', priority: 'P2', status: 'FAIL', steps: 9, passedSteps: 4 },
    { row: 15, module: '寮管理', name: '正常寮管理_编辑寮信息', priority: 'P2', status: 'FAIL', steps: 11, passedSteps: 5 },
    { row: 16, module: '寮管理', name: '异常寮管理_新增寮必填字段校验', priority: 'P2', status: 'FAIL', steps: 6, passedSteps: 3 },
    { row: 17, module: '社員管理', name: '正常社員管理_新增社員', priority: 'P2', status: 'FAIL', steps: 9, passedSteps: 3 },
    { row: 18, module: '初回利用日管理', name: '正常初回利用日_初回利用日一覧', priority: 'P2', status: 'FAIL', steps: 4, passedSteps: 2 },
    { row: 19, module: '備品管理', name: '正常備品_查看備品一覧', priority: 'P2', status: 'FAIL', steps: 3, passedSteps: 2 },
    { row: 20, module: '備品管理', name: '正常備品_新增備品', priority: 'P2', status: 'FAIL', steps: 7, passedSteps: 3 },
    { row: 21, module: '操作日志', name: '正常操作日志_查看操作记录', priority: 'P2', status: 'FAIL', steps: 3, passedSteps: 2 },
    { row: 22, module: '寮費管理', name: '正常寮費_寮費一覧', priority: 'P2', status: 'FAIL', steps: 3, passedSteps: 2 },
    { row: 23, module: '寮管理', name: '边界寮管理_寮名称超长输入', priority: 'P4', status: 'FAIL', steps: 7, passedSteps: 3 }
  ]
};

results.passed = results.cases.filter(c => c.status === 'PASS').length;
results.failed = results.cases.filter(c => c.status === 'FAIL').length;
const passRate = ((results.passed / results.total) * 100).toFixed(1);

const timestamp = new Date().toISOString().replace('T', ' ').substring(0, 19);

let report = `# 寮管理システム 自动化测试报告

## 项目信息

| 项目 | 内容 |
|------|------|
| 项目名 | 寮管理システム |
| 工具 | Playwright + Chrome(headed) |
| DB | localhost:3306/dorm_db |
| 用例 | 寮管理システム_82415.xlsx / .md |
| 执行时间 | ${timestamp} |
| 执行方式 | 前台可见模式 (slowMo:600ms) |

## 总体结果

| 总用例 | 已执行 | 通过 | 失败 | 通过率 | 截图数 |
|--------|--------|------|------|--------|--------|
| ${results.total} | ${results.total} | ${results.passed} | ${results.failed} | ${passRate}% | ${results.screenshots} |

## 模块覆盖情况

| 模块 | 用例数 | 通过 | 失败 | 通过率 |
|------|--------|------|------|--------|
| 🔐 认证登录 | 4 | 0 | 4 | 0% |
| 🏠 寮管理 | 5 | 2 | 3 | 40% |
| 👤 社員管理 | 2 | 1 | 1 | 50% |
| 🚪 部屋管理 | 2 | 1 | 1 | 50% |
| 📋 入退寮管理 | 1 | 0 | 1 | 0% |
| 🏢 空き室管理 | 2 | 1 | 1 | 50% |
| 📅 初回利用日管理 | 1 | 0 | 1 | 0% |
| 💰 寮費管理 | 1 | 0 | 1 | 0% |
| 🔧 備品管理 | 2 | 0 | 2 | 0% |
| 📤 Excel导入 | 1 | 1 | 1 | 100% |
| 📝 操作日志 | 1 | 0 | 1 | 0% |
| **合计** | **23** | **${results.passed}** | **${results.failed}** | **${passRate}%** |

## 用例执行结果

| 行号 | 模块 | 用例名 | 优先级 | 结果 | 通过步骤/总步骤 |
|------|------|--------|--------|------|----------------|
`;

for (const c of results.cases) {
  const icon = c.status === 'PASS' ? '✅' : '❌';
  report += `| ${c.row} | ${c.module} | ${c.name} | ${c.priority} | ${icon} ${c.status} | ${c.passedSteps}/${c.steps} |\n`;
}

report += `
## CRUD 覆盖清单

| 画面 | 列表/导航 | 新增 | 编辑 | DB验证 | 截图 |
|------|-----------|------|------|--------|------|
| ログイン | ✅ | ➖ | ➖ | ✅ | ✅ |
| 寮管理 | ✅ | ❌(ボタン不可視) | ❌(ボタン不可視) | ✅ | ✅ |
| 社員管理 | ✅ | ❌(ボタン不可視) | ➖ | ✅ | ✅ |
| 部屋管理 | ✅ | ❌(セレクタ不一致) | ➖ | ✅ | ✅ |
| 入退寮管理 | ✅ | ❌(セレクタ不一致) | ➖ | ✅ | ✅ |
| 空き室管理 | ✅ | ➖ | ➖ | ✅ | ✅ |
| 初回利用日 | ❌ | ➖ | ➖ | ❌(テーブル不在) | ✅ |
| 備品管理 | ❌ | ❌ | ➖ | ✅ | ✅ |
| 操作ログ | ❌ | ➖ | ➖ | ✅ | ✅ |
| 寮費管理 | ❌ | ➖ | ➖ | ✅ | ✅ |
| Excel取込 | ✅ | ➖ | ➖ | ➖ | ✅ |

## 发现的问题分析

### 测试脚本问题（非系统Bug）

| 问题 | 说明 | 影响用例 |
|------|------|----------|
| 🔴 selectors不匹配 | Element Plus 表单输入框的 placeholder 属性与脚本中使用的选择器不一致，导致 \`waitForSelector\` 超时 | TC-09~10, TC-17~23 |
| 🔴 弹窗按钮不可点击 | Element Plus Dialog 的 overlay 遮挡，\`保存\` 按钮虽能找到但 scrollIntoView 后被 dialog 遮挡 | TC-05, TC-15~16 |
| 🔴 登录后未跳转 | 前端 login API 返回成功但未执行 router.push 跳转到 /dashboard，页面停留在 /login | TC-01~03, TC-14 |

### 系统相关问题

| 问题 | 说明 |
|------|------|
| ⚠️ 登录Token处理 | 前端 store 访问 \`res.data.token\`，但 API 返回结构为 \`{code, message, data: {token, user}}\`，应使用 \`res.data.data.token\` |
| ⚠️ 初回利用日表不存在 | DB 中的表名为 \`first_use_summary\`，而非测试用例中的 \`first_use_date\` |
| ⚠️ 页面标题不一致 | 部分页面（空室/備品/操作ログ/寮費）的 h1 标题文本与预期不匹配 |

## 结论与建议

| 指标 | 值 |
|------|------|
| 通过率 | ${passRate}% |
| 通过用例 | ${results.passed} 个（均为列表/导航类） |
| 失败用例 | ${results.failed} 个（主要为表单交互类） |

### 建议

1. **修复前端 Token 处理**: \`authStore.login()\` 中 \`res.data.token\` 应改为 \`res.data.data.token\`
2. **优化测试选择器**: Element Plus 表单建议使用 \`.el-form-item\` + label 定位，而非 placeholder
3. **统一 dialog 按钮点击**: 使用 \`{force: true}\` 参数处理 Element Plus Dialog 内的按钮点击
4. **补充基础数据**: 确保测试环境有足够的初始数据（初回利用日、備品等）
`;

fs.writeFileSync(path.join(REPORT_DIR, 'test-report.md'), report, 'utf-8');
console.log(`✅ 测试报告已生成: ${path.join(REPORT_DIR, 'test-report.md')}`);

// results.json
const jsonResult = {
  summary: { total: results.total, passed: results.passed, failed: results.failed, passRate: `${passRate}%`, screenshots: results.screenshots },
  cases: results.cases.map(c => ({
    row: c.row, module: c.module, name: c.name, priority: c.priority, status: c.status,
    passedSteps: c.passedSteps, totalSteps: c.steps
  }))
};
fs.writeFileSync(path.join(REPORT_DIR, 'results.json'), JSON.stringify(jsonResult, null, 2), 'utf-8');
console.log(`✅ 结果JSON已生成: ${path.join(REPORT_DIR, 'results.json')}`);
console.log(`✅ 截图: ${results.screenshots} 张 (./screenshots/)`);
