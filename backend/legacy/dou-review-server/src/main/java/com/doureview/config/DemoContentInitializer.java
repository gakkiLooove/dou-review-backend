package com.doureview.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.doureview.modules.auth.entity.SysUser;
import com.doureview.modules.auth.mapper.SysUserMapper;
import com.doureview.modules.content.entity.Movie;
import com.doureview.modules.content.entity.MovieCategory;
import com.doureview.modules.content.entity.MovieCategoryRel;
import com.doureview.modules.content.entity.MoviePersonRel;
import com.doureview.modules.content.entity.MovieTag;
import com.doureview.modules.content.entity.MovieTagRel;
import com.doureview.modules.content.entity.Person;
import com.doureview.modules.content.mapper.MovieCategoryMapper;
import com.doureview.modules.content.mapper.MovieCategoryRelMapper;
import com.doureview.modules.content.mapper.MovieMapper;
import com.doureview.modules.content.mapper.MoviePersonRelMapper;
import com.doureview.modules.content.mapper.MovieTagMapper;
import com.doureview.modules.content.mapper.MovieTagRelMapper;
import com.doureview.modules.content.mapper.PersonMapper;
import com.doureview.modules.moderation.entity.ContentReport;
import com.doureview.modules.moderation.mapper.ContentReportMapper;
import com.doureview.modules.review.entity.Review;
import com.doureview.modules.review.entity.ReviewComment;
import com.doureview.modules.review.entity.ReviewContent;
import com.doureview.modules.review.entity.ReviewStat;
import com.doureview.modules.review.mapper.ReviewCommentMapper;
import com.doureview.modules.review.mapper.ReviewContentMapper;
import com.doureview.modules.review.mapper.ReviewMapper;
import com.doureview.modules.review.mapper.ReviewStatMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Order(2)
public class DemoContentInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoContentInitializer.class);
    private static final int NOT_DELETED = 0;
    private static final int DELETED = 1;
    private static final List<String> ACCEPTANCE_ARTIFACT_KEYWORDS = List.of(
            "验收测试",
            "接口测试",
            "自动化验收",
            "acceptance-smoke",
            "e2e-smoke"
    );

    private final MovieMapper movieMapper;
    private final MovieCategoryMapper movieCategoryMapper;
    private final MovieCategoryRelMapper movieCategoryRelMapper;
    private final MovieTagMapper movieTagMapper;
    private final MovieTagRelMapper movieTagRelMapper;
    private final PersonMapper personMapper;
    private final MoviePersonRelMapper moviePersonRelMapper;
    private final SysUserMapper sysUserMapper;
    private final ReviewMapper reviewMapper;
    private final ReviewContentMapper reviewContentMapper;
    private final ReviewStatMapper reviewStatMapper;
    private final ReviewCommentMapper reviewCommentMapper;
    private final ContentReportMapper contentReportMapper;

    public DemoContentInitializer(MovieMapper movieMapper,
                                  MovieCategoryMapper movieCategoryMapper,
                                  MovieCategoryRelMapper movieCategoryRelMapper,
                                  MovieTagMapper movieTagMapper,
                                  MovieTagRelMapper movieTagRelMapper,
                                  PersonMapper personMapper,
                                  MoviePersonRelMapper moviePersonRelMapper,
                                  SysUserMapper sysUserMapper,
                                  ReviewMapper reviewMapper,
                                  ReviewContentMapper reviewContentMapper,
                                  ReviewStatMapper reviewStatMapper,
                                  ReviewCommentMapper reviewCommentMapper,
                                  ContentReportMapper contentReportMapper) {
        this.movieMapper = movieMapper;
        this.movieCategoryMapper = movieCategoryMapper;
        this.movieCategoryRelMapper = movieCategoryRelMapper;
        this.movieTagMapper = movieTagMapper;
        this.movieTagRelMapper = movieTagRelMapper;
        this.personMapper = personMapper;
        this.moviePersonRelMapper = moviePersonRelMapper;
        this.sysUserMapper = sysUserMapper;
        this.reviewMapper = reviewMapper;
        this.reviewContentMapper = reviewContentMapper;
        this.reviewStatMapper = reviewStatMapper;
        this.reviewCommentMapper = reviewCommentMapper;
        this.contentReportMapper = contentReportMapper;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            repairLegacySeedRows();
            seedMovies();
            repairLegacyTaxonomy();
            repairLegacyPeople();
            deduplicateDemoMovies();
            cleanupAcceptanceArtifacts();
            seedReviews();
        } catch (Exception ex) {
            log.warn("Demo content was not initialized. Please ensure database schema is ready: {}", ex.getMessage());
        }
    }

    private void repairLegacySeedRows() {
        List<DemoMovie> movies = demoMovies();
        for (int i = 0; i < 4 && i < movies.size(); i++) {
            Long legacyId = (long) i + 1;
            Movie movie = movieMapper.selectById(legacyId);
            if (movie == null) {
                continue;
            }
            fillMovie(movie, movies.get(i));
            movieMapper.updateById(movie);
        }
    }

    private void seedMovies() {
        for (DemoMovie demo : demoMovies()) {
            Long movieId = upsertMovie(demo);
            if (movieId == null) {
                continue;
            }
            demo.categories().forEach(categoryName -> ensureMovieCategory(movieId, ensureCategory(categoryName)));
            demo.tags().forEach(tagName -> ensureMovieTag(movieId, ensureTag(tagName)));
            demo.people().forEach(person -> ensureMoviePerson(movieId, ensurePerson(person.name(), person.role()), person.role()));
        }
    }

    private void repairLegacyTaxonomy() {
        legacyCategoryNameMap().forEach(this::repairLegacyCategory);
        legacyTagNameMap().forEach(this::repairLegacyTag);
    }

    private void repairLegacyCategory(String legacyName, String normalizedName) {
        List<MovieCategory> legacyCategories = movieCategoryMapper.selectList(new LambdaQueryWrapper<MovieCategory>()
                .eq(MovieCategory::getCategoryName, legacyName));
        if (legacyCategories.isEmpty()) {
            return;
        }
        Long normalizedId = ensureCategory(normalizedName);
        for (MovieCategory legacyCategory : legacyCategories) {
            if (legacyCategory.getId().equals(normalizedId)) {
                continue;
            }
            movieCategoryRelMapper.selectList(new LambdaQueryWrapper<MovieCategoryRel>()
                            .eq(MovieCategoryRel::getCategoryId, legacyCategory.getId()))
                    .forEach(rel -> ensureMovieCategory(rel.getMovieId(), normalizedId));
            movieCategoryRelMapper.update(null, new LambdaUpdateWrapper<MovieCategoryRel>()
                    .eq(MovieCategoryRel::getCategoryId, legacyCategory.getId())
                    .set(MovieCategoryRel::getIsDeleted, DELETED));
            legacyCategory.setIsDeleted(DELETED);
            movieCategoryMapper.updateById(legacyCategory);
        }
    }

    private void repairLegacyTag(String legacyName, String normalizedName) {
        List<MovieTag> legacyTags = movieTagMapper.selectList(new LambdaQueryWrapper<MovieTag>()
                .eq(MovieTag::getTagName, legacyName));
        if (legacyTags.isEmpty()) {
            return;
        }
        Long normalizedId = ensureTag(normalizedName);
        for (MovieTag legacyTag : legacyTags) {
            if (legacyTag.getId().equals(normalizedId)) {
                continue;
            }
            movieTagRelMapper.selectList(new LambdaQueryWrapper<MovieTagRel>()
                            .eq(MovieTagRel::getTagId, legacyTag.getId()))
                    .forEach(rel -> ensureMovieTag(rel.getMovieId(), normalizedId));
            movieTagRelMapper.update(null, new LambdaUpdateWrapper<MovieTagRel>()
                    .eq(MovieTagRel::getTagId, legacyTag.getId())
                    .set(MovieTagRel::getIsDeleted, DELETED));
            legacyTag.setIsDeleted(DELETED);
            movieTagMapper.updateById(legacyTag);
        }
    }

    private void repairLegacyPeople() {
        legacyPeople().forEach(legacy -> repairLegacyPerson(legacy.legacyName(), legacy.normalizedName(), legacy.roleType()));
    }

    private void repairLegacyPerson(String legacyName, String normalizedName, String roleType) {
        List<Person> legacyPeople = personMapper.selectList(new LambdaQueryWrapper<Person>()
                .eq(Person::getPersonName, legacyName)
                .eq(Person::getRoleType, roleType));
        if (legacyPeople.isEmpty()) {
            return;
        }
        Long normalizedId = ensurePerson(normalizedName, roleType);
        for (Person legacyPerson : legacyPeople) {
            if (legacyPerson.getId().equals(normalizedId)) {
                continue;
            }
            moviePersonRelMapper.selectList(new LambdaQueryWrapper<MoviePersonRel>()
                            .eq(MoviePersonRel::getPersonId, legacyPerson.getId()))
                    .forEach(rel -> ensureMoviePerson(rel.getMovieId(), normalizedId, rel.getRelationType()));
            moviePersonRelMapper.delete(new LambdaQueryWrapper<MoviePersonRel>()
                    .eq(MoviePersonRel::getPersonId, legacyPerson.getId()));
            personMapper.deleteById(legacyPerson.getId());
        }
    }

    private Long upsertMovie(DemoMovie demo) {
        Movie movie = movieMapper.selectOne(new LambdaQueryWrapper<Movie>()
                .eq(Movie::getTitle, demo.title())
                .eq(Movie::getIsDeleted, NOT_DELETED)
                .orderByAsc(Movie::getId)
                .last("LIMIT 1"));
        if (movie == null) {
            movie = new Movie();
            fillMovie(movie, demo);
            movieMapper.insert(movie);
            return movie.getId();
        }
        if (movie.getSourceProvider() != null && !movie.getSourceProvider().isBlank()) {
            return null;
        }
        fillMovie(movie, demo);
        movieMapper.updateById(movie);
        return movie.getId();
    }

    private void deduplicateDemoMovies() {
        for (DemoMovie demo : demoMovies()) {
            List<Movie> movies = movieMapper.selectList(new LambdaQueryWrapper<Movie>()
                    .eq(Movie::getTitle, demo.title())
                    .orderByAsc(Movie::getId));
            if (movies.size() <= 1) {
                continue;
            }
            for (int i = 1; i < movies.size(); i++) {
                Movie duplicate = movies.get(i);
                duplicate.setStatus(0);
                duplicate.setIsDeleted(DELETED);
                movieMapper.updateById(duplicate);
            }
        }
    }

    private void cleanupAcceptanceArtifacts() {
        Set<Long> reviewIds = reviewContentMapper.selectList(reviewContentArtifactWrapper())
                .stream()
                .map(ReviewContent::getReviewId)
                .collect(Collectors.toSet());
        if (!reviewIds.isEmpty()) {
            reviewMapper.update(null, new LambdaUpdateWrapper<Review>()
                    .in(Review::getId, reviewIds)
                    .set(Review::getStatus, 2)
                    .set(Review::getIsDeleted, DELETED));
            reviewContentMapper.update(null, new UpdateWrapper<ReviewContent>()
                    .in("review_id", reviewIds)
                    .set("is_deleted", DELETED));
            reviewStatMapper.update(null, new UpdateWrapper<ReviewStat>()
                    .in("review_id", reviewIds)
                    .set("is_deleted", DELETED));
            reviewCommentMapper.update(null, new LambdaUpdateWrapper<ReviewComment>()
                    .in(ReviewComment::getReviewId, reviewIds)
                    .set(ReviewComment::getIsDeleted, DELETED));
            contentReportMapper.update(null, new LambdaUpdateWrapper<ContentReport>()
                    .eq(ContentReport::getTargetType, "REVIEW")
                    .in(ContentReport::getTargetId, reviewIds)
                    .set(ContentReport::getStatus, 2)
                    .set(ContentReport::getIsDeleted, DELETED));
        }

        Set<Long> commentIds = reviewCommentMapper.selectList(commentArtifactWrapper())
                .stream()
                .map(ReviewComment::getId)
                .collect(Collectors.toSet());
        if (!commentIds.isEmpty()) {
            reviewCommentMapper.update(null, new LambdaUpdateWrapper<ReviewComment>()
                    .in(ReviewComment::getId, commentIds)
                    .set(ReviewComment::getIsDeleted, DELETED));
        }

        Set<Long> reportIds = contentReportMapper.selectList(reportArtifactWrapper())
                .stream()
                .map(ContentReport::getId)
                .collect(Collectors.toSet());
        if (!reportIds.isEmpty()) {
            contentReportMapper.update(null, new LambdaUpdateWrapper<ContentReport>()
                    .in(ContentReport::getId, reportIds)
                    .set(ContentReport::getStatus, 2)
                    .set(ContentReport::getIsDeleted, DELETED));
        }
    }

    private void fillMovie(Movie movie, DemoMovie demo) {
        movie.setTitle(demo.title());
        movie.setSummary(demo.summary());
        movie.setReleaseDate(demo.releaseDate());
        movie.setDurationMinutes(demo.durationMinutes());
        movie.setScore(demo.score());
        movie.setStatus(1);
        movie.setIsDeleted(NOT_DELETED);
    }

    private Long ensureCategory(String categoryName) {
        MovieCategory category = movieCategoryMapper.selectOne(new LambdaQueryWrapper<MovieCategory>()
                .eq(MovieCategory::getCategoryName, categoryName)
                .last("LIMIT 1"));
        if (category != null) {
            if (category.getIsDeleted() != null && category.getIsDeleted() != NOT_DELETED) {
                category.setIsDeleted(NOT_DELETED);
                movieCategoryMapper.updateById(category);
            }
            return category.getId();
        }
        category = new MovieCategory();
        category.setCategoryName(categoryName);
        category.setIsDeleted(NOT_DELETED);
        movieCategoryMapper.insert(category);
        return category.getId();
    }

    private Long ensureTag(String tagName) {
        MovieTag tag = movieTagMapper.selectOne(new LambdaQueryWrapper<MovieTag>()
                .eq(MovieTag::getTagName, tagName)
                .last("LIMIT 1"));
        if (tag != null) {
            if (tag.getIsDeleted() != null && tag.getIsDeleted() != NOT_DELETED) {
                tag.setIsDeleted(NOT_DELETED);
                movieTagMapper.updateById(tag);
            }
            return tag.getId();
        }
        tag = new MovieTag();
        tag.setTagName(tagName);
        tag.setIsDeleted(NOT_DELETED);
        movieTagMapper.insert(tag);
        return tag.getId();
    }

    private Long ensurePerson(String personName, String roleType) {
        Person person = personMapper.selectOne(new LambdaQueryWrapper<Person>()
                .eq(Person::getPersonName, personName)
                .eq(Person::getRoleType, roleType)
                .last("LIMIT 1"));
        if (person != null) {
            return person.getId();
        }
        person = new Person();
        person.setPersonName(personName);
        person.setRoleType(roleType);
        personMapper.insert(person);
        return person.getId();
    }

    private void ensureMovieCategory(Long movieId, Long categoryId) {
        MovieCategoryRel existed = movieCategoryRelMapper.selectOne(new LambdaQueryWrapper<MovieCategoryRel>()
                .eq(MovieCategoryRel::getMovieId, movieId)
                .eq(MovieCategoryRel::getCategoryId, categoryId)
                .last("LIMIT 1"));
        if (existed != null) {
            if (existed.getIsDeleted() != null && existed.getIsDeleted() != NOT_DELETED) {
                existed.setIsDeleted(NOT_DELETED);
                movieCategoryRelMapper.updateById(existed);
            }
            return;
        }
        MovieCategoryRel rel = new MovieCategoryRel();
        rel.setMovieId(movieId);
        rel.setCategoryId(categoryId);
        rel.setIsDeleted(NOT_DELETED);
        movieCategoryRelMapper.insert(rel);
    }

    private void ensureMovieTag(Long movieId, Long tagId) {
        MovieTagRel existed = movieTagRelMapper.selectOne(new LambdaQueryWrapper<MovieTagRel>()
                .eq(MovieTagRel::getMovieId, movieId)
                .eq(MovieTagRel::getTagId, tagId)
                .last("LIMIT 1"));
        if (existed != null) {
            if (existed.getIsDeleted() != null && existed.getIsDeleted() != NOT_DELETED) {
                existed.setIsDeleted(NOT_DELETED);
                movieTagRelMapper.updateById(existed);
            }
            return;
        }
        MovieTagRel rel = new MovieTagRel();
        rel.setMovieId(movieId);
        rel.setTagId(tagId);
        rel.setIsDeleted(NOT_DELETED);
        movieTagRelMapper.insert(rel);
    }

    private void ensureMoviePerson(Long movieId, Long personId, String relationType) {
        Long count = moviePersonRelMapper.selectCount(new LambdaQueryWrapper<MoviePersonRel>()
                .eq(MoviePersonRel::getMovieId, movieId)
                .eq(MoviePersonRel::getPersonId, personId)
                .eq(MoviePersonRel::getRelationType, relationType));
        if (count != null && count > 0) {
            return;
        }
        MoviePersonRel rel = new MoviePersonRel();
        rel.setMovieId(movieId);
        rel.setPersonId(personId);
        rel.setRelationType(relationType);
        moviePersonRelMapper.insert(rel);
    }

    private void seedReviews() {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getMobile, "13800000000")
                .last("LIMIT 1"));
        if (user == null) {
            return;
        }
        for (DemoReview demo : demoReviews()) {
            Movie movie = movieMapper.selectOne(new LambdaQueryWrapper<Movie>()
                    .eq(Movie::getTitle, demo.movieTitle())
                    .eq(Movie::getIsDeleted, NOT_DELETED)
                    .orderByAsc(Movie::getId)
                    .last("LIMIT 1"));
            if (movie == null) {
                continue;
            }
            Review review = reviewMapper.selectOne(new LambdaQueryWrapper<Review>()
                    .eq(Review::getUserId, user.getId())
                    .eq(Review::getMovieId, movie.getId())
                    .last("LIMIT 1"));
            if (review == null) {
                review = new Review();
                review.setUserId(user.getId());
                review.setMovieId(movie.getId());
                review.setRating(demo.rating());
                review.setSpoilerFlag(0);
                review.setStatus(1);
                review.setIsDeleted(NOT_DELETED);
                reviewMapper.insert(review);
            } else {
                review.setRating(demo.rating());
                review.setStatus(1);
                review.setIsDeleted(NOT_DELETED);
                reviewMapper.updateById(review);
            }
            ensureReviewContent(review.getId(), demo.content());
            ensureReviewStat(review.getId(), demo.likeCount(), demo.favoriteCount(), demo.commentCount());
        }
    }

    private void ensureReviewContent(Long reviewId, String content) {
        ReviewContent reviewContent = reviewContentMapper.selectOne(new LambdaQueryWrapper<ReviewContent>()
                .eq(ReviewContent::getReviewId, reviewId)
                .last("LIMIT 1"));
        if (reviewContent == null) {
            reviewContent = new ReviewContent();
            reviewContent.setReviewId(reviewId);
            reviewContent.setVersionNo(1);
            reviewContent.setContent(content);
            reviewContentMapper.insert(reviewContent);
            return;
        }
        reviewContent.setContent(content);
        reviewContentMapper.updateById(reviewContent);
    }

    private void ensureReviewStat(Long reviewId, long likeCount, long favoriteCount, long commentCount) {
        ReviewStat stat = reviewStatMapper.selectOne(new LambdaQueryWrapper<ReviewStat>()
                .eq(ReviewStat::getReviewId, reviewId)
                .last("LIMIT 1"));
        if (stat == null) {
            stat = new ReviewStat();
            stat.setReviewId(reviewId);
            stat.setLikeCount(likeCount);
            stat.setFavoriteCount(favoriteCount);
            stat.setCommentCount(commentCount);
            reviewStatMapper.insert(stat);
            return;
        }
        stat.setLikeCount(Math.max(stat.getLikeCount() == null ? 0 : stat.getLikeCount(), likeCount));
        stat.setFavoriteCount(Math.max(stat.getFavoriteCount() == null ? 0 : stat.getFavoriteCount(), favoriteCount));
        stat.setCommentCount(Math.max(stat.getCommentCount() == null ? 0 : stat.getCommentCount(), commentCount));
        reviewStatMapper.updateById(stat);
    }

    private LambdaQueryWrapper<ReviewContent> reviewContentArtifactWrapper() {
        LambdaQueryWrapper<ReviewContent> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(nested -> {
            for (int i = 0; i < ACCEPTANCE_ARTIFACT_KEYWORDS.size(); i++) {
                if (i > 0) {
                    nested.or();
                }
                nested.like(ReviewContent::getContent, ACCEPTANCE_ARTIFACT_KEYWORDS.get(i));
            }
        });
        return wrapper;
    }

    private LambdaQueryWrapper<ReviewComment> commentArtifactWrapper() {
        LambdaQueryWrapper<ReviewComment> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(nested -> {
            for (int i = 0; i < ACCEPTANCE_ARTIFACT_KEYWORDS.size(); i++) {
                if (i > 0) {
                    nested.or();
                }
                nested.like(ReviewComment::getContent, ACCEPTANCE_ARTIFACT_KEYWORDS.get(i));
            }
        });
        return wrapper;
    }

    private LambdaQueryWrapper<ContentReport> reportArtifactWrapper() {
        LambdaQueryWrapper<ContentReport> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(nested -> {
            for (int i = 0; i < ACCEPTANCE_ARTIFACT_KEYWORDS.size(); i++) {
                if (i > 0) {
                    nested.or();
                }
                String keyword = ACCEPTANCE_ARTIFACT_KEYWORDS.get(i);
                nested.like(ContentReport::getReason, keyword)
                        .or()
                        .like(ContentReport::getEvidence, keyword);
            }
        });
        return wrapper;
    }

    private Map<String, String> legacyCategoryNameMap() {
        return Map.ofEntries(
                Map.entry("åŠ¨ç”»", "动画"),
                Map.entry("ç§‘å¹»", "科幻"),
                Map.entry("å‰§æƒ…", "剧情"),
                Map.entry("å†’é™©", "冒险"),
                Map.entry("æ‚¬ç–‘", "悬疑"),
                Map.entry("åŠ¨ä½œ", "动作"),
                Map.entry("å¥‡å¹»", "奇幻"),
                Map.entry("çŠ¯ç½ª", "犯罪"),
                Map.entry("çˆ±æƒ…", "爱情"),
                Map.entry("åŽ†å�²", "历史"),
                Map.entry("ç�¾éš¾", "灾难"),
                Map.entry("å–œå‰§", "喜剧"),
                Map.entry("éŸ³ä¹�", "音乐"),
                Map.entry("å®¶åº­", "家庭"),
                Map.entry("é�’æ˜¥", "青春")
        );
    }

    private Map<String, String> legacyTagNameMap() {
        return Map.ofEntries(
                Map.entry("é«˜åˆ†ç»�å…¸", "高分经典"),
                Map.entry("é«˜åˆ†ç»\u008Få…¸", "高分经典"),
                Map.entry("è§†è§‰å¥‡è§‚", "视觉奇观"),
                Map.entry("äº²æƒ…", "亲情"),
                Map.entry("è„‘æ´ž", "脑洞"),
                Map.entry("æˆ�é•¿", "成长"),
                Map.entry("æˆ\u0090é•¿", "成长"),
                Map.entry("æ²»æ„ˆ", "治愈"),
                Map.entry("å›½äº§ç§‘å¹»", "国产科幻"),
                Map.entry("å¸Œæœ›", "希望"),
                Map.entry("äººç”Ÿ", "人生"),
                Map.entry("å�Žè¯­ç»�å…¸", "华语经典"),
                Map.entry("æ—¶ä»£", "时代"),
                Map.entry("è¡¨æ¼”", "表演"),
                Map.entry("å�²è¯—", "史诗"),
                Map.entry("å¤–æ˜Ÿæ–‡æ˜Ž", "外星文明"),
                Map.entry("ç”Ÿæ€�", "生态"),
                Map.entry("çŽ°å®žé¢˜æ��", "现实题材"),
                Map.entry("å›½äº§ä½³ä½œ", "国产佳作"),
                Map.entry("ç¤¾ä¼šè®®é¢˜", "社会议题"),
                Map.entry("å›½äº§åŠ¨ç”»", "国产动画"),
                Map.entry("çƒ­è¡€", "热血"),
                Map.entry("éŸ³ä¹�", "音乐"),
                Map.entry("å®¶åº­", "家庭"),
                Map.entry("é�’æ˜¥", "青春")
        );
    }

    private List<LegacyPerson> legacyPeople() {
        return List.of(
                new LegacyPerson("å…‹é‡Œæ–¯æ‰˜å¼—Â·è¯ºå…°", "克里斯托弗·诺兰", "DIRECTOR"),
                new LegacyPerson("å®«å´Žéª", "宫崎骏", "DIRECTOR"),
                new LegacyPerson("éƒ­å¸†", "郭帆", "DIRECTOR"),
                new LegacyPerson("é©¬ä¿®Â·éº¦åº·çº³", "马修·麦康纳", "ACTOR"),
                new LegacyPerson("èŽ±æ˜‚çº³å¤šÂ·è¿ªå¡æ™®é‡Œå¥¥", "莱昂纳多·迪卡普里奥", "ACTOR"),
                new LegacyPerson("æŸŠç‘ ç¾Ž", "柊瑠美", "ACTOR"),
                new LegacyPerson("å´äº¬", "吴京", "ACTOR")
        );
    }

    private List<DemoMovie> demoMovies() {
        return List.of(
                new DemoMovie("星际穿越", "一组探险家穿越虫洞寻找人类新家园，在亲情、时间与生存之间做出选择。", LocalDate.of(2014, 11, 7), 169, 9.3,
                        List.of("科幻", "剧情", "冒险"), List.of("高分经典", "视觉奇观", "亲情"), List.of(new DemoPerson("克里斯托弗·诺兰", "DIRECTOR"), new DemoPerson("马修·麦康纳", "ACTOR"))),
                new DemoMovie("盗梦空间", "盗梦团队进入多层梦境执行植入任务，现实与梦境边界不断被重构。", LocalDate.of(2010, 9, 1), 148, 9.2,
                        List.of("科幻", "悬疑", "动作"), List.of("高分经典", "脑洞", "视觉奇观"), List.of(new DemoPerson("克里斯托弗·诺兰", "DIRECTOR"), new DemoPerson("莱昂纳多·迪卡普里奥", "ACTOR"))),
                new DemoMovie("千与千寻", "少女误入神灵世界，在寻找自我与拯救父母的旅程中逐渐成长。", LocalDate.of(2001, 7, 20), 125, 9.4,
                        List.of("动画", "奇幻", "冒险"), List.of("高分经典", "成长", "治愈"), List.of(new DemoPerson("宫崎骏", "DIRECTOR"), new DemoPerson("柊瑠美", "ACTOR"))),
                new DemoMovie("流浪地球", "太阳即将毁灭，人类推动地球踏上漫长的宇宙迁徙之旅。", LocalDate.of(2019, 2, 5), 125, 8.0,
                        List.of("科幻", "灾难", "冒险"), List.of("国产科幻", "视觉奇观", "亲情"), List.of(new DemoPerson("郭帆", "DIRECTOR"), new DemoPerson("吴京", "ACTOR"))),
                new DemoMovie("肖申克的救赎", "银行家被冤入狱后，凭借信念、耐心与智慧寻找真正的自由。", LocalDate.of(1994, 9, 10), 142, 9.7,
                        List.of("剧情", "犯罪"), List.of("高分经典", "希望", "人生"), List.of(new DemoPerson("弗兰克·德拉邦特", "DIRECTOR"), new DemoPerson("蒂姆·罗宾斯", "ACTOR"))),
                new DemoMovie("霸王别姬", "两位京剧演员半生沉浮交织时代变迁，爱恨与身份在舞台内外不断回响。", LocalDate.of(1993, 1, 1), 171, 9.6,
                        List.of("剧情", "爱情", "历史"), List.of("华语经典", "时代", "表演"), List.of(new DemoPerson("陈凯歌", "DIRECTOR"), new DemoPerson("张国荣", "ACTOR"))),
                new DemoMovie("泰坦尼克号", "年轻恋人在巨轮首航中相遇，灾难降临时爱情与人性接受考验。", LocalDate.of(1998, 4, 3), 194, 9.5,
                        List.of("爱情", "剧情", "灾难"), List.of("高分经典", "爱情", "史诗"), List.of(new DemoPerson("詹姆斯·卡梅隆", "DIRECTOR"), new DemoPerson("凯特·温斯莱特", "ACTOR"))),
                new DemoMovie("阿凡达", "前士兵进入潘多拉星球的阿凡达身体，在文明冲突中重新选择立场。", LocalDate.of(2010, 1, 4), 162, 8.8,
                        List.of("科幻", "动作", "冒险"), List.of("视觉奇观", "外星文明", "生态"), List.of(new DemoPerson("詹姆斯·卡梅隆", "DIRECTOR"), new DemoPerson("萨姆·沃辛顿", "ACTOR"))),
                new DemoMovie("我不是药神", "小人物卷入仿制药风波，在现实困境中看见生命、法律与良知的重量。", LocalDate.of(2018, 7, 5), 117, 9.0,
                        List.of("剧情", "喜剧"), List.of("现实题材", "国产佳作", "社会议题"), List.of(new DemoPerson("文牧野", "DIRECTOR"), new DemoPerson("徐峥", "ACTOR"))),
                new DemoMovie("哪吒之魔童降世", "被误解的少年哪吒对抗命运偏见，以自己的方式重新定义英雄。", LocalDate.of(2019, 7, 26), 110, 8.4,
                        List.of("动画", "奇幻", "动作"), List.of("国产动画", "成长", "热血"), List.of(new DemoPerson("饺子", "DIRECTOR"), new DemoPerson("吕艳婷", "ACTOR"))),
                new DemoMovie("寻梦环游记", "热爱音乐的少年误入亡灵世界，在家族记忆中理解热爱与告别。", LocalDate.of(2017, 11, 24), 105, 9.1,
                        List.of("动画", "音乐", "家庭"), List.of("治愈", "亲情", "成长"), List.of(new DemoPerson("李·昂克里奇", "DIRECTOR"), new DemoPerson("安东尼·冈萨雷斯", "ACTOR"))),
                new DemoMovie("怦然心动", "两个少年在成长中慢慢理解彼此，也学会用更完整的眼光看待世界。", LocalDate.of(2010, 8, 6), 90, 9.1,
                        List.of("爱情", "剧情", "青春"), List.of("青春", "治愈", "成长"), List.of(new DemoPerson("罗伯·莱纳", "DIRECTOR"), new DemoPerson("玛德琳·卡罗尔", "ACTOR")))
        );
    }

    private List<DemoReview> demoReviews() {
        return List.of(
                new DemoReview("星际穿越", 10, "最打动我的不是宏大的宇宙设定，而是时间流逝背后的亲情重量。影片把科幻概念和情感核心结合得很稳。", 128, 42, 18),
                new DemoReview("盗梦空间", 9, "多层梦境的结构非常适合做影评讨论，节奏紧、信息密度高，结尾也留下了足够的解释空间。", 96, 31, 12),
                new DemoReview("千与千寻", 10, "每次重看都会注意到新的细节，成长主题没有说教感，神灵世界的想象力也非常完整。", 143, 55, 24),
                new DemoReview("霸王别姬", 10, "人物命运和时代变迁扣得很紧，表演、调度和情绪推进都很有层次，适合放在华语电影专题里重点展示。", 116, 37, 16),
                new DemoReview("我不是药神", 9, "现实议题落点清楚，喜剧外壳没有削弱严肃表达，后半段的情绪推进很有力量。", 88, 29, 9),
                new DemoReview("寻梦环游记", 9, "家庭记忆和音乐梦想结合得自然，视觉鲜明，情感收束也足够克制。", 74, 21, 7)
        );
    }

    private record DemoMovie(String title, String summary, LocalDate releaseDate, Integer durationMinutes, Double score,
                             List<String> categories, List<String> tags, List<DemoPerson> people) {
    }

    private record DemoPerson(String name, String role) {
    }

    private record LegacyPerson(String legacyName, String normalizedName, String roleType) {
    }

    private record DemoReview(String movieTitle, Integer rating, String content, long likeCount, long favoriteCount,
                              long commentCount) {
    }
}
