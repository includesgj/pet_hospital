import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/pets'
  },
  {
    path: '/pets',
    name: 'PetList',
    component: () => import('../views/PetList.vue')
  },
  {
    path: '/pets/new',
    name: 'PetCreate',
    component: () => import('../views/PetForm.vue')
  },
  {
    path: '/pets/:id/edit',
    name: 'PetEdit',
    component: () => import('../views/PetForm.vue')
  },
  {
    path: '/pets/:id',
    name: 'PetDetail',
    component: () => import('../views/PetDetail.vue')
  },
  {
    path: '/vaccines',
    name: 'VaccineList',
    component: () => import('../views/VaccineList.vue')
  },
  {
    path: '/appointments',
    name: 'AppointmentList',
    component: () => import('../views/AppointmentList.vue')
  }
]

export default createRouter({
  history: createWebHistory(),
  routes
})
