import request from '@/utils/request'

export function chat(message) {
  return request.post('/ai/chat', { message })
}

export function getSummary(bookId) {
  return request.post(`/ai/summary/${bookId}`)
}

export function analyzeSentiment(text) {
  return request.post('/ai/sentiment', { text })
}
