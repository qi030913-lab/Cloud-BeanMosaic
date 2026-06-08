import { createRouter, createWebHashHistory } from 'vue-router'
import { hasLoginSession } from '../api/http'
import LoginView from '../views/LoginView.vue'
import AdminLayout from '../layouts/AdminLayout.vue'
import DashboardView from '../views/DashboardView.vue'
import ProductView from '../views/ProductView.vue'
import InventoryView from '../views/InventoryView.vue'
import OrderView from '../views/OrderView.vue'
import UserView from '../views/UserView.vue'
import SupportView from '../views/SupportView.vue'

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
