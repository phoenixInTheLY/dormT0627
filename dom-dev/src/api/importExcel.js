import request from './request'

export function uploadExcel(formData) { return request.post('/import/upload', formData, { headers: { 'Content-Type': 'multipart/form-data' } }) }
export function getPreview(importId, params) { return request.get(`/import/preview/${importId}`, { params }) }
export function validateImport(importId, data) { return request.post(`/import/validate/${importId}`, data) }
export function getImportErrors(importId) { return request.get(`/import/errors/${importId}`) }
export function confirmImport(importId, data) { return request.post(`/import/confirm/${importId}`, data) }
export function getImportHistory(params) { return request.get('/import/history', { params }) }
export function downloadTemplate(type) { return request.get(`/import/template/${type}`, { responseType: 'blob' }) }
