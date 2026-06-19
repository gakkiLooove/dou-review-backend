import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router';

const routes: RouteRecordRaw[] = [
  { path: '/login', component: () => import('@/views/auth/LoginView.vue'), meta: { public: true } },
  { path: '/register', component: () => import('@/views/auth/RegisterView.vue'), meta: { public: true } },
  {
    path: '/',
    component: () => import('@/layout/UserLayout.vue'),
    children: [
      { path: '', name: 'home', component: () => import('@/views/home/HomeView.vue') },
      { path: 'movies', name: 'movie-list', component: () => import('@/views/movie/MovieListView.vue') },
      { path: 'movies/:id', name: 'movie-detail', component: () => import('@/views/movie/MovieDetailView.vue') },
      { path: 'reviews/new', name: 'review-editor', component: () => import('@/views/review/ReviewEditorView.vue') },
      { path: 'reviews/:id', name: 'review-detail', component: () => import('@/views/review/ReviewDetailView.vue') },
      { path: 'search', name: 'search', component: () => import('@/views/search/SearchView.vue') },
      { path: 'messages', name: 'message-center', component: () => import('@/views/message/MessageCenterView.vue') },
      { path: 'profile', name: 'profile', component: () => import('@/views/profile/ProfileView.vue') },
      { path: 'about', name: 'about', component: () => import('@/views/about/AboutView.vue') }
    ]
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, _from, savedPosition) {
    if (savedPosition) {
      return savedPosition;
    }
    if (to.hash) {
      return {
        el: to.hash,
        top: 88,
        behavior: 'smooth'
      };
    }
    return { top: 0, left: 0 };
  }
});

export default router;
