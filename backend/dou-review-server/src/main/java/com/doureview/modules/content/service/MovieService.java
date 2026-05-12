package com.doureview.modules.content.service;

import com.doureview.modules.content.vo.MovieDetailVO;
import com.doureview.modules.content.vo.MovieListItemVO;

import java.util.List;

public interface MovieService {

    List<MovieListItemVO> queryMovieList();

    MovieDetailVO getMovieDetail(Long movieId);
}
