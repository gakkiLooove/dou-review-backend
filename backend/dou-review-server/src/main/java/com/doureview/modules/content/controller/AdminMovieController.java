package com.doureview.modules.content.controller;

import com.doureview.common.api.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/movies")
public class AdminMovieController {

    @GetMapping
    public Result<Map<String, Object>> queryMoviesForAdmin() {
        return Result.success(Map.of("message", "admin movie management entry"));
    }
}
