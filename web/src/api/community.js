import request from '@/utils/request'

export function addReview(data) {
  return request.post('/community/reviews', data)
}

export function getBookReviews(bookId) {
  return request.get(`/community/reviews/${bookId}`)
}

export function createBooklist(data) {
  return request.post('/community/booklists', data)
}

export function getMyBooklists() {
  return request.get('/community/booklists')
}

export function checkin() {
  return request.post('/community/checkin')
}

export function getCheckinStatus() {
  return request.get('/community/checkin-status')
}

export function getHot() {
  return request.get('/community/hot')
}
