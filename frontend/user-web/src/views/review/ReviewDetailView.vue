<template>
  <div class="review-detail page-shell">
    <PageBackButton label="返回上一层" fallback="/movies" />
    <section class="dream-panel detail-card">
      <el-skeleton v-if="loading" :rows="8" animated />
      <template v-else-if="review">
        <div class="detail-head">
          <div>
            <span class="emotion-chip">{{ review.spoiler ? '剧透影评' : '公开影评' }}</span>
            <h1>{{ review.movieTitle || '影评详情' }}</h1>
            <p>{{ review.nickname || '匿名观众' }} · ★ {{ review.rating }} · {{ statusText(review.status) }}</p>
          </div>
          <el-button type="primary" @click="$router.push(`/movies/${review.movieId}`)">回到电影</el-button>
        </div>
        <article class="review-paper" :class="{ spoiler: review.spoiler }">
          <div v-if="review.spoiler" class="spoiler-strip">SPOILER SEALED</div>
          <p>{{ review.content }}</p>
        </article>
        <div class="action-row">
          <el-button type="primary" plain :disabled="!canInteract" @click="like">{{ liked ? '取消点赞' : '点赞' }} {{ review.likeCount }}</el-button>
          <el-button type="warning" plain :disabled="!canInteract" @click="favorite">{{ favorited ? '取消收藏' : '收藏' }} {{ review.favoriteCount }}</el-button>
          <el-button v-if="!isOwnReview" type="danger" plain :disabled="!canInteract" @click="reportVisible = true">举报</el-button>
          <el-tag v-else type="info">我的影评</el-tag>
          <span v-if="!canInteract" class="action-hint">{{ interactionHint }}</span>
        </div>
      </template>
      <el-empty v-else description="影评不存在或尚未审核通过" />
    </section>

    <section class="dream-panel comment-card">
      <div class="section-title compact">
        <div>
          <h2>评论回声</h2>
          <p>评论会真实写入后端并更新影评统计。</p>
        </div>
      </div>
      <div class="comment-editor">
        <el-input v-model="commentContent" type="textarea" :rows="3" placeholder="写下你的观影回应" />
        <el-button type="primary" @click="submitComment">发送评论</el-button>
      </div>
      <div class="comment-list">
        <article v-for="comment in comments" :key="comment.commentId" class="comment-item">
          <strong>{{ comment.nickname || '匿名观众' }}</strong>
          <p>{{ comment.content }}</p>
          <span>{{ comment.createdAt?.slice(0, 10) }}</span>
        </article>
        <el-empty v-if="comments.length === 0" description="暂无评论" />
      </div>
    </section>

    <el-dialog v-model="reportVisible" title="举报影评" width="420px">
      <el-input v-model="reportReason" type="textarea" :rows="4" placeholder="请说明举报原因" />
      <template #footer>
        <el-button @click="reportVisible = false">取消</el-button>
        <el-button type="danger" @click="submitReport">提交举报</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import PageBackButton from '@/components/PageBackButton.vue';
import { createCommentApi, getReviewDetailApi, queryCommentsApi } from '@/api/modules/review';
import { favoriteReviewApi, likeReviewApi, unfavoriteReviewApi, unlikeReviewApi } from '@/api/modules/interaction';
import { createReportApi } from '@/api/modules/report';
import type { CommentVO, ReviewDetailVO } from '@/api/types';
import { useAuthStore } from '@/stores/auth';

interface StoredInteractionEntry {
  reviewId: number;
  movieId: number;
  title: string;
  action: 'like' | 'favorite';
  createdAt: string;
}

const route = useRoute();
const authStore = useAuthStore();
const review = ref<ReviewDetailVO | null>(null);
const comments = ref<CommentVO[]>([]);
const loading = ref(false);
const commentContent = ref('');
const reportVisible = ref(false);
const reportReason = ref('');
const interactionRows = ref<StoredInteractionEntry[]>([]);
const INTERACTIONS_KEY = 'dou-review-user-interactions';
const canInteract = computed(() => review.value?.status === 1);
const isOwnReview = computed(() => Boolean(review.value && authStore.userInfo?.userId === review.value.userId));
const liked = computed(() => Boolean(review.value && hasRememberedInteraction(review.value.reviewId, 'like')));
const favorited = computed(() => Boolean(review.value && hasRememberedInteraction(review.value.reviewId, 'favorite')));
const interactionHint = computed(() => {
  if (!review.value) return '';
  if (review.value.status === 0) return '影评待审核，通过后才能互动';
  if (review.value.status === 2) return '影评未通过审核，不能互动';
  return '';
});

const statusText = (status: number) => {
  if (status === 1) return '已发布';
  if (status === 2) return '未通过';
  return '待审核';
};

const loadDetail = async () => {
  loading.value = true;
  try {
    const reviewId = String(route.params.id);
    const [detailRes, commentRes] = await Promise.all([
      getReviewDetailApi(reviewId),
      queryCommentsApi(reviewId)
    ]);
    if (detailRes.data.code !== 0 || !detailRes.data.data) {
      review.value = null;
      comments.value = [];
      ElMessage.error(detailRes.data.message || '影评详情加载失败');
      return;
    }
    review.value = detailRes.data.data;
    if (commentRes.data.code !== 0) {
      comments.value = [];
      ElMessage.error(commentRes.data.message || '评论加载失败');
      return;
    }
    comments.value = commentRes.data.data ?? [];
  } catch (error) {
    console.error(error);
    ElMessage.error(requestErrorMessage(error, '影评详情加载失败'));
  } finally {
    loading.value = false;
  }
};

const like = async () => {
  if (!review.value) return;
  if (!ensureCanInteract()) return;
  try {
    const shouldCancel = liked.value;
    const res = shouldCancel
      ? await unlikeReviewApi(review.value.reviewId)
      : await likeReviewApi(review.value.reviewId);
    if (res.data.code !== 0) {
      ElMessage.error(res.data.message || (shouldCancel ? '取消点赞失败' : '点赞失败'));
      return;
    }
    if (shouldCancel) {
      forgetInteraction('like');
      ElMessage.success('已取消点赞');
    } else {
      rememberInteraction('like');
      ElMessage.success('已点赞');
    }
    await loadDetail();
  } catch (error) {
    ElMessage.error(requestErrorMessage(error, liked.value ? '取消点赞失败，请稍后重试' : '点赞失败，请稍后重试'));
  }
};

const favorite = async () => {
  if (!review.value) return;
  if (!ensureCanInteract()) return;
  try {
    const shouldCancel = favorited.value;
    const res = shouldCancel
      ? await unfavoriteReviewApi(review.value.reviewId)
      : await favoriteReviewApi(review.value.reviewId);
    if (res.data.code !== 0) {
      ElMessage.error(res.data.message || (shouldCancel ? '取消收藏失败' : '收藏失败'));
      return;
    }
    if (shouldCancel) {
      forgetInteraction('favorite');
      ElMessage.success('已取消收藏');
    } else {
      rememberInteraction('favorite');
      ElMessage.success('已收藏');
    }
    await loadDetail();
  } catch (error) {
    ElMessage.error(requestErrorMessage(error, favorited.value ? '取消收藏失败，请稍后重试' : '收藏失败，请稍后重试'));
  }
};

const rememberInteraction = (action: StoredInteractionEntry['action']) => {
  if (!review.value) return;
  try {
    const rows = readInteractions();
    const next: StoredInteractionEntry = {
      reviewId: review.value.reviewId,
      movieId: review.value.movieId,
      title: review.value.movieTitle || '影评详情',
      action,
      createdAt: new Date().toISOString()
    };
    localStorage.setItem(
      INTERACTIONS_KEY,
      JSON.stringify([next, ...rows.filter((item) => !(item.reviewId === next.reviewId && item.action === action))].slice(0, 12))
    );
    interactionRows.value = readInteractions();
  } catch (error) {
    console.warn('Failed to persist interaction', error);
  }
};

const forgetInteraction = (action: StoredInteractionEntry['action']) => {
  if (!review.value) return;
  const next = readInteractions().filter((item) => !(item.reviewId === review.value?.reviewId && item.action === action));
  localStorage.setItem(INTERACTIONS_KEY, JSON.stringify(next));
  interactionRows.value = next;
};

const hasRememberedInteraction = (reviewId: number, action: StoredInteractionEntry['action']) =>
  interactionRows.value.some((item) => item.reviewId === reviewId && item.action === action);

const readInteractions = () => {
  try {
    const raw = localStorage.getItem(INTERACTIONS_KEY);
    const parsed = raw ? JSON.parse(raw) : [];
    return Array.isArray(parsed) ? parsed as StoredInteractionEntry[] : [];
  } catch (error) {
    console.warn('Failed to read interactions', error);
    return [];
  }
};

const submitComment = async () => {
  if (!review.value || !commentContent.value.trim()) {
    ElMessage.warning('请先填写评论内容');
    return;
  }
  if (!ensureCanInteract()) return;
  try {
    const res = await createCommentApi({ reviewId: review.value.reviewId, content: commentContent.value.trim() });
    if (res.data.code !== 0) {
      ElMessage.error(res.data.message || '评论发送失败');
      return;
    }
    commentContent.value = '';
    ElMessage.success('评论已发送');
    await loadDetail();
  } catch (error) {
    ElMessage.error(requestErrorMessage(error, '评论发送失败，请稍后重试'));
  }
};

const submitReport = async () => {
  if (!review.value || !reportReason.value.trim()) {
    ElMessage.warning('请填写举报原因');
    return;
  }
  if (!ensureCanInteract()) return;
  if (isOwnReview.value) {
    ElMessage.warning('不能举报自己的影评');
    return;
  }
  try {
    const res = await createReportApi({ targetType: 'REVIEW', targetId: review.value.reviewId, reason: reportReason.value.trim() });
    if (res.data.code !== 0) {
      ElMessage.error(res.data.message || '举报提交失败');
      return;
    }
    reportVisible.value = false;
    reportReason.value = '';
    ElMessage.success('举报已提交');
  } catch (error) {
    ElMessage.error(requestErrorMessage(error, '举报提交失败，请稍后重试'));
  }
};

const ensureCanInteract = () => {
  if (canInteract.value) {
    return true;
  }
  ElMessage.warning(interactionHint.value || '当前影评暂不能互动');
  return false;
};

const requestErrorMessage = (error: unknown, fallback: string) => {
  const responseMessage = (error as { response?: { data?: { message?: string } } }).response?.data?.message;
  return responseMessage || fallback;
};

onMounted(() => {
  interactionRows.value = readInteractions();
  void loadDetail();
});
</script>

<style scoped>
.review-detail {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.detail-card,
.comment-card {
  padding: 28px;
}

.detail-head {
  display: flex;
  justify-content: space-between;
  gap: 18px;
}

.detail-head h1 {
  margin: 16px 0 8px;
  font-size: clamp(34px, 6vw, 68px);
}

.detail-head p {
  color: rgba(248,251,255,0.7);
}

.review-paper {
  margin-top: 20px;
  border-radius: 18px;
  padding: 28px;
  color: var(--paper-ink);
  background: linear-gradient(#fff8df, #fff1bd);
  line-height: 2;
  white-space: pre-wrap;
}

.review-paper.spoiler {
  background: linear-gradient(#ffe4d6, #fff4c1);
}

.spoiler-strip {
  margin-bottom: 14px;
  border-radius: 6px;
  padding: 8px 10px;
  color: #fff7ed;
  background: repeating-linear-gradient(45deg, #991b1b 0 12px, #7f1d1d 12px 24px);
  font-weight: 900;
}

.action-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 18px;
}

.action-hint {
  color: #8a6a3d;
  font-size: 13px;
  font-weight: 800;
}

.compact {
  margin-top: 0;
}

.comment-editor {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 12px;
  align-items: end;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: 18px;
}

.comment-item {
  border: 1px solid rgba(255,255,255,0.12);
  border-radius: 14px;
  padding: 14px;
  background: rgba(255,255,255,0.06);
}

.comment-item p {
  color: rgba(248,251,255,0.78);
  line-height: 1.7;
}

.comment-item span {
  color: rgba(248,251,255,0.48);
  font-size: 13px;
}
</style>
