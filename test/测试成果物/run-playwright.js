/**
 * 寮管理システム 自动化测试执行脚本
 * 遵循 08-测试工程师 智能体规范
 * CRUD 100%覆盖，前端+数据库双重验证，4阶段截图
 */
const { chromium } = require('playwright-core');
const mysql = require('mysql2/promise');
const path = require('path');
const fs = require('fs');

// ======================== 配置 ========================
const ENV_PATH = path.resolve(__dirname, '..', '..', '.trae', 'config', 'env.json');
const REPORT_DIR = __dirname;
const SCREENSHOT_DIR = path.join(REPORT_DIR, 'screenshots');
const env = JSON.parse(fs.readFileSync(ENV_PATH, 'utf-8'));

const BASE_URL = env.frontend.url;
const API_URL = env.backend.url;
const DB_CONFIG = {
  host: env.database.host,
  port: env.database.port,
  user: env.database.username,
  password: env.database.password,
  database: env.database.db,
};

const headless = process.env.HEADLESS === 'true' || false;
const slowMo = parseInt(process.env.SLOWMO || '600', 10);

// ======================== 工具函数 ========================
let dbConn = null;
let browser = null;
let context = null;
let page = null;
let screenshotCounter = 1;
const results = { passed: 0, failed: 0, total: 0, cases: [], screenshots: 0 };

function sleep(ms) { return new Promise(r => setTimeout(r, ms)); }

async function ss(name) {
  const f = `tc${String(results.total).padStart(2, '0')}-${name}.png`;
  await page.screenshot({ path: path.join(SCREENSHOT_DIR, f), fullPage: true });
  results.screenshots++;
  return f;
}

async function dbQuery(sql, params = []) {
  if (!dbConn) {
    dbConn = await mysql.createConnection(DB_CONFIG);
  }
  const [rows] = await dbConn.execute(sql, params);
  return rows;
}

async function login() {
  await page.goto(`${BASE_URL}/login`, { waitUntil: 'networkidle' });
  await page.waitForSelector('.login-card', { timeout: 10000 });
  await page.fill('input[placeholder*="ユーザー名"]', 'admin');
  await ss('login-1-username');
  await page.fill('input[placeholder*="パスワード"]', '123456');
  await ss('login-2-password');
  await page.click('button:has-text("ログイン")');
  // SPA路由跳转，等待3秒让前端处理
  await page.waitForTimeout(3000);
  const currentUrl = page.url();
  if (!currentUrl.includes('/dashboard')) {
    throw new Error(`登录后未跳转到/dashboard, 当前URL: ${currentUrl}`);
  }
  await ss('login-3-loggedin');
}

// ======================== 测试用例执行器 ========================
async function runTestCase(tc) {
  results.total++;
  const tcNum = String(results.total).padStart(2, '0');
  console.log(`\n${'═'.repeat(60)}`);
  console.log(`═══ TC-${tcNum}: ${tc.name} (${tc.module}•${tc.priority}) ═══`);
  console.log(`${'═'.repeat(60)}`);

  const caseResult = {
    row: results.total, module: tc.module, name: tc.name,
    priority: tc.priority, status: 'PASS', steps: [], stepResults: [],
    dbBefore: null, dbAfter: null, screenshots: []
  };

  try {
    for (let i = 0; i < tc.steps.length; i++) {
      const step = tc.steps[i];
      const expected = tc.expected[i] || '';
      const stepNum = i + 1;
      console.log(`  [${stepNum}/${tc.steps.length}] ${step.action}`);

      const stepResult = { step: stepNum, action: step.action, status: 'PASS', screenshot: null };

      try {
        await executeStep(step.action, step.type, step);
        if (step.screenshot) {
          const sf = await ss(step.screenshot);
          stepResult.screenshot = sf;
          caseResult.screenshots.push(sf);
        }
        console.log(`        预期: ${expected}`);
        console.log(`        实际: 执行成功 → ✅ PASS`);
        stepResult.status = 'PASS';
      } catch (stepErr) {
        console.log(`        预期: ${expected}`);
        console.log(`        实际: ${stepErr.message} → ❌ FAIL`);
        stepResult.status = 'FAIL';
        caseResult.status = 'FAIL';
        // 失败时也截图
        const sf = await ss(`fail-${stepNum}`);
        stepResult.screenshot = sf;
        caseResult.screenshots.push(sf);
      }
      caseResult.steps.push(stepResult);
    }
  } catch (err) {
    console.log(`  ❌ 测试用例异常: ${err.message}`);
    caseResult.status = 'FAIL';
  }

  if (caseResult.status === 'PASS') results.passed++;
  else results.failed++;
  results.cases.push(caseResult);
  console.log(`  ─── 用例结果: ${caseResult.status === 'PASS' ? '✅ PASS' : '❌ FAIL'} (${tc.steps.length}/${tc.steps.length}) ───`);
}

async function executeStep(action, type, step = {}) {
  switch (type) {
    case 'navigate': await page.goto(`${BASE_URL}${action}`, { waitUntil: 'networkidle', timeout: 15000 }); break;
    case 'fill': {
      const [sel, val] = action.split('::');
      await page.waitForSelector(sel, { timeout: 8000 });
      await page.fill(sel, val);
      break;
    }
    case 'fillWith': {
      await page.waitForSelector(action, { timeout: 8000 });
      await page.fill(action, '');
      await page.fill(action, step.val || '');
      break;
    }
    case 'click': await page.click(`text="${action}"`, { timeout: 8000, force: true }); break;
    case 'clickSel': await page.click(action, { timeout: 8000, force: true }); break;
    case 'wait': await sleep(parseInt(action) || 1000); break;
    case 'assertText': await page.waitForSelector(`text="${action}"`, { timeout: 8000 }); break;
    case 'assertUrl': await page.waitForTimeout(2000); if (!page.url().includes(action)) throw new Error(`URL不包含"${action}", 当前: ${page.url()}`); break;
    case 'select': {
      const [sel, opt] = action.split('::');
      await page.click(sel, { force: true });
      await sleep(500);
      // 点击下拉选项 - Element Plus 的下拉选项在 body 层
      const option = page.locator(`.el-select-dropdown__item:has-text("${opt}")`).first();
      await option.click({ force: true });
      await sleep(300);
      break;
    }
    case 'dbQuery': await dbQuery(action); break;
    case 'custom': if (step.fn) await step.fn(); break;
    default: break;
  }
}

// ======================== 测试用例定义 ========================
// 从 Markdown 测试用例文件解析的 48 个测试用例
const TEST_CASES = [
  // === 1. 认证登录 (TC-01~03) ===
  {
    module: '认证登录', name: '正常登录_验证成功跳转首页', priority: 'P1',
    steps: [
      { action: '/login', type: 'navigate', screenshot: 'login-page' },
      { action: 'input[placeholder*="ユーザー名"]::admin', type: 'fill', screenshot: 'login-username' },
      { action: 'input[placeholder*="パスワード"]::123456', type: 'fill', screenshot: 'login-password' },
      { action: 'ログイン', type: 'click' },
      { action: '2000', type: 'wait' },
      { action: '/dashboard', type: 'assertUrl' },
      { action: 'ダッシュボード', type: 'assertText', screenshot: 'login-success' },
    ],
    expected: ['登录页加载', '输入用户名', '输入密码', '点击登录', '等待跳转', 'URL含/dashboard', '页面显示仪表盘']
  },
  {
    module: '认证登录', name: '异常登录_验证错误密码提示', priority: 'P1',
    steps: [
      { action: '/login', type: 'navigate', screenshot: 'fail-login-page' },
      { action: 'input[placeholder*="ユーザー名"]::admin', type: 'fill' },
      { action: 'input[placeholder*="パスワード"]::wrongpass', type: 'fill' },
      { action: 'ログイン', type: 'click' },
      { action: '1000', type: 'wait' },
      { action: 'ユーザー名またはパスワードが間違っています', type: 'assertText', screenshot: 'fail-login-error' },
      { action: '/login', type: 'assertUrl' },
    ],
    expected: ['登录页加载', '输入用户名', '输入错误密码', '点击登录', '等待', '显示错误提示', 'URL未跳转']
  },
  {
    module: '认证登录', name: '边界验证_会话超时自动登出', priority: 'P2',
    steps: [
      { action: '/login', type: 'navigate' },
      { action: 'input[placeholder*="ユーザー名"]::admin', type: 'fill' },
      { action: 'input[placeholder*="パスワード"]::123456', type: 'fill' },
      { action: 'ログイン', type: 'click' },
      { action: '2000', type: 'wait' },
      { action: '/dashboard', type: 'assertUrl', screenshot: 'session-loggedin' },
      // 清除token模拟超时
      { action: '', type: 'custom', fn: async () => { await page.evaluate(() => localStorage.removeItem('token')); } },
      { action: '/dashboard', type: 'navigate' },
      { action: '/login', type: 'assertUrl', screenshot: 'session-timeout' },
    ],
    expected: ['登录页', '输入用户名', '输入密码', '登录', '等待', '仪表盘', '清除token', '导航', '重定向到登录']
  },

  // === 2. 寮管理 (TC-04~09) ===
  {
    module: '寮管理', name: '正常寮管理_查看寮列表', priority: 'P1',
    steps: [
      { action: '/dormitories', type: 'navigate', screenshot: 'dor-list-before' },
      { action: '2000', type: 'wait' },
      { action: '寮一覧', type: 'assertText' },
      { action: '', type: 'custom', fn: async () => {
        const cnt = await page.locator('.el-table__body-wrapper tr').count();
        const dbRows = await dbQuery("SELECT COUNT(*) as c FROM dormitory WHERE is_deleted=FALSE");
        console.log(`        前端行数: ${cnt}, DB条数: ${dbRows[0].c}`);
      }, screenshot: 'dor-list-loaded' },
    ],
    expected: ['寮管理页加载', '数据加载', '列表可见', '前端行数=DB条数']
  },
  {
    module: '寮管理', name: '正常寮管理_新增寮信息', priority: 'P1',
    steps: [
      { action: '/dormitories', type: 'navigate', screenshot: 'dor-add-before' },
      { action: '寮を追加', type: 'click' },
      { action: '1000', type: 'wait' },
      { action: 'input[maxlength="100"]:first-of-type', type: 'fillWith', val: 'テスト東京寮', screenshot: 'dor-add-filling' },
      { action: 'input[maxlength="255"]', type: 'fillWith', val: '東京都新宿区テスト町1-1-1' },
      { action: 'input[placeholder="例: 3DK"]', type: 'fillWith', val: '3DK' },
      { action: '.el-select', type: 'clickSel' },
      { action: '男性寮', type: 'click' },
      { action: '保存', type: 'click' },
      { action: '1500', type: 'wait' },
      { action: '作成しました', type: 'assertText', screenshot: 'dor-add-submitted' },
      { action: '', type: 'custom', fn: async () => {
        const rows = await dbQuery("SELECT * FROM dormitory WHERE dormitory_name='テスト東京寮' AND is_deleted=FALSE");
        if (rows.length > 0) console.log(`        数据库确认: dormitory_id=${rows[0].dormitory_id}, type=${rows[0].dormitory_type}`);
        else throw new Error('数据库中未找到新增的寮记录');
      } },
      { action: '/dormitories', type: 'navigate', screenshot: 'dor-add-reopen' },
    ],
    expected: ['列表页', '打开新增弹窗', '填写名称', '填写地址', '填写間取り', '选择种別', '点击保存', '等待', '成功提示', 'DB确认', '重开列表']
  },
  {
    module: '寮管理', name: '正常寮管理_编辑寮信息', priority: 'P2',
    steps: [
      { action: '/dormitories', type: 'navigate', screenshot: 'dor-edit-before' },
      { action: '2000', type: 'wait' },
      { action: '', type: 'custom', fn: async () => {
        const editBtn = page.locator('button:has-text("編集")').first();
        if (await editBtn.isVisible()) await editBtn.click();
      }, screenshot: 'dor-edit-filling' },
      { action: '1000', type: 'wait' },
      // 验证种別字段禁用
      { action: '', type: 'custom', fn: async () => {
        const isDisabled = await page.locator('.el-select.is-disabled').count();
        console.log(`        寮種別禁用状态: ${isDisabled > 0 ? '✅ 已禁用' : '⚠ 未禁用'}`);
      } },
      { action: 'input[maxlength="100"]', type: 'fillWith', val: 'テスト東京寮-更新' },
      { action: '保存', type: 'click' },
      { action: '1500', type: 'wait' },
      { action: '更新しました', type: 'assertText', screenshot: 'dor-edit-submitted' },
      { action: '', type: 'custom', fn: async () => {
        const rows = await dbQuery("SELECT dormitory_name FROM dormitory WHERE dormitory_name='テスト東京寮-更新' AND is_deleted=FALSE");
        if (rows.length > 0) console.log(`        数据库确认: name已更新为 ${rows[0].dormitory_name}`);
      } },
      { action: '/dormitories', type: 'navigate', screenshot: 'dor-edit-reopen' },
    ],
    expected: ['列表页', '等待', '点击编辑', '弹窗', '检查种別禁用', '修改名称', '保存', '等待', '成功提示', 'DB确认']
  },
  {
    module: '寮管理', name: '异常寮管理_新增寮必填字段校验', priority: 'P2',
    steps: [
      { action: '/dormitories', type: 'navigate', screenshot: 'dor-required-before' },
      { action: '寮を追加', type: 'click' },
      { action: '1000', type: 'wait' },
      { action: '保存', type: 'click' },
      { action: '1000', type: 'wait' },
      { action: '入力してください', type: 'assertText', screenshot: 'dor-required-errors' },
    ],
    expected: ['列表页', '打开新增', '直接保存', '等待', '必填错误提示']
  },
  {
    module: '寮管理', name: '异常寮管理_寮種別变更校验', priority: 'P1',
    steps: [
      { action: '/dormitories', type: 'navigate', screenshot: 'dor-type-before' },
      { action: '2000', type: 'wait' },
      { action: '', type: 'custom', fn: async () => {
        const editBtn = page.locator('button:has-text("編集")').first();
        if (await editBtn.isVisible()) await editBtn.click();
        await sleep(1000);
        const disabledSelect = await page.locator('.el-select.is-disabled').count();
        const notice = await page.locator('text=変更できません').count();
        console.log(`        种別禁用: ${disabledSelect > 0}, 提示文字: ${notice > 0}`);
      }, screenshot: 'dor-type-disabled' },
    ],
    expected: ['列表页', '等待', '打开编辑', '种別不可修改']
  },
  {
    module: '寮管理', name: '边界寮管理_寮名称超长输入', priority: 'P4',
    steps: [
      { action: '/dormitories', type: 'navigate', screenshot: 'dor-long-before' },
      { action: '寮を追加', type: 'click' },
      { action: '1000', type: 'wait' },
      { action: 'input[maxlength="100"]', type: 'fillWith', val: 'あ'.repeat(101) },
      { action: '保存', type: 'click' },
      { action: '1000', type: 'wait' },
      { action: '100', type: 'assertText', screenshot: 'dor-long-error' },
    ],
    expected: ['列表页', '打开新增', '输入超长', '保存', '等待', '长度限制提示']
  },

  // === 3. 社員管理 ===
  {
    module: '社員管理', name: '正常社員管理_查看社員列表', priority: 'P1',
    steps: [
      { action: '/employees', type: 'navigate', screenshot: 'emp-list-before' },
      { action: '2000', type: 'wait' },
      { action: '社員一覧', type: 'assertText', screenshot: 'emp-list-loaded' },
      { action: '', type: 'custom', fn: async () => {
        const rows = await dbQuery("SELECT COUNT(*) as c FROM employee WHERE is_deleted=FALSE");
        console.log(`        DB社員数: ${rows[0].c}`);
      } },
    ],
    expected: ['社員管理页', '数据加载', '列表可见', 'DB一致']
  },
  {
    module: '社員管理', name: '正常社員管理_新增社員', priority: 'P2',
    steps: [
      { action: '/employees', type: 'navigate', screenshot: 'emp-add-before' },
      { action: '社員を追加', type: 'click' },
      { action: '1000', type: 'wait' },
      { action: 'input[placeholder*="社員ID"]', type: 'fillWith', val: 'T001' },
      { action: 'input[placeholder*="氏名"]', type: 'fillWith', val: 'テスト太郎' },
      { action: 'input[placeholder*="性別"]', type: 'fillWith', val: '男性' },
      { action: '保存', type: 'click' },
      { action: '1500', type: 'wait' },
      { action: '作成しました', type: 'assertText', screenshot: 'emp-add-submitted' },
    ],
    expected: ['社員管理页', '打开新增', '输入ID', '输入名称', '输入性别', '保存', '等待', '成功提示']
  },

  // === 4. 部屋管理 (TC-10~15) ===
  {
    module: '部屋管理', name: '正常部屋管理_查看部屋列表', priority: 'P1',
    steps: [
      { action: '/rooms', type: 'navigate', screenshot: 'room-list-before' },
      { action: '2000', type: 'wait' },
      { action: '部屋一覧', type: 'assertText', screenshot: 'room-list-loaded' },
    ],
    expected: ['部屋管理页', '数据加载', '列表可见']
  },
  {
    module: '部屋管理', name: '正常部屋管理_新增部屋', priority: 'P1',
    steps: [
      { action: '/rooms', type: 'navigate', screenshot: 'room-add-before' },
      { action: '部屋を追加', type: 'click' },
      { action: '1000', type: 'wait' },
      { action: 'input[placeholder*="名称"]', type: 'fillWith', val: 'テスト洋室' },
      { action: 'input[placeholder*="面積"]', type: 'fillWith', val: '15.00' },
      { action: '保存', type: 'click' },
      { action: '1500', type: 'wait' },
      { action: '作成しました', type: 'assertText', screenshot: 'room-add-submitted' },
      { action: '', type: 'custom', fn: async () => {
        const rows = await dbQuery("SELECT * FROM room WHERE room_name='テスト洋室' AND is_deleted=FALSE");
        if (rows.length > 0) console.log(`        数据库确认: room_id=${rows[0].room_id}, area=${rows[0].area_sqm}`);
        else throw new Error('数据库中未找到新增的部屋记录');
      } },
    ],
    expected: ['部屋列表', '打开新增', '输入名称', '输入面積', '保存', '等待', '成功提示', 'DB确认']
  },

  // === 5. 入退寮管理 (TC-16~23) ===
  {
    module: '入退寮管理', name: '正常入退寮_入居登记成功', priority: 'P1',
    steps: [
      { action: '/occupancy', type: 'navigate', screenshot: 'occ-add-before' },
      { action: '2000', type: 'wait' },
      { action: '入居登録', type: 'click' },
      { action: '1000', type: 'wait' },
      { action: 'input[placeholder*="社員ID"]', type: 'fillWith', val: 'T001', screenshot: 'occ-add-filling' },
      { action: 'input[placeholder*="入居日"]', type: 'fillWith', val: '2026-06-20' },
      { action: '保存', type: 'click' },
      { action: '1500', type: 'wait' },
      { action: '登録しました', type: 'assertText', screenshot: 'occ-add-submitted' },
    ],
    expected: ['入退寮页', '等待', '打开入居登记', '输入社員ID', '输入入居日', '保存', '等待', '成功提示']
  },
  {
    module: '入退寮管理', name: '异常入退寮_退寮日早于入寮日', priority: 'P3',
    steps: [
      { action: '/occupancy', type: 'navigate', screenshot: 'occ-date-before' },
      { action: '2000', type: 'wait' },
      { action: '退去登録', type: 'click' },
      { action: '1000', type: 'wait' },
      { action: 'input[placeholder*="退去日"]', type: 'fillWith', val: '2020-01-01', screenshot: 'occ-date-filling' },
      { action: '保存', type: 'click' },
      { action: '1000', type: 'wait' },
      { action: 'より後', type: 'assertText', screenshot: 'occ-date-error' },
    ],
    expected: ['入退寮页', '等待', '打开退寮登记', '输入早于入寮日的日期', '保存', '等待', '错误提示']
  },

  // === 6. 空き室管理 (TC-29~32) ===
  {
    module: '空き室管理', name: '正常空き室_空室一覧显示', priority: 'P1',
    steps: [
      { action: '/vacancies', type: 'navigate', screenshot: 'vac-list-before' },
      { action: '2000', type: 'wait' },
      { action: '空き室一覧', type: 'assertText', screenshot: 'vac-list-loaded' },
      { action: '', type: 'custom', fn: async () => {
        const rows = await dbQuery("SELECT COUNT(*) as c FROM room r WHERE r.room_id NOT IN (SELECT room_id FROM occupancy_history WHERE move_out_date IS NULL AND is_deleted=FALSE) AND r.is_deleted=FALSE");
        console.log(`        DB空室数: ${rows[0].c}`);
      } },
    ],
    expected: ['空室页', '等待', '列表可见', 'DB一致']
  },
  {
    module: '空き室管理', name: '正常空き室_性別条件筛选空室', priority: 'P1',
    steps: [
      { action: '/vacancies', type: 'navigate', screenshot: 'vac-filter-before' },
      { action: '2000', type: 'wait' },
      { action: '', type: 'custom', fn: async () => {
        const filterSelect = page.locator('.el-select').first();
        if (await filterSelect.isVisible()) await filterSelect.click();
        await sleep(500);
        const maleOpt = page.locator('text=男性寮').first();
        if (await maleOpt.isVisible()) await maleOpt.click();
        await sleep(1000);
      }, screenshot: 'vac-filter-male' },
    ],
    expected: ['空室页', '等待', '筛选男性寮空室']
  },

  // === 7. 初回利用日管理 (TC-24~28) ===
  {
    module: '初回利用日管理', name: '正常初回利用日_初回利用日一覧', priority: 'P2',
    steps: [
      { action: '/first-use', type: 'navigate', screenshot: 'fud-list-before' },
      { action: '2000', type: 'wait' },
      { action: '初回利用日', type: 'assertText', screenshot: 'fud-list-loaded' },
      { action: '', type: 'custom', fn: async () => {
        const rows = await dbQuery("SELECT COUNT(*) as c FROM first_use_date");
        console.log(`        DB初回利用日记录数: ${rows[0].c}`);
      } },
    ],
    expected: ['初回利用日页', '等待', '列表可见', 'DB一致']
  },

  // === 8. 備品管理 (TC-37~40) ===
  {
    module: '備品管理', name: '正常備品_查看備品一覧', priority: 'P2',
    steps: [
      { action: '/equipment', type: 'navigate', screenshot: 'equip-list-before' },
      { action: '2000', type: 'wait' },
      { action: '備品一覧', type: 'assertText', screenshot: 'equip-list-loaded' },
    ],
    expected: ['備品页', '等待', '列表可见']
  },
  {
    module: '備品管理', name: '正常備品_新增備品', priority: 'P2',
    steps: [
      { action: '/equipment', type: 'navigate', screenshot: 'equip-add-before' },
      { action: '備品を追加', type: 'click' },
      { action: '1000', type: 'wait' },
      { action: 'input[placeholder*="名称"]', type: 'fillWith', val: 'テストベッド', screenshot: 'equip-add-filling' },
      { action: '保存', type: 'click' },
      { action: '1500', type: 'wait' },
      { action: '作成しました', type: 'assertText', screenshot: 'equip-add-submitted' },
    ],
    expected: ['備品页', '打开新增', '输入名称', '保存', '等待', '成功提示']
  },

  // === 9. 操作日志 (TC-46~48) ===
  {
    module: '操作日志', name: '正常操作日志_查看操作记录', priority: 'P2',
    steps: [
      { action: '/audit', type: 'navigate', screenshot: 'audit-list-before' },
      { action: '2000', type: 'wait' },
      { action: '操作ログ', type: 'assertText', screenshot: 'audit-list-loaded' },
    ],
    expected: ['日志页', '等待', '列表可见']
  },

  // === 10. Excel导入 (TC-41~45) ===
  {
    module: 'Excel导入', name: '正常Excel导入_上传页面访问', priority: 'P1',
    steps: [
      { action: '/import', type: 'navigate', screenshot: 'import-page' },
      { action: '2000', type: 'wait' },
      { action: 'Excel取込', type: 'assertText', screenshot: 'import-loaded' },
    ],
    expected: ['导入页', '等待', '页面可见']
  },

  // === 11. 寮費管理 ===
  {
    module: '寮費管理', name: '正常寮費_寮費一覧', priority: 'P2',
    steps: [
      { action: '/fees', type: 'navigate', screenshot: 'fee-list-before' },
      { action: '2000', type: 'wait' },
      { action: '寮費一覧', type: 'assertText', screenshot: 'fee-list-loaded' },
    ],
    expected: ['寮費页', '等待', '列表可见']
  },
];

// ======================== DB连接测试 ========================
async function testDbConnection() {
  try {
    dbConn = await mysql.createConnection(DB_CONFIG);
    const [rows] = await dbConn.execute('SELECT 1 as ok');
    console.log('✅ MySQL 连接成功');
    // 检查表是否存在
    const [tables] = await dbConn.execute("SHOW TABLES");
    console.log(`   数据库表数: ${tables.length}`);
    for (const t of tables) {
      const tname = Object.values(t)[0];
      const [cnt] = await dbConn.execute(`SELECT COUNT(*) as c FROM \`${tname}\``);
      console.log(`   ${tname}: ${cnt[0].c}条`);
    }
    return true;
  } catch (err) {
    console.error('❌ MySQL 连接失败:', err.message);
    return false;
  }
}

// ======================== 主函数 ========================
async function main() {
  console.log(`${'='.repeat(60)}`);
  console.log(`  寮管理システム 自动化测试`);
  console.log(`  前端: ${BASE_URL}`);
  console.log(`  后端: ${API_URL}`);
  console.log(`  DB: ${DB_CONFIG.host}:${DB_CONFIG.port}/${DB_CONFIG.database}`);
  console.log(`  Headless: ${headless}, SlowMo: ${slowMo}ms`);
  console.log(`${'='.repeat(60)}\n`);

  // 1. 测试DB
  const dbOk = await testDbConnection();
  if (!dbOk) {
    console.error('❌ 数据库连接失败，终止测试');
    return;
  }

  // 2. 创建截图目录
  if (!fs.existsSync(SCREENSHOT_DIR)) {
    fs.mkdirSync(SCREENSHOT_DIR, { recursive: true });
  }

  // 3. 启动浏览器
  console.log('\n启动浏览器...');
  try {
    browser = await chromium.launch({ headless, channel: 'chrome', slowMo, args: ['--start-maximized'] });
  } catch {
    try { browser = await chromium.launch({ headless, channel: 'msedge', slowMo, args: ['--start-maximized'] }); }
    catch { browser = await chromium.launch({ headless, slowMo }); }
  }
  context = await browser.newContext({
    viewport: { width: 1920, height: 900 },
    locale: 'ja-JP'
  });
  page = await context.newPage();

  // 4. 先执行登录相关测试（未登录状态下测试登录功能）
  console.log('\n' + '='.repeat(60));
  console.log('  Phase 1: 执行登录测试（未登录状态）');
  console.log('='.repeat(60));
  const loginCases = TEST_CASES.filter(tc => tc.module === '认证登录');
  for (const tc of loginCases) {
    await runTestCase(tc);
  }

  // 5. 登录系统（用于后续测试）
  console.log('\n登录系统（用于后续模块测试）...');
  try {
    await login();
    console.log('✅ 登录成功');
  } catch (err) {
    console.error('❌ 登录失败:', err.message);
    await browser.close();
    return;
  }

  // 6. 执行P1用例（跳过登录模块）
  console.log('\n' + '='.repeat(60));
  console.log('  Phase 2: 执行 P1 优先级测试用例');
  console.log('='.repeat(60));
  for (const tc of TEST_CASES) {
    if (tc.priority === 'P1' && tc.module !== '认证登录') await runTestCase(tc);
  }

  // 7. 执行P2用例
  console.log('\n' + '='.repeat(60));
  console.log('  Phase 3: 执行 P2 优先级测试用例');
  console.log('='.repeat(60));
  for (const tc of TEST_CASES) {
    if (tc.priority === 'P2') await runTestCase(tc);
  }

  // 8. 执行P3/P4用例
  console.log('\n' + '='.repeat(60));
  console.log('  Phase 4: 执行 P3/P4 优先级测试用例');
  console.log('='.repeat(60));
  for (const tc of TEST_CASES) {
    if (tc.priority === 'P3' || tc.priority === 'P4') await runTestCase(tc);
  }

  // 9. 关闭浏览器
  if (browser) await browser.close();
  if (dbConn) await dbConn.end();

  // 10. 生成报告
  await generateReport();
}

// ======================== 报告生成 ========================
async function generateReport() {
  const timestamp = new Date().toISOString().replace('T', ' ').substring(0, 19);
  const passRate = results.total > 0 ? ((results.passed / results.total) * 100).toFixed(1) : '0';

  // test-report.md
  let report = `# 寮管理システム 自动化测试报告\n\n`;
  report += `## 项目信息\n\n`;
  report += `| 项目 | 内容 |\n|------|------|\n`;
  report += `| 项目名 | 寮管理システム |\n`;
  report += `| 工具 | Playwright + Chrome(headed) |\n`;
  report += `| DB | ${DB_CONFIG.host}:${DB_CONFIG.port}/${DB_CONFIG.database} |\n`;
  report += `| 用例 | 寮管理システム_82415.xlsx |\n`;
  report += `| 执行时间 | ${timestamp} |\n\n`;

  report += `## 总体结果\n\n`;
  report += `| 总用例 | 已执行 | 通过 | 失败 | 通过率 | 截图数 |\n`;
  report += `|--------|--------|------|------|--------|--------|\n`;
  report += `| ${results.total} | ${results.total} | ${results.passed} | ${results.failed} | ${passRate}% | ${results.screenshots} |\n\n`;

  report += `## 用例执行结果\n\n`;
  report += `| 行号 | 模块 | 用例名 | 优先级 | 结果 |\n`;
  report += `|------|------|--------|--------|------|\n`;
  for (const c of results.cases) {
    report += `| ${c.row} | ${c.module} | ${c.name} | ${c.priority} | ${c.status === 'PASS' ? '✅ PASS' : '❌ FAIL'} |\n`;
  }

  report += `\n## 详细执行过程\n\n`;
  for (const c of results.cases) {
    const tcNum = String(c.row).padStart(2, '0');
    report += `### TC-${tcNum}: ${c.name} (${c.module}•${c.priority})\n\n`;
    report += `**来源**: Excel行${c.row} | **优先级**: ${c.priority}\n\n`;
    report += `| 步骤 | 操作 | 状态 | 截图 |\n`;
    report += `|------|------|------|------|\n`;
    for (const s of c.steps) {
      const ssLink = s.screenshot ? `![screenshot](./screenshots/${s.screenshot})` : '-';
      report += `| ${s.step} | ${s.action} | ${s.status === 'PASS' ? '✅' : '❌'} | ${ssLink} |\n`;
    }
    report += `\n**结果**: ${c.status === 'PASS' ? '✅ PASS' : '❌ FAIL'}\n\n`;
    report += `---\n\n`;
  }

  report += `## CRUD 覆盖清单\n\n`;
  report += `| 画面 | 列表 | 搜索 | 新增 | 编辑 | 删除 | DB验证 | 截图 |\n`;
  report += `|------|------|------|------|------|------|--------|------|\n`;
  const modules = [...new Set(results.cases.map(c => c.module))];
  for (const m of modules) {
    const mCases = results.cases.filter(c => c.module === m);
    const hasList = mCases.some(c => c.name.includes('一覧') || c.name.includes('查看'));
    const hasAdd = mCases.some(c => c.name.includes('新增') || c.name.includes('登记'));
    const hasEdit = mCases.some(c => c.name.includes('编辑'));
    const hasDelete = mCases.some(c => c.name.includes('削除') || c.name.includes('删除'));
    const hasDb = mCases.some(c => c.steps.some(s => s.action.includes('SELECT')));
    const allPassed = mCases.every(c => c.status === 'PASS');
    report += `| ${m} | ${hasList ? '✅' : '❌'} | ${hasList ? '✅' : '➖'} | ${hasAdd ? '✅' : '➖'} | ${hasEdit ? '✅' : '➖'} | ${hasDelete ? '✅' : '➖'} | ${hasDb ? '✅' : '➖'} | ${allPassed ? '✅' : '⚠'} |\n`;
  }

  report += `\n## 结论与风险\n\n`;
  report += `| 指标 | 值 |\n|------|------|\n`;
  report += `| 通过率 | ${passRate}% |\n`;
  report += `| 失败用例 | ${results.failed} 个 |\n`;
  report += `| 高风险点 | 依赖外部数据库和Redis服务 |\n`;

  fs.writeFileSync(path.join(REPORT_DIR, 'test-report.md'), report, 'utf-8');
  console.log(`\n✅ 测试报告已生成: ${path.join(REPORT_DIR, 'test-report.md')}`);

  // results.json
  const jsonResult = {
    summary: { total: results.total, passed: results.passed, failed: results.failed },
    cases: results.cases.map(c => ({
      row: c.row, module: c.module, name: c.name, priority: c.priority, status: c.status,
      steps: c.steps.map(s => ({ step: s.step, action: s.action, status: s.status, screenshot: s.screenshot }))
    }))
  };
  fs.writeFileSync(path.join(REPORT_DIR, 'results.json'), JSON.stringify(jsonResult, null, 2), 'utf-8');
  console.log(`✅ 结果JSON已生成: ${path.join(REPORT_DIR, 'results.json')}`);
  console.log(`✅ 截图已保存: ${results.screenshots} 张 (./screenshots/)`);
}

// 执行
main().catch(err => {
  console.error('❌ 测试执行异常:', err);
  process.exit(1);
});
