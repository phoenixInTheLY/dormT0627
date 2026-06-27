const { chromium } = require('playwright-core');
const path = require('path');
const fs = require('fs');

// 读取项目配置
const envPath = path.resolve(__dirname, '..', 'config', 'env.json');
const env = JSON.parse(fs.readFileSync(envPath, 'utf-8'));

const headless = process.env.HEADLESS === 'true' || false;
const slowMo = parseInt(process.env.SLOWMO || '300', 10);
const baseUrl = process.env.BASE_URL || env.frontend.url;
const apiUrl = process.env.API_URL || env.backend.url;

const screenshotDir = path.resolve(__dirname, 'screenshots');
if (!fs.existsSync(screenshotDir)) {
  fs.mkdirSync(screenshotDir, { recursive: true });
}

async function sleep(ms) {
  return new Promise(resolve => setTimeout(resolve, ms));
}

async function takeScreenshot(page, name) {
  const filePath = path.join(screenshotDir, `${name}.png`);
  await page.screenshot({ path: filePath, fullPage: true });
  console.log(`  📸 Screenshot saved: ${name}.png`);
  return filePath;
}

async function run() {
  console.log('=== Playwright 自动化测试 ===');
  console.log(`  前端: ${baseUrl}`);
  console.log(`  后端: ${apiUrl}`);
  console.log(`  Headless: ${headless}, SlowMo: ${slowMo}ms`);
  console.log('');

  let browser;
  try {
    // 优先系统 Chrome，失败回退 Edge 或 Chromium
    try {
      browser = await chromium.launch({ headless, channel: 'chrome', slowMo });
      console.log('✓ 使用系统 Chrome');
    } catch {
      try {
        browser = await chromium.launch({ headless, channel: 'msedge', slowMo });
        console.log('✓ 使用系统 Edge');
      } catch {
        browser = await chromium.launch({ headless, slowMo });
        console.log('✓ 使用内置 Chromium');
      }
    }

    const context = await browser.newContext({
      viewport: { width: 1920, height: 1080 },
      locale: 'zh-CN'
    });
    const page = await context.newPage();

    // ========== 在此添加测试用例 ==========

    // 示例：打开前端首页
    console.log('\n[Test] 打开前端页面...');
    await page.goto(baseUrl, { waitUntil: 'networkidle', timeout: 30000 });
    console.log(`  ✓ 页面加载完成: ${await page.title()}`);
    await takeScreenshot(page, '01-homepage');

    // 示例：调用后端 API
    console.log('\n[Test] 验证后端 API...');
    const response = await page.request.get(`${apiUrl}/`);
    console.log(`  ✓ API 响应状态: ${response.status()}`);

    // ========== 测试用例结束 ==========

    console.log('\n=== 所有测试完成 ===');
  } catch (err) {
    console.error('\n✗ 测试失败:', err.message);
    process.exit(1);
  } finally {
    if (browser) await browser.close();
  }
}

run();
