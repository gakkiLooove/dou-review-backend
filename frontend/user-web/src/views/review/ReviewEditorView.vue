<template>
  <div class="dream-editor page-shell">
    <PageBackButton label="返回上一层" :fallback="editorFallback" />
    <section class="workbench dream-panel">
      <div class="bench-title">
        <span class="kicker">REVIEW DESK</span>
        <h1>写影评</h1>
        <p>记录电影里的镜头、情绪和观点，发布后进入审核流程。</p>
      </div>
      <button class="primary-dream" @click="submitReview">提交影评</button>
    </section>

    <section class="editor-grid">
      <el-form class="manuscript" label-position="top">
        <div class="paper-holes" />
        <el-form-item label="选择电影">
          <el-select v-model="form.movieId" filterable>
            <el-option v-for="movie in movies" :key="movie.id" :label="movie.title" :value="movie.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="影评标题">
          <el-input v-model="form.title" maxlength="36" show-word-limit placeholder="给这篇影评起一个清楚的标题" />
        </el-form-item>
        <el-form-item label="电影评分">
          <el-rate v-model="form.rating" :max="10" show-score />
        </el-form-item>
        <el-form-item label="情绪标签">
          <div class="paint-box">
            <button
              v-for="emotion in emotionOptions"
              :key="emotion.key"
              type="button"
              :class="{ active: form.emotions.includes(emotion.label) }"
              :style="{ '--paint': emotion.tone }"
              @click="toggleEmotion(emotion.label)"
            >
              {{ emotion.label }}
            </button>
          </div>
        </el-form-item>
        <el-form-item label="影评正文">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="12"
            maxlength="1800"
            show-word-limit
            placeholder="可以从一个具体镜头写起：人物、声音、画面、情绪，以及你为什么推荐或不推荐。"
          />
        </el-form-item>
        <div class="switch-row">
          <el-switch v-model="form.spoiler" active-text="包含剧透" inactive-text="无剧透" />
          <el-radio-group v-model="form.visibility">
            <el-radio-button label="公开" />
            <el-radio-button label="仅关注者" />
            <el-radio-button label="草稿" />
          </el-radio-group>
        </div>
      </el-form>

      <aside class="preview-stack">
        <div class="ticket preview-ticket">
          <span class="stub">SCREENING PREVIEW</span>
          <div class="preview-cover">
            <img :src="selectedMovie.poster" :alt="selectedMovie.title" />
            <div>
            <small>{{ selectedMovie.emotionLabel }} / {{ selectedMovie.year }}</small>
              <h3>{{ selectedMovie.title }}</h3>
              <strong>★ {{ form.rating || selectedMovie.rating }}</strong>
            </div>
          </div>
          <h2>{{ form.title || '未命名影评' }}</h2>
          <div v-if="form.spoiler" class="spoiler-strip">SPOILER SEALED</div>
          <p>{{ form.content || '放映预览会在这里生成。它应该像一张带着折痕的票，而不是普通表单预览。' }}</p>
        </div>

        <div class="dream-panel ai-assist-card">
          <div>
            <span class="stub dark">智能助手</span>
            <h3>AI 影评助手</h3>
            <p>生成提纲、标题建议、润色正文，并检查剧透和敏感风险。生成内容不会自动发布，只会辅助你修改草稿。</p>
          </div>
          <div class="assist-actions">
            <button :class="{ active: activeAssistType === 'OUTLINE' }" :disabled="aiLoading" @click="runAiAssist('OUTLINE')">生成提纲</button>
            <button :class="{ active: activeAssistType === 'TITLE' }" :disabled="aiLoading" @click="runAiAssist('TITLE')">标题建议</button>
            <button :class="{ active: activeAssistType === 'POLISH' }" :disabled="aiLoading || form.content.length < 20" @click="runAiAssist('POLISH')">润色表达</button>
            <button :class="{ active: activeAssistType === 'RISK' }" :disabled="aiLoading || form.content.length < 20" @click="runAiAssist('RISK')">风险检查</button>
          </div>
          <el-skeleton v-if="aiLoading" :rows="3" animated />
          <div v-if="aiAssist" class="assist-result">
            <div class="assist-state" :class="{ degraded: !aiAssist.aiAvailable }">
              <strong>{{ activeAssistLabel }}</strong>
              <span>{{ aiAssistStatus }}</span>
            </div>
            <div v-if="aiAssist.titleSuggestions.length">
              <strong>标题建议</strong>
              <button v-for="item in aiAssist.titleSuggestions" :key="item" @click="applyTitle(item)">{{ item }}</button>
            </div>
            <div v-if="aiAssist.outline.length">
              <strong>写作提纲</strong>
              <ol>
                <li v-for="item in aiAssist.outline" :key="item">{{ item }}</li>
              </ol>
              <button @click="applyOutline">使用提纲起草正文</button>
            </div>
            <div v-if="aiAssist.polishedContent" class="polish-box">
              <strong>润色版本</strong>
              <p>{{ aiAssist.polishedContent }}</p>
              <button @click="applyPolish">应用润色文本</button>
            </div>
            <div v-if="aiAssist.riskTips.length" class="risk-box">
              <strong>风险提示</strong>
              <span v-for="item in aiAssist.riskTips" :key="item">{{ item }}</span>
            </div>
          </div>
        </div>

        <div class="dream-panel check-card">
          <h3>放映前检查</h3>
          <div v-for="item in checks" :key="item.label" class="check-row">
            <span :class="{ pass: item.pass }">{{ item.pass ? '亮灯' : '待亮' }}</span>
            <p>{{ item.label }}</p>
          </div>
          <div class="inspiration">
            <strong>灵感提示</strong>
            <p>{{ inspiration }}</p>
          </div>
        </div>
      </aside>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { useRoute, useRouter } from 'vue-router';
import PageBackButton from '@/components/PageBackButton.vue';
import { queryMoviesApi } from '@/api/modules/movie';
import { createReviewApi } from '@/api/modules/review';
import { reviewAssistApi } from '@/api/modules/ai';
import type { MovieListItemVO, ReviewAssistVO } from '@/api/types';
import { fallbackMovie, movieEmotionLabel, movieYear, posterForMovie } from '@/utils/moviePresentation';

interface EmotionOption {
  key: string;
  label: string;
  tone: string;
}
interface MovieOption {
  id: number;
  title: string;
  poster: string;
  emotionLabel: string;
  year: string;
  rating: number;
}
interface StoredReviewEntry {
  reviewId: number;
  movieId: number;
  movieTitle: string;
  title: string;
  rating: number;
  status: string;
  createdAt: string;
}

const route = useRoute();
const router = useRouter();
const movieRows = ref<MovieListItemVO[]>([]);
const aiLoading = ref(false);
const aiAssist = ref<ReviewAssistVO | null>(null);
const activeAssistType = ref<'OUTLINE' | 'POLISH' | 'TITLE' | 'RISK'>('OUTLINE');
const RECENT_REVIEWS_KEY = 'dou-review-user-recent-reviews';
const emotionOptions: EmotionOption[] = [
  { key: 'heal', label: '治愈', tone: '#3fbf8f' },
  { key: 'burn', label: '热血', tone: '#f25f4c' },
  { key: 'tense', label: '紧张', tone: '#ef4444' },
  { key: 'heavy', label: '压抑', tone: '#475569' },
  { key: 'romance', label: '浪漫', tone: '#ed6ea0' },
  { key: 'absurd', label: '荒诞', tone: '#8b5cf6' },
  { key: 'thoughtful', label: '思辨', tone: '#2563eb' },
  { key: 'shock', label: '震撼', tone: '#f59e0b' },
  { key: 'warm', label: '温暖', tone: '#16a34a' },
  { key: 'black-humor', label: '黑色幽默', tone: '#334155' }
];

const form = reactive({
  movieId: Number(route.query.movieId ?? 1),
  title: '',
  rating: 8,
  emotions: [] as string[],
  content: '',
  spoiler: false,
  visibility: '公开'
});

const movies = computed<MovieOption[]>(() => (movieRows.value.length ? movieRows.value : [fallbackMovie]).map((movie) => ({
  id: movie.id,
  title: movie.title,
  poster: posterForMovie(movie),
  emotionLabel: movieEmotionLabel(movie),
  year: movieYear(movie),
  rating: movie.score ?? 0
})));
const selectedMovie = computed(() => movies.value.find((movie) => movie.id === form.movieId) ?? movies.value[0]);
const editorFallback = computed(() => (form.movieId ? `/movies/${form.movieId}` : '/movies'));
const checks = computed(() => [
  { label: '标题清楚表达观点', pass: form.title.length >= 8 },
  { label: '正文有足够细节支撑判断', pass: form.content.length >= 80 },
  { label: '至少选择一种观影情绪', pass: form.emotions.length > 0 },
  { label: '剧透封条状态已确认', pass: true }
]);
const inspiration = computed(() => {
  const emotion = form.emotions[0] || selectedMovie.value.emotionLabel;
  return `试着从“${emotion}”出发，写一个具体镜头，再写它为什么值得被记住。`;
});
const assistTypeNames = {
  OUTLINE: '生成提纲',
  TITLE: '标题建议',
  POLISH: '润色表达',
  RISK: '风险检查'
};
const activeAssistLabel = computed(() => assistTypeNames[activeAssistType.value]);
const aiAssistStatus = computed(() => {
  if (!aiAssist.value) return '';
  if (aiAssist.value.aiAvailable) {
    return '已生成建议，内容不会自动发布。';
  }
  return '智能生成响应较慢，当前展示站内写作建议，写影评流程不受影响。';
});

const toggleEmotion = (label: string) => {
  const index = form.emotions.indexOf(label);
  if (index >= 0) {
    form.emotions.splice(index, 1);
    return;
  }
  form.emotions.push(label);
};

const runAiAssist = async (assistType: 'OUTLINE' | 'POLISH' | 'TITLE' | 'RISK') => {
  if (!form.movieId) {
    ElMessage.warning('请先选择电影');
    return;
  }
  try {
    activeAssistType.value = assistType;
    aiLoading.value = true;
    const { data } = await reviewAssistApi({
      movieId: form.movieId,
      rating: form.rating,
      draftContent: [
        form.title ? `标题：${form.title}` : '',
        form.emotions.length ? `情绪：${form.emotions.join('、')}` : '',
        form.content
      ].filter(Boolean).join('\n'),
      assistType
    });
    if (data.code !== 0 || !data.data) {
      ElMessage.error(data.message || '智能助手生成失败');
      return;
    }
    aiAssist.value = data.data;
    if (!data.data.aiAvailable) {
      ElMessage.warning('智能生成响应较慢，已展示站内建议');
    }
  } catch (error) {
    console.error(error);
    ElMessage.error('智能助手响应较慢，请稍后再试');
  } finally {
    aiLoading.value = false;
  }
};

const applyTitle = (title: string) => {
  form.title = title.slice(0, 36);
  ElMessage.success('标题已应用');
};

const applyOutline = () => {
  if (!aiAssist.value?.outline.length) return;
  const outlineText = aiAssist.value.outline.map((item, index) => `${index + 1}. ${item}`).join('\n');
  const next = `写作提纲：\n${outlineText}`;
  form.content = form.content.trim() ? `${form.content.trim()}\n\n${next}` : next;
  ElMessage.success('提纲已加入正文');
};

const applyPolish = () => {
  if (!aiAssist.value?.polishedContent) return;
  form.content = aiAssist.value.polishedContent;
  ElMessage.success('润色文本已应用到正文');
};

const submitReview = async () => {
  if (!form.movieId) {
    ElMessage.warning('请先选择电影');
    return;
  }
  if (form.content.length < 20) {
    ElMessage.warning('正文至少写 20 个字');
    return;
  }
  const decoratedContent = [
    form.title ? `《${form.title}》` : '',
    form.emotions.length ? `情绪：${form.emotions.join('、')}` : '',
    `可见性：${form.visibility}`,
    form.content
  ].filter(Boolean).join('\n\n');
  const res = await createReviewApi({
    movieId: form.movieId,
    rating: form.rating,
    content: decoratedContent,
    spoiler: form.spoiler
  });
  if (res.data.code !== 0 || !res.data.data) {
    ElMessage.error(res.data.message || '投递失败');
    return;
  }
  rememberSubmittedReview(res.data.data.reviewId);
  ElMessage.success('影评已提交，等待后台审核');
  await router.push(`/reviews/${res.data.data.reviewId}`);
};

const rememberSubmittedReview = (reviewId: number) => {
  try {
    const raw = localStorage.getItem(RECENT_REVIEWS_KEY);
    const rows = raw ? JSON.parse(raw) as StoredReviewEntry[] : [];
    const next: StoredReviewEntry = {
      reviewId,
      movieId: form.movieId,
      movieTitle: selectedMovie.value.title,
      title: form.title || selectedMovie.value.title,
      rating: form.rating,
      status: '待审核',
      createdAt: new Date().toISOString()
    };
    localStorage.setItem(RECENT_REVIEWS_KEY, JSON.stringify([next, ...rows.filter((item) => item.reviewId !== reviewId)].slice(0, 8)));
  } catch (error) {
    console.warn('Failed to persist recent review', error);
  }
};

onMounted(async () => {
  const res = await queryMoviesApi({ pageNo: 1, pageSize: 50, sortBy: 'score' });
  if (res.data.code === 0 && res.data.data) {
    movieRows.value = res.data.data.records;
    if (!movieRows.value.some((movie) => movie.id === form.movieId)) {
      form.movieId = movieRows.value[0]?.id ?? 0;
    }
  }
});
</script>

<style scoped>
.dream-editor {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.workbench {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
  padding: 36px;
  background: linear-gradient(135deg, rgba(255,255,255,0.96), rgba(240,238,232,0.9));
}

.bench-title h1 {
  margin: 18px 0 10px;
  font-size: clamp(48px, 8vw, 96px);
  line-height: 0.9;
}

.bench-title p {
  max-width: 660px;
  color: var(--dr-muted);
  line-height: 1.8;
}

.kicker {
  color: var(--dr-accent);
  font-weight: 900;
  letter-spacing: 2px;
}

.primary-dream {
  border: 0;
  border-radius: 999px;
  padding: 14px 20px;
  color: #fff;
  background: var(--dr-ink);
  cursor: pointer;
  font-weight: 900;
}

.editor-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 400px;
  gap: 22px;
}

.manuscript {
  position: relative;
  overflow: hidden;
  border-radius: 22px;
  padding: 34px 26px 26px 58px;
  color: var(--dr-ink);
  background: rgba(255,255,255,0.88);
  box-shadow: var(--dr-shadow-soft);
}

.paper-holes {
  position: absolute;
  top: 0;
  bottom: 0;
  left: 20px;
  width: 14px;
  background: radial-gradient(circle, rgba(18,20,23,0.18) 0 5px, transparent 6px) center 24px / 14px 46px repeat-y;
}

.paint-box {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.paint-box button {
  border: 1px solid color-mix(in srgb, var(--paint) 42%, #d1d5db);
  border-radius: 999px;
  padding: 10px 14px;
  color: #101418;
  background: color-mix(in srgb, var(--paint) 11%, #fff);
  cursor: pointer;
  font-weight: 900;
  box-shadow: 0 8px 18px rgba(15,17,21,0.05);
}

.paint-box button.active {
  border-color: color-mix(in srgb, var(--paint) 72%, #111);
  color: #08111f;
  background: color-mix(in srgb, var(--paint) 34%, #fff);
}

.switch-row {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  gap: 16px;
}

.preview-stack {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.preview-ticket {
  padding: 24px;
}

.stub {
  display: inline-flex;
  margin-bottom: 14px;
  border-radius: 999px;
  padding: 6px 10px;
  color: #090814;
  background: #fde68a;
  font-size: 12px;
  font-weight: 900;
}

.stub.dark {
  color: #fff;
  background: var(--dr-ink);
}

.preview-cover {
  display: grid;
  grid-template-columns: 110px 1fr;
  gap: 14px;
  align-items: center;
}

.preview-cover img {
  width: 110px;
  height: 148px;
  border-radius: 12px;
  object-fit: cover;
}

.preview-cover h3,
.preview-ticket h2 {
  margin: 10px 0;
}

.preview-ticket p {
  line-height: 1.8;
  white-space: pre-wrap;
}

.spoiler-strip {
  margin: 12px 0;
  border-radius: 6px;
  padding: 8px 10px;
  color: #fff7ed;
  background: repeating-linear-gradient(45deg, #991b1b 0 12px, #7f1d1d 12px 24px);
  font-weight: 900;
  letter-spacing: 2px;
}

.check-card {
  padding: 22px;
}

.ai-assist-card {
  display: grid;
  gap: 16px;
  padding: 22px;
}

.ai-assist-card h3 {
  margin: 10px 0 8px;
  color: var(--dr-ink);
  font-size: 22px;
}

.ai-assist-card p {
  margin: 0;
  color: var(--dr-muted);
  line-height: 1.7;
}

.assist-actions {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

.assist-actions button,
.assist-result button {
  border: 1px solid rgba(18,20,23,0.12);
  border-radius: 999px;
  padding: 10px 12px;
  color: var(--dr-ink);
  background: #fff;
  cursor: pointer;
  font-weight: 900;
}

.assist-actions button:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.assist-actions button.active {
  color: #fff;
  background: var(--dr-ink);
}

.assist-result {
  display: grid;
  gap: 16px;
  max-height: 360px;
  overflow-y: auto;
  border: 1px solid rgba(18,20,23,0.08);
  border-radius: 16px;
  padding: 14px;
  background: rgba(255,255,255,0.62);
  overscroll-behavior: contain;
}

.assist-state {
  border: 1px solid rgba(34,197,94,0.2);
  border-radius: 14px;
  padding: 12px;
  color: #14532d;
  background: #ecfdf3;
}

.assist-state.degraded {
  border-color: rgba(199,165,109,0.3);
  color: #5b3b00;
  background: #fff6dd;
}

.assist-state span {
  color: inherit;
  line-height: 1.6;
}

.assist-result > div {
  display: grid;
  gap: 9px;
  border-top: 1px solid rgba(18,20,23,0.08);
  padding-top: 14px;
}

.assist-result > div:first-child {
  border-top: 0;
  padding-top: 0;
}

.assist-result strong {
  color: var(--dr-ink);
}

.assist-result ol {
  margin: 0;
  padding-left: 20px;
  color: var(--dr-muted);
  line-height: 1.7;
}

.polish-box p {
  max-height: 220px;
  overflow-y: auto;
  border-radius: 14px;
  padding: 14px;
  background: rgba(18,20,23,0.04);
  white-space: pre-wrap;
  overscroll-behavior: contain;
}

.risk-box span {
  border-radius: 999px;
  padding: 8px 10px;
  color: #5b3b00;
  background: #f5ead3;
  font-size: 12px;
  font-weight: 800;
}

.check-card h3 {
  margin: 0 0 14px;
}

.check-row {
  display: grid;
  grid-template-columns: 58px 1fr;
  gap: 12px;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid rgba(18,20,23,0.08);
}

.check-row span {
  border-radius: 999px;
  padding: 5px 8px;
  color: #090814;
  background: #94a3b8;
  font-size: 12px;
  font-weight: 900;
}

.check-row span.pass {
  background: #86efac;
  box-shadow: 0 0 20px rgba(134,239,172,0.35);
}

.check-row p,
.inspiration p {
  margin: 0;
  color: var(--dr-muted);
  line-height: 1.6;
}

.inspiration {
  margin-top: 18px;
  border: 1px solid rgba(199,165,109,0.28);
  border-radius: 16px;
  padding: 16px;
  background: #f5ead3;
}

.inspiration strong {
  color: var(--dr-ink);
}

@media (max-width: 900px) {
  .workbench,
  .editor-grid {
    grid-template-columns: 1fr;
  }

  .workbench {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
