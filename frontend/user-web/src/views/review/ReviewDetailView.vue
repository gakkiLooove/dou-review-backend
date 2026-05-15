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
          <el-button type="primary" plain @click="like">点赞 {{ review.likeCount }}</el-button>
          <el-button type="warning" plain @click="favorite">收藏 {{ review.favoriteCount }}</el-button>
          <el-button type="danger" plain @click="reportVisible = true">举报</el-button>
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
        <el-input v-model="commentContent" type="textarea" :rows="3" placeholder="写下你的离场回声" />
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
import { onMounted, ref } from 'vue';
import { useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import PageBackButton from '@/components/PageBackButton.vue';
import { createCommentApi, getReviewDetailApi, queryCommentsApi } from '@/api/modules/review';
import { favoriteReviewApi, likeReviewApi } from '@/api/modules/interaction';
import { createReportApi } from '@/api/modules/report';
import type { CommentVO, ReviewDetailVO } from '@/api/types';

interface StoredInteractionEntry {
  reviewId: number;
  movieId: number;
  title: string;
  action: 'like' | 'favorite';
  createdAt: string;
}

const route = useRoute();
const review = ref<ReviewDetailVO | null>(null);
const comments = ref<CommentVO[]>([]);
const loading = ref(false);
const commentContent = ref('');
const reportVisible = ref(false);
const reportReason = ref('');
const INTERACTIONS_KEY = 'dou-review-user-interactions';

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
    review.value = detailRes.data.code === 0 ? detailRes.data.data : null;
    comments.value = commentRes.data.code === 0 && commentRes.data.data ? commentRes.data.data : [];
  } finally {
    loading.value = false;
  }
};

const like = async () => {
  if (!review.value) return;
  const res = await likeReviewApi(review.value.reviewId);
  if (res.data.code === 0) {
    rememberInteraction('like');
    ElMessage.success('已点赞');
    await loadDetail();
  }
};

const favorite = async () => {
  if (!review.value) return;
  const res = await favoriteReviewApi(review.value.reviewId);
  if (res.data.code === 0) {
    rememberInteraction('favorite');
    ElMessage.success('已收藏');
    await loadDetail();
  }
};

const rememberInteraction = (action: StoredInteractionEntry['action']) => {
  if (!review.value) return;
  try {
    const raw = localStorage.getItem(INTERACTIONS_KEY);
    const rows = raw ? JSON.parse(raw) as StoredInteractionEntry[] : [];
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
  } catch (error) {
    console.warn('Failed to persist interaction', error);
  }
};

const submitComment = async () => {
  if (!review.value || !commentContent.value.trim()) {
    ElMessage.warning('请先填写评论内容');
    return;
  }
  const res = await createCommentApi({ reviewId: review.value.reviewId, content: commentContent.value.trim() });
  if (res.data.code === 0) {
    commentContent.value = '';
    ElMessage.success('评论已发送');
    await loadDetail();
  }
};

const submitReport = async () => {
  if (!review.value || !reportReason.value.trim()) {
    ElMessage.warning('请填写举报原因');
    return;
  }
  const res = await createReportApi({ targetType: 'REVIEW', targetId: review.value.reviewId, reason: reportReason.value.trim() });
  if (res.data.code === 0) {
    reportVisible.value = false;
    reportReason.value = '';
    ElMessage.success('举报已提交');
  }
};

onMounted(loadDetail);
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
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 18px;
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
