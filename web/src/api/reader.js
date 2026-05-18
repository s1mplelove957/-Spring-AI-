import request from '@/utils/request'

export function getProfile() {
  return request.get('/reader/profile')
}

export function getCredit() {
  return request.get('/reader/credit')
}

export function getNotifications() {
  return request.get('/reader/notifications')
}

export function getBorrowHistory() {
  return request.get('/reader/borrow-history')
}

export function updateProfile(data) {
  return request.put('/reader/profile', data)
}
