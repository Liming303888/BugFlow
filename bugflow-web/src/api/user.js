import request from './index'

export function register(data) {
  return request.post('/users/add', data)
}

export function login(data) {
  return request.post('/users/login', data)
}

export function getUsers() {
  return request.get('/users')
}
