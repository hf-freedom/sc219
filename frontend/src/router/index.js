import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import Assets from '../views/Assets.vue'
import Borrow from '../views/Borrow.vue'
import Return from '../views/Return.vue'
import Repair from '../views/Repair.vue'
import Compensation from '../views/Compensation.vue'
import Reminders from '../views/Reminders.vue'

const routes = [
  { path: '/', component: Home },
  { path: '/assets', component: Assets },
  { path: '/borrow', component: Borrow },
  { path: '/return', component: Return },
  { path: '/repair', component: Repair },
  { path: '/compensation', component: Compensation },
  { path: '/reminders', component: Reminders }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router