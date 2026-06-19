package com.doureview.modules.ai.service.impl;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Repository
public class AiContextRepository {

    private final JdbcTemplate jdbcTemplate;

    public AiContextRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<MovieBrief> queryCandidateMovies(String keyword, List<String> genres) {
        List<MovieBrief> rows = jdbcTemplate.query("""
                        select id, title, summary, duration_minutes, score
                        from movie
                        where is_deleted = 0 and status = 1
                        order by score desc, id desc
                        limit 40
                        """,
                (rs, rowNum) -> new MovieBrief(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("summary"),
                        rs.getObject("duration_minutes", Integer.class),
                        rs.getObject("score", Double.class),
                        List.of(),
                        List.of()
                ));
        List<MovieBrief> enrichedRows = rows.stream()
                .map(movie -> movie.withTaxonomy(queryNames("category", movie.id()), queryNames("tag", movie.id())))
                .toList();
        List<MovieBrief> matchedRows = enrichedRows.stream()
                .filter(movie -> matches(movie, keyword, genres))
                .limit(12)
                .toList();
        if (!matchedRows.isEmpty() || enrichedRows.isEmpty()) {
            return matchedRows;
        }
        return enrichedRows.stream().limit(12).toList();
    }

    public MovieBrief requireMovie(Long movieId) {
        MovieBrief movie = jdbcTemplate.query("""
                        select id, title, summary, duration_minutes, score
                        from movie
                        where id = ? and is_deleted = 0
                        limit 1
                        """,
                ps -> ps.setLong(1, movieId),
                rs -> {
                    if (!rs.next()) {
                        return null;
                    }
                    return new MovieBrief(
                            rs.getLong("id"),
                            rs.getString("title"),
                            rs.getString("summary"),
                            rs.getObject("duration_minutes", Integer.class),
                            rs.getObject("score", Double.class),
                            queryNames("category", movieId),
                            queryNames("tag", movieId)
                    );
                });
        if (movie == null) {
            return new MovieBrief(movieId, "未知电影", "电影信息暂不可用", null, null, List.of(), List.of());
        }
        return movie;
    }

    public List<ReviewSnippet> queryPublishedReviewSnippets(Long movieId) {
        if (movieId == null) {
            return List.of();
        }
        return jdbcTemplate.query("""
                        select r.id, r.rating, r.spoiler_flag, rc.content
                        from review r
                        left join review_content rc on rc.review_id = r.id
                            and rc.version_no = (
                                select max(rc2.version_no)
                                from review_content rc2
                                where rc2.review_id = r.id and coalesce(rc2.is_deleted, 0) = 0
                            )
                        where r.movie_id = ?
                          and r.status = 1
                          and r.is_deleted = 0
                        order by r.created_at desc
                        limit 5
                        """,
                ps -> ps.setLong(1, movieId),
                (rs, rowNum) -> new ReviewSnippet(
                        rs.getLong("id"),
                        rs.getObject("rating", Integer.class),
                        rs.getInt("spoiler_flag") == 1,
                        rs.getString("content")
                )).stream()
                .filter(review -> StringUtils.hasText(review.content()))
                .toList();
    }

    public ReviewContext queryReview(Long reviewId) {
        ReviewContext context = jdbcTemplate.query("""
                        select r.id, r.movie_id, r.rating, r.spoiler_flag, r.status, rc.content, m.title as movie_title
                        from review r
                        left join review_content rc on rc.review_id = r.id
                        left join movie m on m.id = r.movie_id
                        where r.id = ? and r.is_deleted = 0
                        order by rc.version_no desc
                        limit 1
                        """,
                ps -> ps.setLong(1, reviewId),
                rs -> {
                    if (!rs.next()) {
                        return null;
                    }
                    return new ReviewContext(
                            rs.getLong("id"),
                            rs.getLong("movie_id"),
                            rs.getString("movie_title"),
                            rs.getObject("rating", Integer.class),
                            rs.getInt("spoiler_flag") == 1,
                            rs.getObject("status", Integer.class),
                            rs.getString("content")
                    );
                });
        if (context == null) {
            return new ReviewContext(reviewId, null, "未知电影", null, false, null, "影评内容暂不可用");
        }
        return context;
    }

    public ReportContext queryReport(Long reportId) {
        ReportContext report = jdbcTemplate.query("""
                        select id, target_type, target_id, reason, evidence, status
                        from content_report
                        where id = ? and is_deleted = 0
                        limit 1
                        """,
                ps -> ps.setLong(1, reportId),
                rs -> {
                    if (!rs.next()) {
                        return null;
                    }
                    return new ReportContext(
                            rs.getLong("id"),
                            rs.getString("target_type"),
                            rs.getLong("target_id"),
                            rs.getString("reason"),
                            rs.getString("evidence"),
                            rs.getObject("status", Integer.class)
                    );
                });
        if (report == null) {
            return new ReportContext(reportId, "UNKNOWN", null, "举报信息暂不可用", null, null);
        }
        return report;
    }

    private List<String> queryNames(String kind, Long movieId) {
        String relTable = "category".equals(kind) ? "movie_category_rel" : "movie_tag_rel";
        String mainTable = "category".equals(kind) ? "movie_category" : "movie_tag";
        String relId = "category".equals(kind) ? "category_id" : "tag_id";
        String nameColumn = "category".equals(kind) ? "category_name" : "tag_name";
        return jdbcTemplate.queryForList("""
                        select t.%s
                        from %s r
                        join %s t on t.id = r.%s
                        where r.movie_id = ? and coalesce(r.is_deleted, 0) = 0
                        """.formatted(nameColumn, relTable, mainTable, relId),
                String.class,
                movieId);
    }

    private boolean matches(MovieBrief movie, String keyword, List<String> genres) {
        List<String> genreList = genres == null ? List.of() : genres.stream().filter(StringUtils::hasText).toList();
        if (!genreList.isEmpty() && movie.categories().stream().noneMatch(genreList::contains)) {
            return false;
        }
        if (!StringUtils.hasText(keyword)) {
            return true;
        }
        String normalized = keyword.trim().toLowerCase();
        List<String> fields = new ArrayList<>();
        fields.add(movie.title());
        fields.add(movie.summary());
        fields.addAll(movie.categories());
        fields.addAll(movie.tags());
        return fields.stream()
                .filter(StringUtils::hasText)
                .map(value -> value.toLowerCase())
                .anyMatch(value -> value.contains(normalized) || normalized.contains(value));
    }

    public record MovieBrief(
            Long id,
            String title,
            String summary,
            Integer durationMinutes,
            Double score,
            List<String> categories,
            List<String> tags
    ) {
        public MovieBrief withTaxonomy(List<String> categories, List<String> tags) {
            return new MovieBrief(id, title, summary, durationMinutes, score, categories, tags);
        }
    }

    public record ReviewContext(
            Long reviewId,
            Long movieId,
            String movieTitle,
            Integer rating,
            boolean spoiler,
            Integer status,
            String content
    ) {
    }

    public record ReviewSnippet(
            Long reviewId,
            Integer rating,
            boolean spoiler,
            String content
    ) {
    }

    public record ReportContext(
            Long reportId,
            String targetType,
            Long targetId,
            String reason,
            String evidence,
            Integer status
    ) {
    }
}
