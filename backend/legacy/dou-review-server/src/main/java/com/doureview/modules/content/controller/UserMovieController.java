package com.doureview.modules.content.controller;

import com.doureview.common.api.Result;
import com.doureview.common.api.PageVO;
import com.doureview.modules.content.dto.MovieQueryDTO;
import com.doureview.modules.content.service.MovieService;
import com.doureview.modules.content.vo.MovieDetailVO;
import com.doureview.modules.content.vo.MovieListItemVO;
import com.doureview.modules.review.dto.ReviewQueryDTO;
import com.doureview.modules.review.service.ReviewService;
import com.doureview.modules.review.vo.ReviewListItemVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/user/movies")
public class UserMovieController {

    private final MovieService movieService;
    private final ReviewService reviewService;

    public UserMovieController(MovieService movieService, ReviewService reviewService) {
        this.movieService = movieService;
        this.reviewService = reviewService;
    }

    @GetMapping
    public Result<PageVO<MovieListItemVO>> queryMovies(@ModelAttribute MovieQueryDTO dto) {
        return Result.success(movieService.queryMovieList(dto, false));
    }

    @GetMapping("/{movieId}")
    public Result<MovieDetailVO> getMovieDetail(@PathVariable("movieId") Long movieId) {
        return Result.success(movieService.getMovieDetail(movieId, false));
    }

    @GetMapping("/{movieId}/reviews")
    public Result<PageVO<ReviewListItemVO>> queryMovieReviews(@PathVariable("movieId") Long movieId, @ModelAttribute ReviewQueryDTO dto) {
        return Result.success(reviewService.queryMovieReviews(movieId, dto));
    }
}
