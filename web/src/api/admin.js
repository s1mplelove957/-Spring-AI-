import request from '@/utils/request'

export function getDashboardStats() {
  return request.get('/admin/dashboard/stats')
}

export function getDashboardTrend() {
  return request.get('/admin/dashboard/borrow-trend')
}

export function manageBook(data) {
  const method = data.id ? 'put' : 'post'
  return request[method]('/admin/books', data)
}

export function deleteBook(id) {
  return request.delete(`/admin/books/${id}`)
}

export function getBooks(params) {
  return request.get('/admin/books', { params })
}

export function getReaders(params) {
  return request.get('/admin/readers', { params })
}

export function updateReaderCredit(id, credit) {
  return request.put(`/admin/readers/${id}/credit`, { credit })
}

export function getTickets() {
  return request.get('/admin/tickets')
}

export function processTicket(id, data) {
  return request.put(`/admin/tickets/${id}`, data)
}

export function getReviews(params) {
  return request.get('/admin/reviews', { params })
}

export function approveReview(id) {
  return request.put(`/admin/reviews/${id}/approve`)
}

export function rejectReview(id) {
  return request.put(`/admin/reviews/${id}/reject`)
}

export function manageKnowledge(data) {
  const method = data.id ? 'put' : 'post'
  return request[method]('/admin/knowledge', data)
}

export function getKnowledgeList() {
  return request.get('/admin/knowledge')
}

export function deleteKnowledge(id) {
  return request.delete(`/admin/knowledge/${id}`)
}

export function getDicts() {
  return request.get('/admin/dicts')
}

export function addDict(data) {
  return request.post('/admin/dicts', data)
}

export function getConfigs() {
  return request.get('/admin/configs')
}

export function updateConfig(data) {
  return request.put('/admin/configs', data)
}
