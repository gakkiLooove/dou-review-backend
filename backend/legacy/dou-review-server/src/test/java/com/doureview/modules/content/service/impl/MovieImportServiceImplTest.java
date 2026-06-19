package com.doureview.modules.content.service.impl;

import com.doureview.common.exception.BizException;
import com.doureview.events.DomainEventPublisher;
import com.doureview.modules.content.dto.TmdbTopRatedImportDTO;
import com.doureview.modules.content.entity.Movie;
import com.doureview.modules.content.mapper.MovieCategoryMapper;
import com.doureview.modules.content.mapper.MovieCategoryRelMapper;
import com.doureview.modules.content.mapper.MovieMapper;
import com.doureview.modules.content.mapper.MoviePersonRelMapper;
import com.doureview.modules.content.mapper.MovieTagMapper;
import com.doureview.modules.content.mapper.MovieTagRelMapper;
import com.doureview.modules.content.mapper.PersonMapper;
import com.doureview.modules.content.tmdb.TmdbCredits;
import com.doureview.modules.content.tmdb.TmdbMovieDetail;
import com.doureview.modules.content.tmdb.TmdbMovieSummary;
import com.doureview.modules.content.tmdb.TmdbTopRatedResponse;
import com.doureview.modules.content.tmdb.TmdbClient;
import com.doureview.modules.content.vo.MovieImportResultVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovieImportServiceImplTest {

    @Mock
    private TmdbClient tmdbClient;
    @Mock
    private MovieMapper movieMapper;
    @Mock
    private MovieCategoryMapper movieCategoryMapper;
    @Mock
    private MovieCategoryRelMapper movieCategoryRelMapper;
    @Mock
    private MovieTagMapper movieTagMapper;
    @Mock
    private MovieTagRelMapper movieTagRelMapper;
    @Mock
    private PersonMapper personMapper;
    @Mock
    private MoviePersonRelMapper moviePersonRelMapper;
    @Mock
    private DomainEventPublisher domainEventPublisher;

    private MovieImportServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new MovieImportServiceImpl(
                tmdbClient,
                movieMapper,
                movieCategoryMapper,
                movieCategoryRelMapper,
                movieTagMapper,
                movieTagRelMapper,
                personMapper,
                moviePersonRelMapper,
                domainEventPublisher
        );
    }

    @Test
    void invalidLimitIsRejectedBeforeCallingTmdb() {
        TmdbTopRatedImportDTO dto = new TmdbTopRatedImportDTO();
        dto.setLimit(50);

        assertThrows(BizException.class, () -> service.importTmdbTopRated(dto));
        verifyNoInteractions(tmdbClient);
    }

    @Test
    void duplicateSourceMovieUpdatesInsteadOfInsertingAgain() {
        TmdbMovieSummary summary = summary();
        TmdbMovieDetail detail = detail("肖申克的救赎", "Hope never dies.", "/poster.jpg");
        when(tmdbClient.fetchTopRated(anyInt(), anyString()))
                .thenReturn(new TmdbTopRatedResponse(1, List.of(summary), 1, 1));
        when(tmdbClient.fetchMovieDetail(278L, "zh-CN")).thenReturn(detail);
        doAnswer(invocation -> {
            Movie movie = invocation.getArgument(0);
            movie.setId(88L);
            return 1;
        }).when(movieMapper).insert(any(Movie.class));
        Movie existing = new Movie();
        existing.setId(88L);
        existing.setStatus(0);
        existing.setSourceProvider("TMDB");
        existing.setSourceId("278");
        when(movieMapper.selectOne(any())).thenReturn(null, existing);

        MovieImportResultVO first = service.importTmdbTopRated(importDto());
        MovieImportResultVO second = service.importTmdbTopRated(importDto());

        assertEquals(1, first.added());
        assertEquals(1, second.updated());
        verify(movieMapper).insert(any(Movie.class));
        verify(movieMapper).updateById(existing);
    }

    @Test
    void missingPosterAndOverviewStillCreatesImportableMovie() {
        TmdbMovieSummary summary = new TmdbMovieSummary(1L, "No Poster", "No Poster", "en", "", "", List.of(), null, null, 7.0, 12L, 1.0);
        TmdbMovieDetail detail = detail("No Poster", " ", null);
        when(tmdbClient.fetchTopRated(anyInt(), anyString()))
                .thenReturn(new TmdbTopRatedResponse(1, List.of(summary), 1, 1));
        when(tmdbClient.fetchMovieDetail(1L, "zh-CN")).thenReturn(detail);
        doAnswer(invocation -> {
            Movie movie = invocation.getArgument(0);
            movie.setId(1L);
            assertEquals("暂无简介", movie.getSummary());
            return 1;
        }).when(movieMapper).insert(any(Movie.class));

        MovieImportResultVO result = service.importTmdbTopRated(importDto());

        assertEquals(1, result.added());
        assertTrue(result.failures().isEmpty());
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
}
