package com.doureview.modules.content.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.doureview.common.api.PageVO;
import com.doureview.common.cache.CacheKeys;
import com.doureview.common.cache.CacheService;
import com.doureview.common.constants.ErrorCode;
import com.doureview.common.exception.BizException;
import com.doureview.config.TmdbProperties;
import com.doureview.events.DomainEvent;
import com.doureview.events.DomainEventPublisher;
import com.doureview.events.DomainEventTypes;
import com.doureview.modules.content.dto.MovieQueryDTO;
import com.doureview.modules.content.dto.MovieUpsertDTO;
import com.doureview.modules.content.dto.UpdateMovieStatusDTO;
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
import com.doureview.modules.content.service.MovieService;
import com.doureview.modules.content.vo.MovieDetailVO;
import com.doureview.modules.content.vo.MovieListItemVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class MovieServiceImpl implements MovieService {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;
    private static final int MOVIE_STATUS_PUBLISHED = 1;
    private static final int NOT_DELETED = 0;
    private static final String REL_DIRECTOR = "DIRECTOR";
    private static final String REL_ACTOR = "ACTOR";

    private final MovieMapper movieMapper;
    private final MovieCategoryMapper movieCategoryMapper;
    private final MovieCategoryRelMapper movieCategoryRelMapper;
    private final MovieTagMapper movieTagMapper;
    private final MovieTagRelMapper movieTagRelMapper;
    private final PersonMapper personMapper;
    private final MoviePersonRelMapper moviePersonRelMapper;
    private final CacheService cacheService;
    private final DomainEventPublisher domainEventPublisher;
    private final TmdbProperties tmdbProperties;

    public MovieServiceImpl(MovieMapper movieMapper,
                            MovieCategoryMapper movieCategoryMapper,
                            MovieCategoryRelMapper movieCategoryRelMapper,
                            MovieTagMapper movieTagMapper,
                            MovieTagRelMapper movieTagRelMapper,
                            PersonMapper personMapper,
                            MoviePersonRelMapper moviePersonRelMapper,
                            CacheService cacheService,
                            DomainEventPublisher domainEventPublisher,
                            TmdbProperties tmdbProperties) {
        this.movieMapper = movieMapper;
        this.movieCategoryMapper = movieCategoryMapper;
        this.movieCategoryRelMapper = movieCategoryRelMapper;
        this.movieTagMapper = movieTagMapper;
        this.movieTagRelMapper = movieTagRelMapper;
        this.personMapper = personMapper;
        this.moviePersonRelMapper = moviePersonRelMapper;
        this.cacheService = cacheService;
        this.domainEventPublisher = domainEventPublisher;
        this.tmdbProperties = tmdbProperties;
    }

    @Override
    public PageVO<MovieListItemVO> queryMovieList(MovieQueryDTO dto, boolean admin) {
        Set<Long> relationFilter = queryRelationMovieIds(dto);
        if (relationFilter != null && relationFilter.isEmpty()) {
            return new PageVO<>(0, List.of());
        }

        LambdaQueryWrapper<Movie> wrapper = new LambdaQueryWrapper<Movie>()
                .eq(Movie::getIsDeleted, NOT_DELETED);
        if (admin) {
            if (dto.getStatus() != null) {
                wrapper.eq(Movie::getStatus, dto.getStatus());
            }
        } else {
            wrapper.eq(Movie::getStatus, MOVIE_STATUS_PUBLISHED);
        }
        if (hasText(dto.getKeyword())) {
            wrapper.and(query -> query
                    .like(Movie::getTitle, dto.getKeyword().trim())
                    .or()
                    .like(Movie::getSummary, dto.getKeyword().trim()));
        }
        if (relationFilter != null) {
            wrapper.in(Movie::getId, relationFilter);
        }
        applyMovieSort(wrapper, dto.getSortBy());

        Page<Movie> page = movieMapper.selectPage(new Page<>(safePageNo(dto.getPageNo()), safePageSize(dto.getPageSize())), wrapper);
        List<Long> movieIds = page.getRecords().stream().map(Movie::getId).toList();
        Map<Long, List<String>> categoryMap = queryCategoryNames(movieIds);
        Map<Long, List<String>> tagMap = queryTagNames(movieIds);

        List<MovieListItemVO> records = page.getRecords().stream()
                .map(movie -> new MovieListItemVO(
                        movie.getId(),
                        movie.getTitle(),
                        movie.getOriginalTitle(),
                        movie.getOriginalLanguage(),
                        movie.getSummary(),
                        movie.getReleaseDate(),
                        movie.getDurationMinutes(),
                        movie.getScore(),
                        movie.getStatus(),
                        movie.getPosterPath(),
                        tmdbProperties.posterUrl(movie.getPosterPath()),
                        movie.getBackdropPath(),
                        tmdbProperties.backdropUrl(movie.getBackdropPath()),
                        movie.getSourceProvider(),
                        movie.getSourceId(),
                        movie.getSourceUrl(),
                        movie.getSourceRank(),
                        movie.getVoteCount(),
                        movie.getPopularity(),
                        categoryMap.getOrDefault(movie.getId(), List.of()),
                        tagMap.getOrDefault(movie.getId(), List.of())
                ))
                .toList();
        return new PageVO<>(page.getTotal(), records);
    }

    @Override
    public MovieDetailVO getMovieDetail(Long movieId, boolean admin) {
        return cacheService.getOrLoad(CacheKeys.movieDetail(movieId, admin), MovieDetailVO.class, Duration.ofMinutes(10), () -> {
            LambdaQueryWrapper<Movie> wrapper = new LambdaQueryWrapper<Movie>()
                    .eq(Movie::getId, movieId)
                    .eq(Movie::getIsDeleted, NOT_DELETED);
            if (!admin) {
                wrapper.eq(Movie::getStatus, MOVIE_STATUS_PUBLISHED);
            }
            Movie movie = movieMapper.selectOne(wrapper);
            if (movie == null) {
                throw new BizException(ErrorCode.NOT_FOUND, "Movie not found");
            }
            return toDetail(movie);
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createMovie(MovieUpsertDTO dto) {
        Movie movie = new Movie();
        fillMovie(movie, dto);
        movie.setIsDeleted(NOT_DELETED);
        movieMapper.insert(movie);
        syncRelations(movie.getId(), dto);
        invalidateMovie(movie.getId());
        publishMovieChanged(movie.getId());
        return movie.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMovie(Long movieId, MovieUpsertDTO dto) {
        Movie movie = requireMovie(movieId);
        fillMovie(movie, dto);
        movieMapper.updateById(movie);
        syncRelations(movieId, dto);
        invalidateMovie(movieId);
        publishMovieChanged(movieId);
    }

    @Override
    public void updateMovieStatus(Long movieId, UpdateMovieStatusDTO dto) {
        Movie movie = requireMovie(movieId);
        movie.setStatus(dto.getStatus());
        movieMapper.updateById(movie);
        invalidateMovie(movieId);
        publishMovieChanged(movieId);
    }

    private MovieDetailVO toDetail(Movie movie) {
        Long movieId = movie.getId();
        return new MovieDetailVO(
                movieId,
                movie.getTitle(),
                movie.getOriginalTitle(),
                movie.getOriginalLanguage(),
                movie.getSummary(),
                movie.getReleaseDate(),
                movie.getDurationMinutes(),
                movie.getScore(),
                movie.getStatus(),
                movie.getPosterPath(),
                tmdbProperties.posterUrl(movie.getPosterPath()),
                movie.getBackdropPath(),
                tmdbProperties.backdropUrl(movie.getBackdropPath()),
                movie.getSourceProvider(),
                movie.getSourceId(),
                movie.getSourceUrl(),
                movie.getSourceRank(),
                movie.getVoteCount(),
                movie.getPopularity(),
                queryCategoryNames(List.of(movieId)).getOrDefault(movieId, List.of()),
                queryTagNames(List.of(movieId)).getOrDefault(movieId, List.of()),
                queryPersonNames(List.of(movieId), REL_DIRECTOR).getOrDefault(movieId, List.of()),
                queryPersonNames(List.of(movieId), REL_ACTOR).getOrDefault(movieId, List.of())
        );
    }

    private Movie requireMovie(Long movieId) {
        Movie movie = movieMapper.selectOne(new LambdaQueryWrapper<Movie>()
                .eq(Movie::getId, movieId)
                .eq(Movie::getIsDeleted, NOT_DELETED));
        if (movie == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "Movie not found");
        }
        return movie;
    }

    private void fillMovie(Movie movie, MovieUpsertDTO dto) {
        movie.setTitle(dto.getTitle().trim());
        movie.setOriginalTitle(trimToNull(dto.getOriginalTitle()));
        movie.setOriginalLanguage(trimToNull(dto.getOriginalLanguage()));
        movie.setSummary(dto.getSummary());
        movie.setPosterPath(trimToNull(dto.getPosterPath()));
        movie.setBackdropPath(trimToNull(dto.getBackdropPath()));
        movie.setReleaseDate(dto.getReleaseDate());
        movie.setDurationMinutes(dto.getDurationMinutes());
        movie.setScore(dto.getScore() == null ? 0.0 : dto.getScore());
        movie.setVoteCount(dto.getVoteCount() == null ? 0L : dto.getVoteCount());
        movie.setPopularity(dto.getPopularity() == null ? 0.0 : dto.getPopularity());
        movie.setSourceProvider(trimToNull(dto.getSourceProvider()));
        movie.setSourceId(trimToNull(dto.getSourceId()));
        movie.setSourceUrl(trimToNull(dto.getSourceUrl()));
        movie.setSourceRank(dto.getSourceRank());
        movie.setStatus(dto.getStatus() == null ? MOVIE_STATUS_PUBLISHED : dto.getStatus());
    }

    private String trimToNull(String value) {
        return hasText(value) ? value.trim() : null;
    }

    private void syncRelations(Long movieId, MovieUpsertDTO dto) {
        movieCategoryRelMapper.delete(new LambdaQueryWrapper<MovieCategoryRel>().eq(MovieCategoryRel::getMovieId, movieId));
        for (String name : normalized(dto.getCategories())) {
            MovieCategory category = resolveCategory(name);
            MovieCategoryRel rel = new MovieCategoryRel();
            rel.setMovieId(movieId);
            rel.setCategoryId(category.getId());
            rel.setIsDeleted(NOT_DELETED);
            movieCategoryRelMapper.insert(rel);
        }

        movieTagRelMapper.delete(new LambdaQueryWrapper<MovieTagRel>().eq(MovieTagRel::getMovieId, movieId));
        for (String name : normalized(dto.getTags())) {
            MovieTag tag = resolveTag(name);
            MovieTagRel rel = new MovieTagRel();
            rel.setMovieId(movieId);
            rel.setTagId(tag.getId());
            rel.setIsDeleted(NOT_DELETED);
            movieTagRelMapper.insert(rel);
        }

        moviePersonRelMapper.delete(new LambdaQueryWrapper<MoviePersonRel>().eq(MoviePersonRel::getMovieId, movieId));
        syncPeople(movieId, dto.getDirectors(), REL_DIRECTOR);
        syncPeople(movieId, dto.getActors(), REL_ACTOR);
    }

    private void syncPeople(Long movieId, List<String> names, String relationType) {
        for (String name : normalized(names)) {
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
                .eq(MovieCategory::getCategoryName, name));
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
        MovieTag tag = movieTagMapper.selectOne(new LambdaQueryWrapper<MovieTag>().eq(MovieTag::getTagName, name));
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
                .eq(Person::getRoleType, roleType));
        if (person != null) {
            return person;
        }
        person = new Person();
        person.setPersonName(name);
        person.setRoleType(roleType);
        personMapper.insert(person);
        return person;
    }

    private Set<Long> queryRelationMovieIds(MovieQueryDTO dto) {
        Set<Long> categoryMovieIds = queryMovieIdsByCategory(dto.getCategoryName());
        Set<Long> tagMovieIds = queryMovieIdsByTag(dto.getTagName());
        if (categoryMovieIds == null) {
            return tagMovieIds;
        }
        if (tagMovieIds == null) {
            return categoryMovieIds;
        }
        categoryMovieIds.retainAll(tagMovieIds);
        return categoryMovieIds;
    }

    private Set<Long> queryMovieIdsByCategory(String categoryName) {
        if (!hasText(categoryName)) {
            return null;
        }
        MovieCategory category = movieCategoryMapper.selectOne(new LambdaQueryWrapper<MovieCategory>()
                .eq(MovieCategory::getCategoryName, categoryName.trim())
                .eq(MovieCategory::getIsDeleted, NOT_DELETED));
        if (category == null) {
            return new HashSet<>();
        }
        return movieCategoryRelMapper.selectList(new LambdaQueryWrapper<MovieCategoryRel>()
                        .eq(MovieCategoryRel::getCategoryId, category.getId())
                        .eq(MovieCategoryRel::getIsDeleted, NOT_DELETED))
                .stream()
                .map(MovieCategoryRel::getMovieId)
                .collect(Collectors.toCollection(HashSet::new));
    }

    private Set<Long> queryMovieIdsByTag(String tagName) {
        if (!hasText(tagName)) {
            return null;
        }
        MovieTag tag = movieTagMapper.selectOne(new LambdaQueryWrapper<MovieTag>()
                .eq(MovieTag::getTagName, tagName.trim())
                .eq(MovieTag::getIsDeleted, NOT_DELETED));
        if (tag == null) {
            return new HashSet<>();
        }
        return movieTagRelMapper.selectList(new LambdaQueryWrapper<MovieTagRel>()
                        .eq(MovieTagRel::getTagId, tag.getId())
                        .eq(MovieTagRel::getIsDeleted, NOT_DELETED))
                .stream()
                .map(MovieTagRel::getMovieId)
                .collect(Collectors.toCollection(HashSet::new));
    }

    private Map<Long, List<String>> queryCategoryNames(Collection<Long> movieIds) {
        if (movieIds.isEmpty()) {
            return Map.of();
        }
        List<MovieCategoryRel> rels = movieCategoryRelMapper.selectList(new LambdaQueryWrapper<MovieCategoryRel>()
                .in(MovieCategoryRel::getMovieId, movieIds)
                .eq(MovieCategoryRel::getIsDeleted, NOT_DELETED));
        if (rels.isEmpty()) {
            return Map.of();
        }
        Map<Long, String> categoryNameMap = movieCategoryMapper.selectBatchIds(rels.stream().map(MovieCategoryRel::getCategoryId).collect(Collectors.toSet()))
                .stream()
                .filter(category -> category.getIsDeleted() == null || category.getIsDeleted() == NOT_DELETED)
                .collect(Collectors.toMap(MovieCategory::getId, MovieCategory::getCategoryName));
        return rels.stream()
                .filter(rel -> categoryNameMap.containsKey(rel.getCategoryId()))
                .collect(Collectors.groupingBy(
                        MovieCategoryRel::getMovieId,
                        Collectors.mapping(rel -> categoryNameMap.get(rel.getCategoryId()), Collectors.toList())
                ));
    }

    private Map<Long, List<String>> queryTagNames(Collection<Long> movieIds) {
        if (movieIds.isEmpty()) {
            return Map.of();
        }
        List<MovieTagRel> rels = movieTagRelMapper.selectList(new LambdaQueryWrapper<MovieTagRel>()
                .in(MovieTagRel::getMovieId, movieIds)
                .eq(MovieTagRel::getIsDeleted, NOT_DELETED));
        if (rels.isEmpty()) {
            return Map.of();
        }
        Map<Long, String> tagNameMap = movieTagMapper.selectBatchIds(rels.stream().map(MovieTagRel::getTagId).collect(Collectors.toSet()))
                .stream()
                .filter(tag -> tag.getIsDeleted() == null || tag.getIsDeleted() == NOT_DELETED)
                .collect(Collectors.toMap(MovieTag::getId, MovieTag::getTagName));
        return rels.stream()
                .filter(rel -> tagNameMap.containsKey(rel.getTagId()))
                .collect(Collectors.groupingBy(
                        MovieTagRel::getMovieId,
                        Collectors.mapping(rel -> tagNameMap.get(rel.getTagId()), Collectors.toList())
                ));
    }

    private Map<Long, List<String>> queryPersonNames(Collection<Long> movieIds, String relationType) {
        if (movieIds.isEmpty()) {
            return Map.of();
        }
        List<MoviePersonRel> rels = moviePersonRelMapper.selectList(new LambdaQueryWrapper<MoviePersonRel>()
                .in(MoviePersonRel::getMovieId, movieIds)
                .eq(MoviePersonRel::getRelationType, relationType));
        if (rels.isEmpty()) {
            return Map.of();
        }
        Map<Long, Person> personMap = personMapper.selectBatchIds(rels.stream().map(MoviePersonRel::getPersonId).collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(Person::getId, Function.identity()));
        return rels.stream()
                .collect(Collectors.groupingBy(
                        MoviePersonRel::getMovieId,
                        Collectors.mapping(rel -> {
                            Person person = personMap.get(rel.getPersonId());
                            return person == null ? null : person.getPersonName();
                        }, Collectors.toList())
                ));
    }

    private void applyMovieSort(LambdaQueryWrapper<Movie> wrapper, String sortBy) {
        if ("score".equals(sortBy)) {
            wrapper.orderByDesc(Movie::getScore)
                    .orderByDesc(Movie::getSourceProvider)
                    .orderByAsc(Movie::getSourceRank)
                    .orderByDesc(Movie::getId);
            return;
        }
        if ("popularity".equals(sortBy)) {
            wrapper.orderByDesc(Movie::getPopularity)
                    .orderByDesc(Movie::getSourceProvider)
                    .orderByAsc(Movie::getSourceRank)
                    .orderByDesc(Movie::getId);
            return;
        }
        if ("releaseDate".equals(sortBy)) {
            wrapper.orderByDesc(Movie::getReleaseDate)
                    .orderByDesc(Movie::getSourceProvider)
                    .orderByAsc(Movie::getSourceRank)
                    .orderByDesc(Movie::getId);
            return;
        }
        wrapper.orderByDesc(Movie::getSourceProvider)
                .orderByAsc(Movie::getSourceRank)
                .orderByDesc(Movie::getCreatedAt)
                .orderByDesc(Movie::getId);
    }

    private List<String> normalized(List<String> source) {
        if (source == null || source.isEmpty()) {
            return List.of();
        }
        return source.stream()
                .filter(this::hasText)
                .map(String::trim)
                .distinct()
                .toList();
    }

    private boolean hasText(String value) {
        return StringUtils.hasText(value);
    }

    private long safePageNo(Integer pageNo) {
        return pageNo == null || pageNo < 1 ? 1 : pageNo;
    }

    private long safePageSize(Integer pageSize) {
        if (pageSize == null || pageSize < 1) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(pageSize, MAX_PAGE_SIZE);
    }

    private void invalidateMovie(Long movieId) {
        cacheService.delete(CacheKeys.movieDetail(movieId, true), CacheKeys.movieDetail(movieId, false), CacheKeys.dashboardMetrics());
    }

    private void publishMovieChanged(Long movieId) {
        DomainEvent event = DomainEvent.of(DomainEventTypes.MOVIE_CHANGED);
        event.setMovieId(movieId);
        domainEventPublisher.publishAfterCommit(event);
    }
}
