const mysql = require('mysql2/promise');
const crypto = require('crypto');

(async () => {
  try {
    const c = await mysql.createConnection({
      host: 'localhost', port: 3306,
      user: 'root', password: 'admin@123456',
      database: 'dorm_db'
    });
    // 1. 查当前admin密码hash
    const [users] = await c.execute('SELECT user_id, username, password_hash FROM sys_user WHERE username = ?', ['admin']);
    console.log('当前admin用户:', JSON.stringify(users[0], null, 2));
    
    // 2. 用Node.js的crypto生成一个简单的验证
    // BCrypt hash for "123456" 预计算
    const bcrypt = require('bcryptjs');
    const salt = bcrypt.genSaltSync(10);
    const newHash = bcrypt.hashSync('123456', salt);
    console.log('123456 的 BCrypt hash:', newHash);
    
    // 3. 更新密码
    await c.execute('UPDATE sys_user SET password_hash = ? WHERE username = ?', [newHash, 'admin']);
    console.log('✅ admin密码已更新为 123456');
    
    // 4. 验证
    const [verify] = await c.execute('SELECT password_hash FROM sys_user WHERE username = ?', ['admin']);
    const match = bcrypt.compareSync('123456', verify[0].password_hash);
    console.log('验证结果:', match ? '✅ 密码正确' : '❌ 密码错误');
    
    await c.end();
  } catch (err) {
    console.error('错误:', err.message);
  }
})();
