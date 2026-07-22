import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('../views/Home.vue')
  },
  {
    path: '/bug/create',
    name: 'BugCreate',
    component: () => import('../views/BugCreate.vue')
  },
  {
    path: '/bug/detail/:id',
    name: 'BugDetail',
    component: () => import('../views/BugDetail.vue')
  },
  {
    path: '/bug/edit/:id',
    name: 'BugEdit',
    component: () => import('../views/BugEdit.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
