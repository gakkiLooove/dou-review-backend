<template>
  <div class="profile-page page-shell">
    <PageBackButton label="返回首页" fallback="/" />
    <section class="dream-panel profile-card">
      <el-skeleton v-if="loading" :rows="5" animated />
      <template v-else>
        <div class="avatar">{{ initials }}</div>
        <div class="profile-main">
          <span class="emotion-chip">{{ roleText(user?.roleCode) }}</span>
          <h1>{{ user?.nickname || '未登录观众' }}</h1>
          <p>{{ user?.mobile || '登录后可查看账号资料、通知和影评互动记录。' }}</p>
          <div class="profile-actions">
            <el-button type="primary" @click="refreshProfile(true)">刷新资料</el-button>
            <el-button @click="editing = true">修改用户名</el-button>
            <el-button @click="$router.push('/messages')">消息中心</el-button>
            <el-button @click="$router.push('/reviews/new')">写影评</el-button>
          </div>
        </div>
      </template>
    </section>

    <section v-if="editing" class="dream-panel edit-panel">
      <h2>修改用户名</h2>
      <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-position="top">
        <el-form-item label="用户名" prop="nickname">
          <el-input v-model="profileForm.nickname" maxlength="32" show-word-limit />
        </el-form-item>
        <div class="profile-actions">
          <el-button type="primary" :loading="saving" @click="saveProfile">保存</el-button>
          <el-button @click="editing = false">取消</el-button>
        </div>
      </el-form>
    </section>

    <section class="profile-grid">
      <article v-for="item in profileStats" :key="item.label" class="dream-panel stat-panel">
        <strong>{{ item.value }}</strong>
        <span>{{ item.label }}</span>
        <em>{{ item.caption }}</em>
      </article>
    </section>

    <section class="dream-panel profile-workspace">
      <el-tabs v-model="activeTab" class="profile-tabs">
        <el-tab-pane label="我的影评" name="reviews">
          <div class="tab-grid">
            <article class="list-panel wide-panel">
              <div class="panel-head">
                <h2>最近投递</h2>
                <el-button text type="primary" @click="$router.push('/reviews/new')">继续写影评</el-button>
              </div>
              <div v-if="recentReviews.length" class="review-stack">
                <RouterLink v-for="item in recentReviewRows" :key="item.reviewId" :to="`/reviews/${item.reviewId}`" class="review-row">
                  <div>
                    <strong>{{ item.title }}</strong>
                    <p>{{ item.movieTitle }} · ★ {{ item.rating }} · {{ item.status }}</p>
                    <p class="review-metrics">点赞 {{ item.likeCount }} · 收藏 {{ item.favoriteCount }}</p>
                  </div>
                  <span>{{ item.createdAt.slice(0, 10) }}</span>
                </RouterLink>
              </div>
              <el-empty v-else description="暂无本机投递记录">
                <el-button type="primary" @click="$router.push('/reviews/new')">写第一篇影评</el-button>
              </el-empty>
            </article>

            <article class="list-panel">
              <div class="panel-head">
                <h2>审核与互动</h2>
                <el-tag type="warning">未读 {{ unreadCount }}</el-tag>
              </div>
              <div v-if="notificationRows.length" class="notice-stack">
                <button v-for="item in notificationRows.slice(0, 4)" :key="item.id" @click="$router.push('/messages')">
                  <span>{{ item.type }}</span>
                  <strong>{{ item.title }}</strong>
                  <p>{{ item.content }}</p>
                </button>
              </div>
              <el-empty v-else description="暂无消息" />
            </article>
          </div>
        </el-tab-pane>

        <el-tab-pane label="我的片单" name="movies">
          <div class="collection-section">
            <div class="panel-head">
              <h2>我的片单</h2>
              <span>{{ savedMovieRows.length }} 部电影</span>
            </div>
            <div v-if="savedMovieRows.length" class="saved-movie-list">
              <article v-for="item in savedMovieRows" :key="item.id" class="saved-movie-card">
                <RouterLink :to="`/movies/${item.id}`">
                  <img :src="item.poster" :alt="item.title" />
                  <div>
                    <strong>{{ item.title }}</strong>
                    <span>{{ formatSavedDate(item.savedAt) }} 加入</span>
                  </div>
                </RouterLink>
                <button type="button" @click="removeSavedMovie(item.id)">移除</button>
              </article>
            </div>
            <el-empty v-else description="还没有加入片单的电影">
              <el-button type="primary" @click="$router.push('/movies')">去浏览电影</el-button>
            </el-empty>
          </div>
        </el-tab-pane>

        <el-tab-pane label="收藏关注" name="collections">
          <div class="collection-grid">
            <article class="collection-card">
              <strong>{{ favoriteRows.length }}</strong>
              <span>收藏影评</span>
            </article>
            <article class="collection-card">
              <strong>{{ relationStats.following }}</strong>
              <span>关注作者</span>
            </article>
            <article class="collection-card">
              <strong>{{ relationStats.followers }}</strong>
              <span>粉丝</span>
            </article>
            <article class="collection-card">
              <strong>{{ recommendationRows.length }}</strong>
              <span>推荐片单</span>
            </article>
          </div>
          <div class="collection-section">
            <div class="panel-head">
              <h2>收藏影评</h2>
              <span>{{ favoriteRows.length }} 篇影评</span>
            </div>
          <div class="favorite-list">
            <RouterLink v-for="item in favoriteRows" :key="item.reviewId" :to="`/reviews/${item.reviewId}`">
              <strong>{{ item.title }}</strong>
              <span>{{ item.createdAt.slice(0, 10) }}</span>
            </RouterLink>
            <el-empty v-if="favoriteRows.length === 0" description="还没有收藏影评" />
          </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="账号安全" name="security">
          <div class="security-list">
            <div v-for="item in securityRows" :key="item.name" class="security-row">
              <div>
                <strong>{{ item.name }}</strong>
                <p>{{ item.value }}</p>
              </div>
              <el-tag :type="item.ok ? 'success' : 'info'">{{ item.status }}</el-tag>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue';
import { RouterLink } from 'vue-router';
import { useRoute } from 'vue-router';
import type { FormInstance, FormRules } from 'element-plus';
import { ElMessage } from 'element-plus';
import PageBackButton from '@/components/PageBackButton.vue';
import { currentUserApi, updateProfileApi, type UserInfo } from '@/api/modules/auth';
import { queryNotificationsApi, queryUnreadCountApi } from '@/api/modules/notification';
import { queryRecommendationsApi } from '@/api/modules/recommendation';
import { getReviewDetailApi } from '@/api/modules/review';
import type { NotificationVO, RecommendationVO, ReviewDetailVO } from '@/api/types';
import { useAuthStore } from '@/stores/auth';

interface RecentReviewEntry {
  reviewId: number;
  movieId: number;
  movieTitle: string;
  title: string;
  rating: number;
  status: string;
  createdAt: string;
}

interface LocalInteractionEntry {
  reviewId: number;
  movieId: number;
  title: string;
  action: 'like' | 'favorite';
  createdAt: string;
}

interface SavedMovieEntry {
  id: number;
  title: string;
  poster: string;
  savedAt: string;
}

const RECENT_REVIEWS_KEY = 'dou-review-user-recent-reviews';
const INTERACTIONS_KEY = 'dou-review-user-interactions';
const SAVED_MOVIES_KEY = 'dou-review-saved-movies';

const route = useRoute();
const authStore = useAuthStore();
const user = ref<UserInfo | null>(authStore.userInfo);
const loading = ref(false);
const saving = ref(false);
const editing = ref(false);
const activeTab = ref(profileTabFromQuery(route.query.tab));
const unreadCount = ref(0);
const notificationRows = ref<NotificationVO[]>([]);
const recommendationRows = ref<RecommendationVO[]>([]);
const recentReviews = ref<RecentReviewEntry[]>([]);
const recentReviewDetails = ref<Record<number, ReviewDetailVO>>({});
const interactionRows = ref<LocalInteractionEntry[]>([]);
const savedMovieRows = ref<SavedMovieEntry[]>([]);
const profileFormRef = ref<FormInstance>();
const profileForm = ref({ nickname: authStore.userInfo?.nickname ?? '' });
const profileRules: FormRules<typeof profileForm.value> = {
  nickname: [{ required: true, min: 2, max: 32, message: '用户名长度为2到32个字符', trigger: 'blur' }]
};

const initials = computed(() => (user.value?.nickname || '梦').slice(0, 1));
const favoriteRows = computed(() => interactionRows.value.filter((item) => item.action === 'favorite'));
const recentReviewRows = computed(() => recentReviews.value.map((item) => {
  const detail = recentReviewDetails.value[item.reviewId];
  return {
    reviewId: item.reviewId,
    movieTitle: detail?.movieTitle || item.movieTitle,
    title: item.title,
    rating: detail?.rating ?? item.rating,
    status: detail ? reviewStatusText(detail.status) : item.status,
    createdAt: detail?.createdAt || item.createdAt,
    likeCount: detail?.likeCount ?? 0,
    favoriteCount: detail?.favoriteCount ?? 0,
    commentCount: detail?.commentCount ?? 0
  };
}));
const relationStats = computed(() => ({
  following: interactionRows.value.filter((item) => item.action === 'like').length,
  followers: Math.max(0, notificationRows.value.filter((item) => item.type === 'interaction').length)
}));
const profileStats = computed(() => [
  { label: '用户编号', value: user.value?.userId ?? '-', caption: '账号主键' },
  { label: '角色码', value: user.value?.roleCode ?? '-', caption: roleText(user.value?.roleCode) },
  { label: '未读消息', value: unreadCount.value, caption: '通知中心' },
  { label: '我的片单', value: savedMovieRows.value.length, caption: '已加入电影' }
]);
const securityRows = computed(() => [
  { name: '登录手机号', value: user.value?.mobile || '未绑定', status: user.value?.mobile ? '已绑定' : '待完善', ok: Boolean(user.value?.mobile) },
  { name: '访问令牌', value: authStore.accessToken ? '当前会话已签发' : '当前会话未登录', status: authStore.accessToken ? '正常' : '失效', ok: Boolean(authStore.accessToken) },
  { name: '短信验证', value: '登录与注册验证码可用', status: '可用', ok: true },
  { name: '资料维护', value: profileForm.value.nickname || '未设置用户名', status: profileForm.value.nickname ? '完整' : '待完善', ok: Boolean(profileForm.value.nickname) }
]);

const roleText = (roleCode?: string) => ({
  USER: '普通用户',
  ADMIN_CONTENT: '内容管理员',
  ADMIN_REVIEW: '审核管理员',
  ADMIN_USER: '用户管理员',
  ADMIN_AUDIT: '审计管理员',
  ADMIN_SUPER: '超级管理员'
}[roleCode || ''] ?? '访客');

const reviewStatusText = (status: number) => {
  if (status === 1) return '已发布';
  if (status === 2) return '未通过';
  return '待审核';
};

const readLocalRows = <T,>(key: string): T[] => {
  try {
    const raw = localStorage.getItem(key);
    const parsed = raw ? JSON.parse(raw) : [];
    return Array.isArray(parsed) ? parsed as T[] : [];
  } catch (error) {
    console.warn(`Failed to read ${key}`, error);
    return [];
  }
};

const loadLocalWorkspace = () => {
  recentReviews.value = readLocalRows<RecentReviewEntry>(RECENT_REVIEWS_KEY);
  interactionRows.value = readLocalRows<LocalInteractionEntry>(INTERACTIONS_KEY);
  savedMovieRows.value = readLocalRows<SavedMovieEntry>(SAVED_MOVIES_KEY)
    .filter((item) => item.id && item.title)
    .slice(0, 12);
};

const removeSavedMovie = (movieId: number) => {
  const next = savedMovieRows.value.filter((item) => item.id !== movieId);
  savedMovieRows.value = next;
  localStorage.setItem(SAVED_MOVIES_KEY, JSON.stringify(next));
  ElMessage.success('已从我的片单移除');
};

const formatSavedDate = (value?: string) => {
  if (!value) return '刚刚';
  return value.slice(0, 10);
};

function profileTabFromQuery(value: unknown): string {
  return value === 'movies' || value === 'collections' || value === 'security' ? value : 'reviews';
}

const loadRecentReviewDetails = async () => {
  const rows = recentReviews.value;
  if (!rows.length) {
    recentReviewDetails.value = {};
    return;
  }
  const results = await Promise.allSettled(rows.map((item) => getReviewDetailApi(item.reviewId)));
  const details: Record<number, ReviewDetailVO> = {};
  results.forEach((result) => {
    if (result.status !== 'fulfilled') return;
    const body = result.value.data;
    if (body.code === 0 && body.data) {
      details[body.data.reviewId] = body.data;
    }
  });
  recentReviewDetails.value = details;
};

const refreshProfile = async (showToast = false) => {
  try {
    loading.value = true;
    const { data } = await currentUserApi();
    user.value = data.data;
    profileForm.value.nickname = data.data?.nickname ?? '';
    authStore.setUserInfo(data.data);
    const [notifications, unread, recommendations] = await Promise.allSettled([
      queryNotificationsApi(),
      queryUnreadCountApi(),
      queryRecommendationsApi()
    ]);
    if (notifications.status === 'fulfilled' && notifications.value.data.code === 0) {
      notificationRows.value = notifications.value.data.data ?? [];
    }
    if (unread.status === 'fulfilled' && unread.value.data.code === 0) {
      unreadCount.value = unread.value.data.data ?? 0;
    }
    if (recommendations.status === 'fulfilled' && recommendations.value.data.code === 0) {
      recommendationRows.value = recommendations.value.data.data ?? [];
    }
    await loadRecentReviewDetails();
    if (showToast) {
      ElMessage.success('资料已刷新');
    }
  } catch (error) {
    console.error(error);
    ElMessage.error('资料加载失败，请重新登录');
  } finally {
    loading.value = false;
  }
};

const saveProfile = async () => {
  if (!profileFormRef.value) return;
  await profileFormRef.value.validate();
  saving.value = true;
  try {
    const { data } = await updateProfileApi({ nickname: profileForm.value.nickname.trim() });
    if (data.code !== 0 || !data.data) {
      ElMessage.error(data.message || '用户名保存失败');
      return;
    }
    user.value = data.data;
    profileForm.value.nickname = data.data.nickname;
    authStore.setUserInfo(data.data);
    editing.value = false;
    ElMessage.success('用户名已更新');
  } finally {
    saving.value = false;
  }
};

onMounted(() => {
  loadLocalWorkspace();
  void refreshProfile();
});

watch(() => route.query.tab, (value) => {
  activeTab.value = profileTabFromQuery(value);
});
</script>

<style scoped>
.profile-page {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.profile-card {
  display: grid;
  grid-template-columns: 120px 1fr;
  gap: 24px;
  align-items: center;
  padding: 32px;
}

.avatar {
  display: grid;
  width: 112px;
  height: 112px;
  place-items: center;
  border: 1px solid rgba(255,255,255,0.22);
  border-radius: 50%;
  color: #08111f;
  background: linear-gradient(135deg, #7dd3fc, #fde68a);
  font-size: 44px;
  font-weight: 900;
}

.profile-main h1 {
  margin: 16px 0 8px;
  font-size: clamp(34px, 6vw, 64px);
}

.profile-main p {
  color: rgba(248,251,255,0.72);
}

.profile-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 18px;
}

.profile-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
}

.edit-panel,
.profile-workspace {
  padding: 24px;
}

.edit-panel h2 {
  margin: 0 0 18px;
  color: #fff;
  font-size: 24px;
}

.stat-panel {
  padding: 22px;
}

.stat-panel strong {
  display: block;
  color: #fff;
  font-size: 30px;
}

.stat-panel span,
.stat-panel em {
  display: block;
  color: rgba(248,251,255,0.62);
  font-style: normal;
}

.stat-panel em {
  margin-top: 8px;
  color: #fef3c7;
}

.profile-tabs :deep(.el-tabs__item) {
  color: rgba(248,251,255,0.68);
}

.profile-tabs :deep(.el-tabs__item.is-active) {
  color: #fff;
}

.tab-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(300px, 0.8fr);
  gap: 18px;
}

.list-panel,
.collection-card {
  border: 1px solid rgba(255,255,255,0.12);
  border-radius: 16px;
  padding: 18px;
  background: rgba(255,255,255,0.06);
}

.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.panel-head h2 {
  margin: 0;
  color: #fff;
}

.review-stack,
.notice-stack,
.favorite-list,
.saved-movie-list,
.security-list {
  display: grid;
  gap: 12px;
}

.review-row,
.favorite-list a,
.saved-movie-card,
.notice-stack button,
.security-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  border: 1px solid rgba(255,255,255,0.12);
  border-radius: 12px;
  padding: 14px;
  color: inherit;
  background: rgba(8,17,31,0.38);
  text-align: left;
  text-decoration: none;
}

.notice-stack button {
  display: block;
  width: 100%;
  cursor: pointer;
}

.collection-section {
  display: grid;
  gap: 12px;
  margin-top: 18px;
}

.collection-section .panel-head {
  margin-bottom: 0;
}

.collection-section .panel-head h2 {
  color: var(--dr-text);
  font-size: 20px;
}

.collection-section .panel-head > span {
  color: var(--dr-muted);
  font-size: 13px;
  font-weight: 800;
}

.saved-movie-card {
  align-items: center;
  background: rgba(255, 255, 255, 0.9);
}

.saved-movie-card a {
  display: grid;
  min-width: 0;
  flex: 1 1 auto;
  grid-template-columns: 54px minmax(0, 1fr);
  gap: 12px;
  align-items: center;
}

.saved-movie-card img {
  width: 54px;
  aspect-ratio: 2 / 3;
  border-radius: 8px;
  object-fit: cover;
  background: #ece8df;
}

.saved-movie-card strong {
  display: block;
  overflow: hidden;
  color: var(--dr-text);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.saved-movie-card span {
  display: block;
  margin-top: 5px;
  color: var(--dr-muted);
  font-size: 13px;
}

.saved-movie-card button {
  flex: 0 0 auto;
  border: 1px solid var(--dr-line);
  border-radius: 999px;
  padding: 7px 10px;
  color: var(--dr-text);
  background: #fff;
  cursor: pointer;
  font-weight: 900;
}

.review-row strong,
.favorite-list strong,
.notice-stack strong,
.security-row strong {
  color: #fff;
}

.review-row p,
.notice-stack p,
.security-row p {
  margin: 6px 0 0;
  color: rgba(248,251,255,0.64);
}

.review-row > span,
.favorite-list span,
.notice-stack span {
  flex: 0 0 auto;
  color: #fef3c7;
}

.review-row .review-metrics {
  margin-top: 8px;
  color: rgba(254,243,199,0.9);
  font-size: 13px;
  font-weight: 800;
}

.collection-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 16px;
}

.collection-card strong {
  display: block;
  color: #fff;
  font-size: 30px;
}

.collection-card span {
  color: rgba(248,251,255,0.66);
}

@media (max-width: 920px) {
  .profile-grid,
  .collection-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .tab-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 760px) {
  .profile-card,
  .profile-grid,
  .collection-grid {
    grid-template-columns: 1fr;
  }

  .review-row,
  .favorite-list a,
  .security-row {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
