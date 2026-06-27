import request from './request'

export function getEquipmentMaster() { return request.get('/equipment-master') }
export function getEquipment(id) { return request.get(`/equipment-master/${id}`) }
export function createEquipment(data) { return request.post('/equipment-master', data) }
export function updateEquipment(id, data) { return request.put(`/equipment-master/${id}`, data) }
export function deleteEquipment(id) { return request.delete(`/equipment-master/${id}`) }

export function getEquipmentProcessList() { return request.get('/equipment-process') }
export function getEquipmentProcess(id) { return request.get(`/equipment-process/${id}`) }
export function createEquipmentProcess(data) { return request.post('/equipment-process', data) }
export function updateEquipmentProcess(id, data) { return request.put(`/equipment-process/${id}`, data) }
export function getEquipmentProcessByOccupancy(occupancyId) { return request.get(`/equipment-process/occupancy/${occupancyId}`) }
