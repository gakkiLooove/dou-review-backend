package com.doureview.modules.content.service;

import com.doureview.common.api.PageVO;
import com.doureview.modules.content.dto.MovieQueryDTO;
import com.doureview.modules.content.dto.MovieUpsertDTO;
import com.doureview.modules.content.dto.UpdateMovieStatusDTO;
import com.doureview.modules.content.vo.MovieDetailVO;
import com.doureview.modules.content.vo.MovieListItemVO;

public interface MovieService {

    PageVO<MovieListItemVO> queryMovieList(MovieQueryDTO dto, boolean admin);

    MovieDetailVO getMovieDetail(Long movieId, boolean admin);

    Long createMovie(MovieUpsertDTO dto);

    void updateMovie(Long movieId, MovieUpsertDTO dto);

    void updateMovieStatus(Long movieId, UpdateMovieStatusDTO dto);
}
