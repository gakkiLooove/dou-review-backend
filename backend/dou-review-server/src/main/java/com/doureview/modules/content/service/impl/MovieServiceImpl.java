package com.doureview.modules.content.service.impl;

import com.doureview.modules.content.service.MovieService;
import com.doureview.modules.content.vo.MovieDetailVO;
import com.doureview.modules.content.vo.MovieListItemVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieServiceImpl implements MovieService {

    @Override
    public List<MovieListItemVO> queryMovieList() {
        return List.of(
                new MovieListItemVO(1L, "Inception", 8.8),
                new MovieListItemVO(2L, "Interstellar", 9.0)
        );
    }

    @Override
    public MovieDetailVO getMovieDetail(Long movieId) {
        return new MovieDetailVO(movieId, "Sample Movie", "Movie summary for architecture demo", 8.5);
    }
}
