import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    redirect: '/orders'
  },
  {
    path: '/orders',
    name: 'OrderList',
    component: () => import('../views/order/OrderList.vue'),
    meta: { title: '订单列表', requiresAuth: true }
  },
  {
    path: '/orders/create',
    name: 'OrderCreate',
    component: () => import('../views/order/OrderCreate.vue'),
    meta: { title: '创建订单', requiresAuth: true }
  },
  {
    path: '/orders/:id',
    name: 'OrderDetail',
    component: () => import('../views/order/OrderDetail.vue'),
    meta: { title: '订单详情', requiresAuth: true }
  },
  {
    path: '/carrier',
    name: 'CarrierList',
    component: () => import('../views/carrier/CarrierList.vue'),
    meta: { title: '承运商管理', requiresAuth: true }
  },
  {
    path: '/audit',
    name: 'AuditList',
    component: () => import('../views/audit/AuditList.vue'),
    meta: { title: '订单审核', requiresAuth: true }
  },
  {
    path: '/exception',
    name: 'ExceptionList',
    component: () => import('../views/exception/ExceptionList.vue'),
    meta: { title: '异常处理', requiresAuth: true }
  },
  {
    path: '/settlement',
    name: 'SettlementList',
    component: () => import('../views/settlement/SettlementList.vue'),
    meta: { title: '结算对账', requiresAuth: true }
  },
  {
    path: '/system/user',
    name: 'UserList',
    component: () => import('../views/system/UserList.vue'),
    meta: { title: '用户管理', requiresAuth: true }
  },
  {
    path: '/log',
    name: 'OperationLogList',
    component: () => import('../views/log/OperationLogList.vue'),
    meta: { title: '操作日志', requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
