import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    component: () => import('@/layouts/UserLayout.vue'),
    redirect: '/home',
    children: [
      {
        path: '/home',
        name: 'Home',
        component: () => import('@/views/user/Home.vue'),
        meta: { title: '首页' }
      },
      {
        path: '/attractions',
        name: 'Attractions',
        component: () => import('@/views/user/Attractions.vue'),
        meta: { title: '景点列表' }
      },
      {
        path: '/attraction/:id',
        name: 'AttractionDetail',
        component: () => import('@/views/user/AttractionDetail.vue'),
        meta: { title: '景点详情' }
      },
      {
        path: '/hotels',
        name: 'Hotels',
        component: () => import('@/views/user/Hotels.vue'),
        meta: { title: '酒店预订' }
      },
      {
        path: '/hotel/:id',
        name: 'HotelDetail',
        component: () => import('@/views/user/HotelDetail.vue'),
        meta: { title: '酒店详情' }
      },
      {
        path: '/announcements',
        name: 'Announcements',
        component: () => import('@/views/user/Announcements.vue'),
        meta: { title: '网站公告' }
      },
      {
        path: '/service-center',
        name: 'ServiceCenter',
        component: () => import('@/views/user/ServiceCenter.vue'),
        meta: { title: '服务中心' }
      },
      {
        path: '/forum',
        name: 'Forum',
        component: () => import('@/views/user/Forum.vue'),
        meta: { title: '论坛交流' }
      },
      {
        path: '/forum/:id',
        name: 'ForumDetail',
        component: () => import('@/views/user/ForumDetail.vue'),
        meta: { title: '帖子详情' }
      },
      {
        path: '/favorites',
        name: 'Favorites',
        component: () => import('@/views/user/Favorites.vue'),
        meta: { title: '我的收藏', requiresAuth: true }
      },
      {
        path: '/plan/route',
        name: 'RoutePlan',
        component: () => import('@/views/user/RoutePlan.vue'),
        meta: { title: '路线规划', requiresAuth: true }
      },
      {
        path: '/orders',
        name: 'Orders',
        component: () => import('@/views/user/Orders.vue'),
        meta: { title: '我的订单', requiresAuth: true }
      },
      {
        path: '/suggestions',
        name: 'Suggestions',
        component: () => import('@/views/user/Suggestions.vue'),
        meta: { title: '意见反馈', requiresAuth: true }
      },
      {
        path: '/profile',
        name: 'Profile',
        component: () => import('@/views/user/Profile.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      }
    ]
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/user/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/user/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: '',
        redirect: '/admin/dashboard'
      },
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '数据概览' }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/Users.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'attractions',
        name: 'AdminAttractions',
        component: () => import('@/views/admin/Attractions.vue'),
        meta: { title: '景点管理' }
      },
      {
        path: 'orders',
        name: 'AdminOrders',
        component: () => import('@/views/admin/Orders.vue'),
        meta: { title: '订单管理' }
      },
      {
        path: 'forum',
        name: 'AdminForum',
        component: () => import('@/views/admin/Forum.vue'),
        meta: { title: '论坛管理' }
      },
      {
        path: 'comments',
        name: 'AdminComments',
        component: () => import('@/views/admin/Comments.vue'),
        meta: { title: '评论管理' }
      },
      {
        path: 'reports',
        name: 'AdminReports',
        component: () => import('@/views/admin/Reports.vue'),
        meta: { title: '举报管理' }
      },
      {
        path: 'suggestions',
        name: 'AdminSuggestions',
        component: () => import('@/views/admin/Suggestions.vue'),
        meta: { title: '意见管理' }
      },
      {
        path: 'banners',
        name: 'AdminBanners',
        component: () => import('@/views/admin/Banners.vue'),
        meta: { title: '轮播图管理' }
      },
      {
        path: 'hotels',
        name: 'AdminHotels',
        component: () => import('@/views/admin/Hotels.vue'),
        meta: { title: '酒店管理' }
      },
      {
        path: 'announcements',
        name: 'AdminAnnouncements',
        component: () => import('@/views/admin/Announcements.vue'),
        meta: { title: '公告管理' }
      },
      {
        path: 'suppliers',
        name: 'AdminSuppliers',
        component: () => import('@/views/admin/Suppliers.vue'),
        meta: { title: '供应商管理' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if (to.meta.requiresAdmin && userStore.user?.role !== 'admin') {
    next({ name: 'Home' })
  } else {
    next()
  }
})

export default router
