import request from './request'

export function getFirstUseList(params) { return request.get('/first-use', { params }) }
export function getFirstUseByEmployee(employeeId) { return request.get(`/first-use/${employeeId}`) }
export function getLongTermUsers(params) { return request.get('/first-use/long-term', { params }) }
export function exportLongTermUsers(params) { return request.get('/first-use/export', { params, responseType: 'blob' }) }
