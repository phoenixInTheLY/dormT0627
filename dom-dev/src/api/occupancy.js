import request from './request'

export function getOccupancyList(params) { return request.get('/occupancy', { params }) }
export function getOccupancy(id) { return request.get(`/occupancy/${id}`) }
export function moveIn(data) { return request.post('/occupancy/move-in', data) }
export function moveOut(id, data) { return request.post(`/occupancy/${id}/move-out`, data) }
export function checkConflict(params) { return request.get('/occupancy/check-conflict', { params }) }
