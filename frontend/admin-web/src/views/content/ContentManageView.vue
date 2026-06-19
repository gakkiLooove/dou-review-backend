<template>
  <div class="admin-page">
    <div class="admin-title">
      <div>
        <h1>内容管理</h1>
        <p>维护电影资料、情绪标签、推荐位和上下架状态</p>
      </div>
      <div class="title-actions">
        <el-input v-model="keyword" placeholder="搜索电影" clearable @keyup.enter="loadMovies" />
        <el-select v-model="statusFilter" placeholder="状态" style="width: 120px" @change="loadMovies">
          <el-option label="全部" :value="undefined" />
          <el-option label="已上架" :value="1" />
          <el-option label="已下架" :value="0" />
        </el-select>
        <el-select v-model="importLimit" style="width: 116px">
          <el-option label="Top 100" :value="100" />
          <el-option label="Top 250" :value="250" />
        </el-select>
        <el-button :loading="importing" @click="importTmdbTopRated">导入 TMDb</el-button>
        <el-button type="primary" @click="openCreate">新增电影</el-button>
      </div>
    </div>

    <section v-loading="loading" class="content-grid">
      <article v-for="movie in movies" :key="movie.id" class="movie-admin-card admin-card">
        <img :src="posterForMovie(movie)" :alt="movie.title" />
        <div>
          <div class="topline">
            <div class="tag-row">
              <el-tag :type="movie.status === 1 ? 'success' : 'info'">{{ movie.status === 1 ? '已上架' : '已下架' }}</el-tag>
              <el-tag v-if="movie.sourceProvider" type="warning" effect="plain">
                {{ movie.sourceProvider }}{{ movie.sourceRank ? ` #${movie.sourceRank}` : '' }}
              </el-tag>
            </div>
            <strong>{{ movie.score?.toFixed(1) ?? '0.0' }}</strong>
          </div>
          <h2>{{ movie.title }}</h2>
          <p>{{ movie.categories.join(' / ') || '未分类' }} · {{ movieYear(movie.releaseDate) }} · {{ movie.tags.slice(0, 3).join(' / ') || '暂无标签' }}</p>
          <p class="summary">{{ movie.summary || '暂无简介' }}</p>
          <div class="ops">
            <el-button size="small" @click="openEdit(movie.id)">编辑</el-button>
            <el-button size="small" :type="movie.status === 1 ? 'warning' : 'success'" plain @click="toggleStatus(movie)">
              {{ movie.status === 1 ? '下架' : '上架' }}
            </el-button>
          </div>
        </div>
      </article>

      <el-empty v-if="!loading && movies.length === 0" description="暂无电影数据" />
    </section>

    <div class="pager">
      <el-pagination
        v-model:current-page="pageNo"
        v-model:page-size="pageSize"
        layout="prev, pager, next, total"
        :total="total"
        @current-change="loadMovies"
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑电影' : '新增电影'" width="720px">
      <el-form label-position="top">
        <el-form-item label="电影名称">
          <el-input v-model="form.title" placeholder="请输入电影名称" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.summary" type="textarea" :rows="4" placeholder="请输入电影简介" />
        </el-form-item>
        <div class="form-grid">
          <el-form-item label="原始片名">
            <el-input v-model="form.originalTitle" placeholder="外文原名或原始标题" />
          </el-form-item>
          <el-form-item label="原始语言">
            <el-input v-model="form.originalLanguage" maxlength="16" placeholder="例如 en / ja / zh" />
          </el-form-item>
        </div>
        <el-form-item label="海报路径">
          <el-input v-model="form.posterPath" placeholder="/poster.jpg 或完整图片 URL" />
        </el-form-item>
        <el-form-item label="背景图路径">
          <el-input v-model="form.backdropPath" placeholder="/backdrop.jpg 或完整图片 URL" />
        </el-form-item>
        <div class="form-grid">
          <el-form-item label="上映日期">
            <el-date-picker v-model="form.releaseDate" value-format="YYYY-MM-DD" type="date" placeholder="选择日期" />
          </el-form-item>
          <el-form-item label="片长（分钟）">
            <el-input-number v-model="form.durationMinutes" :min="1" :max="400" />
          </el-form-item>
          <el-form-item label="评分">
            <el-input-number v-model="form.score" :min="0" :max="10" :precision="1" :step="0.1" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="form.status">
              <el-option label="已上架" :value="1" />
              <el-option label="已下架" :value="0" />
            </el-select>
          </el-form-item>
        </div>
        <div class="form-grid">
          <el-form-item label="来源平台">
            <el-input v-model="form.sourceProvider" placeholder="例如 TMDB" />
          </el-form-item>
          <el-form-item label="来源 ID">
            <el-input v-model="form.sourceId" placeholder="TMDb movie id" />
          </el-form-item>
          <el-form-item label="来源排名">
            <el-input-number v-model="form.sourceRank" :min="1" :max="10000" />
          </el-form-item>
          <el-form-item label="评分人数">
            <el-input-number v-model="form.voteCount" :min="0" />
          </el-form-item>
        </div>
        <el-form-item label="来源链接">
          <el-input v-model="form.sourceUrl" placeholder="https://www.themoviedb.org/movie/..." />
        </el-form-item>
        <el-form-item label="分类（用逗号分隔）">
          <el-input v-model="form.categoriesText" placeholder="剧情, 科幻, 治愈" />
        </el-form-item>
        <el-form-item label="标签（用逗号分隔）">
          <el-input v-model="form.tagsText" placeholder="剧情, 家庭, 成长" />
        </el-form-item>
        <el-form-item label="导演（用逗号分隔）">
          <el-input v-model="form.directorsText" placeholder="导演姓名" />
        </el-form-item>
        <el-form-item label="主演（用逗号分隔）">
          <el-input v-model="form.actorsText" placeholder="主演姓名" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveMovie">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import {
  createMovieApi,
  getAdminMovieDetailApi,
  importTmdbTopRatedApi,
  queryAdminMoviesApi,
  updateMovieApi,
  updateMovieStatusApi
} from '@/api/modules/admin';
import type { MovieDetailVO, MovieListItemVO, MovieUpsertDTO } from '@/api/types';
import { movieYear, posterForMovie } from '@/utils/moviePresentation';

interface MovieForm {
  title: string;
  originalTitle: string;
  originalLanguage: string;
  summary: string;
  posterPath: string;
  backdropPath: string;
  releaseDate: string | null;
  durationMinutes: number | null;
  score: number;
  status: number;
  sourceProvider: string;
  sourceId: string;
  sourceUrl: string;
  sourceRank: number | null;
  voteCount: number | null;
  categoriesText: string;
  tagsText: string;
  directorsText: string;
  actorsText: string;
}

const movies = ref<MovieListItemVO[]>([]);
const loading = ref(false);
const saving = ref(false);
const importing = ref(false);
const keyword = ref('');
const statusFilter = ref<number | undefined>();
const importLimit = ref<100 | 250>(250);
const pageNo = ref(1);
const pageSize = ref(9);
const total = ref(0);
const dialogVisible = ref(false);
const editingId = ref<number | null>(null);

const form = reactive<MovieForm>({
  title: '',
  originalTitle: '',
  originalLanguage: '',
  summary: '',
  posterPath: '',
  backdropPath: '',
  releaseDate: null,
  durationMinutes: 120,
  score: 0,
  status: 1,
  sourceProvider: '',
  sourceId: '',
  sourceUrl: '',
  sourceRank: null,
  voteCount: null,
  categoriesText: '',
  tagsText: '',
  directorsText: '',
  actorsText: ''
});

const splitText = (value: string) => value
  .split(/[,，]/)
  .map((item) => item.trim())
  .filter(Boolean);

const resetForm = () => {
  editingId.value = null;
  Object.assign(form, {
    title: '',
    originalTitle: '',
    originalLanguage: '',
    summary: '',
    posterPath: '',
    backdropPath: '',
    releaseDate: null,
    durationMinutes: 120,
    score: 0,
    status: 1,
    sourceProvider: '',
    sourceId: '',
    sourceUrl: '',
    sourceRank: null,
    voteCount: null,
    categoriesText: '',
    tagsText: '',
    directorsText: '',
    actorsText: ''
  });
};

const fillForm = (movie: MovieDetailVO) => {
  editingId.value = movie.id;
  Object.assign(form, {
    title: movie.title,
    originalTitle: movie.originalTitle ?? '',
    originalLanguage: movie.originalLanguage ?? '',
    summary: movie.summary ?? '',
    posterPath: movie.posterPath ?? '',
    backdropPath: movie.backdropPath ?? '',
    releaseDate: movie.releaseDate,
    durationMinutes: movie.durationMinutes ?? 120,
    score: movie.score ?? 0,
    status: movie.status,
    sourceProvider: movie.sourceProvider ?? '',
    sourceId: movie.sourceId ?? '',
    sourceUrl: movie.sourceUrl ?? '',
    sourceRank: movie.sourceRank,
    voteCount: movie.voteCount,
    categoriesText: movie.categories.join(', '),
    tagsText: movie.tags.join(', '),
    directorsText: movie.directors.join(', '),
    actorsText: movie.actors.join(', ')
  });
};

const emptyToNull = (value: string) => {
  const trimmed = value.trim();
  return trimmed ? trimmed : null;
};

const toPayload = (): MovieUpsertDTO => ({
  title: form.title.trim(),
  originalTitle: emptyToNull(form.originalTitle),
  originalLanguage: emptyToNull(form.originalLanguage),
  summary: form.summary.trim(),
  posterPath: emptyToNull(form.posterPath),
  backdropPath: emptyToNull(form.backdropPath),
  releaseDate: form.releaseDate,
  durationMinutes: form.durationMinutes,
  score: form.score,
  status: form.status,
  sourceProvider: emptyToNull(form.sourceProvider),
  sourceId: emptyToNull(form.sourceId),
  sourceUrl: emptyToNull(form.sourceUrl),
  sourceRank: form.sourceRank,
  voteCount: form.voteCount,
  categories: splitText(form.categoriesText),
  tags: splitText(form.tagsText),
  directors: splitText(form.directorsText),
  actors: splitText(form.actorsText)
});

const loadMovies = async () => {
  try {
    loading.value = true;
    const { data } = await queryAdminMoviesApi({
      pageNo: pageNo.value,
      pageSize: pageSize.value,
      keyword: keyword.value || undefined,
      status: statusFilter.value
    });
    movies.value = data.data.records;
    total.value = data.data.total;
  } catch (error) {
    console.error(error);
    ElMessage.error('电影列表加载失败');
  } finally {
    loading.value = false;
  }
};

const importTmdbTopRated = async () => {
  try {
    importing.value = true;
    const { data } = await importTmdbTopRatedApi({ limit: importLimit.value, language: 'zh-CN' });
    const result = data.data;
    ElMessage.success(`TMDb 导入完成：新增 ${result.added}，更新 ${result.updated}，跳过 ${result.skipped}`);
    if (result.failures.length) {
      console.warn('TMDb import failures', result.failures);
    }
    await loadMovies();
  } catch (error) {
    console.error(error);
    ElMessage.error('TMDb 导入失败，请检查后端 TMDB_READ_ACCESS_TOKEN 配置');
  } finally {
    importing.value = false;
  }
};

const openCreate = () => {
  resetForm();
  dialogVisible.value = true;
};

const openEdit = async (movieId: number) => {
  try {
    const { data } = await getAdminMovieDetailApi(movieId);
    fillForm(data.data);
    dialogVisible.value = true;
  } catch (error) {
    console.error(error);
    ElMessage.error('电影详情加载失败');
  }
};

const saveMovie = async () => {
  if (!form.title.trim()) {
    ElMessage.warning('请填写电影名称');
    return;
  }
  try {
    saving.value = true;
    const payload = toPayload();
    if (editingId.value) {
      await updateMovieApi(editingId.value, payload);
    } else {
      await createMovieApi(payload);
    }
    ElMessage.success('电影资料已保存');
    dialogVisible.value = false;
    await loadMovies();
  } catch (error) {
    console.error(error);
    ElMessage.error('电影资料保存失败');
  } finally {
    saving.value = false;
  }
};

const toggleStatus = async (movie: MovieListItemVO) => {
  const nextStatus = movie.status === 1 ? 0 : 1;
  try {
    await updateMovieStatusApi(movie.id, nextStatus);
    ElMessage.success(nextStatus === 1 ? '电影已上架' : '电影已下架');
    await loadMovies();
  } catch (error) {
    console.error(error);
    ElMessage.error('状态更新失败');
  }
};

onMounted(loadMovies);
</script>

<style scoped>
.title-actions {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 10px;
}

.title-actions .el-input {
  width: 220px;
}

.content-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
  min-height: 260px;
}

.movie-admin-card {
  display: grid;
  grid-template-columns: 120px 1fr;
  gap: 16px;
  padding: 16px;
}

.movie-admin-card img {
  width: 120px;
  height: 160px;
  border-radius: 8px;
  object-fit: cover;
}

.topline,
.ops {
  display: flex;
  align-items: center;
  gap: 8px;
  justify-content: space-between;
}

.tag-row {
  display: inline-flex;
  flex-wrap: wrap;
  gap: 6px;
}

.topline strong {
  color: #b54708;
  font-size: 22px;
}

.movie-admin-card h2 {
  margin: 14px 0 8px;
  font-size: 18px;
}

.movie-admin-card p {
  color: #667085;
  line-height: 1.6;
}

.summary {
  display: -webkit-box;
  overflow: hidden;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.ops {
  flex-wrap: wrap;
  justify-content: flex-start;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 22px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

@media (max-width: 1100px) {
  .content-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 720px) {
  .content-grid,
  .form-grid {
    grid-template-columns: 1fr;
  }

  .title-actions {
    justify-content: flex-start;
  }
}
</style>
