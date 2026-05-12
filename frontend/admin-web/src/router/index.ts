import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router';

const routes: RouteRecordRaw[] = [
  { path: '/login', component: () => import('@/views/auth/LoginView.vue'), meta: { public: true } },
  {
    path: '/',
    component: () => import('@/layout/AdminLayout.vue'),
    children: [
      { path: '', redirect: '/dashboard' },
      { path: 'dashboard', component: () => import('@/views/dashboard/DashboardView.vue') },
      { path: 'users', component: () => import('@/views/user/UserManageView.vue') },
      { path: 'movies', component: () => import('@/views/content/ContentManageView.vue') },
      { path: 'reviews', component: () => import('@/views/review/ReviewManageView.vue') },
      { path: 'reports', component: () => import('@/views/report/ReportCenterView.vue') },
      { path: 'permissions', component: () => import('@/views/permission/PermissionCenterView.vue') },
      { path: 'configs', component: () => import('@/views/config/ConfigCenterView.vue') },
      { path: 'logs', component: () => import('@/views/log/LogAuditView.vue') }
    ]
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

export default router;
