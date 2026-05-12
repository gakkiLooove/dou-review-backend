package com.doureview.modules.content.controller;

import com.doureview.common.api.Result;
import com.doureview.modules.content.service.MovieService;
import com.doureview.modules.content.vo.MovieDetailVO;
import com.doureview.modules.content.vo.MovieListItemVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user/movies")
public class UserMovieController {

    private final MovieService movieService;

    public UserMovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping
    public Result<List<MovieListItemVO>> queryMovies() {
        return Result.success(movieService.queryMovieList());
    }

    @GetMapping("/{movieId}")
    public Result<MovieDetailVO> getMovieDetail(@PathVariable Long movieId) {
        return Result.success(movieService.getMovieDetail(movieId));
    }
}
