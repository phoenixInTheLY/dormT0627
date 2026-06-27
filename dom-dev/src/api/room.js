import request from './request'

export function getRoomsByDormitory(dormitoryId) { return request.get(`/dormitories/${dormitoryId}/rooms`) }
export function getRoom(roomId) { return request.get(`/rooms/${roomId}`) }
export function createRoom(data) { return request.post('/rooms', data) }
export function updateRoom(roomId, data) { return request.put(`/rooms/${roomId}`, data) }
export function deleteRoom(roomId) { return request.delete(`/rooms/${roomId}`) }
export function getRoomOccupancyHistory(roomId) { return request.get(`/rooms/${roomId}/occupancy-history`) }
