import request from './request'

export function getEmployees(params) { return request.get('/employees', { params }) }
export function getEmployee(id) { return request.get(`/employees/${id}`) }
export function createEmployee(data) { return request.post('/employees', data) }
export function updateEmployee(id, data) { return request.put(`/employees/${id}`, data) }
export function deleteEmployee(id) { return request.delete(`/employees/${id}`) }
export function searchEmployees(params) { return request.get('/employees/search', { params }) }
export function getDeletedEmployees(params) { return request.get('/employees/deleted', { params }) }
export function restoreEmployee(id) { return request.put(`/employees/${id}/restore`) }
