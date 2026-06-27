import request from './request'

export function getFees(params) { return request.get('/fees', { params }) }
export function getFee(id) { return request.get(`/fees/${id}`) }
export function generateFees(data) { return request.post('/fees/generate', data) }
export function confirmFee(id) { return request.put(`/fees/${id}/confirm`) }
export function unconfirmFee(id) { return request.put(`/fees/${id}/unconfirm`) }
export function getEmployeeFeeHistory(employeeId) { return request.get(`/fees/employee/${employeeId}`) }
export function exportFees(params) { return request.get('/fees/export', { params, responseType: 'blob' }) }
