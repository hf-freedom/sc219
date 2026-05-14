import axios from 'axios'

const request = axios.create({
  baseURL: 'http://localhost:8004/api/assets',
  timeout: 10000
})

export default {
  getAssets: () => request.get('/'),
  createAsset: (data) => request.post('/', data),
  scrapAsset: (id) => request.post(`/${id}/scrap`),
  
  getBorrowRecords: () => request.get('/borrow-records'),
  borrowAsset: (data) => request.post('/borrow', data),
  approveBorrow: (data) => request.post('/approve', data),
  
  returnAsset: (data) => request.post('/return', data),
  
  getRepairTasks: () => request.get('/repair-tasks'),
  completeRepair: (id) => request.post(`/repair/${id}/complete`),
  
  getCompensations: () => request.get('/compensations'),
  
  getReminders: () => request.get('/reminders'),
  
  getStatistics: () => request.get('/statistics')
}