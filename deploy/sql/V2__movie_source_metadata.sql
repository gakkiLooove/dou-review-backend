ALTER TABLE movie
  ADD COLUMN source_provider VARCHAR(32) NULL AFTER status,
  ADD COLUMN source_id VARCHAR(64) NULL AFTER source_provider,
  ADD COLUMN source_url VARCHAR(255) NULL AFTER source_id,
  ADD COLUMN original_title VARCHAR(255) NULL AFTER title,
  ADD COLUMN original_language VARCHAR(16) NULL AFTER original_title,
  ADD COLUMN poster_path VARCHAR(255) NULL AFTER summary,
  ADD COLUMN backdrop_path VARCHAR(255) NULL AFTER poster_path,
  ADD COLUMN vote_count BIGINT DEFAULT 0 AFTER score,
  ADD COLUMN popularity DECIMAL(10,3) DEFAULT 0 AFTER vote_count,
  ADD COLUMN source_rank INT NULL AFTER popularity,
  ADD COLUMN imported_at DATETIME NULL AFTER source_rank;

ALTER TABLE movie
  ADD UNIQUE KEY uk_movie_source (source_provider, source_id),
  ADD KEY idx_movie_source_rank (source_provider, source_rank);
