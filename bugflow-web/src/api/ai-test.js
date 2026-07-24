import request from './index'

export function generateTestSuggestion(id) {
  return request.post(`/api/ai/test-suggestion/${id}`)
}

export function getTestSuggestion(id) {
  return request.get(`/api/ai/test-suggestion/${id}`)
}

export function saveTestCase(data) {
  return request.post('/api/test-case', data)
}