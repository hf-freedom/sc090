import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

export const planApi = {
  create: (data) => api.post('/plans', data),
  get: (planId) => api.get(`/plans/${planId}`),
  getAll: () => api.get('/plans')
}

export const taskApi = {
  getToday: (planId) => api.get(`/tasks/today/${planId}`),
  getByPlan: (planId) => api.get(`/tasks/plan/${planId}`),
  getById: (taskId) => api.get(`/tasks/${taskId}`)
}

export const checkInApi = {
  checkIn: (data) => api.post('/checkin', data),
  leave: (data) => api.post('/checkin/leave', data),
  skip: (data) => api.post('/checkin/skip', data)
}

export const statisticsApi = {
  get: (planId) => api.get(`/statistics/${planId}`)
}

export default api
