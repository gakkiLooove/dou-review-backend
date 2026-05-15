package com.doureview.modules.content.controller;

import com.doureview.common.api.PageVO;
import com.doureview.common.api.Result;
import com.doureview.modules.content.dto.MovieQueryDTO;
import com.doureview.modules.content.dto.MovieUpsertDTO;
import com.doureview.modules.content.dto.UpdateMovieStatusDTO;
import com.doureview.modules.content.service.MovieService;
import com.doureview.modules.content.vo.MovieDetailVO;
import com.doureview.modules.content.vo.MovieListItemVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/movies")
public class AdminMovieController {

    private final MovieService movieService;

    public AdminMovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping
    public Result<PageVO<MovieListItemVO>> queryMoviesForAdmin(@ModelAttribute MovieQueryDTO dto) {
        return Result.success(movieService.queryMovieList(dto, true));
    }

    @GetMapping("/{movieId}")
    public Result<MovieDetailVO> getMovieDetailForAdmin(@PathVariable("movieId") Long movieId) {
        return Result.success(movieService.getMovieDetail(movieId, true));
    }

    @PostMapping
    public Result<Map<String, Long>> createMovie(@Valid @RequestBody MovieUpsertDTO dto) {
        return Result.success(Map.of("movieId", movieService.createMovie(dto)));
    }

    @PutMapping("/{movieId}")
    public Result<Void> updateMovie(@PathVariable("movieId") Long movieId, @Valid @RequestBody MovieUpsertDTO dto) {
        movieService.updateMovie(movieId, dto);
        return Result.success(null);
    }

    @PutMapping("/{movieId}/status")
    public Result<Void> updateMovieStatus(@PathVariable("movieId") Long movieId, @Valid @RequestBody UpdateMovieStatusDTO dto) {
        movieService.updateMovieStatus(movieId, dto);
        return Result.success(null);
    }
}
