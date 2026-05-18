import request from '@/utils/request'

export function borrowBook(data) {
  return request.post('/circulation/borrow', data)
}

export function returnBook(instanceId) {
  return request.post('/circulation/return', null, { params: { instanceId } })
}

export function renewBook(recordId) {
  return request.post(`/circulation/renew/${recordId}`)
}

export function reserveBook(data) {
  return request.post('/circulation/reserve', null, { params: { bookId: data.bookId } })
}

export function getFines() {
  return request.get('/circulation/fines')
}

export function payFine(fineId) {
  return request.post(`/circulation/fines/pay/${fineId}`)
}

export function getRecords() {
  return request.get('/circulation/records')
}

export function getPendingReservations() {
  return request.get('/circulation/reserve/pending')
}

export function fulfillReservation(reserveId) {
  return request.post(`/circulation/reserve/${reserveId}/fulfill`)
}

export function cancelReservation(reserveId) {
  return request.post(`/circulation/reserve/${reserveId}/cancel`)
}
