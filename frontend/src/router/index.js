import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import LoginView from '../views/LoginView.vue'
import AppLayout from '../views/AppLayout.vue'
import DashboardView from '../views/DashboardView.vue'
import ResourcePage from '../views/ResourcePage.vue'

const routes = [
  { path: '/login', name: 'login', component: LoginView },
  {
    path: '/',
    component: AppLayout,
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'dashboard', component: DashboardView },
      { path: 'system/users', component: ResourcePage, meta: { resourceKey: 'users' } },
      { path: 'system/roles', component: ResourcePage, meta: { resourceKey: 'roles' } },
      { path: 'base/communities', component: ResourcePage, meta: { resourceKey: 'communities' } },
      { path: 'base/buildings', component: ResourcePage, meta: { resourceKey: 'buildings' } },
      { path: 'base/houses', component: ResourcePage, meta: { resourceKey: 'houses' } },
      { path: 'base/owners', component: ResourcePage, meta: { resourceKey: 'owners' } },
      { path: 'base/owner-houses', component: ResourcePage, meta: { resourceKey: 'ownerHouses' } },
      { path: 'service/repairs', component: ResourcePage, meta: { resourceKey: 'repairs' } },
      { path: 'service/complaints', component: ResourcePage, meta: { resourceKey: 'complaints' } },
      { path: 'finance/fee-items', component: ResourcePage, meta: { resourceKey: 'feeItems' } },
      { path: 'finance/bills', component: ResourcePage, meta: { resourceKey: 'bills' } },
      { path: 'finance/payments', component: ResourcePage, meta: { resourceKey: 'payments' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.name !== 'login' && !auth.token) {
    return { name: 'login' }
  }
  if (to.name === 'login' && auth.token) {
    return { name: 'dashboard' }
  }
  return true
})

export default router

// [bug-router] fix(前端): 修复路由守卫刷新后状态丢失
