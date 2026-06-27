// Auto-install bcryptjs and update password
const { execSync } = require('child_process');
const path = require('path');
const fs = require('fs');

const targetDir = __dirname;
const pkgPath = path.join(targetDir, 'package.json');

// Ensure package.json exists
if (!fs.existsSync(pkgPath)) {
  fs.writeFileSync(pkgPath, '{"name":"tmp","private":true}');
}

try {
  console.log('Installing bcryptjs...');
  execSync(`npm install bcryptjs --prefix "${targetDir}"`, { stdio: 'pipe', timeout: 30000 });
  console.log('bcryptjs installed');
  
  const bcrypt = require('bcryptjs');
  const mysql = require('mysql2/promise');
  
  (async () => {
    const salt = bcrypt.genSaltSync(10);
    const hash = bcrypt.hashSync('123456', salt);
    console.log('Hash for 123456:', hash);
    
    const c = await mysql.createConnection({host:'localhost',port:3306,user:'root',password:'admin@123456',database:'dorm_db'});
    await c.execute('UPDATE sys_user SET password_hash=? WHERE username=?', [hash, 'admin']);
    const [r] = await c.execute('SELECT username FROM sys_user WHERE username=?', ['admin']);
    console.log('✅ Password updated for:', r[0]?.username);
    
    // Verify
    const ok = bcrypt.compareSync('123456', hash);
    console.log('✅ Verification:', ok ? 'PASS' : 'FAIL');
    await c.end();
  })();
} catch(e) {
  console.error('Error:', e.message);
}
