import request from './request'

export function getDormitories(params) { return request.get('/dormitories', { params }) }
export function getDormitory(id) { return request.get(`/dormitories/${id}`) }
export function createDormitory(data) { return request.post('/dormitories', data) }
export function updateDormitory(id, data) { return request.put(`/dormitories/${id}`, data) }
export function deleteDormitory(id) { return request.delete(`/dormitories/${id}`) }
export function getDormitoryRooms(id) { return request.get(`/dormitories/${id}/rooms`) }
export function getDormitoryVacancySummary(id) { return request.get(`/dormitories/${id}/vacancy-summary`) }
