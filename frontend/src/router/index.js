import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginView.vue'),
    meta: { requiresAuth: false, title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/components/layout/AppLayout.vue'),
    meta: { requiresAuth: true },
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/DashboardView.vue'),
        meta: { title: '仪表盘' }
      },
      {
        path: 'tasks',
        name: 'TaskList',
        component: () => import('@/views/TaskListView.vue'),
        meta: { title: '任务管理' }
      },
      {
        path: 'timetable',
        name: 'Timetable',
        component: () => import('@/views/TimetableView.vue'),
        meta: { title: '我的课表' }
      },
      {
        path: 'news',
        name: 'News',
        component: () => import('@/views/NewsView.vue'),
        meta: { title: '实时资讯' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')

  // 需要登录的页面
  if (to.meta.requiresAuth !== false) {
    if (!token) {
      next('/login')
      return
    }
  }

  // 已登录访问登录页 → 跳转仪表盘
  if (to.path === '/login' && token) {
    next('/dashboard')
    return
  }

  next()
})

export default router

