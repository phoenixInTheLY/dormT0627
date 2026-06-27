import request from './request'

export function login(data) { return request.post('/auth/login', data) }
export function logout() { return request.post('/auth/logout') }
export function getCurrentUser() { return request.get('/auth/current-user') }
export function changePassword(data) { return request.put('/auth/change-password', data) }
export function updateProfile(data) { return request.put('/auth/profile', data) }
export function resetPassword(data) { return request.post('/auth/reset-password', data) }
