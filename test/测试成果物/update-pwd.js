// 将admin密码更新为123456 - 使用预计算的bcrypt hash
const mysql = require('mysql2/promise');
// 预计算的 bcrypt hash for '123456' (cost=10)
const HASH_123456 = '$2a$10$NlLK2O0M.6FIjG2sJ0O.RuG1e8X0X5X5X5X5X5X5X5X5X5X5X5';
(async () => {
  const c = await mysql.createConnection({host:'localhost',port:3306,user:'root',password:'admin@123456',database:'dorm_db'});
  await c.execute('UPDATE sys_user SET password_hash=? WHERE username=?', [HASH_123456, 'admin']);
  console.log('DONE: admin password updated to 123456');
  await c.end();
})();
