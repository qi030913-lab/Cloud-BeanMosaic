import { createRouter, createWebHashHistory } from 'vue-router'
import { hasLoginSession } from '../api/http'

const LoginView = () => import('../views/LoginView.vue')
const AdminLayout = () => import('../layouts/AdminLayout.vue')
const DashboardView = () => import('../views/DashboardView.vue')
const ProductView = () => import('../views/ProductView.vue')
const InventoryView = () => import('../views/InventoryView.vue')
const OrderView = () => import('../views/OrderView.vue')
const UserView = () => import('../views/UserView.vue')
const SupportView = () => import('../views/SupportView.vue')

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    {
      path: '/',
      redirect: '/login'
    },
    {
      path: '/login',
      name: 'login',
      component: LoginView
    },
    {
      path: '/admin',
      component: AdminLayout,
      redirect: '/admin/dashboard',
      children: [
        {
          path: 'dashboard',
          name: 'dashboard',
          component: DashboardView,
          meta: { title: '首页看板' }
        },
        {
          path: 'products',
          name: 'products',
          component: ProductView,
          meta: { title: '商品管理' }
        },
        {
          path: 'inventory',
          name: 'inventory',
          component: InventoryView,
          meta: { title: '库存管理' }
        },
        {
          path: 'orders',
          name: 'orders',
          component: OrderView,
          meta: { title: '订单管理' }
        },
        {
          path: 'users',
          name: 'users',
          component: UserView,
          meta: { title: '用户管理' }
        },
        {
          path: 'support',
          name: 'support',
          component: SupportView,
          meta: { title: '在线客服' }
        }
      ]
    }
  ]
})

router.beforeEach(to => {
  if (to.path === '/login') {
    if (hasLoginSession()) {
      return '/admin/dashboard'
    }

    return true
  }

  if (!hasLoginSession()) {
    return '/login'
  }

  return true
})

export default router
