package com.doureview.modules.content.service.impl;

import com.doureview.common.exception.BizException;
import com.doureview.config.TmdbProperties;
import com.doureview.events.DomainEvent;
import com.doureview.events.DomainEventPublisher;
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
import com.doureview.modules.content.tmdb.TmdbClient;
import com.doureview.modules.content.tmdb.TmdbCredits;
import com.doureview.modules.content.tmdb.TmdbMovieDetail;
import com.doureview.modules.content.tmdb.TmdbMovieSummary;
import com.doureview.modules.content.tmdb.TmdbTopRatedResponse;
import com.doureview.modules.content.vo.MovieImportResultVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MovieImportServiceImplTest {

    private StubTmdbClient tmdbClient;
    private MapperStub<Movie> movieMapperStub;
    private MapperStub<MovieCategory> movieCategoryMapperStub;
    private MapperStub<MovieCategoryRel> movieCategoryRelMapperStub;
    private MapperStub<MovieTag> movieTagMapperStub;
    private MapperStub<MovieTagRel> movieTagRelMapperStub;
    private MapperStub<Person> personMapperStub;
    private MapperStub<MoviePersonRel> moviePersonRelMapperStub;
    private List<DomainEvent> publishedEvents;
    private MovieImportServiceImpl service;

    @BeforeEach
    void setUp() {
        tmdbClient = new StubTmdbClient();
        movieMapperStub = new MapperStub<>();
        movieCategoryMapperStub = new MapperStub<>();
        movieCategoryRelMapperStub = new MapperStub<>();
        movieTagMapperStub = new MapperStub<>();
        movieTagRelMapperStub = new MapperStub<>();
        personMapperStub = new MapperStub<>();
        moviePersonRelMapperStub = new MapperStub<>();
        publishedEvents = new ArrayList<>();
        DomainEventPublisher eventPublisher = publishedEvents::add;

        service = new MovieImportServiceImpl(
                tmdbClient,
                movieMapperStub.proxy(MovieMapper.class),
                movieCategoryMapperStub.proxy(MovieCategoryMapper.class),
                movieCategoryRelMapperStub.proxy(MovieCategoryRelMapper.class),
                movieTagMapperStub.proxy(MovieTagMapper.class),
                movieTagRelMapperStub.proxy(MovieTagRelMapper.class),
                personMapperStub.proxy(PersonMapper.class),
                moviePersonRelMapperStub.proxy(MoviePersonRelMapper.class),
                eventPublisher
        );
    }

    @Test
    void invalidLimitIsRejectedBeforeCallingTmdb() {
        TmdbTopRatedImportDTO dto = new TmdbTopRatedImportDTO();
        dto.setLimit(50);

        assertThrows(BizException.class, () -> service.importTmdbTopRated(dto));
        assertEquals(0, tmdbClient.topRatedCalls);
        assertTrue(tmdbClient.detailCalls.isEmpty());
    }

    @Test
    void duplicateSourceMovieUpdatesInsteadOfInsertingAgain() {
        TmdbMovieSummary summary = summary();
        tmdbClient.topRatedResponse = new TmdbTopRatedResponse(1, List.of(summary), 1, 1);
        tmdbClient.movieDetail = detail("肖申克的救赎", "Hope never dies.", "/poster.jpg");

        Movie existing = new Movie();
        existing.setId(88L);
        existing.setStatus(0);
        existing.setSourceProvider("TMDB");
        existing.setSourceId("278");
        movieMapperStub.selectOneReturns(null, existing);

        MovieImportResultVO first = service.importTmdbTopRated(importDto());
        MovieImportResultVO second = service.importTmdbTopRated(importDto());

        assertEquals(1, first.added());
        assertEquals(1, second.updated());
        assertEquals(1, movieMapperStub.inserted.size());
        assertEquals(1, movieMapperStub.updated.size());
        assertSame(existing, movieMapperStub.updated.get(0));
        assertEquals(2, publishedEvents.size());
    }

    @Test
    void missingPosterAndOverviewStillCreatesImportableMovie() {
        TmdbMovieSummary summary = new TmdbMovieSummary(1L, "No Poster", "No Poster", "en", "", "", List.of(), null, null, 7.0, 12L, 1.0);
        tmdbClient.topRatedResponse = new TmdbTopRatedResponse(1, List.of(summary), 1, 1);
        tmdbClient.movieDetail = detail("No Poster", " ", null);

        MovieImportResultVO result = service.importTmdbTopRated(importDto());

        assertEquals(1, result.added());
        assertTrue(result.failures().isEmpty());
        assertEquals("暂无简介", movieMapperStub.inserted.get(0).getSummary());
        assertEquals(1, movieMapperStub.inserted.size());
    }

    private TmdbTopRatedImportDTO importDto() {
        TmdbTopRatedImportDTO dto = new TmdbTopRatedImportDTO();
        dto.setLimit(100);
        dto.setLanguage("zh-CN");
        return dto;
    }

    private TmdbMovieSummary summary() {
        return new TmdbMovieSummary(278L, "肖申克的救赎", "The Shawshank Redemption", "en", "Two imprisoned men bond.", "1994-09-23",
                List.of(18, 80), "/poster.jpg", "/backdrop.jpg", 8.7, 27000L, 120.0);
    }

    private TmdbMovieDetail detail(String title, String overview, String posterPath) {
        return new TmdbMovieDetail(278L, title, "The Shawshank Redemption", "en", overview, "1994-09-23", 142,
                posterPath, "/backdrop.jpg", 8.7, 27000L, 120.0, List.of(), new TmdbCredits(List.of(), List.of()));
    }

    private static class StubTmdbClient extends TmdbClient {

        private TmdbTopRatedResponse topRatedResponse;
        private TmdbMovieDetail movieDetail;
        private int topRatedCalls;
        private final List<Long> detailCalls = new ArrayList<>();

        private StubTmdbClient() {
            super(new TmdbProperties());
        }

        @Override
        public TmdbTopRatedResponse fetchTopRated(int page, String language) {
            topRatedCalls++;
            return topRatedResponse;
        }

        @Override
        public TmdbMovieDetail fetchMovieDetail(long tmdbMovieId, String language) {
            detailCalls.add(tmdbMovieId);
            return movieDetail;
        }
    }

    private static class MapperStub<T> {

        private final List<Object> selectOneResults = new ArrayList<>();
        private final List<T> inserted = new ArrayList<>();
        private final List<T> updated = new ArrayList<>();
        private int selectOneIndex;
        private long nextId = 1L;

        private void selectOneReturns(Object... results) {
            Collections.addAll(selectOneResults, results);
        }

        private <M> M proxy(Class<M> mapperType) {
            InvocationHandler handler = this::invoke;
            Object proxy = Proxy.newProxyInstance(mapperType.getClassLoader(), new Class<?>[]{mapperType}, handler);
            return mapperType.cast(proxy);
        }

        @SuppressWarnings("unchecked")
        private Object invoke(Object proxy, Method method, Object[] args) {
            if (method.getDeclaringClass() == Object.class) {
                return objectMethod(proxy, method, args);
            }
            return switch (method.getName()) {
                case "selectOne" -> selectOneIndex < selectOneResults.size() ? selectOneResults.get(selectOneIndex++) : null;
                case "insert" -> {
                    T entity = (T) args[0];
                    assignId(entity);
                    inserted.add(entity);
                    yield 1;
                }
                case "updateById" -> {
                    T entity = (T) args[0];
                    updated.add(entity);
                    yield 1;
                }
                case "delete" -> 1;
                default -> throw new UnsupportedOperationException("Unexpected mapper method: " + method.getName());
            };
        }

        private Object objectMethod(Object proxy, Method method, Object[] args) {
            return switch (method.getName()) {
                case "toString" -> "MapperStubProxy";
                case "hashCode" -> System.identityHashCode(proxy);
                case "equals" -> proxy == args[0];
                default -> null;
            };
        }

        private void assignId(Object entity) {
            if (entity == null) {
                return;
            }
            try {
                Method getId = entity.getClass().getMethod("getId");
                if (getId.invoke(entity) != null) {
                    return;
                }
                Method setId = entity.getClass().getMethod("setId", Long.class);
                setId.invoke(entity, nextId++);
            } catch (ReflectiveOperationException ignored) {
                // Some relation entities do not need an id for these tests.
            }
        }
    }
}
