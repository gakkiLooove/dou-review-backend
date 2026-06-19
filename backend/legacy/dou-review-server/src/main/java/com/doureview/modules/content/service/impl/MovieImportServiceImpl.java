package com.doureview.modules.content.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doureview.common.constants.ErrorCode;
import com.doureview.common.exception.BizException;
import com.doureview.events.DomainEvent;
import com.doureview.events.DomainEventPublisher;
import com.doureview.events.DomainEventTypes;
import com.doureview.modules.content.dto.TmdbTopRatedImportDTO;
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
import com.doureview.modules.content.service.MovieImportService;
import com.doureview.modules.content.tmdb.TmdbCastMember;
import com.doureview.modules.content.tmdb.TmdbClient;
import com.doureview.modules.content.tmdb.TmdbCredits;
import com.doureview.modules.content.tmdb.TmdbCrewMember;
import com.doureview.modules.content.tmdb.TmdbGenre;
import com.doureview.modules.content.tmdb.TmdbMovieDetail;
import com.doureview.modules.content.tmdb.TmdbMovieSummary;
import com.doureview.modules.content.tmdb.TmdbTopRatedResponse;
import com.doureview.modules.content.vo.MovieImportFailureVO;
import com.doureview.modules.content.vo.MovieImportResultVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
public class MovieImportServiceImpl implements MovieImportService {

    private static final String SOURCE_PROVIDER_TMDB = "TMDB";
    private static final int TMDB_PAGE_SIZE = 20;
    private static final int MOVIE_STATUS_PUBLISHED = 1;
    private static final int NOT_DELETED = 0;
    private static final String REL_DIRECTOR = "DIRECTOR";
    private static final String REL_ACTOR = "ACTOR";

    private final TmdbClient tmdbClient;
    private final MovieMapper movieMapper;
    private final MovieCategoryMapper movieCategoryMapper;
    private final MovieCategoryRelMapper movieCategoryRelMapper;
    private final MovieTagMapper movieTagMapper;
    private final MovieTagRelMapper movieTagRelMapper;
    private final PersonMapper personMapper;
    private final MoviePersonRelMapper moviePersonRelMapper;
    private final DomainEventPublisher domainEventPublisher;

    public MovieImportServiceImpl(TmdbClient tmdbClient,
                                  MovieMapper movieMapper,
                                  MovieCategoryMapper movieCategoryMapper,
                                  MovieCategoryRelMapper movieCategoryRelMapper,
                                  MovieTagMapper movieTagMapper,
                                  MovieTagRelMapper movieTagRelMapper,
                                  PersonMapper personMapper,
                                  MoviePersonRelMapper moviePersonRelMapper,
                                  DomainEventPublisher domainEventPublisher) {
        this.tmdbClient = tmdbClient;
        this.movieMapper = movieMapper;
        this.movieCategoryMapper = movieCategoryMapper;
        this.movieCategoryRelMapper = movieCategoryRelMapper;
        this.movieTagMapper = movieTagMapper;
        this.movieTagRelMapper = movieTagRelMapper;
        this.personMapper = personMapper;
        this.moviePersonRelMapper = moviePersonRelMapper;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MovieImportResultVO importTmdbTopRated(TmdbTopRatedImportDTO dto) {
        int limit = safeLimit(dto == null ? null : dto.getLimit());
        String language = StringUtils.hasText(dto == null ? null : dto.getLanguage()) ? dto.getLanguage().trim() : "zh-CN";
        int added = 0;
        int updated = 0;
        int skipped = 0;
        List<MovieImportFailureVO> failures = new ArrayList<>();
        int maxPage = (int) Math.ceil(limit / (double) TMDB_PAGE_SIZE);

        for (int page = 1; page <= maxPage; page++) {
            TmdbTopRatedResponse response = tmdbClient.fetchTopRated(page, language);
            List<TmdbMovieSummary> summaries = response == null || response.results() == null ? List.of() : response.results();
            if (summaries.isEmpty()) {
                break;
            }
            for (int index = 0; index < summaries.size(); index++) {
                int rank = (page - 1) * TMDB_PAGE_SIZE + index + 1;
                if (rank > limit) {
                    break;
                }
                TmdbMovieSummary summary = summaries.get(index);
                if (summary == null || summary.id() == null) {
                    skipped++;
                    failures.add(new MovieImportFailureVO(null, null, "TMDb movie id is missing"));
                    continue;
                }
                try {
                    TmdbMovieDetail detail = tmdbClient.fetchMovieDetail(summary.id(), language);
                    boolean created = upsertMovie(summary, detail, rank, limit);
                    if (created) {
                        added++;
                    } else {
                        updated++;
                    }
                } catch (Exception ex) {
                    skipped++;
                    failures.add(new MovieImportFailureVO(summary.id(), summary.title(), conciseError(ex)));
                }
            }
            if (response.totalPages() != null && page >= response.totalPages()) {
                break;
            }
        }
        return new MovieImportResultVO(added, updated, skipped, failures);
    }

    private int safeLimit(Integer limit) {
        int value = limit == null ? 100 : limit;
        if (value != 100 && value != 250) {
            throw new BizException(ErrorCode.BAD_REQUEST, "TMDb import limit only supports 100 or 250");
        }
        return value;
    }

    private boolean upsertMovie(TmdbMovieSummary summary, TmdbMovieDetail detail, int rank, int importLimit) {
        Movie movie = movieMapper.selectOne(new LambdaQueryWrapper<Movie>()
                .eq(Movie::getSourceProvider, SOURCE_PROVIDER_TMDB)
                .eq(Movie::getSourceId, String.valueOf(summary.id()))
                .eq(Movie::getIsDeleted, NOT_DELETED)
                .last("LIMIT 1"));
        boolean created = movie == null;
        if (created) {
            movie = new Movie();
            movie.setStatus(MOVIE_STATUS_PUBLISHED);
            movie.setIsDeleted(NOT_DELETED);
        }
        fillMovie(movie, summary, detail, rank);
        if (created) {
            movieMapper.insert(movie);
        } else {
            movieMapper.updateById(movie);
        }
        syncRelations(movie.getId(), detail, importLimit);
        publishMovieChanged(movie.getId());
        return created;
    }

    private void fillMovie(Movie movie, TmdbMovieSummary summary, TmdbMovieDetail detail, int rank) {
        movie.setTitle(firstText(detail == null ? null : detail.title(), summary.title(), detail == null ? null : detail.originalTitle(), "未命名电影"));
        movie.setOriginalTitle(firstText(detail == null ? null : detail.originalTitle(), summary.originalTitle()));
        movie.setOriginalLanguage(firstText(detail == null ? null : detail.originalLanguage(), summary.originalLanguage()));
        movie.setSummary(firstText(detail == null ? null : detail.overview(), summary.overview(), movie.getSummary(), "暂无简介"));
        movie.setPosterPath(firstText(detail == null ? null : detail.posterPath(), summary.posterPath(), movie.getPosterPath()));
        movie.setBackdropPath(firstText(detail == null ? null : detail.backdropPath(), summary.backdropPath(), movie.getBackdropPath()));
        movie.setReleaseDate(firstDate(detail == null ? null : detail.releaseDate(), summary.releaseDate(), movie.getReleaseDate()));
        movie.setDurationMinutes(firstPositive(detail == null ? null : detail.runtime(), movie.getDurationMinutes()));
        movie.setScore(firstDouble(detail == null ? null : detail.voteAverage(), summary.voteAverage(), movie.getScore(), 0.0));
        movie.setVoteCount(firstLong(detail == null ? null : detail.voteCount(), summary.voteCount(), movie.getVoteCount(), 0L));
        movie.setPopularity(firstDouble(detail == null ? null : detail.popularity(), summary.popularity(), movie.getPopularity(), 0.0));
        movie.setSourceRank(rank);
        movie.setSourceProvider(SOURCE_PROVIDER_TMDB);
        movie.setSourceId(String.valueOf(summary.id()));
        movie.setSourceUrl("https://www.themoviedb.org/movie/" + summary.id());
        movie.setImportedAt(LocalDateTime.now());
        if (movie.getStatus() == null) {
            movie.setStatus(MOVIE_STATUS_PUBLISHED);
        }
        movie.setIsDeleted(NOT_DELETED);
    }

    private void syncRelations(Long movieId, TmdbMovieDetail detail, int importLimit) {
        movieCategoryRelMapper.delete(new LambdaQueryWrapper<MovieCategoryRel>().eq(MovieCategoryRel::getMovieId, movieId));
        for (String name : normalizedGenres(detail)) {
            MovieCategory category = resolveCategory(name);
            MovieCategoryRel rel = new MovieCategoryRel();
            rel.setMovieId(movieId);
            rel.setCategoryId(category.getId());
            rel.setIsDeleted(NOT_DELETED);
            movieCategoryRelMapper.insert(rel);
        }

        movieTagRelMapper.delete(new LambdaQueryWrapper<MovieTagRel>().eq(MovieTagRel::getMovieId, movieId));
        for (String name : importTags(importLimit)) {
            MovieTag tag = resolveTag(name);
            MovieTagRel rel = new MovieTagRel();
            rel.setMovieId(movieId);
            rel.setTagId(tag.getId());
            rel.setIsDeleted(NOT_DELETED);
            movieTagRelMapper.insert(rel);
        }

        moviePersonRelMapper.delete(new LambdaQueryWrapper<MoviePersonRel>().eq(MoviePersonRel::getMovieId, movieId));
        syncPeople(movieId, directors(detail == null ? null : detail.credits()), REL_DIRECTOR);
        syncPeople(movieId, actors(detail == null ? null : detail.credits()), REL_ACTOR);
    }

    private List<String> normalizedGenres(TmdbMovieDetail detail) {
        if (detail == null || detail.genres() == null) {
            return List.of();
        }
        return detail.genres().stream()
                .filter(Objects::nonNull)
                .map(TmdbGenre::name)
                .filter(StringUtils::hasText)
                .map(String::trim)
                .distinct()
                .toList();
    }

    private List<String> importTags(int importLimit) {
        return List.of("全球高分", "TMDb导入", importLimit == 250 ? "Top 250" : "Top 100");
    }

    private List<String> directors(TmdbCredits credits) {
        if (credits == null || credits.crew() == null) {
            return List.of();
        }
        return credits.crew().stream()
                .filter(Objects::nonNull)
                .filter(member -> "Director".equalsIgnoreCase(member.job()))
                .map(this::displayName)
                .filter(StringUtils::hasText)
                .distinct()
                .limit(3)
                .toList();
    }

    private List<String> actors(TmdbCredits credits) {
        if (credits == null || credits.cast() == null) {
            return List.of();
        }
        return credits.cast().stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(member -> member.order() == null ? Integer.MAX_VALUE : member.order()))
                .map(this::displayName)
                .filter(StringUtils::hasText)
                .distinct()
                .limit(8)
                .toList();
    }

    private String displayName(TmdbCrewMember member) {
        return firstText(member.name(), member.originalName());
    }

    private String displayName(TmdbCastMember member) {
        return firstText(member.name(), member.originalName());
    }

    private void syncPeople(Long movieId, List<String> names, String relationType) {
        for (String name : names) {
            Person person = resolvePerson(name, relationType);
            MoviePersonRel rel = new MoviePersonRel();
            rel.setMovieId(movieId);
            rel.setPersonId(person.getId());
            rel.setRelationType(relationType);
            moviePersonRelMapper.insert(rel);
        }
    }

    private MovieCategory resolveCategory(String name) {
        MovieCategory category = movieCategoryMapper.selectOne(new LambdaQueryWrapper<MovieCategory>()
                .eq(MovieCategory::getCategoryName, name)
                .last("LIMIT 1"));
        if (category != null) {
            if (category.getIsDeleted() != null && category.getIsDeleted() != NOT_DELETED) {
                category.setIsDeleted(NOT_DELETED);
                movieCategoryMapper.updateById(category);
            }
            return category;
        }
        category = new MovieCategory();
        category.setCategoryName(name);
        category.setIsDeleted(NOT_DELETED);
        movieCategoryMapper.insert(category);
        return category;
    }

    private MovieTag resolveTag(String name) {
        MovieTag tag = movieTagMapper.selectOne(new LambdaQueryWrapper<MovieTag>()
                .eq(MovieTag::getTagName, name)
                .last("LIMIT 1"));
        if (tag != null) {
            if (tag.getIsDeleted() != null && tag.getIsDeleted() != NOT_DELETED) {
                tag.setIsDeleted(NOT_DELETED);
                movieTagMapper.updateById(tag);
            }
            return tag;
        }
        tag = new MovieTag();
        tag.setTagName(name);
        tag.setIsDeleted(NOT_DELETED);
        movieTagMapper.insert(tag);
        return tag;
    }

    private Person resolvePerson(String name, String roleType) {
        Person person = personMapper.selectOne(new LambdaQueryWrapper<Person>()
                .eq(Person::getPersonName, name)
                .eq(Person::getRoleType, roleType)
                .last("LIMIT 1"));
        if (person != null) {
            return person;
        }
        person = new Person();
        person.setPersonName(name);
        person.setRoleType(roleType);
        personMapper.insert(person);
        return person;
    }

    private LocalDate firstDate(String primary, String secondary, LocalDate fallback) {
        LocalDate parsed = parseDate(primary);
        if (parsed != null) {
            return parsed;
        }
        parsed = parseDate(secondary);
        return parsed == null ? fallback : parsed;
    }

    private LocalDate parseDate(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private String firstText(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private Integer firstPositive(Integer primary, Integer fallback) {
        return primary != null && primary > 0 ? primary : fallback;
    }

    private Double firstDouble(Double primary, Double secondary, Double fallback, Double defaultValue) {
        if (primary != null) {
            return primary;
        }
        if (secondary != null) {
            return secondary;
        }
        if (fallback != null) {
            return fallback;
        }
        return defaultValue;
    }

    private Long firstLong(Long primary, Long secondary, Long fallback, Long defaultValue) {
        if (primary != null) {
            return primary;
        }
        if (secondary != null) {
            return secondary;
        }
        if (fallback != null) {
            return fallback;
        }
        return defaultValue;
    }

    private String conciseError(Exception ex) {
        String message = ex.getMessage();
        return StringUtils.hasText(message) ? message : ex.getClass().getSimpleName();
    }

    private void publishMovieChanged(Long movieId) {
        DomainEvent event = DomainEvent.of(DomainEventTypes.MOVIE_CHANGED);
        event.setMovieId(movieId);
        domainEventPublisher.publishAfterCommit(event);
    }
}
