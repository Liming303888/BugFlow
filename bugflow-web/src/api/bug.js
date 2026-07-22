import request from './index'

export function getBugs() {
  return request.get('/bugs')
}

export function addBug(data, userId) {
  return request.post('/bugs/add', data, {
    params: { userId }
  })
}

export function getBugById(id) {
  return request.get(`/bugs/${id}`)
}

export function updateBug(id, data) {
  return request.put(`/bugs/${id}`, data)
}

export function deleteBug(id) {
  return request.delete(`/bugs/${id}`)
}

export function getBugsByStatus(status) {
  return request.get(`/bugs/status/${status}`)
}

export function getBugsPage(page, size) {
  return request.get('/bugs/page', {
    params: { page, size }
  })
}

export function getBugsPageByStatus(status, page, size) {
  return request.get('/bugs/page/status', {
    params: { status, page, size }
  })
}

export function getBugsByPriority(priority) {
  return request.get(`/bugs/priority/${priority}`)
}

export function searchBugs(keyword) {
  return request.get('/bugs/search', {
    params: { keyword }
  })
}

export function updateBugStatus(id, status) {
  return request.put(`/bugs/status/${id}`, null, {
    params: { status }
  })
}
