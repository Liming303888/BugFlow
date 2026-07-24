import request from './index'

export function analyzeBug(id) {
  return request.post(`/ai/analyze/${id}`)
}

export function getAnalysis(id) {
  return request.get(`/ai/analysis/${id}`)
}