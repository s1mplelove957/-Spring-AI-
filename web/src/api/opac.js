import request from '@/utils/request'

export function searchBooks(params) {
  return request.get('/opac/search', { params })
}

export function getBookDetail(id) {
  return request.get(`/opac/detail/${id}`)
}

export function getHotBooks() {
  return request.get('/opac/hot')
}

export function getNewBooks() {
  return request.get('/opac/new')
}

export function getCategories() {
  return request.get('/opac/categories')
}
