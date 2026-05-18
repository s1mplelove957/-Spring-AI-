import request from '@/utils/request'

export function getRooms() {
  return request.get('/space/rooms')
}

export function getSeats(params) {
  return request.get('/space/seats', { params })
}

export function bookSeat(data) {
  return request.post('/space/book', {
    seatId: data.seatId,
    bookingDate: data.bookingDate || data.date,
    timeSlot: data.timeSlot,
  })
}

export function cancelBooking(id) {
  return request.post(`/space/cancel/${id}`)
}

export function getMyBookings() {
  return request.get('/space/my-bookings')
}
