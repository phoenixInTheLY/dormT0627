import request from './request'

export function getVacancies(params) { return request.get('/vacancies', { params }) }
export function getVacanciesByDormitory(dormitoryId) { return request.get(`/vacancies/dormitory/${dormitoryId}`) }
export function getVacancyStats() { return request.get('/vacancies/stats') }
export function checkRoomVacancy(roomId) { return request.get(`/vacancies/check/${roomId}`) }
