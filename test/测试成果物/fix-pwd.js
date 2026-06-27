const mysql = require('mysql2/promise');
const bcrypt = require('bcryptjs');
(async () => {
  const c = await mysql.createConnection({host:'localhost',port:3306,user:'root',password:'admin@123456',database:'dorm_db'});
  const salt = bcrypt.genSaltSync(10);
  const hash = bcrypt.hashSync('123456', salt);
  await c.execute('UPDATE sys_user SET password_hash=? WHERE username=?', [hash, 'admin']);
  const [r] = await c.execute('SELECT username,password_hash FROM sys_user WHERE username=?', ['admin']);
  console.log('Updated:', r[0].username); console.log('Hash:', r[0].password_hash);
  const ok = bcrypt.compareSync('123456', r[0].password_hash);
  console.log('Verify:', ok ? 'OK' : 'FAIL');
  await c.end();
})();
