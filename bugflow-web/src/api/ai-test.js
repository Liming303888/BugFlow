import request from './index'

export function generateTestSuggestion(id) {
  return request.post(`/ai/test-suggestion/${id}`)
}

export function getTestSuggestion(id) {
  return request.get(`/ai/test-suggestion/${id}`)
}

export function saveTestCase(data) {
  return request.post('/test-case', data)
}