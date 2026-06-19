<template>
  <div class="about-page page-shell">
    <section class="source-panel dream-panel">
      <span class="kicker">DATA SOURCE</span>
      <h1>数据来源</h1>
      <p>
        站内电影榜单与海报数据来自 TMDb Top Rated 接口。项目仅用于毕业设计展示与非商业学习，
        电影详情页保留来源链接，海报通过 TMDb 图片 CDN 按路径展示。
      </p>
      <p>
        This product uses the TMDb API but is not endorsed or certified by TMDb.
      </p>
      <a href="https://www.themoviedb.org/" target="_blank" rel="noreferrer">访问 The Movie Database</a>
    </section>
  </div>
</template>

<style scoped>
.about-page {
  display: grid;
  min-height: 52vh;
  place-items: center;
}

.source-panel {
  max-width: 760px;
  padding: 34px;
}

.source-panel h1 {
  margin: 10px 0 16px;
  font-size: 34px;
}

.source-panel p {
  color: var(--dr-muted);
  line-height: 1.8;
}

.source-panel a {
  display: inline-flex;
  margin-top: 12px;
  color: var(--dr-orange);
  font-weight: 900;
}
</style>
