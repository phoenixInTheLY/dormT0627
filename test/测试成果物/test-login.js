// Test login API with admin/123456
const http = require('http');
const data = JSON.stringify({username:'admin', password:'123456'});
const req = http.request({
  hostname: 'localhost', port: 8080,
  path: '/api/auth/login', method: 'POST',
  headers: {'Content-Type':'application/json', 'Content-Length': Buffer.byteLength(data)}
}, res => {
  let body = '';
  res.on('data', c => body += c);
  res.on('end', () => {
    require('fs').writeFileSync(__dirname+'/login-result.json', body, 'utf8');
    console.log('Status:', res.statusCode);
    console.log('Body:', body.substring(0,500));
  });
});
req.write(data);
req.end();
