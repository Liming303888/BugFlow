import request from './index'

export function analyzeBug(id) {
  return request.post(`/api/ai/analyze/${id}`)
}

export function getAnalysis(id) {
  return request.get(`/api/ai/analysis/${id}`)
}