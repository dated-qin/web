import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { guest: true }
  },
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: {}
  },
  {
    path: '/item/publish',
    name: 'ItemPublish',
    component: () => import('@/views/item/ItemPublish.vue'),
    meta: {}
  },
  {
    path: '/item/my',
    name: 'MyItems',
    component: () => import('@/views/item/MyItems.vue'),
    meta: {}
  },
  {
    path: '/item/:id',
    name: 'ItemDetail',
    component: () => import('@/views/item/ItemDetail.vue'),
    meta: {}
  },
  {
    path: '/claim/my',
    name: 'MyClaim',
    component: () => import('@/views/claim/MyClaim.vue'),
    meta: {}
  },
  {
    path: '/admin/claim',
    name: 'AdminClaim',
    component: () => import('@/views/claim/AdminClaim.vue'),
    meta: { requiresAdmin: true }
  },
  {
    path: '/admin/users',
    name: 'UserManage',
    component: () => import('@/views/admin/UserManage.vue'),
    meta: { requiresAdmin: true }
  },
  {
    path: '/admin/announcement',
    name: 'AnnounceManage',
    component: () => import('@/views/admin/AnnounceManage.vue'),
    meta: { requiresAdmin: true }
  },
  {
    path: '/admin/category',
    name: 'CategoryManage',
    component: () => import('@/views/admin/CategoryManage.vue'),
    meta: { requiresAdmin: true }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: {}
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 全局前置守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const role = Number(localStorage.getItem('role')) || 0

  // 1. 访问需要登录的页面但未登录 → 跳转登录页
  if (!to.meta.guest && !token) {
    return next('/login')
  }

  // 2. 已登录用户访问登录页 → 重定向首页
  if (to.meta.guest && token) {
    return next('/')
  }

  // 3. 检查 token 是否过期（Base64 解码 payload）
  if (token) {
    try {
      const payload = JSON.parse(atob(token.split('.')[1]))
      if (payload.exp * 1000 < Date.now()) {
        localStorage.removeItem('token')
        localStorage.removeItem('role')
        localStorage.removeItem('realName')
        return next('/login')
      }
    } catch (e) {
      // token 格式异常，清除并跳转
      localStorage.removeItem('token')
      localStorage.removeItem('role')
      localStorage.removeItem('realName')
      return next('/login')
    }
  }

  // 4. 管理员权限校验
  if (to.meta.requiresAdmin && role !== 1) {
    return next('/')
  }

  next()
})

export default router
